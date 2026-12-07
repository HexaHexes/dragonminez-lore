package org.bitwisemadness.dragonminezlore.patch;

//? if forge {
import com.electronwill.nightconfig.core.Config;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraftforge.fml.loading.FMLPaths;
import org.bitwisemadness.dragonminezlore.DragonMineZLore;
import org.bitwisemadness.dragonminezlore.config.ServerConfig;

/**
 * The Limit Breaker donor-count correction category (issue #34): writes
 * this mod's {@code limitBreakerDonors} value into DMZ Sparking's
 * {@code config/dmzsparking/training.toml} - the {@code [limitBreaker]}
 * section's {@code donors} key, the number of SSG/Blue donors the
 * "Goku's Trial - Super Saiyan 4 Limit Breaker" ritual requires. The
 * lore: SSJ4 Limit Breaker is SSJ4 infused with the divine ki of five
 * Super Saiyan Gods, so the ritual needs five donors (DMZ's own Super
 * Saiyan God ritual ships {@code requiredDonors: 5}).
 *
 * <p>The correction splices the one line instead of rendering the file
 * back from its parse: the validation of {@link TomlFilePatch}'s
 * round-trip against this shipped file (the target its javadoc
 * anticipates) found that values, comments, indentation, blank lines
 * and the line count survive, but section order does not - nightconfig's
 * map is not insertion-ordered, so a render rewrites the file with its
 * sections scrambled. This module therefore parses only to validate (the
 * file must be TOML we understand, with the key present as a whole
 * number) and then rewrites just the {@code donors} line: every other
 * byte - section order, comments, line endings, hand edits - stays
 * exactly as it was.</p>
 *
 * <p>Gates: the engine's {@code patchMode}, this category's
 * {@code limitBreakerDonors} (0 or -1 = off = dmzsparking's own count),
 * and the file existing. Backup-first through
 * {@link JsonFilePatch#backupOnce}, which never clobbers an existing
 * backup; idempotent - a file whose donor count already stands is never
 * rewritten and never re-backed-up.</p>
 */
public final class LimitBreakerDonorsPatch implements PatchModule {

    /** The config file this category corrects, relative to the game dir. */
    private static final String CONFIG_PATH = "config/dmzsparking/training.toml";

    /** The section the donor count lives in. */
    private static final String SECTION = "limitBreaker";

    /** A single-table header, capturing the section name. */
    private static final Pattern HEADER =
            Pattern.compile("^\\s*\\[([^\\[\\]]+)]\\s*(?:#.*)?$");

    /** The donors line inside the section: prefix, whole-number value, rest. */
    private static final Pattern DONORS_LINE =
            Pattern.compile("^(\\s*donors\\s*=\\s*)(-?\\d+)([^\\r\\n]*)");

    @Override
    public void apply() {
        if (!shouldApply()) {
            return;
        }
        apply(FMLPaths.GAMEDIR.get().resolve(CONFIG_PATH),
                ServerConfig.limitBreakerDonors());
    }

    /**
     * Whether this category has work to do: its knob is positive (0 and
     * -1 both mean "leave dmzsparking's count alone"). Exposed for the
     * unit suite, which loads the spec with synthetic values.
     *
     * @return true when {@link #apply()} should touch the filesystem
     */
    boolean shouldApply() {
        return ServerConfig.limitBreakerDonors() > 0;
    }

    /**
     * The file-level application: validate the file, splice the donors
     * line when the value differs, and back up once before the first
     * write. Absent, unparseable or unexpected files are logged no-ops -
     * the module only ever touches a file the source mod already
     * created, with the key it already carries.
     *
     * @param file   the dmzsparking training config; absent = no-op
     * @param donors the donor count to write, or a non-positive value to skip
     */
    static void apply(Path file, int donors) {
        if (donors <= 0) {
            return;
        }
        if (!Files.isRegularFile(file)) {
            DragonMineZLore.LOGGER.info("Limit-breaker donor count not "
                    + "patched: {} is not present yet", file);
            return;
        }
        try {
            String text = Files.readString(file, StandardCharsets.UTF_8);
            Config parsed;
            try {
                parsed = TomlFilePatch.parse(text);
            } catch (RuntimeException exception) {
                DragonMineZLore.LOGGER.warn("Limit-breaker donor count left "
                        + "alone: {} is not TOML we understand: {}",
                        file, exception.toString());
                return;
            }
            if (!parsed.contains(SECTION)
                    || !parsed.contains(SECTION + ".donors")) {
                DragonMineZLore.LOGGER.warn("Limit-breaker donor count left "
                        + "alone: no [{}] donors key in {}", SECTION, file);
                return;
            }
            Object current = parsed.get(SECTION + ".donors");
            if (!(current instanceof Number)) {
                DragonMineZLore.LOGGER.warn("Limit-breaker donor count left "
                        + "alone: [{}] donors is not a whole number in {}",
                        SECTION, file);
                return;
            }
            if (((Number) current).intValue() == donors) {
                return;
            }
            String spliced = spliceDonors(text, donors);
            if (spliced == null) {
                DragonMineZLore.LOGGER.warn("Limit-breaker donor count left "
                        + "alone: could not locate the [{}] donors line in {}",
                        SECTION, file);
                return;
            }
            JsonFilePatch.backupOnce(file);
            Files.writeString(file, spliced, StandardCharsets.UTF_8);
        } catch (IOException exception) {
            DragonMineZLore.LOGGER.warn(
                    "Could not correct the Limit Breaker donor count in {}: {}",
                    file, exception.toString());
        }
    }

    /**
     * The pure correction: rewrite the {@code donors =} line inside the
     * {@code [limitBreaker]} section and nothing else - the rest of the
     * text (sections, comments, indentation, line endings) is carried
     * through byte for byte. Exposed for the unit suite.
     *
     * @param text   the file's own text
     * @param donors the donor count to write
     * @return the corrected text, or null when the section's donors line
     *         cannot be located
     */
    static String spliceDonors(String text, int donors) {
        String[] lines = text.split("(?<=\n)", -1);
        String section = null;
        for (int index = 0; index < lines.length; index++) {
            String line = lines[index];
            Matcher header = HEADER.matcher(line);
            if (header.matches()) {
                section = header.group(1).trim();
                continue;
            }
            if (line.trim().startsWith("[")) {
                section = null;
                continue;
            }
            if (!SECTION.equals(section)) {
                continue;
            }
            Matcher donorsLine = DONORS_LINE.matcher(line);
            if (!donorsLine.find()) {
                continue;
            }
            String rest = donorsLine.group(3);
            if (!rest.matches("\\s*(?:#.*)?")) {
                return null;
            }
            lines[index] = donorsLine.group(1) + donors + rest
                    + line.substring(donorsLine.end());
            return String.join("", lines);
        }
        return null;
    }
}
//?}
