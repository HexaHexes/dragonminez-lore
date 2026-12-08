package org.bitwisemadness.dragonminezlore.mixin.combat;

//? if forge {
import com.dragonminez.common.combat.logic.player.PlayerAttackHelper;
import com.dragonminez.common.config.ConfigManager;
import com.dragonminez.common.stats.StatsCapability;
import com.dragonminez.common.stats.StatsData;
import com.dragonminez.common.stats.StatsProvider;
import net.minecraft.world.entity.player.Player;
import org.bitwisemadness.dragonminezlore.combat.CompositionShares;
import org.bitwisemadness.dragonminezlore.config.ServerConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
//?}

/**
 * The attack-speed seam (issue #23, per-item ruling).
 *
 * <p>DMZ converts the vanilla ATTACK_SPEED attribute into its combo interval
 * in {@code PlayerAttackHelper.getAttackCooldownTicksCapped}:</p>
 *
 * <pre>
 * speed = player.getAttributeValue(ATTACK_SPEED)   // floor 0.25
 * ticks = 20 / speed
 * return max(2, clamp(max(ticks, cap), cap, 200))
 * </pre>
 *
 * <p>This injects at the method's return and divides the interval by the
 * battle-power curve from {@link CompositionShares} - algebraically the same
 * as scaling the speed input before the division, while keeping DMZ's own
 * floors (the configured interval cap and 2 ticks) and the 200-tick ceiling
 * intact. The method name is DMZ's own (stable in every mapping), so the
 * injection runs with {@code remap = false} and no refmap entry is needed;
 * off ({@code scaleAttackSpeed = false}) or an unloaded stat record returns
 * the stock interval untouched.</p>
 */
//? if forge {
@Mixin(value = PlayerAttackHelper.class)
public final class PlayerAttackCooldownMixin {

    private PlayerAttackCooldownMixin() {
    }

    /**
     * Divides the combo interval by the attack-speed curve (issue #23).
     *
     * <p>Handler signature is exactly the target's parameters plus the
     * callback - {@code @Inject} handlers never take the return value as a
     * leading parameter (the illegal {@code float} form passed compilation
     * and the server boot - the class loads lazily - but failed the
     * descriptor check the moment the client rendered an entity and the
     * class loaded for the first time).</p>
     *
     * @param player   the attacking player (stats anchor)
     * @param callback injection callback; carries the stock return value
     */
    @Inject(method = "getAttackCooldownTicksCapped", at = @At("RETURN"),
            remap = false, cancellable = true)
    private static void lore$scaleAttackSpeed(Player player,
            CallbackInfoReturnable<Float> callback) {
        if (!ServerConfig.scaleAttackSpeed()) {
            return;
        }
        StatsData stats = StatsProvider
                .get(StatsCapability.INSTANCE, player).resolve().orElse(null);
        if (stats == null || !stats.isDataLoaded()) {
            return;
        }
        double multiplier = CompositionShares.attackSpeedMultiplier(
                stats.getBattlePower(), ServerConfig.attackSpeedBaseline(),
                ServerConfig.attackSpeedStep(), ServerConfig.attackSpeedCeiling());
        if (multiplier == 1.0D) {
            return;
        }
        // original = max(2, clamp(max(ticks, cap), cap, 200)) - dividing by
        // the multiplier keeps every ceiling (result only shrinks) and the
        // configured cap plus 2-tick floor are re-applied below.
        float original = callback.getReturnValue();
        float cap = ConfigManager.getCombatConfig().getAttackIntervalCap();
        float scaled = original / (float) multiplier;
        callback.setReturnValue(Math.max(Math.max(2.0F, cap),
                Math.min(200.0F, scaled)));
    }
}
//?}
