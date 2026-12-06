package org.bitwisemadness.dragonminezlore.config;

//? if forge {
import net.minecraftforge.common.ForgeConfigSpec;

/**
 * The mod's SERVER configuration - {@code dragonminez_lore-server.toml},
 * one file (issue #3: never fork a second). Every lore correction this
 * mod applies to DragonMine Z's and DMZ Sparking's configs is a knob
 * here: a master switch, one switch per correction category, and the
 * values each category applies. Values are read live at server start,
 * where the patcher runs.
 *
 * <p>Override knobs use -1 as "do not correct" so an unset value leaves
 * the source mod's own numbers untouched - the harvested values from the
 * pack's server start there and get retuned per category (charter
 * requirement 3).</p>
 */
public final class ServerConfig {

    /** Server key: the master switch on all config patching (default on). */
    public static final String PATCH_CONFIGS_KEY = "patchConfigs";

    /** Server key: whether tournament fighter stats are corrected (default on). */
    public static final String PATCH_TOURNAMENTS_KEY = "patchTournaments";

    /** Server key: whether the embedded lore datapack is extracted (default on). */
    public static final String EXTRACT_LORE_DATAPACK_KEY = "extractLoreDatapack";

    /** Server key: fighter health override (-1 = leave the source value). */
    public static final String TOURNAMENT_FIGHTER_HEALTH_KEY = "tournamentFighterHealth";

    /** Server key: fighter melee damage override (-1 = leave the source value). */
    public static final String TOURNAMENT_FIGHTER_MELEE_KEY = "tournamentFighterMelee";

    /** Server key: fighter ki damage override (-1 = leave the source value). */
    public static final String TOURNAMENT_FIGHTER_KI_KEY = "tournamentFighterKi";

    private static final ForgeConfigSpec.Builder SERVER = new ForgeConfigSpec.Builder();

    /** The master switch on every config patch (default on). */
    public static final ForgeConfigSpec.BooleanValue PATCH_CONFIGS =
            SERVER.comment("Re-apply this mod's lore corrections to DragonMine Z and "
                            + "DMZ Sparking's config files on every server start "
                            + "(idempotent, backed up before the first change). Off = "
                            + "the source mods' configs are never touched.")
                    .define(PATCH_CONFIGS_KEY, true);

    /** Whether tournament fighter stats are corrected (default on). */
    public static final ForgeConfigSpec.BooleanValue PATCH_TOURNAMENTS =
            SERVER.comment("Correct tournament fighter stats (health, melee and ki "
                            + "damage on champions, semifinalists, finalists and "
                            + "contenders) in config/dragonminez/tournaments/*.json.")
                    .define(PATCH_TOURNAMENTS_KEY, true);

    /** Whether the embedded lore datapack is extracted (default on). */
    public static final ForgeConfigSpec.BooleanValue EXTRACT_LORE_DATAPACK =
            SERVER.comment("Extract this mod's lore datapack to "
                            + "<world>/datapacks/dragonminez_lore.zip on every "
                            + "server start, where it carries its own datapack id "
                            + "and can be disabled on its own. The world reads its "
                            + "datapacks just before extraction runs, so the pack "
                            + "loads from the next restart on. Off removes the "
                            + "extracted file, leaving stock datapack behaviour.")
                    .define(EXTRACT_LORE_DATAPACK_KEY, true);

    /** Fighter health override; -1 leaves the source value (default -1). */
    public static final ForgeConfigSpec.DoubleValue TOURNAMENT_FIGHTER_HEALTH =
            SERVER.comment("Health for every tournament fighter; -1 keeps each file's "
                            + "own value.")
                    .defineInRange(TOURNAMENT_FIGHTER_HEALTH_KEY, -1.0D, -1.0D,
                            Double.MAX_VALUE);

    /** Fighter melee damage override; -1 leaves the source value (default -1). */
    public static final ForgeConfigSpec.DoubleValue TOURNAMENT_FIGHTER_MELEE =
            SERVER.comment("Melee damage for every tournament fighter; -1 keeps each "
                            + "file's own value.")
                    .defineInRange(TOURNAMENT_FIGHTER_MELEE_KEY, -1.0D, -1.0D,
                            Double.MAX_VALUE);

    /** Fighter ki damage override; -1 leaves the source value (default -1). */
    public static final ForgeConfigSpec.DoubleValue TOURNAMENT_FIGHTER_KI =
            SERVER.comment("Ki damage for every tournament fighter; -1 keeps each "
                            + "file's own value.")
                    .defineInRange(TOURNAMENT_FIGHTER_KI_KEY, -1.0D, -1.0D,
                            Double.MAX_VALUE);

    /** This mod's SERVER spec - registered as {@code dragonminez_lore-server.toml}. */
    public static final ForgeConfigSpec SPEC = SERVER.build();

    private ServerConfig() {
    }

    /** Whether config patching runs right now (live read, default on). */
    public static boolean patchConfigs() {
        return PATCH_CONFIGS.get();
    }

    /** Whether tournament stats are corrected right now (live read, default on). */
    public static boolean patchTournaments() {
        return PATCH_TOURNAMENTS.get();
    }

    /** Whether the lore datapack is extracted right now (live read, default on). */
    public static boolean extractLoreDatapack() {
        return EXTRACT_LORE_DATAPACK.get();
    }

    /** The fighter health override right now (live read, -1 = off). */
    public static double tournamentFighterHealth() {
        return TOURNAMENT_FIGHTER_HEALTH.get();
    }

    /** The fighter melee override right now (live read, -1 = off). */
    public static double tournamentFighterMelee() {
        return TOURNAMENT_FIGHTER_MELEE.get();
    }

    /** The fighter ki override right now (live read, -1 = off). */
    public static double tournamentFighterKi() {
        return TOURNAMENT_FIGHTER_KI.get();
    }
}
//?}
