package org.bitwisemadness.dragonminezlore.patch;

//? if forge {
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import org.bitwisemadness.dragonminezlore.config.ServerConfig;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Pins the stack half of the form economy (issue #28 + the owner's
 * unstacked-hold ruling): kaioken's xN multiplier series against the
 * exact DMZ composition law, every stack form's primary drain solved for
 * the unstacked 120 s hold (ki for UI/UE with its stamina left at stock,
 * health for kaioken/overclock, stamina for mimicry - all landing in the
 * tolerance band), the lore matrix's incompatibleWith merges (stock
 * entries preserved, idempotent), the group-to-row mapping, and the
 * mastery table reaching the stack files.
 */
class StackEconomyPatchTest {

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

    private static JsonObject stackForm(double multiplier, double health) {
        JsonObject form = new JsonObject();
        form.addProperty("stackDrainMultiplier", multiplier);
        form.addProperty("healthDrain", health);
        JsonArray incompatible = new JsonArray();
        incompatible.add("ultimate.ultimate");
        form.add("incompatibleWith", incompatible);
        return form;
    }

    private static JsonObject kaiokenLevel(int skill, double health) {
        JsonObject form = stackForm(1.0D, health);
        form.addProperty("unlockOnSkillLevel", skill);
        return form;
    }

    private static boolean inBand(double hold) {
        return hold >= 100.0D && hold <= 160.0D;
    }

    @Test
    void kaiokenLevelsGetTheXnMultiplierAndASolvedHpBurn() {
        JsonObject levels = new JsonObject();
        JsonObject x2 = kaiokenLevel(1, 0.033D);
        JsonObject x3 = kaiokenLevel(2, 0.072D);
        JsonObject x4 = kaiokenLevel(3, 0.128D);
        JsonObject x10 = kaiokenLevel(4, 0.165D);
        JsonObject x20 = kaiokenLevel(5, 0.248D);
        JsonObject unknown = kaiokenLevel(99, 0.5D);
        levels.add("x2", x2);
        levels.add("x3", x3);
        levels.add("x4", x4);
        levels.add("x10", x10);
        levels.add("x20", x20);
        levels.add("x5", unknown);
        JsonObject root = file("kaioken", levels);
        loadConfig(true, 120.0D, 300.0D);

        assertTrue(StackEconomyPatch.correct(root, 2.0D),
                "the stock values differ from the ruling");
        assertEquals(1.0D, x2.get("stackDrainMultiplier").getAsDouble(), EPS,
                "x2 = 2/2 lands on the stock multiplier");
        assertEquals(1.5D, x3.get("stackDrainMultiplier").getAsDouble(), EPS);
        assertEquals(2.0D, x4.get("stackDrainMultiplier").getAsDouble(), EPS);
        assertEquals(5.0D, x10.get("stackDrainMultiplier").getAsDouble(), EPS);
        assertEquals(10.0D, x20.get("stackDrainMultiplier").getAsDouble(),
                EPS);

        // The unstacked-hold solve owns the HP burn now (classic anchor).
        FormEconomyCalibration.AnchorStats classic =
                FormEconomyCalibration.anchorStats(71);
        double pool = FormEconomyCalibration.healthPool(classic.vit());
        double regenRaw = FormEconomyCalibration.healthRegenRaw(
                classic.vit());
        double ratio = FormEconomyCalibration.secondaryRatio(classic, pool);
        for (JsonObject level : new JsonObject[] {x2, x3, x4, x10, x20}) {
            double written = level.get("healthDrain").getAsDouble();
            assertTrue(written > 0.0D,
                    "the stock burn is overwritten by the derivation");
        }
        double x2Hold = FormEconomyCalibration.achievedSecondaryHold(
                x2.get("healthDrain").getAsDouble(), pool, regenRaw, ratio,
                300.0D, 10.0D);
        assertTrue(inBand(x2Hold),
                "x2 unstacked must hold in the 100-160 s band, got "
                        + x2Hold);
        assertEquals(0.037317D, x2.get("healthDrain").getAsDouble(), EPS,
                "the classic-anchor HP solve under the runtime "
                        + "max(1, 40 x E) law (issue #8)");

        assertEquals(1.0D, unknown.get("stackDrainMultiplier").getAsDouble(),
                EPS, "levels outside the ruling are never touched");
        assertEquals(0.5D, unknown.get("healthDrain").getAsDouble(), EPS,
                "and their drains stay at stock");

        assertFalse(StackEconomyPatch.correct(root, 2.0D),
                "a second pass must report no change");
    }

    @Test
    void uiAndEgoSolveTheirKiAndLeaveStaminaAtStock() {
        JsonObject forms = new JsonObject();
        JsonObject sign = new JsonObject();
        sign.addProperty("energyDrain", 0.145D);
        sign.addProperty("staminaDrain", 0.032D);
        sign.addProperty("healthDrain", 0.0D);
        sign.addProperty("sagaRequisite", "buu_saga:35");
        JsonObject mastered = new JsonObject();
        mastered.addProperty("energyDrain", 0.165D);
        mastered.addProperty("staminaDrain", 0.064D);
        mastered.addProperty("healthDrain", 0.0D);
        mastered.addProperty("sagaRequisite", "");
        mastered.addProperty("formRequisite", "ultrainstinct.sign");
        forms.add("sign", sign);
        forms.add("mastered", mastered);
        JsonObject root = file("ultrainstinct", forms);
        loadConfig(true, 120.0D, 300.0D);

        assertTrue(StackEconomyPatch.correct(root, 2.0D));

        assertEquals(FormEconomyCalibration.solveEnergyDrain(10122, 120.0D,
                300.0D), sign.get("energyDrain").getAsDouble(), EPS,
                "the buu-era ki solve (the form's own drain)");
        assertEquals(FormEconomyCalibration.solveEnergyDrain(10122, 120.0D,
                300.0D), mastered.get("energyDrain").getAsDouble(), EPS,
                "the chain resolves mastered -> sign -> buu:35");
        assertEquals(0.032D, sign.get("staminaDrain").getAsDouble(), EPS,
                "stamina never binds behind the solved ki drain - stock "
                        + "stands");
        assertEquals(0.064D, mastered.get("staminaDrain").getAsDouble(), EPS);

        assertFalse(StackEconomyPatch.correct(root, 2.0D));
    }

    @Test
    void mimicryAndOverclockSolveTheirPrimaryResource() {
        JsonObject mimicryForms = new JsonObject();
        JsonObject mimicry = new JsonObject();
        mimicry.addProperty("energyDrain", 0.0D);
        mimicry.addProperty("staminaDrain", 0.08D);
        mimicry.addProperty("healthDrain", 0.0D);
        mimicry.addProperty("unlockOnSkillLevel", 1);
        mimicryForms.add("mimicry", mimicry);
        JsonObject mimicryRoot = file("mimicry", mimicryForms);

        JsonObject overclockForms = new JsonObject();
        JsonObject overclock = new JsonObject();
        overclock.addProperty("energyDrain", 0.0D);
        overclock.addProperty("staminaDrain", 0.0D);
        overclock.addProperty("healthDrain", 0.1D);
        overclock.addProperty("unlockOnSkillLevel", 1);
        overclockForms.add("overclock", overclock);
        JsonObject overclockRoot = file("overclock", overclockForms);
        loadConfig(true, 120.0D, 300.0D);

        assertTrue(StackEconomyPatch.correct(mimicryRoot, 2.0D));
        assertTrue(StackEconomyPatch.correct(overclockRoot, 2.0D));

        FormEconomyCalibration.AnchorStats classic =
                FormEconomyCalibration.anchorStats(71);
        double staminaPool = FormEconomyCalibration.staminaPool(
                classic.res());
        double staminaHold = FormEconomyCalibration.achievedSecondaryHold(
                mimicry.get("staminaDrain").getAsDouble(), staminaPool,
                FormEconomyCalibration.staminaRegenRaw(classic.vit(),
                        classic.res()),
                FormEconomyCalibration.secondaryRatio(classic, staminaPool),
                300.0D, 50.0D);
        assertTrue(inBand(staminaHold),
                "mimicry unstacked must hold in the band, got " + staminaHold);
        assertTrue(mimicry.get("staminaDrain").getAsDouble() < 0.08D,
                "the runtime-scaled law lowers the stock burn - stock "
                        + "0.08 holds only ~36 s at the classic anchor");

        double healthPool = FormEconomyCalibration.healthPool(classic.vit());
        double healthHold = FormEconomyCalibration.achievedSecondaryHold(
                overclock.get("healthDrain").getAsDouble(), healthPool,
                FormEconomyCalibration.healthRegenRaw(classic.vit()),
                FormEconomyCalibration.secondaryRatio(classic, healthPool),
                300.0D, 10.0D);
        assertTrue(inBand(healthHold),
                "overclock unstacked must hold in the band, got "
                        + healthHold);

        assertFalse(StackEconomyPatch.correct(mimicryRoot, 2.0D));
        assertFalse(StackEconomyPatch.correct(overclockRoot, 2.0D));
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
        assertEquals(9, incompatible.size(),
                "stock entry + the eight ruled exclusions");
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
                "the static fallback keeps its curated scope - the live "
                        + "universe widens it (issue #53)");

        List<String> ego = asList(egoSign);
        assertTrue(ego.contains("godforms.supersaiyanblue"),
                "UE refuses Blue - canon: UE replaces it");
        assertTrue(ego.contains("supersaiyan.supersaiyan2"),
                "UE refuses SSJ2");
        assertFalse(ego.contains("legendaryforms.ssjhybrid"),
                "the static fallback keeps the legendary cell - the live "
                        + "universe widens it (issue #53)");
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
                "the static fallback keeps its curated scope - the live "
                        + "universe widens it to every form");
        assertFalse(incompatible.contains("ssgrades.supersaiyan"),
                "same for the grades in the static fallback");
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
        assertEquals(StackEconomyPatch.KAIKEN_EXCLUDED,
                StackEconomyPatch.matrixFor("kaioken"),
                "kaioken refuses the Blue Evolution/Perfected pair "
                        + "(issue #53)");
        assertNull(StackEconomyPatch.matrixFor("overclock"),
                "groups outside the matrix are never touched");
        assertFalse(StackEconomyPatch.ULTIMATE_EXCLUDED
                .contains("oozaru.supersaiyan4fp"),
                "the merged-away FP id is dropped from the lists");
        assertFalse(StackEconomyPatch.UI_EXCLUDED
                .contains("oozaru.supersaiyan4fp"));
        assertFalse(StackEconomyPatch.UE_EXCLUDED
                .contains("oozaru.supersaiyan4fp"));
        assertTrue(StackEconomyPatch.GODKI_EXCLUDED
                .contains("supersaiyan.supersaiyan4"),
                "godki refuses both SSJ4s (issue #53)");
        assertTrue(StackEconomyPatch.GODKI_EXCLUDED
                .contains("oozaru.supersaiyan4"));
        assertTrue(StackEconomyPatch.GODKI_EXCLUDED
                .contains("supersaiyan.supersaiyan4daimalb"),
                "the [D] Limit Breaker is divine (issue #53)");
        assertTrue(StackEconomyPatch.GODKI_EXCLUDED
                .contains("oozaru.supersaiyan4lb"));
    }

    @Test
    void theStatesRefuseEveryLiveFormOutsideTheirOwnGroup() {
        Set<String> universe = Set.of("ssgrades.supersaiyan",
                "supersaiyan.supersaiyan2", "godforms.supersaiyangod",
                "kaioken.x2", "ultimate.ultimate", "giant.giant",
                "ultrainstinct.sign", "ultrainstinct.mastered");

        List<String> ui = StackEconomyPatch.matrixFor("ultrainstinct",
                universe);
        assertTrue(ui.contains("ssgrades.supersaiyan"),
                "the state refuses a mortal form");
        assertTrue(ui.contains("supersaiyan.supersaiyan2"),
                "the state refuses SSJ2 (no more allowed cells)");
        assertTrue(ui.contains("godforms.supersaiyangod"),
                "the state refuses the god line");
        assertTrue(ui.contains("kaioken.x2"),
                "the state refuses other stacks");
        assertTrue(ui.contains("ultimate.ultimate"),
                "the state refuses its sibling states");
        assertFalse(ui.contains("ultrainstinct.sign"),
                "never its own group");
        assertFalse(ui.contains("ultrainstinct.mastered"));

        assertEquals(StackEconomyPatch.KAIKEN_EXCLUDED,
                StackEconomyPatch.matrixFor("kaioken", universe),
                "non-state rows are never widened by the universe");
        assertEquals(StackEconomyPatch.GODKI_EXCLUDED,
                StackEconomyPatch.matrixFor("godkienhancement", universe));
        assertNull(StackEconomyPatch.matrixFor("overclock", universe),
                "groups outside the matrix stay untouched");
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
        levels.add("x3", kaiokenLevel(2, 0.072D));
        Path file = tempDir.resolve("forms/kaioken.json");
        Files.createDirectories(file.getParent());
        String pristine = file("kaioken", levels).toString();
        Files.writeString(file, pristine);
        loadConfig(true, 120.0D, 300.0D);

        StackEconomyPatch.patchFile(file, 2.0D);

        String afterFirst = Files.readString(file);
        assertTrue(Files.exists(file.resolveSibling("kaioken.json.bak")),
                "the pristine file is backed up once");
        assertEquals(pristine, Files.readString(file.resolveSibling(
                "kaioken.json.bak")),
                "the backup keeps the pristine first state");

        StackEconomyPatch.patchFile(file, 2.0D);
        assertEquals(afterFirst, Files.readString(file),
                "a second pass must be byte-stable");
    }

    private static List<String> asList(JsonObject form) {
        return form.getAsJsonArray("incompatibleWith").asList().stream()
                .map(element -> element.getAsString()).toList();
    }
}
//?}
