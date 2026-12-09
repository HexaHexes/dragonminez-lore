package org.bitwisemadness.dragonminezlore.patch;

//? if forge {
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Pins the stack half of the form economy (issue #28): kaioken's xN
 * multiplier series against the exact DMZ composition law, the zeroed HP
 * burn the ruling supersedes, the lore matrix's incompatibleWith merges
 * (stock entries preserved, idempotent), the group-to-row mapping, and
 * the mastery table reaching the stack files.
 */
class StackEconomyPatchTest {

    private static final double EPS = 1.0E-9D;

    @TempDir
    Path tempDir;

    private static JsonObject file(String group, JsonObject forms) {
        JsonObject root = new JsonObject();
        root.addProperty("groupName", group);
        root.add("forms", forms);
        return root;
    }

    private static JsonObject stackForm(double multiplier, double health) {
        JsonObject form = new JsonObject();
        form.addProperty("stackDrainMultiplier", multiplier);
        form.addProperty("healthDrain", health);
        JsonArray incompatible = new JsonArray();
        incompatible.add("ultimate.ultimate");
        form.add("incompatibleWith", incompatible);
        return form;
    }

    @Test
    void kaiokenLevelsGetTheXnMultiplierAndAZeroedHpBurn() {
        JsonObject levels = new JsonObject();
        JsonObject x2 = stackForm(1.0D, 0.033D);
        JsonObject x3 = stackForm(1.0D, 0.072D);
        JsonObject x4 = stackForm(1.0D, 0.128D);
        JsonObject x10 = stackForm(1.0D, 0.165D);
        JsonObject x20 = stackForm(1.0D, 0.248D);
        JsonObject unknown = stackForm(1.0D, 0.5D);
        levels.add("x2", x2);
        levels.add("x3", x3);
        levels.add("x4", x4);
        levels.add("x10", x10);
        levels.add("x20", x20);
        levels.add("x5", unknown);
        JsonObject root = file("kaioken", levels);

        assertTrue(StackEconomyPatch.correct(root, 2.0D),
                "the stock values differ from the ruling");
        assertEquals(1.0D, x2.get("stackDrainMultiplier").getAsDouble(), EPS,
                "x2 = 2/2 lands on the stock multiplier");
        assertEquals(1.5D, x3.get("stackDrainMultiplier").getAsDouble(), EPS);
        assertEquals(2.0D, x4.get("stackDrainMultiplier").getAsDouble(), EPS);
        assertEquals(5.0D, x10.get("stackDrainMultiplier").getAsDouble(), EPS);
        assertEquals(10.0D, x20.get("stackDrainMultiplier").getAsDouble(),
                EPS);
        for (JsonObject level : new JsonObject[] {x2, x3, x4, x10, x20}) {
            assertEquals(0.0D, level.get("healthDrain").getAsDouble(), EPS,
                    "the xN ki burden is the whole calibration - the HP "
                            + "burn is zeroed per the ruling");
        }
        assertEquals(1.0D, unknown.get("stackDrainMultiplier").getAsDouble(),
                EPS, "levels outside the ruling are never touched");
        assertEquals(0.5D, unknown.get("healthDrain").getAsDouble(), EPS);

        assertFalse(StackEconomyPatch.correct(root, 2.0D),
                "a second pass must report no change");
    }

    @Test
    void theMatrixMergesAndPreservesStockEntries() {
        JsonObject forms = new JsonObject();
        JsonObject controlled = stackForm(1.2D, 0.0D);
        JsonObject rage = stackForm(1.35D, 0.0D);
        forms.add("controlled", controlled);
        forms.add("rage", rage);
        JsonObject root = file("godkienhancement", forms);

        assertTrue(StackEconomyPatch.correct(root, 2.0D),
                "the mortal-only exclusions are added");
        List<String> incompatible = controlled.getAsJsonArray(
                "incompatibleWith").asList().stream()
                .map(element -> element.getAsString()).toList();
        assertEquals(6, incompatible.size(),
                "stock entry + the five ruled exclusions");
        assertTrue(incompatible.contains("ultimate.ultimate"),
                "the stock entry survives exactly as written");
        assertTrue(incompatible.contains("godforms.supersaiyangod"),
                "SSG never stacks with god-ki enhancement");
        assertTrue(incompatible.contains("godforms.supersaiyanblueevolved"),
                "the Blue line never stacks either");
        assertTrue(incompatible.contains("oozaru.supersaiyan4lb"),
                "the divine Limit Breaker is excluded by name");
        assertFalse(incompatible.contains("ssgrades.supersaiyan"),
                "mortal SSJ stays allowed (the ruling's yes column)");
        assertEquals(incompatible, rage.getAsJsonArray("incompatibleWith")
                .asList().stream().map(element -> element.getAsString())
                .toList(), "every form of the group gets the same row");

        assertFalse(StackEconomyPatch.correct(root, 2.0D),
                "a second pass must report no change");
    }

    @Test
    void uiAndEgoRowsSplitOnTheLegendaryAndGodLines() {
        JsonObject forms = new JsonObject();
        JsonObject uiSign = stackForm(2.0D, 0.0D);
        JsonObject egoSign = stackForm(2.0D, 0.0D);
        forms.add("sign", uiSign);
        JsonObject uiRoot = file("ultrainstinct", forms);
        JsonObject egoForms = new JsonObject();
        egoForms.add("sign", egoSign);
        JsonObject egoRoot = file("ultraego", egoForms);

        StackEconomyPatch.correct(uiRoot, 2.0D);
        StackEconomyPatch.correct(egoRoot, 2.0D);

        List<String> ui = asList(uiSign);
        assertTrue(ui.contains("ssgrades.supersaiyangrade3"),
                "UI refuses every SSJ grade");
        assertTrue(ui.contains("supersaiyan.supersaiyanmastered"),
                "UI refuses the mastered form too");
        assertTrue(ui.contains("legendaryforms.ssjlegendary4"),
                "UI refuses the legendary line");
        assertFalse(ui.contains("godforms.supersaiyangod"),
                "UI stacks with god forms (the matrix's yes)");

        List<String> ego = asList(egoSign);
        assertTrue(ego.contains("godforms.supersaiyanblue"),
                "UE refuses Blue - canon: UE replaces it");
        assertTrue(ego.contains("supersaiyan.supersaiyan2"),
                "UE refuses SSJ2");
        assertFalse(ego.contains("legendaryforms.ssjhybrid"),
                "the legendary cell stays allowed (flagged, not removed)");
    }

    @Test
    void ultimateKeepsItsStockEntryAndGainsTheRuledExclusions() {
        JsonObject forms = new JsonObject();
        JsonObject ultimate = stackForm(1.0D, 0.0D);
        forms.add("ultimate", ultimate);
        JsonObject root = file("ultimate", forms);

        StackEconomyPatch.correct(root, 2.0D);

        List<String> incompatible = asList(ultimate);
        assertTrue(incompatible.contains("ultimate.ultimate"),
                "the stock entry survives");
        assertTrue(incompatible.contains("supersaiyan.supersaiyan3"),
                "ultimate refuses SSJ3");
        assertTrue(incompatible.contains("oozaru.supersaiyan4lb"),
                "ultimate refuses the SSJ4 line");
        assertTrue(incompatible.contains("godforms.supersaiyangod"),
                "ultimate refuses the god line");
        assertTrue(incompatible.contains("legendaryforms.ikari"),
                "ultimate refuses the legendary line");
        assertFalse(incompatible.contains("supersaiyan.supersaiyan2"),
                "SSJ2 is the flagged-but-allowed cell");
        assertFalse(incompatible.contains("ssgrades.supersaiyan"),
                "Gohan keeps SSJ - the grades stay allowed");
    }

    @Test
    void onlyTheRuledGroupsGetARow() {
        assertEquals(StackEconomyPatch.GODKI_EXCLUDED,
                StackEconomyPatch.matrixFor("godkienhancement"));
        assertEquals(StackEconomyPatch.ULTIMATE_EXCLUDED,
                StackEconomyPatch.matrixFor("ultimate"));
        assertEquals(StackEconomyPatch.UI_EXCLUDED,
                StackEconomyPatch.matrixFor("ultrainstinct"));
        assertEquals(StackEconomyPatch.UE_EXCLUDED,
                StackEconomyPatch.matrixFor("ultraego"));
        assertNull(StackEconomyPatch.matrixFor("kaioken"),
                "kaioken stacks universally - stock list untouched");
        assertNull(StackEconomyPatch.matrixFor("overclock"),
                "groups outside the matrix are never touched");
    }

    @Test
    void theMasteryTableReachesTheStackFiles() {
        JsonObject ultimate = new JsonObject();
        ultimate.addProperty("maxMastery", 0.0D);
        ultimate.addProperty("maxCostMultiplier", 0.5D);
        ultimate.addProperty("maxStatsMultiplier", 1.0D);
        JsonObject forms = new JsonObject();
        forms.add("ultimate", ultimate);
        JsonObject root = file("ultimate", forms);

        StackEconomyPatch.correct(root, 2.0D);

        assertEquals(100.0D, ultimate.get("maxMastery").getAsDouble(), EPS,
                "the design row's cap - stock 0 disables mastery bonuses");
        assertEquals(1.5D, ultimate.get("maxStatsMultiplier").getAsDouble(),
                EPS, "the flagged reversal");
        assertEquals(0.5D, ultimate.get("maxCostMultiplier").getAsDouble(),
                EPS, "the keep-row value already stands");
    }

    @Test
    void theFilePassBacksUpOnceAndStaysByteStable() throws Exception {
        JsonObject levels = new JsonObject();
        JsonObject x3 = stackForm(1.0D, 0.072D);
        levels.add("x3", x3);
        Path file = tempDir.resolve("forms/kaioken.json");
        Files.createDirectories(file.getParent());
        Files.writeString(file, file("kaioken", levels).toString());

        StackEconomyPatch.patchFile(file, 2.0D);

        String afterFirst = Files.readString(file);
        assertTrue(Files.exists(file.resolveSibling("kaioken.json.bak")),
                "the pristine file is backed up once");
        StackEconomyPatch.patchFile(file, 2.0D);
        assertEquals(afterFirst, Files.readString(file),
                "a second pass must be byte-stable");
        assertEquals(file("kaioken", levels).toString(),
                Files.readString(file.resolveSibling("kaioken.json.bak")),
                "the backup keeps the pristine first state");
    }

    private static List<String> asList(JsonObject form) {
        return form.getAsJsonArray("incompatibleWith").asList().stream()
                .map(element -> element.getAsString()).toList();
    }
}
//?}
