package org.bitwisemadness.dragonminezlore.patch;

//? if forge {
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraftforge.fml.loading.FMLPaths;
import org.bitwisemadness.dragonminezlore.DragonMineZLore;
import org.bitwisemadness.dragonminezlore.config.ServerConfig;

/**
 * The SSJ5 scrub (issue #32): removes DMZ Sparking's {@code ssj5} entry
 * from the AF group file so Super Saiyan 5 leaves the pack's form list.
 *
 * <p>The mechanism is entry deletion, not a file delete and not a flag -
 * {@code FormConfig$FormData} has no enable/hidden field, and the design
 * correction on the issue is decisive: dmzsparking's own installer
 * ({@code installForms = true}) recreates an <em>absent</em> group file
 * from its jar on every boot, while a file that is <em>present</em> with
 * the entry removed is left alone (until the jar fingerprint changes -
 * and even then this category re-scrubs on the same boot, because it
 * runs after the source mods' installers). The group metadata
 * ({@code groupName} / {@code formType}) stays, so the group, its skill
 * and its price records are untouched; only the form entry goes, leaving
 * the empty {@code forms} map DMZ tolerates (every accessor is
 * null-guarded and the menus iterate live config).</p>
 *
 * <p>The hard-coded {@code ssj5} strings in dmzsparking's code (the AF
 * login fallback, the SSJ5 master trial) were traced: the login path
 * only writes the selected-form string behind null guards and syncs,
 * and the trial degrades to a "form configuration missing" requirement -
 * config-side residue only, nothing this patcher can or needs to
 * reach.</p>
 *
 * <p>Gates: the engine's {@code patchMode} and this category's own
 * {@code patchSsj5Scrub}. Backup-first and idempotent through
 * {@link JsonFilePatch}.</p>
 */
public final class Ssj5ScrubPatch implements PatchModule {

    /** The AF group file, relative to the game dir. */
    static final String AF_FILE =
            "config/dragonminez/races/saiyan/forms/dmzsparking_af.json";

    /** The entry to remove (the group file itself is never deleted). */
    static final String FORM_KEY = "ssj5";

    Ssj5ScrubPatch() {
    }

    @Override
    public void apply() {
        if (!shouldApply()) {
            return;
        }
        Path file = FMLPaths.GAMEDIR.get().resolve(AF_FILE);
        if (!Files.isRegularFile(file)) {
            DragonMineZLore.LOGGER.info("SSJ5 scrub not run: {} is not "
                    + "present yet", file);
            return;
        }
        patchFile(file);
    }

    /**
     * Scrubs one AF group file through the patcher engine (package-
     * private for the unit suite).
     *
     * @param file the group file to correct
     */
    static void patchFile(Path file) {
        try {
            JsonFilePatch.apply(file, Ssj5ScrubPatch::correct);
        } catch (IOException exception) {
            DragonMineZLore.LOGGER.warn("Could not scrub SSJ5 from {}: {}",
                    file, exception.toString());
        } catch (RuntimeException exception) {
            DragonMineZLore.LOGGER.warn("SSJ5 scrub skipped for {} - not "
                    + "JSON we understand: {}", file, exception.toString());
        }
    }

    /**
     * The category toggle (issue #32): off means dmzsparking ships SSJ5
     * exactly as it shipped it.
     *
     * @return whether this category should touch the filesystem
     */
    boolean shouldApply() {
        return ServerConfig.patchSsj5Scrub();
    }

    /**
     * The correction: drop the entry, keep everything else (package-
     * private for the unit suite).
     *
     * @param root the parsed AF group file
     * @return whether anything changed
     */
    static boolean correct(JsonObject root) {
        JsonObject forms = FormEconomyPatch.child(root, "forms");
        if (forms == null || !forms.has(FORM_KEY)) {
            return false;
        }
        forms.remove(FORM_KEY);
        DragonMineZLore.LOGGER.info("SSJ5 scrub: removed {}.{} - the group "
                + "file stays (dmzsparking's installer recreates absent "
                + "files, never present ones)", GROUP_NAME(root), FORM_KEY);
        return true;
    }

    private static String GROUP_NAME(JsonObject root) {
        String group = FormEconomyPatch.groupName(root);
        return group == null ? "?" : group;
    }
}
//?}
