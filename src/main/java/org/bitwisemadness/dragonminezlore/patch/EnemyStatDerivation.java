package org.bitwisemadness.dragonminezlore.patch;

/**
 * The enemy stat derivation (issue #8 / W1): canon power level ->
 * combat triple, through the same compression the form ladder uses
 * (owner ruling: "full canon push, held to the same compression ratio
 * as our forms"), then the two tuning knobs (owner directive: how
 * tanky / how damaging).
 *
 * <p>The three stages, always in this order:</p>
 * <ol>
 *   <li><b>compress</b> - the mirror of the form curve on the PL
 *   scale: nothing at or below {@link #PL_ANCHOR} moves, and above it
 *   the log-gap shrinks by the same quadratic ramp
 *   {@code t - (1-r) t^2} with r = {@code formCompression} (r = 1 is
 *   the exact full canon push). The anchor is SSJ3's BoG row - the
 *   direct mirror of the form anchor - and the top is Beerus, the
 *   largest combat canon PL in the tables.</li>
 *   <li><b>triple</b> - the owner-ruled mapping from
 *   {@code docs/derived_stats.md} section 1: {@code health = 0.5 x
 *   PL}, {@code melee = ki = 0.05 x PL}, integer half-up rounding,
 *   minimum 1. This is the stage that satisfies {@code BP = PL} (the
 *   owner's contract): {@code health + 5*melee + 5*ki = PL} within the
 *   rounding tolerance the docs record.</li>
 *   <li><b>knobs</b> - {@code enemyTankyMultiplier} on health and
 *   {@code enemyDamageMultiplier} on melee/ki, applied AFTER the
 *   identity check: the knobs are the sanctioned overlay, never part
 *   of the identity.</li>
 * </ol>
 *
 * <p>Pure math, no IO - the unit suite pins every constant and
 * rounding edge.</p>
 */
public final class EnemyStatDerivation {

    /** The compression anchor: SSJ3 Goku's BoG row - nothing at or below moves. */
    static final double PL_ANCHOR = 28000000000.0D;

    /** The compression top: Beerus - the largest combat canon PL in the tables. */
    static final double PL_TOP = 5.0e21D;

    private static final double LOG_ANCHOR = Math.log10(PL_ANCHOR);

    private static final double SPAN = Math.log10(PL_TOP) - LOG_ANCHOR;

    private EnemyStatDerivation() {
    }

    /**
     * The non-linear PL compression - the form curve's formula on the
     * enemy PL scale (owner ruling). {@code ratio = 1} is the exact
     * identity (the full canon push); below 1 the god-era explosion
     * tames while the early arcs stay canon (slope 1 at the anchor).
     *
     * @param pl    the canon power level
     * @param ratio the shared {@code formCompression} ratio (0.5 - 2.0)
     * @return the compressed power level
     */
    public static double compress(double pl, double ratio) {
        if (ratio == 1.0D || pl <= PL_ANCHOR) {
            return pl;
        }
        double t = (Math.log10(pl) - LOG_ANCHOR) / SPAN;
        double h = t - (1.0D - ratio) * t * t;
        return Math.pow(10.0D, LOG_ANCHOR + SPAN * h);
    }

    /**
     * The owner-ruled triple - the stage that satisfies {@code BP =
     * PL}: {@code health + 5*melee + 5*ki = pl} within the docs'
     * half-up rounding tolerance ({@code = PL +1 / +5} rows).
     *
     * @param pl the (compressed) power level
     * @return {@code [health, meleeDamage, kiDamage]}
     */
    public static double[] triple(double pl) {
        double health = Math.floor(pl / 2.0D + 0.5D);
        double offense = Math.max(1.0D, Math.floor(pl / 20.0D + 0.5D));
        return new double[] {health, offense, offense};
    }

    /**
     * The two tuning knobs (owner directive): tanky on health,
     * damage on melee and ki. Both default to 1.0 = as-derived.
     *
     * @param triple  {@code [health, melee, ki]}
     * @param tanky   {@code enemyTankyMultiplier}
     * @param damage  {@code enemyDamageMultiplier}
     * @return the knobbed triple
     */
    public static double[] knobs(double[] triple, double tanky, double damage) {
        return new double[] {
            triple[0] * tanky, triple[1] * damage, triple[2] * damage,
        };
    }

    /**
     * The full pipeline: compress -> triple -> knobs. The identity
     * check (owner's BP = PL contract) lives between stages 2 and 3.
     *
     * @param pl     the canon power level
     * @param ratio  the shared compression ratio
     * @param tanky  the tanky knob
     * @param damage the damage knob
     * @return the final {@code [health, melee, ki]} to write
     */
    public static double[] derive(double pl, double ratio, double tanky,
            double damage) {
        return knobs(triple(compress(pl, ratio)), tanky, damage);
    }

    /**
     * A quest objective's {@code Transform*} values keep their stock
     * relationship to the objective's own base (the per-objective
     * ratio the source mods tuned - mostly the global x1.5 transform
     * default), applied to the new derived base. The mapping of a
     * transform to a separate transformed-entity PL is genuinely
     * ambiguous per objective and stays an owner-retune item (W1).
     *
     * @param newBase      the newly derived base value
     * @param stockBase    the objective's stock base value
     * @param stockTransform the objective's stock transform value
     * @return the new transform value (the base itself when the stock
     *         ratio cannot be computed)
     */
    public static double transformed(double newBase, double stockBase,
            double stockTransform) {
        if (stockBase <= 0.0D) {
            return newBase;
        }
        return newBase * stockTransform / stockBase;
    }
}
