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
            Map.entry("saga_gt", 35858));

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
