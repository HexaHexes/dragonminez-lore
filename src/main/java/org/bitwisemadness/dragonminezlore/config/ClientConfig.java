package org.bitwisemadness.dragonminezlore.config;

//? if forge {
import java.util.List;
import java.util.regex.Pattern;
import net.minecraftforge.common.ForgeConfigSpec;

/**
 * The client-side knobs (issue #24): the guard-eligibility gate runs in
 * DMZ's client tick lambda, so these live in the CLIENT config - a remote
 * client never loads the server spec, and the pack ships this file with the
 * mod. Registered in {@code DragonMineZLore}'s forge constructor alongside
 * the server spec.
 */
public final class ClientConfig {

    /** Client key: allow the guard with held items instead of empty hands (issue #24). */
    public static final String BLOCK_WITH_HELD_ITEMS_KEY = "blockWithHeldItems";

    /** Client key: item-id regexes forced eligible for the guard (issue #24). */
    public static final String BLOCKABLE_ITEM_ID_REGEX_KEY = "blockableItemIdRegex";

    /** Client key: item-id regexes that keep the right-click (issue #24). */
    public static final String RIGHT_CLICK_ITEM_ID_REGEX_KEY = "rightClickItemIdRegex";

    private static final ForgeConfigSpec.Builder CLIENT = new ForgeConfigSpec.Builder();

    /** Whether the guard works with held items (default on, issue #24). */
    public static final ForgeConfigSpec.ConfigValue<Boolean> BLOCK_WITH_HELD_ITEMS =
            CLIENT.comment("Issue #24: block with any tool/weapon that has no "
                            + "right-click function, not just empty hands. false "
                            + "= stock empty-hand-only guard. Client-side file.")
                    .define(BLOCK_WITH_HELD_ITEMS_KEY, true);

    /** Item-id regexes forced eligible (default empty, issue #24). */
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>>
            BLOCKABLE_ITEM_ID_REGEX =
            CLIENT.comment("Item-id patterns (regex find, e.g. 'pickaxe') forced "
                            + "eligible for the guard beyond the tool/weapon "
                            + "heuristics (issue #24).")
                    .defineList(BLOCKABLE_ITEM_ID_REGEX_KEY, List.of(),
                            ClientConfig::isRegex);

    /** Item-id regexes that keep the right-click (issue #24). */
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>>
            RIGHT_CLICK_ITEM_ID_REGEX =
            CLIENT.comment("Item-id patterns (regex find) whose right-click "
                            + "function wins over the guard (issue #24): DMZ's "
                            + "use/useOn items (radars, capsules, nimbus, "
                            + "vehicles, seeds ...) and the vanilla no-animation "
                            + "users (fishing rod, flint and steel, shears, "
                            + "spawn eggs, music discs ...).")
                    .defineList(RIGHT_CLICK_ITEM_ID_REGEX_KEY,
                            rightClickDefaults(), ClientConfig::isRegex);

    /** The built client spec, registered in {@code DragonMineZLore}. */
    public static final ForgeConfigSpec SPEC = CLIENT.build();

    private ClientConfig() {
    }

    /** Whether the spec is the valid regex list validator. */
    private static boolean isRegex(Object value) {
        if (!(value instanceof String text)) {
            return false;
        }
        try {
            Pattern.compile(text);
            return true;
        } catch (RuntimeException invalid) {
            return false;
        }
    }

    /**
     * The default right-click winners (issue #24): every DMZ {@code use} /
     * {@code useOn} item from the seam research (id-mapped), plus the vanilla
     * items whose right-click has no use animation and would otherwise
     * double-fire.
     *
     * @return the default exclusion patterns
     */
    private static List<String> rightClickDefaults() {
        return List.of(
                // DMZ Item.use: radars, capsules, battery, water, senzu bag, blasters
                "radar", "pothala", "capsule", "ki_battery", "sacred_water",
                "senzu_bean_bag", "blaster_cannon", "laser_merus",
                "might_tree_fruit", "demon_eye", "heart_medicine",
                // DMZ Item.useOn: nimbus clouds, punch machine, ship, vehicles,
                // namek moss, senzu seeds, stat plant, weights, scouters, medi bugs
                "nimbus", "punch_machine", "saiyan_ship", "car_red", "car_yellow",
                "cc576", "frieza_capsule", "namek_moss", "senzu_bean_seeds",
                "stat_plant", "weight", "scouter", "medi_bug",
                // vanilla: right-click users with UseAnim.NONE (1.20.1 has no
                // shared item type for thrown items - they are plain Items)
                "fishing_rod", "flint_and_steel", "shears", "name_tag",
                "bone_meal", "carrot_on_stick", "warped_fungus_on_a_stick",
                "brush", "spawn_egg", "music_disc", "dye", "glass_bottle",
                "ender_eye", "minecraft:snowball", "minecraft:egg",
                "minecraft:ender_pearl", "minecraft:splash_potion",
                "minecraft:lingering_potion", "minecraft:experience_bottle");
    }

    /** Whether the guard works with held items right now (default on, issue #24). */
    public static boolean blockWithHeldItems() {
        return BLOCK_WITH_HELD_ITEMS.get();
    }

    /** The forced-eligible patterns right now (issue #24). */
    public static List<? extends String> blockableItemIdRegex() {
        return BLOCKABLE_ITEM_ID_REGEX.get();
    }

    /** The right-click winner patterns right now (issue #24). */
    public static List<? extends String> rightClickItemIdRegex() {
        return RIGHT_CLICK_ITEM_ID_REGEX.get();
    }

    /**
     * The shared pattern test: {@code find} semantics, matching DMZ's own
     * {@code blacklistItemIdRegex} behaviour (substring-style, e.g.
     * {@code pickaxe} catches {@code minecraft:wooden_pickaxe}).
     *
     * @param id       the registry id to test
     * @param patterns the configured patterns
     * @return whether any pattern matches
     */
    public static boolean matchesAny(String id, List<? extends String> patterns) {
        if (id == null) {
            return false;
        }
        for (String pattern : patterns) {
            try {
                if (Pattern.compile(pattern).matcher(id).find()) {
                    return true;
                }
            } catch (RuntimeException invalid) {
                // The validator keeps bad patterns out; skip defensively.
            }
        }
        return false;
    }
}
//?}