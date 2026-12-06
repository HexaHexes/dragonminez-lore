package org.bitwisemadness.dragonminezlore.scaling;

//? if forge {
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Pins the admission matrix of the natural-spawn scaler (issue #15): both
 * tickets qualify - the phase-1 natural marker and Apotheosis's boss flag
 * (bosses bypass {@code FinalizeSpawn}) - while scaled-once entities and
 * quest fighters are always refused.
 */
class NaturalSpawnScalerTest {

    @Test
    void naturalMarkerAdmits() {
        assertTrue(NaturalSpawnScaler.admits(false, true, false, false),
                "a phase-1 marker is the normal ticket");
    }

    @Test
    void apothBossFlagAdmitsWithoutAMarker() {
        assertTrue(NaturalSpawnScaler.admits(false, false, true, false),
                "bosses never fire FinalizeSpawn - their flag is the ticket");
    }

    @Test
    void scaledOnceIsRefused() {
        assertFalse(NaturalSpawnScaler.admits(true, true, true, false),
                "never scale the same entity twice");
    }

    @Test
    void questFighterIsRefusedEvenWithBossFlag() {
        assertFalse(NaturalSpawnScaler.admits(false, false, true, true),
                "quest fighters keep their fixed values - owner ruling");
    }

    @Test
    void unmarkedNonBossIsRefused() {
        assertFalse(NaturalSpawnScaler.admits(false, false, false, false),
                "eggs, spawners and commands carry no ticket");
    }
}
//?}
