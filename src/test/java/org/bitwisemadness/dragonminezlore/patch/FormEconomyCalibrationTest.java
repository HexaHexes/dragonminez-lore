package org.bitwisemadness.dragonminezlore.patch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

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
        assertEquals(9, FormEconomyCalibration.SAGA_ENE.size(),
                "nine saga gates from classic to GT");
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
}
