package org.bitwisemadness.dragonminezlore.mixin.client;

//? if forge {
import com.dragonminez.client.events.ClientStatsEvents;
import net.minecraft.world.item.ItemStack;
import org.bitwisemadness.dragonminezlore.combat.BlockEligibility;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
//?}

/**
 * The guard-eligibility seam (issue #24, first client mixin).
 *
 * <p>DMZ's client tick keeps the guard to empty hands at exactly three
 * sites in {@code ClientStatsEvents.lambda$onClientTick$4} - the
 * {@code handsEmpty} computation (its local feeds the force-stop), and the
 * start gate's two inline tests. The bytecode contains exactly four
 * {@code ItemStack.isEmpty()} calls in that lambda, so one redirect replaces
 * all of them with {@link BlockEligibility#canBlockWith}:</p>
 *
 * <pre>
 * handsEmpty := bothHandsBlockable      (force-stop drops on ineligible items,
 *                                        keeps on eligible ones - ruling 1)
 * start gate := ... && blockable(main) && blockable(off)   (both-hands rule)
 * </pre>
 *
 * <p>Off ({@code blockWithHeldItems = false}) the predicate returns
 * {@code stack.isEmpty()} - byte-for-byte stock behaviour. Server, packets
 * and the parry/block math are untouched (the server never reads held
 * items). Verified per docs/mixin-rules.md with one {@code runClient}.</p>
 */
//? if forge {
@Mixin(value = ClientStatsEvents.class)
public final class ClientStatsEventsBlockMixin {

    private ClientStatsEventsBlockMixin() {
    }

    /**
     * Swaps the emptiness test for the eligibility predicate at all four
     * sites of the lambda (issue #24).
     *
     * @param stack the hand stack being tested
     * @return whether the guard may treat this hand as free
     */
    @Redirect(method = "lambda$onClientTick$4", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;isEmpty()Z"))
    private static boolean lore$blockableInsteadOfEmpty(ItemStack stack) {
        return BlockEligibility.canBlockWith(stack);
    }
}
//?}
