package org.bitwisemadness.dragonminezlore.patch;

//? if forge {
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Stream;
import org.bitwisemadness.dragonminezlore.DragonMineZLore;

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
 * integer round included. The levels' own HP burn ({@code healthDrain})
 * is zeroed: the xN ki burden <em>is</em> kaioken's whole calibration
 * (owner ruling - the separate HP-drain solve was withdrawn).</p>
 *
 * <p><b>The matrix.</b> Enforcement rides DMZ's own
 * {@code incompatibleWith} list ({@code group.form} entries, checked
 * bidirectionally by {@code TransformationsHelper.areFormsCompatible}):
 * god-ki enhancement stacks with mortal forms only - the SSG/Blue line
 * and the five-Saiyan-God Limit Breaker excluded by name; ultimate
 * refuses SSJ3/SSJ4, the god line and the legendary line; UI refuses
 * every SSJ family form and the legendary line; UE refuses the same but
 * keeps the legendary line (the matrix's flagged cell). Kaioken stacks
 * universally, so its stock list is untouched. Every added pair is
 * logged as the removal list the design's acceptance (d) asks for.</p>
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
     * The god line (SSG + Blue) and the divine Limit Breaker: never with
     * god-ki enhancement (ruling: the enhancement gives mortal forms a
     * taste of god ki; 4lb already carries five-Saiyan-God divinity).
     */
    static final List<String> GODKI_EXCLUDED = List.of(
            "godforms.supersaiyangod",
            "godforms.supersaiyanblue",
            "godforms.supersaiyanblueperfected",
            "godforms.supersaiyanblueevolved",
            "oozaru.supersaiyan4lb");

    /** ultimate: no SSJ3/SSJ4 (the oozaru SSJ4 line included), no god line, no legendary line. */
    static final List<String> ULTIMATE_EXCLUDED = List.of(
            "supersaiyan.supersaiyan3",
            "supersaiyan.supersaiyan4",
            "oozaru.supersaiyan4",
            "oozaru.supersaiyan4fp",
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

    /** UI: no SSJ family form (grades, mastered, 2-4, the SSJ4 oozaru line), no legendary line; god forms allowed. */
    static final List<String> UI_EXCLUDED = List.of(
            "ssgrades.supersaiyan",
            "ssgrades.supersaiyangrade2",
            "ssgrades.supersaiyangrade3",
            "supersaiyan.supersaiyanmastered",
            "supersaiyan.supersaiyan2",
            "supersaiyan.supersaiyan3",
            "supersaiyan.supersaiyan4",
            "oozaru.supersaiyan4",
            "oozaru.supersaiyan4fp",
            "oozaru.supersaiyan4lb",
            "legendaryforms.ikari",
            "legendaryforms.ssjhybrid",
            "legendaryforms.ssjfullpower",
            "legendaryforms.ssjlegendary3",
            "legendaryforms.ssjlegendary4");

    /** UE: no SSJ family form, no god line (canon: UE replaces Blue); the legendary line stays allowed (flagged). */
    static final List<String> UE_EXCLUDED = List.of(
            "ssgrades.supersaiyan",
            "ssgrades.supersaiyangrade2",
            "ssgrades.supersaiyangrade3",
            "supersaiyan.supersaiyanmastered",
            "supersaiyan.supersaiyan2",
            "supersaiyan.supersaiyan3",
            "supersaiyan.supersaiyan4",
            "oozaru.supersaiyan4",
            "oozaru.supersaiyan4fp",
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
        try (Stream<Path> files = Files.list(stacksDir)) {
            files.filter(StackEconomyPatch::isJson).forEach(
                    file -> patchFile(file, anchorMultiplier));
        } catch (IOException exception) {
            DragonMineZLore.LOGGER.warn("Could not read the stack tree "
                    + "for the form economy: {}", exception.toString());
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
        if (!Files.isRegularFile(file)) {
            return;
        }
        try {
            JsonFilePatch.apply(file,
                    root -> correct(root, anchorMultiplier));
        } catch (IOException exception) {
            DragonMineZLore.LOGGER.warn("Could not correct the stack file "
                    + "{}: {}", file, exception.toString());
        } catch (RuntimeException exception) {
            DragonMineZLore.LOGGER.warn("Stack file {} left alone - not "
                    + "JSON we understand: {}", file, exception.toString());
        }
    }

    /**
     * The correction: mastery table, kaioken's xN series, and the matrix
     * for the groups the design rules on.
     *
     * @param root            the parsed stack file
     * @param anchorMultiplier the anchor base form's stackDrainMultiplier
     * @return whether anything changed
     */
    static boolean correct(JsonObject root, double anchorMultiplier) {
        String group = FormEconomyPatch.groupName(root);
        JsonObject forms = FormEconomyPatch.child(root, "forms");
        if (group == null || forms == null) {
            return false;
        }
        List<String> excluded = matrixFor(group);
        boolean changed = false;
        for (java.util.Map.Entry<String, JsonElement> entry :
                forms.entrySet()) {
            if (!entry.getValue().isJsonObject()) {
                continue;
            }
            JsonObject form = entry.getValue().getAsJsonObject();
            String key = group + "." + entry.getKey();
            changed |= FormEconomyPatch.applyMastery(form, key);
            if ("kaioken".equals(group)) {
                changed |= correctKaioken(form, entry.getKey(),
                        anchorMultiplier);
            }
            if (excluded != null) {
                changed |= mergeIncompatible(form, key, excluded);
            }
        }
        return changed;
    }

    /**
     * One kaioken level: the xN multiplier and the zeroed HP burn.
     *
     * @param form      one level's JSON object
     * @param level     the level's form key ({@code x2} .. {@code x20})
     * @param anchorMultiplier the anchor base form's stackDrainMultiplier
     * @return whether anything changed
     */
    static boolean correctKaioken(JsonObject form, String level,
            double anchorMultiplier) {
        Integer multiple = FormEconomyCalibration.KAIOKEN_LEVELS.get(level);
        if (multiple == null) {
            return false;
        }
        boolean changed = false;
        double desired = FormEconomyCalibration
                .kaiokenStackMultiplier(multiple, anchorMultiplier);
        JsonElement multiplier = form.get("stackDrainMultiplier");
        if (multiplier == null || !multiplier.isJsonPrimitive()
                || Math.abs(multiplier.getAsDouble() - desired) >= EPSILON) {
            form.addProperty("stackDrainMultiplier", desired);
            changed = true;
        }
        JsonElement health = form.get("healthDrain");
        if (health != null && health.isJsonPrimitive()
                && health.getAsDouble() != 0.0D) {
            form.addProperty("healthDrain", 0.0D);
            changed = true;
        }
        return changed;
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
        return switch (group) {
            case "godkienhancement" -> GODKI_EXCLUDED;
            case "ultimate" -> ULTIMATE_EXCLUDED;
            case "ultrainstinct" -> UI_EXCLUDED;
            case "ultraego" -> UE_EXCLUDED;
            default -> null;
        };
    }
}
//?}