package org.bitwisemadness.dragonminezlore.combat;

//? if forge {
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraftforge.registries.ForgeRegistries;
//?}

/**
 * The melee composition math of issues #23 and #20, kept pure so the unit
 * suite can pin it without Minecraft on the classpath.
 *
 * <p>The ruling (owner, 2026-12-07): {@code swing = melee x (1 + weapon% +
 * enchant%)} - the weapon's share and the scaled enchant flat are percent
 * points of the player's DMZ melee, added on top of the stat term, with the
 * flat vanilla addend removed. {@code swingStaminaRatio} applies before the
 * percentage (it is already inside DMZ's stat line when we rewrite).</p>
 *
 * <p>Units: the weapon table carries <em>percent points</em> (5.63 = 5.63 %)
 * and the enchant conversion is {@code flat x K} percent points (Sharp V =
 * 3.0 x 2 = 6 %, per the K = 2 ruling) - one unit, divided by 100 here.</p>
 */
public final class CompositionShares {

    private CompositionShares() {
    }

    /**
     * The rewrite (issue #23): strip DMZ's flat vanilla addend
     * {@code max(0, original - 1.0)} off the composed damage, then re-add the
     * weapon and enchant shares as percent of the stat line.
     *
     * @param currentDamage     DMZ's composed damage (stat line + addend)
     * @param originalAmount    the pre-composition event amount (vanilla swing)
     * @param weaponPercent     the held weapon's share in percent points
     * @param enchantFlat       the enchant's flat damage (0 when none applies)
     * @param enchantScale      K - the flat reinterpreted as percent points
     *                          times K (default 2.0)
     * @return the rewritten damage
     */
    public static double rewrite(double currentDamage, double originalAmount,
            double weaponPercent, double enchantFlat, double enchantScale) {
        double addend = Math.max(0.0, originalAmount - 1.0);
        double statLine = currentDamage - addend;
        double extraPercent = weaponPercent + enchantFlat * enchantScale;
        return statLine * (1.0 + extraPercent / 100.0);
    }

    /**
     * The weapon share lookup (issue #23): percent points from the config
     * table by item id; unknown items (fists, tools, unregistered) share 0.
     *
     * @param itemId the held item's registry id, or null
     * @param table  the configured percent table
     * @return percent points, never negative
     */
    public static double weaponPercent(String itemId,
            java.util.Map<? extends String, ? extends Double> table) {
        if (itemId == null || table == null) {
            return 0.0;
        }
        Double value = table.get(itemId);
        return value == null || value < 0.0 ? 0.0 : value;
    }

    /**
     * The attack-speed curve (issue #23): {@code base x clamp(1 + step x
     * log10(bp / baseline), 1.0, ceiling)} - the W2 log-curve family keyed on
     * battle power. Clamped at 1.0 so low-level characters are never slowed.
     *
     * @param battlePower the attacker's battle power
     * @param baseline    the curve's BP baseline (default 1000)
     * @param step        the curve's step (default 0.5)
     * @param ceiling     the hard multiplier ceiling (default 2.0)
     * @return the speed multiplier, in [1.0, ceiling]
     */
    public static double attackSpeedMultiplier(double battlePower,
            double baseline, double step, double ceiling) {
        if (baseline <= 0.0 || step <= 0.0 || battlePower <= 0.0) {
            return 1.0;
        }
        double multiplier = 1.0 + step * Math.log10(battlePower / baseline);
        return Math.min(ceiling, Math.max(1.0, multiplier));
    }

//? if forge {
    /**
     * The held weapon's table entry: main hand item id through the config
     * table (issue #23).
     *
     * @param attacker the attacking player
     * @param table    the configured percent table
     * @return percent points for the held item, 0 when absent
     */
    public static double heldWeaponPercent(Player attacker,
            java.util.Map<? extends String, ? extends Double> table) {
        if (attacker == null) {
            return 0.0;
        }
        ItemStack stack = attacker.getMainHandItem();
        if (stack.isEmpty()) {
            return 0.0;
        }
        net.minecraft.resources.ResourceLocation itemId =
                ForgeRegistries.ITEMS.getKey(stack.getItem());
        return itemId == null ? 0.0 : weaponPercent(itemId.toString(), table);
    }

    /**
     * The enchant flat on the held weapon against the victim's mob type
     * (issue #20): the same dispatch vanilla uses, so Smite/Bane keep their
     * type conditionals (0 against non-undead, etc.).
     *
     * @param attacker the attacking player
     * @param victim   the entity being hit
     * @return the flat damage bonus, 0 when empty-handed or inapplicable
     */
    public static double enchantFlat(Player attacker, LivingEntity victim) {
        if (attacker == null || victim == null) {
            return 0.0;
        }
        ItemStack stack = attacker.getMainHandItem();
        if (stack.isEmpty()) {
            return 0.0;
        }
        MobType mobType = victim.getMobType();
        return EnchantmentHelper.getDamageBonus(stack, mobType);
    }

    /**
     * The worn armor share (issue #23): compose the four equipped pieces'
     * table entries classically - {@code 1 - P(1 - p)} - so the result is
     * the set's percent of incoming damage before DMZ's own curve.
     *
     * @param holder the player wearing the armor
     * @param table  the configured 'material:slot=percent' table
     * @return the composed reduction, 0 when nothing is configured/worn
     */
    public static double wornArmorReduction(Player holder,
            java.util.Map<? extends String, ? extends Double> table) {
        if (holder == null || table == null) {
            return 0.0;
        }
        double survive = 1.0;
        net.minecraft.world.entity.EquipmentSlot[] slots = {
                net.minecraft.world.entity.EquipmentSlot.HEAD,
                net.minecraft.world.entity.EquipmentSlot.CHEST,
                net.minecraft.world.entity.EquipmentSlot.LEGS,
                net.minecraft.world.entity.EquipmentSlot.FEET };
        for (net.minecraft.world.entity.EquipmentSlot slot : slots) {
            ItemStack stack = holder.getItemBySlot(slot);
            if (!(stack.getItem() instanceof net.minecraft.world.item.ArmorItem armor)) {
                continue;
            }
            Double percent = table.get(
                    armor.getMaterial().getName() + ":" + slot.getName());
            if (percent != null && percent > 0.0) {
                survive *= 1.0 - Math.min(99.0, percent) / 100.0;
            }
        }
        return 1.0 - survive;
    }
//?}
}
