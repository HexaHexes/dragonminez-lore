package org.bitwisemadness.dragonminezlore.patch;

//? if forge {
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.google.gson.JsonObject;
import java.nio.file.Files;
import java.nio.file.Path;
import org.bitwisemadness.dragonminezlore.config.ServerConfig;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Pins the SSJ5 scrub (issue #32): the entry goes, the group file and
 * its metadata stay (the installer recreates absent files, never
 * present ones), a second pass reports no change, and the category
 * toggle gates the filesystem.
 */
class Ssj5ScrubPatchTest {

    @TempDir
    Path tempDir;

    /** Loads this mod's spec with a synthetic toggle, as a boot would. */
    private static void loadConfig(boolean scrub) {
        CommentedConfig config = TomlFilePatch.newConfig();
        config.set(ServerConfig.PATCH_SSJ5_SCRUB_KEY, scrub);
        ServerConfig.SPEC.setConfig(config);
    }

    private static JsonObject afFile() {
        JsonObject ssj5 = new JsonObject();
        ssj5.addProperty("name", "ssj5");
        ssj5.addProperty("energyDrain", 2.306D);
        ssj5.addProperty("formRequisite", "oozaru.supersaiyan4lb");
        JsonObject forms = new JsonObject();
        forms.add("ssj5", ssj5);
        JsonObject root = new JsonObject();
        root.addProperty("configVersion", "2.2.1");
        root.addProperty("groupName", "dmzsparking_af");
        root.addProperty("formType", "dmzsparking_af");
        root.add("forms", forms);
        return root;
    }

    @Test
    void theScrubEmptiesTheFormsMapAndKeepsTheGroup() {
        JsonObject root = afFile();

        assertTrue(Ssj5ScrubPatch.correct(root),
                "the ssj5 entry must be removed");
        JsonObject forms = root.getAsJsonObject("forms");
        assertEquals(0, forms.size(),
                "the entry goes, leaving the empty map DMZ tolerates");
        assertEquals("dmzsparking_af", root.get("groupName").getAsString(),
                "the group metadata stays - never delete the file");
        assertEquals("dmzsparking_af", root.get("formType").getAsString());
        assertEquals("2.2.1", root.get("configVersion").getAsString(),
                "foreign keys survive the correction");

        assertFalse(Ssj5ScrubPatch.correct(root),
                "a second pass must report no change");
    }

    @Test
    void anAbsentEntryIsANoop() {
        JsonObject root = afFile();
        root.getAsJsonObject("forms").remove("ssj5");
        assertFalse(Ssj5ScrubPatch.correct(root),
                "nothing to scrub means nothing changes");

        JsonObject noForms = new JsonObject();
        noForms.addProperty("groupName", "dmzsparking_af");
        assertFalse(Ssj5ScrubPatch.correct(noForms),
                "a file without a forms map is left alone");
    }

    @Test
    void theFilePassBacksUpOnceAndStaysByteStable() throws Exception {
        Path file = tempDir.resolve("dmzsparking_af.json");
        String pristine = afFile().toString();
        Files.writeString(file, pristine);

        Ssj5ScrubPatch.patchFile(file);

        String afterFirst = Files.readString(file);
        assertTrue(Files.exists(file.resolveSibling(
                "dmzsparking_af.json.bak")),
                "the pristine file is backed up once before the write");
        assertEquals(pristine, Files.readString(file.resolveSibling(
                "dmzsparking_af.json.bak")),
                "the backup keeps the pristine first state");
        assertFalse(afterFirst.contains("\"ssj5\""),
                "the written file carries no ssj5 entry");

        Ssj5ScrubPatch.patchFile(file);
        assertEquals(afterFirst, Files.readString(file),
                "a second pass must be byte-stable");
    }

    @Test
    void theCategoryToggleGatesTheModule() {
        loadConfig(false);
        assertFalse(new Ssj5ScrubPatch().shouldApply(),
                "a disabled category must not touch the filesystem");
        loadConfig(true);
        assertTrue(new Ssj5ScrubPatch().shouldApply(),
                "the shipped stance is on");
    }
}
//?}
