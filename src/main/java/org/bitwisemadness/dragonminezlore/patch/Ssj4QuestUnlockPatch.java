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
 * The SSJ4 quest unlocks (owner directives): the unlock moment of both
 * SSJ4 forms shifts to their respective quest - SSJ4 [GT] to
 * {@code gt_saga:28} ("Super Saiyan 4", the Baby-arc breakthrough) and
 * SSJ4 [D] to the Daima saga's closing quest - replacing the mastery
 * moment gate. The stock superforms-skill value stays put: the form
 * list sorts by it ascending within a form type, so it doubles as the
 * line's order key (zeroing it floated both SSJ4s to the front of
 * their lines - owner report), and at story time the quest is still
 * the binding gate (skill 8 lands long before GT/Daima). The
 * previous-form requisite stays: it is a prerequisite, not a moment
 * (you own the earlier form long before the quest lands).
 *
 * <p>The quest tokens are knobs ({@code ssj4GtQuest},
 * {@code ssj4DaimaQuest}; empty = leave the stock gates), and both
 * tokens live in {@link FormEconomyCalibration#SAGA_ENE} at the parity
 * band's GT/Daima era - so the #28 drain re-solves at the new unlock
 * moment, which is the whole point of the anchor. Files:
 * {@code races/saiyan/forms/oozaru.json} ([GT]) and
 * {@code races/saiyan/forms/supersaiyan.json} ([D]).</p>
 *
 * <p>Gates: the engine's {@code patchMode} and the form-economy
 * category's {@code patchFormEconomy}. Backup-first and idempotent
 * through {@link JsonFilePatch}.</p>
 */
public final class Ssj4QuestUnlockPatch implements PatchModule {

    /** The GT line's file. */
    static final String OOZARU_PATH =
            "config/dragonminez/races/saiyan/forms/oozaru.json";

    /** The [D] line's file (also carries the [D] Limit Breaker). */
    static final String SUPERSSAIYAN_PATH =
            "config/dragonminez/races/saiyan/forms/supersaiyan.json";

    /**
     * The stock {@code unlockOnSkillLevel} of both SSJ4s
     * ({@code DefaultFormsFactory}: 8). The form list sorts by this
     * value ascending within a form type (then by name), so it doubles
     * as the line's order key: zeroing it floated both SSJ4s to the
     * front of their lines (owner report). Kept at stock, the order is
     * story-correct - SSJ Mastered 4, SSJ2 5, SSJ3 6, SSJ4 8, Limit
     * Breaker 10 - and the quest remains the binding unlock at story
     * time (skill 8 is reached long before the GT/Daima sagas).
     */
    static final double STOCK_SKILL_ORDER_KEY = 8.0D;

    Ssj4QuestUnlockPatch() {
    }

    @Override
    public void apply() {
        if (!shouldApply()) {
            return;
        }
        Path gameDir = FMLPaths.GAMEDIR.get();
        String gtQuest = ServerConfig.ssj4GtQuest();
        if (gtQuest != null && !gtQuest.isBlank()) {
            apply(gameDir.resolve(OOZARU_PATH), "supersaiyan4", gtQuest);
        }
        String daimaQuest = ServerConfig.ssj4DaimaQuest();
        if (daimaQuest != null && !daimaQuest.isBlank()) {
            apply(gameDir.resolve(SUPERSSAIYAN_PATH), "supersaiyan4",
                    daimaQuest);
        }
    }

    /**
     * Shares the form-economy category's toggle: off means both forms
     * keep their stock gates.
     *
     * @return whether this category should touch the filesystem
     */
    boolean shouldApply() {
        return ServerConfig.patchFormEconomy();
    }

    private static void apply(Path file, String form, String quest) {
        if (!Files.isRegularFile(file)) {
            DragonMineZLore.LOGGER.info("SSJ4 quest unlock not applied: "
                    + "{} is not present yet", file);
            return;
        }
        try {
            JsonFilePatch.apply(file,
                    root -> correct(root, form, quest));
        } catch (IOException exception) {
            DragonMineZLore.LOGGER.warn("Could not apply the SSJ4 quest "
                    + "unlock to {}: {}", file, exception.toString());
        } catch (RuntimeException exception) {
            DragonMineZLore.LOGGER.warn("SSJ4 quest unlock left alone in "
                    + "{} - not JSON we understand: {}", file,
                    exception.toString());
        }
    }

    /**
     * The correction: set the form's saga gate to the quest, drop the
     * skill/mastery moment gates, keep the form requisite
     * (package-private for the unit suite).
     *
     * @param root  the parsed group file
     * @param form  the form's key inside the group
     * @param quest the quest token to gate on
     * @return whether anything changed
     */
    static boolean correct(JsonObject root, String form, String quest) {
        String group = FormEconomyPatch.groupName(root);
        JsonObject forms = FormEconomyPatch.child(root, "forms");
        if (group == null || forms == null) {
            return false;
        }
        JsonElement entry = forms.get(form);
        if (entry == null || !entry.isJsonObject()) {
            return false;
        }
        JsonObject target = entry.getAsJsonObject();
        boolean changed = put(target, "sagaRequisite", quest);
        changed |= put(target, "unlockOnSkillLevel",
                STOCK_SKILL_ORDER_KEY);
        changed |= put(target, "unlockOnMastery", 0.0D);
        if (changed) {
            DragonMineZLore.LOGGER.info("SSJ4 quest unlock: {}.{} now "
                    + "unlocks at {} (quest gate set, mastery moment "
                    + "dropped, stock skill kept as the list order key, "
                    + "form requisite kept)", group, form, quest);
        }
        return changed;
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

    private static boolean put(JsonObject form, String field, double value) {
        JsonElement current = form.get(field);
        if (current != null && current.isJsonPrimitive()) {
            try {
                if (current.getAsDouble() == value) {
                    return false;
                }
            } catch (RuntimeException notANumber) {
                // Fall through: the approved value replaces garbage.
            }
        }
        form.addProperty(field, value);
        return true;
    }
}
//?}
