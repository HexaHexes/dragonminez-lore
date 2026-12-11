package org.bitwisemadness.dragonminezlore.patch;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The form-economy calibration (issue #28): the pure derivation that turns
 * the owner's {@code formHoldSeconds} target into per-form `energyDrain`
 * values, and the expected-stat tables it reads.
 *
 * <p>Frame (owner rulings): warrior class, balanced spend, r = 0.5 release,
 * mastery 0, no gravity zone - the posted per-form table was generated from
 * exactly these equations. Expected ENE comes from the parity curve: the
 * unlock story point's implemented enemy band mapped through
 * {@code rawPower = 100 x (PL/600)^(5/6)} at r = 0.5 (see the issue's
 * curve research). Skill/mastery roots that carry no saga gate get the
 * approved era guesses in {@link #ROOT_ENE}.</p>
 *
 * <p>Integer granularity (owner ruling: tolerance band): DMZ drains and
 * regenerates whole points per second, so the net is at least 1/s - a hold
 * longer than {@code pool} seconds is arithmetically unreachable and the
 * derivation clamps to {@code regen + 1}. The runtime regen the drain must
 * beat is the ceil'd, floored-at-1 value DMZ applies, optionally capped by
 * the passive-regen floor knobs.</p>
 */
public final class FormEconomyCalibration {

    /** Expected ENE at the unlock story point, by saga gate (parity curve). */
    public static final Map<String, Integer> SAGA_ENE = Map.ofEntries(
            Map.entry("classic_saga:46", 71),
            Map.entry("saiyan_saga:12", 233),
            Map.entry("frieza_saga:5", 1132),
            Map.entry("frieza_saga:10", 1132),
            Map.entry("android_saga:4", 3693),
            Map.entry("android_saga:15", 3693),
            Map.entry("buu_saga:1", 10122),
            Map.entry("buu_saga:35", 10122),
            Map.entry("saga_gt", 35858),
            // The SSJ4 quest gates (owner directives): both sit in the
            // parity band table's GT/Daima row - identical band, ENE 35858.
            Map.entry("gt_saga:28", 35858),
            Map.entry("daima_saga:17", 35858));

    /**
     * Expected ENE for skill/mastery roots with no saga gate - the
     * owner-approved era guesses (marked provisional in the posted table):
     * classic for oozaru/shiyoken, Namek-frieza for the evil namekians,
     * buu-era for the god-class/kaioshin/ikari trees, GT for the xeno
     * and dark-king branches and majuub.
     */
    public static final Map<String, Integer> ROOT_ENE = Map.ofEntries(
            Map.entry("oozaru.oozaru", 71),
            Map.entry("legendaryforms.shiyoken", 71),
            Map.entry("legendaryforms.shin_shiyoken", 71),
            Map.entry("legendaryforms.chou_shiyoken", 71),
            Map.entry("legendaryforms.evilnamek", 1132),
            Map.entry("legendaryforms.evilgiantnamek", 1132),
            Map.entry("legendaryforms.buffednamek", 1132),
            Map.entry("godritual.supersaiyangodritual", 10122),
            Map.entry("kaioshinforms.consecrated", 10122),
            Map.entry("kaioshinforms.kibitokai", 10122),
            Map.entry("kaioshinforms.halo", 10122),
            Map.entry("supremekai.kaiawakening", 10122),
            Map.entry("supremekai.grandsupremekai", 10122),
            Map.entry("godclass.godclass", 10122),
            Map.entry("godclass.supergodclass", 10122),
            Map.entry("legendaryforms.ikari", 10122),
            Map.entry("legendaryforms.ssjhybrid", 10122),
            Map.entry("legendaryforms.ssjfullpower", 10122),
            Map.entry("legendaryforms.ssjlegendary3", 10122),
            Map.entry("legendaryforms.ssjlegendary4", 10122),
            Map.entry("legendaryforms.giantinnocencedemon", 10122),
            Map.entry("majuubstyle.awakened", 35858),
            Map.entry("legendaryforms.xeno", 35858),
            Map.entry("legendaryforms.xenofp", 35858),
            Map.entry("legendaryforms.xenomax", 35858),
            Map.entry("legendaryforms.transcended", 35858),
            Map.entry("legendaryforms.darkking", 35858),
            Map.entry("legendaryforms.timepower_darkking", 35858),
            Map.entry("legendaryforms.timepower_realmoflight", 35858));

    /**
     * The stack-drain anchor: DMZ multiplies a base form's drain by
     * {@code base.stackDrainMultiplier x stack.stackDrainMultiplier}
     * whenever a stack is active ({@code StatsData.getAdjustedEnergyDrain}).
     * The kaioken xN ruling (drain = N x the no-stack total) therefore
     * derives each level's multiplier as {@code N / anchor}, calibrated
     * against the design's SSJ grade-1 anchor row.
     */
    public static final String STACK_ANCHOR_KEY = "ssgrades.supersaiyan";

    /** The anchor base's stock stackDrainMultiplier (live config, verified). */
    public static final double STACK_ANCHOR_MULTIPLIER = 2.0D;

    /** Kaioken level form -> the ruling's N (drain xN series, x2..x20). */
    public static final Map<String, Integer> KAIOKEN_LEVELS = Map.of(
            "x2", 2, "x3", 3, "x4", 4, "x10", 10, "x20", 20);

    /**
     * One mastery correction from the design's family table (section 3).
     *
     * @param field the form JSON field to write
     * @param value the approved value
     */
    public record MasteryOverride(String field, double value) {
    }

    /**
     * The mastery family table as data (acceptance (c)): the rows that
     * differ from the live files - grade-1's over-grow, the three flagged
     * server-edit reversals (mastered-SSJ, kaioken, ultimate), and the
     * ultimate row's cap the design's inventory missed (stock ships 0,
     * which disables mastery bonuses entirely). Everything else in the
     * table verified as standing and is left untouched.
     */
    static final Map<String, List<MasteryOverride>> MASTERY_OVERRIDES =
            new LinkedHashMap<>();

    static {
        MASTERY_OVERRIDES.put("ssgrades.supersaiyan", List.of(
                new MasteryOverride("maxStatsMultiplier", 1.5D)));
        MASTERY_OVERRIDES.put("supersaiyan.supersaiyanmastered", List.of(
                new MasteryOverride("maxCostMultiplier", 0.6D),
                new MasteryOverride("maxStatsMultiplier", 1.5D)));
        for (String level : List.of("x2", "x3", "x4", "x10", "x20")) {
            MASTERY_OVERRIDES.put("kaioken." + level, List.of(
                    new MasteryOverride("maxStatsMultiplier", 1.5D)));
        }
        MASTERY_OVERRIDES.put("ultimate.ultimate", List.of(
                new MasteryOverride("maxMastery", 100.0D),
                new MasteryOverride("maxStatsMultiplier", 1.5D)));
    }

    private FormEconomyCalibration() {
    }

    /**
     * The runtime drain law as {@code TickHandler.handleActiveFormDrains}
     * applies it (release 50, mastery 0, no gravity zone, offenseScale 1):
     * {@code round(max(1, 40 x E) + 0.0075 x pool x E)}. Exposed so the
     * kaioken xN rule can be proven against the exact law, not a
     * linearized copy of it.
     *
     * @param energy the composed energyDrain value
     * @param pool   the ki pool the drain hits
     * @return whole points per second
     */
    public static int drain(double energy, double pool) {
        return (int) Math.round(Math.max(1.0D, 40.0D * energy)
                + 0.0075D * pool * energy);
    }

    /**
     * The composed energyDrain with a stack active: DMZ multiplies the
     * base form's value by both forms' stackDrainMultipliers.
     *
     * @param baseEnergy       the base form's energyDrain
     * @param baseMultiplier   the base form's stackDrainMultiplier
     * @param stackMultiplier  the stack form's stackDrainMultiplier
     * @return the value the drain law runs on
     */
    public static double stackedEnergy(double baseEnergy,
            double baseMultiplier, double stackMultiplier) {
        return baseEnergy * baseMultiplier * stackMultiplier;
    }

    /**
     * The kaioken level's stackDrainMultiplier for the xN ruling: sized
     * against the anchor's base multiplier so the composed drain lands on
     * exactly N x the no-stack total at the anchor (integer round and all).
     *
     * @param level            the ruling's N (2, 3, 4, 10, 20)
     * @param anchorMultiplier the anchor base form's stackDrainMultiplier
     * @return the value to write into the level's stackDrainMultiplier
     */
    public static double kaiokenStackMultiplier(int level,
            double anchorMultiplier) {
        return level / anchorMultiplier;
    }

    /**
     * The approved spend split (research assumption A3): STR 30 / SKP 20 /
     * RES 10 / VIT 15 / PWR 10 / ENE 15 percent of the parity budget.
     * VIT shares ENE's 15 percent (so {@code vit = ene}) and RES takes
     * 10/15 of it - which is what the stamina/health solves need.
     *
     * @param expectedEne the parity-curve ENE at the unlock story point
     * @return the anchor's six stats
     */
    public static AnchorStats anchorStats(int expectedEne) {
        double total = expectedEne / 0.15D;
        return new AnchorStats(0.30D * total, 0.20D * total, 0.10D * total,
                0.15D * total, 0.10D * total, expectedEne);
    }

    /**
     * One era's parity-skeleton stats (warrior frame, A3 split).
     *
     * @param str strength
     * @param skp strike power
     * @param res resistance
     * @param vit vitality
     * @param pwr power
     * @param ene energy
     */
    public record AnchorStats(double str, double skp, double res, double vit,
            double pwr, double ene) {
    }

    /**
     * The gear-free offense at the anchor: DMZ's three NoBonus damage
     * terms (warrior scalings, release pinned to 50 by the Q1 ruling).
     * The secondary drain laws divide this by {@code pool x 1.5} (the ki
     * law divides by {@code pool x 5}, which keeps the ki ratio at 1).
     *
     * @param stats the anchor stats
     * @return melee + strike + ki, no bonuses
     */
    public static double anchorOffense(AnchorStats stats) {
        double release = 0.5D;
        double melee = 1.0D + stats.str() * 1.4D * release;
        double strike = 1.0D + (stats.skp() * 1.0D
                + stats.str() * 1.4D * 0.25D) * release;
        double ki = stats.pwr() * 0.5D * release;
        return melee + strike + ki;
    }

    /**
     * The health pool at the anchor ({@code 20 + VIT x VIT_scaling},
     * gear- and bonus-free).
     *
     * @param vit anchor vitality
     * @return max health
     */
    public static double healthPool(double vit) {
        return 20.0D + 1.8D * vit;
    }

    /**
     * The stamina pool at the anchor ({@code (20 + RES) x STM_scaling},
     * gear- and bonus-free).
     *
     * @param res anchor resistance
     * @return max stamina
     */
    public static double staminaPool(double res) {
        return (20.0D + res) * 1.6D;
    }

    /**
     * The raw health regen at the anchor
     * ({@code (baseHp5 + VIT x hp5VitScaling) / 5}, all supplements 1).
     *
     * @param vit anchor vitality
     * @return points per second before the drain coupling and the floor
     */
    public static double healthRegenRaw(double vit) {
        return (1.75D + vit * 0.06D) / 5.0D;
    }

    /**
     * The raw stamina regen at the anchor
     * ({@code (baseSp5 + VIT x 0.045 + RES x 0.06) / 5} - DMZ resolves
     * the Sp5 VIT term against the class's Sp5 STM scaling - all
     * supplements 1).
     *
     * @param vit anchor vitality
     * @param res anchor resistance
     * @return points per second before the drain coupling and the floor
     */
    public static double staminaRegenRaw(double vit, double res) {
        return (12.0D + vit * 0.045D + res * 0.06D) / 5.0D;
    }

    /**
     * The secondary drain law ({@code StatsData.getEffectiveStaminaDrain}
     * / {@code getEffectiveHealthDrain}, mastery 0, release 50):
     * {@code max(1, 40 x E) x ratio + pool x 0.005}. The runtime scales
     * the config field by {@code baselineFormDrain 80 x release 0.5}
     * (the ki law's {@code 40 x E}) and floors the product at 1 before
     * the ratio and the pool-percent term apply - the law used to omit
     * that scale, shipping drains ~40x too harsh (owner report, issue
     * #8: kaioken x2 gave 8 s holds instead of 120).
     *
     * @param energy the form's stamina/health drain field
     * @param pool   the resource pool
     * @param ratio  {@code max(1, offense / max(1, pool x 1.5))}
     * @return whole points per second
     */
    public static int secondaryDrain(double energy, double pool,
            double ratio) {
        if (energy <= 0.0D) {
            return (int) Math.round(Math.max(0.0D, energy) * ratio
                    + pool * 0.005D);
        }
        return (int) Math.round(Math.max(1.0D, energy * 40.0D) * ratio
                + pool * 0.005D);
    }

    /**
     * The ratio term of the secondary laws at the anchor.
     *
     * @param stats the anchor stats
     * @param pool  the resource pool the drain hits
     * @return {@code max(1, offense / max(1, pool x 1.5))}
     */
    public static double secondaryRatio(AnchorStats stats, double pool) {
        return Math.max(1.0D,
                anchorOffense(stats) / Math.max(1.0D, pool * 1.5D));
    }

    /**
     * Solve a secondary drain (issue #33/owner ruling: the 120 s hold
     * covers stack forms' own drains, measured unstacked at mastery 0).
     *
     * <p>Two couplings make this harder than the ki solve: DMZ's regen
     * for health/stamina is scaled down by the active drain
     * ({@code x max(0, 1 - adjusted / 10)} for health, {@code / 50} for
     * stamina, where {@code adjusted = max(1, 40 x E)} is the scaled
     * drain the runtime reads back) before the ceil, and the result is
     * an integer - so the solve evaluates a candidate set (the plain
     * fixed point, plateau boundaries where the ceil steps) against the
     * exact runtime law and keeps the hold closest to the target.</p>
     *
     * @param pool            the resource pool
     * @param regenRaw        the anchor's raw regen (supplements 1)
     * @param ratio           the law's ratio term
     * @param holdSeconds     the {@code formHoldSeconds} target
     * @param fillSeconds     the {@code regenFillSeconds} floor (0 = none)
     * @param couplingDivisor the regen drain-coupling divisor (10 health,
     *                        50 stamina)
     * @return the drain field value to write (6-decimal rounded)
     */
    public static double solveSecondaryDrain(double pool, double regenRaw,
            double ratio, double holdSeconds, double fillSeconds,
            double couplingDivisor) {
        double floorRate = pool * 0.005D;
        double netTarget = pool / holdSeconds;
        double cap = fillSeconds > 0.0D ? pool / fillSeconds
                : Double.POSITIVE_INFINITY;
        java.util.LinkedHashSet<Double> candidates = new java.util.LinkedHashSet<>();
        addPlainCandidates(candidates, netTarget, floorRate, ratio,
                regenRaw, cap);
        addBoundaryCandidates(candidates, regenRaw, couplingDivisor);
        addDrainBoundaries(candidates, floorRate, ratio, pool, regenRaw);
        double best = Double.POSITIVE_INFINITY;
        double bestHold = Double.POSITIVE_INFINITY;
        for (double energy : candidates) {
            double hold = achievedSecondaryHold(energy, pool, regenRaw,
                    ratio, fillSeconds, couplingDivisor);
            double distance = Math.abs(hold - holdSeconds);
            if (distance < bestHold - 1.0E-9D
                    || (Math.abs(distance - bestHold) < 1.0E-9D
                            && energy < best)) {
                best = energy;
                bestHold = distance;
            }
        }
        return Double.isInfinite(best) ? 0.0D : best;
    }

    /** The plain fixed-point candidates (uncoupled and one full step). */
    private static void addPlainCandidates(java.util.Set<Double> out,
            double netTarget, double floorRate, double ratio,
            double regenRaw, double cap) {
        for (double regen : new double[] {
                Math.ceil(Math.min(regenRaw, cap)), 1.0D}) {
            // The fixed point solves for the scaled drain; the config
            // field is 1/40 of it (release 50 x baseline 80).
            double energy = (netTarget + regen - floorRate) / ratio
                    / 40.0D;
            if (energy > 0.0D) {
                out.add(round6(energy));
            }
        }
    }

    // Plateau boundaries where the coupled regen crosses an integer -
    // solved in scaled space (the coupling reads max(1, 40 x E)), one
    // 6-decimal step either side because rounding can hit the ceil.
    private static void addBoundaryCandidates(java.util.Set<Double> out,
            double regenRaw, double couplingDivisor) {
        int maxStep = (int) Math.ceil(regenRaw);
        for (int step = 1; step < maxStep; step++) {
            double boundary = round6(couplingDivisor
                    * (1.0D - step / regenRaw) / 40.0D);
            if (boundary <= 0.0D) {
                continue;
            }
            out.add(boundary);
            out.add(round6(boundary + 1.0E-6D));
            if (boundary > 1.0E-6D) {
                out.add(round6(boundary - 1.0E-6D));
            }
        }
    }

    // The drain's own rounding steps - round(scaled x ratio + floor)
    // crossing a half-integer, one 6-decimal step either side; steps
    // below the runtime floor are skipped (the drain is constant).
    private static void addDrainBoundaries(java.util.Set<Double> out,
            double floorRate, double ratio, double pool, double regenRaw) {
        int minStep = Math.max(0, (int) Math.floor(floorRate));
        int maxStep = (int) Math.ceil(floorRate + pool / 100.0D
                + Math.ceil(regenRaw)) + 1;
        for (int step = minStep; step <= maxStep; step++) {
            double adjusted = (step + 0.5D - floorRate) / ratio;
            if (adjusted < 1.0D) {
                continue;
            }
            double boundary = round6(adjusted / 40.0D);
            out.add(round6(boundary - 1.0E-6D));
            out.add(round6(boundary + 1.0E-6D));
        }
    }

    private static double round6(double value) {
        return Math.round(value * 1.0E6D) / 1.0E6D;
    }

    /**
     * The hold a secondary drain value actually achieves - the exact
     * runtime law: rounded drain, drain-coupled and floor-capped ceiled
     * regen, integer net (exposed for the suite's band assertions). The
     * coupling runs on the scaled drain ({@code max(1, 40 x E)}), the
     * value {@code StatsData} reads back - not the raw field.
     *
     * @param energy           the drain field value
     * @param pool             the resource pool
     * @param regenRaw         the anchor's raw regen
     * @param ratio            the law's ratio term
     * @param fillSeconds      the regen floor knob (0 = none)
     * @param couplingDivisor  the coupling divisor (10 health, 50 stamina)
     * @return hold in seconds ({@code Infinity} when the net is not positive)
     */
    public static double achievedSecondaryHold(double energy, double pool,
            double regenRaw, double ratio, double fillSeconds,
            double couplingDivisor) {
        int drain = secondaryDrain(energy, pool, ratio);
        double adjusted = energy <= 0.0D ? 0.0D
                : Math.max(1.0D, energy * 40.0D);
        double coupled = regenRaw
                * Math.max(0.0D, 1.0D - adjusted / couplingDivisor);
        double cap = fillSeconds > 0.0D ? pool / fillSeconds
                : Double.POSITIVE_INFINITY;
        int regen = (int) Math.ceil(Math.min(coupled, cap));
        int net = drain - regen;
        return net > 0 ? pool / net : Double.POSITIVE_INFINITY;
    }

    /**
     * The superforms skill ladder's expected ENE: kaioken, overclock and
     * mimicry unlock on superforms skill levels 1-5, and the ladder's
     * forms carry the saga gates (skill 1 = classic:46, 2 = saiyan:12, 4
     * = buu:1, 5 = buu:35 - read from the live config's superforms
     * files). Skill 3 - kaioken x4 - anchors <em>between</em> the saiyan
     * and frieza gates (owner ruling): the era values grow
     * multiplicatively (~3-5x per gate), so the midpoint is the
     * geometric mean of the two anchors, 233 and 1132 - 514.
     *
     * @param skillLevel the form's {@code unlockOnSkillLevel}
     * @return the expected ENE for that window, or null
     */
    public static Integer skillEne(int skillLevel) {
        Integer direct = switch (skillLevel) {
            case 1 -> SAGA_ENE.get("classic_saga:46");
            case 2 -> SAGA_ENE.get("saiyan_saga:12");
            case 4 -> SAGA_ENE.get("buu_saga:1");
            case 5 -> SAGA_ENE.get("buu_saga:35");
            default -> null;
        };
        if (skillLevel != 3) {
            return direct;
        }
        double saiyan = SAGA_ENE.get("saiyan_saga:12").doubleValue();
        double frieza = SAGA_ENE.get("frieza_saga:10").doubleValue();
        return (int) Math.round(Math.sqrt(saiyan * frieza));
    }

    /**
     * The expected ki pool at the unlock stats (warrior frame:
     * {@code 20 + 1.5 x ENE}).
     *
     * @param expectedEne the parity-curve ENE at the unlock story point
     * @return max energy
     */
    public static double pool(int expectedEne) {
        return 20.0 + 1.5D * expectedEne;
    }

    /**
     * The runtime passive ki regen the drain must beat: DMZ's own
     * {@code ceil((4 + 0.08 x ENE) / 5)}, optionally floored by the
     * passive-regen floor knob, still ceiled as DMZ applies it.
     *
     * @param expectedEne the parity-curve ENE at the unlock story point
     * @param fillSeconds {@code regenFillSeconds}; 0 = no floor (stock)
     * @return whole points per second
     */
    public static int runtimeRegen(int expectedEne, double fillSeconds) {
        double raw = (4.0D + 0.08D * expectedEne) / 5.0D;
        double capped = fillSeconds > 0.0D
                ? Math.min(raw, pool(expectedEne) / fillSeconds) : raw;
        return (int) Math.ceil(capped);
    }

    /**
     * The ship value: solve the drain law for {@code energyDrain}.
     *
     * <p>Runtime drain = {@code round(max(1, 40 x E) + 0.0075 x pool x E)}
     * (release 50, mastery 0, no gravity zone) and hold = {@code pool /
     * (drain - regen)}; the derivation picks the smallest whole drain that
     * reaches the target net, clamped to at least {@code regen + 1} (the
     * integer-granularity band).</p>
     *
     * @param expectedEne the parity-curve ENE at the unlock story point
     * @param holdSeconds the {@code formHoldSeconds} target
     * @param fillSeconds the {@code regenFillSeconds} floor
     * @return the energyDrain value to write (6-decimal rounded)
     */
    public static double solveEnergyDrain(int expectedEne, double holdSeconds,
            double fillSeconds) {
        double expectedPool = pool(expectedEne);
        int regen = runtimeRegen(expectedEne, fillSeconds);
        int target = (int) Math.round(expectedPool / holdSeconds + regen);
        if (target <= regen) {
            target = regen + 1;
        }
        double solved = target / (40.0D + 0.0075D * expectedPool);
        return Math.round(solved * 1.0E6D) / 1.0E6D;
    }

    /**
     * The hold a written value actually achieves at the unlock stats -
     * what the posted table's hold column reports. Exposed for the
     * unit suite's band assertions.
     *
     * @param expectedEne the parity-curve ENE at the unlock story point
     * @param fillSeconds the {@code regenFillSeconds} floor
     * @param energyDrain the written value
     * @return hold in seconds (never {@code Infinity} - the solve clamps)
     */
    public static double achievedHold(int expectedEne, double fillSeconds,
            double energyDrain) {
        double expectedPool = pool(expectedEne);
        int regen = runtimeRegen(expectedEne, fillSeconds);
        int drain = drain(energyDrain, expectedPool);
        if (drain <= regen) {
            return Double.POSITIVE_INFINITY;
        }
        return expectedPool / (drain - regen);
    }
}
