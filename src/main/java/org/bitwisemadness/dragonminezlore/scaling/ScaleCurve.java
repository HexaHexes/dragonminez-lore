package org.bitwisemadness.dragonminezlore.scaling;

/**
 * The natural-spawn scaling curve (issue #8 / W2), pure: how an anchoring
 * player's DMZ stat becomes a multiplier on a spawned mob's stats. The
 * shape is the log curve the owner ruled for - identical in spirit to the
 * lightmans drop curve, so both systems read battle power the same way:
 * one step per tenfold past the baseline, clamped into [floor, ceiling].
 * Free of Minecraft classes so the unit suite pins the steps, the clamps
 * and the degenerate inputs without a game runtime; the scaler applies
 * the result to a mob's attributes.
 */
public final class ScaleCurve {

    private ScaleCurve() {
    }

    /**
     * The multiplier for an anchor value: {@code 1 + step * log10(anchor /
     * baseline)}, clamped so the floor and ceiling always win (a floor
     * above the ceiling resolves to the ceiling). A non-finite or
     * non-positive anchor reads as "at the baseline" - x1.0 before the
     * clamp.
     *
     * @param anchor   the player's stat (battle power or level)
     * @param baseline the anchor value that maps to x1.0
     * @param step     multiplier gain per tenfold past the baseline
     * @param floor    the lowest multiplier (stock = 1.0)
     * @param ceiling  the highest multiplier
     * @return the clamped multiplier, never below the floor
     */
    public static double multiplier(double anchor, double baseline, double step,
            double floor, double ceiling) {
        double effective = anchor;
        if (!Double.isFinite(effective) || effective <= 0.0D
                || !Double.isFinite(baseline) || baseline <= 0.0D) {
            effective = baseline > 0.0D && Double.isFinite(baseline)
                    ? baseline
                    : 1.0D;
        }
        double raw = 1.0D + step * Math.log10(effective / baseline);
        if (!Double.isFinite(raw)) {
            raw = 1.0D;
        }
        return Math.min(ceiling, Math.max(floor, raw));
    }
}
