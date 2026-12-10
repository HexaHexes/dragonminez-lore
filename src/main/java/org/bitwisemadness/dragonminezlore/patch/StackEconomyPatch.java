package org.bitwisemadness.dragonminezlore.patch;

//? if forge {
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import org.bitwisemadness.dragonminezlore.DragonMineZLore;
import org.bitwisemadness.dragonminezlore.config.ServerConfig;

/**
 * The stack half of the form-economy category (issue #28): the kaioken
 * xN ruling and the lore stack matrix, applied to DMZ's
 * {@code config/dragonminez/forms/*.json} stack files.
 *
 * <p><b>Kaioken xN.</b> DMZ composes a stacked drain as
 * {@code base x base.stackDrainMultiplier x stack.stackDrainMultiplier}
 * ({@code StatsData.getAdjustedEnergyDrain} - both forms' multipliers
 * multiply, and only while a stack is active), and the ruling is
 * "drain with kaioken xN = N x the no-stack drain". Each level's
 * multiplier therefore derives as {@code N / anchor}, calibrated against
 * the design's SSJ grade-1 anchor row (the anchor's own multiplier is
 * read from the live race config at patch time, falling back to the
 * stock 2.0). At the anchor the composed law lands on exactly N x - the
 * integer round included.</p>
 *
 * <p><b>Unstacked holds (owner ruling).</b> The {@code formHoldSeconds}
 * target covers every form's own drain measured unstacked at mastery 0,
 * stack forms included - so each stack form's primary resource (ki for
 * UI/UE, health for kaioken/overclock, stamina for mimicry) is solved
 * against its unlock window's anchor through the same calibration as the
 * racial forms. The secondary laws differ from the ki law (a
 * {@code pool x 0.005} constant instead of the {@code max(1, ...)}
 * floor, an offense ratio over {@code pool x 1.5}, and a regen coupling
 * that scales with the active drain), and the solves evaluate the exact
 * runtime law to land inside the tolerance band. Kaioken's HP burn is
 * overwritten by its solve - the derivation, not the stock values, is
 * what ships.</p>
 *
 * <p><b>The matrix.</b> Enforcement rides DMZ's own
 * {@code incompatibleWith} list ({@code group.form} entries, checked
 * bidirectionally by {@code TransformationsHelper.areFormsCompatible}):
 * god-ki enhancement stacks with mortal forms only - the SSG/Blue line,
 * both SSJ4s and both five-Saiyan-God Limit Breakers excluded by name;
 * kaioken refuses the Blue Evolution/Perfected pair (they internalize
 * its boosted level); and the states - ultimate, UI and UE - refuse
 * every other form in the live trees (owner ruling, issue #53: they are
 * standalone states whose over-base target lands with form = 1), their
 * static rows below serving as the no-universe fallback. Every added
 * pair is logged as the removal list the design's acceptance (d) asks
 * for.</p>
 *
 * <p>The race pass in {@link FormEconomyPatch} runs first (it reads the
 * anchor); this pass shares its {@code patchFormEconomy} gate, its
 * backup-first idempotence through {@link JsonFilePatch}, and the
 * mastery-family table through {@link FormEconomyPatch#applyMastery}.</p>
 */
final class StackEconomyPatch {

    /** The stack files tree, relative to the game dir. */
    private static final String STACKS_PATH = "config/dragonminez/forms";

    /** Distance kept between doubles when deciding a value already stands. */
    private static final double EPSILON = 1.0E-6D;

    /**
     * The god line, both SSJ4s and both divine Limit Breakers: never
     * with god-ki enhancement (ruling: the enhancement gives mortal
     * forms a taste of god ki; the Limit Breakers are divine forms -
     * five-Saiyan-God infused - and issue #53 excludes the SSJ4 line:
     * GT carries no god ki).
     */
    static final List<String> GODKI_EXCLUDED = List.of(
            "godforms.supersaiyangod",
            "godforms.supersaiyanblue",
            "godforms.supersaiyanblueperfected",
            "godforms.supersaiyanblueevolved",
            "supersaiyan.supersaiyan4",
            "oozaru.supersaiyan4",
            "supersaiyan.supersaiyan4daimalb",
            "oozaru.supersaiyan4lb");

    /**
     * Kaioken never with the Blue Evolution/Perfected pair (owner
     * ruling, issue #53): those two internalize the kaioken-boosted
     * level, so the boost cannot stack on top of it.
     */
    static final List<String> KAIKEN_EXCLUDED = List.of(
            "godforms.supersaiyanblueperfected",
            "godforms.supersaiyanblueevolved");

    /**
     * The state groups the owner ruled standalone (issue #53): they
     * refuse every other form in the live trees, so the static rows
     * below are the no-config fallback only.
     */
    private static final Set<String> STATE_GROUPS =
            Set.of("ultimate", "ultrainstinct", "ultraego");

    /** ultimate: a state - no stacking with any other form (owner ruling, issue #53). */
    static final List<String> ULTIMATE_EXCLUDED = List.of(
            "supersaiyan.supersaiyan3",
            "supersaiyan.supersaiyan4",
            "supersaiyan.supersaiyan4daimalb",
            "oozaru.supersaiyan4",
            "oozaru.supersaiyan4lb",
            "godforms.supersaiyangod",
            "godforms.supersaiyanblue",
            "godforms.supersaiyanblueperfected",
            "godforms.supersaiyanblueevolved",
            "legendaryforms.ikari",
            "legendaryforms.ssjhybrid",
            "legendaryforms.ssjfullpower",
            "legendaryforms.ssjlegendary3",
            "legendaryforms.ssjlegendary4");

    /** UI: a state - no stacking with any other form (owner ruling, issue #53). */
    static final List<String> UI_EXCLUDED = List.of(
            "ssgrades.supersaiyan",
            "ssgrades.supersaiyangrade2",
            "ssgrades.supersaiyangrade3",
            "supersaiyan.supersaiyanmastered",
            "supersaiyan.supersaiyan2",
            "supersaiyan.supersaiyan3",
            "supersaiyan.supersaiyan4",
            "supersaiyan.supersaiyan4daimalb",
            "oozaru.supersaiyan4",
            "oozaru.supersaiyan4lb",
            "legendaryforms.ikari",
            "legendaryforms.ssjhybrid",
            "legendaryforms.ssjfullpower",
            "legendaryforms.ssjlegendary3",
            "legendaryforms.ssjlegendary4");

    /** UE: a state - no stacking with any other form (owner ruling, issue #53). */
    static final List<String> UE_EXCLUDED = List.of(
            "ssgrades.supersaiyan",
            "ssgrades.supersaiyangrade2",
            "ssgrades.supersaiyangrade3",
            "supersaiyan.supersaiyanmastered",
            "supersaiyan.supersaiyan2",
            "supersaiyan.supersaiyan3",
            "supersaiyan.supersaiyan4",
            "supersaiyan.supersaiyan4daimalb",
            "oozaru.supersaiyan4",
            "oozaru.supersaiyan4lb",
            "godforms.supersaiyangod",
            "godforms.supersaiyanblue",
            "godforms.supersaiyanblueperfected",
            "godforms.supersaiyanblueevolved");

    private StackEconomyPatch() {
    }

    /**
     * Corrects every stack file under the game dir.
     *
     * @param gameDir         the game directory
     * @param anchorMultiplier the anchor base form's stackDrainMultiplier
     */
    static void apply(Path gameDir, double anchorMultiplier) {
        Path stacksDir = gameDir.resolve(STACKS_PATH);
        if (!Files.isDirectory(stacksDir)) {
            DragonMineZLore.LOGGER.info("Stack economy not corrected: {} "
                    + "is not present yet", stacksDir);
            return;
        }
        Set<String> universe = collectUniverse(gameDir);
        try (Stream<Path> files = Files.list(stacksDir)) {
            files.filter(StackEconomyPatch::isJson).forEach(
                    file -> patchFile(file, anchorMultiplier, universe));
        } catch (IOException exception) {
            DragonMineZLore.LOGGER.warn("Could not read the stack tree "
                    + "for the form economy: {}", exception.toString());
        }
    }

    /**
     * Every live {@code group.form} key in both form trees - the state
     * groups refuse all of them (owner ruling, issue #53), and the
     * {@code group.form} id format lets those links cross form groups.
     *
     * @param gameDir the game directory
     * @return the universe of live form keys
     */
    static Set<String> collectUniverse(Path gameDir) {
        Set<String> keys = new HashSet<>();
        collectFrom(gameDir.resolve(STACKS_PATH), keys);
        Path racesDir = gameDir.resolve("config/dragonminez/races");
        if (Files.isDirectory(racesDir)) {
            try (Stream<Path> races = Files.list(racesDir)) {
                races.filter(Files::isDirectory).forEach(race ->
                        collectFrom(race.resolve("forms"), keys));
            } catch (IOException exception) {
                DragonMineZLore.LOGGER.warn("Could not read the races "
                        + "tree for the stack matrix: {}",
                        exception.toString());
            }
        }
        return keys;
    }

    private static void collectFrom(Path dir, Set<String> keys) {
        if (!Files.isDirectory(dir)) {
            return;
        }
        try (Stream<Path> files = Files.list(dir)) {
            files.filter(StackEconomyPatch::isJson).forEach(file -> {
                JsonObject root = readRoot(file);
                if (root == null) {
                    return;
                }
                String group = FormEconomyPatch.groupName(root);
                JsonObject forms = FormEconomyPatch.child(root, "forms");
                if (group == null || forms == null) {
                    return;
                }
                for (String id : forms.keySet()) {
                    keys.add(group + "." + id);
                }
            });
        } catch (IOException exception) {
            DragonMineZLore.LOGGER.warn("Could not index the form tree "
                    + "at {} for the stack matrix: {}", dir,
                    exception.toString());
        }
    }

    private static JsonObject readRoot(Path file) {
        try {
            return com.google.gson.JsonParser.parseString(
                    Files.readString(file,
                            java.nio.charset.StandardCharsets.UTF_8))
                    .getAsJsonObject();
        } catch (IOException | RuntimeException exception) {
            DragonMineZLore.LOGGER.warn("Form file {} is not JSON we "
                    + "understand: {}", file, exception.toString());
            return null;
        }
    }

    private static boolean isJson(Path file) {
        Path name = file.getFileName();
        return name != null && name.toString().endsWith(".json");
    }

    /**
     * Writes one stack file through the patcher engine (package-private
     * for the unit suite).
     *
     * @param file            one {@code forms/*.json} stack file
     * @param anchorMultiplier the anchor base form's stackDrainMultiplier
     */
    static void patchFile(Path file, double anchorMultiplier) {
        patchFile(file, anchorMultiplier, Set.of());
    }

    /**
     * Writes one stack file with the live form universe for the state
     * groups' standalone ruling (issue #53).
     *
     * @param file            one {@code forms/*.json} stack file
     * @param anchorMultiplier the anchor base form's stackDrainMultiplier
     * @param universe        every live {@code group.form} key
     */
    static void patchFile(Path file, double anchorMultiplier,
            Set<String> universe) {
        if (!Files.isRegularFile(file)) {
            return;
        }
        try {
            JsonFilePatch.apply(file,
                    root -> correct(root, anchorMultiplier, universe));
        } catch (IOException exception) {
            DragonMineZLore.LOGGER.warn("Could not correct the stack file "
                    + "{}: {}", file, exception.toString());
        } catch (RuntimeException exception) {
            DragonMineZLore.LOGGER.warn("Stack file {} left alone - not "
                    + "JSON we understand: {}", file, exception.toString());
        }
    }

    static boolean correct(JsonObject root, double anchorMultiplier) {
        return correct(root, anchorMultiplier, Set.of());
    }

    /**
     * The correction with the live universe: mastery table, the form's
     * own unstacked hold solve, kaioken's xN series, and the matrix for
     * the groups the design rules on (states widened to every other live
     * form, issue #53).
     *
     * @param root            the parsed stack file
     * @param anchorMultiplier the anchor base form's stackDrainMultiplier
     * @param universe        every live {@code group.form} key
     * @return whether anything changed
     */
    static boolean correct(JsonObject root, double anchorMultiplier,
            Set<String> universe) {
        String group = FormEconomyPatch.groupName(root);
        JsonObject forms = FormEconomyPatch.child(root, "forms");
        if (group == null || forms == null) {
            return false;
        }
        Map<String, FormEconomyPatch.FormRef> index = new HashMap<>();
        for (Map.Entry<String, JsonElement> entry : forms.entrySet()) {
            if (entry.getValue().isJsonObject()) {
                JsonObject form = entry.getValue().getAsJsonObject();
                index.put(group + "." + entry.getKey(),
                        new FormEconomyPatch.FormRef(
                                FormEconomyPatch.text(form, "sagaRequisite"),
                                FormEconomyPatch.text(form, "formRequisite")));
            }
        }
        List<String> excluded = matrixFor(group, universe);
        boolean changed = false;
        for (Map.Entry<String, JsonElement> entry : forms.entrySet()) {
            if (!entry.getValue().isJsonObject()) {
                continue;
            }
            JsonObject form = entry.getValue().getAsJsonObject();
            String key = group + "." + entry.getKey();
            changed |= FormEconomyPatch.applyMastery(form, key);
            changed |= correctOwnDrain(form, key, index);
            if ("kaioken".equals(group)) {
                changed |= correctKaiokenMultiplier(form, entry.getKey(),
                        anchorMultiplier);
            }
            if (excluded != null) {
                changed |= mergeIncompatible(form, key, excluded);
            }
        }
        return changed;
    }

    /**
     * The unstacked hold solve (owner ruling: the 120 s target covers
     * stack forms' own drains, measured unstacked at mastery 0): the
     * form's primary resource - ki when it drains ki, else health, else
     * stamina - is solved against its unlock window's anchor through the
     * same calibration the racial forms use. The secondary resources of a
     * ki-primary form (UI/UE's stamina) are left at stock: their pool-
     * percent floor can never catch the solved ki drain (the floor term
     * is {@code pool x 0.005} against the ki target's
     * {@code pool x 0.0083 + regen}, and the stamina pool runs ~0.71 of
     * the ki pool), so the ki side binds and the form lands on target.
     *
     * @param form  one stack form's JSON object
     * @param key   {@code group.form}
     * @param index the file's own form index for the requisite chain
     * @return whether anything changed
     */
    static boolean correctOwnDrain(JsonObject form, String key,
            Map<String, FormEconomyPatch.FormRef> index) {
        double energy = number(form, "energyDrain");
        double stamina = number(form, "staminaDrain");
        double health = number(form, "healthDrain");
        String primary = energy > 0.0D ? "energyDrain"
                : stamina > 0.0D ? "staminaDrain"
                : health > 0.0D ? "healthDrain" : defaultPrimary(key);
        if (primary == null) {
            return false;
        }
        double hold = ServerConfig.formHoldSeconds();
        double fill = ServerConfig.regenFillSeconds();
        Integer expected = expectedEne(form, key, index);
        if (expected == null) {
            return false;
        }
        FormEconomyCalibration.AnchorStats stats =
                FormEconomyCalibration.anchorStats(expected);
        if ("energyDrain".equals(primary)) {
            return put(form, "energyDrain", FormEconomyCalibration
                    .solveEnergyDrain(expected, hold, fill));
        }
        if ("healthDrain".equals(primary)) {
            double pool = FormEconomyCalibration.healthPool(stats.vit());
            return put(form, "healthDrain", FormEconomyCalibration
                    .solveSecondaryDrain(pool,
                            FormEconomyCalibration
                                    .healthRegenRaw(stats.vit()),
                            FormEconomyCalibration.secondaryRatio(stats,
                                    pool),
                            hold, fill, 10.0D));
        }
        double pool = FormEconomyCalibration.staminaPool(stats.res());
        return put(form, "staminaDrain", FormEconomyCalibration
                .solveSecondaryDrain(pool,
                        FormEconomyCalibration.staminaRegenRaw(
                                stats.vit(), stats.res()),
                        FormEconomyCalibration.secondaryRatio(stats, pool),
                        hold, fill, 50.0D));
    }

    /**
     * The primary resource for a form whose stock drains are all zero:
     * kaioken's HP burn was zeroed by the pre-ruling pass, and its
     * identity is that burn - the derivation must still reach it.
     *
     * @param key {@code group.form}
     * @return the primary drain field, or null when the form has no
     *         drain identity to solve
     */
    private static String defaultPrimary(String key) {
        int dot = key.indexOf('.');
        String group = dot < 0 ? key : key.substring(0, dot);
        return "kaioken".equals(group) ? "healthDrain" : null;
    }

    /**
     * The unlock window's expected ENE: the file's own gate chain first
     * (own saga, then formRequisite), then the approved era guesses,
     * then the superforms skill ladder for skill-gated roots (kaioken,
     * overclock, mimicry).
     *
     * @param form  the form being solved
     * @param key   {@code group.form}
     * @param index the file's own form index
     * @return the expected ENE, or null when nothing resolves
     */
    private static Integer expectedEne(JsonObject form, String key,
            Map<String, FormEconomyPatch.FormRef> index) {
        Integer expected = FormEconomyPatch.resolveExpected(key, index,
                new HashSet<>(), 0);
        if (expected == null) {
            expected = FormEconomyCalibration.skillEne(
                    (int) Math.round(number(form, "unlockOnSkillLevel")));
        }
        if (expected == null) {
            DragonMineZLore.LOGGER.warn("Stack drain for {} resolves "
                    + "nowhere - left at stock", key);
        }
        return expected;
    }

    /**
     * One kaioken level: the xN multiplier. The level's HP burn is
     * owned by the health solve above - the derivation overwrites the
     * stock values (the owner's xN ruling and the unstacked-hold ruling
     * together).
     *
     * @param form      one level's JSON object
     * @param level     the level's form key ({@code x2} .. {@code x20})
     * @param anchorMultiplier the anchor base form's stackDrainMultiplier
     * @return whether anything changed
     */
    static boolean correctKaiokenMultiplier(JsonObject form, String level,
            double anchorMultiplier) {
        Integer multiple = FormEconomyCalibration.KAIOKEN_LEVELS.get(level);
        if (multiple == null) {
            return false;
        }
        double desired = FormEconomyCalibration
                .kaiokenStackMultiplier(multiple, anchorMultiplier);
        return put(form, "stackDrainMultiplier", desired);
    }

    private static double number(JsonObject form, String field) {
        JsonElement value = form.get(field);
        if (value == null || !value.isJsonPrimitive()) {
            return 0.0D;
        }
        try {
            return value.getAsDouble();
        } catch (RuntimeException notANumber) {
            return 0.0D;
        }
    }

    private static boolean put(JsonObject form, String field, double value) {
        JsonElement current = form.get(field);
        if (current != null && current.isJsonPrimitive()) {
            try {
                if (Math.abs(current.getAsDouble() - value) < EPSILON) {
                    return false;
                }
            } catch (RuntimeException notANumber) {
                // Fall through: the approved value replaces garbage.
            }
        }
        form.addProperty(field, value);
        return true;
    }

    /**
     * Merges this mod's exclusions into a form's {@code incompatibleWith}
     * list: stock entries are preserved exactly as written, ids outside
     * the ruling are never removed, and a second pass adds nothing.
     *
     * @param form    one stack form's JSON object
     * @param key     {@code group.form} (for the removal-list log)
     * @param targets this mod's exclusions for the form's group
     * @return whether anything changed
     */
    static boolean mergeIncompatible(JsonObject form, String key,
            List<String> targets) {
        List<String> merged = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        JsonElement existing = form.get("incompatibleWith");
        if (existing != null && existing.isJsonArray()) {
            for (JsonElement element : existing.getAsJsonArray()) {
                if (element.isJsonPrimitive()) {
                    String entry = element.getAsString();
                    merged.add(entry);
                    seen.add(entry.trim().toLowerCase(Locale.ROOT));
                }
            }
        }
        List<String> added = new ArrayList<>();
        for (String target : targets) {
            if (seen.add(target.toLowerCase(Locale.ROOT))) {
                merged.add(target);
                added.add(target);
            }
        }
        if (added.isEmpty()) {
            return false;
        }
        JsonArray array = new JsonArray();
        merged.forEach(array::add);
        form.add("incompatibleWith", array);
        DragonMineZLore.LOGGER.info("Stack matrix: {} removed - cannot "
                + "stack with {}", key, added);
        return true;
    }

    /**
     * The matrix row for a stack group (null = no ruling on this group,
     * its stock list stands).
     *
     * @param group the stack file's groupName
     * @return the exclusions to enforce, or null
     */
    static List<String> matrixFor(String group) {
        return matrixFor(group, Set.of());
    }

    /**
     * The matrix row with the live universe: the state groups (ultimate,
     * UI, UE) refuse every other form in the trees (owner ruling, issue
     * #53) while their static rows stay as the no-universe fallback;
     * every other row is never widened.
     *
     * @param group    the stack file's groupName
     * @param universe every live {@code group.form} key
     * @return the exclusions to enforce, or null
     */
    static List<String> matrixFor(String group, Set<String> universe) {
        List<String> row = switch (group) {
            case "godkienhancement" -> GODKI_EXCLUDED;
            case "kaioken" -> KAIKEN_EXCLUDED;
            case "ultimate" -> ULTIMATE_EXCLUDED;
            case "ultrainstinct" -> UI_EXCLUDED;
            case "ultraego" -> UE_EXCLUDED;
            default -> null;
        };
        if (universe.isEmpty() || !STATE_GROUPS.contains(group)) {
            return row;
        }
        List<String> all = new ArrayList<>(row != null ? row : List.of());
        String prefix = group + ".";
        for (String key : universe) {
            if (!key.startsWith(prefix)) {
                all.add(key);
            }
        }
        return all;
    }
}
//?}