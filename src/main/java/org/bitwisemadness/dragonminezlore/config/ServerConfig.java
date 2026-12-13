package org.bitwisemadness.dragonminezlore.config;

//? if forge {
import net.minecraftforge.common.ForgeConfigSpec;
import org.bitwisemadness.dragonminezlore.DragonMineZLore;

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

    /** Server key: how a party's anchors combine for the spawn anchor (issue #8). */
    public static final String SCALE_PARTY_MODE_KEY = "scalePartyMode";

    /** Server key: full-stat bonus per extra co-op party member (issue #8). */
    public static final String PARTY_BONUS_STAT_KEY =
            "partyBonusStatPerExtraPlayer";

    /** Server key: cap on the combined party bonus multiplier (issue #8). */
    public static final String MAX_PARTY_BONUS_KEY = "maxPartyBonusMultiplier";

    /** Server key: the weapon/enchant share replaces the flat addend (issue #23). */
    public static final String SCALE_WEAPON_DAMAGE_KEY = "scaleWeaponDamage";

    /** Server key: per-item weapon share of DMZ melee, percent points (issue #23). */
    public static final String WEAPON_PERCENTS_KEY = "weaponPercents";

    /** Server key: enchant flat as percent points times K (issue #20). */
    public static final String ENCHANT_FLAT_DAMAGE_SCALE_KEY = "enchantFlatDamageScale";

    /** Server key: scale attack speed with battle power (issue #23). */
    public static final String SCALE_ATTACK_SPEED_KEY = "scaleAttackSpeed";

    /** Server key: the attack-speed curve's battle power baseline (issue #23). */
    public static final String ATTACK_SPEED_BASELINE_KEY = "attackSpeedBaseline";

    /** Server key: the attack-speed curve's step (issue #23). */
    public static final String ATTACK_SPEED_STEP_KEY = "attackSpeedStep";

    /** Server key: the attack-speed multiplier ceiling (issue #23). */
    public static final String ATTACK_SPEED_CEILING_KEY = "attackSpeedCeiling";

    /** Server key: armor contributes as % mitigation, not defense-stat points (issue #23). */
    public static final String SCALE_ARMOR_MITIGATION_KEY = "scaleArmorMitigation";

    /** Server key: per-material per-slot armor share, percent points (issue #23). */
    public static final String ARMOR_PERCENTS_KEY = "armorPercents";

    /** Server key: write the calibrated form drains (issue #28). */
    public static final String PATCH_FORM_ECONOMY_KEY = "patchFormEconomy";

    /** Server key: the target form hold time in seconds (issue #28). */
    public static final String FORM_HOLD_SECONDS_KEY = "formHoldSeconds";

    /** Server key: passive HP/Ki/Stamina fill floor in seconds (issue #28). */
    public static final String REGEN_FILL_SECONDS_KEY = "regenFillSeconds";

    /** Server key: passive poise fill floor in seconds (issue #28). */
    public static final String POISE_REGEN_FILL_SECONDS_KEY =
            "poiseRegenFillSeconds";

    /** Server key: scrub DMZ Sparking's SSJ5 form entry (issue #32). */
    public static final String PATCH_SSJ5_SCRUB_KEY = "patchSsj5Scrub";

    /** Server key: SSJ4 [GT]'s unlock quest (owner directive). */
    public static final String SSJ4_GT_QUEST_KEY = "ssj4GtQuest";

    /** Server key: SSJ4 [D]'s unlock quest (owner directive). */
    public static final String SSJ4_DAIMA_QUEST_KEY = "ssj4DaimaQuest";

    /** Server key: merge SSJ4 Full Power into SSJ4 (owner ruling, option 2). */
    public static final String PATCH_SSJ4_FP_MERGE_KEY = "patchSsj4FpMerge";

    /** Server key: fighter health override (-1 = leave the source value). */
    public static final String TOURNAMENT_FIGHTER_HEALTH_KEY = "tournamentFighterHealth";

    /** Server key: fighter melee damage override (-1 = leave the source value). */
    public static final String TOURNAMENT_FIGHTER_MELEE_KEY = "tournamentFighterMelee";

    /** Server key: fighter ki damage override (-1 = leave the source value). */
    public static final String TOURNAMENT_FIGHTER_KI_KEY = "tournamentFighterKi";

    /** Server key: write the signed canon form multiplier table (issue #53). */
    public static final String PATCH_FORM_MULTIPLIERS_KEY = "patchFormMultipliers";

    /** Server key: the maxMastery written to every form (issue #53). */
    public static final String FORM_MAX_MASTERY_KEY = "formMaxMastery";

    /** Server key: the percent of the canon target each form starts at (issue #53). */
    public static final String FORM_START_PERCENT_KEY = "formStartPercent";

    /** Server key: per-form start percent overrides (issue #53). */
    public static final String FORM_START_OVERRIDES_KEY = "formStartOverrides";

    /** Server key: the band deviation guard in percent (issue #53). */
    public static final String FORM_MAX_DEVIATION_PERCENT_KEY =
            "formMaxDeviationPercent";

    /** Server key: the non-linear ladder compression ratio (issue #53). */
    public static final String FORM_COMPRESSION_KEY = "formCompression";

    /** Server key: mastery required on the requisite to unlock a form (issue #53). */
    public static final String FORM_UNLOCK_MASTERY_KEY = "formUnlockMastery";

    /** Server key: mastery required to allow stacking (issue #53). */
    public static final String FORM_STACK_MASTERY_KEY = "formStackMastery";

    /** Server key: the mastery inheritance rate in percent (issue #53). */
    public static final String FORM_INHERIT_MASTERY_PERCENT_KEY =
            "formInheritMasteryPercent";

    /** Server key: write the derived mob stats (issue #8 / W1). */
    public static final String PATCH_MOB_STATS_KEY = "patchMobStats";

    /** Server key: world bosses take their derived row (issue #66). */
    public static final String WORLD_BOSS_LORE_STATS_KEY =
            "worldBossLoreStats";

    /** Server key: the world-boss party scaling is corrected (#66). */
    public static final String PATCH_WORLD_BOSS_PARTY_KEY =
            "patchWorldBossParty";

    /** Server key: world-boss health added per extra party member. */
    public static final String WORLD_BOSS_HEALTH_PER_EXTRA_MEMBER_KEY =
            "worldBossHealthPerExtraMember";

    /** Server key: world-boss damage added per extra party member. */
    public static final String WORLD_BOSS_DAMAGE_PER_EXTRA_MEMBER_KEY =
            "worldBossDamagePerExtraMember";

    /** Server key: the enemy health knob (issue #8 / W1). */
    public static final String ENEMY_TANKY_MULTIPLIER_KEY =
            "enemyTankyMultiplier";

    /** Server key: the enemy damage knob (issue #8 / W1). */
    public static final String ENEMY_DAMAGE_MULTIPLIER_KEY =
            "enemyDamageMultiplier";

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

    /** How a party's anchors combine for the spawn anchor (default NEAREST, issue #8). */
    public static final ForgeConfigSpec.ConfigValue<String> SCALE_PARTY_MODE =
            SERVER.comment("How the scaler combines a party's anchors: NEAREST "
                            + "keeps today's behavior (the closest player alone), "
                            + "AVERAGE reads the online party's mean, STRONGEST "
                            + "its best, and the hybrids blend 50/50 with the "
                            + "closest player. Party = PartyManager's online "
                            + "members of the closest player inside "
                            + "scaleScanRange; solo degrades to NEAREST.")
                    .define(SCALE_PARTY_MODE_KEY, "NEAREST",
                            value -> "NEAREST".equals(value)
                                    || "AVERAGE".equals(value)
                                    || "STRONGEST".equals(value)
                                    || "NEAREST_AVERAGE".equals(value)
                                    || "NEAREST_STRONGEST".equals(value));

    /** The per-extra-member full-stat co-op bonus (default 0.10, issue #8). */
    public static final ForgeConfigSpec.DoubleValue PARTY_BONUS_STAT =
            SERVER.comment("Full-stat multiplier bonus per extra co-op party "
                            + "member beyond the first, composed on top of the "
                            + "curve (0.10 = +10% per extra member - the "
                            + "absorbed mod's HP-only 0.35 widened to all stats "
                            + "by owner ruling). 0 = off.")
                    .defineInRange(PARTY_BONUS_STAT_KEY, 0.10D, 0.0D, 5.0D);

    /** The ceiling on the combined party bonus (default 2.5, issue #8). */
    public static final ForgeConfigSpec.DoubleValue MAX_PARTY_BONUS =
            SERVER.comment("The ceiling on the combined party bonus multiplier "
                            + "(2.5 = at most x2.5 from co-op numbers - the "
                            + "absorbed mod's cap).")
                    .defineInRange(MAX_PARTY_BONUS_KEY, 2.5D, 1.0D, 20.0D);

    /** The weapon share of DMZ melee per item, percent points (issue #23). */
    public static final ForgeConfigSpec.ConfigValue<java.util.List<? extends String>>
            WEAPON_PERCENTS =
            SERVER.comment("Per-item weapon contribution as percent of the "
                            + "player's DMZ melee (issue #23): swing = melee x "
                            + "(1 + weapon% + enchant%). Entries are "
                            + "'item_id=percent', e.g. 'minecraft:iron_sword=8.45' "
                            + "- the rebalanced sqrt ladder from the approved "
                            + "value table. Items not listed (fists, tools, "
                            + "unregistered) share 0; off = stock flat addend.")
                    .defineList(WEAPON_PERCENTS_KEY, weaponPercentDefaults(),
                            value -> value instanceof String
                                    && ((String) value).matches(
                                            "[^=]+=\\d+(\\.\\d+)?"));

    /** Whether the weapon/enchant share replaces the flat addend (default on, issue #23). */
    public static final ForgeConfigSpec.ConfigValue<Boolean> SCALE_WEAPON_DAMAGE =
            SERVER.comment("Issue #23: the melee line becomes "
                            + "swing = melee x (1 + weapon% + enchant%), the flat "
                            + "vanilla addend removed. false = stock DMZ "
                            + "composition (stat line + flat addend).")
                    .define(SCALE_WEAPON_DAMAGE_KEY, true);

    /** Enchant flat as percent points times K (default 2.0, issue #20). */
    public static final ForgeConfigSpec.ConfigValue<Double> ENCHANT_FLAT_DAMAGE_SCALE =
            SERVER.comment("K (issue #20): the enchant's flat damage is "
                            + "reinterpreted as percent points of the player's fist "
                            + "and multiplied by K - Sharp V (flat 3) contributes "
                            + "3 x K percent. 0 disables the enchant share.")
                    .defineInRange(ENCHANT_FLAT_DAMAGE_SCALE_KEY, 2.0D, 0.0D,
                            100.0D);

    /** Whether attack speed scales with battle power (default on, issue #23). */
    public static final ForgeConfigSpec.ConfigValue<Boolean> SCALE_ATTACK_SPEED =
            SERVER.comment("Issue #23: effective attack speed = per-item base "
                            + "x clamp(1 + step x log10(bp / baseline), 1, "
                            + "ceiling). false = stock per-item speeds.")
                    .define(SCALE_ATTACK_SPEED_KEY, true);

    /** The attack-speed curve's battle power baseline (default 1000, issue #23). */
    public static final ForgeConfigSpec.ConfigValue<Double> ATTACK_SPEED_BASELINE =
            SERVER.comment("Battle power at which the attack-speed curve sits at "
                            + "x1 (issue #23).")
                    .defineInRange(ATTACK_SPEED_BASELINE_KEY, 1000.0D, 1.0D,
                            1.0E9D);

    /** The attack-speed curve's step (default 0.5, issue #23). */
    public static final ForgeConfigSpec.ConfigValue<Double> ATTACK_SPEED_STEP =
            SERVER.comment("Attack-speed growth per tenfold battle power "
                            + "(issue #23): 0.5 adds +50% at 10x the baseline.")
                    .defineInRange(ATTACK_SPEED_STEP_KEY, 0.5D, 0.0D, 10.0D);

    /** The attack-speed multiplier ceiling (default 2.0, issue #23). */
    public static final ForgeConfigSpec.ConfigValue<Double> ATTACK_SPEED_CEILING =
            SERVER.comment("Hard ceiling on the attack-speed multiplier "
                            + "(issue #23); 1.0 disables upward scaling.")
                    .defineInRange(ATTACK_SPEED_CEILING_KEY, 2.0D, 1.0D, 10.0D);

    /** Whether armor contributes as % mitigation instead of defense points (default on, issue #23). */
    public static final ForgeConfigSpec.ConfigValue<Boolean> SCALE_ARMOR_MITIGATION =
            SERVER.comment("Issue #23: worn armor leaves the defense-stat fold "
                            + "(armor x 0.5 + toughness x 0.7) and instead applies "
                            + "as percent mitigation composed with DMZ's damage "
                            + "curve - gear armor counts exactly once. false = "
                            + "stock fold plus no percent mitigation.")
                    .define(SCALE_ARMOR_MITIGATION_KEY, true);

    /** Per-material per-slot armor share, percent points (issue #23). */
    public static final ForgeConfigSpec.ConfigValue<java.util.List<? extends String>>
            ARMOR_PERCENTS =
            SERVER.comment("Armor pieces as percent of incoming damage before "
                            + "DMZ's curve (issue #23), entries 'material:slot="
                            + "percent' where material is ArmorMaterial.getName "
                            + "(netherite, kikono, ...) and slot is head/chest/"
                            + "legs/feet. Composed across pieces as 1 - P(1 - p). "
                            + "The approved ladder: full netherite ~20%, the DMZ "
                            + "KIKONO sets ~27%.")
                    .defineList(ARMOR_PERCENTS_KEY, armorPercentDefaults(),
                            value -> value instanceof String
                                    && ((String) value).matches(
                                            "[^=]+:\\w+=\\d+(\\.\\d+)?"));

    /** Whether the calibrated form drains are written (default on, issue #28). */
    public static final ForgeConfigSpec.ConfigValue<Boolean> PATCH_FORM_ECONOMY =
            SERVER.comment("Issue #28: write this mod's calibrated per-form "
                            + "energyDrain (each draining form holds ~"
                            + "formHoldSeconds at its unlock stats, never "
                            + "passively forever). false = DMZ's stock "
                            + "drains, including forms that sustain "
                            + "indefinitely.")
                    .define(PATCH_FORM_ECONOMY_KEY, true);

    /** The target form hold in seconds (default 120, issue #28). */
    public static final ForgeConfigSpec.ConfigValue<Double> FORM_HOLD_SECONDS =
            SERVER.comment("The owner's hold target (issue #28): every "
                            + "draining form's energyDrain derives from this "
                            + "at the unlock stats, mastery 0. The drain and "
                            + "regen are whole points per second, so holds "
                            + "land in an integer band around the target "
                            + "(the posted table's hold column shows the "
                            + "achieved value per form).")
                    .defineInRange(FORM_HOLD_SECONDS_KEY, 120.0D, 30.0D,
                            600.0D);

    /** Passive HP/Ki/Stamina fill floor in seconds (default 300, issue #28). */
    public static final ForgeConfigSpec.ConfigValue<Double> REGEN_FILL_SECONDS =
            SERVER.comment("Passive floor (issue #28): health, ki and "
                            + "stamina regenerate at most pool/this per "
                            + "second - the trickle players supplement with "
                            + "skills and items. 0 = stock DMZ rates. The "
                            + "form derivation reads this knob, so lowering "
                            + "the floor does not shorten form holds.")
                    .defineInRange(REGEN_FILL_SECONDS_KEY, 300.0D, 0.0D,
                            3600.0D);

    /** Passive poise fill floor in seconds (default 60, issue #28). */
    public static final ForgeConfigSpec.ConfigValue<Double> POISE_REGEN_FILL_SECONDS =
            SERVER.comment("Passive poise floor (issue #28): poise "
                            + "regenerates at most pool/this per second "
                            + "(stock is 10%/s - fill 10). Lower = the "
                            + "guard-break recovery loop stretches; 0 = "
                            + "stock.")
                    .defineInRange(POISE_REGEN_FILL_SECONDS_KEY, 60.0D,
                            0.0D, 3600.0D);

    /** Whether the canon form multipliers are written (default on, issue #53). */
    public static final ForgeConfigSpec.ConfigValue<Boolean> PATCH_FORM_MULTIPLIERS =
            SERVER.comment("Issue #53: write this mod's signed canon form "
                            + "multiplier table - str/skp/def/pwr on all "
                            + "122 forms, vit/ene locked to 1.0 - plus the "
                            + "mastery, start and compression knobs below. "
                            + "false = stock DMZ multipliers (issue #33's "
                            + "2850 Limit Breaker values then stand).")
                    .define(PATCH_FORM_MULTIPLIERS_KEY, true);

    /** The maxMastery written to every form (default 1000, issue #53). */
    public static final ForgeConfigSpec.ConfigValue<Integer> FORM_MAX_MASTERY =
            SERVER.comment("The mastery cap written to every form's "
                            + "maxMastery (issue #53 - the owner scaled the "
                            + "arc to 1000; the startPercent curve completes "
                            + "at this value). <= 0 leaves each form's "
                            + "stock cap.")
                    .defineInRange(FORM_MAX_MASTERY_KEY, 1000, 0, 100000);

    /** The percent of the canon target each form starts at (default 50, issue #53). */
    public static final ForgeConfigSpec.ConfigValue<Integer> FORM_START_PERCENT =
            SERVER.comment("Percent of the canon target each form starts at "
                            + "mastery 0 (issue #53): config = target x "
                            + "pct/100 and maxStatsMultiplier = 100/pct, so "
                            + "the mastery cap always lands on the target. "
                            + "Kaioken stays flat - its per-form flag "
                            + "wins.")
                    .defineInRange(FORM_START_PERCENT_KEY, 50, 1, 100);

    /** Per-form start percent overrides (default empty, issue #53). */
    public static final ForgeConfigSpec.ConfigValue<java.util.List<? extends String>>
            FORM_START_OVERRIDES =
            SERVER.comment("Per-form start overrides (issue #53): "
                            + "'group.formId=percent' entries that beat "
                            + "formStartPercent - the owner's 'some "
                            + "endgame forms start weaker and grow "
                            + "stronger' allowance (for example "
                            + "ultrainstinct.mastered=40 starts below the "
                            + "kaioken-boosted band and overtakes it). "
                            + "Empty = every form follows formStartPercent.")
                    .defineList(FORM_START_OVERRIDES_KEY,
                            java.util.List.of(),
                            value -> value instanceof String
                                    && ((String) value).matches(
                                            "[A-Za-z0-9_.]+=[1-9][0-9]?"));

    /** The max deviation allowed between anchored forms (default 15, issue #53). */
    public static final ForgeConfigSpec.ConfigValue<Integer> FORM_MAX_DEVIATION_PERCENT =
            SERVER.comment("The band guard (issue #53): every declared "
                            + "anchor-relation (SSJB -> LB and the Signs, "
                            + "golden -> the black/orange steps, "
                            + "LB + kaioken x20 -> E/P and MUI) must sit "
                            + "within this percent of its anchor or the "
                            + "patch logs a warning. <= 0 skips the check; "
                            + "the signed table's tightest step is +15%.")
                    .defineInRange(FORM_MAX_DEVIATION_PERCENT_KEY, 15, 0, 100);

    /** The non-linear ladder compression ratio (default 1.0 = lore, issue #53). */
    public static final ForgeConfigSpec.ConfigValue<Double> FORM_COMPRESSION =
            SERVER.comment("Non-linear ladder compression (issue #53): 1.0 "
                            + "= the signed lore values exactly. Targets at "
                            + "or below SSJ3 (x400) never move - the quick "
                            + "early climb is preserved - and above it "
                            + "log10(T') = log10(400) + span x (t - (1-r) x "
                            + "t^2), slope 1 just above SSJ3 with "
                            + "compression ramping toward the top. Bands "
                            + "move as units so every deviation relation "
                            + "stays exact. Range 0.5-2.0.")
                    .defineInRange(FORM_COMPRESSION_KEY, 1.0D, 0.5D, 2.0D);

    /** Next-form unlock gate as a percent of the mastery arc (default 25, issue #53). */
    public static final ForgeConfigSpec.ConfigValue<Integer> FORM_UNLOCK_MASTERY =
            SERVER.comment("The next-form unlock gate as a percent of the "
                            + "form's mastery arc (issue #53): a form "
                            + "unlocks only when its formRequisite has "
                            + "reached this percent of maxMastery (DMZ's "
                            + "meetsMasteryRequisite). Written as "
                            + "percent x maxMastery / 100, so the gate "
                            + "follows formMaxMastery (25 of the 1000 "
                            + "arc = 250). Forms without a requisite "
                            + "never check it. 0 leaves stock values.")
                    .defineInRange(FORM_UNLOCK_MASTERY_KEY, 25, 0, 100);

    /** The stacking gate as a percent of the mastery arc (default 10, issue #53). */
    public static final ForgeConfigSpec.ConfigValue<Integer> FORM_STACK_MASTERY =
            SERVER.comment("The stacking gate as a percent of the form's "
                            + "mastery arc (issue #53 - owner "
                            + "clarification): stackOnMastery is the "
                            + "mastery needed to allow stacking between "
                            + "that form and another. Written as "
                            + "percent x maxMastery / 100 (10 of the "
                            + "1000 arc = 100, owner ruling); forms with "
                            + "a stock of 0 (no stack gate) keep 0. 0 "
                            + "leaves stock values.")
                    .defineInRange(FORM_STACK_MASTERY_KEY, 10, 0, 100);

    /** The mastery inheritance rate in percent (default 25, issue #53). */
    public static final ForgeConfigSpec.ConfigValue<Integer> FORM_INHERIT_MASTERY_PERCENT =
            SERVER.comment("How much mastery forms inherit (issue #53): "
                            + "training a form grants this percent of the "
                            + "gain to every form it lists in "
                            + "shareMasteryWith (Character.gainMastery - "
                            + "donor-side; group.form ids, so links cross "
                            + "form groups). Written on donors only; the "
                            + "owner's SSB ruling puts Perfected and "
                            + "Evolved both under Blue.")
                    .defineInRange(FORM_INHERIT_MASTERY_PERCENT_KEY, 25, 0,
                            100);

    /** Whether derived mob stats are written (default on, issue #8 / W1). */
    public static final ForgeConfigSpec.ConfigValue<Boolean> PATCH_MOB_STATS =
            SERVER.comment("Issue #8 / W1: write this mod's derived mob "
                            + "stats - canon PL -> 0.5xPL / 0.05xPL / "
                            + "0.05xPL, compressed by formCompression, "
                            + "knobbed by enemyTankyMultiplier and "
                            + "enemyDamageMultiplier - into "
                            + "entities.json (every id, no registry "
                            + "fall-through) and the quest/sidequest "
                            + "KILL objectives. Excluded ids keep their "
                            + "values. off = stock mob stats.")
                    .define(PATCH_MOB_STATS_KEY, true);

    /**
     * Whether a world boss is held on its derived row (default on,
     * issue #66).
     *
     * <p>DMZ writes world-boss stats twice: {@code entities.json} at
     * join (which this mod already patches to the row), then its own
     * hardcoded literals through {@code applyFixedStats()} on wake,
     * reset and NBT load - {@code bossHealth(x) = x * HARD.hp * 4}
     * and {@code bossDamage(x) = x * HARD.damage}. The second write is
     * the one that reaches a fight, so the row has to be re-asserted
     * after it. off = stock hardcoded world-boss stats.</p>
     */
    public static final ForgeConfigSpec.ConfigValue<Boolean> WORLD_BOSS_LORE_STATS =
            SERVER.comment("Issue #66: hold every world boss on the "
                            + "derived lore row (0.5xPL health, "
                            + "0.05xPL melee and ki) after DragonMine "
                            + "Z's hardcoded applyFixedStats write. "
                            + "DMZ's party scaling "
                            + "(healthPerExtraMember / "
                            + "damagePerExtraMember) still applies on "
                            + "top. off = stock hardcoded stats.")
                    .define(WORLD_BOSS_LORE_STATS_KEY, true);

    /**
     * Whether the world-boss party scaling is corrected (default on,
     * issue #66).
     *
     * <p>DragonMine Z scales a world boss up for every player beyond
     * the first - {@code healthPerExtraMember} and
     * {@code damagePerExtraMember} from its own
     * {@code general-server.json}, applied as a {@code MULTIPLY_TOTAL}
     * modifier to health, melee and ki. This mod's patcher writes those
     * two numbers from the knobs below, so they follow the same
     * config-first rule as every other lore value. The shipped defaults
     * are DragonMine Z's own, so an untouched install is a no-op. off =
     * DragonMine Z's file is left exactly as it is.</p>
     */
    public static final ForgeConfigSpec.ConfigValue<Boolean> PATCH_WORLD_BOSS_PARTY =
            SERVER.comment("Issue #66: write this mod's world-boss "
                            + "party scaling - the health and damage "
                            + "each extra party member adds to the "
                            + "boss - into DragonMine Z's "
                            + "general-server.json. The shipped "
                            + "defaults are DragonMine Z's own values, "
                            + "so an untouched install changes "
                            + "nothing. off = leave the source file "
                            + "alone.")
                    .define(PATCH_WORLD_BOSS_PARTY_KEY, true);

    /**
     * The world-boss health per extra member (default 0.5, issue #66).
     *
     * <p>DragonMine Z's shipped value: each player beyond the first
     * adds half again to the boss's maximum health, as a
     * {@code MULTIPLY_TOTAL} modifier - a solo boss gets nothing, a
     * duo runs 1.5x, a trio 2x. Negative values are not corrected, so
     * an unset knob leaves the source file's number alone.</p>
     */
    public static final ForgeConfigSpec.ConfigValue<Double> WORLD_BOSS_HEALTH_PER_EXTRA_MEMBER =
            SERVER.comment("Issue #66: world-boss maximum health "
                            + "added per extra party member "
                            + "(MULTIPLY_TOTAL; 0.5 = a duo boss at "
                            + "1.5x, a trio at 2x). DragonMine Z's "
                            + "shipped value. negative = do not "
                            + "correct.")
                    .define(WORLD_BOSS_HEALTH_PER_EXTRA_MEMBER_KEY, 0.5D);

    /**
     * The world-boss damage per extra member (default 0.25, issue #66).
     *
     * <p>DragonMine Z's shipped value: each player beyond the first
     * adds a quarter to the boss's melee and ki damage, as a
     * {@code MULTIPLY_TOTAL} modifier. Negative values are not
     * corrected, so an unset knob leaves the source file's number
     * alone.</p>
     */
    public static final ForgeConfigSpec.ConfigValue<Double> WORLD_BOSS_DAMAGE_PER_EXTRA_MEMBER =
            SERVER.comment("Issue #66: world-boss melee and ki damage "
                            + "added per extra party member "
                            + "(MULTIPLY_TOTAL; 0.25 = a duo boss at "
                            + "1.25x). DragonMine Z's shipped value. "
                            + "negative = do not correct.")
                    .define(WORLD_BOSS_DAMAGE_PER_EXTRA_MEMBER_KEY, 0.25D);

    /** The enemy health knob (default 1.0 = as-derived, issue #8 / W1). */
    public static final ForgeConfigSpec.ConfigValue<Double> ENEMY_TANKY_MULTIPLIER =
            SERVER.comment("How tanky enemies are (issue #8 / W1): "
                            + "multiplies the derived health of every "
                            + "enemy surface - entities.json, quest "
                            + "objectives and the LORE boss base (before "
                            + "rarity). 1.0 = as-derived (the exact "
                            + "0.5 x PL canon value). Applied at write "
                            + "time only, so BP = PL holds on every "
                            + "derived value before the knob, and the "
                            + "natural-spawn curve is never double-"
                            + "applied.")
                    .defineInRange(ENEMY_TANKY_MULTIPLIER_KEY, 1.0D, 0.1D,
                            100.0D);

    /** The enemy damage knob (default 1.0 = as-derived, issue #8 / W1). */
    public static final ForgeConfigSpec.ConfigValue<Double> ENEMY_DAMAGE_MULTIPLIER =
            SERVER.comment("How damaging enemies are (issue #8 / W1): "
                            + "multiplies the derived melee and ki damage "
                            + "of every enemy surface (same composition "
                            + "and off-state as enemyTankyMultiplier).")
                    .defineInRange(ENEMY_DAMAGE_MULTIPLIER_KEY, 1.0D, 0.1D,
                            100.0D);

    /** Whether the SSJ5 entry is scrubbed from the AF group (default on, issue #32). */
    public static final ForgeConfigSpec.ConfigValue<Boolean> PATCH_SSJ5_SCRUB =
            SERVER.comment("Issue #32: remove DMZ Sparking's ssj5 entry from "
                            + "the AF group file (the group file itself "
                            + "stays - dmzsparking's installer recreates "
                            + "absent files, but leaves a present file "
                            + "alone). false = SSJ5 ships as dmzsparking "
                            + "shipped it.")
                    .define(PATCH_SSJ5_SCRUB_KEY, true);

    /** SSJ4 [GT]'s unlock quest token (default gt_saga:28). */
    public static final ForgeConfigSpec.ConfigValue<String> SSJ4_GT_QUEST =
            SERVER.comment("Owner directive: the moment SSJ4 [GT] "
                            + "unlocks - its quest gate replaces the "
                            + "superforms-skill and mastery moment (the "
                            + "previous-form requisite stays). Empty = "
                            + "leave the stock gates. The parity curve "
                            + "anchors the form (and its drain) at this "
                            + "quest's era.")
                    .define(SSJ4_GT_QUEST_KEY, "gt_saga:28");

    /** SSJ4 [D]'s unlock quest token (default daima_saga:17). */
    public static final ForgeConfigSpec.ConfigValue<String>
            SSJ4_DAIMA_QUEST =
            SERVER.comment("Owner directive: the moment SSJ4 [D] "
                            + "unlocks - its quest gate replaces the "
                            + "superforms-skill and mastery moment (the "
                            + "previous-form requisite stays). Empty = "
                            + "leave the stock gates.")
                    .define(SSJ4_DAIMA_QUEST_KEY, "daima_saga:17");

    /** Whether SSJ4 Full Power is merged into SSJ4 (default on). */
    public static final ForgeConfigSpec.ConfigValue<Boolean>
            PATCH_SSJ4_FP_MERGE =
            SERVER.comment("Owner ruling (option 2): delete the SSJ4 "
                            + "Full Power entry - its step folds into "
                            + "SSJ4. The Limit Breaker's form requisite "
                            + "re-points at both SSJ4 forms, the trial's "
                            + "mastery and stance reads follow through a "
                            + "mixin, and fpLevel()'s built-in fallback "
                            + "keeps the skill gate at 9. Off = Full "
                            + "Power ships as stock.")
                    .define(PATCH_SSJ4_FP_MERGE_KEY, true);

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

    /** The party anchor mode right now (live read, default NEAREST). */
    public static String scalePartyMode() {
        return SCALE_PARTY_MODE.get();
    }

    /** The per-extra-member full-stat bonus right now (live read, default 0.10). */
    public static double partyBonusStatPerExtraPlayer() {
        return PARTY_BONUS_STAT.get();
    }

    /** The party bonus ceiling right now (live read, default 2.5). */
    public static double maxPartyBonusMultiplier() {
        return MAX_PARTY_BONUS.get();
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

    /** The weapon share table right now (parsed from 'item_id=percent', issue #23). */
    public static java.util.Map<String, java.lang.Double> weaponPercents() {
        java.util.Map<String, java.lang.Double> table = new java.util.HashMap<>();
        for (String entry : WEAPON_PERCENTS.get()) {
            int split = entry.indexOf('=');
            if (split > 0) {
                try {
                    table.put(entry.substring(0, split),
                            Double.valueOf(entry.substring(split + 1)));
                } catch (NumberFormatException ignored) {
                    // The list validator keeps bad entries out; skip defensively.
                }
            }
        }
        return table;
    }

    /** Whether the weapon/enchant share replaces the flat addend (default on, issue #23). */
    public static boolean scaleWeaponDamage() {
        return SCALE_WEAPON_DAMAGE.get();
    }

    /** K, the enchant flat as percent points times K (default 2.0, issue #20). */
    public static double enchantFlatDamageScale() {
        return ENCHANT_FLAT_DAMAGE_SCALE.get();
    }

    /** Whether attack speed scales with battle power (default on, issue #23). */
    public static boolean scaleAttackSpeed() {
        return SCALE_ATTACK_SPEED.get();
    }

    /** The attack-speed curve's BP baseline (default 1000, issue #23). */
    public static double attackSpeedBaseline() {
        return ATTACK_SPEED_BASELINE.get();
    }

    /** The attack-speed curve's step (default 0.5, issue #23). */
    public static double attackSpeedStep() {
        return ATTACK_SPEED_STEP.get();
    }

    /** The attack-speed multiplier ceiling (default 2.0, issue #23). */
    public static double attackSpeedCeiling() {
        return ATTACK_SPEED_CEILING.get();
    }

    /** Whether armor contributes as % mitigation instead of defense points (default on, issue #23). */
    public static boolean scaleArmorMitigation() {
        return SCALE_ARMOR_MITIGATION.get();
    }

    /** The armor share table right now (parsed from 'material:slot=percent', issue #23). */
    public static java.util.Map<String, java.lang.Double> armorPercents() {
        java.util.Map<String, java.lang.Double> table = new java.util.HashMap<>();
        for (String entry : ARMOR_PERCENTS.get()) {
            int split = entry.indexOf('=');
            if (split > 0) {
                try {
                    table.put(entry.substring(0, split),
                            Double.valueOf(entry.substring(split + 1)));
                } catch (NumberFormatException ignored) {
                    // The list validator keeps bad entries out; skip defensively.
                }
            }
        }
        return table;
    }

    /** Whether the calibrated form drains are written (default on, issue #28). */
    public static boolean patchFormEconomy() {
        return PATCH_FORM_ECONOMY.get();
    }

    /** The form-hold target in seconds (default 120, issue #28). */
    public static double formHoldSeconds() {
        return FORM_HOLD_SECONDS.get();
    }

    /** The passive HP/Ki/Stamina fill floor in seconds (default 300, issue #28). */
    public static double regenFillSeconds() {
        return REGEN_FILL_SECONDS.get();
    }

    /** The passive poise fill floor in seconds (default 60, issue #28). */
    public static double poiseRegenFillSeconds() {
        return POISE_REGEN_FILL_SECONDS.get();
    }

    /** Whether the canon form multipliers are written right now (default on, issue #53). */
    public static boolean patchFormMultipliers() {
        return PATCH_FORM_MULTIPLIERS.get();
    }

    /** The maxMastery written to every form right now (default 1000, <= 0 = stock, issue #53). */
    public static int formMaxMastery() {
        return FORM_MAX_MASTERY.get();
    }

    /** The start percent of the canon target right now (default 50, issue #53). */
    public static int formStartPercent() {
        return FORM_START_PERCENT.get();
    }

    /** The parsed per-form start overrides right now (group.formId -> percent, issue #53). */
    public static java.util.Map<String, Integer> formStartOverrides() {
        java.util.Map<String, Integer> table = new java.util.HashMap<>();
        for (String entry : FORM_START_OVERRIDES.get()) {
            int split = entry.indexOf('=');
            if (split <= 0) {
                continue;
            }
            try {
                table.put(entry.substring(0, split),
                        Integer.valueOf(entry.substring(split + 1)));
            } catch (NumberFormatException malformed) {
                DragonMineZLore.LOGGER.warn("formStartOverrides: '{}' is not "
                        + "group.formId=percent - skipped", entry);
            }
        }
        return table;
    }

    /** The band deviation guard right now (default 15, <= 0 = skip, issue #53). */
    public static int formMaxDeviationPercent() {
        return FORM_MAX_DEVIATION_PERCENT.get();
    }

    /** The ladder compression ratio right now (default 1.0 = lore, issue #53). */
    public static double formCompression() {
        return FORM_COMPRESSION.get();
    }

    /** The next-form unlock gate as a percent of the arc right now (default 25, 0 = stock, issue #53). */
    public static int formUnlockMastery() {
        return FORM_UNLOCK_MASTERY.get();
    }

    /** The stacking gate as a percent of the arc right now (default 10, 0 = stock, issue #53). */
    public static int formStackMastery() {
        return FORM_STACK_MASTERY.get();
    }

    /** The mastery inheritance rate in percent right now (default 25, issue #53). */
    public static int formInheritMasteryPercent() {
        return FORM_INHERIT_MASTERY_PERCENT.get();
    }

    /** Whether derived mob stats are written right now (default on, issue #8 / W1). */
    public static boolean patchMobStats() {
        return PATCH_MOB_STATS.get();
    }

    /** Whether world bosses hold their derived row right now (default on, issue #66). */
    public static boolean worldBossLoreStats() {
        return WORLD_BOSS_LORE_STATS.get();
    }

    /** Whether the world-boss party scaling is corrected right now (default on, issue #66). */
    public static boolean patchWorldBossParty() {
        return PATCH_WORLD_BOSS_PARTY.get();
    }

    /** The world-boss health per extra member right now (default 0.5, issue #66). */
    public static double worldBossHealthPerExtraMember() {
        return WORLD_BOSS_HEALTH_PER_EXTRA_MEMBER.get();
    }

    /** The world-boss damage per extra member right now (default 0.25, issue #66). */
    public static double worldBossDamagePerExtraMember() {
        return WORLD_BOSS_DAMAGE_PER_EXTRA_MEMBER.get();
    }

    /** The enemy health knob right now (default 1.0 = as-derived, issue #8 / W1). */
    public static double enemyTankyMultiplier() {
        return ENEMY_TANKY_MULTIPLIER.get();
    }

    /** The enemy damage knob right now (default 1.0 = as-derived, issue #8 / W1). */
    public static double enemyDamageMultiplier() {
        return ENEMY_DAMAGE_MULTIPLIER.get();
    }

    /** Whether DMZ Sparking's SSJ5 entry is scrubbed (default on, issue #32). */
    public static boolean patchSsj5Scrub() {
        return PATCH_SSJ5_SCRUB.get();
    }

    /** SSJ4 [GT]'s unlock quest token (empty = stock gates). */
    public static String ssj4GtQuest() {
        return SSJ4_GT_QUEST.get();
    }

    /** SSJ4 [D]'s unlock quest token (empty = stock gates). */
    public static String ssj4DaimaQuest() {
        return SSJ4_DAIMA_QUEST.get();
    }

    /** Whether SSJ4 Full Power is merged into SSJ4 (default on). */
    public static boolean patchSsj4FpMerge() {
        return PATCH_SSJ4_FP_MERGE.get();
    }

    /**
     * The approved armor ladder (issue #23): per-piece percent points by
     * {@code ArmorMaterial.getName():slot}, composed across pieces as
     * {@code 1 - P(1 - p)} - full netherite ~20.3% composed, the DMZ KIKONO
     * sets ~27.0%.
     *
     * @return the default 'material:slot=percent' entries
     */
    private static java.util.List<String> armorPercentDefaults() {
        return java.util.List.of(
                "leather:head=1.2", "leather:chest=3.2",
                "leather:legs=2.4", "leather:feet=1.2",
                "chainmail:head=1.8", "chainmail:chest=4.8",
                "chainmail:legs=3.6", "chainmail:feet=1.8",
                "iron:head=2.25", "iron:chest=6.0",
                "iron:legs=4.5", "iron:feet=2.25",
                "gold:head=1.5", "gold:chest=4.0",
                "gold:legs=3.0", "gold:feet=1.5",
                "turtle:head=3.0",
                "diamond:head=3.0", "diamond:chest=8.0",
                "diamond:legs=6.0", "diamond:feet=3.0",
                "netherite:head=3.3", "netherite:chest=8.8",
                "netherite:legs=6.6", "netherite:feet=3.3",
                "kikono:head=4.5", "kikono:chest=12.0",
                "kikono:legs=9.0", "kikono:feet=4.5");
    }

    /**
     * The approved value table (issue #23): rebalanced base damage as percent
     * of the all-100 melee anchor (71), sqrt-compressed ladder. The five
     * Farmer's Delight knife entries are proportional estimates (their item
     * damages were not extracted) and flagged for confirmation at
     * implementation.
     *
     * @return the default 'item_id=percent' entries
     */
    private static java.util.List<String> weaponPercentDefaults() {
        return java.util.List.of(
                "minecraft:wooden_sword=5.63",
                "minecraft:stone_sword=7.04",
                "minecraft:golden_sword=5.63",
                "minecraft:iron_sword=8.45",
                "minecraft:diamond_sword=9.86",
                "minecraft:netherite_sword=11.27",
                "minecraft:wooden_axe=9.86",
                "minecraft:stone_axe=12.68",
                "minecraft:golden_axe=9.86",
                "minecraft:iron_axe=12.68",
                "minecraft:diamond_axe=12.68",
                "minecraft:netherite_axe=14.08",
                "minecraft:trident=12.68",
                "farmersdelight:flint_knife=2.8",
                "farmersdelight:iron_knife=3.2",
                "farmersdelight:golden_knife=3.5",
                "farmersdelight:diamond_knife=3.9",
                "farmersdelight:netherite_knife=4.2",
                "dragonminez:yajirobe_katana=15.42",
                "dragonminez:gete_axe=15.42",
                "dragonminez:power_pole=35.63",
                "dragonminez:brave_sword=38.58",
                "dragonminez:tamagami_sword=67.55",
                "dragonminez:dimensional_sword=70.42",
                "dragonminez:tamagami_trident=71.82",
                "dragonminez:z_sword=77.14",
                "dragonminez:tamagami_hammer=77.14");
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
