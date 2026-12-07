package org.bitwisemadness.dragonminezlore.patch;

//? if forge {
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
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
 * Pins the hits-to-kill patch module (issue #27): the anchor is read
 * from the three source files with DMZ's code defaults as fallbacks, the
 * four derived keys are written idempotently (second pass byte-stable,
 * backup created once, foreign keys untouched), a missing anchor skips
 * the pass, and the category toggle gates the filesystem.
 */
class HitsToKillPatchTest {

    @TempDir
    Path tempDir;

    private static JsonObject stats() {
        JsonObject scaling = new JsonObject();
        scaling.addProperty("DEF_scaling", 0.24D);
        scaling.addProperty("VIT_scaling", 1.8D);
        scaling.addProperty("VIT_scaling_max", 7.2D);
        JsonObject warrior = new JsonObject();
        warrior.add("statScaling", scaling);
        JsonObject classes = new JsonObject();
        classes.add("warrior", warrior);
        JsonObject root = new JsonObject();
        root.add("classes", classes);
        return root;
    }

    private static JsonObject general() {
        JsonObject gameplay = new JsonObject();
        gameplay.addProperty("vitCurveKnee", 100000.0D);
        gameplay.addProperty("maxValue", 1000000.0D);
        JsonObject root = new JsonObject();
        root.add("gameplay", gameplay);
        return root;
    }

    private static JsonObject combat() {
        JsonObject root = new JsonObject();
        root.addProperty("configVersion", "2.2.1");
        root.addProperty("defenseSoftcapReduction", 0.5D);
        root.addProperty("defenseSoftcapStatFraction", 0.015D);
        root.addProperty("defenseHardcapStatFraction", 0.05D);
        root.addProperty("baseDamageReductionCap", 0.88D);
        root.addProperty("flatMitigationMaxAbsorbFraction", 0.8D);
        root.addProperty("enableAdaptativeDefenseMitigation", true);
        root.addProperty("adaptativeMitigationParityRatio", 1.0D);
        root.addProperty("adaptativeMitigationParityValue", 0.15D);
        root.addProperty("adaptativeMitigationZeroRatio", 14.0D);
        root.addProperty("adaptativeDefenseMitigationCap", 0.65D);
        return root;
    }

    /** Loads this mod's spec with synthetic values, as a boot would. */
    private static void loadConfig(boolean patch, int target) {
        CommentedConfig config = TomlFilePatch.newConfig();
        config.set(ServerConfig.PATCH_HITS_TO_KILL_KEY, patch);
        config.set(ServerConfig.TARGET_HITS_TO_KILL_KEY, target);
        ServerConfig.SPEC.setConfig(config);
    }

    @Test
    void readInputsExtractsTheAnchor() {
        HitsToKillCalibration.Inputs inputs = HitsToKillPatch.readInputs(
                combat(), stats(), general(), 8.0D);

        assertNotNull(inputs, "the three files together form a valid anchor");
        assertEquals(8.0D, inputs.targetHits());
        assertEquals(0.24D, inputs.defScaling());
        assertEquals(1.8D, inputs.vitScaling());
        assertEquals(7.2D, inputs.vitScalingMax());
        assertEquals(100000.0D, inputs.vitKnee());
        assertEquals(1000000.0D, inputs.maxValue());
        assertEquals(0.88D, inputs.drCap());
        assertEquals(0.8D, inputs.absorbFraction());
    }

    @Test
    void missingGameplayKeysFallBackToDmzCodeDefaults() {
        HitsToKillCalibration.Inputs inputs = HitsToKillPatch.readInputs(
                combat(), stats(), new JsonObject(), 8.0D);

        assertNotNull(inputs);
        assertEquals(16000.0D, inputs.vitKnee(),
                "DMZ's code default knee, not a guess");
        assertEquals(1000000.0D, inputs.maxValue());
    }

    @Test
    void aMissingWarriorScalingSkipsThePass() {
        assertNull(HitsToKillPatch.readInputs(combat(), new JsonObject(),
                general(), 8.0D),
                "no anchor file means no calibration, never a guessed one");
    }

    @Test
    void correctAdaptiveWritesFourKeysIdempotentlyAndSparesTheRest() {
        JsonObject root = combat();
        HitsToKillCalibration.Result derived = HitsToKillCalibration.calibrate(
                HitsToKillPatch.readInputs(root, stats(), general(), 8.0D));

        assertTrue(HitsToKillPatch.correctAdaptive(root, derived));
        assertEquals(derived.parityRatio(),
                root.get("adaptativeMitigationParityRatio").getAsDouble(), 0.0);
        assertEquals(derived.parityValue(),
                root.get("adaptativeMitigationParityValue").getAsDouble(), 0.0);
        assertEquals(derived.zeroRatio(),
                root.get("adaptativeMitigationZeroRatio").getAsDouble(), 0.0);
        assertEquals(derived.cap(),
                root.get("adaptativeDefenseMitigationCap").getAsDouble(), 0.0);

        assertFalse(HitsToKillPatch.correctAdaptive(root, derived),
                "a second pass with the same inputs must report no change");
        assertEquals("2.2.1", root.get("configVersion").getAsString(),
                "foreign keys survive the correction");
        assertTrue(root.get("enableAdaptativeDefenseMitigation").getAsBoolean(),
                "DMZ's own enable switch is never touched");
        assertEquals(0.5D, root.get("defenseSoftcapReduction").getAsDouble(),
                0.0, "the read parameters are never rewritten");
    }

    @Test
    void theFilePassDerivesBacksUpOnceAndStaysByteStable() throws Exception {
        Path combat = tempDir.resolve("combat.json");
        Path stats = tempDir.resolve("stats.json");
        Path general = tempDir.resolve("general-server.json");
        Files.writeString(combat, combat().toString());
        Files.writeString(stats, stats().toString());
        Files.writeString(general, general().toString());

        HitsToKillPatch.apply(combat, stats, general, 8.0D);

        JsonObject written = JsonParser.parseString(Files.readString(combat))
                .getAsJsonObject();
        HitsToKillCalibration.Result derived = HitsToKillCalibration.calibrate(
                HitsToKillPatch.readInputs(combat(), stats(), general(), 8.0D));
        assertEquals(derived.parityValue(),
                written.get("adaptativeMitigationParityValue").getAsDouble(),
                0.0, "the file carries the derived value");
        assertTrue(Files.exists(tempDir.resolve("combat.json.bak")),
                "the pristine file is backed up once before the first write");

        String afterFirst = Files.readString(combat);
        HitsToKillPatch.apply(combat, stats, general, 8.0D);
        assertEquals(afterFirst, Files.readString(combat),
                "a second pass must be byte-stable");
        assertEquals(combat().toString(),
                Files.readString(tempDir.resolve("combat.json.bak")),
                "the backup keeps the pristine first state, never overwritten");
    }

    @Test
    void aMissingAnchorFileLeavesCombatUntouched() throws Exception {
        Path combat = tempDir.resolve("combat.json");
        Files.writeString(combat, combat().toString());

        HitsToKillPatch.apply(combat, tempDir.resolve("absent.json"),
                tempDir.resolve("general-server.json"), 8.0D);

        assertEquals(combat().toString(), Files.readString(combat),
                "without an anchor the combat file must not be written");
        assertFalse(Files.exists(tempDir.resolve("combat.json.bak")),
                "no change means no backup");
    }

    @Test
    void theCategoryToggleGatesTheFilesystem() {
        loadConfig(false, 8);
        assertFalse(new HitsToKillPatch().shouldApply(),
                "a disabled category must not touch the filesystem");
        loadConfig(true, 8);
        assertTrue(new HitsToKillPatch().shouldApply(),
                "the shipped stance is on with the default target");
    }
}
//?}
