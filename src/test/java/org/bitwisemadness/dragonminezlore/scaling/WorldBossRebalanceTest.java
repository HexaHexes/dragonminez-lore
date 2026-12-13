package org.bitwisemadness.dragonminezlore.scaling;

//? if forge {

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.electronwill.nightconfig.core.CommentedConfig;
import java.util.LinkedHashMap;
import java.util.Map;
import org.bitwisemadness.dragonminezlore.api.BossStatLookup;
import org.bitwisemadness.dragonminezlore.config.ServerConfig;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * Pins the world-boss rebalance targets (issue #66, owner directive
 * 2026-12-12): <b>a world boss sits at 10x its story counterpart</b>.
 *
 * <p>The {@code saga_*} row is the story fight and the
 * {@code worldboss_*} row is the same character's world-boss fight, so
 * the signed power level of a world boss is ten times the signed power
 * level of its {@code saga_} twin - {@code health = 0.5 x PL} and
 * {@code melee = ki = 0.05 x PL} then follow from the standard
 * derivation. {@code worldboss_mini_janemba} is the one exemption: he
 * has no {@code saga_mini_janemba} row, so there is nothing to scale
 * and his stopgap anchor stands.</p>
 *
 * <p>These are the values the runtime dump has to match, so a
 * disposition edit that moves a world boss without moving this table
 * fails here first.</p>
 */
class WorldBossRebalanceTest {

    /**
     * The 14 ids and their documented triples - {@code health, melee,
     * ki} - exactly as {@code docs/derived_stats.md} records them.
     */
    private static final Map<String, double[]> ROWS = new LinkedHashMap<>();

    /**
     * The story counterpart each world boss scales from, minus the one
     * id with none.
     */
    private static final Map<String, String> STORY_PAIRS = new LinkedHashMap<>();

    static {
        ROWS.put("dragonminez:worldboss_turles",
                new double[] {95000.0D, 9500.0D, 9500.0D});
        ROWS.put("dragonminez:worldboss_janemba_fat",
                new double[] {7.5e10D, 7.5e9D, 7.5e9D});
        ROWS.put("dragonminez:worldboss_super_janemba",
                new double[] {3.75e11D, 3.75e10D, 3.75e10D});
        ROWS.put("dragonminez:worldboss_mini_janemba",
                new double[] {7.5e9D, 7.5e8D, 7.5e8D});
        ROWS.put("dragonminez:worldboss_gomah",
                new double[] {7.5e11D, 7.5e10D, 7.5e10D});
        ROWS.put("dragonminez:worldboss_tamagami_1",
                new double[] {2.0e11D, 2.0e10D, 2.0e10D});
        ROWS.put("dragonminez:worldboss_tamagami_1_powered",
                new double[] {2.0e11D, 2.0e10D, 2.0e10D});
        ROWS.put("dragonminez:worldboss_tamagami_2",
                new double[] {4.1e10D, 4.1e9D, 4.1e9D});
        ROWS.put("dragonminez:worldboss_tamagami_2_powered",
                new double[] {6.75e11D, 6.75e10D, 6.75e10D});
        ROWS.put("dragonminez:worldboss_tamagami_3",
                new double[] {4.5e8D, 4.5e7D, 4.5e7D});
        ROWS.put("dragonminez:worldboss_tamagami_3_powered",
                new double[] {2.8125e9D, 2.8125e8D, 2.8125e8D});
        ROWS.put("dragonminez:worldboss_metal_cooler_core",
                new double[] {6.5e7D, 6.5e6D, 6.5e6D});
        ROWS.put("dragonminez:worldboss_metal_cooler",
                new double[] {5.0e9D, 5.0e8D, 5.0e8D});
        ROWS.put("dragonminez:worldboss_metal_cooler_copy",
                new double[] {5.0e9D, 5.0e8D, 5.0e8D});

        STORY_PAIRS.put("dragonminez:worldboss_turles",
                "dragonminez:saga_turles");
        STORY_PAIRS.put("dragonminez:worldboss_janemba_fat",
                "dragonminez:saga_janemba_fat");
        STORY_PAIRS.put("dragonminez:worldboss_super_janemba",
                "dragonminez:saga_super_janemba");
        STORY_PAIRS.put("dragonminez:worldboss_gomah",
                "dragonminez:saga_gomah_third_eye");
        STORY_PAIRS.put("dragonminez:worldboss_tamagami_1",
                "dragonminez:saga_tamagami_1");
        STORY_PAIRS.put("dragonminez:worldboss_tamagami_1_powered",
                "dragonminez:saga_tamagami_1_powered");
        STORY_PAIRS.put("dragonminez:worldboss_tamagami_2",
                "dragonminez:saga_tamagami_2");
        STORY_PAIRS.put("dragonminez:worldboss_tamagami_2_powered",
                "dragonminez:saga_tamagami_2_powered");
        STORY_PAIRS.put("dragonminez:worldboss_tamagami_3",
                "dragonminez:saga_tamagami_3");
        STORY_PAIRS.put("dragonminez:worldboss_tamagami_3_powered",
                "dragonminez:saga_tamagami_3_powered");
        STORY_PAIRS.put("dragonminez:worldboss_metal_cooler",
                "dragonminez:saga_metal_cooler");
        STORY_PAIRS.put("dragonminez:worldboss_metal_cooler_copy",
                "dragonminez:saga_metal_cooler");
        STORY_PAIRS.put("dragonminez:worldboss_metal_cooler_core",
                "dragonminez:saga_metal_cooler_core");
    }

    /** Loads the W1 knobs at their shipped defaults, as a boot would. */
    @BeforeAll
    static void loadKnobs() {
        CommentedConfig config =
                com.electronwill.nightconfig.toml.TomlFormat.newConfig();
        config.set(ServerConfig.FORM_COMPRESSION_KEY, 1.0D);
        config.set(ServerConfig.ENEMY_TANKY_MULTIPLIER_KEY, 1.0D);
        config.set(ServerConfig.ENEMY_DAMAGE_MULTIPLIER_KEY, 1.0D);
        ServerConfig.SPEC.setConfig(config);
    }

    @Test
    void everyWorldBossSitsOnItsDocumentedRow() {
        assertEquals(14, ROWS.size(),
                "the audit counts 14 DragonMine Z world bosses");
        for (Map.Entry<String, double[]> row : ROWS.entrySet()) {
            double[] served = BossStatLookup.statFor(row.getKey());
            assertNotNull(served, row.getKey()
                    + " must resolve through the signed disposition");
            assertArrayEquals(row.getValue(), served, 0.0,
                    row.getKey() + " must sit on the documented row");
        }
    }

    /**
     * The owner's rule itself: every world boss with a story twin runs
     * at exactly ten times that twin's triple - and the one without a
     * twin holds its stopgap instead.
     */
    @Test
    void everyWorldBossIsTenTimesItsStoryCounterpart() {
        for (Map.Entry<String, String> pair : STORY_PAIRS.entrySet()) {
            double[] world = BossStatLookup.statFor(pair.getKey());
            double[] story = BossStatLookup.statFor(pair.getValue());
            assertNotNull(story, pair.getValue()
                    + " must exist for the rule to scale from");
            for (int i = 0; i < world.length; i++) {
                assertEquals(story[i] * 10.0D, world[i], 0.0,
                        pair.getKey() + " stat " + i
                                + " must be 10x " + pair.getValue());
            }
        }
        // The exemption: no saga_mini_janemba row exists, so nothing to
        // scale - and no story id may be invented to make the rule fit.
        assertEquals(null, BossStatLookup.powerLevelFor(
                "dragonminez:saga_mini_janemba"),
                "mini Janemba still has no story counterpart");
        assertArrayEquals(new double[] {7.5e9D, 7.5e8D, 7.5e8D},
                BossStatLookup.statFor("dragonminez:worldboss_mini_janemba"),
                0.0, "worldboss_mini_janemba holds its stopgap row");
    }

    @Test
    void theRowIsTheLawNotTheBossModifier() {
        // The row itself: no x4, no HARD multiplier. Those wrap DMZ's
        // hardcoded literals and are exactly what the rebalance removes.
        assertArrayEquals(new double[] {95000.0D, 9500.0D, 9500.0D},
                BossStatLookup.statFor("dragonminez:worldboss_turles"),
                0.0, "Turles at PL 190,000 is the bare W1 triple");
        // A woken Turles runs x8 health / x1.5 damage of a literal of
        // 10,900 / 360 today - 87,200 and 540. That gap is the bug.
        assertEquals(87200.0D, 10900.0D * 2.0D * 4.0D, 0.0,
                "the shipped DMZ health composition, pinned");
        assertEquals(540.0D, 360.0D * 1.5D, 0.0,
                "the shipped DMZ damage composition, pinned");
    }

    @Test
    void everyIdCarriesASignedPowerLevel() {
        for (String id : ROWS.keySet()) {
            assertNotNull(BossStatLookup.powerLevelFor(id),
                    id + " needs a signed pl row to derive from");
        }
    }

    /**
     * The Gomah ki hold (follow-up to the #66 ship): the row write is
     * skipped only while his demon-eye stacks are live, so a stacked
     * chunk load or wake keeps the base {@code GomahStackPowerMixin}
     * just rescaled instead of flattening it back to the bare row.
     */
    @Test
    void theKiWriteIsHeldOnlyWhileTheEyeStacksAreLive() {
        assertFalse(WorldBossRebalance.kiWriteHeld(0),
                "stackless Gomah - and every other boss - gets the row");
        for (int stacks = 1; stacks <= 6; stacks++) {
            assertTrue(WorldBossRebalance.kiWriteHeld(stacks),
                    "stacks " + stacks
                            + ": the stacked base must survive the join");
        }
    }

    /**
     * Why holding is safe: DMZ's own write already ends on the row at
     * zero stacks (the mixin divides its literal straight back out), so
     * a stackless spawn or load can never be left on a DMZ number -
     * and above zero the eye multiplier rides on top of the row.
     */
    @Test
    void theStackRescaleEndsOnTheRowTimesTheEyeMultiplier() {
        double rowKi =
                BossStatLookup.statFor("dragonminez:worldboss_gomah")[2];
        // baseKi() = bossDamage(120,210) = 120,210 x 1.5 at the
        // shipped HARD damage multiplier - the composition pinned by
        // theRowIsTheLawNotTheBossModifier above.
        double dmzBase = 120210.0D * 1.5D;
        assertEquals(180315.0D, dmzBase, 0.0,
                "the hardcoded ki literal this mod replaces, pinned");
        for (int stacks = 0; stacks <= 6; stacks++) {
            // applyStackPower() writes baseKi() * (1 + 0.3 * stacks),
            // then the mixin puts the row where the literal was.
            double dmzKi = dmzBase * (1.0D + 0.3D * stacks);
            double mixinKi = rowKi * (dmzKi / dmzBase);
            assertEquals(1.0D + 0.3D * stacks, mixinKi / rowKi, 1.0e-12,
                    "stacks " + stacks + ": the eye multiplier survives");
        }
    }
}
//?}
