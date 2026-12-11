package org.bitwisemadness.dragonminezlore.patch;

//? if forge {
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.HashMap;
import java.util.Map;
import org.bitwisemadness.dragonminezlore.config.ServerConfig;
import org.junit.jupiter.api.Test;

/**
 * Pins the W1 mob-stat correction (issue #8): the layer-2 entities
 * pass (derived retunes, keep-stance additions, present-keep
 * preservation), the layer-3 quest pass (derived KILL objectives,
 * transform-ratio preservation, {@code #} placeholders untouched, the
 * typo fix, excluded ids never rewritten, statless KILL objectives
 * gain stats), the knob composition, the signed 618-row resource, the
 * vanilla Option A pass (raw harvested triples through the knobs
 * only, the 35-row resource), the gate, and idempotence.
 */
class PatchMobStatsTest {

    /** Loads this mod's spec with the W1 knobs, as a boot would. */
    private static void loadConfig(boolean patch) {
        CommentedConfig config = TomlFilePatch.newConfig();
        config.set(ServerConfig.PATCH_MOB_STATS_KEY, patch);
        config.set(ServerConfig.FORM_COMPRESSION_KEY, 1.0D);
        config.set(ServerConfig.ENEMY_TANKY_MULTIPLIER_KEY, 1.0D);
        config.set(ServerConfig.ENEMY_DAMAGE_MULTIPLIER_KEY, 1.0D);
        ServerConfig.SPEC.setConfig(config);
    }

    private static PatchMobStats.Context context(double ratio,
            double tanky, double damage) {
        return new PatchMobStats.Context(ratio, tanky, damage,
                new java.util.HashSet<>(), new java.util.HashSet<>());
    }

    private static PatchMobStats.Context context() {
        return context(1.0D, 1.0D, 1.0D);
    }

    /** A minimal signed disposition for the fixtures. */
    private static Map<String, JsonObject> disposition() {
        Map<String, JsonObject> rows = new HashMap<>();
        rows.put("dragonminez:newpl",
                JsonParser.parseString("{\"pl\":23000}").getAsJsonObject());
        rows.put("dragonminez:existing_pl",
                JsonParser.parseString("{\"pl\":1500}").getAsJsonObject());
        rows.put("dragonminez:existing_keep", JsonParser.parseString(
                "{\"keep\":[100,0,0],\"src\":\"test\"}")
                .getAsJsonObject());
        rows.put("dmzsparking:newkeep", JsonParser.parseString(
                "{\"keep\":[200,20,0],\"src\":\"test\"}")
                .getAsJsonObject());
        rows.put("dragonminez:questpl",
                JsonParser.parseString("{\"pl\":23000}").getAsJsonObject());
        rows.put("dragonminez:questexcluded", JsonParser.parseString(
                "{\"keep\":[100,0,0],\"src\":\"test\"}")
                .getAsJsonObject());
        rows.put("#dragonminez:disabled",
                JsonParser.parseString("{\"pl\":999999}")
                .getAsJsonObject());
        rows.put("dmzsparking:saga_u2_roasie",
                JsonParser.parseString("{\"pl\":42000}")
                .getAsJsonObject());
        return rows;
    }

    private static String entitiesFixture() {
        return "{ \"configVersion\": \"2.2.1\","
                + " \"defaultEntityStats\": {"
                + "  \"dragonminez:existing_keep\":"
                + "   {\"health\":50,\"meleeDamage\":5,\"kiDamage\":0},"
                + "  \"dragonminez:existing_pl\":"
                + "   {\"health\":1,\"meleeDamage\":1,\"kiDamage\":1}"
                + " } }";
    }

    @Test
    void theEntitiesPassWritesDerivedRetunesAndKeepStance() {
        JsonObject root = JsonParser.parseString(entitiesFixture())
                .getAsJsonObject();
        PatchMobStats.Context context = context();

        assertTrue(PatchMobStats.correctEntities(root, disposition(),
                context), "the fixture differs from the signed values");

        JsonObject stats = root.getAsJsonObject("defaultEntityStats");
        JsonObject added = stats.getAsJsonObject("dragonminez:newpl");
        assertEquals(11500.0D, added.get("health").getAsDouble(), 0.0D,
                "derived from PL 23000");
        assertEquals(1150.0D, added.get("meleeDamage").getAsDouble(),
                0.0D);
        assertEquals(1150.0D, added.get("kiDamage").getAsDouble(), 0.0D);
        JsonObject retuned = stats.getAsJsonObject(
                "dragonminez:existing_pl");
        assertEquals(750.0D, retuned.get("health").getAsDouble(), 0.0D,
                "a present PL id is retuned");
        JsonObject kept = stats.getAsJsonObject(
                "dragonminez:existing_keep");
        assertEquals(50.0D, kept.get("health").getAsDouble(), 0.0D,
                "a present keep id is NEVER overwritten by a stance "
                        + "guess (its tuned value stands)");
        JsonObject addedKeep = stats.getAsJsonObject(
                "dmzsparking:newkeep");
        assertEquals(200.0D, addedKeep.get("health").getAsDouble(),
                0.0D, "an absent keep id gains its stance entry");
        assertEquals(20.0D, addedKeep.get("meleeDamage").getAsDouble(),
                0.0D);
        assertEquals(disposition().size(), context.seen().size(),
                "every disposition id is accounted for");
        assertFalse(PatchMobStats.correctEntities(root, disposition(),
                context()), "idempotent");
    }

    @Test
    void theKnobsComposeOnTheEntityWrites() {
        JsonObject root = JsonParser.parseString(entitiesFixture())
                .getAsJsonObject();
        PatchMobStats.correctEntities(root, disposition(),
                context(1.0D, 2.0D, 1.5D));
        JsonObject added = root.getAsJsonObject("defaultEntityStats")
                .getAsJsonObject("dragonminez:newpl");
        assertEquals(23000.0D, added.get("health").getAsDouble(), 0.0D,
                "tanky 2x on the derived 11500");
        assertEquals(1725.0D, added.get("meleeDamage").getAsDouble(),
                0.0D, "damage 1.5x on the derived 1150");
    }

    @Test
    void compressionFlowsThroughTheEntityWrites() {
        JsonObject root = JsonParser.parseString(entitiesFixture())
                .getAsJsonObject();
        // r = 0.5 on PL 1500: below the SSJ3 anchor - unchanged
        PatchMobStats.correctEntities(root, disposition(),
                context(0.5D, 1.0D, 1.0D));
        JsonObject retuned = root.getAsJsonObject("defaultEntityStats")
                .getAsJsonObject("dragonminez:existing_pl");
        assertEquals(750.0D, retuned.get("health").getAsDouble(), 0.0D,
                "PL 1500 is at or below the anchor - compression "
                        + "never moves it");
    }

    @Test
    void theQuestPassDerivesAndKeepsTransformRatios() {
        JsonObject root = JsonParser.parseString("{ \"id\": 5,"
                + " \"objectives\": ["
                + "  {\"type\":\"KILL\",\"entity\":"
                + "   \"dragonminez:questpl\",\"health\":6800,"
                + "   \"meleeDamage\":250,\"kiDamage\":280,"
                + "   \"TransformHealth\":10200,"
                + "   \"TransformMeleeDamage\":375,"
                + "   \"TransformKiDamage\":420},"
                + "  {\"type\":\"KILL\",\"entity\":"
                + "   \"dragonminez:questexcluded\",\"health\":77,"
                + "   \"meleeDamage\":8,\"kiDamage\":0},"
                + "  {\"type\":\"KILL\",\"entity\":"
                + "   \"#dragonminez:disabled\",\"health\":1},"
                + "  {\"type\":\"KILL\",\"entity\":"
                + "   \"dmzsparking:saga_u2_rozie\"},"
                + "  {\"type\":\"KILL\",\"entity\":"
                + "   \"dragonminez:questpl\"}"
                + " ] }").getAsJsonObject();
        PatchMobStats.Context context = context();

        assertTrue(PatchMobStats.correctQuest(root, disposition(),
                context), "the fixture differs from the signed values");

        JsonArray objectives = root.getAsJsonArray("objectives");
        JsonObject derived = objectives.get(0).getAsJsonObject();
        assertEquals(11500.0D, derived.get("health").getAsDouble(),
                0.0D, "the KILL objective derives from PL 23000");
        assertEquals(1150.0D,
                derived.get("meleeDamage").getAsDouble(), 0.0D);
        assertEquals(17250.0D,
                derived.get("TransformHealth").getAsDouble(), 0.0D,
                "the stock x1.5 transform ratio survives");
        assertEquals(1725.0D,
                derived.get("TransformMeleeDamage").getAsDouble(),
                0.0D);
        JsonObject excluded = objectives.get(1).getAsJsonObject();
        assertEquals(77.0D, excluded.get("health").getAsDouble(), 0.0D,
                "excluded ids keep their values (no layer-3 rewrite)");
        JsonObject placeholder = objectives.get(2).getAsJsonObject();
        assertEquals(1.0D, placeholder.get("health").getAsDouble(), 0.0D,
                "# placeholders stay disabled and untouched");
        JsonObject fixed = objectives.get(3).getAsJsonObject();
        assertEquals("dmzsparking:saga_u2_roasie",
                fixed.get("entity").getAsString(),
                "the known typo id is corrected in-pass");
        assertEquals(21000.0D, fixed.get("health").getAsDouble(), 0.0D,
                "and the corrected id derives from its PL 42000");
        JsonObject statless = objectives.get(4).getAsJsonObject();
        assertEquals(11500.0D, statless.get("health").getAsDouble(),
                0.0D, "a statless KILL objective gains stats (no "
                        + "registry straggler)");
        assertTrue(context.questSeen().contains("dragonminez:questpl"));
        assertFalse(PatchMobStats.correctQuest(root, disposition(),
                context()), "idempotent");
    }

    @Test
    void theSignedResourceShipsAll618Ids() {
        Map<String, JsonObject> rows = PatchMobStats.loadDisposition();
        assertEquals(618, rows.size(),
                "every live id carries a disposition");
        JsonObject zarbon = rows.get("dragonminez:saga_zarbon");
        assertNotNull(zarbon, "the worked example ships");
        assertEquals(23000.0D, zarbon.get("pl").getAsDouble(), 0.0D,
                "Zarbon's signed PL");
        JsonObject beerus = rows.get("dmzsparking:saga_beerus");
        assertNotNull(beerus);
        assertEquals(1.0e22D, beerus.get("pl").getAsDouble(), 0.0D,
                "the roster's top PL ships");
        assertTrue(rows.get("dmzsparking:scene_civilian")
                .has("keep"), "the excluded bucket keeps stance values");
        long pl = rows.values().stream().filter(r -> r.has("pl")).count();
        long keep = rows.values().stream().filter(r -> r.has("keep"))
                .count();
        assertEquals(476, pl, "476 signed power levels");
        assertEquals(142, keep, "142 keep-stance rows");
    }

    @Test
    void vanillaRowsWriteRawTriplesThroughTheKnobs() {
        JsonObject root = JsonParser.parseString(entitiesFixture())
                .getAsJsonObject();
        Map<String, JsonObject> rows = new HashMap<>();
        rows.put("minecraft:zombie", JsonParser.parseString(
                "{\"vanilla\":[20,3,0]}").getAsJsonObject());

        assertTrue(PatchMobStats.correctEntities(root, rows,
                context(1.0D, 2.0D, 3.0D)),
                "the fixture has no vanilla row yet");
        JsonObject stats = root.getAsJsonObject("defaultEntityStats");
        JsonObject zombie = stats.getAsJsonObject("minecraft:zombie");
        assertEquals(40.0D, zombie.get("health").getAsDouble(), 0.0D,
                "raw HP through the tanky knob - no pl derivation "
                        + "(owner ruling: Option A, values unchanged)");
        assertEquals(9.0D, zombie.get("meleeDamage").getAsDouble(), 0.0D,
                "raw melee through the damage knob");
        assertEquals(0.0D, zombie.get("kiDamage").getAsDouble(), 0.0D,
                "vanilla registers no ki attribute - ki stays 0");
        assertFalse(PatchMobStats.correctEntities(root, rows,
                context(1.0D, 2.0D, 3.0D)), "idempotent");
    }

    @Test
    void theVanillaResourceShipsTheHarvestedRoster() {
        Map<String, JsonObject> rows = PatchMobStats.loadVanilla();
        assertEquals(35, rows.size(),
                "the naturally-spawnable roster minus the five "
                        + "flagged exclusions (giant, wither, dragon, "
                        + "slime, magma cube)");
        JsonObject zombie = rows.get("minecraft:zombie");
        assertNotNull(zombie, "the worked example ships");
        JsonArray triple = zombie.getAsJsonArray("vanilla");
        assertEquals(3, triple.size());
        assertEquals(20.0D, triple.get(0).getAsDouble(), 0.0D,
                "harvested MAX_HEALTH, written raw");
        assertEquals(3.0D, triple.get(1).getAsDouble(), 0.0D,
                "harvested ATTACK_DAMAGE");
        assertEquals(0.0D, triple.get(2).getAsDouble(), 0.0D,
                "vanilla registers no ki attribute");
        for (Map.Entry<String, JsonObject> row : rows.entrySet()) {
            assertTrue(row.getKey().startsWith("minecraft:"),
                    "vanilla rows live in the vanilla namespace");
            assertTrue(row.getValue().has("vanilla"),
                    "every row carries its raw triple");
            assertFalse(row.getValue().has("pl"),
                    "no pl derivation - values stay unchanged");
            assertFalse(row.getValue().has("keep"));
        }
        assertNull(rows.get("minecraft:slime"),
                "size-overridden mobs stay out (setSlimeSize)");
        assertNull(rows.get("minecraft:giant"),
                "not naturally spawnable");
    }

    @Test
    void anInexactTransformRatioSettlesInOnePass() {
        // the double-boot proof's case: a stock ratio that is not
        // exactly representable (47060/40920) at a magnitude whose
        // ulp exceeds any fixed absolute epsilon
        JsonObject root = JsonParser.parseString("{ \"id\": 14,"
                + " \"objectives\": ["
                + "  {\"type\":\"KILL\",\"entity\":"
                + "   \"dragonminez:bigpl\",\"health\":40920,"
                + "   \"meleeDamage\":40920,\"kiDamage\":40920,"
                + "   \"TransformHealth\":730500,"
                + "   \"TransformMeleeDamage\":47060,"
                + "   \"TransformKiDamage\":47060}"
                + " ] }").getAsJsonObject();
        Map<String, JsonObject> rows = new HashMap<>();
        rows.put("dragonminez:bigpl",
                JsonParser.parseString("{\"pl\":250000000000}")
                        .getAsJsonObject());

        assertTrue(PatchMobStats.correctQuest(root, rows, context()));
        assertFalse(PatchMobStats.correctQuest(root, rows, context()),
                "the float-fixed-point adjustment must not rewrite - "
                        + "boot 2 is byte-quiet");
    }

    @Test
    void theGateFollowsTheToggle() {
        loadConfig(false);
        assertFalse(new PatchMobStats().shouldApply(),
                "off = stock mob stats");
        loadConfig(true);
        assertTrue(new PatchMobStats().shouldApply());
    }
}
//?}
