package org.bitwisemadness.dragonminezlore.patch;

/**
 * The pure hits-to-kill calibration (issue #27, Option 2): derives the four
 * adaptive-mitigation keys in DragonMine Z's combat config from a target
 * average hits-to-kill at stat parity.
 *
 * <p>The anchor is the W1 reference band - a warrior at all-stats-100 taking
 * a hit equal to its own stat value, with the power-release gauge at its
 * default cap ({@code r = 0.5}). At that point every term is
 * ratio-invariant: flat defense = {@code stats x DEF_scaling x r}, the
 * adaptive input ratio = {@code stats / flat}, after-absorb damage is a fixed
 * fraction of the hit - so one calibration lifts the whole curve. The math
 * mirrors DMZ's own implementations ({@code StatsData.curveValue} and
 * {@code StatsData.getBaseDamageReduction}) with the same code constants;
 * every input is a live config value, so a retuned DMZ config re-derives
 * consistently.</p>
 *
 * <p>The four outputs, per the approved design:</p>
 * <ul>
 *   <li>{@code parityRatio} = reference stats / flat defense at the anchor
 *       ({@code 1 / (DEF_scaling x r)});</li>
 *   <li>{@code parityValue} = the adaptive mitigation at parity, solved so
 *       hits-to-kill equals the knob;</li>
 *   <li>{@code zeroRatio} = 4 x parityRatio (the grace span - how far past
 *       parity the adaptive help fades to zero);</li>
 *   <li>{@code cap} = parityValue + 0.05 (must exceed the parity value).</li>
 * </ul>
 */
public final class HitsToKillCalibration {

    /** The reference band: all stats 100 (the W1 anchor). */
    public static final double REFERENCE_STATS = 100.0D;

    /** The gauge fraction the anchor assumes (default cap: release 50/100). */
    public static final double PARITY_RELEASE = 0.5D;

    /** Vanilla base max health the VIT curve sits on top of. */
    private static final double BASE_HEALTH = 20.0D;

    /** DMZ's curve divisor (code constant in {@code StatsData.curveValue}). */
    private static final double CURVE_DIVISOR = 3.0D;

    /** DMZ's DR hard-segment floor and fudge (code constants). */
    private static final double SOFT_FLOOR = 12.0D;

    private static final double HARD_FUDGE = 1.01D;

    /** How far past parity the adaptive help reaches (design ruling: 4x). */
    private static final double ZERO_RATIO_FACTOR = 4.0D;

    /** Margin the cap carries above the parity value (design ruling: +0.05). */
    private static final double CAP_MARGIN = 0.05D;

    /** Sanity ceiling on the parity value (adaptive reduction is a fraction). */
    private static final double MAX_PARITY_VALUE = 0.95D;

    private HitsToKillCalibration() {
    }

    /**
     * The live config values the derivation reads - one record so the
     * calibration stays a pure function of the source mods' own files.
     *
     * @param targetHits     the {@code targetHitsToKill} knob
     * @param defScaling     race {@code DEF_scaling} (warrior 0.24)
     * @param vitScaling     race {@code VIT_scaling} (warrior 1.8)
     * @param vitScalingMax  race {@code VIT_scaling_max} (warrior 7.2)
     * @param vitKnee        {@code gameplay.vitCurveKnee} (100000)
     * @param maxValue       {@code gameplay.maxValue} (1000000)
     * @param drCap          {@code baseDamageReductionCap} (0.88)
     * @param softcap        {@code defenseSoftcapReduction} (0.5)
     * @param softFraction   {@code defenseSoftcapStatFraction} (0.015)
     * @param hardFraction   {@code defenseHardcapStatFraction} (0.05)
     * @param absorbFraction {@code flatMitigationMaxAbsorbFraction} (0.8)
     */
    public record Inputs(double targetHits, double defScaling, double vitScaling,
            double vitScalingMax, double vitKnee, double maxValue, double drCap,
            double softcap, double softFraction, double hardFraction,
            double absorbFraction) {
    }

    /**
     * The four combat.json keys to write, derived from {@link Inputs}.
     *
     * @param parityRatio  {@code adaptativeMitigationParityRatio}
     * @param parityValue  {@code adaptativeMitigationParityValue}
     * @param zeroRatio    {@code adaptativeMitigationZeroRatio}
     * @param cap          {@code adaptativeDefenseMitigationCap}
     */
    public record Result(double parityRatio, double parityValue, double zeroRatio,
            double cap) {
    }

    /**
     * Solves the calibration: at the anchor, hits-to-kill equals
     * {@code targetHits} exactly when the adaptive mitigation equals the
     * derived parity value.
     *
     * @param inputs the live config values
     * @return the four derived keys
     * @throws IllegalArgumentException when an input cannot produce a
     *         calibration (non-positive stats, knee, or absorb fraction)
     */
    public static Result calibrate(Inputs inputs) {
        if (!(inputs.targetHits() > 0.0D) || !(inputs.defScaling() > 0.0D)
                || !(inputs.vitKnee() > 0.0D)
                || !(inputs.absorbFraction() > 0.0D)) {
            throw new IllegalArgumentException(
                    "hits-to-kill inputs must be positive: " + inputs);
        }
        double flat = flatDefense(inputs);
        double after = afterAbsorb(inputs, flat);
        double reduction = baseDamageReduction(flat, inputs);
        double health = referenceHealth(inputs);
        double parityRatio = REFERENCE_STATS / flat;
        double remaining = health / (after * (1.0D - reduction) * inputs.targetHits());
        double parityValue = clamp(1.0D - remaining, 0.0D, MAX_PARITY_VALUE);
        return new Result(parityRatio, parityValue,
                parityRatio * ZERO_RATIO_FACTOR, parityValue + CAP_MARGIN);
    }

    /**
     * Flat defense at the anchor: {@code stats x DEF_scaling x r} - the
     * same term {@code StatsData.getDefense} produces for a naked warrior.
     *
     * @param inputs the live config values
     * @return flat defense at the reference band
     */
    static double flatDefense(Inputs inputs) {
        return REFERENCE_STATS * inputs.defScaling() * PARITY_RELEASE;
    }

    /**
     * Damage through after the flat absorb, as a fraction of the hit:
     * {@code stats - min(flat, absorbFraction x stats)}.
     *
     * @param inputs the live config values
     * @param flat   flat defense at the anchor
     * @return after-absorb damage at the reference band
     */
    static double afterAbsorb(Inputs inputs, double flat) {
        return REFERENCE_STATS
                - Math.min(flat, REFERENCE_STATS * inputs.absorbFraction());
    }

    /**
     * DMZ's base damage reduction at the anchor - a faithful mirror of
     * {@code StatsData.getBaseDamageReduction} (hyperbola under the soft
     * cap, quadratic ease to the cap, flat past the hard cap).
     *
     * @param defense the flat defense to reduce against
     * @param inputs  the live config values
     * @return the reduction fraction in [0, 1]
     */
    static double baseDamageReduction(double defense, Inputs inputs) {
        double statMax = inputs.maxValue() * inputs.defScaling();
        double softcap = Math.min(inputs.softcap(), inputs.drCap());
        double soft = Math.max(SOFT_FLOOR, statMax * inputs.softFraction());
        double hard = Math.max(soft * HARD_FUDGE, statMax * inputs.hardFraction());
        double denom = soft * (1.0D - softcap) / softcap;
        if (defense < 0.0D) {
            return defense / (denom - defense);
        }
        if (defense <= soft) {
            return denom > 0.0D
                    ? Math.min(defense / (denom + defense), inputs.drCap())
                    : 0.0D;
        }
        if (defense >= hard) {
            return inputs.drCap();
        }
        double t = (defense - soft) / (hard - soft);
        return softcap + (inputs.drCap() - softcap)
                * (1.0D - (1.0D - t) * (1.0D - t));
    }

    /**
     * Max health at the anchor - a faithful mirror of DMZ's VIT curve
     * ({@code StatsData.curveValue} over {@code getHealthBonus}): cubic
     * ramp below the knee, linear past it, plus the vanilla base 20.
     *
     * @param inputs the live config values
     * @return max health at all-stats-100
     */
    static double referenceHealth(Inputs inputs) {
        double bonus = curveValue(REFERENCE_STATS, inputs.vitScaling(),
                inputs.vitScalingMax(), inputs.vitKnee());
        return BASE_HEALTH + Math.max(0.0D, bonus);
    }

    /**
     * DMZ's curve primitive ({@code StatsData.curveValue}), mirrored with
     * its code constants.
     *
     * @param x     the stat value
     * @param scale the curve's starting slope
     * @param max   the slope at the knee and beyond
     * @param knee  the knee position
     * @return the curve's value at {@code x}
     */
    static double curveValue(double x, double scale, double max, double knee) {
        if (x <= 0.0D) {
            return x * scale;
        }
        double t = Math.min(x, knee);
        double value = scale * t + (max - scale) * t * t * t
                / (CURVE_DIVISOR * knee * knee);
        if (x > knee) {
            value += max * (x - knee);
        }
        return value;
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
