package org.bitwisemadness.dragonminezlore.patch;

//? if forge {
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.electronwill.nightconfig.core.CommentedConfig;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.bitwisemadness.dragonminezlore.config.ServerConfig;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Pins the Limit Breaker donor-count patch (issue #34): the donors line
 * inside {@code [limitBreaker]} is rewritten to the knob's value while
 * every other byte - the foreign sections (including their own donors
 * keys), the afterQuest gate, comments, blank lines, tabs and CRLF line
 * endings - stays exactly as shipped; a second pass is byte-stable and
 * keeps the first backup; a pre-existing backup is never clobbered; and
 * the off gate (0 or -1), an absent file, a missing section or key, and
 * an unparseable file all leave the file untouched.
 */
class LimitBreakerDonorsPatchTest {

    /** Shipped shape: comments, tabs, CRLF, blank lines, several sections. */
    private static final String SOURCE = "#Whis and Beerus training.\r\n"
            + "[training]\r\n"
            + "\trunGravity = 3.0\r\n"
            + "\tdonors = 9\r\n"
            + "\r\n"
            + "#The Limit Breaker ritual in Goku's menu.\r\n"
            + "[limitBreaker]\r\n"
            + "\t#Donors needed: players or your own companions.\r\n"
            + "\t#Range: 1 ~ 12\r\n"
            + "\tdonors = 4\r\n"
            + "\t#Forms a donor must be in, as group.form.\r\n"
            + "\tdonorForms = [\"godforms.supersaiyangod\", "
            + "\"godforms.supersaiyanblue\"]\r\n"
            + "\t#Quest that must be done first. Empty = none.\r\n"
            + "\tafterQuest = \"\"\r\n"
            + "\r\n"
            + "#Zamasu's lesson.\r\n"
            + "[zamasuBlade]\r\n"
            + "\tbladeBonusPercent = 25\r\n";

    /** The shipped text with exactly the donors line rewritten. */
    private static final String CORRECTED = SOURCE.replace(
            "\tdonors = 4\r\n", "\tdonors = 5\r\n");

    @TempDir
    Path tempDir;

    private Path sourceFile() throws IOException {
        Path file = tempDir.resolve("training.toml");
        Files.writeString(file, SOURCE, StandardCharsets.UTF_8);
        return file;
    }

    private static String read(Path file) throws IOException {
        return Files.readString(file, StandardCharsets.UTF_8);
    }

    private static Path backupOf(Path file) {
        return file.resolveSibling(file.getFileName() + ".bak");
    }

    /** Loads this mod's spec with a synthetic donor count, as a boot would. */
    private static void loadConfig(int donors) {
        CommentedConfig config = TomlFilePatch.newConfig();
        config.set(ServerConfig.LIMIT_BREAKER_DONORS_KEY, donors);
        ServerConfig.SPEC.setConfig(config);
    }

    @Test
    void writesFiveIntoTheLimitBreakerSectionOnly() throws IOException {
        Path file = sourceFile();

        LimitBreakerDonorsPatch.apply(file, 5);

        assertEquals(CORRECTED, read(file),
                "only the [limitBreaker] donors line may change - comments, "
                        + "blank lines, tabs, CRLF and every foreign key "
                        + "(including [training]'s own donors) stay as shipped");
        assertEquals(SOURCE, read(backupOf(file)),
                "the backup must hold the pristine bytes");
    }

    @Test
    void secondPassIsByteStableAndKeepsTheFirstBackup() throws IOException {
        Path file = sourceFile();
        LimitBreakerDonorsPatch.apply(file, 5);
        Path backup = backupOf(file);

        LimitBreakerDonorsPatch.apply(file, 5);

        assertEquals(CORRECTED, read(file),
                "a pass over an already-corrected file must not rewrite it");
        assertEquals(SOURCE, read(backup),
                "a no-op pass must not refresh the backup");
    }

    @Test
    void preexistingBackupIsNeverClobbered() throws IOException {
        Path file = sourceFile();
        Path backup = backupOf(file);
        Files.writeString(backup, "pack's own backup", StandardCharsets.UTF_8);

        LimitBreakerDonorsPatch.apply(file, 5);

        assertEquals(CORRECTED, read(file), "the correction must still land");
        assertEquals("pack's own backup", read(backup),
                "an existing backup must never be overwritten");
    }

    @Test
    void offValuesLeaveTheFileAlone() throws IOException {
        Path file = sourceFile();

        LimitBreakerDonorsPatch.apply(file, 0);
        LimitBreakerDonorsPatch.apply(file, -1);

        assertEquals(SOURCE, read(file), "0 and -1 must leave stock bytes");
        assertFalse(Files.exists(backupOf(file)),
                "an off pass must not create a backup");
    }

    @Test
    void absentFileIsANoOp() {
        Path missing = tempDir.resolve("absent.toml");

        LimitBreakerDonorsPatch.apply(missing, 5);

        assertFalse(Files.exists(missing), "an absent config must never "
                + "be created");
        assertFalse(Files.exists(backupOf(missing)),
                "an absent config must not produce a backup");
    }

    @Test
    void missingSectionIsANoOp() throws IOException {
        Path file = tempDir.resolve("noSection.toml");
        String other = "[otherTrial]\r\n\tdonors = 4\r\n";
        Files.writeString(file, other, StandardCharsets.UTF_8);

        LimitBreakerDonorsPatch.apply(file, 5);

        assertEquals(other, read(file),
                "a file without [limitBreaker] must stay untouched");
        assertFalse(Files.exists(backupOf(file)));
    }

    @Test
    void missingKeyIsANoOp() throws IOException {
        Path file = tempDir.resolve("noKey.toml");
        String section = "[limitBreaker]\r\n\tdonorsWanted = 4\r\n";
        Files.writeString(file, section, StandardCharsets.UTF_8);

        LimitBreakerDonorsPatch.apply(file, 5);

        assertEquals(section, read(file),
                "a section without the donors key must stay untouched");
        assertFalse(Files.exists(backupOf(file)));
    }

    @Test
    void unparseableFileIsLeftAlone() throws IOException {
        Path file = tempDir.resolve("broken.toml");
        String broken = "[limitBreaker\r\n\tdonors =\r\n";
        Files.writeString(file, broken, StandardCharsets.UTF_8);

        LimitBreakerDonorsPatch.apply(file, 5);

        assertEquals(broken, read(file),
                "a file we cannot parse must never be rewritten");
        assertFalse(Files.exists(backupOf(file)));
    }

    @Test
    void spliceDonorsRewritesOnlyTheKeyLine() {
        assertEquals("[limitBreaker]\na = 1\ndonors = 5\n",
                LimitBreakerDonorsPatch.spliceDonors(
                        "[limitBreaker]\na = 1\ndonors = 7\n", 5),
                "LF endings and surrounding lines must survive");
        assertEquals("[limitBreaker]\r\n\tdonors = 5 # keep me\r\n",
                LimitBreakerDonorsPatch.spliceDonors(
                        "[limitBreaker]\r\n\tdonors = 4 # keep me\r\n", 5),
                "a trailing comment must survive");
    }

    @Test
    void spliceDonorsNeverTouchesOtherSections() {
        assertNull(LimitBreakerDonorsPatch.spliceDonors(
                "[training]\ndonors = 9\n", 5),
                "a donors key outside [limitBreaker] must not match");
        assertNull(LimitBreakerDonorsPatch.spliceDonors(
                "[limitBreaker]\r\n\tother = 1\r\n", 5),
                "a section without the donors line must report no match");
    }

    @Test
    void knobGateFollowsTheConfig() {
        loadConfig(5);
        assertTrue(new LimitBreakerDonorsPatch().shouldApply(),
                "the default five must run");
        loadConfig(0);
        assertFalse(new LimitBreakerDonorsPatch().shouldApply(),
                "0 must mean off");
        loadConfig(-1);
        assertFalse(new LimitBreakerDonorsPatch().shouldApply(),
                "-1 must mean off");
    }
}
//?}
