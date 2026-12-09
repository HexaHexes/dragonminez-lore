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
 * Pins the SSJ4 Full Power merge (owner ruling, option 2): the FP entry
 * is deleted, the Limit Breaker's form requisite re-points at both SSJ4
 * forms, the surviving forms are untouched, the pass is idempotent and
 * backup-first, and the category toggle gates the filesystem.
 */
class Ssj4FpMergePatchTest {

    @TempDir
    Path tempDir;

    /** Loads this mod's spec with a synthetic toggle, as a boot would. */
    private static void loadConfig(boolean merge) {
        CommentedConfig config = TomlFilePatch.newConfig();
        config.set(ServerConfig.PATCH_SSJ4_FP_MERGE_KEY, merge);
        ServerConfig.SPEC.setConfig(config);
    }

    private static JsonObject form(String name, String requisite) {
        JsonObject form = new JsonObject();
        form.addProperty("name", name);
        if (requisite != null) {
            form.addProperty("formRequisite", requisite);
        }
        return form;
    }

    private static JsonObject oozaruFile() {
        JsonObject forms = new JsonObject();
        forms.add("supersaiyan4", form("supersaiyan4", null));
        forms.add("supersaiyan4fp", form("supersaiyan4fp",
                "oozaru.supersaiyan4,supersaiyan.supersaiyan4"));
        forms.add("supersaiyan4lb", form("supersaiyan4lb",
                "oozaru.supersaiyan4fp,supersaiyan.supersaiyan4fp"));
        JsonObject root = new JsonObject();
        root.addProperty("groupName", "oozaru");
        root.add("forms", forms);
        return root;
    }

    @Test
    void theFpEntryGoesAndTheLimitBreakerRepointsAtBothSsj4s() {
        JsonObject root = oozaruFile();

        assertTrue(Ssj4FpMergePatch.correct(root),
                "the stock file carries FP");
        JsonObject forms = root.getAsJsonObject("forms");
        assertFalse(forms.has("supersaiyan4fp"),
                "the FP entry is deleted");
        assertTrue(forms.has("supersaiyan4"), "SSJ4 stays");
        assertTrue(forms.has("supersaiyan4lb"), "the LB stays");
        assertEquals(Ssj4FpMergePatch.MERGED_REQUISITE,
                forms.getAsJsonObject("supersaiyan4lb")
                        .get("formRequisite").getAsString(),
                "the LB gates on either SSJ4 form now");

        assertFalse(Ssj4FpMergePatch.correct(root),
                "a second pass must report no change");
    }

    @Test
    void anAbsentFpEntryIsANoop() {
        JsonObject root = oozaruFile();
        root.getAsJsonObject("forms").remove("supersaiyan4fp");

        assertFalse(Ssj4FpMergePatch.correct(root));
    }

    @Test
    void theFilePassBacksUpOnceAndStaysByteStable() throws Exception {
        Path file = tempDir.resolve("oozaru.json");
        String pristine = oozaruFile().toString();
        Files.writeString(file, pristine);

        assertTrue(org.bitwisemadness.dragonminezlore.patch
                .JsonFilePatch.apply(file, Ssj4FpMergePatch::correct));
        String afterFirst = Files.readString(file);
        assertTrue(Files.exists(file.resolveSibling("oozaru.json.bak")),
                "the pristine file is backed up once");
        assertEquals(pristine, Files.readString(file.resolveSibling(
                "oozaru.json.bak")),
                "the backup keeps the pristine first state");
        assertFalse(afterFirst.contains("supersaiyan4fp"),
                "the written file carries no FP entry");

        assertFalse(org.bitwisemadness.dragonminezlore.patch
                .JsonFilePatch.apply(file, Ssj4FpMergePatch::correct));
        assertEquals(afterFirst, Files.readString(file),
                "a second pass must be byte-stable");
    }

    @Test
    void theCategoryToggleGatesTheModule() {
        loadConfig(false);
        assertFalse(new Ssj4FpMergePatch().shouldApply(),
                "a disabled category must not touch the filesystem");
        loadConfig(true);
        assertTrue(new Ssj4FpMergePatch().shouldApply(),
                "the shipped stance is on");
    }
}
//?}
