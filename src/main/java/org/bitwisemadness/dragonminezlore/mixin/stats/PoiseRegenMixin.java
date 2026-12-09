package org.bitwisemadness.dragonminezlore.mixin.stats;

//? if forge {
import com.dragonminez.common.stats.StatsData;
import com.dragonminez.common.stats.character.Resources;
import com.dragonminez.server.events.players.TickHandler;
import org.bitwisemadness.dragonminezlore.config.ServerConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
//?}

/**
 * The poise floor (issue #28): poise regeneration has no DMZ event, so -
 * per the mechanism ruling - the cap lands as a mixin on
 * {@code TickHandler.regeneratePoise}.
 *
 * <p>Two instruction-based redirects on the static method (the recipe the
 * alpha.18 saga validated - no local-variable-table dependence, static
 * handlers with the receiver as first argument): the pool read is stashed
 * for the cap, and the {@code addPoise} application is clamped to
 * {@code pool / poiseRegenFillSeconds}, keeping DMZ's own whole-point
 * floor. {@code 0} disables (stock 10%/s). The stash is safe because the
 * pool read and the add run synchronously on the server thread within one
 * invocation, and every path reaching the add passes through the stash.</p>
 */
//? if forge {
@Mixin(value = TickHandler.class)
public final class PoiseRegenMixin {

    @Unique
    private static float lore$poisePool;

    private PoiseRegenMixin() {
    }

    /**
     * Stashes the pool the method just read (passes the value through
     * unchanged).
     *
     * @param self the StatsData the pool was read from
     * @return the stock pool
     */
    @Redirect(method = "regeneratePoise", remap = false, at = @At(
            value = "INVOKE",
            target = "Lcom/dragonminez/common/stats/StatsData;getMaxPoise()F"))
    private static float lore$stashPoisePool(StatsData self) {
        float pool = self.getMaxPoise();
        lore$poisePool = pool;
        return pool;
    }

    /**
     * Clamps the poise gain to the floor.
     *
     * @param receiver the resources the gain is applied to
     * @param amount   the stock gain
     */
    @Redirect(method = "regeneratePoise", remap = false, at = @At(
            value = "INVOKE",
            target = "Lcom/dragonminez/common/stats/character/Resources;addPoise(F)V"))
    private static void lore$capPoiseGain(Resources receiver, float amount) {
        double fill = ServerConfig.poiseRegenFillSeconds();
        if (fill <= 0.0D) {
            receiver.addPoise(amount);
            return;
        }
        float cap = (float) (lore$poisePool / fill);
        receiver.addPoise(Math.max(1.0F, Math.min(amount, cap)));
    }
}
//?}
