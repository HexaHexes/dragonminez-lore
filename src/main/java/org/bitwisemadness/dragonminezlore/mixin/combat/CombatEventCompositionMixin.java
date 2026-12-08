package org.bitwisemadness.dragonminezlore.mixin.combat;

//? if forge {
import com.dragonminez.common.stats.StatsData;
import com.dragonminez.server.events.players.combat.CombatEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import org.bitwisemadness.dragonminezlore.combat.CompositionShares;
import org.bitwisemadness.dragonminezlore.config.ServerConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//?}

/**
 * The melee composition seam (issues #23 and #20, first server mixin).
 *
 * <p>DMZ assembles every player melee hit in
 * {@code CombatEvent.lambda$onLivingHurt$3}:</p>
 *
 * <pre>
 * currentDamage[0] = statDamage x staminaRatio + max(0, original - 1.0)
 *                  + kiWeaponBonus + kiInfuseBonus
 * </pre>
 *
 * <p>and {@code onLivingHurt} writes the array back with
 * {@code event.setAmount(...)} at its tail. This mixin rewrites the array
 * right after that composition (anchored on the first {@code getSkills()}
 * call that follows it - straight-line code, so early returns such as the
 * punch-machine and blocking paths never reach it): the flat vanilla addend
 * is stripped and the weapon share plus the scaled enchant flat ride the stat
 * line as {@code swing = melee x (1 + weapon% + enchant%)}. The ki bonuses
 * are added by DMZ <em>after</em> this point, so they keep their own formula
 * and are not double-scaled.</p>
 *
 * <p>Off ({@code scaleWeaponDamage = false}) leaves the array untouched -
 * stock DMZ composition, byte for byte. See {@link CompositionShares} for
 * the pure math and the unit suite that pins it.</p>
 */
//? if forge {
@Mixin(value = CombatEvent.class)
public final class CombatEventCompositionMixin {

    private CombatEventCompositionMixin() {
    }

    /**
     * Rewrites the composed melee damage with the weapon and enchant shares
     * (issues #23/#20). Fires once, straight after DMZ's composition store,
     * before the ki-weapon bonuses are added on top.
     *
     * @param event              the living-hurt event (its amount is still
     *                           the pre-composition vanilla swing here)
     * @param canceledByBlocking DMZ's blocking flag array (unused, present
     *                           for the exact descriptor match)
     * @param attacker           the attacking player
     * @param isPunchMachine     punch-machine hit flag (unused)
     * @param currentDamage      DMZ's composed damage array - rewritten
     * @param livingTarget       the hit entity (enchant mob type)
     * @param passiveDefensePen  penetration scratch array (unused)
     * @param attackerData       the attacker's stats (unused)
     * @param callback           injection callback
     */
    @Inject(method = "lambda$onLivingHurt$3", at = @At(value = "INVOKE",
            target = "Lcom/dragonminez/common/stats/StatsData;getSkills()Lcom/dragonminez/common/stats/skills/Skills;",
            ordinal = 0))
    private static void lore$rewriteMeleeComposition(LivingHurtEvent event,
            boolean[] canceledByBlocking, Player attacker, boolean isPunchMachine,
            double[] currentDamage, LivingEntity livingTarget,
            double[] passiveDefensePen, StatsData attackerData, CallbackInfo callback) {
        if (!ServerConfig.scaleWeaponDamage()) {
            return;
        }
        double weaponPercent = CompositionShares.heldWeaponPercent(attacker,
                ServerConfig.weaponPercents());
        double enchantFlat = CompositionShares.enchantFlat(attacker, livingTarget);
        if (weaponPercent == 0.0 && enchantFlat == 0.0) {
            return;
        }
        currentDamage[0] = CompositionShares.rewrite(currentDamage[0],
                event.getAmount(), weaponPercent, enchantFlat,
                ServerConfig.enchantFlatDamageScale());
    }
}
//?}
