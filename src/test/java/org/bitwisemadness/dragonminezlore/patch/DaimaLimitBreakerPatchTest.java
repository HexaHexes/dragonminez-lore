package org.bitwisemadness.dragonminezlore.patch;

//? if forge {
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.bitwisemadness.dragonminezlore.config.ServerConfig;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Pins the SSJ4 [D] Limit Breaker (issue #33): the spec overlay (unlock
 * block, capstone mastery rates, divine multipliers, GT4lb's
 * incompatibleWith, the daima animation ruling), the hold-calibrated
 * drain at insert, placement right after the [D] base, drift correction,
 * idempotence, the shared form-economy toggle, and the lang key the
 * display name needs.
 */
class DaimaLimitBreakerPatchTest {

    private static final double EPS = 1.0E-6D;

    @TempDir
    Path tempDir;

    /** Loads this mod's spec with synthetic values, as a boot would. */
    private static void loadConfig(boolean patch, double hold, double fill) {
        CommentedConfig config = TomlFilePatch.newConfig();
        config.set(ServerConfig.PATCH_FORM_ECONOMY_KEY, patch);
        config.set(ServerConfig.FORM_HOLD_SECONDS_KEY, hold);
        config.set(ServerConfig.REGEN_FILL_SECONDS_KEY, fill);
        ServerConfig.SPEC.setConfig(config);
    }

    private static JsonObject base() {
        JsonObject base = new JsonObject();
        base.addProperty("name", "supersaiyan4");
        base.addProperty("unlockOnSkillLevel", 8);
        base.addProperty("customModel", "ssj4d");
        base.addProperty("transformationAnimation", "transf.daima");
        base.addProperty("hairType", "ssj4");
        base.addProperty("hairColor", "#83073F");
        base.addProperty("strMultiplier", 350.0D);
        base.addProperty("skpMultiplier", 350.0D);
        base.addProperty("stmMultiplier", 1.0D);
        base.addProperty("defMultiplier", 350.0D);
        base.addProperty("vitMultiplier", 1.0D);
        base.addProperty("pwrMultiplier", 350.0D);
        base.addProperty("eneMultiplier", 1.0D);
        base.addProperty("speedMultiplier", 3.0D);
        base.addProperty("energyDrain", 1.155675D);
        base.addProperty("maxMastery", 100.0D);
        base.addProperty("masteryPerHitDealt", 0.025D);
        base.addProperty("masteryPerHitReceived", 0.025D);
        base.addProperty("passiveMasteryEveryFiveSeconds", 0.004D);
        base.addProperty("maxCostMultiplier", 0.75D);
        base.addProperty("maxStatsMultiplier", 2.0D);
        base.addProperty("formRequisite", "supersaiyan.supersaiyan3");
        base.addProperty("formRequisiteType", "all");
        base.addProperty("levelRequisite", 0);
        base.addProperty("sagaRequisite", "buu_saga:35");
        base.addProperty("unlockOnMastery", 25.0D);
        base.addProperty("stackOnMastery", 25.0D);
        base.addProperty("instantTransformOnMastery", 40.0D);
        base.addProperty("allowFreeTransformOnMastery", 50.0D);
        base.addProperty("formStackable", true);
        base.addProperty("stackDrainMultiplier", 2.0D);
        com.google.gson.JsonArray incompatible = new com.google.gson.JsonArray();
        incompatible.add("ultimate.ultimate");
        base.add("incompatibleWith", incompatible);
        base.addProperty("shareMasteryMultiplier", 1.0D);
        return base;
    }

    private static JsonObject groupFile() {
        JsonObject forms = new JsonObject();
        JsonObject grade3 = new JsonObject();
        grade3.addProperty("name", "supersaiyan3");
        forms.add("supersaiyan3", grade3);
        forms.add("supersaiyan4", base());
        JsonObject root = new JsonObject();
        root.addProperty("groupName", "supersaiyan");
        root.add("forms", forms);
        return root;
    }

    @Test
    void materializesTheSpecAfterTheDaimaBase() {
        JsonObject root = groupFile();
        loadConfig(true, 120.0D, 0.0D);

        assertTrue(DaimaLimitBreakerPatch.correct(root),
                "the absent form must be inserted");

        JsonObject forms = root.getAsJsonObject("forms");
        List<String> order = new ArrayList<>();
        forms.keySet().forEach(order::add);
        assertEquals(List.of("supersaiyan3", "supersaiyan4",
                "supersaiyan4daimalb"), order,
                "the new form sits directly after its [D] base");

        JsonObject spec = forms.getAsJsonObject("supersaiyan4daimalb");
        assertEquals("supersaiyan4daimalb", spec.get("name").getAsString());
        assertEquals(10, spec.get("unlockOnSkillLevel").getAsInt(),
                "GT4lb's skill gate");
        assertEquals("supersaiyan.supersaiyan4",
                spec.get("formRequisite").getAsString(),
                "its [D] base is the requisite");
        assertEquals("any", spec.get("formRequisiteType").getAsString());
        assertEquals(100.0D, spec.get("unlockOnMastery").getAsDouble(), EPS);
        assertEquals("", spec.get("sagaRequisite").getAsString(),
                "the base already gates the era - no second saga gate");
        assertEquals(0, spec.get("levelRequisite").getAsInt());
        assertEquals(100.0D, spec.get("maxMastery").getAsDouble(), EPS);
        assertEquals(0.04D, spec.get("masteryPerHitDealt").getAsDouble(),
                EPS, "GT4lb's capstone rate");
        assertEquals(0.04D, spec.get("masteryPerHitReceived").getAsDouble(),
                EPS);
        assertEquals(0.006D,
                spec.get("passiveMasteryEveryFiveSeconds").getAsDouble(),
                EPS, "GT4lb's passive rate");
        assertEquals(25.0D, spec.get("stackOnMastery").getAsDouble(), EPS);
        assertEquals(40.0D,
                spec.get("instantTransformOnMastery").getAsDouble(), EPS);
        assertEquals(50.0D,
                spec.get("allowFreeTransformOnMastery").getAsDouble(), EPS);
        assertTrue(spec.get("formStackable").getAsBoolean());
        assertEquals(1.0D, spec.get("shareMasteryMultiplier").getAsDouble(),
                EPS);
        assertEquals(DaimaLimitBreakerPatch.DIVINE_MULTIPLIER,
                spec.get("strMultiplier").getAsDouble(), EPS,
                "350 + five SSG x 500");
        assertEquals(DaimaLimitBreakerPatch.DIVINE_MULTIPLIER,
                spec.get("skpMultiplier").getAsDouble(), EPS);
        assertEquals(DaimaLimitBreakerPatch.DIVINE_MULTIPLIER,
                spec.get("pwrMultiplier").getAsDouble(), EPS);
        assertEquals(DaimaLimitBreakerPatch.DIVINE_MULTIPLIER,
                spec.get("defMultiplier").getAsDouble(), EPS);
        assertEquals(1.0D, spec.get("stmMultiplier").getAsDouble(), EPS,
                "the [D] base's own pool stats stay");
        assertEquals(3.0D, spec.get("speedMultiplier").getAsDouble(), EPS);
        assertEquals(2.0D, spec.get("maxStatsMultiplier").getAsDouble(), EPS,
                "the divine tier");
        assertEquals(0.75D, spec.get("maxCostMultiplier").getAsDouble(), EPS);
        assertEquals("transf.daima",
                spec.get("transformationAnimation").getAsString(),
                "the owner's final animation ruling");
        assertEquals("ssj4d", spec.get("customModel").getAsString(),
                "the [D] model");
        assertEquals("[\"ultimate.ultimate\"]", spec.getAsJsonArray(
                "incompatibleWith").toString(),
                "GT4lb's array, exact copy");
        assertEquals(FormEconomyCalibration.solveEnergyDrain(10122, 120.0D,
                0.0D), spec.get("energyDrain").getAsDouble(), EPS,
                "the hold-calibrated drain at the buu-era unlock stats");

        assertFalse(DaimaLimitBreakerPatch.correct(root),
                "a second pass must report no change");
    }

    @Test
    void driftIsCorrectedBackToTheSpec() {
        JsonObject root = groupFile();
        JsonObject drifted = base();
        drifted.addProperty("name", "daimalb");
        drifted.addProperty("unlockOnSkillLevel", 8);
        drifted.addProperty("strMultiplier", 350.0D);
        drifted.addProperty("transformationAnimation", "transf.ssg2");
        drifted.addProperty("energyDrain", 9.99D);
        root.getAsJsonObject("forms").add("supersaiyan4daimalb", drifted);
        loadConfig(true, 120.0D, 0.0D);

        assertTrue(DaimaLimitBreakerPatch.correct(root),
                "the drifted rows must be corrected");

        JsonObject fixed = root.getAsJsonObject("forms")
                .getAsJsonObject("supersaiyan4daimalb");
        assertEquals("supersaiyan4daimalb", fixed.get("name").getAsString());
        assertEquals(10, fixed.get("unlockOnSkillLevel").getAsInt());
        assertEquals(DaimaLimitBreakerPatch.DIVINE_MULTIPLIER,
                fixed.get("strMultiplier").getAsDouble(), EPS);
        assertEquals("transf.daima",
                fixed.get("transformationAnimation").getAsString());
        assertEquals(9.99D, fixed.get("energyDrain").getAsDouble(), EPS,
                "the drain is FormEconomyPatch's writer, not this module's");
    }

    @Test
    void theWrongGroupOrAMissingBaseIsANoop() {
        JsonObject other = new JsonObject();
        other.addProperty("groupName", "oozaru");
        other.add("forms", new JsonObject());
        assertFalse(DaimaLimitBreakerPatch.correct(other),
                "only the supersaiyan group carries this form");

        JsonObject noBase = new JsonObject();
        noBase.addProperty("groupName", "supersaiyan");
        noBase.add("forms", new JsonObject());
        assertFalse(DaimaLimitBreakerPatch.correct(noBase),
                "without the [D] base there is nothing to copy");
    }

    @Test
    void theFilePassBacksUpOnceAndStaysByteStable() throws Exception {
        Path file = tempDir.resolve("supersaiyan.json");
        String pristine = groupFile().toString();
        Files.writeString(file, pristine);
        loadConfig(true, 120.0D, 0.0D);

        org.bitwisemadness.dragonminezlore.patch.JsonFilePatch.apply(file,
                DaimaLimitBreakerPatch::correct);

        String afterFirst = Files.readString(file);
        assertTrue(Files.exists(file.resolveSibling(
                "supersaiyan.json.bak")),
                "the pristine file is backed up once before the write");
        assertEquals(pristine, Files.readString(file.resolveSibling(
                "supersaiyan.json.bak")),
                "the backup keeps the pristine first state");

        org.bitwisemadness.dragonminezlore.patch.JsonFilePatch.apply(file,
                DaimaLimitBreakerPatch::correct);
        assertEquals(afterFirst, Files.readString(file),
                "a second pass must be byte-stable");
    }

    @Test
    void theSharedCategoryToggleGatesTheModule() {
        loadConfig(false, 120.0D, 0.0D);
        assertFalse(new DaimaLimitBreakerPatch().shouldApply(),
                "toggle off = stock DMZ with no such form");
        loadConfig(true, 120.0D, 0.0D);
        assertTrue(new DaimaLimitBreakerPatch().shouldApply(),
                "the shipped stance rides patchFormEconomy");
    }

    @Test
    void theDisplayNameShipsAsALangKey() throws Exception {
        try (InputStream stream = getClass().getResourceAsStream(
                "/assets/dragonminez_lore/lang/en_us.json")) {
            assertTrue(stream != null, "the lang asset must ship in the jar");
            String json = new String(stream.readAllBytes(),
                    StandardCharsets.UTF_8);
            JsonObject lang = JsonParser.parseString(json).getAsJsonObject();
            assertEquals("SSJ 4 [D] Limit Breaker", lang.get(
                    "race.dragonminez.saiyan.form.supersaiyan."
                            + "supersaiyan4daimalb").getAsString(),
                    "the fallback prettifier can never render [D] - the "
                            + "lang key is the display name");
            assertEquals("SSJ 4 [GT] Limit Breaker", lang.get(
                    "race.dragonminez.saiyan.form.oozaru."
                            + "supersaiyan4lb").getAsString(),
                    "the GT variant's rename (owner directive) matches "
                            + "the [D] sibling's pattern");
        }
    }
}
//?}
