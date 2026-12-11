package org.bitwisemadness.dragonminezlore.scaling;

//? if forge {
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.toml.TomlFormat;
import net.minecraft.world.entity.MobSpawnType;
import org.bitwisemadness.dragonminezlore.config.ServerConfig;
import org.junit.jupiter.api.Test;

/**
 * Pins the admission matrix of the spawn scaler (issue #15): both
 * natural-spawn tickets qualify - the phase-1 marker and Apotheosis's
 * boss flag (bosses bypass {@code FinalizeSpawn}) - while scaled-once
 * entities and quest fighters are always refused; plus the issue #36
 * rulings - the zone-foe ticket, the one law with its hard cap, and the
 * {@code scaleMobLabel} knob with its validator.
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

    @Test
    void naturalAndStructureSpawnsCarryTheTicket() {
        assertTrue(NaturalSpawnScaler.carriesTheNaturalTicket(
                MobSpawnType.NATURAL), "biome spawns are world content");
        assertTrue(NaturalSpawnScaler.carriesTheNaturalTicket(
                MobSpawnType.STRUCTURE),
                "raid/structure crews (bandits, RR soldiers, robots) - "
                        + "the owner's unscaled-mobs report, issue #8");
        assertFalse(NaturalSpawnScaler.carriesTheNaturalTicket(
                MobSpawnType.SPAWN_EGG), "player-caused spawns stay out");
        assertFalse(NaturalSpawnScaler.carriesTheNaturalTicket(
                MobSpawnType.SPAWNER), "spawner blocks stay out");
        assertFalse(NaturalSpawnScaler.carriesTheNaturalTicket(
                MobSpawnType.COMMAND), "commands stay out");
        assertFalse(NaturalSpawnScaler.carriesTheNaturalTicket(
                MobSpawnType.EVENT), "events stay out");
    }

    @Test
    void partyModesResolveTheAnchor() {
        java.util.List<Double> party = java.util.List.of(100.0D, 300.0D,
                200.0D);
        assertEquals(100.0D, NaturalSpawnScaler.modeValue("NEAREST", 100.0D,
                party), 1.0E-9D, "NEAREST keeps the closest player");
        assertEquals(200.0D, NaturalSpawnScaler.modeValue("AVERAGE", 100.0D,
                party), 1.0E-9D, "AVERAGE reads the party mean");
        assertEquals(300.0D, NaturalSpawnScaler.modeValue("STRONGEST",
                100.0D, party), 1.0E-9D, "STRONGEST reads the party best");
        assertEquals(150.0D, NaturalSpawnScaler.modeValue("NEAREST_AVERAGE",
                100.0D, party), 1.0E-9D,
                "the hybrid blends 50/50 with the closest player");
        assertEquals(200.0D, NaturalSpawnScaler.modeValue(
                "NEAREST_STRONGEST", 100.0D, party), 1.0E-9D);
        assertEquals(100.0D, NaturalSpawnScaler.modeValue("anything-else",
                100.0D, party), 1.0E-9D, "an unknown mode falls back");

        java.util.List<Double> solo = java.util.List.of(100.0D);
        assertEquals(100.0D, NaturalSpawnScaler.modeValue("AVERAGE", 100.0D,
                solo), 1.0E-9D, "solo degrades to the nearest player");
        assertEquals(100.0D, NaturalSpawnScaler.modeValue("STRONGEST",
                100.0D, solo), 1.0E-9D);
        assertEquals(100.0D, NaturalSpawnScaler.modeValue(
                "NEAREST_STRONGEST", 100.0D, solo), 1.0E-9D);
    }

    @Test
    void partyBonusComposesAndCaps() {
        assertEquals(1.0D, NaturalSpawnScaler.partyBonus(1, 0.10D, 2.5D),
                1.0E-9D, "solo play is exactly x1");
        assertEquals(1.0D, NaturalSpawnScaler.partyBonus(4, 0.0D, 2.5D),
                1.0E-9D, "0 = off");
        assertEquals(1.2D, NaturalSpawnScaler.partyBonus(3, 0.10D, 2.5D),
                1.0E-9D, "+10% per extra member beyond the first");
        assertEquals(2.5D, NaturalSpawnScaler.partyBonus(30, 0.10D, 2.5D),
                1.0E-9D, "the absorbed cap holds");
        assertEquals(1.0D, NaturalSpawnScaler.partyBonus(0, 0.10D, 2.5D),
                1.0E-9D, "an empty party never drops below x1");
    }

    // --- issue #36: the zone ticket, the law, the label ------------------

    @Test
    void zoneTagIsTheThirdTicket() {
        assertTrue(NaturalSpawnScaler.admitsZone(false, true, false),
                "an openworld foe's tag queues the deferred pass");
    }

    @Test
    void scaledZoneFoeIsRefused() {
        assertFalse(NaturalSpawnScaler.admitsZone(true, true, false),
                "never scale the same entity twice");
    }

    @Test
    void questFighterZoneTagIsRefused() {
        assertFalse(NaturalSpawnScaler.admitsZone(false, true, true),
                "quest fighters keep their fixed values - owner ruling");
    }

    @Test
    void untaggedEntityIsNoZoneFoe() {
        assertFalse(NaturalSpawnScaler.admitsZone(false, false, false),
                "only DMZ Sparking's tag opens the zone ticket");
    }

    @Test
    void theLawFollowsTheCurveBelowTheCap() {
        assertEquals(300.0D, NaturalSpawnScaler.scaled(100.0D, 3.0D, 1000.0D),
                "below the cap the curve decides");
    }

    @Test
    void theLawNeverExceedsTheCapMultiple() {
        assertEquals(100000.0D,
                NaturalSpawnScaler.scaled(100.0D, 5000.0D, 1000.0D),
                "the cap is the absolute ceiling on the original's multiple");
    }

    @Test
    void theLawKeepsTheStockValueAtX1() {
        assertEquals(100.0D, NaturalSpawnScaler.scaled(100.0D, 1.0D, 1000.0D),
                "x1 is the original");
    }

    @Test
    void theLawScalesDownToo() {
        assertEquals(50.0D, NaturalSpawnScaler.scaled(100.0D, 0.5D, 1000.0D),
                "a floor below 1 scales down, the cap never lifts it");
    }

    /** Loads this mod's spec with synthetic scaling values, as a boot would. */
    private static void loadScaling(int statCap, String label) {
        CommentedConfig config = TomlFormat.newConfig();
        config.set(ServerConfig.SCALE_STAT_CAP_KEY, statCap);
        config.set(ServerConfig.SCALE_MOB_LABEL_KEY, label);
        ServerConfig.SPEC.setConfig(config);
    }

    @Test
    void scalingKnobsReadBack() {
        loadScaling(250, "ALWAYS");

        assertEquals(250, ServerConfig.scaleStatCap(),
                "the cap knob must read back what was configured");
        assertEquals("ALWAYS", ServerConfig.scaleMobLabel(),
                "the label knob must read back what was configured");
    }

    @Test
    void unrecognisedLabelIsRepairedToTheDefault() {
        loadScaling(1000, "banana");

        assertEquals("OPENWORLD", ServerConfig.scaleMobLabel(),
                "the spec must repair an invalid value to the default");
    }
}
//?}
