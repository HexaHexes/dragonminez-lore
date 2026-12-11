package org.bitwisemadness.dragonminezlore.api;

//? if forge {

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import org.bitwisemadness.dragonminezlore.config.ServerConfig;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * Pins the boss stat lookup contract (issue #48 / apotheosis#3 W3.1):
 * the signed disposition is the single source - every {@code pl} row
 * is served through the ruled half-up mapping ({@code health = floor
 * (PL / 2 + 0.5)}, {@code melee = ki = floor(PL / 20 + 0.5)}), the one
 * owner-ruled boss-surface override ships <b>both</b> boss variants,
 * and unknown ids return null so the caller falls back to DEFAULT.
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

    /** The signed disposition rows off the test classpath. */
    private static Map<String, JsonObject> disposition() {
        try (InputStream stream = BossStatLookupTest.class
                .getResourceAsStream(
                        "/data/dragonminez_lore/mob_disposition.json")) {
            String text = new String(stream.readAllBytes(),
                    StandardCharsets.UTF_8);
            return JsonParser.parseString(text).getAsJsonObject().entrySet()
                    .stream().filter(e -> e.getValue().isJsonObject())
                    .collect(java.util.stream.Collectors.toMap(
                            Map.Entry::getKey,
                            e -> e.getValue().getAsJsonObject()));
        } catch (Exception failure) {
            throw new AssertionError("the signed disposition must load",
                    failure);
        }
    }

    @Test
    void everySignedPowerLevelIsServed() {
        int served = 0;
        for (Map.Entry<String, JsonObject> row : disposition().entrySet()) {
            if (!row.getValue().has("pl")) {
                continue;
            }
            String id = row.getKey();
            double rowPl = row.getValue().get("pl").getAsDouble();
            // The owner override (broly) serves as the primary - the
            // signed row still ships as a variant below.
            double pl = BossStatLookup.powerLevelFor(id);
            double[] stats = BossStatLookup.statFor(id);
            assertTrue(stats != null, id + " must be served (W3.1: the "
                    + "disposition is the rule, no id may miss the table)");
            assertTrue(BossStatLookup.variantsFor(id).contains(rowPl),
                    id + " ships its signed mob row as a variant");
            assertEquals(Math.floor(pl / 2.0D + 0.5D), stats[0], 0.0,
                    id + " health = half-up 0.5 x PL");
            assertEquals(Math.floor(pl / 20.0D + 0.5D), stats[1], 0.0,
                    id + " melee = half-up 0.05 x PL");
            assertEquals(stats[1], stats[2], 0.0, id + " ki = melee");
            served++;
        }
        assertTrue(served >= 476,
                "the signed PL rows all resolve, got " + served);
        assertTrue(BossStatLookup.statFor("dragonminez:robot1") != null,
                "the 26 dmz_extra boss ids are served (the old gap)");
        assertTrue(BossStatLookup.statFor("dragonminez:bandit") != null,
                "the overworld extra bosses are served");
    }

    @Test
    void bothBrolyPlsShipAsBossVariants() {
        List<Double> variants = BossStatLookup.variantsFor(
                "dragonminez:saga_broly_lssj");
        assertEquals(2, variants.size(),
                "the boss ruling and the mob row both ship");
        assertEquals(5.0e9, variants.get(0), 0.0,
                "primary = the boss-surface ruling");
        assertEquals(1.4e9, variants.get(1), 0.0,
                "the signed mob row ships alongside");
        assertArrayEquals(new double[] {2.5e9, 2.5e8, 2.5e8},
                BossStatLookup.statFor("dragonminez:saga_broly_lssj"),
                "statFor serves the primary (boss ruling)");
        assertEquals(1, BossStatLookup.variantsFor(
                "dragonminez:saga_raditz").size(),
                "ids without an override carry their single signed PL");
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
        assertNull(BossStatLookup.powerLevelFor("minecraft:zombie"),
                "no signed row, no power level");
        assertTrue(BossStatLookup.variantsFor(null).isEmpty(),
                "a null id has no variants");
        assertTrue(BossStatLookup.variantsFor(
                "minecraft:zombie").isEmpty(),
                "an unknown id has no variants");
    }
}
//?}
