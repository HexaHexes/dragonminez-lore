package org.bitwisemadness.dragonminezlore.mixin.stats;

//? if forge {
import com.dragonminez.common.stats.StatsData;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.bitwisemadness.dragonminezlore.combat.CompositionShares;
import org.bitwisemadness.dragonminezlore.config.ServerConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
//?}

/**
 * The armor seam (issue #23, third composition item).
 *
 * <p>DMZ folds worn armor into the defense stat -
 * {@code getDefense() = (stat + armor x 0.5 + toughness x 0.7) x release x
 * DEF-effect} - and {@code calculatePostMitigationDamage} feeds that stat
 * into its mitigation curve. With the approved armor % ladder the fold would
 * double-count gear armor (stat <em>and</em> percent), so this injection
 * subtracts the fold's exact contribution from the defense value inside
 * {@code calculatePostMitigationDamage} - <b>only on that path</b>, leaving
 * the defense stat itself (and therefore the poise pool, which derives from
 * it, and every other getDefense consumer) stock.</p>
 *
 * <p>The percent half lives in {@link
 * org.bitwisemadness.dragonminezlore.combat.CompositionShares#wornArmorReduction}
 * applied by the sibling mixin in this package. Off ({@code
 * scaleArmorMitigation = false}) leaves the value untouched - stock fold,
 * stock curve.</p>
 */
//? if forge {
@Mixin(value = StatsData.class)
public final class StatsDataDefenseMixin {

    private StatsDataDefenseMixin() {
    }

    /**
     * Removes the armor fold's contribution from the defense value used by
     * the mitigation calculation (issue #23).
     *
     * @param defense the stored defense value (stat + fold, already scaled by
     *                the DEF multiplier)
     * @return the defense value without the fold's share
     */
    @ModifyVariable(method = "calculatePostMitigationDamage", remap = false,
            at = @At(value = "STORE", ordinal = 1))
    private double lore$armorOutOfTheDefenseStat(double defense) {
        if (!ServerConfig.scaleArmorMitigation()) {
            return defense;
        }
        StatsData self = (StatsData) (Object) this;
        Player player = self.getPlayer();
        if (player == null) {
            return defense;
        }
        // getDefense() = (stat + fold) x release x DEF-effect, and the stored
        // value here is that result x max(1, DEF-multiplier) - subtract the
        // fold's exact share in the same units.
        double fold = player.getArmorValue() * 0.5
                + player.getAttributeValue(Attributes.ARMOR_TOUGHNESS) * 0.7;
        double release = self.getResources().getPowerRelease() / 100.0;
        double effect = self.getSecondaryStatEffects().getMultiplier("DEF");
        double multiplier = Math.max(1.0, self.getTotalMultiplier("DEF"));
        return defense - fold * release * effect * multiplier;
    }

    /**
     * Applies the worn armor share as the last multiplication of the
     * mitigation result (issue #23): pieces compose classically
     * ({@code 1 - P(1 - p)}) and that total composes multiplicatively with
     * DMZ's curve. The zero-return of the cancel-threshold path stays zero.
     *
     * @param raw       the incoming damage the method started from
     * @param guardBreak whether the guard-break decay applied
     * @param adaptive  DMZ's adaptive-mitigation input ratio
     * @param callback  carries the stock return value to rewrite
     */
    @Inject(method = "calculatePostMitigationDamage", at = @At("RETURN"),
            remap = false, cancellable = true)
    private void lore$applyArmorShare(double raw, boolean guardBreak,
            double adaptive, CallbackInfoReturnable<Double> callback) {
        if (!ServerConfig.scaleArmorMitigation()) {
            return;
        }
        StatsData self = (StatsData) (Object) this;
        Player player = self.getPlayer();
        if (player == null) {
            return;
        }
        double reduction = CompositionShares.wornArmorReduction(player,
                ServerConfig.armorPercents());
        if (reduction <= 0.0) {
            return;
        }
        callback.setReturnValue(
                callback.getReturnValue() * (1.0 - reduction));
    }
}
//?}
