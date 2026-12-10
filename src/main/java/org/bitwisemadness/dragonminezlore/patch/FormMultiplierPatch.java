package org.bitwisemadness.dragonminezlore.patch;

//? if forge {
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraftforge.fml.loading.FMLPaths;
import org.bitwisemadness.dragonminezlore.DragonMineZLore;
import org.bitwisemadness.dragonminezlore.config.ServerConfig;

/**
 * The canon form-multiplier correction category (issue #53): writes this
 * mod's signed 122-row table - the owner's approved canon jumps - into
 * every form's {@code strMultiplier / skpMultiplier / defMultiplier /
 * pwrMultiplier}, locks {@code vitMultiplier} and {@code eneMultiplier}
 * to 1.0, and applies the tuning knobs: {@code formMaxMastery},
 * {@code formStartPercent} + per-form overrides,
 * {@code formMaxDeviationPercent}, {@code formCompression}, plus the
 * mastery economy - {@code formUnlockMastery} (the next-form unlock
 * gate), {@code formStackMastery} (the stacking gate) and
 * {@code formInheritMasteryPercent} (the shareMastery rate on donors,
 * with the owner's SSB ruling: Perfected and Evolution both inherit
 * from Blue).
 *
 * <p><b>The signed table.</b> Every target comes from the issue #53
 * signed table: official section-11 rows, PL-ratio derivations, parity
 * line-ranks and slot assignments, plus the owner's band rulings (LB =
 * SSJB + step, E/P and MUI against the LB + kaioken anchor). Independent
 * targets are compressed by {@code formCompression}; band members are
 * recomputed from their compressed anchors through their signed ratios
 * (steps x23/20, E/P x20/23, MUI x26/23 over LB + kaioken x20) so every
 * deviation relation stays exact at any ratio and the band guard can
 * never fail on a value this patch wrote itself.</p>
 *
 * <p><b>Ordering.</b> This module runs last in {@link LorePatcher}'s
 * list - the single writer of the four stat fields after
 * {@link DaimaLimitBreakerPatch} has inserted the [D] Limit Breaker and
 * {@link FormEconomyPatch} has written its mastery family, so issue
 * #33's 2850 stands only while {@code patchFormMultipliers} is off.</p>
 *
 * <p>Gates: the engine's {@code patchMode} and this category's
 * {@code patchFormMultipliers}. Backup-first through
 * {@link JsonFilePatch#backupOnce}; idempotent - a form whose values all
 * stand is never rewritten. Forms absent from the signed table keep
 * stock values and are reported; table entries absent from the files are
 * reported at info.</p>
 */
public final class FormMultiplierPatch implements PatchModule {

    /** The forms trees, relative to the game dir. */
    private static final String RACES_PATH = "config/dragonminez/races";

    /** The global (stack) forms tree, relative to the game dir. */
    private static final String STACKS_PATH = "config/dragonminez/forms";

    /** The compression anchor: SSJ3's x400 - nothing at or below moves. */
    static final double ANCHOR_TARGET = 400.0D;

    /** The compression span top: the divine band (highest independent target). */
    static final double SPAN_TOP = 1000000.0D;

    private static final double LOG_ANCHOR = Math.log10(ANCHOR_TARGET);

    private static final double SPAN = Math.log10(SPAN_TOP) - LOG_ANCHOR;

    /** Distance kept between doubles when deciding a value already stands. */
    private static final double EPSILON = 1.0E-6D;

    /**
     * One signed row: the target, the kaioken-flat flag, and - for band
     * members - the anchor key plus the signed ratio (value = anchor x
     * kk x num/den). Independent rows carry a null anchor.
     *
     * @param target the signed mastery-1000 cap target
     * @param flat   whether the form is kaioken-flat (no mastery curve)
     * @param anchor the band anchor's key, or null for independent rows
     * @param kk     the kaioken multiplier inside the anchor (1 or 20)
     * @param num    the signed ratio numerator
     * @param den    the signed ratio denominator
     */
    record Spec(double target, boolean flat, String anchor, int kk,
            int num, int den) {

        /**
         * @return whether this row derives from a band anchor
         */
        boolean derived() {
            return anchor != null;
        }
    }

    /**
     * One form's resolved start: the mastery-0 config value and the
     * maxStatsMultiplier that lands the cap on the target.
     *
     * @param config     the mastery-0 value written to the four fields
     * @param maxStats   the maxStatsMultiplier (1.0 = flat)
     */
    record Start(double config, double maxStats) {
    }

    /**
     * The knob set one apply() resolves once and passes down.
     *
     * @param values       resolved (compressed) target per signed key
     * @param overrides    per-form start percent overrides
     * @param startPercent the global start percent
     * @param maxMastery   the mastery cap to write (<= 0 = leave stock)
     * @param unlockMastery the next-form unlock gate, percent of the arc
     * @param stackMastery the stacking gate, percent of the arc
     * @param inheritPercent the mastery inheritance rate in percent
     * @param seen         signed keys found in the live files
     * @param unknown      live form keys with no signed target
     */
    record Context(Map<String, Double> values,
            Map<String, Integer> overrides, int startPercent, int maxMastery,
            int unlockMastery, int stackMastery, int inheritPercent,
            Set<String> seen, Set<String> unknown) {
    }

    /**
     * The owner's SSB ruling (issue #53): Perfected and Evolution are two
     * sides of the same coin - both inherit from Super Saiyan Blue, and
     * Perfected no longer feeds Evolution (the unlock chain is untouched).
     */
    private static final Map<String, List<String>> SHARE_SPEC = Map.of(
            "saiyan/godforms.supersaiyanblue",
            List.of("godforms.supersaiyanblueperfected",
                    "godforms.supersaiyanblueevolved"),
            "saiyan/godforms.supersaiyanblueperfected", List.of(),
            "saiyan/godforms.supersaiyanblueevolved", List.of());

    /**
     * The signed issue #53 table: {@code race/group.form -> row} for
     * racial forms (group names like {@code superforms} and
     * {@code legendaryforms} repeat across races, so the race
     * qualifies them) and {@code group.form} for the global tree (122
     * entries).
     */
    static final Map<String, Spec> TABLE = new LinkedHashMap<>();

    static {
        // saiyan - official rows, PL derivations and the owner's band
        put("saiyan/ssgrades.supersaiyan", 50.0D);
        put("saiyan/ssgrades.supersaiyangrade2", 75.0D);
        put("saiyan/ssgrades.supersaiyangrade3", 150.0D);
        put("saiyan/supersaiyan.supersaiyanmastered", 50.0D);
        put("saiyan/supersaiyan.supersaiyan2", 100.0D);
        put("saiyan/supersaiyan.supersaiyan3", 400.0D);
        put("saiyan/supersaiyan.supersaiyan4", 20000.0D);
        derive("saiyan/supersaiyan.supersaiyan4daimalb",
                "saiyan/godforms.supersaiyanblue", 1, 23, 20);
        put("saiyan/oozaru.oozaru", 10.0D);
        put("saiyan/oozaru.goldenoozaru", 4000.0D);
        put("saiyan/oozaru.supersaiyan4", 20000.0D);
        derive("saiyan/oozaru.supersaiyan4lb",
                "saiyan/godforms.supersaiyanblue", 1, 23, 20);
        put("saiyan/godritual.supersaiyangodritual", 20000.0D);
        put("saiyan/godforms.supersaiyangod", 20000.0D);
        put("saiyan/godforms.supersaiyanblue", 1000000.0D);
        derive("saiyan/godforms.supersaiyanblueperfected",
                "saiyan/supersaiyan.supersaiyan4daimalb", 20, 20, 23);
        derive("saiyan/godforms.supersaiyanblueevolved",
                "saiyan/supersaiyan.supersaiyan4daimalb", 20, 20, 23);
        put("saiyan/evildivineforms.supersaiyanrose", 20000.0D);
        put("saiyan/evildivineforms.supersaiyanroseevolved", 1000000.0D);
        put("saiyan/evildivineforms.supersaiyanrose3", 1000000.0D);
        put("saiyan/evildivineforms.supersaiyanrosefullpower", 1000000.0D);
        put("saiyan/legendaryforms.ikari", 50.0D);
        put("saiyan/legendaryforms.ssjhybrid", 100.0D);
        put("saiyan/legendaryforms.ssjfullpower", 400.0D);
        put("saiyan/legendaryforms.ssjlegendary3", 20000.0D);
        put("saiyan/legendaryforms.ssjlegendary4", 1000000.0D);
        put("saiyan/beastforms.beast", 1000000.0D);
        put("saiyan/falseform.falsesupersaiyan", 50.0D);

        // frostdemon - parity line-ranks
        put("frostdemon/evolutionforms.second", 50.0D);
        put("frostdemon/evolutionforms.third", 100.0D);
        put("frostdemon/evolutionforms.final", 400.0D);
        put("frostdemon/evolutionforms.fullpower", 20000.0D);
        put("frostdemon/evolutionforms.fifth", 1000000.0D);
        put("frostdemon/legendaryforms.mecha", 50.0D);
        put("frostdemon/legendaryforms.metal", 100.0D);
        put("frostdemon/legendaryforms.metalcore", 1000000.0D);

        // bioandroid - parity line-ranks and tier-name slots
        put("bioandroid/bioevolution.semiperfect", 50.0D);
        put("bioandroid/bioevolution.perfect", 100.0D);
        put("bioandroid/bioevolution.superperfect", 400.0D);
        put("bioandroid/bioevolution.ultraperfect", 1000000.0D);
        put("bioandroid/biogodforms.perfectgod", 20000.0D);
        put("bioandroid/biogodforms.perfectblue", 1000000.0D);
        put("bioandroid/cellmax.corruptedgiant", 1000000.0D);
        put("bioandroid/legendaryforms.xeno", 50.0D);
        put("bioandroid/legendaryforms.xenofp", 100.0D);
        put("bioandroid/legendaryforms.xenomax", 1000000.0D);

        // namekian - identity slots and parity ranks
        put("namekian/superforms.fullpower", 50.0D);
        put("namekian/superforms.supernamekian", 1000000.0D);
        put("namekian/legendaryforms.evilnamek", 50.0D);
        put("namekian/legendaryforms.evilgiantnamek", 100.0D);
        put("namekian/legendaryforms.buffednamek", 1000000.0D);
        put("namekian/divineforms.potentialunleashed", 1125.0D);
        put("namekian/divineforms.golden", 1000000.0D);
        derive("namekian/divineforms.awakenedgoldengiant",
                "namekian/divineforms.golden", 1, 23, 20);
        put("namekian/divineforms.supernamekiangod", 1000000.0D);

        // majin - parity line-ranks
        put("majin/pureforms.evil", 50.0D);
        put("majin/pureforms.super", 100.0D);
        put("majin/pureforms.ultra", 20000.0D);
        put("majin/pureforms.kid", 1000000.0D);
        put("majin/shapeup.shapeup", 50.0D);
        put("majin/legendaryforms.innocencedemon", 50.0D);
        put("majin/legendaryforms.giantinnocencedemon", 100.0D);
        put("majin/legendaryforms.superdemon", 1000000.0D);
        put("majin/supremekai.kaiawakening", 50.0D);
        put("majin/supremekai.grandsupremekai", 1000000.0D);

        // human - parity line-ranks and tier-name slots
        put("human/superforms.buffed", 50.0D);
        put("human/superforms.fullpower", 100.0D);
        put("human/superforms.overdrive", 400.0D);
        put("human/superforms.solaris", 1000000.0D);
        put("human/legendaryforms.shiyoken", 50.0D);
        put("human/legendaryforms.shin_shiyoken", 100.0D);
        put("human/legendaryforms.chou_shiyoken", 1000000.0D);
        put("human/androidforms.androidbase", 50.0D);
        put("human/androidforms.superandroid", 100.0D);
        put("human/androidforms.fusedandroid", 1000000.0D);
        put("human/godclass.godclass", 20000.0D);
        put("human/godclass.supergodclass", 1000000.0D);
        put("human/hellfusion.hellfusion", 50.0D);
        put("human/hellfusion.furtherevolution", 100.0D);
        put("human/hellfusion.ultimateandroid", 1000000.0D);
        put("human/majincells.trueform", 50.0D);
        put("human/majincells.ravenous", 100.0D);
        put("human/majincells.connoisseur", 400.0D);
        put("human/majincells.soullink", 20000.0D);
        put("human/majincells.perfectfeast", 1000000.0D);
        put("human/majuubstyle.awakened", 20000.0D);

        // glind - parity line-ranks
        put("glind/kaioshinforms.consecrated", 50.0D);
        put("glind/kaioshinforms.kibitokai", 100.0D);
        put("glind/kaioshinforms.halo", 1000000.0D);
        put("glind/legendaryforms.transcended", 50.0D);
        put("glind/legendaryforms.darkking", 100.0D);
        put("glind/legendaryforms.timepower_darkking", 400.0D);
        put("glind/legendaryforms.timepower_realmoflight", 1000000.0D);
        put("glind/superforms.buffed", 50.0D);
        put("glind/superforms.outofcontrol", 100.0D);
        put("glind/superforms.super", 400.0D);
        put("glind/superforms.absorption", 20000.0D);
        put("glind/superforms.trueform", 1000000.0D);

        // global / stack forms - official kaioken, states and slots
        flat("kaioken.x2", 2.0D);
        flat("kaioken.x3", 3.0D);
        flat("kaioken.x4", 4.0D);
        flat("kaioken.x10", 10.0D);
        flat("kaioken.x20", 20.0D);
        derive("ultrainstinct.sign", "saiyan/godforms.supersaiyanblue",
                1, 23, 20);
        derive("ultrainstinct.mastered",
                "saiyan/supersaiyan.supersaiyan4daimalb", 20, 26, 23);
        derive("ultraego.sign", "saiyan/godforms.supersaiyanblue",
                1, 23, 20);
        derive("ultraego.mastered",
                "saiyan/supersaiyan.supersaiyan4daimalb", 20, 26, 23);
        put("ultimate.ultimate", 1125.0D);
        put("godkienhancement.controlled", 20000.0D);
        put("godkienhancement.rage", 20000.0D);
        put("godkienhancement.primalgod", 20000.0D);
        put("godkienhancement.awakenedheir", 20000.0D);
        put("godkienhancement.stolendivinity", 20000.0D);
        put("giant.giant", 10.0D);
        put("mimicry.mimicry", 10.0D);
        put("overclock.overclock", 10.0D);
        put("friezabiodata.goldenbioandroid", 1000000.0D);
        derive("friezabiodata.blackbioandroid",
                "friezabiodata.goldenbioandroid", 1, 23, 20);
        put("piccolobiodata.orangebioandroid", 1000000.0D);
        derive("piccolobiodata.orangegiantbioandroid",
                "piccolobiodata.orangebioandroid", 1, 23, 20);
        put("frostgodforms.golden", 1000000.0D);
        derive("frostgodforms.black", "frostgodforms.golden", 1, 23, 20);
    }

    FormMultiplierPatch() {
    }

    private static void put(String key, double target) {
        TABLE.put(key, new Spec(target, false, null, 1, 1, 1));
    }

    private static void flat(String key, double target) {
        TABLE.put(key, new Spec(target, true, null, 1, 1, 1));
    }

    private static void derive(String key, String anchor, int kk, int num,
            int den) {
        TABLE.put(key, new Spec(0.0D, false, anchor, kk, num, den));
    }

    @Override
    public void apply() {
        if (!shouldApply()) {
            return;
        }
        double ratio = ServerConfig.formCompression();
        Map<String, Double> values = resolveValues(ratio);
        for (String warning : deviationWarnings(
                ServerConfig.formMaxDeviationPercent())) {
            DragonMineZLore.LOGGER.warn("Form multiplier band: {}", warning);
        }
        Context context = new Context(values,
                ServerConfig.formStartOverrides(),
                ServerConfig.formStartPercent(), ServerConfig.formMaxMastery(),
                ServerConfig.formUnlockMastery(),
                ServerConfig.formStackMastery(),
                ServerConfig.formInheritMasteryPercent(),
                new HashSet<>(), new HashSet<>());
        Path gameDir = FMLPaths.GAMEDIR.get();
        patchStacks(gameDir.resolve(STACKS_PATH), context);
        patchRaces(gameDir.resolve(RACES_PATH), context);
        if (!context.seen().isEmpty()) {
            reportAbsent(context);
        }
        DragonMineZLore.LOGGER.info("Canon form multipliers: {} of {} signed "
                + "targets written (compression {}, start {}%, maxMastery {})",
                context.seen().size(), TABLE.size(), ratio,
                context.startPercent(), context.maxMastery());
    }

    /**
     * The category toggle (issue #53): off means stock DMZ multipliers
     * everywhere (issue #33's 2850 Limit Breaker values then stand).
     *
     * @return whether this category should touch the filesystem
     */
    boolean shouldApply() {
        return ServerConfig.patchFormMultipliers();
    }

    /**
     * Resolves every signed target: independent rows through the
     * compression curve, band members from their compressed anchors.
     *
     * @param ratio the compression ratio (1.0 = exact signed values)
     * @return the resolved target per signed key
     */
    static Map<String, Double> resolveValues(double ratio) {
        Map<String, Double> resolved = new HashMap<>();
        for (Map.Entry<String, Spec> entry : TABLE.entrySet()) {
            if (!entry.getValue().derived()) {
                resolved.put(entry.getKey(),
                        compress(entry.getValue().target(), ratio));
            }
        }
        for (String key : TABLE.keySet()) {
            resolveDerived(key, resolved);
        }
        return resolved;
    }

    private static double resolveDerived(String key,
            Map<String, Double> resolved) {
        Double already = resolved.get(key);
        if (already != null) {
            return already;
        }
        Spec spec = TABLE.get(key);
        if (spec == null || !spec.derived()) {
            DragonMineZLore.LOGGER.warn("Canon form multiplier: band member "
                    + "{} has no anchor - left alone", key);
            return Double.NaN;
        }
        double anchor = resolveDerived(spec.anchor(), resolved);
        double value = anchor * spec.kk() * spec.num() / spec.den();
        resolved.put(key, value);
        return value;
    }

    /**
     * The non-linear ladder compression (owner ruling): targets at or
     * below SSJ3 never move, and above it the log-gap shrinks by the
     * quadratic ramp {@code t - (1-r) t^2} - slope 1 just above the
     * anchor, compression growing toward the top. {@code r = 1} is the
     * exact signed identity.
     *
     * @param target the independent signed target
     * @param ratio  the compression ratio (0.5 - 2.0)
     * @return the compressed target
     */
    static double compress(double target, double ratio) {
        if (ratio == 1.0D || target <= ANCHOR_TARGET) {
            return target;
        }
        double t = (Math.log10(target) - LOG_ANCHOR) / SPAN;
        double h = t - (1.0D - ratio) * t * t;
        return Math.pow(10.0D, LOG_ANCHOR + SPAN * h);
    }

    /**
     * The start resolution: the mastery-0 config and the maxStats that
     * lands the cap on the target. Flat forms ignore the percent, and a
     * config the engine's {@code <= 1} mastery gate would swallow goes
     * flat at the target (the only way to reach it).
     *
     * @param target the resolved target
     * @param flat   whether the form is kaioken-flat
     * @param percent the start percent (1 - 100)
     * @return the config and maxStatsMultiplier to write
     */
    static Start startFor(double target, boolean flat, int percent) {
        if (flat) {
            return new Start(target, 1.0D);
        }
        double config = target * percent / 100.0D;
        if (config <= 1.0D) {
            return new Start(target, 1.0D);
        }
        return new Start(config, 100.0D / percent);
    }

    /**
     * The band guard (pure, unit-tested): every signed ratio's deviation
     * from its anchor, checked against the knob. Ratios are constants of
     * the signed table, so the verdict never depends on compression.
     *
     * @param maxPercent the allowed deviation (<= 0 skips the check)
     * @return one warning per violating band relation
     */
    static List<String> deviationWarnings(int maxPercent) {
        List<String> warnings = new ArrayList<>();
        if (maxPercent <= 0) {
            return warnings;
        }
        for (Map.Entry<String, Spec> entry : TABLE.entrySet()) {
            Spec spec = entry.getValue();
            if (!spec.derived()) {
                continue;
            }
            double deviation = Math.abs(
                    (double) spec.num() / spec.den() - 1.0D) * 100.0D;
            if (deviation > maxPercent + 1.0E-9D) {
                warnings.add(entry.getKey() + " sits " + deviation
                        + "% from its anchor (max " + maxPercent + "%)");
            }
        }
        return warnings;
    }

    private static void patchRaces(Path racesDir, Context context) {
        if (!Files.isDirectory(racesDir)) {
            DragonMineZLore.LOGGER.info("Canon form multipliers not applied: "
                    + "{} is not present yet", racesDir);
            return;
        }
        try (Stream<Path> races = Files.list(racesDir)) {
            races.filter(Files::isDirectory).forEach(race -> {
                Path forms = race.resolve("forms");
                Path name = race.getFileName();
                if (Files.isDirectory(forms) && name != null) {
                    patchFiles(forms, name.toString(), context);
                }
            });
        } catch (IOException exception) {
            DragonMineZLore.LOGGER.warn("Could not read the races tree for "
                    + "the form multipliers: {}", exception.toString());
        }
    }

    private static void patchStacks(Path stacksDir, Context context) {
        if (Files.isDirectory(stacksDir)) {
            patchFiles(stacksDir, "", context);
        }
    }

    private static void patchFiles(Path dir, String race, Context context) {
        try (Stream<Path> files = Files.list(dir)) {
            files.filter(FormMultiplierPatch::isJson).forEach(
                    file -> patchFile(file, race, context));
        } catch (IOException exception) {
            DragonMineZLore.LOGGER.warn("Could not patch the form "
                    + "multipliers in {}: {}", dir, exception.toString());
        }
    }

    private static boolean isJson(Path file) {
        Path name = file.getFileName();
        return name != null && name.toString().endsWith(".json");
    }

    private static void patchFile(Path file, String race, Context context) {
        try {
            JsonFilePatch.apply(file,
                    root -> correct(root, race, context));
        } catch (IOException exception) {
            DragonMineZLore.LOGGER.warn("Could not write the canon form "
                    + "multipliers in {}: {}", file, exception.toString());
        } catch (RuntimeException exception) {
            DragonMineZLore.LOGGER.warn("Form multipliers left alone in {} - "
                    + "not JSON we understand: {}", file,
                    exception.toString());
        }
    }

    /**
     * The correction: every signed form in this file gets its four stat
     * fields, the start/maxStats pair, the vit/ene lock and the mastery
     * cap. Unsigned forms keep stock values and are recorded.
     *
     * @param root    the parsed form file
     * @param context the resolved knob set
     * @return whether anything changed
     */
    static boolean correct(JsonObject root, Context context) {
        return correct(root, "", context);
    }

    /**
     * The correction for one form file: every signed form in this file
     * gets its four stat fields, the start/maxStats pair, the vit/ene
     * lock, the mastery cap and the mastery economy writes. Unsigned
     * forms keep stock values and are recorded.
     *
     * @param root    the parsed form file
     * @param race    the race directory name ("" for the global tree) -
     *                group names like {@code superforms} repeat across
     *                races, so the race qualifies the table key
     * @param context the resolved knob set
     * @return whether anything changed
     */
    static boolean correct(JsonObject root, String race, Context context) {
        String group = FormEconomyPatch.groupName(root);
        JsonObject forms = FormEconomyPatch.child(root, "forms");
        if (group == null || forms == null) {
            return false;
        }
        boolean changed = false;
        for (Map.Entry<String, JsonElement> entry : forms.entrySet()) {
            if (!entry.getValue().isJsonObject()) {
                continue;
            }
            JsonObject form = entry.getValue().getAsJsonObject();
            String plain = group + "." + entry.getKey();
            String key = race.isEmpty() ? plain : race + "/" + plain;
            Spec spec = TABLE.get(key);
            if (spec == null) {
                context.unknown().add(key);
                continue;
            }
            context.seen().add(key);
            changed |= correctForm(form, key, plain, spec, context);
        }
        return changed;
    }

    private static boolean correctForm(JsonObject form, String key,
            String plainKey, Spec spec, Context context) {
        Double target = context.values().get(key);
        if (target == null || Double.isNaN(target)) {
            DragonMineZLore.LOGGER.warn("Canon form multiplier: {} has no "
                    + "resolved target - left alone", key);
            return false;
        }
        int percent = resolveStartPercent(plainKey, key, context);
        Start start = startFor(target, spec.flat(), percent);
        boolean changed = put(form, "strMultiplier", start.config());
        changed |= put(form, "skpMultiplier", start.config());
        changed |= put(form, "defMultiplier", start.config());
        changed |= put(form, "pwrMultiplier", start.config());
        changed |= put(form, "maxStatsMultiplier", start.maxStats());
        changed |= put(form, "vitMultiplier", 1.0D);
        changed |= put(form, "eneMultiplier", 1.0D);
        if (context.maxMastery() > 0) {
            changed |= put(form, "maxMastery", context.maxMastery());
        }
        Double arc = number(form, "maxMastery");
        if (context.unlockMastery() > 0 && arc != null && arc > 0.0D) {
            changed |= put(form, "unlockOnMastery",
                    context.unlockMastery() * arc / 100.0D);
        }
        Double stackGate = number(form, "stackOnMastery");
        if (context.stackMastery() > 0 && stackGate != null
                && stackGate > 0.0D && arc != null && arc > 0.0D) {
            changed |= put(form, "stackOnMastery",
                    context.stackMastery() * arc / 100.0D);
        }
        changed |= correctShareSpec(key, form);
        if (context.inheritPercent() > 0 && sharesTo(form)) {
            changed |= put(form, "shareMasteryMultiplier",
                    context.inheritPercent() / 100.0D);
        }
        return changed;
    }

    /**
     * The owner's SSB inheritance spec, written exactly (issue #53):
     * Blue feeds both children, Perfected feeds nobody.
     *
     * @param key  {@code group.form}
     * @param form one form's JSON object
     * @return whether anything changed
     */
    private static boolean correctShareSpec(String key, JsonObject form) {
        List<String> spec = SHARE_SPEC.get(key);
        if (spec == null) {
            return false;
        }
        JsonElement current = form.get("shareMasteryWith");
        if (current != null && current.isJsonArray()
                && sameList(current.getAsJsonArray(), spec)) {
            return false;
        }
        JsonArray expected = new JsonArray();
        spec.forEach(expected::add);
        form.add("shareMasteryWith", expected);
        return true;
    }

    private static boolean sameList(JsonArray current, List<String> spec) {
        if (current.size() != spec.size()) {
            return false;
        }
        for (int index = 0; index < spec.size(); index++) {
            JsonElement element = current.get(index);
            if (!element.isJsonPrimitive()
                    || !spec.get(index).equals(element.getAsString())) {
                return false;
            }
        }
        return true;
    }

    /**
     * @param form one form's JSON object
     * @return whether the form donates mastery (a non-empty
     *         {@code shareMasteryWith} list)
     */
    private static boolean sharesTo(JsonObject form) {
        JsonElement list = form.get("shareMasteryWith");
        return list != null && list.isJsonArray()
                && list.getAsJsonArray().size() > 0;
    }

    /**
     * @param form  one form's JSON object
     * @param field the numeric field
     * @return the value, or null when absent or not a number
     */
    private static Double number(JsonObject form, String field) {
        JsonElement value = form.get(field);
        if (value == null || !value.isJsonPrimitive()) {
            return null;
        }
        try {
            return value.getAsDouble();
        } catch (RuntimeException notANumber) {
            return null;
        }
    }

    /**
     * The start percent for one form: the owner's override by plain
     * {@code group.form} id (the config format), the race-qualified
     * table key accepted too, else the global knob.
     *
     * @param plainKey {@code group.form}
     * @param key      the qualified table key
     * @param context  the knob set
     * @return the start percent to apply
     */
    private static int resolveStartPercent(String plainKey, String key,
            Context context) {
        Integer override = context.overrides().get(plainKey);
        if (override == null) {
            override = context.overrides().get(key);
        }
        return override != null ? override : context.startPercent();
    }

    private static boolean put(JsonObject form, String field, double value) {
        JsonElement current = form.get(field);
        if (current != null && current.isJsonPrimitive()) {
            try {
                if (Math.abs(current.getAsDouble() - value) < EPSILON) {
                    return false;
                }
            } catch (RuntimeException notANumber) {
                // Fall through: the signed value replaces garbage.
            }
        }
        form.addProperty(field, value);
        return true;
    }

    private static void reportAbsent(Context context) {
        for (String key : TABLE.keySet()) {
            if (!context.seen().contains(key)) {
                DragonMineZLore.LOGGER.info("Canon form multiplier: {} is not "
                        + "in the live config (form absent or its file "
                        + "missing)", key);
            }
        }
        if (!context.unknown().isEmpty()) {
            DragonMineZLore.LOGGER.warn("Canon form multipliers: {} live "
                    + "form(s) have no signed target and keep stock "
                    + "values: {}", context.unknown().size(),
                    context.unknown());
        }
    }
}
//?}
