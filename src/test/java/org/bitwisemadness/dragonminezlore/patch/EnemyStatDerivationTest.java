package org.bitwisemadness.dragonminezlore.patch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Pins the enemy stat derivation (issue #8 / W1): the shared
 * compression curve (identity at 1.0, SSJ3 anchor immobile, ordering
 * preserved, the god-era explosion tamed), the owner-ruled triple with
 * its {@code BP = PL} identity and half-up rounding, the two knobs as
 * a pure overlay, and the transform-ratio preservation.
 */
class EnemyStatDerivationTest {

    @Test
    void compressionIsTheExactIdentityAtOne() {
        for (double pl : new double[] {100.0D, 23000.0D, 1500.0D,
                1.4e12D, 5.0e21D}) {
            assertEquals(pl, EnemyStatDerivation.compress(pl, 1.0D),
                    0.0D, "r = 1 is the full canon push for PL " + pl);
        }
    }

    @Test
    void theAnchorNeverMovesAndTheTopCompresses() {
        assertEquals(28000000000.0D,
                EnemyStatDerivation.compress(28000000000.0D, 0.5D),
                0.0D, "at or below SSJ3 never moves");
        assertEquals(100.0D, EnemyStatDerivation.compress(100.0D, 0.5D),
                0.0D, "early arcs stay canon at any ratio");
        double top = EnemyStatDerivation.compress(5.0e21D, 0.5D);
        assertTrue(top < 5.0e21D && top > 28000000000.0D,
                "the top compresses toward the anchor, never past it");
        assertEquals(1.1832e16D, top, 1.0e12D,
                "half compression: 5e21 -> ~1.18e16 (the posted spec)");
        double mid = EnemyStatDerivation.compress(1.4e12D, 0.75D);
        assertTrue(mid < 1.4e12D && mid > 28000000000.0D,
                "the god era compresses but stays ordered");
        assertTrue(mid < top,
                "ordering survives the curve at every ratio");
    }

    @Test
    void theTripleSatisfiesBpEqualsPl() {
        double[][] cases = {
            {100.0D, 50.0D, 5.0D},
            {1500.0D, 750.0D, 75.0D},
            {23000.0D, 11500.0D, 1150.0D},
            {101.0D, 51.0D, 5.0D},
            {10.0D, 5.0D, 1.0D},
        };
        for (double[] row : cases) {
            double[] triple = EnemyStatDerivation.triple(row[0]);
            assertEquals(row[1], triple[0], 0.0D, "health of " + row[0]);
            assertEquals(row[2], triple[1], 0.0D, "melee of " + row[0]);
            assertEquals(row[2], triple[2], 0.0D, "ki of " + row[0]);
            double bp = triple[0] + 5.0D * triple[1]
                    + 5.0D * triple[2];
            assertTrue(Math.abs(bp - row[0]) <= 6.0D,
                    "BP = PL within the docs' rounding tolerance for "
                            + row[0] + " (got " + bp + ")");
        }
        double[] tiny = EnemyStatDerivation.triple(1.0D);
        assertEquals(1.0D, tiny[0], 0.0D, "minimum 1 health");
        assertEquals(1.0D, tiny[1], 0.0D, "minimum 1 offense");
    }

    @Test
    void theIdentityHoldsThroughCompression() {
        double compressed = EnemyStatDerivation.compress(5.0e21D, 0.5D);
        double[] triple = EnemyStatDerivation.triple(compressed);
        double bp = triple[0] + 5.0D * triple[1] + 5.0D * triple[2];
        assertTrue(Math.abs(bp - compressed) <= 6.0D,
                "BP = the compressed PL (the effective PL), pre-knob");
    }

    @Test
    void theKnobsAreAPureOverlay() {
        double[] triple = EnemyStatDerivation.triple(23000.0D);
        double[] knobbed = EnemyStatDerivation.knobs(triple, 2.0D,
                1.5D);
        assertEquals(23000.0D, triple[0] + 5 * triple[1] + 5 * triple[2],
                6.0D, "the identity is checked before the knobs");
        assertEquals(23000.0D, knobbed[0], 0.0D, "tanky 2x health");
        assertEquals(1725.0D, knobbed[1], 0.0D, "damage 1.5x melee");
        assertEquals(1725.0D, knobbed[2], 0.0D, "damage 1.5x ki");
        double[] plain = EnemyStatDerivation.derive(23000.0D, 1.0D,
                1.0D, 1.0D);
        assertEquals(11500.0D, plain[0], 0.0D,
                "knobs at 1.0 = as-derived");
    }

    @Test
    void transformKeepsTheStockRatio() {
        assertEquals(225.0D,
                EnemyStatDerivation.transformed(150.0D, 100.0D, 150.0D),
                1.0E-9D, "the x1.5 stock transform survives");
        assertEquals(150.0D,
                EnemyStatDerivation.transformed(150.0D, 0.0D, 999.0D),
                0.0D, "no stock base -> the base itself");
        assertEquals(100.0D,
                EnemyStatDerivation.transformed(100.0D, 100.0D, 100.0D),
                1.0E-9D, "the tamagami-style 1:1 transform stays 1:1");
    }
}
