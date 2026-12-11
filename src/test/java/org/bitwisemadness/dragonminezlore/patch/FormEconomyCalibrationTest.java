package org.bitwisemadness.dragonminezlore.patch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Pins the form-economy derivation (issue #28): the posted calibration
 * rows, the integer-granularity clamp the owner's tolerance-band ruling
 * accepts, and the promise that the passive-regen floor changes the
 * regen input without shortening holds.
 */
class FormEconomyCalibrationTest {

    private static final double EPS = 1.0E-6D;

    @Test
    void tablesCarryTheApprovedSizes() {
        assertEquals(11, FormEconomyCalibration.SAGA_ENE.size(),
                "nine saga gates from classic to GT plus the two SSJ4 "
                        + "quest gates");
        assertEquals(35858, FormEconomyCalibration.SAGA_ENE
                .get("gt_saga:28"), "the GT SSJ4 quest's parity band");
        assertEquals(35858, FormEconomyCalibration.SAGA_ENE
                .get("daima_saga:17"), "the Daima band is the same row");
        assertEquals(29, FormEconomyCalibration.ROOT_ENE.size(),
                "the 29 approved provisional roots");
        assertEquals(5, FormEconomyCalibration.KAIOKEN_LEVELS.size(),
                "kaioken x2/x3/x4/x10/x20");
    }

    @Test
    void poolIsTheWarriorFrame() {
        assertEquals(126.5D, FormEconomyCalibration.pool(71), EPS,
                "20 + 1.5 x ENE at the classic anchor");
    }

    @Test
    void runtimeRegenFollowsDmzUntilTheFloor() {
        assertEquals(2, FormEconomyCalibration.runtimeRegen(71, 0.0),
                "stock: ceil((4 + 0.08 x 71) / 5) = ceil(1.936) = 2");
        assertEquals(2, FormEconomyCalibration.runtimeRegen(71, 60.0),
                "the 60s floor does not bind below the stock rate");
        assertEquals(1, FormEconomyCalibration.runtimeRegen(71, 300.0),
                "the 300s floor: ceil(0.4217) = 1 - never below DMZ's "
                        + "whole-point application");
        assertEquals(575, FormEconomyCalibration.runtimeRegen(35858, 0.0),
                "GT-era stock regen stays a big integer");
    }

    @Test
    void solveMatchesThePostedTable() {
        assertEquals(0.073262D, FormEconomyCalibration
                .solveEnergyDrain(71, 120.0, 0.0), 1.0E-6,
                "classic form at the 120s target (posted 0.073)");
        assertEquals(0.146525D, FormEconomyCalibration
                .solveEnergyDrain(71, 30.0, 0.0), 1.0E-6,
                "classic form at the 30s test point");
    }

    @Test
    void solveReproducesThePostedShipList() {
        assertEquals(0.187042D, FormEconomyCalibration
                .solveEnergyDrain(233, 120.0, 0.0), 1.0E-6,
                "saiyan-era row (posted 0.187)");
        assertEquals(0.623995D, FormEconomyCalibration
                .solveEnergyDrain(1132, 120.0, 0.0), 1.0E-6,
                "frieza-era row (posted 0.624)");
        assertEquals(1.882842D, FormEconomyCalibration
                .solveEnergyDrain(10122, 120.0, 0.0), 1.0E-6,
                "buu-era row (posted 1.883)");
        assertEquals(2.306379D, FormEconomyCalibration
                .solveEnergyDrain(35858, 120.0, 0.0), 1.0E-6,
                "GT-era row (posted 2.306)");
    }

    @Test
    void longTargetsClampToTheIntegerFloor() {
        double at300 = FormEconomyCalibration
                .solveEnergyDrain(71, 300.0, 0.0);
        double at120 = FormEconomyCalibration
                .solveEnergyDrain(71, 120.0, 0.0);
        assertEquals(at120, at300, EPS,
                "a net below 1 point/second is unreachable - the solve "
                        + "clamps, which is the tolerance band");
        assertEquals(126.5D, FormEconomyCalibration
                .achievedHold(71, 0.0, at300), EPS,
                "the achieved hold is the pool over one net point - well "
                        + "under the 300s target, honestly reported");
    }

    @Test
    void theRegenFloorDoesNotShortenHolds() {
        double uncapped = FormEconomyCalibration
                .solveEnergyDrain(71, 120.0, 0.0);
        double floored = FormEconomyCalibration
                .solveEnergyDrain(71, 120.0, 300.0);
        assertEquals(
                FormEconomyCalibration.achievedHold(71, 0.0, uncapped),
                FormEconomyCalibration.achievedHold(71, 300.0, floored),
                EPS,
                "the derivation reads the same floor the listeners apply");
    }

    @Test
    void solvedDrainsAreNeverPassivelySustainable() {
        for (int expectedEne : new int[] {71, 233, 1132, 3693, 10122, 35858}) {
            for (double fill : new double[] {0.0, 60.0, 300.0}) {
                double drain = FormEconomyCalibration
                        .solveEnergyDrain(expectedEne, 120.0, fill);
                double hold = FormEconomyCalibration
                        .achievedHold(expectedEne, fill, drain);
                assertFalse(Double.isInfinite(hold),
                        "ENE " + expectedEne + " fill " + fill
                                + " must stay finite - no passive forever");
            }
        }
    }

    @Test
    void kaiokenLevelsLandOnExactlyNTimesTheAnchorDrain() {
        double anchorPool = FormEconomyCalibration.pool(71);
        double base = FormEconomyCalibration.solveEnergyDrain(71, 120.0, 0.0);
        int baseDrain = FormEconomyCalibration.drain(base, anchorPool);
        for (java.util.Map.Entry<String, Integer> level
                : FormEconomyCalibration.KAIOKEN_LEVELS.entrySet()) {
            int multiple = level.getValue();
            double multiplier = FormEconomyCalibration
                    .kaiokenStackMultiplier(multiple,
                            FormEconomyCalibration.STACK_ANCHOR_MULTIPLIER);
            double composed = FormEconomyCalibration.stackedEnergy(base,
                    FormEconomyCalibration.STACK_ANCHOR_MULTIPLIER,
                    multiplier);
            assertEquals(multiple * baseDrain,
                    FormEconomyCalibration.drain(composed, anchorPool),
                    "kaioken " + level.getKey() + " must drain exactly "
                            + multiple + "x at the anchor (ruling: drain xN)");
        }
    }

    @Test
    void floorKnobZeroMeansStock() {
        assertEquals(19, FormEconomyCalibration.runtimeRegen(1132, 0.0),
                "zero floor is DMZ's raw formula: "
                        + "ceil((4 + 0.08 x 1132) / 5) = 19");
        assertEquals(1, FormEconomyCalibration.runtimeRegen(1132, 3600.0),
                "a floor slower than any pool still floors at one point "
                        + "per second");
    }

    @Test
    void theAnchorSplitMatchesTheApprovedFrame() {
        FormEconomyCalibration.AnchorStats classic =
                FormEconomyCalibration.anchorStats(71);
        assertEquals(71.0D, classic.vit(), EPS,
                "VIT shares ENE's 15 percent share");
        assertEquals(71.0D * 10.0D / 15.0D, classic.res(), EPS,
                "RES takes its 10 percent share");
        assertEquals(71.0D / 0.15D * 0.30D, classic.str(), EPS,
                "STR takes its 30 percent share");
        assertTrue(FormEconomyCalibration.anchorOffense(classic) > 0.0D);
    }

    @Test
    void theSecondaryRatiosAtTheClassicAnchor() {
        FormEconomyCalibration.AnchorStats classic =
                FormEconomyCalibration.anchorStats(71);
        double healthPool = FormEconomyCalibration.healthPool(71.0D);
        assertEquals(147.8D, healthPool, EPS,
                "20 + 1.8 x VIT at the classic anchor");
        assertEquals(1.0D, FormEconomyCalibration
                .secondaryRatio(classic, healthPool), EPS,
                "health's pool x 1.5 denominator keeps the ratio at 1");
        double staminaPool = FormEconomyCalibration.staminaPool(
                classic.res());
        assertEquals((20.0D + 71.0D * 10.0D / 15.0D) * 1.6D, staminaPool,
                EPS, "(20 + RES) x 1.6");
        assertTrue(FormEconomyCalibration.secondaryRatio(classic,
                staminaPool) > 1.0D,
                "the tighter stamina denominator lifts the ratio - the "
                        + "solve must include it");
    }

    @Test
    void theClassicHealthSolveLandsInTheBand() {
        FormEconomyCalibration.AnchorStats classic =
                FormEconomyCalibration.anchorStats(71);
        double pool = FormEconomyCalibration.healthPool(classic.vit());
        double regenRaw = FormEconomyCalibration.healthRegenRaw(
                classic.vit());
        double ratio = FormEconomyCalibration.secondaryRatio(classic, pool);

        double floored = FormEconomyCalibration.solveSecondaryDrain(pool,
                regenRaw, ratio, 120.0D, 300.0D, 10.0D);
        assertEquals(0.037317D, floored, EPS,
                "the runtime-scaled HP solve at the classic anchor "
                        + "(max(1, 40 x E) law, issue #8)");
        double flooredHold = FormEconomyCalibration
                .achievedSecondaryHold(floored, pool, regenRaw, ratio,
                        300.0D, 10.0D);
        assertTrue(flooredHold >= 100.0D && flooredHold <= 160.0D,
                "the integer band around 120, got " + flooredHold);

        double stock = FormEconomyCalibration.solveSecondaryDrain(pool,
                regenRaw, ratio, 120.0D, 0.0D, 10.0D);
        double stockHold = FormEconomyCalibration.achievedSecondaryHold(
                stock, pool, regenRaw, ratio, 0.0D, 10.0D);
        assertTrue(stockHold >= 100.0D && stockHold <= 160.0D,
                "with the floor off the regen coupling is part of the "
                        + "solve, got " + stockHold);
    }

    @Test
    void theStaminaSolveBeatsTheCoupledRegen() {
        FormEconomyCalibration.AnchorStats classic =
                FormEconomyCalibration.anchorStats(71);
        double pool = FormEconomyCalibration.staminaPool(classic.res());
        double regenRaw = FormEconomyCalibration.staminaRegenRaw(
                classic.vit(), classic.res());
        assertEquals(3.607D, regenRaw, EPS,
                "(12 + VIT x 0.045 + RES x 0.06) / 5");
        double ratio = FormEconomyCalibration.secondaryRatio(classic, pool);

        for (double fill : new double[] {0.0D, 300.0D}) {
            double solved = FormEconomyCalibration.solveSecondaryDrain(pool,
                    regenRaw, ratio, 120.0D, fill, 50.0D);
            double hold = FormEconomyCalibration.achievedSecondaryHold(
                    solved, pool, regenRaw, ratio, fill, 50.0D);
            assertTrue(hold >= 100.0D && hold <= 160.0D,
                    "fill " + fill + " must land in the band, got " + hold);
            assertTrue(solved > 0.0D,
                    "the solve is always positive - the pool-percent "
                            + "floor alone never reaches the target");
        }
    }

    @Test
    void theSkillLadderAnchorsX4BetweenTheSagas() {
        assertEquals(71, FormEconomyCalibration.skillEne(1),
                "skill 1 = the classic gate");
        assertEquals(233, FormEconomyCalibration.skillEne(2),
                "skill 2 = the saiyan gate");
        assertEquals(514, FormEconomyCalibration.skillEne(3),
                "kaioken x4 anchors between saiyan (233) and frieza "
                        + "(1132) - the geometric midpoint");
        assertTrue(FormEconomyCalibration.skillEne(3) > 233
                && FormEconomyCalibration.skillEne(3) < 1132,
                "strictly between the two sagas");
        assertEquals(10122, FormEconomyCalibration.skillEne(4));
        assertEquals(10122, FormEconomyCalibration.skillEne(5));
        assertNull(FormEconomyCalibration.skillEne(99),
                "levels outside the ladder resolve nowhere");
    }

    @Test
    void everyAnchorSolvesIntoTheBand() {
        for (int expectedEne : new int[] {71, 514, 1132, 10122}) {
            FormEconomyCalibration.AnchorStats stats =
                    FormEconomyCalibration.anchorStats(expectedEne);
            double healthPool = FormEconomyCalibration
                    .healthPool(stats.vit());
            double staminaPool = FormEconomyCalibration
                    .staminaPool(stats.res());
            double healthRatio = FormEconomyCalibration.secondaryRatio(
                    stats, healthPool);
            double staminaRatio = FormEconomyCalibration.secondaryRatio(
                    stats, staminaPool);
            for (double fill : new double[] {0.0D, 300.0D}) {
                assertBand(expectedEne, "health", fill, healthPool,
                        FormEconomyCalibration.healthRegenRaw(stats.vit()),
                        healthRatio, 10.0D);
                assertBand(expectedEne, "stamina", fill, staminaPool,
                        FormEconomyCalibration.staminaRegenRaw(stats.vit(),
                                stats.res()),
                        staminaRatio, 50.0D);
            }
        }
    }

    private static void assertBand(int expectedEne, String resource,
            double fill, double pool, double regenRaw, double ratio,
            double divisor) {
        double solved = FormEconomyCalibration.solveSecondaryDrain(pool,
                regenRaw, ratio, 120.0D, fill, divisor);
        double hold = FormEconomyCalibration.achievedSecondaryHold(solved,
                pool, regenRaw, ratio, fill, divisor);
        assertTrue(hold >= 100.0D && hold <= 160.0D,
                resource + " at ENE " + expectedEne + ", fill " + fill
                        + " must land in the band, got " + hold);
    }
}
