package org.bitwisemadness.dragonminezlore.scaling;

//? if forge {
import com.dragonminez.common.init.EntityAttributes;
import com.dragonminez.common.quest.PartyManager;
import com.dragonminez.common.stats.StatsCapability;
import com.dragonminez.common.stats.StatsData;
import com.dragonminez.common.stats.StatsProvider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import org.bitwisemadness.dragonminezlore.DragonMineZLore;
import org.bitwisemadness.dragonminezlore.config.ServerConfig;

/**
 * The spawn scaler (issue #8 / W2, extended by issue #36): DMZ and DMZ
 * Sparking mobs that spawn naturally - and DMZ Sparking's openworld zone
 * foes - scale with the nearest player's DMZ stats, up to the configured
 * ceiling - the log curve from {@link ScaleCurve}, reading battle power
 * (default) or DMZ level through the same capability the pack's own
 * vanilla scaler uses.
 *
 * <p><strong>One law for every adopted mob</strong> (issue #36): the
 * result is always {@link #scaled} - the mob's original stat times the
 * curve, hard-capped at {@code scaleStatCap} times that original. The
 * anchor reads the player's battle power, and DMZ's
 * {@code getBattlePowerExact} composes the active form's multipliers,
 * stack forms and the power-release term into that number - so forms,
 * techniques and release <em>do</em> move what a mob scales against
 * (issue #53 corrected this javadoc, which once claimed the opposite:
 * the bytecode shows the multiplier chain in the anchor). The log curve
 * and the {@code scaleCeiling}/{@code scaleFloor} clamps absorb the
 * jump; the #53 re-calibration pass (step 2 of its ordering) verifies
 * the curve against representative transformed players.</p>
 *
 * <p>Two phases keep the ordering honest. {@code FinalizeSpawn} runs while
 * the spawn machinery still knows the {@link MobSpawnType}: only
 * {@code NATURAL} and {@code STRUCTURE} spawns (never eggs, spawners,
 * commands or events - STRUCTURE carries the raid/structure crews the
 * owner reported unscaled, issue #8) of the configured namespaces
 * (vanilla, DMZ and Sparking by default - the absorbed
 * {@code dmz_apothic_vanilla_scaling} coverage), never blacklisted,
 * never a monster already scaled, get a pending marker. The marker is
 * consumed only when the pass completes: a spawn that joins before any
 * player is within scan range keeps it and retries on the next join
 * (chunk reload), so chunk-generation spawns scale as a player
 * approaches instead of never.
 * {@code EntityJoinLevelEvent} then applies at {@link EventPriority#LOWEST}
 * - after DragonMine Z's own stat applier (default priority) and
 * apothicdmz's HIGHEST boss pass have laid down their base stats - so the
 * multiplier lands on top of the effective values. <strong>Admission has
 * three tickets</strong> (issues #15 and #36): the natural-spawn marker,
 * Apotheosis's {@code apoth.boss} flag - bosses are built by
 * {@code createBoss} and added directly, so they never fire
 * {@code FinalizeSpawn} at all - and, for DMZ Sparking's openworld zone
 * foes, their own {@code dmzsparking_openworld_foe} tag. Quest fighters
 * carry {@code dmz_quest_*} NBT and are never scaled (their difficulty
 * tiers scale them - owner ruling), and a {@code lore_scaled} flag makes
 * the application once-per-entity even across dimension rejoins.</p>
 *
 * <p>Zone foes need the deferral: DMZ Sparking applies their parity
 * budget ({@code Budget.matched} -&gt; {@code SparringStats.apply})
 * <em>after</em> this event returns, so their originals are stashed at
 * join and the law runs on their first tick ({@link #onLivingTick}),
 * overwriting the budget - their AI tier, Lv label and group behaviour
 * stay theirs. The {@code Lv} label follows {@code scaleMobLabel}:
 * {@code ALWAYS} labels every adopted mob, {@code NEVER} strips the zone
 * foes' labels at join, {@code OPENWORLD} (default) leaves DMZ Sparking's
 * labels alone.</p>
 */
@Mod.EventBusSubscriber(modid = DragonMineZLore.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class NaturalSpawnScaler {

    /** Marks a natural spawn as awaiting its scaling pass. */
    static final String PENDING_KEY = "lore_scale_pending";

    /** Marks an entity as scaled - set once, honoured forever. */
    static final String SCALED_KEY = "lore_scaled";

    /**
     * Apotheosis's own boss flag, written by {@code ApothBoss.initBoss}.
     * Read, never written: bosses are built by {@code createBoss} and added
     * directly, so they never fire {@code FinalizeSpawn} and carry no
     * natural-spawn marker of their own - this flag is their admission
     * ticket (issue #15).
     */
    static final String APOTH_BOSS_KEY = "apoth.boss";

    /**
     * DMZ Sparking's openworld zone-foe tag, written by {@code Foes.add}.
     * Read, never written - the third admission ticket (issue #36).
     */
    static final String ZONE_FOE_KEY = "dmzsparking_openworld_foe";

    /**
     * Marks a zone foe whose originals are stashed and whose first tick
     * still owes the law (issue #36) - their budget lands after join.
     */
    static final String ZONE_PENDING_KEY = "lore_zone_pending";

    /** The zone foe's original stats, stashed at join (issue #36). */
    static final String ORIGINAL_HEALTH_KEY = "lore_original_health";

    /** @see #ORIGINAL_HEALTH_KEY */
    static final String ORIGINAL_ATTACK_KEY = "lore_original_attack";

    /** @see #ORIGINAL_HEALTH_KEY */
    static final String ORIGINAL_KI_KEY = "lore_original_ki";

    /** The Lv-label modes of {@code scaleMobLabel} (issue #36). */
    private static final String LABEL_ALWAYS = "ALWAYS";

    /** @see #LABEL_ALWAYS */
    private static final String LABEL_NEVER = "NEVER";

    private NaturalSpawnScaler() {
    }

    /**
     * The anchor: the raw stat value the curve reads, the DMZ level the
     * Lv label shows (issue #36), and the in-range party size the co-op
     * bonus counts (issue #8 - the label always follows the closest
     * player, whatever the mode resolves the value to).
     *
     * @param value      the anchor value (battle power or DMZ level)
     * @param level      the closest player's DMZ level
     * @param partySize  the in-range party members feeding the anchor
     */
    private record Anchor(double value, int level, int partySize) {
    }

    /**
     * Phase 1: remember that this mob spawned as world content, before
     * any other mod's join-time stat work can blur the spawn context
     * away. NATURAL covers biome spawns; STRUCTURE covers raid and
     * structure crews (owner report, issue #8: bandits, RR soldiers and
     * robots spawn as {@code MobSpawnType.STRUCTURE} through
     * {@code RaidSiteManager} and were never marked).
     *
     * @param event the finalize-spawn event with its spawn type
     */
    @SubscribeEvent
    public static void onFinalizeSpawn(MobSpawnEvent.FinalizeSpawn event) {
        if (!ServerConfig.scaleNaturalSpawns()
                || !carriesTheNaturalTicket(event.getSpawnType())) {
            return;
        }
        Mob mob = event.getEntity();
        if (!(mob instanceof Monster)) {
            return;
        }
        if (inScope(ForgeRegistries.ENTITY_TYPES.getKey(mob.getType()))) {
            mob.getPersistentData().putBoolean(PENDING_KEY, true);
        }
    }

    /**
     * The spawn types that carry the world-content ticket: the world
     * spawned this mob, never the player - eggs, spawners, commands and
     * events stay out (owner ruling, issue #15).
     *
     * @param spawnType the finalize-spawn type
     * @return whether phase 1 may mark the mob
     */
    static boolean carriesTheNaturalTicket(MobSpawnType spawnType) {
        return spawnType == MobSpawnType.NATURAL
                || spawnType == MobSpawnType.STRUCTURE;
    }

    /**
     * Whether a joining mob may be scaled: never twice, never a quest
     * fighter (their difficulty tiers scale them - owner ruling), and
     * admitted by either ticket - the natural-spawn marker from phase 1,
     * or Apotheosis's boss flag (bosses bypass {@code FinalizeSpawn}
     * entirely, so they never carry the marker). Pure so the unit suite
     * pins the matrix.
     *
     * @param scaled         the once-per-entity flag is already set
     * @param naturalMarker  phase 1 marked this spawn as natural
     * @param apothBoss      Apotheosis created this entity as a boss
     * @param questFighter   carries {@code dmz_quest_*} NBT
     * @return whether the scaling pass may proceed
     */
    static boolean admits(boolean scaled, boolean naturalMarker,
            boolean apothBoss, boolean questFighter) {
        if (scaled || questFighter) {
            return false;
        }
        return naturalMarker || apothBoss;
    }

    /**
     * The zone-foe ticket (issue #36): DMZ Sparking's openworld tag, never
     * twice, and never over a quest fighter - their fixed values keep
     * standing (the owner ruling carries over). Pure for the unit suite.
     *
     * @param scaled       the once-per-entity flag is already set
     * @param zoneFoe      carries DMZ Sparking's {@code dmzsparking_openworld_foe} tag
     * @param questFighter carries {@code dmz_quest_*} NBT
     * @return whether the deferred zone-foe pass may queue this mob
     */
    static boolean admitsZone(boolean scaled, boolean zoneFoe,
            boolean questFighter) {
        if (scaled || questFighter) {
            return false;
        }
        return zoneFoe;
    }

    /**
     * The one law (owner rulings, issue #36): scale from the mob's own
     * original stat and never past {@code cap} times that original -
     * whatever the curve asks for.
     *
     * @param original   the mob's stat before this scaling
     * @param multiplier the curve's multiplier for the anchor
     * @param cap        the hard ceiling as a multiple of the original
     * @return the stat to write
     */
    static double scaled(double original, double multiplier, double cap) {
        return original * Math.min(multiplier, cap);
    }

    /**
     * Phase 2: route the join to the admitted pass - the deferred zone
     * ticket first (issue #36), then the natural-spawn and boss
     * application on top of whatever base stats DragonMine Z (and, for
     * bosses, apothicdmz's HIGHEST-priority pass) has already laid down.
     *
     * @param event the join event, at lowest priority
     */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onJoinLevel(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()
                || !(event.getEntity() instanceof Mob mob)) {
            return;
        }
        var data = mob.getPersistentData();
        boolean questFighter = data.contains("dmz_quest_key")
                || data.contains("dmz_quest_hp");
        ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());
        if (queueZoneFoe(mob, data, id, questFighter)) {
            return;
        }
        scaleNatural(mob, data, id, event.getLevel(), questFighter);
    }

    /**
     * The natural-spawn and boss pass: admit through
     * {@link #admits(boolean, boolean, boolean, boolean)}, then apply the
     * law at join - the join-time base is this mob's original, DMZ's stat
     * pass having just laid it down.
     *
     * @param mob          the joining mob
     * @param data         its persistent data
     * @param id           its entity id, for scope and the log line
     * @param level        the level it joins
     * @param questFighter whether it carries {@code dmz_quest_*} NBT
     */
    private static void scaleNatural(Mob mob, CompoundTag data,
            ResourceLocation id, Level level, boolean questFighter) {
        if (!admits(data.getBoolean(SCALED_KEY), data.getBoolean(PENDING_KEY),
                data.getBoolean(APOTH_BOSS_KEY), questFighter)) {
            return;
        }
        // The boss path never ran phase 1, so the namespace and blacklist
        // gates are re-checked here for both tickets.
        if (!inScope(id)) {
            data.remove(PENDING_KEY);
            return;
        }
        Anchor anchor = anchor(level, mob);
        if (anchor == null || anchor.value() <= 0.0D) {
            // Keep the marker: a chunk-gen spawn can join before any
            // player is in range (issue #8) - the next join retries.
            return;
        }
        data.remove(PENDING_KEY);
        double multiplier = ScaleCurve.multiplier(anchor.value(),
                ServerConfig.scaleBaseline(), ServerConfig.scaleStep(),
                ServerConfig.scaleFloor(), ServerConfig.scaleCeiling())
                * partyBonus(anchor.partySize(),
                        ServerConfig.partyBonusStatPerExtraPlayer(),
                        ServerConfig.maxPartyBonusMultiplier());
        if (multiplier == 1.0D) {
            data.putBoolean(SCALED_KEY, true);
            label(mob, anchor);
            return;
        }
        apply(mob, multiplier);
        data.putBoolean(SCALED_KEY, true);
        label(mob, anchor);
        DragonMineZLore.LOGGER.debug("Scaled {} to x{} on {}", id,
                multiplier, anchor.value());
    }

    /**
     * The deferred zone-foe pass (issue #36): DMZ Sparking's budget has
     * overwritten the join-time stats by now, so the law runs from the
     * stashed originals and takes the mob over - budget, replaced; AI
     * tier, Lv label and group behaviour, untouched.
     *
     * @param event the living tick, server side only
     */
    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof Mob mob)
                || mob.level().isClientSide()) {
            return;
        }
        CompoundTag data = mob.getPersistentData();
        if (!data.getBoolean(ZONE_PENDING_KEY)) {
            return;
        }
        data.remove(ZONE_PENDING_KEY);
        if (data.getBoolean(SCALED_KEY)) {
            return;
        }
        Anchor anchor = anchor(mob.level(), mob);
        double multiplier = anchor == null || anchor.value() <= 0.0D
                ? 1.0D
                : ScaleCurve.multiplier(anchor.value(),
                        ServerConfig.scaleBaseline(), ServerConfig.scaleStep(),
                        ServerConfig.scaleFloor(), ServerConfig.scaleCeiling())
                        * partyBonus(anchor.partySize(),
                                ServerConfig.partyBonusStatPerExtraPlayer(),
                                ServerConfig.maxPartyBonusMultiplier());
        double cap = ServerConfig.scaleStatCap();
        boolean health = applyStashed(mob, data, ORIGINAL_HEALTH_KEY,
                Attributes.MAX_HEALTH, multiplier, cap);
        applyStashed(mob, data, ORIGINAL_ATTACK_KEY,
                Attributes.ATTACK_DAMAGE, multiplier, cap);
        Attribute ki = EntityAttributes.KI_BLAST_DAMAGE.get();
        if (ki != null) {
            applyStashed(mob, data, ORIGINAL_KI_KEY, ki, multiplier, cap);
        }
        if (health) {
            mob.setHealth(mob.getMaxHealth());
        }
        data.putBoolean(SCALED_KEY, true);
        label(mob, anchor);
        DragonMineZLore.LOGGER.debug("Took over openworld foe {} at x{}",
                ForgeRegistries.ENTITY_TYPES.getKey(mob.getType()), multiplier);
    }

    /**
     * Queues a zone foe at join (issue #36): when the ticket, the master
     * switch and the scope admit it, strip the label when the knob says
     * never, stash the originals and set the first-tick marker - their
     * parity budget, applied right after this event, is overwritten then.
     *
     * @param mob          the joining mob
     * @param data         its persistent data
     * @param id           its entity id, for scope and the log line
     * @param questFighter whether it carries {@code dmz_quest_*} NBT
     * @return true when the mob was queued for the first-tick pass
     */
    private static boolean queueZoneFoe(Mob mob, CompoundTag data,
            ResourceLocation id, boolean questFighter) {
        if (!admitsZone(data.getBoolean(SCALED_KEY),
                data.getBoolean(ZONE_FOE_KEY), questFighter)
                || !ServerConfig.scaleNaturalSpawns() || !inScope(id)) {
            return false;
        }
        if (LABEL_NEVER.equals(ServerConfig.scaleMobLabel())) {
            mob.setCustomName(null);
            mob.setCustomNameVisible(false);
        }
        double originalHealth = baseOf(mob, Attributes.MAX_HEALTH);
        double originalAttack = baseOf(mob, Attributes.ATTACK_DAMAGE);
        double originalKi = baseOf(mob,
                EntityAttributes.KI_BLAST_DAMAGE.get());
        if (!Double.isNaN(originalHealth)) {
            data.putDouble(ORIGINAL_HEALTH_KEY, originalHealth);
        }
        if (!Double.isNaN(originalAttack)) {
            data.putDouble(ORIGINAL_ATTACK_KEY, originalAttack);
        }
        if (!Double.isNaN(originalKi)) {
            data.putDouble(ORIGINAL_KI_KEY, originalKi);
        }
        data.putBoolean(ZONE_PENDING_KEY, true);
        DragonMineZLore.LOGGER.debug(
                "Queued openworld foe {} for the first-tick pass", id);
        return true;
    }

    /**
     * The nearest loaded player's anchor stat inside the scan range, with
     * the level the Lv label shows. Null when nobody qualifies (the mob
     * then stays stock).
     *
     * @param level the level the mob is in
     * @param mob   the mob being scaled
     * @return the anchor, or null when there is none
     */
    private static Anchor anchor(Level level, Mob mob) {
        double range = ServerConfig.scaleScanRange();
        AABB box = mob.getBoundingBox().inflate(range);
        ServerPlayer nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class,
                box, player -> true)) {
            double distance = player.distanceToSqr(mob);
            if (distance < nearestDistance) {
                nearestDistance = distance;
                nearest = player;
            }
        }
        if (nearest == null) {
            return null;
        }
        StatsData nearestStats = loadedStats(nearest);
        if (nearestStats == null) {
            return null;
        }
        double nearestValue = anchorValue(nearestStats);
        java.util.List<Double> party = partyValues(mob, nearest, nearestValue,
                range);
        double value = modeValue(ServerConfig.scalePartyMode(), nearestValue,
                party);
        return new Anchor(value, (int) nearestStats.getLevel(), party.size());
    }

    /**
     * The closest player's loaded stats, or null when DMZ has none yet.
     *
     * @param player the player to read
     * @return their loaded stats, or null
     */
    private static StatsData loadedStats(ServerPlayer player) {
        StatsData stats = StatsProvider
                .get(StatsCapability.INSTANCE, player).resolve().orElse(null);
        return stats != null && stats.isDataLoaded() ? stats : null;
    }

    /**
     * The anchor value off one player's stats - the configured stat
     * (battle power by default, or DMZ level).
     *
     * @param stats the player's loaded stats
     * @return the raw anchor value
     */
    private static double anchorValue(StatsData stats) {
        return "DMZ_LEVEL".equals(ServerConfig.scaleAnchor())
                ? stats.getLevel() : stats.getBattlePower();
    }

    /**
     * The nearest player's online party inside the scan range (issue #8):
     * {@code PartyManager.getAllPartyMembers} - self-only when solo - with
     * offline or out-of-range members dropped. The nearest player goes in
     * first, so the set is never empty.
     *
     * @param mob          the mob being scaled
     * @param nearest      the closest in-range player
     * @param nearestValue their anchor value
     * @param range        the scan range in blocks
     * @return the party's anchor values, nearest first
     */
    private static java.util.List<Double> partyValues(Mob mob,
            ServerPlayer nearest, double nearestValue, double range) {
        java.util.List<Double> values = new java.util.ArrayList<>();
        values.add(nearestValue);
        double rangeSq = range * range;
        for (ServerPlayer member : PartyManager
                .getAllPartyMembers(nearest)) {
            if (member == nearest || member.distanceToSqr(mob) > rangeSq) {
                continue;
            }
            StatsData memberStats = loadedStats(member);
            if (memberStats != null) {
                values.add(anchorValue(memberStats));
            }
        }
        return values;
    }

    /**
     * The mode-resolved anchor (owner ruling, issue #8): NEAREST keeps
     * the closest player, AVERAGE/STRONGEST read the party set, and the
     * hybrids blend 50/50 with the closest player. Every mode degrades
     * to the nearest player when the party is just that player.
     *
     * @param mode    the scalePartyMode value
     * @param nearest the closest in-range player's anchor
     * @param party   the party set's anchors (never empty)
     * @return the anchor the curve reads
     */
    static double modeValue(String mode, double nearest,
            java.util.List<Double> party) {
        double mean = 0.0D;
        double max = Double.NEGATIVE_INFINITY;
        for (double value : party) {
            mean += value;
            max = Math.max(max, value);
        }
        mean = party.isEmpty() ? nearest : mean / party.size();
        max = party.isEmpty() ? nearest : max;
        return switch (mode) {
            case "AVERAGE" -> mean;
            case "STRONGEST" -> max;
            case "NEAREST_AVERAGE" -> (nearest + mean) / 2.0D;
            case "NEAREST_STRONGEST" -> (nearest + max) / 2.0D;
            default -> nearest;
        };
    }

    /**
     * The co-op bonus multiplier (owner ruling, issue #8): +10% full
     * stats per extra party member beyond the first, composed on top of
     * the curve and capped - solo play is exactly x1.
     *
     * @param partySize the in-range party size
     * @param perExtra  the per-member bonus (0 = off)
     * @param cap       the combined ceiling
     * @return the multiplier to compose with the curve
     */
    static double partyBonus(int partySize, double perExtra, double cap) {
        if (perExtra <= 0.0D || partySize <= 1) {
            return 1.0D;
        }
        return Math.min(1.0D + perExtra * (partySize - 1), cap);
    }

    /**
     * The Lv label (owner ruling, issue #36): {@code ALWAYS} labels every
     * adopted mob the scaler has an anchor for, in DMZ Sparking's own
     * "Lv &lt;level&gt; &lt;name&gt;" shape - literal on our side, so a
     * client without this mod still reads it.
     *
     * @param mob    the adopted mob
     * @param anchor the anchor supplying the level, or null for no label
     */
    private static void label(Mob mob, Anchor anchor) {
        if (anchor == null || !LABEL_ALWAYS.equals(ServerConfig.scaleMobLabel())
                || mob.getCustomName() != null) {
            return;
        }
        mob.setCustomName(Component.literal("Lv " + anchor.level() + " ")
                .append(mob.getType().getDescription()));
        mob.setCustomNameVisible(true);
    }

    /**
     * Whether this entity is in the scaling scope: a configured namespace
     * and not blacklisted.
     *
     * @param id the entity type id, or null
     * @return true when the scaler may touch this type
     */
    private static boolean inScope(ResourceLocation id) {
        return id != null
                && ServerConfig.scaleNamespaces().contains(id.getNamespace())
                && !ServerConfig.scaleBlacklist().contains(id.toString());
    }

    /**
     * The join-time application for natural spawns and bosses: the law on
     * the join-time base - which is this mob's original, DMZ's stat pass
     * having just laid it down - then heal to the new maximum.
     *
     * @param entity     the mob to scale
     * @param multiplier the curve's result
     */
    private static void apply(LivingEntity entity, double multiplier) {
        double cap = ServerConfig.scaleStatCap();
        scaleBase(entity, Attributes.MAX_HEALTH, multiplier, cap);
        scaleBase(entity, Attributes.ATTACK_DAMAGE, multiplier, cap);
        Attribute ki = EntityAttributes.KI_BLAST_DAMAGE.get();
        if (ki != null) {
            scaleBase(entity, ki, multiplier, cap);
        }
        entity.setHealth(entity.getMaxHealth());
    }

    private static void scaleBase(LivingEntity entity, Attribute attribute,
            double multiplier, double cap) {
        AttributeInstance instance = entity.getAttribute(attribute);
        if (instance != null) {
            instance.setBaseValue(
                    scaled(instance.getBaseValue(), multiplier, cap));
        }
    }

    private static double baseOf(LivingEntity entity, Attribute attribute) {
        AttributeInstance instance = entity.getAttribute(attribute);
        return instance == null ? Double.NaN : instance.getBaseValue();
    }

    /**
     * Writes one stashed original through the law and drops the stash -
     * the deferred half of the zone-foe pass (issue #36).
     *
     * @param mob        the zone foe
     * @param data       its persistent data
     * @param key        the stash key
     * @param attribute  the attribute to write
     * @param multiplier the curve's result for the fresh anchor
     * @param cap        the hard ceiling as a multiple of the original
     * @return true when the stash held this attribute
     */
    private static boolean applyStashed(Mob mob, CompoundTag data, String key,
            Attribute attribute, double multiplier, double cap) {
        if (!data.contains(key)) {
            return false;
        }
        AttributeInstance instance = mob.getAttribute(attribute);
        if (instance == null) {
            return false;
        }
        instance.setBaseValue(scaled(data.getDouble(key), multiplier, cap));
        data.remove(key);
        return true;
    }
}
//?}
