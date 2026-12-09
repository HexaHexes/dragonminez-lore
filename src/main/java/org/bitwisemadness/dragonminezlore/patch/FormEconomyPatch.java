package org.bitwisemadness.dragonminezlore.patch;

//? if forge {
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraftforge.fml.loading.FMLPaths;
import org.bitwisemadness.dragonminezlore.DragonMineZLore;
import org.bitwisemadness.dragonminezlore.config.ServerConfig;

/**
 * The form-economy correction category (issue #28): writes this mod's
 * calibrated {@code energyDrain} into every draining form in DMZ's
 * {@code config} race trees ({@code races/<race>/forms/*.json}), so each form holds its
 * unlocked-for player for about {@code formHoldSeconds} at the unlock
 * stats (mastery 0, release 50, no gravity zone) - never passively
 * forever.
 *
 * <p>Resolution is read from the files themselves, not a form table: each
 * form's own {@code sagaRequisite} gate maps through the parity-curve
 * table, the {@code formRequisite} chain walks to the next gated form,
 * and skill/mastery roots fall back to the approved era guesses
 * ({@link FormEconomyCalibration#ROOT_ENE}) - so races, new forms and
 * cross-file requisites all resolve without this module knowing the race.
 * Forms whose current {@code energyDrain} is 0 are the loreful free-form
 * exceptions (the owner's ruling: androids, false form, pure majin...)
 * and are never given a drain; forms whose gate resolves nowhere are left
 * at stock.</p>
 *
 * <p>Gates: the engine's {@code patchMode} and this category's
 * {@code patchFormEconomy}. Backup-first through
 * {@link JsonFilePatch#backupOnce}; idempotent - a file whose values all
 * stand is never rewritten and never re-backed-up.</p>
 */
public final class FormEconomyPatch implements PatchModule {

    /** The forms tree, relative to the game dir. */
    private static final String RACES_PATH = "config/dragonminez/races";

    /** Distance kept between doubles when deciding a value already stands. */
    private static final double EPSILON = 1.0E-6D;

    FormEconomyPatch() {
    }

    /**
     * One form's unlock facts as they appear in the config files.
     *
     * @param saga the form's own saga gate (blank when skill/mastery-gated)
     * @param reqs the form's formRequisite chain (blank when none)
     */
    record FormRef(String saga, String reqs) {
    }

    @Override
    public void apply() {
        if (!shouldApply()) {
            return;
        }
        Path gameDir = FMLPaths.GAMEDIR.get();
        Path racesDir = gameDir.resolve(RACES_PATH);
        double[] anchor = {FormEconomyCalibration.STACK_ANCHOR_MULTIPLIER};
        boolean[] anchorFound = {false};
        if (Files.isDirectory(racesDir)) {
            try (Stream<Path> races = Files.list(racesDir)) {
                races.filter(Files::isDirectory).forEach(
                        race -> patchRace(race, anchor, anchorFound));
            } catch (IOException exception) {
                DragonMineZLore.LOGGER.warn("Could not read the races tree "
                        + "for the form economy: {}", exception.toString());
            }
        } else {
            DragonMineZLore.LOGGER.info("Form economy not patched: {} is "
                    + "not present yet", racesDir);
        }
        if (!anchorFound[0]) {
            DragonMineZLore.LOGGER.warn("Stack anchor {} was not found - "
                    + "the kaioken xN series stays calibrated to the stock "
                    + "multiplier {}", FormEconomyCalibration.STACK_ANCHOR_KEY,
                    FormEconomyCalibration.STACK_ANCHOR_MULTIPLIER);
        }
        StackEconomyPatch.apply(gameDir, anchor[0]);
    }

    /**
     * The category toggle (issue #28): off means stock DMZ economy
     * everywhere - no drains, no floors, no mastery writes, no matrix.
     *
     * @return whether this category should touch the filesystem
     */
    boolean shouldApply() {
        return ServerConfig.patchFormEconomy();
    }

    /**
     * One race: index every form file, then write the calibration into
     * each file through the patcher engine.
     *
     * @param raceDir a {@code config/dragonminez/races/<race>} directory
     */
    static void patchRace(Path raceDir) {
        patchRace(raceDir, new double[] {
                FormEconomyCalibration.STACK_ANCHOR_MULTIPLIER },
                new boolean[] {false});
    }

    /**
     * One race with the stack-anchor capture: while the race is indexed,
     * the design's anchor base form's own stackDrainMultiplier is read for
     * the kaioken xN derivation (the second parameter's slot is written
     * when the anchor form lives in this race).
     *
     * @param raceDir      a {@code config/dragonminez/races/<race>} directory
     * @param anchor       in/out slot for the anchor's multiplier
     * @param anchorFound  in/out flag: whether the anchor has been seen
     */
    static void patchRace(Path raceDir, double[] anchor,
            boolean[] anchorFound) {
        Path formsDir = raceDir.resolve("forms");
        if (!Files.isDirectory(formsDir)) {
            return;
        }
        Map<String, FormRef> index = new HashMap<>();
        try (Stream<Path> files = Files.list(formsDir)) {
            files.filter(FormEconomyPatch::isJson).forEach(
                    file -> indexForms(file, index, anchor, anchorFound));
        } catch (IOException exception) {
            DragonMineZLore.LOGGER.warn("Could not index the form files "
                    + "in {}: {}", formsDir, exception.toString());
            return;
        }
        try (Stream<Path> files = Files.list(formsDir)) {
            files.filter(FormEconomyPatch::isJson).forEach(
                    file -> patchFile(file, index));
        } catch (IOException exception) {
            DragonMineZLore.LOGGER.warn("Could not patch the form files "
                    + "in {}: {}", formsDir, exception.toString());
        }
    }

    private static boolean isJson(Path file) {
        Path name = file.getFileName();
        return name != null && name.toString().endsWith(".json");
    }

    /**
     * Index pass: every {@code group.form} of the race with its own gate
     * facts, for the chain walk - and the stack anchor's multiplier when
     * this race carries it.
     *
     * @param file        one form file
     * @param index       the race-wide index to fill
     * @param anchor      in/out slot for the anchor's multiplier
     * @param anchorFound in/out flag: whether the anchor has been seen
     */
    static void indexForms(Path file, Map<String, FormRef> index,
            double[] anchor, boolean[] anchorFound) {
        JsonObject root = readRoot(file);
        if (root == null) {
            return;
        }
        String group = groupName(root);
        JsonObject forms = child(root, "forms");
        if (group == null || forms == null) {
            return;
        }
        for (Map.Entry<String, JsonElement> entry : forms.entrySet()) {
            if (!entry.getValue().isJsonObject()) {
                continue;
            }
            JsonObject form = entry.getValue().getAsJsonObject();
            String key = group + "." + entry.getKey();
            index.put(key, new FormRef(text(form, "sagaRequisite"),
                    text(form, "formRequisite")));
            if (key.equals(FormEconomyCalibration.STACK_ANCHOR_KEY)) {
                JsonElement multiplier = form.get("stackDrainMultiplier");
                if (multiplier != null && multiplier.isJsonPrimitive()) {
                    try {
                        anchor[0] = multiplier.getAsDouble();
                        anchorFound[0] = true;
                    } catch (RuntimeException exception) {
                        DragonMineZLore.LOGGER.warn("Stack anchor {} has a "
                                + "stackDrainMultiplier we cannot read: {}",
                                key, exception.toString());
                    }
                }
            }
        }
    }

    /**
     * Write pass: correct this file's draining forms.
     *
     * @param file  one form file
     * @param index the race-wide index for chain resolution
     */
    static void patchFile(Path file, Map<String, FormRef> index) {
        if (!Files.isRegularFile(file)) {
            return;
        }
        try {
            JsonFilePatch.apply(file, root -> correct(root, index));
        } catch (IOException exception) {
            DragonMineZLore.LOGGER.warn("Could not calibrate the form "
                    + "economy in {}: {}", file, exception.toString());
        } catch (RuntimeException exception) {
            DragonMineZLore.LOGGER.warn("Form economy left alone in {} - "
                    + "not JSON we understand: {}", file,
                    exception.toString());
        }
    }

    /**
     * The correction: per draining form, resolve the expected stats and
     * write the solved drain when it differs.
     *
     * @param root  the parsed form file
     * @param index the race-wide index for chain resolution
     * @return whether anything changed
     */
    static boolean correct(JsonObject root, Map<String, FormRef> index) {
        String group = groupName(root);
        JsonObject forms = child(root, "forms");
        if (group == null || forms == null) {
            return false;
        }
        double hold = ServerConfig.formHoldSeconds();
        double fill = ServerConfig.regenFillSeconds();
        boolean changed = false;
        for (Map.Entry<String, JsonElement> entry : forms.entrySet()) {
            if (!entry.getValue().isJsonObject()) {
                continue;
            }
            JsonObject form = entry.getValue().getAsJsonObject();
            String key = group + "." + entry.getKey();
            changed |= correctEntry(form, key, index, hold, fill);
            changed |= applyMastery(form, key);
        }
        return changed;
    }

    /**
     * The mastery family table as data (acceptance (c)): writes this
     * mod's approved value wherever the live file differs, and creates
     * the field when it is absent. Keys outside
     * {@link FormEconomyCalibration#MASTERY_OVERRIDES} are never touched.
     *
     * @param form one form's JSON object
     * @param key  {@code group.form}
     * @return whether anything changed
     */
    static boolean applyMastery(JsonObject form, String key) {
        List<FormEconomyCalibration.MasteryOverride> overrides =
                FormEconomyCalibration.MASTERY_OVERRIDES.get(key);
        if (overrides == null || overrides.isEmpty()) {
            return false;
        }
        boolean changed = false;
        for (FormEconomyCalibration.MasteryOverride override : overrides) {
            JsonElement current = form.get(override.field());
            if (current != null && current.isJsonPrimitive()) {
                try {
                    if (Math.abs(current.getAsDouble()
                            - override.value()) < EPSILON) {
                        continue;
                    }
                } catch (RuntimeException notANumber) {
                    // Fall through: the approved value replaces garbage.
                }
            }
            form.addProperty(override.field(), override.value());
            changed = true;
        }
        return changed;
    }

    private static boolean correctEntry(JsonObject form, String key,
            Map<String, FormRef> index, double hold, double fill) {
        if (!form.has("energyDrain") || !form.get("energyDrain").isJsonPrimitive()) {
            return false;
        }
        double current = form.get("energyDrain").getAsDouble();
        if (current == 0.0D) {
            return false;
        }
        Integer expected = resolveExpected(key, index, new HashSet<>(), 0);
        if (expected == null) {
            return false;
        }
        double solved = FormEconomyCalibration
                .solveEnergyDrain(expected, hold, fill);
        if (Math.abs(current - solved) < EPSILON) {
            return false;
        }
        form.addProperty("energyDrain", solved);
        return true;
    }

    /**
     * The resolution walk (pure, unit-tested): own saga gate first, then
     * the formRequisite chain, then the approved era guess at the terminal
     * root.
     *
     * @param key   {@code group.form} being resolved
     * @param index the race-wide index
     * @param seen  cycle guard across the walk
     * @param depth recursion guard
     * @return the expected ENE, or null when the gate resolves nowhere
     */
    static Integer resolveExpected(String key, Map<String, FormRef> index,
            Set<String> seen, int depth) {
        if (depth > 8 || !seen.add(key)) {
            return null;
        }
        FormRef ref = index.get(key);
        if (ref == null) {
            return null;
        }
        if (ref.saga() != null && !ref.saga().isBlank()) {
            Integer expected = FormEconomyCalibration.SAGA_ENE
                    .get(ref.saga());
            if (expected != null) {
                return expected;
            }
            // An unknown saga token falls through to the chain/era
            // guesses instead of leaving the form at stock - a gate this
            // table has not seen still resolves a plausible anchor.
        }
        Integer chained = chainResolve(ref, index, seen, depth);
        return chained != null ? chained
                : FormEconomyCalibration.ROOT_ENE.get(key);
    }

    /**
     * The formRequisite walk: each comma-separated target resolves in
     * turn (the first hit wins), null when none resolve.
     *
     * @param ref   the form's gate facts
     * @param index the race-wide index
     * @param seen  cycle guard across the walk
     * @param depth recursion guard
     * @return the expected ENE from the chain, or null
     */
    private static Integer chainResolve(FormRef ref,
            Map<String, FormRef> index, Set<String> seen, int depth) {
        if (ref.reqs() == null || ref.reqs().isBlank()) {
            return null;
        }
        for (String req : ref.reqs().split(",")) {
            Integer resolved = resolveExpected(req.trim(), index, seen,
                    depth + 1);
            if (resolved != null) {
                return resolved;
            }
        }
        return null;
    }

    private static JsonObject readRoot(Path file) {
        if (!Files.isRegularFile(file)) {
            return null;
        }
        try {
            return com.google.gson.JsonParser.parseString(
                    Files.readString(file, StandardCharsets.UTF_8))
                    .getAsJsonObject();
        } catch (IOException | RuntimeException exception) {
            DragonMineZLore.LOGGER.warn("Form file {} is not JSON we "
                    + "understand: {}", file, exception.toString());
            return null;
        }
    }

    static String groupName(JsonObject root) {
        JsonElement value = root.get("groupName");
        return value == null || !value.isJsonPrimitive()
                ? null : value.getAsString();
    }

    static JsonObject child(JsonObject root, String name) {
        JsonElement value = root.get(name);
        return value != null && value.isJsonObject()
                ? value.getAsJsonObject() : null;
    }

    static String text(JsonObject form, String name) {
        JsonElement value = form.get(name);
        return value != null && value.isJsonPrimitive()
                ? value.getAsString() : "";
    }
}
//?}