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
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import org.bitwisemadness.dragonminezlore.config.ServerConfig;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Pins the form-economy patch module (issue #28): the resolution walk
 * (own saga gate -> formRequisite chain -> approved era guess), the race
 * pass writing the posted ship-list values idempotently (second pass
 * byte-stable, backup once, free forms and unknown gates at stock, the
 * mastery family table applied), the knob driving the derivation, the
 * stack-anchor capture, and the category toggle gating the filesystem.
 */
class FormEconomyPatchTest {

    private static final double EPS = 1.0E-9D;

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

    private static JsonObject file(String group, JsonObject forms) {
        JsonObject root = new JsonObject();
        root.addProperty("groupName", group);
        root.add("forms", forms);
        return root;
    }

    private static JsonObject form(String saga, String req, double drain) {
        JsonObject form = new JsonObject();
        if (saga != null) {
            form.addProperty("sagaRequisite", saga);
        }
        if (req != null) {
            form.addProperty("formRequisite", req);
        }
        form.addProperty("energyDrain", drain);
        return form;
    }

    private static double drainOf(Path file) throws java.io.IOException {
        JsonObject root = JsonParser.parseString(Files.readString(file))
                .getAsJsonObject();
        return root.getAsJsonObject("forms").entrySet().stream()
                .filter(entry -> entry.getKey().equals("super")
                        || entry.getKey().equals("second"))
                .mapToDouble(entry -> entry.getValue().getAsJsonObject()
                        .get("energyDrain").getAsDouble())
                .findFirst().orElseThrow();
    }

    @Test
    void resolveWalkPrefersOwnGateThenChainThenRootGuess() {
        Map<String, FormEconomyPatch.FormRef> index = new HashMap<>();
        index.put("g.gated",
                new FormEconomyPatch.FormRef("classic_saga:46", ""));
        index.put("g.chained",
                new FormEconomyPatch.FormRef("", "g.gated"));
        index.put("g.root", new FormEconomyPatch.FormRef("", ""));
        index.put("g.lost", new FormEconomyPatch.FormRef("", "g.missing"));
        index.put("g.loop", new FormEconomyPatch.FormRef("", "g.loop"));
        index.put("g.unknownSaga", new FormEconomyPatch.FormRef(
                "mystery_saga:9", "g.gated"));
        index.put("oozaru.oozaru", new FormEconomyPatch.FormRef("", ""));

        assertEquals(71, FormEconomyPatch.resolveExpected("g.gated", index,
                new HashSet<>(), 0), "own saga gate wins");
        assertEquals(71, FormEconomyPatch.resolveExpected("g.chained", index,
                new HashSet<>(), 0), "the chain walks to the gated form");
        assertEquals(71, FormEconomyPatch.resolveExpected("g.unknownSaga",
                index, new HashSet<>(), 0),
                "an unknown saga token falls through to the chain instead "
                        + "of leaving the form at stock");
        assertEquals(71, FormEconomyPatch.resolveExpected("oozaru.oozaru",
                index, new HashSet<>(), 0),
                "a root without a gate falls back to the era guess");
        assertNull(FormEconomyPatch.resolveExpected("g.lost", index,
                new HashSet<>(), 0),
                "a gate that resolves nowhere stays at stock");
        assertNull(FormEconomyPatch.resolveExpected("g.loop", index,
                new HashSet<>(), 0),
                "a requisite cycle terminates instead of recursing");
    }

    @Test
    void theRacePassWritesTheShipListOnceAndSparesFreeForms()
            throws Exception {
        JsonObject superForms = new JsonObject();
        superForms.add("super", form("classic_saga:46", null, 99.0D));
        superForms.add("free", form("classic_saga:46", null, 0.0D));
        superForms.add("unknown", form("mystery_saga:9", null, 99.0D));
        JsonObject evolution = new JsonObject();
        evolution.add("second", form(null, "superforms.super", 99.0D));
        Path race = tempDir.resolve("races/saiyan");
        Files.createDirectories(race.resolve("forms"));
        String pristine = file("superforms", superForms).toString();
        Files.writeString(race.resolve("forms/superforms.json"), pristine);
        Files.writeString(race.resolve("forms/evolutionforms.json"),
                file("evolutionforms", evolution).toString());

        loadConfig(true, 120.0D, 0.0D);
        FormEconomyPatch.patchRace(race);

        Path superFile = race.resolve("forms/superforms.json");
        Path evolutionFile = race.resolve("forms/evolutionforms.json");
        assertEquals(0.073262D, drainOf(superFile), EPS,
                "the classic-anchor row of the posted ship list");
        assertEquals(0.073262D, drainOf(evolutionFile), EPS,
                "the chain resolves across files of the same race");
        JsonObject written = JsonParser.parseString(
                Files.readString(superFile)).getAsJsonObject();
        JsonObject writtenForms = written.getAsJsonObject("forms");
        assertEquals(0.0D, writtenForms.getAsJsonObject("free")
                .get("energyDrain").getAsDouble(), EPS,
                "the 26 loreful free forms keep energyDrain 0");
        assertEquals(99.0D, writtenForms.getAsJsonObject("unknown")
                .get("energyDrain").getAsDouble(), EPS,
                "a gate outside the parity table stays at stock");
        assertTrue(Files.exists(superFile.resolveSibling(
                "superforms.json.bak")),
                "the pristine file is backed up once before the write");

        String afterFirst = Files.readString(superFile);
        FormEconomyPatch.patchRace(race);
        assertEquals(afterFirst, Files.readString(superFile),
                "a second pass must be byte-stable");
        assertEquals(pristine,
                Files.readString(superFile.resolveSibling(
                        "superforms.json.bak")),
                "the backup keeps the pristine first state");
    }

    @Test
    void theKnobDrivesTheWrittenValue() throws Exception {
        JsonObject superForms = new JsonObject();
        superForms.add("super", form("classic_saga:46", null, 99.0D));
        Path race = tempDir.resolve("races/saiyan");
        Files.createDirectories(race.resolve("forms"));
        Files.writeString(race.resolve("forms/superforms.json"),
                file("superforms", superForms).toString());

        loadConfig(true, 30.0D, 0.0D);
        FormEconomyPatch.patchRace(race);

        assertEquals(0.146525D, drainOf(race.resolve(
                "forms/superforms.json")), EPS,
                "formHoldSeconds 30 re-solves the same form");
    }

    @Test
    void theMasteryTableIsAppliedWhereTheLiveFileDiffers()
            throws Exception {
        JsonObject grades = new JsonObject();
        JsonObject grade1 = form("classic_saga:46", null, 99.0D);
        grade1.addProperty("maxStatsMultiplier", 1.667D);
        grade1.addProperty("customKey", "kept");
        grades.add("supersaiyan", grade1);
        Path race = tempDir.resolve("races/saiyan");
        Files.createDirectories(race.resolve("forms"));
        Files.writeString(race.resolve("forms/ssgrades.json"),
                file("ssgrades", grades).toString());

        loadConfig(true, 120.0D, 0.0D);
        FormEconomyPatch.patchRace(race);

        JsonObject written = JsonParser.parseString(Files.readString(
                race.resolve("forms/ssgrades.json"))).getAsJsonObject();
        JsonObject written1 = written.getAsJsonObject("forms")
                .getAsJsonObject("supersaiyan");
        assertEquals(1.5D, written1.get("maxStatsMultiplier").getAsDouble(),
                EPS, "grade 1 no longer out-grows its successors");
        assertEquals("kept", written1.get("customKey").getAsString(),
                "foreign keys survive the correction");
    }

    @Test
    void theAnchorMultiplierIsCapturedForTheKaiokenSeries()
            throws Exception {
        JsonObject grades = new JsonObject();
        JsonObject grade1 = form("classic_saga:46", null, 99.0D);
        grade1.addProperty("stackDrainMultiplier", 2.5D);
        grades.add("supersaiyan", grade1);
        Path race = tempDir.resolve("races/saiyan");
        Files.createDirectories(race.resolve("forms"));
        Files.writeString(race.resolve("forms/ssgrades.json"),
                file("ssgrades", grades).toString());

        double[] anchor = {2.0D};
        boolean[] found = {false};
        FormEconomyPatch.patchRace(race, anchor, found);

        assertTrue(found[0], "the anchor form's multiplier is read");
        assertEquals(2.5D, anchor[0], EPS,
                "the kaioken series calibrates against the live anchor");
    }

    @Test
    void theCategoryToggleGatesTheModule() {
        loadConfig(false, 120.0D, 0.0D);
        assertFalse(new FormEconomyPatch().shouldApply(),
                "a disabled category must not touch the filesystem");
        loadConfig(true, 120.0D, 0.0D);
        assertTrue(new FormEconomyPatch().shouldApply(),
                "the shipped stance is on");
    }
}
//?}
