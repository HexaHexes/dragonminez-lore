package org.bitwisemadness.dragonminezlore.scaling;

//? if forge {
import com.dragonminez.common.init.EntityAttributes;
import com.dragonminez.common.stats.StatsCapability;
import com.dragonminez.common.stats.StatsData;
import com.dragonminez.common.stats.StatsProvider;
import java.util.List;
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
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import org.bitwisemadness.dragonminezlore.DragonMineZLore;
import org.bitwisemadness.dragonminezlore.config.ServerConfig;

/**
 * The natural-spawn scaler (issue #8 / W2): naturally spawned DragonMine Z
 * and DMZ Sparking mobs scale with the nearest player's DMZ stats, up to
 * the configured ceiling - the log curve from {@link ScaleCurve}, reading
 * battle power (default) or DMZ level through the same capability the
 * pack's own vanilla scaler uses.
 *
 * <p>Two phases keep the ordering honest. {@code FinalizeSpawn} runs while
 * the spawn machinery still knows the {@link MobSpawnType}: only
 * {@code NATURAL} spawns (never eggs, spawners, commands or events) of the
 * two DMZ namespaces, never blacklisted, never a monster already scaled,
 * get a pending marker. {@code EntityJoinLevelEvent} then applies at
 * {@link EventPriority#LOWEST} - after DragonMine Z's own stat applier
 * (default priority) and apothicdmz's HIGHEST boss pass have laid down
 * their base stats - so the multiplier lands on top of the effective
 * values. <strong>Admission has two tickets</strong> (issue #15): the
 * natural-spawn marker, or Apotheosis's {@code apoth.boss} flag - bosses
 * are built by {@code createBoss} and added directly, so they never fire
 * {@code FinalizeSpawn} at all. Quest fighters carry {@code dmz_quest_*}
 * NBT and are never scaled (their difficulty tiers scale them - owner
 * ruling), and a {@code lore_scaled} flag makes the application
 * once-per-entity even across dimension rejoins.</p>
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

    /** The namespaces this mod scales (Apotheosis bosses are DMZ ids). */
    private static final List<String> NAMESPACES = List.of("dragonminez",
            "dmzsparking");

    private NaturalSpawnScaler() {
    }

    /**
     * Phase 1: remember that this mob spawned naturally, before any other
     * mod's join-time stat work can blur the spawn context away.
     *
     * @param event the finalize-spawn event with its spawn type
     */
    @SubscribeEvent
    public static void onFinalizeSpawn(MobSpawnEvent.FinalizeSpawn event) {
        if (!ServerConfig.scaleNaturalSpawns()
                || event.getSpawnType() != MobSpawnType.NATURAL) {
            return;
        }
        Mob mob = event.getEntity();
        if (!(mob instanceof Monster)) {
            return;
        }
        ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());
        if (id == null || !NAMESPACES.contains(id.getNamespace())
                || ServerConfig.scaleBlacklist().contains(id.toString())) {
            return;
        }
        mob.getPersistentData().putBoolean(PENDING_KEY, true);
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
     * Phase 2: scale the admitted mob once, on top of whatever base stats
     * DragonMine Z (and, for bosses, apothicdmz's HIGHEST-priority pass)
     * has already applied for this join.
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
        if (!admits(data.getBoolean(SCALED_KEY), data.getBoolean(PENDING_KEY),
                data.getBoolean(APOTH_BOSS_KEY), questFighter)) {
            return;
        }
        data.remove(PENDING_KEY);
        // The boss path never ran phase 1, so the namespace and blacklist
        // gates are re-checked here for both tickets.
        ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());
        if (id == null || !NAMESPACES.contains(id.getNamespace())
                || ServerConfig.scaleBlacklist().contains(id.toString())) {
            return;
        }
        double anchor = anchorValue(event.getLevel(), mob);
        if (anchor <= 0.0D) {
            return;
        }
        double multiplier = ScaleCurve.multiplier(anchor,
                ServerConfig.scaleBaseline(), ServerConfig.scaleStep(),
                ServerConfig.scaleFloor(), ServerConfig.scaleCeiling());
        if (multiplier == 1.0D) {
            data.putBoolean(SCALED_KEY, true);
            return;
        }
        apply(mob, multiplier);
        data.putBoolean(SCALED_KEY, true);
        DragonMineZLore.LOGGER.debug("Scaled {} to x{} on {}",
                ForgeRegistries.ENTITY_TYPES.getKey(mob.getType()),
                multiplier, anchor);
    }

    /**
     * The nearest loaded player's anchor stat inside the scan range, or a
     * negative value when nobody qualifies (the mob then spawns stock).
     *
     * @param level  the level the mob is joining
     * @param mob    the mob being scaled
     * @return the anchor value, or -1 when there is none
     */
    private static double anchorValue(Level level, Mob mob) {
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
            return -1.0D;
        }
        StatsData stats = StatsProvider
                .get(StatsCapability.INSTANCE, nearest).resolve().orElse(null);
        if (stats == null || !stats.isDataLoaded()) {
            return -1.0D;
        }
        if ("DMZ_LEVEL".equals(ServerConfig.scaleAnchor())) {
            return stats.getLevel();
        }
        return stats.getBattlePower();
    }

    /**
     * Multiplies the mob's combat attributes at their base value and
     * heals it to the new maximum - the same applier shape DragonMine Z
     * uses for its own stat pass.
     *
     * @param entity     the mob to scale
     * @param multiplier the curve's result
     */
    private static void apply(LivingEntity entity, double multiplier) {
        scaleBase(entity, Attributes.MAX_HEALTH, multiplier);
        scaleBase(entity, Attributes.ATTACK_DAMAGE, multiplier);
        Attribute ki = EntityAttributes.KI_BLAST_DAMAGE.get();
        if (ki != null) {
            scaleBase(entity, ki, multiplier);
        }
        entity.setHealth(entity.getMaxHealth());
    }

    private static void scaleBase(LivingEntity entity, Attribute attribute,
            double multiplier) {
        AttributeInstance instance = entity.getAttribute(attribute);
        if (instance != null) {
            instance.setBaseValue(instance.getBaseValue() * multiplier);
        }
    }
}
//?}
