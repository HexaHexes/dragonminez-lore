package org.bitwisemadness.dragonminezlore.patch;

//? if forge {
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.file.Path;
import net.minecraftforge.fml.loading.FMLPaths;
import org.bitwisemadness.dragonminezlore.DragonMineZLore;
import org.bitwisemadness.dragonminezlore.config.ServerConfig;

/**
 * The world-boss party scaling correction (issue #66): writes this
 * mod's {@code healthPerExtraMember} and {@code damagePerExtraMember}
 * into DragonMine Z's {@code general-server.json} - the two numbers it
 * adds to a world boss for every player beyond the first.
 *
 * <p>DragonMine Z reads them through
 * {@code GeneralServerConfig.getWorldBoss()} and applies them as a
 * {@code MULTIPLY_TOTAL} modifier ("World boss group scaling") to the
 * boss's maximum health, melee damage and ki blast damage, sized
 * {@code value x max(0, partySize - 1)}. So a solo boss sits exactly
 * on the derived lore row, and each extra player lifts it: at the
 * shipped {@code 0.5} / {@code 0.25} a duo runs 1.5x health and 1.25x
 * damage, a full party considerably more. Leaving that scaling alone
 * would mean the rebalance row is only ever true for a solo fight.</p>
 *
 * <p>The shipped defaults are DragonMine Z's own numbers, so an
 * untouched install is a faithful pass-through and the file is only
 * rewritten when a knob actually differs - idempotent and
 * backup-first through {@link JsonFilePatch}, like every other
 * category. A negative knob is not corrected, so an unset value leaves
 * the source file's own number in place. The directory-level
 * {@link #apply(Path, double, double)} entry is the seam the unit
 * suite drives against temp files.</p>
 */
public final class WorldBossPartyPatch implements PatchModule {

    /** The DragonMine Z server config this category corrects. */
    static final String GENERAL_SERVER_PATH =
            "config/dragonminez/general-server.json";

    /** The object the party scaling lives under. */
    private static final String WORLD_BOSS_KEY = "worldBoss";

    /** DragonMine Z's health-per-extra-member key. */
    private static final String HEALTH_KEY = "healthPerExtraMember";

    /** DragonMine Z's damage-per-extra-member key. */
    private static final String DAMAGE_KEY = "damagePerExtraMember";

    @Override
    public void apply() {
        if (!shouldApply()) {
            return;
        }
        apply(FMLPaths.GAMEDIR.get().resolve(GENERAL_SERVER_PATH),
                ServerConfig.worldBossHealthPerExtraMember(),
                ServerConfig.worldBossDamagePerExtraMember());
    }

    /**
     * Whether this category has work to do: its toggle is on and at
     * least one knob is set. Exposed for the unit suite, which loads
     * the spec with synthetic values.
     *
     * @return true when {@link #apply()} should touch the filesystem
     */
    boolean shouldApply() {
        return ServerConfig.patchWorldBossParty()
                && (ServerConfig.worldBossHealthPerExtraMember() >= 0.0D
                        || ServerConfig.worldBossDamagePerExtraMember()
                                >= 0.0D);
    }

    /**
     * The file-level application: corrects the party scaling in one
     * DragonMine Z server config - idempotent and backup-first through
     * {@link JsonFilePatch}. Exposed for the unit suite.
     *
     * @param file   the server config; absent = no-op
     * @param health health per extra member, or negative to skip
     * @param damage damage per extra member, or negative to skip
     */
    static void apply(Path file, double health, double damage) {
        try {
            JsonFilePatch.apply(file,
                    root -> correctPartyScaling(root, health, damage));
        } catch (IOException exception) {
            DragonMineZLore.LOGGER.warn(
                    "Could not correct the world-boss party scaling "
                            + "in {}: {}", file, exception.toString());
        } catch (RuntimeException exception) {
            DragonMineZLore.LOGGER.warn(
                    "World-boss party scaling left alone in {} - {}",
                    file, exception.toString());
        }
    }

    /**
     * The pure correction: set both party-scaling numbers under
     * {@code worldBoss} when they differ.
     *
     * @param root   the parsed file, mutated in place
     * @param health health per extra member, or negative to skip
     * @param damage damage per extra member, or negative to skip
     * @return true when at least one value changed
     */
    static boolean correctPartyScaling(JsonObject root, double health,
            double damage) {
        JsonElement worldBoss = root.get(WORLD_BOSS_KEY);
        if (worldBoss == null || !worldBoss.isJsonObject()) {
            return false;
        }
        JsonObject boss = worldBoss.getAsJsonObject();
        boolean changed = false;
        if (health >= 0.0D && set(boss, HEALTH_KEY, health)) {
            changed = true;
        }
        if (damage >= 0.0D && set(boss, DAMAGE_KEY, damage)) {
            changed = true;
        }
        return changed;
    }

    /**
     * Writes one number, reporting whether it actually moved.
     *
     * @param object the object holding the key
     * @param key    the key to write
     * @param value  the value to write
     * @return true when the file's own number differed
     */
    private static boolean set(JsonObject object, String key, double value) {
        double current = object.has(key)
                && object.get(key).isJsonPrimitive()
                        ? object.get(key).getAsDouble()
                        : Double.NaN;
        if (current == value) {
            return false;
        }
        object.addProperty(key, value);
        return true;
    }
}
//?}
