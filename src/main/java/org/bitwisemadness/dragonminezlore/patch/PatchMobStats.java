package org.bitwisemadness.dragonminezlore.patch;

//? if forge {
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;
import net.minecraftforge.fml.loading.FMLPaths;
import org.bitwisemadness.dragonminezlore.DragonMineZLore;
import org.bitwisemadness.dragonminezlore.config.ServerConfig;

/**
 * The mob-stat correction category (issue #8 / W1): writes this mod's
 * derived enemy stats - canon PL -> {@code 0.5xPL / 0.05xPL / 0.05xPL}
 * through {@link EnemyStatDerivation} (shared {@code formCompression}
 * ratio, then the {@code enemyTankyMultiplier} /
 * {@code enemyDamageMultiplier} knobs) - into the two layer-2/3
 * surfaces: {@code config/dragonminez/entities.json} (every id in the
 * signed disposition resource, so nothing falls through to a registry
 * default) and the quest/sidequest KILL objectives.
 *
 * <p><b>The disposition resource</b>
 * ({@code data/dragonminez_lore/mob_disposition.json}, 618 entries)
 * carries one row per live id: {@code {pl}} for the 476 ids with a
 * canon or decided power level (derived at patch time), or
 * {@code {keep, src}} for the 142 decided/classification excludes -
 * those keep a registry-stance value (their natural-spawn number; the
 * quest values live in layer 3 and are never touched, which the
 * precedence table in {@code research/w1_rebalance.md} 1.2 confirms is
 * correct: quest-tagged mobs skip layer 2 entirely).</p>
 *
 * <p><b>Contracts honored:</b> the {@code BP = PL} identity holds on
 * every derived triple before the knobs (the knobs are the sanctioned
 * overlay - owner ruling); the owner's "no layer-2/3 rewrite" ruling
 * for decided excludes means keep-values are only ADDED where an id
 * falls through, never over an existing tuned entry; the {@code #}
 * placeholder objectives are disabled by convention and are never
 * patched; and {@code Transform*} values keep their stock per-objective
 * ratio to the base (the mapping of a transform to a separate
 * transformed-entity PL is ambiguous per objective and stays an
 * owner-retune item).</p>
 *
 * <p>Gates: the engine's {@code patchMode} and this category's
 * {@code patchMobStats}. Backup-first through
 * {@link JsonFilePatch#backupOnce}; idempotent.</p>
 */
public final class PatchMobStats implements PatchModule {

    /** The signed disposition resource (618 ids), relative to the classpath. */
    static final String RESOURCE = "/data/dragonminez_lore/mob_disposition.json";

    /** The vanilla defaults resource (owner ruling: Option A), relative to the classpath. */
    static final String VANILLA_RESOURCE =
            "/data/dragonminez_lore/vanilla_defaults.json";

    /** The layer-2 surface, relative to the game dir. */
    static final String ENTITIES_PATH = "config/dragonminez/entities.json";

    /** The layer-3 surfaces, relative to the game dir. */
    static final String QUESTS_PATH = "world/dragonminez/quests";

    /** The sidequest surface, relative to the game dir. */
    static final String SIDEQUESTS_PATH = "world/dragonminez/sidequests";

    /**
     * The known quest-key typo fixed in-pass (owner-approved hygiene
     * list, W1): the id does not exist, so the objective currently
     * spawns nothing; the corrected id carries a signed PL.
     */
    static final Map<String, String> TYPO_FIXES = Map.of(
            "dmzsparking:saga_u2_rozie", "dmzsparking:saga_u2_roasie");

    /**
     * The knob set one apply() resolves once and passes down.
     *
     * @param ratio  the shared {@code formCompression} ratio
     * @param tanky  the enemy health knob
     * @param damage the enemy damage knob
     * @param seen   disposition keys written to entities.json
     * @param questKeys disposition keys written to quest objectives
     */
    record Context(double ratio, double tanky, double damage,
            java.util.Set<String> seen, java.util.Set<String> questSeen) {
    }

    PatchMobStats() {
    }

    @Override
    public void apply() {
        if (!shouldApply()) {
            return;
        }
        Map<String, JsonObject> disposition = loadDisposition();
        if (disposition.isEmpty()) {
            DragonMineZLore.LOGGER.warn("Mob stats not patched: the "
                    + "disposition resource is missing or unreadable");
            return;
        }
        // vanilla defaults (owner ruling: Option A) ride the same
        // lookup; they carry no "pl", so the quest pass ignores them.
        disposition.putAll(loadVanilla());
        Context context = new Context(ServerConfig.formCompression(),
                ServerConfig.enemyTankyMultiplier(),
                ServerConfig.enemyDamageMultiplier(),
                new java.util.HashSet<>(), new java.util.HashSet<>());
        Path gameDir = FMLPaths.GAMEDIR.get();
        patchEntities(gameDir.resolve(ENTITIES_PATH), disposition,
                context);
        patchQuestTree(gameDir.resolve(QUESTS_PATH), disposition,
                context);
        patchQuestTree(gameDir.resolve(SIDEQUESTS_PATH), disposition,
                context);
        report(context, disposition);
    }

    /**
     * The category toggle (issue #8 / W1): off = stock mob stats on
     * every surface.
     *
     * @return whether this category should touch the filesystem
     */
    boolean shouldApply() {
        return ServerConfig.patchMobStats();
    }

    /**
     * Loads the signed disposition resource once per pass.
     *
     * @return {@code "ns:id" -> row} (empty when unreadable)
     */
    static Map<String, JsonObject> loadDisposition() {
        return loadResource(RESOURCE);
    }

    /**
     * Loads the vanilla defaults (owner ruling: Option A) once per pass.
     *
     * @return {@code "minecraft:id" -> row} (empty when unreadable)
     */
    static Map<String, JsonObject> loadVanilla() {
        return loadResource(VANILLA_RESOURCE);
    }

    private static Map<String, JsonObject> loadResource(String path) {
        Map<String, JsonObject> rows = new HashMap<>();
        try (InputStream stream = PatchMobStats.class
                .getResourceAsStream(path)) {
            if (stream == null) {
                return rows;
            }
            String text = new String(stream.readAllBytes(),
                    StandardCharsets.UTF_8);
            JsonObject root = JsonParser.parseString(text)
                    .getAsJsonObject();
            for (Map.Entry<String, JsonElement> entry
                    : root.entrySet()) {
                if (entry.getValue().isJsonObject()) {
                    rows.put(entry.getKey(), entry.getValue()
                            .getAsJsonObject());
                }
            }
        } catch (IOException | RuntimeException failure) {
            DragonMineZLore.LOGGER.warn("Mob stat resource {} is not "
                    + "readable: {}", path, failure.toString());
        }
        return rows;
    }

    private static void patchEntities(Path file,
            Map<String, JsonObject> disposition, Context context) {
        if (!Files.isRegularFile(file)) {
            DragonMineZLore.LOGGER.info("Mob stats not patched: {} is "
                    + "not present yet", file);
            return;
        }
        try {
            JsonFilePatch.apply(file,
                    root -> correctEntities(root, disposition, context));
        } catch (IOException exception) {
            DragonMineZLore.LOGGER.warn("Could not write the mob stats "
                    + "in {}: {}", file, exception.toString());
        } catch (RuntimeException exception) {
            DragonMineZLore.LOGGER.warn("Mob stats left alone in {} - "
                    + "not JSON we understand: {}", file,
                    exception.toString());
        }
    }

    /**
     * The layer-2 correction: every disposition id gets an explicit
     * entry - derived where a PL exists, keep-stance where it is
     * excluded - but an id that already has an entry is only ever
     * RETUNED when it carries a PL (an existing tuned value is never
     * overwritten by a stance guess).
     *
     * @param root        the parsed entities.json
     * @param disposition the signed resource
     * @param context     the knob set
     * @return whether anything changed
     */
    static boolean correctEntities(JsonObject root,
            Map<String, JsonObject> disposition, Context context) {
        JsonObject stats = FormEconomyPatch.child(root,
                "defaultEntityStats");
        if (stats == null) {
            stats = new JsonObject();
            root.add("defaultEntityStats", stats);
        }
        boolean changed = false;
        for (Map.Entry<String, JsonObject> row : disposition.entrySet()) {
            String key = row.getKey();
            JsonObject spec = row.getValue();
            boolean present = stats.has(key);
            context.seen().add(key);
            if (spec.has("pl")) {
                double pl = spec.get("pl").getAsDouble();
                double[] triple = EnemyStatDerivation.derive(pl,
                        context.ratio(), context.tanky(),
                        context.damage());
                changed |= putTriple(stats, key, triple, true);
            } else if (spec.has("vanilla")) {
                // owner ruling (Option A): vanilla keeps its own values
                // (PL := battle power) and joins through the knobs only.
                double[] vanilla = readArray(spec, "vanilla");
                changed |= putTriple(stats, key, EnemyStatDerivation
                        .knobs(vanilla, context.tanky(),
                                context.damage()), true);
            } else if (!present && spec.has("keep")) {
                changed |= putTriple(stats, key, readKeep(spec), true);
            }
        }
        return changed;
    }

    private static double[] readKeep(JsonObject spec) {
        return readArray(spec, "keep");
    }

    private static double[] readArray(JsonObject spec, String field) {
        JsonElement array = spec.get(field);
        double[] values = new double[] {300.0D, 0.0D, 0.0D};
        if (array != null && array.isJsonArray()
                && array.getAsJsonArray().size() == 3) {
            for (int i = 0; i < 3; i++) {
                values[i] = array.getAsJsonArray().get(i).getAsDouble();
            }
        }
        return values;
    }

    private static boolean putTriple(JsonObject stats, String key,
            double[] triple, boolean replace) {
        JsonObject entry;
        JsonElement current = stats.get(key);
        if (current != null && current.isJsonObject()) {
            if (!replace) {
                return false;
            }
            entry = current.getAsJsonObject();
        } else {
            entry = new JsonObject();
            stats.add(key, entry);
        }
        boolean changed = false;
        changed |= putNumber(entry, "health", triple[0]);
        changed |= putNumber(entry, "meleeDamage", triple[1]);
        changed |= putNumber(entry, "kiDamage", triple[2]);
        return changed;
    }

    private static boolean putNumber(JsonObject object, String field,
            double value) {
        JsonElement current = object.get(field);
        if (current != null && current.isJsonPrimitive()) {
            try {
                double existing = current.getAsDouble();
                // relative tolerance: an inexact stock transform
                // ratio drifts by ulps at large magnitudes (the float
                // oscillation the double-boot proof caught).
                double tolerance = Math.max(1.0E-6D,
                        Math.abs(value) * 1.0E-12D);
                if (Math.abs(existing - value) < tolerance) {
                    return false;
                }
            } catch (RuntimeException notANumber) {
                // Fall through: the derived value replaces garbage.
            }
        }
        object.addProperty(field, value);
        return true;
    }

    private static void patchQuestTree(Path dir,
            Map<String, JsonObject> disposition, Context context) {
        if (!Files.isDirectory(dir)) {
            DragonMineZLore.LOGGER.info("Quest mob stats not patched: "
                    + "{} is not present yet", dir);
            return;
        }
        try (Stream<Path> files = Files.walk(dir)) {
            files.filter(Files::isRegularFile)
                    .filter(PatchMobStats::isJson)
                    .forEach(file -> patchQuest(file, disposition,
                            context));
        } catch (IOException exception) {
            DragonMineZLore.LOGGER.warn("Could not read the quest tree "
                    + "at {}: {}", dir, exception.toString());
        }
    }

    private static boolean isJson(Path file) {
        Path name = file.getFileName();
        return name != null && name.toString().endsWith(".json");
    }

    private static void patchQuest(Path file,
            Map<String, JsonObject> disposition, Context context) {
        try {
            JsonFilePatch.apply(file,
                    root -> correctQuest(root, disposition, context));
        } catch (IOException exception) {
            DragonMineZLore.LOGGER.warn("Could not write the quest mob "
                    + "stats in {}: {}", file, exception.toString());
        } catch (RuntimeException exception) {
            DragonMineZLore.LOGGER.warn("Quest mob stats left alone in "
                    + "{} - not JSON we understand: {}", file,
                    exception.toString());
        }
    }

    /**
     * The layer-3 correction: every spawned KILL objective whose entity
     * has a signed PL gets the derived triple (added when the objective
     * was statless - a statless quest spawn is a registry straggler the
     * acceptance forbids); excluded ids are never rewritten; the {@code
     * #} placeholders stay disabled; the known typo id is corrected.
     * {@code Transform*} keeps its stock ratio to the objective's own
     * base (read before the overwrite).
     *
     * @param root        the parsed quest file
     * @param disposition the signed resource
     * @param context     the knob set
     * @return whether anything changed
     */
    static boolean correctQuest(JsonObject root,
            Map<String, JsonObject> disposition, Context context) {
        JsonElement objectives = root.get("objectives");
        if (objectives == null || !objectives.isJsonArray()) {
            return false;
        }
        boolean changed = false;
        for (JsonElement element : objectives.getAsJsonArray()) {
            if (!element.isJsonObject()) {
                continue;
            }
            JsonObject objective = element.getAsJsonObject();
            JsonElement entityValue = objective.get("entity");
            if (entityValue == null || !entityValue.isJsonPrimitive()) {
                continue;
            }
            String entity = entityValue.getAsString();
            if (entity.startsWith("#")) {
                continue;
            }
            String fixed = TYPO_FIXES.get(entity);
            if (fixed != null) {
                DragonMineZLore.LOGGER.info("Quest hygiene: corrected "
                        + "the entity typo {} -> {}", entity, fixed);
                objective.addProperty("entity", fixed);
                entity = fixed;
                changed = true;
            }
            JsonObject spec = disposition.get(entity);
            if (spec == null || !spec.has("pl")) {
                continue;
            }
            boolean spawns = "KILL".equalsIgnoreCase(
                    FormEconomyPatch.text(objective, "type"))
                    || objective.has("health");
            if (!spawns) {
                continue;
            }
            double pl = spec.get("pl").getAsDouble();
            double[] triple = EnemyStatDerivation.derive(pl,
                    context.ratio(), context.tanky(),
                    context.damage());
            // stock values first: the transform ratio reads them
            double stockHealth = number(objective, "health");
            double stockMelee = number(objective, "meleeDamage");
            double stockKi = number(objective, "kiDamage");
            double stockTransformHealth = number(objective,
                    "TransformHealth");
            double stockTransformMelee = number(objective,
                    "TransformMeleeDamage");
            double stockTransformKi = number(objective,
                    "TransformKiDamage");
            changed |= putNumber(objective, "health", triple[0]);
            changed |= putNumber(objective, "meleeDamage", triple[1]);
            changed |= putNumber(objective, "kiDamage", triple[2]);
            if (Double.isFinite(stockTransformHealth)) {
                changed |= putNumber(objective, "TransformHealth",
                        EnemyStatDerivation.transformed(triple[0],
                                stockHealth, stockTransformHealth));
            }
            if (Double.isFinite(stockTransformMelee)) {
                changed |= putNumber(objective, "TransformMeleeDamage",
                        EnemyStatDerivation.transformed(triple[1],
                                stockMelee, stockTransformMelee));
            }
            if (Double.isFinite(stockTransformKi)) {
                changed |= putNumber(objective, "TransformKiDamage",
                        EnemyStatDerivation.transformed(triple[2],
                                stockKi, stockTransformKi));
            }
            context.questSeen().add(entity);
        }
        return changed;
    }

    private static double number(JsonObject object, String field) {
        JsonElement value = object.get(field);
        if (value == null || !value.isJsonPrimitive()) {
            return Double.NaN;
        }
        try {
            return value.getAsDouble();
        } catch (RuntimeException notANumber) {
            return Double.NaN;
        }
    }

    private static void report(Context context,
            Map<String, JsonObject> disposition) {
        int missing = 0;
        for (String key : disposition.keySet()) {
            if (!context.seen().contains(key)) {
                missing++;
            }
        }
        DragonMineZLore.LOGGER.info("Mob stats: {} entities written, "
                + "{} quest objectives derived, {} disposition ids not "
                + "seen in entities.json, {} knob (tanky {} / damage {}), "
                + "compression {}", context.seen().size(),
                context.questSeen().size(), missing,
                ServerConfig.patchMobStats() ? "on" : "off",
                context.tanky(), context.damage(), context.ratio());
    }
}
//?}
