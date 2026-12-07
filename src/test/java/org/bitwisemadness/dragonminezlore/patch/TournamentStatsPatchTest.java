package org.bitwisemadness.dragonminezlore.patch;

//? if forge {
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.util.ArrayList;
import java.util.List;
import org.bitwisemadness.dragonminezlore.config.PatchMode;
import org.bitwisemadness.dragonminezlore.config.ServerConfig;
import org.junit.jupiter.api.Test;

/**
 * Pins the tournament stat correction (issue #3): every fighter role -
 * champion, semifinalist, finalist and each contender - takes the set
 * overrides, unset knobs (-1) are faithful pass-throughs, a second pass
 * reports no change, keys outside the three stats survive, and the
 * category toggle gates the module.
 */
class TournamentStatsPatchTest {

    private static JsonObject fighter(double health, double melee, double ki) {
        JsonObject fighter = new JsonObject();
        fighter.addProperty("entityId", "dragonminez:saga_mr_satan");
        fighter.addProperty("health", health);
        fighter.addProperty("meleeDamage", melee);
        fighter.addProperty("kiDamage", ki);
        fighter.addProperty("aiTier", 2);
        fighter.addProperty("perRoundScaling", 1.0D);
        return fighter;
    }

    private static JsonObject tournament() {
        JsonObject root = new JsonObject();
        root.addProperty("configVersion", "2.2.0");
        root.addProperty("enabled", true);
        root.add("champion", fighter(96000.0D, 4200.0D, 1500.0D));
        root.add("semifinalist", fighter(462000.0D, 19200.0D, 17400.0D));
        root.add("finalist", fighter(640000.0D, 26700.0D, 24300.0D));
        JsonArray contenders = new JsonArray();
        contenders.add(fighter(147000.0D, 6100.0D, 5500.0D));
        contenders.add(fighter(150000.0D, 6400.0D, 5700.0D));
        root.add("contenders", contenders);
        return root;
    }

    /** Every fighter object the module is expected to correct, in file order. */
    private static List<JsonObject> allFighters(JsonObject root) {
        List<JsonObject> fighters = new ArrayList<>();
        for (String role : List.of("champion", "semifinalist", "finalist")) {
            fighters.add(root.getAsJsonObject(role));
        }
        for (var element : root.getAsJsonArray("contenders")) {
            if (element.isJsonObject()) {
                fighters.add(element.getAsJsonObject());
            }
        }
        return fighters;
    }

    private static double[] statSnapshot(List<JsonObject> fighters, String key) {
        return fighters.stream().mapToDouble(f -> f.get(key).getAsDouble())
                .toArray();
    }

    /** Loads this mod's spec with synthetic values, as a boot would. */
    private static void loadConfig(boolean patchTournaments, double health,
            double melee, double ki) {
        CommentedConfig config = TomlFilePatch.newConfig();
        config.set(ServerConfig.PATCH_MODE_KEY, PatchMode.ALWAYS);
        config.set(ServerConfig.PATCH_TOURNAMENTS_KEY, patchTournaments);
        config.set(ServerConfig.TOURNAMENT_FIGHTER_HEALTH_KEY, health);
        config.set(ServerConfig.TOURNAMENT_FIGHTER_MELEE_KEY, melee);
        config.set(ServerConfig.TOURNAMENT_FIGHTER_KI_KEY, ki);
        ServerConfig.SPEC.setConfig(config);
    }

    @Test
    void overridesApplyToEveryFighterRole() {
        JsonObject root = tournament();

        boolean changed = TournamentStatsPatch.correctFighters(root,
                12345.0D, 678.0D, 90.0D);

        assertTrue(changed, "applying overrides must report a change");
        for (JsonObject fighter : allFighters(root)) {
            assertEquals(12345.0D, fighter.get("health").getAsDouble());
            assertEquals(678.0D, fighter.get("meleeDamage").getAsDouble());
            assertEquals(90.0D, fighter.get("kiDamage").getAsDouble());
        }
    }

    @Test
    void allUnsetKnobsAreANoOp() {
        JsonObject root = tournament();
        String before = root.toString();

        boolean changed = TournamentStatsPatch.correctFighters(root,
                -1.0D, -1.0D, -1.0D);

        assertFalse(changed, "all-off knobs must change nothing");
        assertEquals(before, root.toString(), "the tree must be untouched");
    }

    @Test
    void onlyTheSetKnobsApply() {
        JsonObject root = tournament();
        List<JsonObject> fighters = allFighters(root);
        double[] originalHealth = statSnapshot(fighters, "health");
        double[] originalMelee = statSnapshot(fighters, "meleeDamage");

        TournamentStatsPatch.correctFighters(root, -1.0D, -1.0D, 4321.0D);

        List<JsonObject> corrected = allFighters(root);
        for (int index = 0; index < corrected.size(); index++) {
            JsonObject fighter = corrected.get(index);
            assertEquals(originalHealth[index],
                    fighter.get("health").getAsDouble(),
                    "health must stay the file's own value when unset");
            assertEquals(originalMelee[index],
                    fighter.get("meleeDamage").getAsDouble(),
                    "melee must stay the file's own value when unset");
            assertEquals(4321.0D, fighter.get("kiDamage").getAsDouble());
        }
    }

    @Test
    void secondPassWithTheSameValuesReportsNoChange() {
        JsonObject root = tournament();
        TournamentStatsPatch.correctFighters(root, 12345.0D, 678.0D, 90.0D);
        String afterFirst = root.toString();

        boolean changed = TournamentStatsPatch.correctFighters(root,
                12345.0D, 678.0D, 90.0D);

        assertFalse(changed, "an already-corrected file must report no change");
        assertEquals(afterFirst, root.toString(), "the tree must be stable");
    }

    @Test
    void missingStatKeysAreFilledIn() {
        JsonObject root = tournament();
        JsonObject bare = new JsonObject();
        bare.addProperty("entityId", "dragonminez:npc_budokai");
        root.getAsJsonArray("contenders").add(bare);

        TournamentStatsPatch.correctFighters(root, 100.0D, 20.0D, 10.0D);

        assertEquals(100.0D, bare.get("health").getAsDouble());
        assertEquals(20.0D, bare.get("meleeDamage").getAsDouble());
        assertEquals(10.0D, bare.get("kiDamage").getAsDouble());
    }

    @Test
    void foreignKeysSurviveTheCorrection() {
        JsonObject root = tournament();

        TournamentStatsPatch.correctFighters(root, 100.0D, 20.0D, 10.0D);

        assertEquals("dragonminez:saga_mr_satan",
                root.getAsJsonObject("champion").get("entityId").getAsString());
        assertEquals(2, root.getAsJsonObject("champion").get("aiTier")
                .getAsInt());
        assertTrue(root.get("enabled").getAsBoolean());
        assertEquals("2.2.0", root.get("configVersion").getAsString());
    }

    @Test
    void malformedRolesAndContendersAreSkippedWithoutFailing() {
        JsonObject root = tournament();
        root.addProperty("champion", "not-an-object");
        JsonArray contenders = root.getAsJsonArray("contenders");
        contenders.add(new JsonPrimitive(7));
        JsonObject survivor = fighter(1.0D, 2.0D, 3.0D);
        contenders.add(survivor);

        boolean changed = TournamentStatsPatch.correctFighters(root,
                50.0D, 6.0D, 7.0D);

        assertTrue(changed, "the well-formed fighters must still be corrected");
        assertEquals(50.0D, root.getAsJsonObject("finalist").get("health")
                .getAsDouble());
        assertEquals(50.0D, survivor.get("health").getAsDouble());
        assertEquals("not-an-object", root.get("champion").getAsString());
    }

    @Test
    void disabledCategoryToggleSkipsTheCategory() {
        loadConfig(false, 100.0D, 20.0D, 10.0D);

        assertFalse(new TournamentStatsPatch().shouldApply(),
                "a disabled category toggle must gate the module");
    }

    @Test
    void shippedStanceIsOnWithValuesUnset() {
        loadConfig(true, -1.0D, -1.0D, -1.0D);

        assertTrue(ServerConfig.patchTournaments(),
                "the shipped stance of the toggle is on");
        assertFalse(new TournamentStatsPatch().shouldApply(),
                "unset knobs must keep the shipped run a faithful pass-through");
    }

    @Test
    void enabledWithOneKnobSetApplies() {
        loadConfig(true, -1.0D, -1.0D, 50.0D);

        assertTrue(new TournamentStatsPatch().shouldApply(),
                "one set knob is enough work to touch the filesystem");
    }
}
//?}
