package org.bitwisemadness.dragonminezlore.patch;

//? if forge {
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraftforge.fml.loading.FMLPaths;
import org.bitwisemadness.dragonminezlore.DragonMineZLore;
import org.bitwisemadness.dragonminezlore.config.ServerConfig;

/**
 * The SSJ4 Full Power merge (owner ruling, option 2): deletes the
 * {@code oozaru.supersaiyan4fp} entry - its progression step folds into
 * SSJ4 - and re-points the Limit Breaker's form requisite at both SSJ4
 * forms ({@code any} type, so either line satisfies it).
 *
 * <p>The trial survives without a code change on the skill gate:
 * {@code MasterTrials.fpLevel()} null-falls-back to its shipped
 * constant (9) when the form is absent, which keeps the order check,
 * the {@code skill > 9} guards and the breakthrough's grant working.
 * The two reads that do not degrade - the mastery need and the stance
 * need - follow through {@code Ssj4FpMergeMixin}. dmzsparking's own
 * {@code OwnLooks} target maps the live file against its shipped oozaru
 * add-file, so a resurrection attempt is possible; this category runs
 * after the source mods' listeners under {@code patchMode = always} and
 * re-scrubs on the same boot (the #32 lesson), and the production boot
 * verifies the entry stays gone.
 *
 * <p>Dead id cleanup rides the same pass's code side: the matrix lists
 * in {@link StackEconomyPatch} drop {@code oozaru.supersaiyan4fp}.
 * Gates: the engine's {@code patchMode} and this category's own
 * {@code patchSsj4FpMerge}. Backup-first and idempotent through
 * {@link JsonFilePatch}.</p>
 */
public final class Ssj4FpMergePatch implements PatchModule {

    /** The GT line's file - carries FP and the Limit Breaker. */
    static final String OOZARU_PATH =
            "config/dragonminez/races/saiyan/forms/oozaru.json";

    /** The merged requisite: either SSJ4 form, at mastery via 4lb's gate. */
    static final String MERGED_REQUISITE =
            "oozaru.supersaiyan4,supersaiyan.supersaiyan4";

    Ssj4FpMergePatch() {
    }

    @Override
    public void apply() {
        if (!shouldApply()) {
            return;
        }
        Path file = FMLPaths.GAMEDIR.get().resolve(OOZARU_PATH);
        if (!Files.isRegularFile(file)) {
            DragonMineZLore.LOGGER.info("SSJ4 FP merge not run: {} is "
                    + "not present yet", file);
            return;
        }
        try {
            JsonFilePatch.apply(file, Ssj4FpMergePatch::correct);
        } catch (IOException exception) {
            DragonMineZLore.LOGGER.warn("Could not merge SSJ4 Full "
                    + "Power in {}: {}", file, exception.toString());
        } catch (RuntimeException exception) {
            DragonMineZLore.LOGGER.warn("SSJ4 FP merge left alone in {} "
                    + "- not JSON we understand: {}", file,
                    exception.toString());
        }
    }

    /**
     * The category toggle (owner ruling, option 2): off means Full Power
     * ships as stock with its own entry.
     *
     * @return whether this category should touch the filesystem
     */
    boolean shouldApply() {
        return ServerConfig.patchSsj4FpMerge();
    }

    /**
     * The correction: delete the FP entry and re-point the Limit
     * Breaker's requisite (package-private for the unit suite).
     *
     * @param root the parsed oozaru group file
     * @return whether anything changed
     */
    static boolean correct(JsonObject root) {
        String group = FormEconomyPatch.groupName(root);
        JsonObject forms = FormEconomyPatch.child(root, "forms");
        if (group == null || forms == null || !forms.has("supersaiyan4fp")) {
            return false;
        }
        forms.remove("supersaiyan4fp");
        DragonMineZLore.LOGGER.info("SSJ4 FP merge: removed "
                + "oozaru.supersaiyan4fp - the step folds into SSJ4");
        JsonElement lb = forms.get("supersaiyan4lb");
        if (lb != null && lb.isJsonObject()) {
            put(lb.getAsJsonObject(), "formRequisite", MERGED_REQUISITE);
        }
        return true;
    }

    private static boolean put(JsonObject form, String field,
            String value) {
        JsonElement current = form.get(field);
        if (current != null && current.isJsonPrimitive()
                && current.getAsString().equals(value)) {
            return false;
        }
        form.addProperty(field, value);
        return true;
    }
}
//?}
