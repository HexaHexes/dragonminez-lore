package org.bitwisemadness.dragonminezlore.patch;

//? if forge {
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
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
 * The issue #3 acceptance at directory level: a boot corrects the
 * source mods' tournament files and backs up the pristine bytes once,
 * a second boot is byte-stable, and the shipped default stance (every
 * knob at -1) leaves the files exactly as the source mod wrote them.
 */
class TournamentPatchIntegrationTest {

    private static final String SOURCE_MOD_FILE = "{\n"
            + "  \"configVersion\": \"2.2.0\",\n"
            + "  \"enabled\": true,\n"
            + "  \"displayName\": \"tournament.dragonminez.budokai\",\n"
            + "  \"champion\": {\n"
            + "    \"entityId\": \"dragonminez:saga_mr_satan\",\n"
            + "    \"health\": 96000.0,\n"
            + "    \"meleeDamage\": 4200.0,\n"
            + "    \"kiDamage\": 1500.0,\n"
            + "    \"aiTier\": 2,\n"
            + "    \"perRoundScaling\": 1.0\n"
            + "  },\n"
            + "  \"contenders\": [\n"
            + "    {\n"
            + "      \"entityId\": \"#dragonminez:npc_budokai\",\n"
            + "      \"health\": 147000.0,\n"
            + "      \"meleeDamage\": 6100.0,\n"
            + "      \"kiDamage\": 5500.0,\n"
            + "      \"aiTier\": 2,\n"
            + "      \"perRoundScaling\": 1.08\n"
            + "    }\n"
            + "  ]\n"
            + "}\n";

    @TempDir
    Path directory;

    private Path writeTournament(String name) throws IOException {
        Path file = directory.resolve(name);
        Files.writeString(file, SOURCE_MOD_FILE, StandardCharsets.UTF_8);
        return file;
    }

    private static String read(Path file) throws IOException {
        return Files.readString(file, StandardCharsets.UTF_8);
    }

    private static byte[] bytes(Path file) throws IOException {
        return Files.readAllBytes(file);
    }

    @Test
    void firstBootCorrectsAndBacksUp() throws IOException {
        Path file = writeTournament("budokai.json");

        TournamentStatsPatch.apply(directory, 5000.0D, 200.0D, 100.0D);

        String corrected = read(file);
        assertTrue(corrected.contains("\"health\": 5000.0"),
                "the champion must take the health override: " + corrected);
        assertTrue(corrected.contains("\"meleeDamage\": 200.0"),
                "every fighter must take the melee override");
        assertTrue(corrected.contains("\"kiDamage\": 100.0"),
                "every fighter must take the ki override");
        assertEquals(SOURCE_MOD_FILE,
                read(file.resolveSibling("budokai.json.bak")),
                "the backup must hold the pristine source-mod bytes");
    }

    @Test
    void secondBootIsByteStable() throws IOException {
        Path file = writeTournament("budokai.json");
        writeTournament("tenkaichi.json");
        TournamentStatsPatch.apply(directory, 5000.0D, 200.0D, 100.0D);
        byte[] afterFirstBoot = bytes(file);
        Path backup = file.resolveSibling("budokai.json.bak");

        TournamentStatsPatch.apply(directory, 5000.0D, 200.0D, 100.0D);

        assertArrayEquals(afterFirstBoot, bytes(file),
                "a second boot must be byte-stable");
        assertEquals(SOURCE_MOD_FILE, read(backup),
                "a second boot must never refresh the backup");
    }

    @Test
    void shippedDefaultsLeaveTheSourceFilesExactlyAsWritten()
            throws IOException {
        Path file = writeTournament("budokai.json");

        TournamentStatsPatch.apply(directory, -1.0D, -1.0D, -1.0D);

        assertEquals(SOURCE_MOD_FILE, read(file),
                "unset knobs must leave the source mod's bytes untouched");
        assertFalse(Files.exists(file.resolveSibling("budokai.json.bak")),
                "an untouched file must not gain a backup");
    }
}
//?}
