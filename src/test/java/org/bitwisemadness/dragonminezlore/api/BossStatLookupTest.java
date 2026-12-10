package org.bitwisemadness.dragonminezlore.api;

//? if forge {

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.electronwill.nightconfig.core.CommentedConfig;
import org.bitwisemadness.dragonminezlore.config.ServerConfig;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * Pins the boss stat lookup contract (issue #48 / apotheosis#8): every
 * id in apotheosis's {@code bossStats.*} table is served (23 classic +
 * 32 Sparking = 55), the triple follows the ruled mapping
 * (health = 0.5 x PL, melee = ki = 0.05 x PL), and unknown ids return
 * null so the caller falls back to DEFAULT. W1 (issue #8): the knobs
 * and the shared compression ride along - at their shipped defaults
 * (compression 1.0, knobs 1.0) the triple is the exact ruled mapping.
 */
class BossStatLookupTest {

    /** Loads the W1 knobs at their shipped defaults, as a boot would. */
    @BeforeAll
    static void loadKnobs() {
        CommentedConfig config =
                com.electronwill.nightconfig.toml.TomlFormat.newConfig();
        config.set(ServerConfig.FORM_COMPRESSION_KEY, 1.0D);
        config.set(ServerConfig.ENEMY_TANKY_MULTIPLIER_KEY, 1.0D);
        config.set(ServerConfig.ENEMY_DAMAGE_MULTIPLIER_KEY, 1.0D);
        ServerConfig.SPEC.setConfig(config);
    }

    @Test
    void everyApotheosisBossIdIsServed() {
        assertEquals(55, BossStatLookup.POWER_LEVELS.size(),
                "23 absorbed dragonminez ids + the 32 Sparking roster");
        assertTrue(BossStatLookup.POWER_LEVELS.keySet().stream()
                .allMatch(id -> id.startsWith("dragonminez:")
                        || id.startsWith("dmzsparking:")),
                "only the two boss namespaces");
        assertTrue(BossStatLookup.POWER_LEVELS.containsKey(
                "dragonminez:saga_raditz"), "the classic ladder ships");
        assertTrue(BossStatLookup.POWER_LEVELS.containsKey(
                "dmzsparking:saga_u11_kahseral"),
                "the expansion-capture anchor ships");
    }

    @Test
    void theTripleFollowsTheRuledMapping() {
        BossStatLookup.POWER_LEVELS.forEach((id, powerLevel) -> {
            double[] stats = BossStatLookup.statFor(id);
            assertEquals(3, stats.length, id + " is a triple");
            assertEquals(powerLevel * 0.5D, stats[0], 0.0,
                    id + " health = 0.5 x PL");
            assertEquals(powerLevel * 0.05D, stats[1], 0.0,
                    id + " melee = 0.05 x PL");
            assertEquals(powerLevel * 0.05D, stats[2], 0.0,
                    id + " ki = 0.05 x PL");
        });
    }

    @Test
    void theAnchorsMatchTheDocumentedRows() {
        assertArrayEquals(new double[] {750.0D, 75.0D, 75.0D},
                BossStatLookup.statFor("dragonminez:saga_raditz"),
                "raditz at PL 1500 (power_levels.md)");
        assertArrayEquals(new double[] {7.0e12, 7.0e11, 7.0e11},
                BossStatLookup.statFor("dmzsparking:saga_jiren_fp"),
                "the ToP final boss at PL 1.4e13 (issue #9)");
        assertArrayEquals(new double[] {5.0e21, 5.0e20, 5.0e20},
                BossStatLookup.statFor("dmzsparking:saga_beerus"),
                "Beerus at PL 1e22 (the Confidence-#1 row)");
        assertArrayEquals(new double[] {6.0e9, 6.0e8, 6.0e8},
                BossStatLookup.statFor("dmzsparking:saga_tk_kefla"),
                "Kefla at the approved 12B base reading");
    }

    @Test
    void unknownIdsReturnNullForTheFallback() {
        assertNull(BossStatLookup.statFor("minecraft:zombie"),
                "vanilla ids fall back to DEFAULT");
        assertNull(BossStatLookup.statFor("dmzsparking:not_a_boss"),
                "unknown Sparking ids fall back to DEFAULT");
        assertNull(BossStatLookup.statFor(null),
                "a null id is not this table's business");
    }
}
//?}
