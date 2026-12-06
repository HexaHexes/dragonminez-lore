package org.bitwisemadness.dragonminezlore.patch;

//? if forge {

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Pins the JSON patch contract (issue #3): a change writes a backup of the
 * pristine file first and only then the corrected bytes, a second run with
 * the same correction is a no-op, a correction that changes nothing never
 * writes at all, and keys the correction does not know survive untouched.
 */
class JsonFilePatchTest {

    private static final String SAMPLE = "{\n"
            + "  \"enabled\": true,\n"
            + "  \"health\": 100.0,\n"
            + "  \"adminNote\": \"hand-edited\"\n"
            + "}\n";

    @TempDir
    Path tempDir;

    private Path sampleFile() throws IOException {
        Path file = tempDir.resolve("tournaments.json");
        Files.writeString(file, SAMPLE, StandardCharsets.UTF_8);
        return file;
    }

    private static String read(Path file) throws IOException {
        return Files.readString(file, StandardCharsets.UTF_8);
    }

    private static JsonObject parse(String json) {
        return JsonParser.parseString(json).getAsJsonObject();
    }

    /** A correction that reports honestly: false when the value already stands. */
    private static JsonFilePatch.Correction setHealth(double value) {
        return root -> {
            double current = root.has("health")
                    && root.get("health").isJsonPrimitive()
                            ? root.get("health").getAsDouble()
                            : Double.NaN;
            if (current == value) {
                return false;
            }
            root.addProperty("health", value);
            return true;
        };
    }

    @Test
    void absentFileIsANoOp() throws IOException {
        Path missing = tempDir.resolve("absent.json");
        boolean written = JsonFilePatch.apply(missing, setHealth(5.0D));

        assertFalse(written, "an absent config must never be created");
        assertFalse(Files.exists(missing.resolveSibling("absent.json.bak")),
                "an absent config must not produce a backup");
    }

    @Test
    void changeBacksUpOnceThenWrites() throws IOException {
        Path file = sampleFile();

        boolean written = JsonFilePatch.apply(file, setHealth(500.0D));

        assertTrue(written, "a real change must be reported");
        assertEquals(500.0D, parse(read(file)).get("health").getAsDouble());
        assertEquals(SAMPLE, read(file.resolveSibling("tournaments.json.bak")),
                "the backup must hold the pristine bytes");
    }

    @Test
    void secondRunWithTheSameCorrectionIsANoOp() throws IOException {
        Path file = sampleFile();
        JsonFilePatch.apply(file, setHealth(500.0D));
        Path backup = file.resolveSibling("tournaments.json.bak");
        String afterFirst = read(file);

        boolean written = JsonFilePatch.apply(file, setHealth(500.0D));

        assertFalse(written, "an idempotent second run must not rewrite");
        assertEquals(afterFirst, read(file), "the file must be byte-stable");
        assertEquals(SAMPLE, read(backup),
                "a no-op run must not refresh the backup");
    }

    @Test
    void correctionThatChangesNothingNeverWrites() throws IOException {
        Path file = sampleFile();
        String before = read(file);

        boolean written = JsonFilePatch.apply(file, root -> false);

        assertFalse(written, "a declined correction must not rewrite");
        assertEquals(before, read(file), "the file must be byte-identical");
        assertFalse(Files.exists(file.resolveSibling("tournaments.json.bak")),
                "no backup may exist when nothing changed");
    }

    @Test
    void unknownKeysSurviveTheRewrite() throws IOException {
        Path file = sampleFile();

        JsonFilePatch.apply(file, setHealth(500.0D));

        JsonObject rewritten = parse(read(file));
        assertEquals("hand-edited", rewritten.get("adminNote").getAsString(),
                "a key outside the correction must pass through untouched");
        assertTrue(rewritten.get("enabled").getAsBoolean(),
                "a key outside the correction must pass through untouched");
    }

    @Test
    void backupKeepsTheFirstPristineState() throws IOException {
        Path file = sampleFile();
        JsonFilePatch.apply(file, setHealth(500.0D));
        Files.writeString(file, "{ \"health\": 7.0 }\n", StandardCharsets.UTF_8);

        JsonFilePatch.apply(file, setHealth(900.0D));

        assertEquals(SAMPLE,
                read(file.resolveSibling("tournaments.json.bak")),
                "later runs must never overwrite the original backup");
    }
}
//?}
