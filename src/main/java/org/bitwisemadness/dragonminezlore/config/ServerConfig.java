package org.bitwisemadness.dragonminezlore.config;

//? if forge {
import net.minecraftforge.common.ForgeConfigSpec;

/**
 * The mod's SERVER configuration - {@code dragonminez_lore-server.toml},
 * one file (issue #3: never fork a second). Every lore correction this
 * mod applies to DragonMine Z's and DMZ Sparking's configs is a knob
 * here: the run mode (always/once/off), one switch per correction
 * category, and the values each category applies. Values are read live
 * at server start, where the patcher runs.
 *
 * <p>Override knobs use -1 as "do not correct" so an unset value leaves
 * the source mod's own numbers untouched - the harvested values from the
 * pack's server start there and get retuned per category (charter
 * requirement 3).</p>
 */
public final class ServerConfig {

    /** Server key: the patcher's run mode (default always). */
    public static final String PATCH_MODE_KEY = "patchMode";

    /** Server key: whether tournament fighter stats are corrected (default on). */
    public static final String PATCH_TOURNAMENTS_KEY = "patchTournaments";

    /** Server key: whether the hits-to-kill calibration is corrected (default on). */
    public static final String PATCH_HITS_TO_KILL_KEY = "patchHitsToKill";

    /** Server key: the target average hits to kill at stat parity (default 8). */
    public static final String TARGET_HITS_TO_KILL_KEY = "targetHitsToKill";

    /** Server key: the Limit Breaker ritual donor count (default 5; <= 0 = leave the source). */
    public static final String LIMIT_BREAKER_DONORS_KEY = "limitBreakerDonors";

    /** Server key: whether the embedded lore datapack is extracted (default on). */
    public static final String EXTRACT_LORE_DATAPACK_KEY = "extractLoreDatapack";

    /** Server key: whether natural spawns scale with the player (default on). */
    public static final String SCALE_NATURAL_SPAWNS_KEY = "scaleNaturalSpawns";

    /** Server key: which player stat the scaling anchor reads. */
    public static final String SCALE_ANCHOR_KEY = "scaleAnchor";

    /** Server key: whose natural spawns the scaler covers. */
    public static final String SCALE_NAMESPACES_KEY = "scaleNamespaces";

    /** Server key: the anchor value that maps to a x1.0 multiplier. */
    public static final String SCALE_BASELINE_KEY = "scaleBaseline";

    /** Server key: curve step - multiplier gain per tenfold of anchor. */
    public static final String SCALE_STEP_KEY = "scaleStep";

    /** Server key: the multiplier ceiling. */
    public static final String SCALE_CEILING_KEY = "scaleCeiling";

    /** Server key: the multiplier floor (stock behaviour floor). */
    public static final String SCALE_FLOOR_KEY = "scaleFloor";

    /** Server key: how far to look for the anchoring player. */
    public static final String SCALE_SCAN_RANGE_KEY = "scaleScanRange";

    /** Server key: entity ids the scaling must never touch. */
    public static final String SCALE_BLACKLIST_KEY = "scaleBlacklist";

    /** Server key: hard ceiling on scaled stats, as a multiple of the original (issue #36). */
    public static final String SCALE_STAT_CAP_KEY = "scaleStatCap";

    /** Server key: the Lv label on scaled enemies (issue #36). */
    public static final String SCALE_MOB_LABEL_KEY = "scaleMobLabel";

    /** Server key: fighter health override (-1 = leave the source value). */
    public static final String TOURNAMENT_FIGHTER_HEALTH_KEY = "tournamentFighterHealth";

    /** Server key: fighter melee damage override (-1 = leave the source value). */
    public static final String TOURNAMENT_FIGHTER_MELEE_KEY = "tournamentFighterMelee";

    /** Server key: fighter ki damage override (-1 = leave the source value). */
    public static final String TOURNAMENT_FIGHTER_KI_KEY = "tournamentFighterKi";

    private static final ForgeConfigSpec.Builder SERVER = new ForgeConfigSpec.Builder();

    /** How the patcher runs: always / once / off (default always). */
    public static final ForgeConfigSpec.ConfigValue<String> PATCH_MODE =
            SERVER.comment("How this mod's lore corrections run: ALWAYS "
                            + "re-applies them to DragonMine Z and DMZ Sparking's "
                            + "config files on every server start (idempotent, "
                            + "backed up before the first change) so a source-mod "
                            + "update that regenerates its configs gets corrected "
                            + "again; ONCE runs one pass at the next server start "
                            + "and then sets this key to OFF (re-set it to ONCE "
                            + "to run again - an apply-now button); OFF = the "
                            + "source mods' configs are never touched. Supersedes "
                            + "the patchConfigs boolean (patchConfigs=false -> "
                            + "off).")
                    .define(PATCH_MODE_KEY, PatchMode.ALWAYS,
                            PatchMode::isValidValue);

    /** Whether tournament fighter stats are corrected (default on). */
    public static final ForgeConfigSpec.BooleanValue PATCH_TOURNAMENTS =
            SERVER.comment("Correct tournament fighter stats (health, melee and ki "
                            + "damage on champions, semifinalists, finalists and "
                            + "contenders) in config/dragonminez/tournaments/*.json.")
                    .define(PATCH_TOURNAMENTS_KEY, true);

    /** Whether the hits-to-kill calibration is corrected (default on). */
    public static final ForgeConfigSpec.BooleanValue PATCH_HITS_TO_KILL =
            SERVER.comment("Correct DragonMine Z's adaptive mitigation in "
                            + "config/dragonminez/combat.json so an attack "
                            + "whose damage equals the player's stats kills in "
                            + "about targetHitsToKill hits on average. Off = "
                            + "the combat file keeps DMZ's stock values.")
                    .define(PATCH_HITS_TO_KILL_KEY, true);

    /** The target average hits to kill at stat parity (default 8). */
    public static final ForgeConfigSpec.ConfigValue<Integer> TARGET_HITS_TO_KILL =
            SERVER.comment("The average hits it takes to die at stat parity "
                            + "(DEF/VIT/STR equal to the incoming damage). The "
                            + "four adaptive-mitigation keys in combat.json are "
                            + "derived from it - changing it re-calibrates on "
                            + "the next boot under patchMode = always. Values "
                            + "below about 3 are unreachable with mitigation "
                            + "alone and clamp to the achievable floor.")
                    .defineInRange(TARGET_HITS_TO_KILL_KEY, 8, 1, 100);

    /** The Limit Breaker ritual donor count (default 5; 0 or -1 = leave the source). */
    public static final ForgeConfigSpec.ConfigValue<Integer> LIMIT_BREAKER_DONORS =
            SERVER.comment("Donor count the patcher writes into DMZ Sparking's "
                            + "config/dmzsparking/training.toml ([limitBreaker] "
                            + "donors) for the Limit Breaker ritual - SSJ4 Limit "
                            + "Breaker is SSJ4 infused with the divine ki of five "
                            + "Super Saiyan Gods, so the ritual needs five donors. "
                            + "0 or -1 leaves dmzsparking's own count.")
                    .defineInRange(LIMIT_BREAKER_DONORS_KEY, 5, -1, 12);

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

    /** Whether natural spawns scale with the player (default on). */
    public static final ForgeConfigSpec.BooleanValue SCALE_NATURAL_SPAWNS =
            SERVER.comment("Scale naturally spawned DragonMine Z and DMZ Sparking "
                            + "mobs with the nearest player's DMZ stats, up to the "
                            + "configured ceiling. Off = stock stats. Quest and "
                            + "tournament fighters are never scaled (their own "
                            + "difficulty tiers scale them).")
                    .define(SCALE_NATURAL_SPAWNS_KEY, true);

    /** Which player stat the scaling anchor reads (default battle power). */
    public static final ForgeConfigSpec.ConfigValue<String> SCALE_ANCHOR =
            SERVER.comment("The player stat the curve reads: BATTLE_POWER (the "
                            + "pack's shared canonical number) or DMZ_LEVEL (to "
                            + "match dmz_apothic_vanilla_scaling exactly).")
                    .define(SCALE_ANCHOR_KEY, "BATTLE_POWER",
                            value -> "BATTLE_POWER".equals(value)
                                    || "DMZ_LEVEL".equals(value));

    /** Whose natural spawns the scaler covers (default vanilla + DMZ + Sparking). */
    public static final ForgeConfigSpec.ConfigValue<java.util.List<? extends String>>
            SCALE_NAMESPACES =
            SERVER.comment("Entity id namespaces whose natural spawns scale - "
                            + "vanilla mobs join the DMZ/Sparking ones (the "
                            + "absorbed dmz_apothic_vanilla_scaling coverage). "
                            + "Empty = nothing scales.")
                    .defineList(SCALE_NAMESPACES_KEY,
                            java.util.List.of("minecraft", "dragonminez",
                                    "dmzsparking"),
                            value -> value instanceof String);

    /** The anchor value that maps to a x1.0 multiplier (default 100). */
    public static final ForgeConfigSpec.DoubleValue SCALE_BASELINE =
            SERVER.comment("The anchor value at which mobs spawn at x1.0 - the "
                            + "peak-human battle power baseline, shared with the "
                            + "drop curve.")
                    .defineInRange(SCALE_BASELINE_KEY, 100.0D, 1.0D, 1.0E12D);

    /** Curve step - multiplier gain per tenfold of anchor (default 1.0). */
    public static final ForgeConfigSpec.DoubleValue SCALE_STEP =
            SERVER.comment("Multiplier gained per tenfold the anchor grows past "
                            + "the baseline: 1.0 means x2 at 1,000 battle power, "
                            + "x3 at 10,000, and so on.")
                    .defineInRange(SCALE_STEP_KEY, 1.0D, 0.0D, 100.0D);

    /** The multiplier ceiling (default 100x). */
    public static final ForgeConfigSpec.DoubleValue SCALE_CEILING =
            SERVER.comment("The highest multiplier a scaled mob can reach, no "
                            + "matter how strong the anchoring player is.")
                    .defineInRange(SCALE_CEILING_KEY, 100.0D, 1.0D, 1000.0D);

    /** The multiplier floor (default 1.0 = stock). */
    public static final ForgeConfigSpec.DoubleValue SCALE_FLOOR =
            SERVER.comment("The lowest multiplier a scaled mob can reach - 1.0 "
                            + "means weak players never make mobs weaker than "
                            + "stock. If this exceeds the ceiling, the ceiling "
                            + "wins.")
                    .defineInRange(SCALE_FLOOR_KEY, 1.0D, 0.1D, 1000.0D);

    /** How far to look for the anchoring player (default 96). */
    public static final ForgeConfigSpec.DoubleValue SCALE_SCAN_RANGE =
            SERVER.comment("How many blocks around a spawn to look for the "
                            + "player whose stats anchor it; no player in range "
                            + "means the mob spawns stock.")
                    .defineInRange(SCALE_SCAN_RANGE_KEY, 96.0D, 16.0D, 512.0D);

    /** Entity ids the scaling must never touch (dmzscaling's defaults). */
    public static final ForgeConfigSpec.ConfigValue<java.util.List<? extends String>>
            SCALE_BLACKLIST =
            SERVER.comment("Entity ids (e.g. dragonminez:bandit) that always "
                            + "spawn at stock stats. Defaults to the vanilla "
                            + "blacklist dmzscaling shipped.")
                    .defineList(SCALE_BLACKLIST_KEY,
                            java.util.List.of("minecraft:silverfish",
                                    "minecraft:endermite"),
                            value -> value instanceof String);

    /** The scaled-stat ceiling, as a multiple of the original (default 1000x, issue #36). */
    public static final ForgeConfigSpec.ConfigValue<Integer> SCALE_STAT_CAP =
            SERVER.comment("Hard ceiling (issue #36): a scaled mob's stats never "
                            + "exceed this multiple of its own original stats, "
                            + "whatever the curve says - the guarantee holds even "
                            + "when another mod's stat pass has already moved the "
                            + "value. 1 = no upward scaling at all.")
                    .defineInRange(SCALE_STAT_CAP_KEY, 1000, 1, 1000000);

    /** The Lv label on scaled enemies (default OPENWORLD, issue #36). */
    public static final ForgeConfigSpec.ConfigValue<String> SCALE_MOB_LABEL =
            SERVER.comment("The 'Lv' label on scaled enemies: ALWAYS labels every "
                            + "mob this scaler adopts, NEVER strips the openworld "
                            + "foes' labels, OPENWORLD leaves DMZ Sparking's zone "
                            + "labels as they are (the shipped behaviour).")
                    .define(SCALE_MOB_LABEL_KEY, "OPENWORLD",
                            value -> "ALWAYS".equals(value) || "NEVER".equals(value)
                                    || "OPENWORLD".equals(value));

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

    /** The patcher's run mode right now (live read, default always). */
    public static String patchMode() {
        return PATCH_MODE.get();
    }

    /** The once-flip: rewrites the run mode to off (autosaved to disk). */
    public static void setPatchModeOff() {
        PATCH_MODE.set(PatchMode.OFF);
    }

    /** Whether tournament stats are corrected right now (live read, default on). */
    public static boolean patchTournaments() {
        return PATCH_TOURNAMENTS.get();
    }

    /** Whether the hits-to-kill calibration runs right now (live read, default on). */
    public static boolean patchHitsToKill() {
        return PATCH_HITS_TO_KILL.get();
    }

    /** The target average hits to kill at parity right now (live read, default 8). */
    public static int targetHitsToKill() {
        return TARGET_HITS_TO_KILL.get();
    }

    /** The Limit Breaker ritual donor count right now (live read, default 5, <= 0 = off). */
    public static int limitBreakerDonors() {
        return LIMIT_BREAKER_DONORS.get();
    }

    /** Whether the lore datapack is extracted right now (live read, default on). */
    public static boolean extractLoreDatapack() {
        return EXTRACT_LORE_DATAPACK.get();
    }

    /** Whether natural spawns scale right now (live read, default on). */
    public static boolean scaleNaturalSpawns() {
        return SCALE_NATURAL_SPAWNS.get();
    }

    /** The scaling anchor name right now (live read, default BATTLE_POWER). */
    public static String scaleAnchor() {
        return SCALE_ANCHOR.get();
    }

    /** The namespaces the scaler covers right now (live read). */
    public static java.util.List<? extends String> scaleNamespaces() {
        return SCALE_NAMESPACES.get();
    }

    /** The curve baseline right now (live read, default 100). */
    public static double scaleBaseline() {
        return SCALE_BASELINE.get();
    }

    /** The curve step right now (live read, default 1.0). */
    public static double scaleStep() {
        return SCALE_STEP.get();
    }

    /** The multiplier ceiling right now (live read, default 100). */
    public static double scaleCeiling() {
        return SCALE_CEILING.get();
    }

    /** The multiplier floor right now (live read, default 1.0). */
    public static double scaleFloor() {
        return SCALE_FLOOR.get();
    }

    /** The anchoring-player scan range right now (live read, default 96). */
    public static double scaleScanRange() {
        return SCALE_SCAN_RANGE.get();
    }

    /** The scaling blacklist right now (live read, default empty). */
    public static java.util.List<? extends String> scaleBlacklist() {
        return SCALE_BLACKLIST.get();
    }

    /** The scaled-stat ceiling right now (live read, default 1000x original). */
    public static int scaleStatCap() {
        return SCALE_STAT_CAP.get();
    }

    /** The Lv-label mode right now (live read, default OPENWORLD). */
    public static String scaleMobLabel() {
        return SCALE_MOB_LABEL.get();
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
