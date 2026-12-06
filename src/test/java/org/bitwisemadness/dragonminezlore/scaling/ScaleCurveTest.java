package org.bitwisemadness.dragonminezlore.scaling;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Pins the natural-spawn curve (issue #8 / W2): one step per tenfold past
 * the baseline - the same read as the lightmans drop curve - clamped into
 * [floor, ceiling] with the ceiling winning any conflict, and degenerate
 * anchors resolving to x1.0 before the clamp.
 */
class ScaleCurveTest {

    private static final double EPSILON = 1.0E-9;

    @Test
    void anchorAtBaselineIsStock() {
        assertEquals(1.0D, ScaleCurve.multiplier(100.0D, 100.0D, 1.0D, 1.0D,
                100.0D), EPSILON, "the baseline maps to x1.0");
    }

    @Test
    void eachTenfoldGainsOneStep() {
        assertEquals(2.0D, ScaleCurve.multiplier(1_000.0D, 100.0D, 1.0D, 1.0D,
                100.0D), EPSILON, "x2 at tenfold the baseline");
        assertEquals(3.0D, ScaleCurve.multiplier(10_000.0D, 100.0D, 1.0D, 1.0D,
                100.0D), EPSILON, "x3 at a hundredfold");
        assertEquals(5.0D, ScaleCurve.multiplier(1_000_000.0D, 100.0D, 1.0D,
                1.0D, 100.0D), EPSILON, "x5 at a million battle power");
    }

    @Test
    void stepScalesTheGain() {
        assertEquals(1.5D, ScaleCurve.multiplier(1_000.0D, 100.0D, 0.5D, 1.0D,
                100.0D), EPSILON, "a half step halves the gain");
    }

    @Test
    void clampsAtTheCeiling() {
        assertEquals(100.0D, ScaleCurve.multiplier(1.0E120D, 100.0D, 1.0D, 1.0D,
                100.0D), EPSILON, "the ceiling holds no matter the anchor");
    }

    @Test
    void clampsAtTheFloor() {
        assertEquals(1.0D, ScaleCurve.multiplier(1.0D, 100.0D, 1.0D, 1.0D,
                100.0D), EPSILON, "below the baseline the floor holds");
        assertEquals(1.5D, ScaleCurve.multiplier(10.0D, 100.0D, 1.0D, 1.5D,
                100.0D), EPSILON, "a raised floor lifts weak anchors");
    }

    @Test
    void ceilingWinsAConflictWithTheFloor() {
        assertEquals(4.0D, ScaleCurve.multiplier(1_000_000.0D, 100.0D, 1.0D,
                10.0D, 4.0D), EPSILON, "documented: the ceiling resolves it");
    }

    @Test
    void degenerateAnchorsReadAsStock() {
        assertEquals(1.0D, ScaleCurve.multiplier(0.0D, 100.0D, 1.0D, 1.0D,
                100.0D), EPSILON, "a zero anchor cannot divide");
        assertEquals(1.0D, ScaleCurve.multiplier(-5.0D, 100.0D, 1.0D, 1.0D,
                100.0D), EPSILON, "a negative anchor cannot exist");
        assertEquals(1.0D, ScaleCurve.multiplier(Double.NaN, 100.0D, 1.0D,
                1.0D, 100.0D), EPSILON, "NaN resolves to the baseline");
        assertTrue(ScaleCurve.multiplier(Double.POSITIVE_INFINITY, 100.0D,
                1.0D, 1.0D, 100.0D) <= 100.0D, "infinity clamps to the ceiling");
    }
}
