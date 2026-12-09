package org.bitwisemadness.dragonminezlore.patch;

//? if forge {
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.file.Files;
import java.nio.file.Path;
import org.bitwisemadness.dragonminezlore.config.ServerConfig;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Pins the SSJ4 quest unlocks (the owner's directives): each form's
 * saga gate becomes its quest, the mastery moment gate is dropped, the
 * stock skill value stays as the form list's order key, the
 * previous-form requisite stays, the pass is idempotent
 * and backup-first, and the knobs gate the filesystem (empty = stock).
 */
class Ssj4QuestUnlockPatchTest {

    @TempDir
    Path tempDir;

    /** Loads this mod's spec with synthetic values, as a boot would. */
    private static void loadConfig(boolean patch, String gt, String daima) {
        CommentedConfig config = TomlFilePatch.newConfig();
        config.set(ServerConfig.PATCH_FORM_ECONOMY_KEY, patch);
        config.set(ServerConfig.SSJ4_GT_QUEST_KEY, gt);
        config.set(ServerConfig.SSJ4_DAIMA_QUEST_KEY, daima);
        ServerConfig.SPEC.setConfig(config);
    }

    private static JsonObject stockForm() {
        JsonObject form = new JsonObject();
        form.addProperty("sagaRequisite", "buu_saga:35");
        form.addProperty("unlockOnSkillLevel", 8);
        form.addProperty("unlockOnMastery", 25.0D);
        form.addProperty("formRequisite", "oozaru.goldenoozaru");
        form.addProperty("energyDrain", 1.155675D);
        return form;
    }

    private static JsonObject groupFile(String group, JsonObject forms) {
        JsonObject root = new JsonObject();
        root.addProperty("groupName", group);
        root.add("forms", forms);
        return root;
    }

    @Test
    void theQuestReplacesTheMomentAndKeepsThePrerequisite() {
        JsonObject forms = new JsonObject();
        JsonObject gt = stockForm();
        forms.add("supersaiyan4", gt);
        JsonObject root = groupFile("oozaru", forms);

        assertTrue(Ssj4QuestUnlockPatch.correct(root, "supersaiyan4",
                "gt_saga:28"), "the stock gates differ from the quest");
        assertEquals("gt_saga:28", gt.get("sagaRequisite").getAsString(),
                "the quest becomes the gate");
        assertEquals(8, gt.get("unlockOnSkillLevel").getAsInt(),
                "the stock skill stays - the form list's order key");
        assertEquals(0.0D, gt.get("unlockOnMastery").getAsDouble(), 0.0,
                "the mastery moment is dropped");
        assertEquals("oozaru.goldenoozaru",
                gt.get("formRequisite").getAsString(),
                "the previous-form prerequisite stays");
        assertEquals(1.155675D, gt.get("energyDrain").getAsDouble(), 0.0,
                "the drain is FormEconomyPatch's writer, not this module's");

        assertFalse(Ssj4QuestUnlockPatch.correct(root, "supersaiyan4",
                "gt_saga:28"), "a second pass must report no change");
    }

    @Test
    void aZeroedSkillIsRestoredToTheOrderKey() {
        JsonObject form = stockForm();
        form.addProperty("unlockOnSkillLevel", 0);
        JsonObject forms = new JsonObject();
        forms.add("supersaiyan4", form);
        JsonObject root = groupFile("oozaru", forms);

        assertTrue(Ssj4QuestUnlockPatch.correct(root, "supersaiyan4",
                "gt_saga:28"), "the quest gate still changes");
        assertEquals(8, form.get("unlockOnSkillLevel").getAsInt(),
                "a config zeroed by an older patch is corrected back "
                        + "to the stock order key");
        assertEquals("gt_saga:28",
                form.get("sagaRequisite").getAsString());
    }

    @Test
    void theFilePassBacksUpOnceAndStaysByteStable() throws Exception {
        JsonObject forms = new JsonObject();
        forms.add("supersaiyan4", stockForm());
        Path file = tempDir.resolve("oozaru.json");
        String pristine = groupFile("oozaru", forms).toString();
        Files.writeString(file, pristine);
        loadConfig(true, "gt_saga:28", "daima_saga:17");

        org.bitwisemadness.dragonminezlore.patch.JsonFilePatch.apply(file,
                root -> Ssj4QuestUnlockPatch.correct(root, "supersaiyan4",
                        "gt_saga:28"));

        String afterFirst = Files.readString(file);
        assertTrue(Files.exists(file.resolveSibling("oozaru.json.bak")),
                "the pristine file is backed up once");
        assertEquals(pristine, Files.readString(file.resolveSibling(
                "oozaru.json.bak")),
                "the backup keeps the pristine first state");

        org.bitwisemadness.dragonminezlore.patch.JsonFilePatch.apply(file,
                root -> Ssj4QuestUnlockPatch.correct(root, "supersaiyan4",
                        "gt_saga:28"));
        assertEquals(afterFirst, Files.readString(file),
                "a second pass must be byte-stable");
    }

    @Test
    void theCategoryToggleGatesTheModule() {
        loadConfig(false, "gt_saga:28", "daima_saga:17");
        assertFalse(new Ssj4QuestUnlockPatch().shouldApply(),
                "a disabled category must not touch the filesystem");
        loadConfig(true, "gt_saga:28", "daima_saga:17");
        assertTrue(new Ssj4QuestUnlockPatch().shouldApply(),
                "the shipped stance rides patchFormEconomy");
    }

    @Test
    void bothQuestTokensResolveToTheGtBandForTheDrain() {
        assertEquals(35858, FormEconomyCalibration.SAGA_ENE
                .get("gt_saga:28"));
        assertEquals(FormEconomyCalibration.solveEnergyDrain(35858,
                120.0D, 300.0D), FormEconomyCalibration.solveEnergyDrain(
                        FormEconomyCalibration.SAGA_ENE.get("gt_saga:28"),
                        120.0D, 300.0D),
                "the quest anchor drives the same re-solved drain");
    }

    /** Guards the parse used by the file-pass test. */
    @Test
    void theFixtureRoundTrips() throws Exception {
        JsonObject forms = new JsonObject();
        forms.add("supersaiyan4", stockForm());
        String text = groupFile("oozaru", forms).toString();
        JsonObject parsed = JsonParser.parseString(text).getAsJsonObject();
        assertEquals("buu_saga:35", parsed.getAsJsonObject("forms")
                .getAsJsonObject("supersaiyan4").get("sagaRequisite")
                .getAsString());
    }
}
//?}
