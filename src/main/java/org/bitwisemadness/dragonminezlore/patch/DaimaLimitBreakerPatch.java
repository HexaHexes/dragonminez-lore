package org.bitwisemadness.dragonminezlore.patch;

//? if forge {
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import net.minecraftforge.fml.loading.FMLPaths;
import org.bitwisemadness.dragonminezlore.DragonMineZLore;
import org.bitwisemadness.dragonminezlore.config.ServerConfig;

/**
 * The SSJ4 [D] Limit Breaker (issue #33): materializes
 * {@code supersaiyan.supersaiyan4daimalb} - Daima's Limit Breaker, the
 * [D] SSJ4's divine-infusion sibling of GT's {@code oozaru.supersaiyan4lb}
 * - into the saiyan {@code supersaiyan} group, right after its [D] base.
 *
 * <p>The entry is a deep copy of the [D] base with the issue's spec
 * overlaid: GT4lb's unlock block (superforms skill 10, its [D] base at
 * mastery 100 as an {@code any} requisite, no saga/level gate), GT4lb's
 * elevated capstone mastery rates (0.006 passive / 0.04 per hit), the
 * five-SSG divine-infusion multipliers (350 + 2500 = 2850 on str/skp/
 * pwr/def, maxStats 2.0), GT4lb's {@code incompatibleWith} array, and
 * the owner's final animation ruling ({@code transf.daima}, superseding
 * the interim {@code transf.ssg2}). Everything else - visuals, model,
 * colors, drains - is the [D] base's own block. Its {@code energyDrain}
 * is written from the base's unlock saga through the #28 hold
 * calibration, and {@link FormEconomyPatch} re-solves it on every
 * subsequent boot through the {@code formRequisite} chain (same anchor,
 * same value - single writer after the insert).</p>
 *
 * <p>The form also joins the lore stack matrix's exclusion lists (a
 * mortal SSJ4: ultimate, UI and UE refuse it exactly as they refuse its
 * base) - see {@link StackEconomyPatch}.</p>
 *
 * <p>Gates: the engine's {@code patchMode} and the form-economy
 * category's {@code patchFormEconomy} (the issue's mechanism ruling:
 * our content behind our toggle). Absent -&gt; insert at the spec;
 * present -&gt; correct back to the spec; idempotent and backup-first
 * through {@link JsonFilePatch}.</p>
 */
public final class DaimaLimitBreakerPatch implements PatchModule {

    /** The target file, relative to the game dir. */
    static final String TARGET_FILE =
            "config/dragonminez/races/saiyan/forms/supersaiyan.json";

    /** The group the form belongs to (the file's groupName). */
    static final String GROUP = "supersaiyan";

    /** The [D] SSJ4 base the new form copies and requires. */
    static final String BASE_KEY = "supersaiyan4";

    /** The new form's internal name. */
    static final String NEW_KEY = "supersaiyan4daimalb";

    /** The [D] base's full key (the formRequisite target). */
    static final String BASE_FULL_KEY = GROUP + "." + BASE_KEY;

    /** The divine-infusion stat multiplier: [D] base 350 + five SSG x 500. */
    static final double DIVINE_MULTIPLIER = 2850.0D;

    /** Distance kept between doubles when deciding a value already stands. */
    private static final double EPSILON = 1.0E-6D;

    DaimaLimitBreakerPatch() {
    }

    @Override
    public void apply() {
        if (!shouldApply()) {
            return;
        }
        Path file = FMLPaths.GAMEDIR.get().resolve(TARGET_FILE);
        if (!Files.isRegularFile(file)) {
            DragonMineZLore.LOGGER.info("SSJ4 [D] Limit Breaker not "
                    + "materialized: {} is not present yet", file);
            return;
        }
        try {
            JsonFilePatch.apply(file, DaimaLimitBreakerPatch::correct);
        } catch (IOException exception) {
            DragonMineZLore.LOGGER.warn("Could not materialize the SSJ4 "
                    + "[D] Limit Breaker in {}: {}", file,
                    exception.toString());
        } catch (RuntimeException exception) {
            DragonMineZLore.LOGGER.warn("SSJ4 [D] Limit Breaker left alone "
                    + "in {} - not JSON we understand: {}", file,
                    exception.toString());
        }
    }

    /**
     * Shares the form-economy category's toggle (issue #33's mechanism
     * ruling): off means the pack carries no such form and the file
     * stays byte-identical.
     *
     * @return whether this category should touch the filesystem
     */
    boolean shouldApply() {
        return ServerConfig.patchFormEconomy();
    }

    /**
     * The correction: insert the spec after the [D] base when absent,
     * correct drift back to the spec when present (package-private for
     * the unit suite).
     *
     * @param root the parsed supersaiyan group file
     * @return whether anything changed
     */
    static boolean correct(JsonObject root) {
        String group = FormEconomyPatch.groupName(root);
        JsonObject forms = FormEconomyPatch.child(root, "forms");
        if (!GROUP.equals(group) || forms == null) {
            return false;
        }
        JsonElement baseElement = forms.get(BASE_KEY);
        if (baseElement == null || !baseElement.isJsonObject()) {
            DragonMineZLore.LOGGER.warn("SSJ4 [D] Limit Breaker not "
                    + "materialized: {} is missing from the {} group",
                    BASE_KEY, GROUP);
            return false;
        }
        JsonObject base = baseElement.getAsJsonObject();
        JsonElement existing = forms.get(NEW_KEY);
        if (existing == null || !existing.isJsonObject()) {
            root.add("forms", insertAfter(forms, materialize(base)));
            DragonMineZLore.LOGGER.info("SSJ4 [D] Limit Breaker "
                    + "materialized after {} in the {} group", BASE_KEY,
                    GROUP);
            return true;
        }
        return applySpec(existing.getAsJsonObject());
    }

    /**
     * The spec as a deep copy of the [D] base with the issue's
     * overrides applied and the hold-calibrated drain written.
     *
     * @param base the [D] SSJ4 base entry
     * @return the new form's entry
     */
    static JsonObject materialize(JsonObject base) {
        JsonObject spec = base.deepCopy();
        applySpec(spec);
        Integer expected = expectedEne(base);
        if (expected != null) {
            spec.addProperty("energyDrain", FormEconomyCalibration
                    .solveEnergyDrain(expected,
                            ServerConfig.formHoldSeconds(),
                            ServerConfig.regenFillSeconds()));
        }
        // else: the copied drain stands until FormEconomyPatch's chain
        // solve writes it on a later pass.
        return spec;
    }

    /**
     * The issue's spec overlay - every row the table pins, written only
     * where the live value differs.
     *
     * @param form the entry to correct in place
     * @return whether anything changed
     */
    static boolean applySpec(JsonObject form) {
        boolean changed = false;
        changed |= put(form, "name", NEW_KEY);
        changed |= put(form, "unlockOnSkillLevel", 10.0D);
        changed |= put(form, "formRequisite", BASE_FULL_KEY);
        changed |= put(form, "formRequisiteType", "any");
        changed |= put(form, "unlockOnMastery", 100.0D);
        changed |= put(form, "sagaRequisite", "");
        changed |= put(form, "levelRequisite", 0.0D);
        changed |= put(form, "maxMastery", 100.0D);
        changed |= put(form, "masteryPerHitDealt", 0.04D);
        changed |= put(form, "masteryPerHitReceived", 0.04D);
        changed |= put(form, "passiveMasteryEveryFiveSeconds", 0.006D);
        changed |= put(form, "stackOnMastery", 25.0D);
        changed |= put(form, "instantTransformOnMastery", 40.0D);
        changed |= put(form, "allowFreeTransformOnMastery", 50.0D);
        changed |= put(form, "formStackable", true);
        changed |= put(form, "shareMasteryMultiplier", 1.0D);
        changed |= put(form, "strMultiplier", DIVINE_MULTIPLIER);
        changed |= put(form, "skpMultiplier", DIVINE_MULTIPLIER);
        changed |= put(form, "pwrMultiplier", DIVINE_MULTIPLIER);
        changed |= put(form, "defMultiplier", DIVINE_MULTIPLIER);
        changed |= put(form, "maxStatsMultiplier", 2.0D);
        changed |= put(form, "maxCostMultiplier", 0.75D);
        changed |= put(form, "transformationAnimation", "transf.daima");
        changed |= putIncompatible(form);
        return changed;
    }

    /**
     * The expected ENE for the insert-time drain: the [D] base's unlock
     * saga through the parity table (the formRequisite chain resolves
     * the same way on later boots).
     *
     * @param base the [D] SSJ4 base entry
     * @return the expected ENE, or null when the saga resolves nowhere
     */
    static Integer expectedEne(JsonObject base) {
        String saga = FormEconomyPatch.text(base, "sagaRequisite");
        if (saga == null || saga.isBlank()) {
            DragonMineZLore.LOGGER.warn("SSJ4 [D] Limit Breaker drain: "
                    + "the {} base carries no saga gate - the chain "
                    + "solve writes it on a later pass", BASE_KEY);
            return null;
        }
        Integer expected = FormEconomyCalibration.SAGA_ENE.get(saga);
        if (expected == null) {
            DragonMineZLore.LOGGER.warn("SSJ4 [D] Limit Breaker drain: "
                    + "saga {} is outside the parity table - the chain "
                    + "solve writes it on a later pass", saga);
        }
        return expected;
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

    private static boolean put(JsonObject form, String field,
            boolean value) {
        JsonElement current = form.get(field);
        if (current != null && current.isJsonPrimitive()
                && current.getAsBoolean() == value) {
            return false;
        }
        form.addProperty(field, value);
        return true;
    }

    /** GT4lb's array, exact copy (the issue's spec). */
    private static boolean putIncompatible(JsonObject form) {
        JsonArray desired = new JsonArray();
        desired.add("ultimate.ultimate");
        JsonElement current = form.get("incompatibleWith");
        if (current != null && current.isJsonArray()
                && current.getAsJsonArray().toString()
                        .equals(desired.toString())) {
            return false;
        }
        form.add("incompatibleWith", desired);
        return true;
    }

    /**
     * Places the new entry directly after the [D] base (menu order
     * follows file order within a form type).
     *
     * @param forms the group's forms object
     * @param spec  the new entry
     * @return a rebuilt forms object carrying the insert
     */
    static JsonObject insertAfter(JsonObject forms, JsonObject spec) {
        JsonObject rebuilt = new JsonObject();
        for (Map.Entry<String, JsonElement> entry : forms.entrySet()) {
            rebuilt.add(entry.getKey(), entry.getValue());
            if (entry.getKey().equals(BASE_KEY)) {
                rebuilt.add(NEW_KEY, spec);
            }
        }
        if (!rebuilt.has(NEW_KEY)) {
            rebuilt.add(NEW_KEY, spec);
        }
        return rebuilt;
    }
}
//?}
