package org.bitwisemadness.dragonminezlore.patch;

//? if forge {
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import org.bitwisemadness.dragonminezlore.config.ServerConfig;
import org.junit.jupiter.api.Test;

/**
 * Pins the signed canon form-multiplier table (issue #53): the 122-row
 * inventory, the compression curve (exact identity at 1.0, the early
 * climb preserved, band relations invariant at any ratio), the start
 * resolution (cap always lands on the target, kaioken flat, the
 * engine's {@code <= 1} gate), the band guard's verdicts, the mastery
 * economy writes (arc-percent unlock and stack gates, the vit/ene lock,
 * knob-off = stock), the owner's SSB inheritance spec, per-form start
 * overrides, the gate, and idempotence.
 */
class FormMultiplierPatchTest {

    /** The signed table's row count (the owner's signature). */
    private static final int SIGNED_ROWS = 122;

    /** Loads this mod's spec with the issue #53 knobs, as a boot would. */
    private static void loadConfig(boolean patch) {
        CommentedConfig config = TomlFilePatch.newConfig();
        config.set(ServerConfig.PATCH_FORM_MULTIPLIERS_KEY, patch);
        config.set(ServerConfig.FORM_MAX_MASTERY_KEY, 1000);
        config.set(ServerConfig.FORM_START_PERCENT_KEY, 50);
        config.set(ServerConfig.FORM_START_OVERRIDES_KEY, List.of());
        config.set(ServerConfig.FORM_MAX_DEVIATION_PERCENT_KEY, 15);
        config.set(ServerConfig.FORM_COMPRESSION_KEY, 1.0D);
        config.set(ServerConfig.FORM_UNLOCK_MASTERY_KEY, 25);
        config.set(ServerConfig.FORM_STACK_MASTERY_KEY, 10);
        config.set(ServerConfig.FORM_INHERIT_MASTERY_PERCENT_KEY, 25);
        ServerConfig.SPEC.setConfig(config);
    }

    /** A context at the shipped defaults: 1.0 compression, 50% start. */
    private static FormMultiplierPatch.Context context() {
        return context(1.0D, Map.of(), 50, 1000, 25, 10, 25);
    }

    private static FormMultiplierPatch.Context context(double compression,
            Map<String, Integer> overrides, int startPercent, int maxMastery,
            int unlock, int stack, int inherit) {
        return new FormMultiplierPatch.Context(
                FormMultiplierPatch.resolveValues(compression), overrides,
                startPercent, maxMastery, unlock, stack, inherit,
                new HashSet<>(), new HashSet<>());
    }

    private static JsonObject formFile(String group, JsonObject forms) {
        JsonObject root = new JsonObject();
        root.addProperty("groupName", group);
        root.add("forms", forms);
        return root;
    }

    /** A form with the stock field set the patch writes over. */
    private static JsonObject stockForm() {
        JsonObject form = new JsonObject();
        form.addProperty("strMultiplier", 1.6D);
        form.addProperty("skpMultiplier", 1.6D);
        form.addProperty("defMultiplier", 1.5D);
        form.addProperty("pwrMultiplier", 1.85D);
        form.addProperty("vitMultiplier", 1.0D);
        form.addProperty("eneMultiplier", 1.0D);
        form.addProperty("maxStatsMultiplier", 1.5D);
        form.addProperty("maxMastery", 100.0D);
        form.addProperty("unlockOnMastery", 0.0D);
        form.addProperty("stackOnMastery", 25.0D);
        return form;
    }

    @Test
    void theSignedTableIsCompleteAndConsistent() {
        assertEquals(SIGNED_ROWS, FormMultiplierPatch.TABLE.size(),
                "every signed row ships");
        assertEquals(50.0D, FormMultiplierPatch.TABLE
                .get("saiyan/ssgrades.supersaiyan").target(), 0.0D);
        assertEquals(400.0D, FormMultiplierPatch.TABLE
                .get("saiyan/supersaiyan.supersaiyan3").target(), 0.0D);
        assertTrue(FormMultiplierPatch.TABLE
                .get("saiyan/godforms.supersaiyanblueevolved").derived(),
                "the band members are derived rows, not fixed targets");
        assertEquals(100.0D, FormMultiplierPatch.TABLE
                .get("human/superforms.fullpower").target(), 0.0D,
                "the human row keeps its own value");
        assertEquals(50.0D, FormMultiplierPatch.TABLE
                .get("namekian/superforms.fullpower").target(), 0.0D,
                "the group name repeats across races - the race "
                        + "qualifies the key");
        assertEquals(20000000.0D, FormMultiplierPatch
                .resolveValues(1.0D)
                .get("saiyan/godforms.supersaiyanblueevolved"), 0.0D,
                "the derived band member resolves to its signed target");
        for (String key : List.of("kaioken.x2", "kaioken.x3",
                "kaioken.x4", "kaioken.x10", "kaioken.x20")) {
            assertTrue(FormMultiplierPatch.TABLE.get(key).flat(),
                    key + " is kaioken-flat");
        }
        assertEquals(20.0D, FormMultiplierPatch.TABLE
                .get("kaioken.x20").target(), 0.0D);
        for (Map.Entry<String, FormMultiplierPatch.Spec> entry
                : FormMultiplierPatch.TABLE.entrySet()) {
            FormMultiplierPatch.Spec spec = entry.getValue();
            assertFalse(spec.flat() && spec.derived(),
                    entry.getKey() + " cannot be flat and derived");
            if (spec.derived()) {
                assertNotNull(FormMultiplierPatch.TABLE.get(spec.anchor()),
                        entry.getKey() + " resolves against a signed anchor");
            } else {
                assertTrue(spec.target() > 0.0D,
                        entry.getKey() + " has a positive target");
            }
        }
    }

    @Test
    void compressionIsTheExactIdentityAtOne() {
        Map<String, Double> values = FormMultiplierPatch.resolveValues(1.0D);
        assertEquals(1000000.0D,
                values.get("saiyan/godforms.supersaiyanblue"), 0.0D,
                "the divine band is exact");
        assertEquals(1150000.0D, values
                .get("saiyan/supersaiyan.supersaiyan4daimalb"), 0.0D,
                "the LB lands exactly on the signed band step");
        assertEquals(20000000.0D, values
                .get("saiyan/godforms.supersaiyanblueperfected"), 0.0D);
        assertEquals(26000000.0D, values.get("ultrainstinct.mastered"),
                0.0D);
        assertEquals(400.0D, values.get("saiyan/supersaiyan.supersaiyan3"),
                0.0D);
        assertEquals(10.0D, values.get("saiyan/oozaru.oozaru"), 0.0D);
        assertEquals(20.0D, values.get("kaioken.x20"), 0.0D);
    }

    @Test
    void compressionKeepsTheEarlyClimbAndShrinksTheTop() {
        assertEquals(400.0D, FormMultiplierPatch.compress(400.0D, 0.75D),
                0.0D, "SSJ3 is the anchor");
        assertEquals(50.0D, FormMultiplierPatch.compress(50.0D, 0.75D),
                0.0D, "T1 never moves");
        assertEquals(10.0D, FormMultiplierPatch.compress(10.0D, 0.5D),
                0.0D, "the classic tier never moves");
        double divine = FormMultiplierPatch.compress(1000000.0D, 0.75D);
        double god = FormMultiplierPatch.compress(20000.0D, 0.75D);
        double ultimate = FormMultiplierPatch.compress(1125.0D, 0.75D);
        assertTrue(divine < 1000000.0D && divine > 400.0D,
                "the top compresses but stays above the anchor");
        assertTrue(god < 20000.0D && god > 400.0D);
        assertTrue(ultimate < 1125.0D && ultimate > 400.0D,
                "just above SSJ3 barely moves");
        assertTrue(ultimate < god && god < divine,
                "the ladder keeps its order");
        assertEquals(20000.0D, FormMultiplierPatch.compress(1000000.0D,
                0.5D), 1.0D, "half compression lands on the god tier");
    }

    @Test
    void bandRelationsSurviveAnyCompression() {
        for (double ratio : new double[] {0.5D, 0.75D, 1.0D, 1.5D}) {
            Map<String, Double> values = FormMultiplierPatch
                    .resolveValues(ratio);
            double blue = values.get("saiyan/godforms.supersaiyanblue");
            double lb = values
                    .get("saiyan/supersaiyan.supersaiyan4daimalb");
            double anchor = lb * 20.0D;
            double golden = values.get("frostgodforms.golden");
            assertEquals(1.15D, lb / blue, 1.0E-9,
                    "the band step holds at r=" + ratio);
            assertEquals(20.0D / 23.0D,
                    values.get("saiyan/godforms.supersaiyanblueperfected")
                            / anchor,
                    1.0E-9, "E/P holds its signed ratio at r=" + ratio);
            assertEquals(26.0D / 23.0D,
                    values.get("ultrainstinct.mastered") / anchor,
                    1.0E-9, "MUI holds its signed ratio at r=" + ratio);
            assertEquals(1.15D,
                    values.get("frostgodforms.black") / golden,
                    1.0E-9, "the step forms hold at r=" + ratio);
        }
    }

    @Test
    void startForLandsEveryCapOnItsTarget() {
        FormMultiplierPatch.Start half = FormMultiplierPatch
                .startFor(1000000.0D, false, 50);
        assertEquals(500000.0D, half.config(), 0.0D);
        assertEquals(2.0D, half.maxStats(), 0.0D);
        FormMultiplierPatch.Start forty = FormMultiplierPatch
                .startFor(1000000.0D, false, 40);
        assertEquals(400000.0D, forty.config(), 0.0D);
        assertEquals(2.5D, forty.maxStats(), 0.0D,
                "a weaker start grows to the same cap");
        FormMultiplierPatch.Start flat = FormMultiplierPatch
                .startFor(20.0D, true, 50);
        assertEquals(20.0D, flat.config(), 0.0D,
                "kaioken ignores the percent");
        assertEquals(1.0D, flat.maxStats(), 0.0D);
        FormMultiplierPatch.Start gated = FormMultiplierPatch
                .startFor(10.0D, false, 5);
        assertEquals(10.0D, gated.config(), 0.0D,
                "a config the <= 1 mastery gate would swallow goes flat");
        assertEquals(1.0D, gated.maxStats(), 0.0D);
        FormMultiplierPatch.Start full = FormMultiplierPatch
                .startFor(1125.0D, false, 50);
        assertEquals(562.5D, full.config(), 0.0D);
        assertEquals(2.0D, full.maxStats(), 0.0D);
    }

    @Test
    void theBandGuardMatchesTheSignedTable() {
        assertTrue(FormMultiplierPatch.deviationWarnings(15).isEmpty(),
                "the signed table passes its own default guard");
        assertTrue(FormMultiplierPatch.deviationWarnings(0).isEmpty(),
                "0 skips the check");
        List<String> atFourteen = FormMultiplierPatch
                .deviationWarnings(14);
        assertEquals(8, atFourteen.size(),
                "only the +15% steps violate a 14% guard");
        assertTrue(atFourteen.stream().anyMatch(
                warning -> warning.startsWith(
                        "saiyan/supersaiyan.supersaiyan4daimalb")),
                "the LB step is among them");
        assertTrue(atFourteen.stream().noneMatch(
                warning -> warning.startsWith(
                        "saiyan/godforms.supersaiyanblueevolved")),
                "the 13% band members pass a 14% guard");
        assertEquals(12, FormMultiplierPatch.deviationWarnings(10).size(),
                "every band relation violates a 10% guard");
    }

    @Test
    void correctWritesTheSignedFieldsAndRecordsStrays() {
        JsonObject rogue = stockForm();
        rogue.addProperty("strMultiplier", 1.0D);
        JsonObject forms = new JsonObject();
        forms.add("supersaiyan", stockForm());
        forms.add("rogue", rogue);
        JsonObject root = formFile("ssgrades", forms);
        FormMultiplierPatch.Context context = context();

        assertTrue(FormMultiplierPatch.correct(root, "saiyan", context),
                "the stock values differ - the file changes");

        JsonObject written = forms.getAsJsonObject("supersaiyan");
        assertEquals(25.0D, written.get("strMultiplier").getAsDouble(),
                0.0D, "target 50 at a 50% start");
        assertEquals(25.0D, written.get("skpMultiplier").getAsDouble(),
                0.0D);
        assertEquals(25.0D, written.get("defMultiplier").getAsDouble(),
                0.0D);
        assertEquals(25.0D, written.get("pwrMultiplier").getAsDouble(),
                0.0D);
        assertEquals(2.0D, written.get("maxStatsMultiplier").getAsDouble(),
                0.0D);
        assertEquals(1000.0D, written.get("maxMastery").getAsDouble(),
                0.0D);
        assertEquals(250.0D, written.get("unlockOnMastery").getAsDouble(),
                0.0D, "25% of the 1000 arc");
        assertEquals(100.0D, written.get("stackOnMastery").getAsDouble(),
                0.0D, "10% of the 1000 arc");
        assertEquals(1.0D, written.get("vitMultiplier").getAsDouble(),
                0.0D, "vit never scales");
        assertEquals(1.0D, written.get("eneMultiplier").getAsDouble(),
                0.0D, "ene never scales");
        assertEquals(1.0D, rogue.get("strMultiplier").getAsDouble(), 0.0D,
                "an unsigned form keeps stock");
        assertTrue(context.seen().contains("saiyan/ssgrades.supersaiyan"));
        assertTrue(context.unknown().contains("saiyan/ssgrades.rogue"));
    }

    @Test
    void correctIsIdempotent() {
        JsonObject forms = new JsonObject();
        forms.add("supersaiyan", stockForm());
        JsonObject root = formFile("ssgrades", forms);

        assertTrue(FormMultiplierPatch.correct(root, "saiyan", context()));
        assertFalse(FormMultiplierPatch.correct(root, "saiyan", context()),
                "a second pass finds nothing to change");
    }

    @Test
    void theMasteryKnobsScaleWithTheArc() {
        JsonObject forms = new JsonObject();
        forms.add("supersaiyan", stockForm());
        JsonObject root = formFile("ssgrades", forms);

        FormMultiplierPatch.correct(root, "saiyan",
                context(1.0D, Map.of(), 50, 1000, 25, 10, 25));
        JsonObject written = forms.getAsJsonObject("supersaiyan");
        assertEquals(1000.0D, written.get("maxMastery").getAsDouble(),
                0.0D);
        assertEquals(250.0D, written.get("unlockOnMastery").getAsDouble(),
                0.0D);
        assertEquals(100.0D, written.get("stackOnMastery").getAsDouble(),
                0.0D);

        // a signed form with a stock stack gate of 0 keeps 0
        JsonObject noGate = stockForm();
        noGate.addProperty("stackOnMastery", 0.0D);
        JsonObject godkiForms = new JsonObject();
        godkiForms.add("controlled", noGate);
        FormMultiplierPatch.correct(formFile("godkienhancement", godkiForms),
                context(1.0D, Map.of(), 50, 1000, 25, 10, 25));
        assertEquals(0.0D, noGate.get("stackOnMastery").getAsDouble(),
                0.0D, "a stock of 0 keeps no stack gate");

        // knobs off: every gate stays stock
        JsonObject forms2 = new JsonObject();
        forms2.add("supersaiyan", stockForm());
        JsonObject root2 = formFile("ssgrades", forms2);
        FormMultiplierPatch.correct(root2, "saiyan",
                context(1.0D, Map.of(), 50, 0, 0, 0, 0));
        JsonObject stock = forms2.getAsJsonObject("supersaiyan");
        assertEquals(100.0D, stock.get("maxMastery").getAsDouble(), 0.0D);
        assertEquals(0.0D, stock.get("unlockOnMastery").getAsDouble(),
                0.0D);
        assertEquals(25.0D, stock.get("stackOnMastery").getAsDouble(),
                0.0D);

        // a stock arc: the percents follow the form's own cap
        JsonObject forms3 = new JsonObject();
        forms3.add("supersaiyan", stockForm());
        JsonObject root3 = formFile("ssgrades", forms3);
        FormMultiplierPatch.correct(root3, "saiyan",
                context(1.0D, Map.of(), 50, 0, 25, 10, 25));
        JsonObject onStockArc = forms3.getAsJsonObject("supersaiyan");
        assertEquals(25.0D, onStockArc.get("unlockOnMastery").getAsDouble(),
                0.0D, "25% of the stock 100 arc");
        assertEquals(10.0D, onStockArc.get("stackOnMastery").getAsDouble(),
                0.0D, "10% of the stock 100 arc");
    }

    @Test
    void theSsbInheritanceSpecShipsExactly() {
        JsonObject blue = stockForm();
        JsonArray blueList = new JsonArray();
        blueList.add("godforms.supersaiyanblueperfected");
        blue.add("shareMasteryWith", blueList);
        blue.addProperty("shareMasteryMultiplier", 0.25D);
        JsonObject perfected = stockForm();
        JsonArray perfList = new JsonArray();
        perfList.add("godforms.supersaiyanblueevolved");
        perfected.add("shareMasteryWith", perfList);
        perfected.addProperty("shareMasteryMultiplier", 0.25D);
        JsonObject evolved = stockForm();
        evolved.add("shareMasteryWith", new JsonArray());
        evolved.addProperty("shareMasteryMultiplier", 0.25D);
        JsonObject forms = new JsonObject();
        forms.add("supersaiyanblue", blue);
        forms.add("supersaiyanblueperfected", perfected);
        forms.add("supersaiyanblueevolved", evolved);
        JsonObject root = formFile("godforms", forms);

        assertTrue(FormMultiplierPatch.correct(root, "saiyan", context()));

        assertEquals(List.of("godforms.supersaiyanblueperfected",
                        "godforms.supersaiyanblueevolved"),
                asStrings(blue.getAsJsonArray("shareMasteryWith")),
                "both children inherit from Blue (owner ruling)");
        assertTrue(perfected.getAsJsonArray("shareMasteryWith").size() == 0,
                "Perfected feeds nobody");
        assertTrue(evolved.getAsJsonArray("shareMasteryWith").size() == 0);
        assertEquals(0.25D, blue.get("shareMasteryMultiplier")
                .getAsDouble(), 0.0D, "the donor takes the knob's rate");
        assertFalse(FormMultiplierPatch.correct(root, "saiyan", context()),
                "the spec is idempotent");
    }

    @Test
    void theInheritanceRateSkipsFormsThatDonateNothing() {
        JsonObject perfect = stockForm();
        perfect.add("shareMasteryWith", new JsonArray());
        perfect.addProperty("shareMasteryMultiplier", 0.25D);
        JsonObject forms = new JsonObject();
        forms.add("supersaiyanblueperfected", perfect);
        JsonObject root = formFile("godforms", forms);

        FormMultiplierPatch.correct(root, "saiyan",
                context(1.0D, Map.of(), 50, 1000, 25, 10, 40));

        assertEquals(0.25D, perfect.get("shareMasteryMultiplier")
                .getAsDouble(), 0.0D,
                "an empty list means no donation - the rate stays");
    }

    @Test
    void theStartOverrideBeatsTheGlobalPercent() {
        JsonObject forms = new JsonObject();
        forms.add("supersaiyan", stockForm());
        JsonObject root = formFile("ssgrades", forms);

        FormMultiplierPatch.correct(root, "saiyan", context(1.0D,
                Map.of("ssgrades.supersaiyan", 40), 50, 1000, 25, 10, 25));

        JsonObject written = forms.getAsJsonObject("supersaiyan");
        assertEquals(20.0D, written.get("strMultiplier").getAsDouble(),
                0.0D, "a 40% override on the target 50");
        assertEquals(2.5D, written.get("maxStatsMultiplier").getAsDouble(),
                0.0D, "the cap still lands on the target");
    }

    @Test
    void theGateFollowsTheToggle() {
        loadConfig(false);
        FormMultiplierPatch patch = new FormMultiplierPatch();
        assertFalse(patch.shouldApply(), "off = stock multipliers");
        loadConfig(true);
        assertTrue(patch.shouldApply());
    }

    private static List<String> asStrings(JsonArray array) {
        List<String> strings = new ArrayList<>();
        array.forEach(element -> strings.add(element.getAsString()));
        return strings;
    }
}
//?}
