package org.bitwisemadness.dragonminezlore.patch;

//? if forge {
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Pins the TOML patch contract (issue #3), the same as
 * {@link JsonFilePatchTest} for Sparking's configs: change → backup of the
 * pristine file → write, second run → no-op, no change → no write, and the
 * nightconfig round-trip keeps values intact.
 */
class TomlFilePatchTest {

    private static final String SAMPLE = "enabled = true\n"
            + "power = 100\n"
            + "adminNote = \"hand-edited\"\n";

    @TempDir
    Path tempDir;

    private Path sampleFile() throws IOException {
        Path file = tempDir.resolve("sparking.toml");
        Files.writeString(file, SAMPLE, StandardCharsets.UTF_8);
        return file;
    }

    private static String read(Path file) throws IOException {
        return Files.readString(file, StandardCharsets.UTF_8);
    }

    /** A correction that reports honestly: false when the value already stands. */
    private static TomlFilePatch.Correction setPower(int value) {
        return config -> {
            int current = config.getIntOrElse("power", Integer.MIN_VALUE);
            if (current == value) {
                return false;
            }
            config.set("power", value);
            return true;
        };
    }

    @Test
    void absentFileIsANoOp() throws IOException {
        Path missing = tempDir.resolve("absent.toml");
        boolean written = TomlFilePatch.apply(missing, setPower(5));

        assertFalse(written, "an absent config must never be created");
        assertFalse(Files.exists(missing.resolveSibling("absent.toml.bak")),
                "an absent config must not produce a backup");
    }

    @Test
    void changeBacksUpOnceThenWrites() throws IOException {
        Path file = sampleFile();

        boolean written = TomlFilePatch.apply(file, setPower(500));

        assertTrue(written, "a real change must be reported");
        assertEquals(500, TomlFilePatch.parse(read(file)).getInt("power"));
        assertEquals(SAMPLE, read(file.resolveSibling("sparking.toml.bak")),
                "the backup must hold the pristine bytes");
    }

    @Test
    void secondRunWithTheSameCorrectionIsANoOp() throws IOException {
        Path file = sampleFile();
        TomlFilePatch.apply(file, setPower(500));
        Path backup = file.resolveSibling("sparking.toml.bak");
        String afterFirst = read(file);

        boolean written = TomlFilePatch.apply(file, setPower(500));

        assertFalse(written, "an idempotent second run must not rewrite");
        assertEquals(afterFirst, read(file), "the file must be byte-stable");
        assertEquals(SAMPLE, read(backup),
                "a no-op run must not refresh the backup");
    }

    @Test
    void correctionThatChangesNothingNeverWrites() throws IOException {
        Path file = sampleFile();
        String before = read(file);

        boolean written = TomlFilePatch.apply(file, config -> false);

        assertFalse(written, "a declined correction must not rewrite");
        assertEquals(before, read(file), "the file must be byte-identical");
        assertFalse(Files.exists(file.resolveSibling("sparking.toml.bak")),
                "no backup may exist when nothing changed");
    }

    @Test
    void parseRenderRoundTripKeepsValues() {
        var reparsed = TomlFilePatch.parse(
                TomlFilePatch.render(TomlFilePatch.parse(SAMPLE)));

        assertEquals(Boolean.TRUE, reparsed.get("enabled"));
        assertEquals(100, reparsed.getInt("power"));
        assertEquals("hand-edited", reparsed.get("adminNote"));
    }
}
//?}
