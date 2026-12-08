package org.bitwisemadness.dragonminezlore.combat;

//? if forge {
import com.dragonminez.common.combat.logic.weapon.WeaponRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.registries.ForgeRegistries;
import org.bitwisemadness.dragonminezlore.config.ClientConfig;

/**
 * The guard-eligibility predicate (issue #24, owner rulings 1-4): which held
 * items may raise DMZ's guard instead of empty hands only.
 *
 * <p>Checked in order: off = stock emptiness; empty = eligible; the
 * right-click list wins (config patterns - DMZ's use/useOn items and the
 * vanilla no-animation users such as thrown items); structural vetoes
 * (block placement, buckets, fishing rod, shovel/hoe per the literal
 * ruling, any {@code UseAnim} other than NONE - which subsumes food);
 * the axe carve-out (blockable unless a strippable block is targeted in
 * reach - the strip wins); then forced-eligible patterns, {@code TieredItem}
 * (pickaxes, swords, knives) and DMZ's {@link WeaponRegistry}. Everything
 * else (sticks, armor, materials) stays ineligible per ruling 3.</p>
 *
 * <p>Efficacy never changes (ruling 4): block/parry/guard-break math does
 * not read held items - this is eligibility only, evaluated at DMZ's three
 * client-tick sites.</p>
 */
public final class BlockEligibility {

    private BlockEligibility() {
    }

    /**
     * Whether the guard may be raised with this stack (both hands are
     * tested - the both-hands rule).
     *
     * @param stack the held stack (main or off hand)
     * @return true when the guard may start/continue with it
     */
    public static boolean canBlockWith(ItemStack stack) {
        if (!ClientConfig.blockWithHeldItems()) {
            return stack.isEmpty();
        }
        if (stack.isEmpty()) {
            return true;
        }
        String id = itemId(stack);
        if (ClientConfig.matchesAny(id, ClientConfig.rightClickItemIdRegex())) {
            return false;
        }
        Item item = stack.getItem();
        if (hasBlockingVeto(item, stack)) {
            return false;
        }
        if (item instanceof AxeItem) {
            return !strippableTargeted();
        }
        if (ClientConfig.matchesAny(id, ClientConfig.blockableItemIdRegex())) {
            return true;
        }
        if (item instanceof TieredItem) {
            return true;
        }
        return WeaponRegistry.getAttributes(stack) != null;
    }

    /**
     * The structural vetoes: anything whose right-click either places,
     * throws, eats (any non-NONE use animation), or - per the literal
     * ruling - is a shovel/hoe.
     *
     * @param item  the held item
     * @param stack its stack (for the animation check)
     * @return true when the item must keep its right-click
     */
    private static boolean hasBlockingVeto(Item item, ItemStack stack) {
        if (item instanceof BlockItem) {
            return true;
        }
        if (item instanceof BucketItem || item instanceof FishingRodItem) {
            return true;
        }
        if (item instanceof HoeItem || item instanceof ShovelItem) {
            return true;
        }
        return item.getUseAnimation(stack) != UseAnim.NONE;
    }

    /**
     * The axe carve-out (owner ruling 2): the axe raises the guard unless a
     * strippable block is targeted within interaction reach - then the strip
     * wins. Air, non-strippable targets and out-of-reach targets all raise
     * the guard.
     *
     * @return true when a strippable block is targeted in reach
     */
    private static boolean strippableTargeted() {
        Minecraft minecraft = Minecraft.getInstance();
        HitResult hit = minecraft.hitResult;
        if (hit == null || hit.getType() != HitResult.Type.BLOCK) {
            return false;
        }
        if (minecraft.level == null || minecraft.player == null) {
            return false;
        }
        Player player = minecraft.player;
        net.minecraft.core.BlockPos pos = ((BlockHitResult) hit).getBlockPos();
        double reach = player.isCreative() ? 5.0 : 4.5;
        if (player.distanceToSqr(pos.getCenter()) > reach * reach) {
            return false;
        }
        BlockState state = minecraft.level.getBlockState(pos);
        return AxeItem.getAxeStrippingState(state) != null;
    }

    /**
     * The held stack's registry id, or empty when unregistered.
     *
     * @param stack the held stack
     * @return the id string, e.g. {@code minecraft:iron_sword}
     */
    private static String itemId(ItemStack stack) {
        net.minecraft.resources.ResourceLocation id =
                ForgeRegistries.ITEMS.getKey(stack.getItem());
        return id == null ? "" : id.toString();
    }
}
//?}
