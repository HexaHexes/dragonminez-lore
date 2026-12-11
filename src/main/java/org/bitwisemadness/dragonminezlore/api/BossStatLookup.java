package org.bitwisemadness.dragonminezlore.api;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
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
 * <p>W3.1 (apotheosis#3, owner rulings): the table is the <b>signed
 * disposition itself</b> - a rule, not a hard-coded id list, so a
 * future roster addition can never silently miss the table. Every id
 * with a signed {@code pl} row is served (all 81 boss ids are, plus
 * any future addition); ids with no row return {@code null} and the
 * caller falls back to DEFAULT. The one owner-ruled boss-surface
 * override ({@link #BOSS_OVERRIDES}) ships alongside its mob row as
 * <b>both boss variants</b> - {@link #variantsFor(String)} returns
 * them, primary first, and {@link #statFor(String)} serves the
 * primary.</p>
 *
 * <p>Values derive from the owner-ruled mapping over the canonical
 * power levels - {@code health = 0.5 x PL}, {@code melee = ki = 0.05 x
 * PL} with half-up rounding ({@code docs/derived_stats.md} sec. 1) - so
 * the power level stays the single source: the table stores PL and the
 * triple is computed.</p>
 */
public final class BossStatLookup {

    /**
     * Owner-ruled boss-surface PL overrides (apotheosis#3 ruling:
     * "add both as boss variants"): ids whose canonical boss PL differs
     * from the mob row. The primary serves {@link #statFor}; the mob
     * row ships alongside via {@link #variantsFor}.
     */
    static final Map<String, Double> BOSS_OVERRIDES = Map.of(
            "dragonminez:saga_broly_lssj", 5.0e9);

    /** The signed disposition resource, relative to the classpath. */
    private static final String DISPOSITION =
            "/data/dragonminez_lore/mob_disposition.json";

    /** The signed PL per id, loaded once (the resource is immutable). */
    private static volatile Map<String, Double> powerLevels;

    private BossStatLookup() {
    }

    /**
     * The canonical power level for a boss id - the owner override
     * first, else the signed disposition's {@code pl} row.
     *
     * @param id the boss entity id, or null
     * @return the canonical PL, or null when this repo has no value
     */
    public static Double powerLevelFor(String id) {
        if (id == null) {
            return null;
        }
        Double override = BOSS_OVERRIDES.get(id);
        return override != null ? override : powerLevels().get(id);
    }

    /**
     * Every canonical power level for a boss id - primary first. Ids
     * with an override and a differing mob row return both (the
     * owner's "both as boss variants" ruling); everything else returns
     * its single signed PL.
     *
     * @param id the boss entity id, or null
     * @return the variant PLs, empty when this repo has no value
     */
    public static List<Double> variantsFor(String id) {
        if (id == null) {
            return List.of();
        }
        Double override = BOSS_OVERRIDES.get(id);
        Double row = powerLevels().get(id);
        if (override == null) {
            return row == null ? List.of() : List.of(row);
        }
        if (row == null || row.doubleValue() == override.doubleValue()) {
            return List.of(override);
        }
        return List.of(override, row);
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
        Double powerLevel = powerLevelFor(id);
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

    /**
     * The signed PL per id from {@code mob_disposition.json} (loaded
     * once; rows without a {@code pl} - keep-stance rows - are not
     * power levels and are skipped).
     *
     * @return {@code "ns:id" -> PL}, empty when unreadable
     */
    private static Map<String, Double> powerLevels() {
        Map<String, Double> cached = powerLevels;
        if (cached != null) {
            return cached;
        }
        Map<String, Double> loaded = new HashMap<>();
        try (InputStream stream = BossStatLookup.class
                .getResourceAsStream(DISPOSITION)) {
            if (stream != null) {
                String text = new String(stream.readAllBytes(),
                        StandardCharsets.UTF_8);
                JsonObject root = JsonParser.parseString(text)
                        .getAsJsonObject();
                for (Map.Entry<String, JsonElement> entry
                        : root.entrySet()) {
                    JsonElement row = entry.getValue();
                    if (row.isJsonObject() && row.getAsJsonObject()
                            .has("pl")) {
                        loaded.put(entry.getKey(), row.getAsJsonObject()
                                .get("pl").getAsDouble());
                    }
                }
            }
        } catch (IOException | RuntimeException failure) {
            // An empty table makes every id fall back to DEFAULT.
        }
        powerLevels = loaded;
        return loaded;
    }
}
