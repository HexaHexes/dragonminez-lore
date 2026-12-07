package org.bitwisemadness.dragonminezlore.patch;

//? if forge {
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraftforge.fml.loading.FMLPaths;
import org.bitwisemadness.dragonminezlore.DragonMineZLore;
import org.bitwisemadness.dragonminezlore.config.ServerConfig;

/**
 * The hits-to-kill correction category (issue #27, Option 2): derives the
 * four adaptive-mitigation keys in {@code config/dragonminez/combat.json}
 * from the {@code targetHitsToKill} knob, so a hit equal to the player's
 * stats kills in the configured average number of hits.
 *
 * <p>The derivation reads the anchor from the source mods' own files -
 * the warrior stat scalings in {@code races/human/stats.json}, the curve
 * and DR parameters in {@code combat.json} itself, and the gameplay
 * anchors in {@code general-server.json} - then writes only the four
 * derived keys, idempotently and backup-first through
 * {@link JsonFilePatch}. Everything else in the file (including DMZ's
 * {@code enableAdaptativeDefenseMitigation} switch) is left alone.</p>
 *
 * <p>Gates: the engine's {@code patchMode} (always/once/off), this
 * category's {@code patchHitsToKill} toggle, and a positive target. With
 * the toggle off the combat file keeps DMZ's stock values; with
 * {@code patchMode = always} the derivation re-asserts on every boot, so
 * changing {@code targetHitsToKill} (or DMZ's own curve parameters)
 * re-calibrates on the next restart.</p>
 */
public final class HitsToKillPatch implements PatchModule {

    /** The four adaptive-mitigation keys this category derives. */
    private static final String[] ADAPTIVE_KEYS = {
        "adaptativeMitigationParityRatio", "adaptativeMitigationParityValue",
        "adaptativeMitigationZeroRatio", "adaptativeDefenseMitigationCap"
    };

    @Override
    public void apply() {
        if (!shouldApply()) {
            return;
        }
        Path config = FMLPaths.GAMEDIR.get().resolve("config/dragonminez");
        apply(config.resolve("combat.json"), config.resolve("races/human/stats.json"),
                config.resolve("general-server.json"),
                ServerConfig.targetHitsToKill());
    }

    /**
     * Whether this category has work to do: its toggle is on and the
     * target is positive. Exposed for the unit suite, which loads the
     * spec with synthetic values.
     *
     * @return true when {@link #apply()} should touch the filesystem
     */
    boolean shouldApply() {
        return ServerConfig.patchHitsToKill()
                && ServerConfig.targetHitsToKill() > 0;
    }

    /**
     * The file-level application: read the anchor from the source configs,
     * derive the four keys, and correct {@code combat.json} idempotently.
     * A missing or unreadable anchor file skips the pass (the stock values
     * stay) rather than guessing.
     *
     * @param combatFile the DMZ combat config to correct; absent = no-op
     * @param statsFile  the race stats file supplying the warrior scalings
     * @param generalFile the DMZ general config supplying curve anchors
     * @param targetHits the target average hits to kill at parity
     */
    static void apply(Path combatFile, Path statsFile, Path generalFile,
            double targetHits) {
        if (!Files.isRegularFile(combatFile)) {
            return;
        }
        JsonObject stats = readJson(statsFile);
        JsonObject general = readJson(generalFile);
        if (stats == null || general == null) {
            DragonMineZLore.LOGGER.warn("Hits-to-kill calibration skipped: "
                    + "could not read the anchor config {} or {}",
                    statsFile, generalFile);
            return;
        }
        try {
            JsonFilePatch.apply(combatFile, root -> {
                HitsToKillCalibration.Inputs inputs =
                        readInputs(root, stats, general, targetHits);
                if (inputs == null) {
                    return false;
                }
                return correctAdaptive(root,
                        HitsToKillCalibration.calibrate(inputs));
            });
        } catch (IOException exception) {
            DragonMineZLore.LOGGER.warn(
                    "Could not correct the hits-to-kill calibration in {}: {}",
                    combatFile, exception.toString());
        }
    }

    /**
     * The pure correction: write the four derived keys when they differ
     * from the file's own values (second pass = no change).
     *
     * @param root   the parsed combat file, mutated in place
     * @param result the derived calibration
     * @return true when at least one value changed
     */
    static boolean correctAdaptive(JsonObject root,
            HitsToKillCalibration.Result result) {
        boolean changed = false;
        changed |= set(root, ADAPTIVE_KEYS[0], result.parityRatio());
        changed |= set(root, ADAPTIVE_KEYS[1], result.parityValue());
        changed |= set(root, ADAPTIVE_KEYS[2], result.zeroRatio());
        changed |= set(root, ADAPTIVE_KEYS[3], result.cap());
        return changed;
    }

    /**
     * Extracts the calibration inputs from the three source files -
     * combat.json's own DR/absorb parameters, the warrior stat scalings,
     * and the gameplay curve anchors. Missing DMZ keys fall back to DMZ's
     * code defaults (the values its getters use); a missing warrior
     * scaling means no anchor, so the pass is skipped.
     *
     * @param root        the combat file being corrected
     * @param stats       the parsed race stats file
     * @param general     the parsed general-server file
     * @param targetHits  the target average hits to kill
     * @return the inputs, or null when no anchor can be established
     */
    static HitsToKillCalibration.Inputs readInputs(JsonObject root,
            JsonObject stats, JsonObject general, double targetHits) {
        Double defScaling = nested(stats, "classes", "warrior", "statScaling",
                "DEF_scaling");
        Double vitScaling = nested(stats, "classes", "warrior", "statScaling",
                "VIT_scaling");
        Double vitScalingMax = nested(stats, "classes", "warrior", "statScaling",
                "VIT_scaling_max");
        if (defScaling == null || vitScaling == null) {
            return null;
        }
        if (vitScalingMax == null) {
            vitScalingMax = vitScaling;
        }
        JsonObject gameplay = object(general, "gameplay");
        double vitKnee = number(gameplay, "vitCurveKnee", 16000.0D);
        double maxValue = number(gameplay, "maxValue", 1000000.0D);
        double drCap = number(root, "baseDamageReductionCap", 0.88D);
        double softcap = number(root, "defenseSoftcapReduction", 0.5D);
        double softFraction = number(root, "defenseSoftcapStatFraction", 0.015D);
        double hardFraction = number(root, "defenseHardcapStatFraction", 0.05D);
        double absorbFraction = number(root, "flatMitigationMaxAbsorbFraction",
                0.82D);
        return new HitsToKillCalibration.Inputs(targetHits, defScaling,
                vitScaling, vitScalingMax, vitKnee, maxValue, drCap, softcap,
                softFraction, hardFraction, absorbFraction);
    }

    private static JsonObject readJson(Path file) {
        if (file == null || !Files.isRegularFile(file)) {
            return null;
        }
        try {
            return JsonParser.parseString(Files.readString(file)).getAsJsonObject();
        } catch (IOException | RuntimeException exception) {
            return null;
        }
    }

    private static JsonObject object(JsonObject parent, String key) {
        JsonElement element = parent != null ? parent.get(key) : null;
        return element != null && element.isJsonObject()
                ? element.getAsJsonObject() : null;
    }

    private static Double nested(JsonObject root, String... path) {
        JsonElement current = root;
        for (String key : path) {
            if (current == null || !current.isJsonObject()) {
                return null;
            }
            current = current.getAsJsonObject().get(key);
        }
        if (current == null || !current.isJsonPrimitive()
                || !current.getAsJsonPrimitive().isNumber()) {
            return null;
        }
        return current.getAsDouble();
    }

    private static double number(JsonObject root, String key, double fallback) {
        Double value = nested(root, key);
        return value != null && Double.isFinite(value) && value > 0.0D
                ? value : fallback;
    }

    private static boolean set(JsonObject root, String key, double value) {
        double current = root.has(key) && root.get(key).isJsonPrimitive()
                ? root.get(key).getAsDouble() : Double.NaN;
        if (current == value) {
            return false;
        }
        root.addProperty(key, value);
        return true;
    }
}
//?}
