package org.bitwisemadness.dragonminezlore.patch;

//? if forge {
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.stream.Stream;
import net.minecraftforge.fml.loading.FMLPaths;
import org.bitwisemadness.dragonminezlore.DragonMineZLore;
import org.bitwisemadness.dragonminezlore.config.ServerConfig;

/**
 * The first correction category (issue #3): tournament fighter stats.
 * Every fighter object in {@code config/dragonminez/tournaments/*.json} -
 * champion, semifinalist, finalist and each contender - gets the health,
 * melee and ki overrides from this mod's config when they are set (a
 * value of -1 leaves the file's own number alone, so an unset knob is a
 * faithful pass-through and the retune pass can drive the same knobs).
 *
 * <p>The module only touches files the source mods already created:
 * materialising tournament configs from DragonMineZ's code defaults on a
 * fresh install is a per-category decision for the values issue, not the
 * engine's. The directory-level {@link #apply(Path, double, double, double)}
 * entry is the seam the integration suite boots twice.</p>
 */
public final class TournamentStatsPatch implements PatchModule {

    /** The fighter object keys this module corrects, in file order. */
    private static final String[] FIGHTER_ROLES = {
        "champion", "semifinalist", "finalist"
    };

    @Override
    public void apply() {
        if (!shouldApply()) {
            return;
        }
        apply(FMLPaths.GAMEDIR.get().resolve("config/dragonminez/tournaments"),
                ServerConfig.tournamentFighterHealth(),
                ServerConfig.tournamentFighterMelee(),
                ServerConfig.tournamentFighterKi());
    }

    /**
     * Whether this category has work to do: its toggle is on and at least
     * one knob is set. Exposed for the unit suite, which loads the spec
     * with synthetic values.
     *
     * @return true when {@link #apply()} should touch the filesystem
     */
    boolean shouldApply() {
        return ServerConfig.patchTournaments()
                && (ServerConfig.tournamentFighterHealth() >= 0.0D
                        || ServerConfig.tournamentFighterMelee() >= 0.0D
                        || ServerConfig.tournamentFighterKi() >= 0.0D);
    }

    /**
     * The directory-level application: corrects every tournament file in
     * one directory - idempotent and backup-first through
     * {@link JsonFilePatch}. Exposed for the integration suite.
     *
     * @param directory the tournament config directory; absent = no-op
     * @param health    health override, or a negative value to skip
     * @param melee     melee override, or a negative value to skip
     * @param ki        ki override, or a negative value to skip
     */
    static void apply(Path directory, double health, double melee, double ki) {
        if (!Files.isDirectory(directory)) {
            return;
        }
        try (Stream<Path> files = Files.list(directory)) {
            files.filter(path -> Objects.toString(path.getFileName(), "")
                    .endsWith(".json"))
                    .sorted()
                    .forEach(path -> {
                        try {
                            JsonFilePatch.apply(path,
                                    root -> correctFighters(root, health, melee, ki));
                        } catch (IOException exception) {
                            DragonMineZLore.LOGGER.warn(
                                    "Could not correct tournament stats in {}: {}",
                                    path, exception.toString());
                        }
                    });
        } catch (IOException exception) {
            DragonMineZLore.LOGGER.warn(
                    "Could not scan the tournament config directory: {}",
                    exception.toString());
        }
    }

    /**
     * The pure correction: apply every non-negative override to every
     * fighter object in one tournament file.
     *
     * @param root   the parsed tournament file, mutated in place
     * @param health health override, or a negative value to skip
     * @param melee  melee override, or a negative value to skip
     * @param ki     ki override, or a negative value to skip
     * @return true when at least one value changed
     */
    static boolean correctFighters(JsonObject root, double health, double melee,
            double ki) {
        boolean changed = false;
        for (String role : FIGHTER_ROLES) {
            JsonElement fighter = root.get(role);
            if (fighter != null && fighter.isJsonObject()) {
                changed |= applyOverrides(fighter.getAsJsonObject(),
                        health, melee, ki);
            }
        }
        JsonElement contenders = root.get("contenders");
        if (contenders != null && contenders.isJsonArray()) {
            for (JsonElement element : contenders.getAsJsonArray()) {
                if (element.isJsonObject()) {
                    changed |= applyOverrides(element.getAsJsonObject(),
                            health, melee, ki);
                }
            }
        }
        return changed;
    }

    private static boolean applyOverrides(JsonObject fighter, double health,
            double melee, double ki) {
        boolean changed = false;
        if (health >= 0.0D && set(fighter, "health", health)) {
            changed = true;
        }
        if (melee >= 0.0D && set(fighter, "meleeDamage", melee)) {
            changed = true;
        }
        if (ki >= 0.0D && set(fighter, "kiDamage", ki)) {
            changed = true;
        }
        return changed;
    }

    private static boolean set(JsonObject fighter, String key, double value) {
        double current = fighter.has(key) && fighter.get(key).isJsonPrimitive()
                ? fighter.get(key).getAsDouble()
                : Double.NaN;
        if (current == value) {
            return false;
        }
        fighter.addProperty(key, value);
        return true;
    }
}
//?}
