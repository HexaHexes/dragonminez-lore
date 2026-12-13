package org.bitwisemadness.dragonminezlore.patch;

//? if forge {

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.bitwisemadness.dragonminezlore.config.ServerConfig;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Pins the world-boss party-scaling correction (issue #66): the two
 * numbers DragonMine Z adds per extra party member land in its
 * {@code general-server.json} behind this mod's knobs, the pass is
 * idempotent and backup-first, and a knob that is not set leaves the
 * source file's own number exactly where it was.
 */
class WorldBossPartyPatchTest {

    private static final String SAMPLE = "{\n"
            + "  \"worldBoss\": {\n"
            + "    \"healthPerExtraMember\": 0.5,\n"
            + "    \"damagePerExtraMember\": 0.25,\n"
            + "    \"reviveRange\": 6.0\n"
            + "  },\n"
            + "  \"adminNote\": \"hand-edited\"\n"
            + "}\n";

    @TempDir
    Path tempDir;

    private Path sampleFile() throws IOException {
        Path file = tempDir.resolve("general-server.json");
        Files.writeString(file, SAMPLE, StandardCharsets.UTF_8);
        return file;
    }

    private static String read(Path file) throws IOException {
        return Files.readString(file, StandardCharsets.UTF_8);
    }

    private static JsonObject parse(String json) {
        return JsonParser.parseString(json).getAsJsonObject();
    }

    @Test
    void writesThePartyScalingAndBacksUpThePristineFileFirst()
            throws IOException {
        Path file = sampleFile();
        WorldBossPartyPatch.apply(file, 1.5D, 0.75D);

        JsonObject root = parse(read(file));
        assertEquals(1.5D, root.getAsJsonObject("worldBoss")
                .get("healthPerExtraMember").getAsDouble(), 0.0,
                "health per extra member follows the knob");
        assertEquals(0.75D, root.getAsJsonObject("worldBoss")
                .get("damagePerExtraMember").getAsDouble(), 0.0,
                "damage per extra member follows the knob");

        Path backup = file.resolveSibling("general-server.json.bak");
        assertTrue(Files.exists(backup), "a backup is written first");
        assertEquals(SAMPLE, read(backup),
                "the backup holds the pristine bytes");
    }

    @Test
    void secondRunIsANoOpAndNeverRewritesTheBackup() throws IOException {
        Path file = sampleFile();
        WorldBossPartyPatch.apply(file, 1.5D, 0.75D);
        Path backup = file.resolveSibling("general-server.json.bak");
        String afterFirst = read(file);

        WorldBossPartyPatch.apply(file, 1.5D, 0.75D);

        assertEquals(afterFirst, read(file),
                "an identical pass changes nothing");
        assertEquals(SAMPLE, read(backup),
                "the backup is never overwritten");
    }

    @Test
    void theShippedDefaultsAreFaithfulPassThrough() throws IOException {
        Path file = sampleFile();

        // DragonMine Z's own numbers: the file must not be rewritten.
        WorldBossPartyPatch.apply(file, 0.5D, 0.25D);

        assertEquals(SAMPLE, read(file),
                "matching the source values writes nothing at all");
        assertFalse(Files.exists(
                        file.resolveSibling("general-server.json.bak")),
                "a no-op never creates a backup");
    }

    @Test
    void anAbsentFileIsANoOp() {
        Path missing = tempDir.resolve("no-such-file.json");
        WorldBossPartyPatch.apply(missing, 1.5D, 0.75D);

        assertFalse(Files.exists(missing), "nothing is materialised");
        assertFalse(Files.exists(
                        missing.resolveSibling("no-such-file.json.bak")),
                "no backup for a file that was never there");
    }

    @Test
    void aNegativeKnobLeavesTheSourceNumberAlone() throws IOException {
        Path file = sampleFile();

        WorldBossPartyPatch.apply(file, -1.0D, -1.0D);

        assertEquals(SAMPLE, read(file),
                "an unset knob is a faithful pass-through");
    }

    @Test
    void keysThisCategoryDoesNotKnowSurviveUntouched()
            throws IOException {
        Path file = sampleFile();

        WorldBossPartyPatch.apply(file, 1.5D, 0.75D);

        JsonObject root = parse(read(file));
        assertEquals(6.0D, root.getAsJsonObject("worldBoss")
                .get("reviveRange").getAsDouble(), 0.0,
                "sibling keys in the same object survive");
        assertEquals("hand-edited", root.get("adminNote").getAsString(),
                "an admin-added key survives");
    }

    @Test
    void aConfigWithoutTheWorldBossObjectChangesNothing()
            throws IOException {
        Path file = tempDir.resolve("general-server.json");
        Files.writeString(file, "{\"gameplay\": {}}\n",
                StandardCharsets.UTF_8);

        WorldBossPartyPatch.apply(file, 1.5D, 0.75D);

        assertEquals("{\"gameplay\": {}}\n", read(file),
                "no worldBoss object, no correction");
    }

    @Test
    void shouldApplyHonoursTheToggleAndTheKnobs() {
        CommentedConfig config =
                com.electronwill.nightconfig.toml.TomlFormat.newConfig();
        config.set(ServerConfig.PATCH_WORLD_BOSS_PARTY_KEY, true);
        config.set(ServerConfig.WORLD_BOSS_HEALTH_PER_EXTRA_MEMBER_KEY,
                0.5D);
        config.set(ServerConfig.WORLD_BOSS_DAMAGE_PER_EXTRA_MEMBER_KEY,
                0.25D);
        ServerConfig.SPEC.setConfig(config);
        assertTrue(new WorldBossPartyPatch().shouldApply(),
                "toggle on and knobs set: the category runs");

        config.set(ServerConfig.PATCH_WORLD_BOSS_PARTY_KEY, false);
        ServerConfig.SPEC.setConfig(config);
        assertFalse(new WorldBossPartyPatch().shouldApply(),
                "the toggle alone takes the category down");

        config.set(ServerConfig.PATCH_WORLD_BOSS_PARTY_KEY, true);
        config.set(ServerConfig.WORLD_BOSS_HEALTH_PER_EXTRA_MEMBER_KEY,
                -1.0D);
        config.set(ServerConfig.WORLD_BOSS_DAMAGE_PER_EXTRA_MEMBER_KEY,
                -1.0D);
        ServerConfig.SPEC.setConfig(config);
        assertFalse(new WorldBossPartyPatch().shouldApply(),
                "both knobs unset: there is nothing to write");
    }
}
//?}
