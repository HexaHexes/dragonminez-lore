package org.bitwisemadness.dragonminezlore.scaling;

//? if forge {
import com.dragonminez.common.init.EntityAttributes;
import com.dragonminez.common.init.entities.worldboss.AllWorldBossesEntity;
import com.dragonminez.common.init.entities.worldboss.WorldBossEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import org.bitwisemadness.dragonminezlore.DragonMineZLore;
import org.bitwisemadness.dragonminezlore.api.BossStatLookup;
import org.bitwisemadness.dragonminezlore.config.ServerConfig;
//?}

/**
 * The world-boss rebalance (issue #66, owner directive 2026-12-12).
 *
 * <p>DragonMine Z writes a world boss's stats twice. At join,
 * {@code EntitiesEvents.onEntityJoinWorld} lays down the row from
 * {@code config/dragonminez/entities.json} - which this mod's own
 * {@code PatchMobStats} already derived from the signed disposition, so
 * that half is correct. On wake, on reset, and on NBT load while asleep,
 * {@code WorldBossEntity.applyFixedStats()} overwrites the same three
 * attributes with <b>hardcoded literals</b> wrapped in
 * {@code bossHealth(x) = x * Difficulty.HARD.hpMultiplier() * 4.0} and
 * {@code bossDamage(x) = x * Difficulty.HARD.damageMultiplier()}. That
 * second write is the one that reaches a fight, so the lore row never
 * lands: at the shipped difficulty ({@code 2.0} / {@code 1.5}) a boss
 * runs at {@code x8} health and {@code x1.5} damage of a number that is
 * itself orders of magnitude under its power level.</p>
 *
 * <p>The correction reads the row back out of the one source this repo
 * owns - {@link BossStatLookup#statFor}, the signed disposition through
 * the same {@code formCompression} and enemy knobs the patcher uses -
 * and re-asserts it as attribute <b>base values</b>, mirroring DMZ's own
 * {@code applyStatsToEntity} exactly (base, then a full heal, so the
 * boss never wakes into a sliver of a much larger pool). No number is
 * duplicated here, so {@code docs/derived_stats.md} and the disposition
 * stay authoritative and every value remains behind a config knob.</p>
 *
 * <p>DMZ's party scaling is deliberately left alone: it lands as a
 * fixed-UUID modifier from {@code applyGroupScaling} and is zero for a
 * solo boss, so a solo world boss sits exactly on its row while a full
 * party still gets {@code healthPerExtraMember} on top.</p>
 *
 * <p>Gomah is the one exception to "assert the row": his demon-eye
 * stacks live in the ki <b>base</b> ({@code applyStackPower()} writes
 * {@code baseKi() * stackMultiplier}), so the ki write is held while
 * his stacks are live - a chunk load or a wake with eyes open would
 * otherwise flatten the stacked base {@code GomahStackPowerMixin} just
 * rescaled onto the row. The hold is narrow and self-healing: at zero
 * stacks the row is asserted as always, and the next stack change or
 * wake rewrites the base and the mixin puts row x eye multiplier back.
 * The only number it can leave standing is a pre-fix NBT base saved
 * while stacked, which that same next write replaces.</p>
 *
 * <p>Two entry points, because DMZ writes at two kinds of moment. The
 * join subscriber catches spawn and chunk load (the load runs
 * {@code readAdditionalSaveData} before the join event, so the row is
 * asserted after DMZ's reset); the sibling mixin in
 * {@code mixin.stats} catches the two paths that never rejoin -
 * transformation and the return to sleep.</p>
 */
//? if forge {
@Mod.EventBusSubscriber(modid = DragonMineZLore.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class WorldBossRebalance {

    private WorldBossRebalance() {
    }

    /**
     * Asserts the derived row as a world boss joins its level.
     *
     * <p>{@link EventPriority#LOWEST} runs after DragonMine Z's own
     * stat applier (default priority), so whichever of the two wrote
     * last, this is the final word.</p>
     *
     * @param event the join, server side only
     */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onJoinLevel(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) {
            return;
        }
        apply(event.getEntity());
    }

    /**
     * The row for a world boss id, or null when this repo has no value
     * (the caller then leaves DMZ's numbers alone).
     *
     * <p>Exposed for the Gomah stack mixin, which has to rescale one
     * attribute against the row rather than overwrite it.</p>
     *
     * @param entity the entity, any kind
     * @return {@code [health, melee, ki]}, or null
     */
    public static double[] rowFor(Entity entity) {
        if (!(entity instanceof WorldBossEntity)) {
            return null;
        }
        ResourceLocation key =
                ForgeRegistries.ENTITY_TYPES.getKey(entity.getType());
        return key == null ? null
                : BossStatLookup.statFor(key.toString());
    }

    /**
     * Puts a world boss on its derived row - the one write the whole
     * rebalance is.
     *
     * <p>Read-back idempotent on health: the base is only touched when
     * it actually differs, and the heal rides along with that change
     * alone. An already-correct boss therefore never gets healed by a
     * chunk reload, which is what keeps a fight from resetting every
     * time a player crosses a chunk border.</p>
     *
     * <p>Ki is the one attribute that is not simply overwritten: see
     * {@link #kiWriteHeld(int)}, which keeps Gomah's live demon-eye
     * stacks out of this write.</p>
     *
     * @param entity the entity being written
     */
    public static void apply(Entity entity) {
        if (!ServerConfig.worldBossLoreStats()) {
            return;
        }
        if (!(entity instanceof WorldBossEntity boss)
                || boss.level().isClientSide()) {
            return;
        }
        double[] row = rowFor(boss);
        if (row == null) {
            return;
        }
        AttributeInstance health =
                boss.getAttribute(Attributes.MAX_HEALTH);
        if (health != null && health.getBaseValue() != row[0]) {
            health.setBaseValue(row[0]);
            // Mirror DMZ: the pool and the fill move together.
            boss.setHealth((float) row[0]);
        }
        AttributeInstance melee =
                boss.getAttribute(Attributes.ATTACK_DAMAGE);
        if (melee != null) {
            melee.setBaseValue(row[1]);
        }
        AttributeInstance ki = boss.getAttribute(
                EntityAttributes.KI_BLAST_DAMAGE.get());
        if (ki != null && !kiWriteHeld(eyeStacks(boss))) {
            ki.setBaseValue(row[2]);
        }
    }

    /**
     * Whether the ki write has to be held back for this demon-eye
     * stack count.
     *
     * <p>{@code true} means "leave the base alone": with stacks live
     * the base is {@code row x eye multiplier}, written by
     * {@code GomahStackPowerMixin} at the tail of DMZ's
     * {@code applyStackPower()}, and flattening it to the bare row
     * would delete the eye scaling on every chunk load and wake.
     * {@code false} - zero stacks, every boss other than Gomah - means
     * the row is asserted exactly as before, which is also what makes
     * a fresh spawn land on the row even though the mixin already put
     * it there.</p>
     *
     * @param gomahEyeStacks Gomah's live stack count, {@code 0} for
     *                       anyone else
     * @return {@code true} when the ki write must be skipped
     */
    static boolean kiWriteHeld(int gomahEyeStacks) {
        return gomahEyeStacks > 0;
    }

    /**
     * Gomah's live demon-eye stack count, zero for every other entity.
     *
     * @param entity the entity being written
     * @return the stack count, or {@code 0}
     */
    private static int eyeStacks(Entity entity) {
        return entity instanceof AllWorldBossesEntity.Gomah gomah
                ? gomah.getEyeStacks() : 0;
    }
}
//?}
