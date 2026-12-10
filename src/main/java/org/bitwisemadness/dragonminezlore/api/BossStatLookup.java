package org.bitwisemadness.dragonminezlore.api;

import java.util.Map;
//? if forge {
import org.bitwisemadness.dragonminezlore.config.ServerConfig;
import org.bitwisemadness.dragonminezlore.patch.EnemyStatDerivation;
//?}

/**
 * The boss base-stat lookup for the apotheosis LORE variant
 * (dragonminez-apotheosis#8 follow-up, issue #48): the canonical table
 * this repo owns, exposed for the soft reflective call that mod makes
 * ({@code statFor(String)} - the exact signature it probes for).
 *
 * <p>Values derive from the owner-ruled mapping over the canonical
 * power levels - {@code health = 0.5 x PL}, {@code melee = ki = 0.05 x
 * PL} ({@code docs/derived_stats.md} sec. 1) - so the power level stays
 * the single source: the table stores PL and the triple is computed.
 * The classic {@code dragonminez:} rows are the canonical PLs from
 * {@code docs/power_levels.md} (issue #3's delta table), the
 * {@code dmzsparking:} rows are the approved roster PLs (issue #9) -
 * together they serve every id in apotheosis's {@code bossStats.*}
 * table. Ids this repo has no power level for return {@code null},
 * which the caller treats as "use DEFAULT" (the ruled fallback; day-one
 * LORE == DEFAULT for the Sparking roster, differs for the absorbed
 * 23).</p>
 */
public final class BossStatLookup {

    /**
     * Canonical power level per boss entity id
     * ({@code docs/power_levels.md}; see the class javadoc).
     */
    static final Map<String, Double> POWER_LEVELS = Map.ofEntries(
            // --- dragonminez: the classic ladder (issue #3 delta). ---
            Map.entry("dragonminez:saga_raditz", 1500.0D),
            Map.entry("dragonminez:saga_nappa", 4000.0D),
            Map.entry("dragonminez:saga_vegeta", 18000.0D),
            Map.entry("dragonminez:saga_ozaruvegeta", 180000.0D),
            Map.entry("dragonminez:saga_ginyu", 120000.0D),
            Map.entry("dragonminez:saga_frieza_first", 530000.0D),
            Map.entry("dragonminez:saga_frieza_second", 1000000.0D),
            Map.entry("dragonminez:saga_frieza_third", 2000000.0D),
            Map.entry("dragonminez:saga_frieza_base", 3000000.0D),
            Map.entry("dragonminez:saga_frieza_fp", 120000000.0D),
            Map.entry("dragonminez:saga_a17", 320000000.0D),
            Map.entry("dragonminez:saga_a18", 280000000.0D),
            Map.entry("dragonminez:saga_cell_imperfect", 250000000.0D),
            Map.entry("dragonminez:saga_cell_semiperfect", 800000000.0D),
            Map.entry("dragonminez:saga_cell_perfect", 3500000000.0D),
            Map.entry("dragonminez:saga_cell_superperfect", 8000000000.0D),
            Map.entry("dragonminez:saga_vegeta_majin", 12000000000.0D),
            Map.entry("dragonminez:saga_buufat", 16000000000.0D),
            Map.entry("dragonminez:saga_superbuu", 60000000000.0D),
            Map.entry("dragonminez:saga_superbuu_gohan", 150000000000.0D),
            Map.entry("dragonminez:saga_kidbuu", 50000000000.0D),
            Map.entry("dragonminez:saga_broly_lssj", 5000000000.0D),
            Map.entry("dragonminez:saga_super_janemba", 75000000000.0D),
            // --- dmzsparking: the approved #9 roster (issue #9). ---
            Map.entry("dmzsparking:saga_beerus", 1.0e22),
            Map.entry("dmzsparking:saga_goku_black", 9.0e7),
            Map.entry("dmzsparking:saga_goku_black_rose", 9.5e12),
            Map.entry("dmzsparking:saga_zamasu", 7.7e9),
            Map.entry("dmzsparking:saga_zamasu_fused", 9.5e13),
            Map.entry("dmzsparking:saga_zamasu_mutated", 1.3e14),
            Map.entry("dmzsparking:saga_rof_golden_frieza", 1.1e13),
            Map.entry("dmzsparking:saga_hit", 1.0e13),
            Map.entry("dmzsparking:saga_tk_toppo", 5.5e12),
            Map.entry("dmzsparking:saga_tk_toppo_god", 1.05e13),
            Map.entry("dmzsparking:saga_tk_dyspo", 4.0e12),
            Map.entry("dmzsparking:saga_jiren", 1.2e13),
            Map.entry("dmzsparking:saga_jiren_fp", 1.4e13),
            Map.entry("dmzsparking:saga_tk_kefla", 1.2e10),
            Map.entry("dmzsparking:saga_u6_frost", 3.0e9),
            Map.entry("dmzsparking:saga_u9_bergamo", 1.2e9),
            Map.entry("dmzsparking:saga_super_broly", 7.0e13),
            Map.entry("dmzsparking:saga_super_broly_ikari", 1.12e20),
            Map.entry("dmzsparking:saga_super_broly_giant", 1.12e20),
            Map.entry("dmzsparking:saga_super_broly_ssj", 7.0e21),
            Map.entry("dmzsparking:saga_super_broly_lssj", 1.12e25),
            Map.entry("dmzsparking:saga_super_gamma1", 9.5e22),
            Map.entry("dmzsparking:saga_super_gamma2", 9.5e22),
            Map.entry("dmzsparking:saga_super_cell_max", 1.2e25),
            Map.entry("dmzsparking:saga_u6_cabba", 9.0e7),
            Map.entry("dmzsparking:saga_u6_magetta", 3.4e9),
            Map.entry("dmzsparking:saga_u6_botamo", 2.5e7),
            Map.entry("dmzsparking:saga_u9_basil", 8.64e7),
            Map.entry("dmzsparking:saga_u9_lavender", 8.64e7),
            Map.entry("dmzsparking:saga_tk_caulifla", 9.3e7),
            Map.entry("dmzsparking:saga_tk_kale", 3.0e7),
            Map.entry("dmzsparking:saga_u11_kahseral", 1.2e5));

    private BossStatLookup() {
    }

    /**
     * The canonical base triple for a boss entity - the contract
     * dragonminez-apotheosis probes for reflectively.
     *
     * <p>W1 (issue #8): the PL passes through the shared
     * {@code formCompression} curve and the two enemy knobs (owner
     * directive: bosses derive from the same canon table as every
     * other enemy surface) before the triple is computed - the
     * composition point apotheosis calls "base before rarity". The
     * {@code BP = PL} identity holds on the compressed PL, before the
     * knobs (the sanctioned overlay).</p>
     *
     * @param id the boss entity id (e.g. "dmzsparking:saga_jiren_fp")
     * @return [health, melee, ki], or null when this repo has no value
     *         for the id (the caller falls back to its DEFAULT table)
     */
    public static double[] statFor(String id) {
        if (id == null) {
            return null;
        }
        Double powerLevel = POWER_LEVELS.get(id);
        if (powerLevel == null) {
            return null;
        }
        //? if forge {
        return EnemyStatDerivation.derive(powerLevel,
                ServerConfig.formCompression(),
                ServerConfig.enemyTankyMultiplier(),
                ServerConfig.enemyDamageMultiplier());
        //?} else {
        /*return new double[] {
            powerLevel * 0.5D, powerLevel * 0.05D, powerLevel * 0.05D,
        };
        *///?}
    }
}
