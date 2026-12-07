package org.bitwisemadness.dragonminezlore.patch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Pins the hits-to-kill calibration math (issue #27): the warrior anchor
 * derives the approved design values (parity ratio 8.33, parity value
 * ~0.715 at target 8), the round-trip hits-to-kill equals the knob at
 * every tested target, the mirrors of DMZ's VIT curve and DR hyperbola
 * reproduce DMZ's own numbers, and unreachable targets clamp instead of
 * producing nonsense.
 */
class HitsToKillCalibrationTest {

    /** The approved anchor: warrior scalings from the live config. */
    private static HitsToKillCalibration.Inputs warrior(double target) {
        return new HitsToKillCalibration.Inputs(target, 0.24D, 1.8D, 7.2D,
                100000.0D, 1000000.0D, 0.88D, 0.5D, 0.015D, 0.05D, 0.8D);
    }

    /**
     * Reconstructs hits-to-kill at the anchor from a derived result - the
     * inverse of the calibration's own solve.
     *
     * @param inputs the calibration inputs
     * @param result the derived result
     * @return hits-to-kill at stat parity
     */
    private static double hits(HitsToKillCalibration.Inputs inputs,
            HitsToKillCalibration.Result result) {
        double flat = HitsToKillCalibration.flatDefense(inputs);
        double after = HitsToKillCalibration.afterAbsorb(inputs, flat);
        double reduction = HitsToKillCalibration.baseDamageReduction(flat,
                inputs);
        double health = HitsToKillCalibration.referenceHealth(inputs);
        return health
                / (after * (1.0D - reduction) * (1.0D - result.parityValue()));
    }

    @Test
    void theWarriorAnchorDerivesTheApprovedDesignValues() {
        HitsToKillCalibration.Result result = HitsToKillCalibration
                .calibrate(warrior(8.0D));

        assertEquals(100.0D / 12.0D, result.parityRatio(), 1.0E-9,
                "parity ratio = stats / flat defense");
        assertEquals(0.715D, result.parityValue(), 0.001D,
                "the approved parity value at target 8");
        assertEquals(result.parityRatio() * 4.0D, result.zeroRatio(), 1.0E-9,
                "zero ratio = 4x the parity ratio");
        assertEquals(result.parityValue() + 0.05D, result.cap(), 1.0E-9,
                "cap carries the +0.05 margin");
    }

    @Test
    void theRoundTripHitsToKillEqualsTheKnob() {
        for (double target : new double[] {3.0D, 8.0D, 20.0D}) {
            HitsToKillCalibration.Inputs inputs = warrior(target);
            assertEquals(target, hits(inputs,
                    HitsToKillCalibration.calibrate(inputs)), 1.0E-6,
                    "target " + target + " must round-trip exactly");
        }
    }

    @Test
    void theMirrorsReproduceDmzNumbers() {
        HitsToKillCalibration.Inputs inputs = warrior(8.0D);
        assertEquals(200.00018D, HitsToKillCalibration.referenceHealth(inputs),
                1.0E-5, "DMZ's VIT curve at all-stats-100 (research-recorded)");
        assertEquals(12.0D / 3612.0D,
                HitsToKillCalibration.baseDamageReduction(12.0D, inputs),
                1.0E-12, "DMZ's DR hyperbola at the anchor (research-recorded)");
    }

    @Test
    void unreachableTargetsClampToTheAchievableFloor() {
        HitsToKillCalibration.Result result = HitsToKillCalibration
                .calibrate(warrior(1.0D));

        assertEquals(0.0D, result.parityValue(), 0.0D,
                "a target below the mitigation floor clamps, never goes negative");
        assertEquals(0.05D, result.cap(), 1.0E-9);
        assertTrue(hits(warrior(1.0D), result) > 1.0D,
                "the achievable hits must stay above the impossible target");
    }

    @Test
    void nonPositiveInputsAreRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> HitsToKillCalibration.calibrate(warrior(0.0D)));
        assertThrows(IllegalArgumentException.class,
                () -> HitsToKillCalibration.calibrate(
                        new HitsToKillCalibration.Inputs(8.0D, 0.0D, 1.8D,
                                7.2D, 100000.0D, 1000000.0D, 0.88D, 0.5D,
                                0.015D, 0.05D, 0.8D)));
    }
}
