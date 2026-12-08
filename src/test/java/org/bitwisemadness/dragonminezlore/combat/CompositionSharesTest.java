package org.bitwisemadness.dragonminezlore.combat;

//? if forge {
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * Pins the composition math of issues #23 and #20: the addend replacement,
 * the percent-point units (weapon table and enchant flat x K share one
 * unit), the lookup fallbacks, and the attack-speed curve's clamps.
 */
class CompositionSharesTest {

    private static final double EPSILON = 1.0E-9;

    @Test
    void rewriteStripsTheFlatAddendAndAppliesTheShares() {
        // stat line 70 + DMZ's addend 6 (original vanilla swing 7) = 76.
        double rewritten = CompositionShares.rewrite(76.0, 7.0, 5.63, 3.0, 2.0);
        // extra percent = 5.63 + 3 x 2 = 11.63 -> 70 x 1.1163.
        assertEquals(70.0 * 1.1163, rewritten, EPSILON,
                "the addend must be replaced by melee x (1 + weapon% + enchant%)");
    }

    @Test
    void rewriteKeepsZeroAddendOriginalsIntact() {
        // Original below 1: DMZ's addend is 0, so the whole current is stat line.
        double rewritten = CompositionShares.rewrite(10.0, 0.5, 10.0, 0.0, 2.0);
        assertEquals(11.0, rewritten, EPSILON,
                "with no addend the shares apply to the full stat line");
    }

    @Test
    void rewriteIsNeutralWhenTheSharesAreZero() {
        // The mixin returns early on zero shares, so this only documents the
        // pure function's contract: it always strips the addend.
        double rewritten = CompositionShares.rewrite(76.0, 7.0, 0.0, 0.0, 2.0);
        assertEquals(70.0, rewritten, EPSILON,
                "the function's job is addend removal plus shares");
    }

    @Test
    void enchantSharesUseTheKScaleInPercentPoints() {
        // Sharp V (flat 3) with K = 2 contributes 6 percent of the fist -
        // the approved rider at mid fist (71) is 4.26 damage.
        double extra = (0.0 + 3.0 * 2.0) / 100.0;
        assertEquals(4.26, 71.0 * (1.0 + extra) - 71.0, EPSILON,
                "the K = 2 rider must land at 6% of the anchor fist");
    }

    @Test
    void weaponPercentReadsTheTableAndFallsBackToZero() {
        Map<String, Double> table = Map.of("minecraft:iron_sword", 8.45);
        assertEquals(8.45,
                CompositionShares.weaponPercent("minecraft:iron_sword", table),
                EPSILON, "listed weapons share their table value");
        assertEquals(0.0,
                CompositionShares.weaponPercent("minecraft:stick", table),
                EPSILON, "unlisted items (fists, tools) share 0");
        assertEquals(0.0, CompositionShares.weaponPercent(null, table),
                EPSILON, "a null id shares 0");
        assertEquals(0.0,
                CompositionShares.weaponPercent("minecraft:iron_sword", null),
                EPSILON, "a null table shares 0");
    }

    @Test
    void negativeTableEntriesAreTreatedAsZero() {
        assertEquals(0.0,
                CompositionShares.weaponPercent("x", Map.of("x", -1.0)),
                EPSILON, "a negative entry can never subtract damage");
    }

    @Test
    void attackSpeedSitsAtOneAtTheBaseline() {
        assertEquals(1.0,
                CompositionShares.attackSpeedMultiplier(1000.0, 1000.0, 0.5, 2.0),
                EPSILON, "at the baseline the curve is neutral");
    }

    @Test
    void attackSpeedGrowsLogarithmicallyAndClamps() {
        assertEquals(1.5,
                CompositionShares.attackSpeedMultiplier(10000.0, 1000.0, 0.5, 2.0),
                EPSILON, "tenfold battle power adds step x 1");
        assertEquals(1.0,
                CompositionShares.attackSpeedMultiplier(85.0, 1000.0, 0.5, 2.0),
                EPSILON, "below the baseline the clamp keeps x1 - never slower");
        assertEquals(2.0,
                CompositionShares.attackSpeedMultiplier(1.0E9, 1000.0, 0.5, 2.0),
                EPSILON, "the ceiling holds at any battle power");
    }

    @Test
    void attackSpeedDegenerateInputsAreNeutral() {
        assertEquals(1.0,
                CompositionShares.attackSpeedMultiplier(0.0, 1000.0, 0.5, 2.0),
                EPSILON, "no battle power means no scaling");
        assertEquals(1.0,
                CompositionShares.attackSpeedMultiplier(3932.0, 0.0, 0.5, 2.0),
                EPSILON, "a zero baseline is guarded");
        assertEquals(1.0,
                CompositionShares.attackSpeedMultiplier(3932.0, 1000.0, 0.0, 2.0),
                EPSILON, "a zero step is guarded");
        assertTrue(CompositionShares.attackSpeedMultiplier(
                3932.0, 1000.0, 0.5, 1.0) >= 1.0,
                "a ceiling of 1 still respects the floor");
    }
}
//?}
