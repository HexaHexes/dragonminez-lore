package org.bitwisemadness.dragonminezlore.mixin.stats;

//? if forge {
import com.dragonminez.common.init.entities.worldboss.WorldBossEntity;
import org.bitwisemadness.dragonminezlore.scaling.WorldBossRebalance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//?}

/**
 * The world-boss write sites that never rejoin (issue #66).
 *
 * <p>{@code applyFixedStats()} is DMZ's hardcoded overwrite of the lore
 * row, and it is invoked from exactly two places on the base class that
 * are not a join: {@code finishTransformationSpawn} (the boss wakes and
 * transforms) and {@code returnToSleep} (the fight ends). The join
 * subscriber in {@link WorldBossRebalance} covers spawn and chunk load,
 * but neither of these paths fires an entity join, so the row has to be
 * re-asserted here or a woken boss runs on literals.</p>
 *
 * <p>Both targets are declared on {@code WorldBossEntity} itself and
 * are DragonMine Z methods, so neither needs a refmap - hence
 * {@code remap = false}, the same instruction-level stance the rest of
 * this package takes. Injecting at {@code RETURN} deliberately covers
 * <em>every</em> return: {@code finishTransformationSpawn} bails out
 * early on the client, and re-asserting there is a no-op behind the
 * server-side guard rather than a second code path to reason about.</p>
 *
 * <p>Both handlers are instance methods because both targets are - the
 * alpha.18 production failure this repo carries was a handler shape
 * that only resolved against the dev local-variable table.</p>
 */
//? if forge {
@Mixin(value = WorldBossEntity.class)
public final class WorldBossStatMixin {

    private WorldBossStatMixin() {
    }

    /**
     * Puts the boss back on its row after DMZ's wake-time overwrite.
     *
     * @param callback carries the stock control flow, unused
     */
    @Inject(method = "finishTransformationSpawn", at = @At("RETURN"),
            remap = false)
    private void lore$rowOnTransform(CallbackInfo callback) {
        WorldBossRebalance.apply((WorldBossEntity) (Object) this);
    }

    /**
     * Puts the boss back on its row after DMZ's reset-time overwrite,
     * so a sleeping boss is saved on the row rather than on literals.
     *
     * @param callback carries the stock control flow, unused
     */
    @Inject(method = "returnToSleep", at = @At("RETURN"), remap = false)
    private void lore$rowOnReset(CallbackInfo callback) {
        WorldBossRebalance.apply((WorldBossEntity) (Object) this);
    }
}
//?}
