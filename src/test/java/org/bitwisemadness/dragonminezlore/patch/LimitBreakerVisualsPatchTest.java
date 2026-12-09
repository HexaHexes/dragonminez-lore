package org.bitwisemadness.dragonminezlore.patch;

//? if forge {
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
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
 * Pins the Limit Breaker god-ki look (the owner's directives): both LB
 * forms take the Daima-SSG hair mix and SSG's outline, the [D] LB also
 * takes SSG's red eyes, the GT LB keeps its own eyes, the sources of
 * truth are the live configs (the mix is derived, not hardcoded), a
 * missing source skips everything, and the pass is idempotent.
 */
class LimitBreakerVisualsPatchTest {

    private static final String DAMAI_HAIR = "#83073F";
    private static final String SSG_HAIR = "#DD002A";
    private static final String SSG_EYE = "#FF2952";
    private static final String MIX = "#B00435";

    @TempDir
    Path tempDir;

    private static final JsonObject SSG_OUTLINE = JsonParser.parseString(
            "{\"enabled\":true,\"primaryColor\":\"#FFD336\","
                    + "\"secondaryColor\":\"#FF3636\","
                    + "\"outlineThickness\":2.5,\"fireIntensity\":1.0,"
                    + "\"colorMode\":\"gradient\",\"bodyGlow\":0.6}")
            .getAsJsonObject();

    /** Loads this mod's spec with synthetic values, as a boot would. */
    private static void loadConfig(boolean patch) {
        CommentedConfig config = TomlFilePatch.newConfig();
        config.set(ServerConfig.PATCH_FORM_ECONOMY_KEY, patch);
        ServerConfig.SPEC.setConfig(config);
    }

    private static JsonObject formFile(String group, JsonObject forms) {
        JsonObject root = new JsonObject();
        root.addProperty("groupName", group);
        root.add("forms", forms);
        return root;
    }

    private static JsonObject form(String hair, String eye) {
        JsonObject form = new JsonObject();
        form.addProperty("hairColor", hair);
        form.addProperty("eye1Color", eye);
        form.addProperty("eye2Color", eye);
        JsonObject outline = new JsonObject();
        outline.addProperty("primaryColor", "#FFFFFF");
        form.add("outlineShader", outline);
        return form;
    }

    /** Writes the three fixture files and returns their paths. */
    private Path[] writeFixtures() throws Exception {
        Path godforms = tempDir.resolve("godforms.json");
        Path supersaiyan = tempDir.resolve("supersaiyan.json");
        Path oozaru = tempDir.resolve("oozaru.json");
        JsonObject ssg = form(SSG_HAIR, SSG_EYE);
        ssg.add("outlineShader", SSG_OUTLINE.deepCopy());
        JsonObject ssgForms = new JsonObject();
        ssgForms.add("supersaiyangod", ssg);
        Files.writeString(godforms,
                formFile("godforms", ssgForms).toString());

        JsonObject base = form(DAMAI_HAIR, DAMAI_HAIR);
        JsonObject daimaLb = form(DAMAI_HAIR, DAMAI_HAIR);
        JsonObject daimaForms = new JsonObject();
        daimaForms.add("supersaiyan4", base);
        daimaForms.add("supersaiyan4daimalb", daimaLb);
        Files.writeString(supersaiyan,
                formFile("supersaiyan", daimaForms).toString());

        JsonObject gtLb = form("#1A1A1A", "#FF3B2F");
        JsonObject gtForms = new JsonObject();
        gtForms.add("supersaiyan4lb", gtLb);
        Files.writeString(oozaru, formFile("oozaru", gtForms).toString());
        return new Path[] {godforms, supersaiyan, oozaru};
    }

    @Test
    void theMixIsTheRuledPerChannelMean() {
        assertEquals(MIX, LimitBreakerVisualsPatch.mixHex(DAMAI_HAIR,
                SSG_HAIR), "the shipped mix of Daima SSJ4 and SSG hair");
        assertEquals("#000000", LimitBreakerVisualsPatch.mixHex("#000000",
                "#000000"));
        assertNull(LimitBreakerVisualsPatch.mixHex("", SSG_HAIR),
                "a source that is not #RRGGBB yields no mix");
        assertNull(LimitBreakerVisualsPatch.mixHex(DAMAI_HAIR, "red"));
    }

    @Test
    void bothLimitBreakersGetTheGodKiLook() throws Exception {
        Path[] files = writeFixtures();
        loadConfig(true);

        LimitBreakerVisualsPatch.patchAll(files[0], files[1], files[2]);

        JsonObject daima = JsonParser.parseString(
                Files.readString(files[1])).getAsJsonObject()
                .getAsJsonObject("forms").getAsJsonObject(
                        "supersaiyan4daimalb");
        assertEquals(MIX, daima.get("hairColor").getAsString(),
                "[D] LB hair = the Daima-SSG mix");
        assertEquals(SSG_EYE, daima.get("eye1Color").getAsString(),
                "[D] LB eyes = SSG's red");
        assertEquals(SSG_EYE, daima.get("eye2Color").getAsString());
        assertEquals(SSG_OUTLINE, daima.getAsJsonObject("outlineShader"),
                "[D] LB outline = SSG's god-ki outline");

        JsonObject gt = JsonParser.parseString(
                Files.readString(files[2])).getAsJsonObject()
                .getAsJsonObject("forms").getAsJsonObject(
                        "supersaiyan4lb");
        assertEquals(MIX, gt.get("hairColor").getAsString(),
                "GT LB hair = the same mix");
        assertEquals(SSG_OUTLINE, gt.getAsJsonObject("outlineShader"),
                "GT LB outline = SSG's god-ki outline");
        assertEquals("#FF3B2F", gt.get("eye1Color").getAsString(),
                "the GT LB keeps its own eyes - only the [D] LB "
                        + "takes SSG's");

        JsonObject base = JsonParser.parseString(
                Files.readString(files[1])).getAsJsonObject()
                .getAsJsonObject("forms").getAsJsonObject(
                        "supersaiyan4");
        assertEquals(DAMAI_HAIR, base.get("hairColor").getAsString(),
                "the source forms are never written");

        String afterFirst = Files.readString(files[1]);
        LimitBreakerVisualsPatch.patchAll(files[0], files[1], files[2]);
        assertEquals(afterFirst, Files.readString(files[1]),
                "a second pass must be byte-stable");
    }

    @Test
    void aMissingSourceSkipsEverything() throws Exception {
        Path[] files = writeFixtures();
        Files.writeString(files[0], "{\"groupName\":\"other\"}");
        loadConfig(true);
        String gtBefore = Files.readString(files[2]);

        LimitBreakerVisualsPatch.patchAll(files[0], files[1], files[2]);

        assertEquals(gtBefore, Files.readString(files[2]),
                "without the SSG source nothing is written");
    }

    @Test
    void theCategoryToggleGatesTheModule() {
        loadConfig(false);
        assertFalse(new LimitBreakerVisualsPatch().shouldApply(),
                "a disabled category must not touch the filesystem");
        loadConfig(true);
        assertTrue(new LimitBreakerVisualsPatch().shouldApply(),
                "the shipped stance rides patchFormEconomy");
    }
}
//?}
