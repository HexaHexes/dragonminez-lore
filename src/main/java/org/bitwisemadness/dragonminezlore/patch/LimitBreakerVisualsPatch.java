package org.bitwisemadness.dragonminezlore.patch;

//? if forge {
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraftforge.fml.loading.FMLPaths;
import org.bitwisemadness.dragonminezlore.DragonMineZLore;
import org.bitwisemadness.dragonminezlore.config.ServerConfig;

/**
 * The Limit Breaker god-ki look (owner directives, riding the #33 form
 * content): both SSJ4 Limit Breaker forms - the GT line's
 * {@code oozaru.supersaiyan4lb} and the materialized
 * {@code supersaiyan.supersaiyan4daimalb} - take the hair color that is
 * the mix of the Daima SSJ4's hair and Super Saiyan God's hair, and
 * Super Saiyan God's god-ki outline; the [D] Limit Breaker additionally
 * takes Super Saiyan God's red eyes.
 *
 * <p>The sources of truth are read from the live configs at patch time,
 * so the look tracks them: the hair mix is the per-channel mean of
 * {@code supersaiyan.supersaiyan4}'s {@code hairColor} and
 * {@code godforms.supersaiyangod}'s (half-up rounding - the shipped
 * #83073F + #DD002A = #B00435), the eyes are SSG's {@code eye1Color} /
 * {@code eye2Color}, and the outline is SSG's whole
 * {@code outlineShader} block. The [D] Limit Breaker's other copied
 * visuals (model, colors, animation) are untouched, and the GT Limit
 * Breaker keeps its own eyes and fur - only the three ruled values
 * change.
 *
 * <p>Runs after {@link DaimaLimitBreakerPatch} (the [D] form must exist
 * first); its spec never writes hair, eyes or the outline, so the two
 * modules cannot fight. Gates: the engine's {@code patchMode} and the
 * form-economy category's {@code patchFormEconomy} - the same toggle
 * that materializes the [D] form. Backup-first and idempotent through
 * {@link JsonFilePatch}.
 */
public final class LimitBreakerVisualsPatch implements PatchModule {

    /** SSG's group file - the god-ki source of truth. */
    static final String GODFORMS_PATH =
            "config/dragonminez/races/saiyan/forms/godforms.json";

    /** The [D] line's file - carries both the base and the [D] LB. */
    static final String SUPERSSAIYAN_PATH =
            "config/dragonminez/races/saiyan/forms/supersaiyan.json";

    /** The GT line's file - carries the GT Limit Breaker. */
    static final String OOZARU_PATH =
            "config/dragonminez/races/saiyan/forms/oozaru.json";

    LimitBreakerVisualsPatch() {
    }

    /**
     * The three ruled values, derived from the live sources.
     *
     * @param hair    the Daima-SSG hair mix (both LB forms)
     * @param eye1    SSG's eye color ([D] LB only)
     * @param eye2    SSG's eye color ([D] LB only)
     * @param outline SSG's outlineShader block (both LB forms)
     */
    record GodKiLook(String hair, String eye1, String eye2,
            JsonObject outline) {
    }

    @Override
    public void apply() {
        if (!shouldApply()) {
            return;
        }
        Path gameDir = FMLPaths.GAMEDIR.get();
        patchAll(gameDir.resolve(GODFORMS_PATH),
                gameDir.resolve(SUPERSSAIYAN_PATH),
                gameDir.resolve(OOZARU_PATH));
    }

    /**
     * Shares the form-economy category's toggle: off means the LB forms
     * keep their shipped looks.
     *
     * @return whether this category should touch the filesystem
     */
    boolean shouldApply() {
        return ServerConfig.patchFormEconomy();
    }

    /**
     * Reads the sources and corrects both LB files (package-private for
     * the unit suite).
     *
     * @param godforms    SSG's group file (the source of truth)
     * @param supersaiyan the [D] line's file (mix source + [D] LB target)
     * @param oozaru      the GT line's file (GT LB target)
     */
    static void patchAll(Path godforms, Path supersaiyan, Path oozaru) {
        GodKiLook look = readLook(godforms, supersaiyan);
        if (look == null) {
            return;
        }
        if (Files.isRegularFile(supersaiyan)) {
            apply(supersaiyan, root -> correctDaimaLb(root, look));
        }
        if (Files.isRegularFile(oozaru)) {
            apply(oozaru, root -> correctGtLb(root, look));
        }
    }

    private static void apply(Path file, JsonFilePatch.Correction correction) {
        try {
            JsonFilePatch.apply(file, correction);
        } catch (IOException exception) {
            DragonMineZLore.LOGGER.warn("Could not apply the Limit "
                    + "Breaker god-ki look to {}: {}", file,
                    exception.toString());
        } catch (RuntimeException exception) {
            DragonMineZLore.LOGGER.warn("Limit Breaker look left alone "
                    + "in {} - not JSON we understand: {}", file,
                    exception.toString());
        }
    }

    /**
     * Derives the look from the live sources: SSG's hair, eyes and
     * outline plus the Daima base's hair for the mix. A missing or
     * unparsable source warns and skips - the ruling has no fallback
     * values, the live configs are the source of truth.
     *
     * @param godforms    SSG's group file
     * @param supersaiyan the [D] line's file
     * @return the derived look, or null when a source cannot be read
     */
    static GodKiLook readLook(Path godforms, Path supersaiyan) {
        try {
            JsonObject ssg = form(readRoot(godforms), "godforms",
                    "supersaiyangod");
            JsonObject daima = form(readRoot(supersaiyan), "supersaiyan",
                    "supersaiyan4");
            if (ssg == null || daima == null) {
                DragonMineZLore.LOGGER.warn("Limit Breaker god-ki look "
                        + "skipped: the SSG or Daima SSJ4 source form is "
                        + "missing");
                return null;
            }
            String hair = mixHex(text(daima, "hairColor"),
                    text(ssg, "hairColor"));
            if (hair == null) {
                DragonMineZLore.LOGGER.warn("Limit Breaker god-ki look "
                        + "skipped: hair colors '{}' / '{}' are not "
                        + "#RRGGBB", text(daima, "hairColor"),
                        text(ssg, "hairColor"));
                return null;
            }
            JsonElement outline = ssg.get("outlineShader");
            if (outline == null || !outline.isJsonObject()) {
                DragonMineZLore.LOGGER.warn("Limit Breaker god-ki look "
                        + "skipped: SSG carries no outlineShader");
                return null;
            }
            return new GodKiLook(hair, text(ssg, "eye1Color"),
                    text(ssg, "eye2Color"), outline.getAsJsonObject());
        } catch (IOException | RuntimeException exception) {
            DragonMineZLore.LOGGER.warn("Limit Breaker god-ki look "
                    + "skipped - source unreadable: {}",
                    exception.toString());
            return null;
        }
    }

    /**
     * The [D] Limit Breaker: hair mix, SSG red eyes, SSG outline - the
     * rest of its copied spec stands.
     *
     * @param root the parsed supersaiyan group file
     * @param look the derived look
     * @return whether anything changed
     */
    static boolean correctDaimaLb(JsonObject root, GodKiLook look) {
        JsonObject form = form(root, "supersaiyan",
                "supersaiyan4daimalb");
        if (form == null) {
            return false;
        }
        boolean changed = put(form, "hairColor", look.hair());
        changed |= put(form, "eye1Color", look.eye1());
        changed |= put(form, "eye2Color", look.eye2());
        changed |= putOutline(form, look.outline());
        return changed;
    }

    /**
     * The GT Limit Breaker: hair mix and SSG outline - its own eyes and
     * fur colors stay.
     *
     * @param root the parsed oozaru group file
     * @param look the derived look
     * @return whether anything changed
     */
    static boolean correctGtLb(JsonObject root, GodKiLook look) {
        JsonObject form = form(root, "oozaru", "supersaiyan4lb");
        if (form == null) {
            return false;
        }
        boolean changed = put(form, "hairColor", look.hair());
        changed |= putOutline(form, look.outline());
        return changed;
    }

    private static boolean put(JsonObject form, String field,
            String value) {
        if (value == null || value.isEmpty()) {
            return false;
        }
        JsonElement current = form.get(field);
        if (current != null && current.isJsonPrimitive()
                && current.getAsString().equals(value)) {
            return false;
        }
        form.addProperty(field, value);
        return true;
    }

    private static boolean putOutline(JsonObject form, JsonObject outline) {
        JsonElement current = form.get("outlineShader");
        if (current != null && current.isJsonObject()
                && current.getAsJsonObject().equals(outline)) {
            return false;
        }
        form.add("outlineShader", outline.deepCopy());
        return true;
    }

    /**
     * The hair ruling as arithmetic: the per-channel mean of two
     * {@code #RRGGBB} colors, rounded half-up (the shipped
     * #83073F + #DD002A = #B00435).
     *
     * @param left  the Daima SSJ4 hair color
     * @param right the SSG hair color
     * @return the mixed color, or null when either input is not #RRGGBB
     */
    static String mixHex(String left, String right) {
        if (!isHex(left) || !isHex(right)) {
            return null;
        }
        int[] mixed = new int[3];
        for (int channel = 0; channel < 3; channel++) {
            int a = Integer.parseInt(
                    left.substring(1 + channel * 2, 3 + channel * 2), 16);
            int b = Integer.parseInt(
                    right.substring(1 + channel * 2, 3 + channel * 2), 16);
            mixed[channel] = (int) Math.round((a + b) / 2.0D);
        }
        return String.format("#%02X%02X%02X", mixed[0], mixed[1],
                mixed[2]);
    }

    private static boolean isHex(String color) {
        return color != null && color.matches("#[0-9a-fA-F]{6}");
    }

    private static JsonObject readRoot(Path file) throws IOException {
        return com.google.gson.JsonParser.parseString(
                Files.readString(file, StandardCharsets.UTF_8))
                .getAsJsonObject();
    }

    private static JsonObject form(JsonObject root, String group,
            String name) {
        if (root == null || !group.equals(FormEconomyPatch.groupName(root))) {
            return null;
        }
        JsonObject forms = FormEconomyPatch.child(root, "forms");
        if (forms == null) {
            return null;
        }
        JsonElement form = forms.get(name);
        return form != null && form.isJsonObject()
                ? form.getAsJsonObject() : null;
    }

    private static String text(JsonObject form, String name) {
        JsonElement value = form.get(name);
        return value != null && value.isJsonPrimitive()
                ? value.getAsString() : "";
    }
}
//?}
