package org.bitwisemadness.dragonminezlore.datapack;

//? if forge {
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Pins the lore datapack contract (issue #4): the extractor writes
 * {@code <world>/datapacks/dragonminez_lore.zip} idempotently and removes
 * only its own file, and the shipped zip - built from {@code src/lorepack}
 * by the {@code lorePackZip} task - carries the approved content: pack
 * metadata, the four Option A tier-table overrides and the drop-scaling
 * params.
 */
class LoreDatapackExtractorTest {

    private static final String TIER_TABLE_ROOT =
            "data/lightmanscurrency/loot_tables/loot_addons/";

    @TempDir
    Path worldRoot;

    private static byte[] pack(String marker) {
        return marker.getBytes(StandardCharsets.UTF_8);
    }

    private static JsonObject entry(Map<String, byte[]> entries, String name) {
        byte[] bytes = entries.get(name);
        assertNotNull(bytes, "shipped pack must contain " + name);
        return JsonParser.parseString(new String(bytes, StandardCharsets.UTF_8))
                .getAsJsonObject();
    }

    private static double setCountMax(JsonObject pool) {
        JsonObject functions = pool.getAsJsonArray("entries").get(0)
                .getAsJsonObject().getAsJsonArray("functions").get(0)
                .getAsJsonObject();
        assertEquals("minecraft:set_count", functions.get("function")
                .getAsString(), "first function must stay the count setter");
        return functions.getAsJsonObject("count").get("max").getAsDouble();
    }

    /** The pack as the jar carries it, entry name -> bytes. */
    private static Map<String, byte[]> shippedEntries() throws IOException {
        Map<String, byte[]> entries = new HashMap<>();
        InputStream stream = LoreDatapackExtractor.class.getClassLoader()
                .getResourceAsStream(LoreDatapackExtractor.RESOURCE);
        assertNotNull(stream, "the build must embed " + LoreDatapackExtractor.RESOURCE);
        try (stream; ZipInputStream zip = new ZipInputStream(stream)) {
            ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                entries.put(entry.getName(), zip.readAllBytes());
            }
        }
        return entries;
    }

    @Test
    void extractWritesThePackUnderDatapacks() throws IOException {
        boolean written = LoreDatapackExtractor.extract(worldRoot, pack("v1"));

        assertTrue(written, "the first extraction must write");
        Path target = LoreDatapackExtractor.packPath(worldRoot);
        assertEquals("datapacks", target.getParent().getFileName().toString());
        assertArrayEquals(pack("v1"), Files.readAllBytes(target));
    }

    @Test
    void secondExtractionWithTheSameBytesIsANoOp() throws IOException {
        LoreDatapackExtractor.extract(worldRoot, pack("v1"));
        Path target = LoreDatapackExtractor.packPath(worldRoot);

        boolean written = LoreDatapackExtractor.extract(worldRoot, pack("v1"));

        assertFalse(written, "identical bytes must not rewrite the file");
        assertArrayEquals(pack("v1"), Files.readAllBytes(target));
    }

    @Test
    void staleExtractionIsOverwritten() throws IOException {
        LoreDatapackExtractor.extract(worldRoot, pack("old"));

        boolean written = LoreDatapackExtractor.extract(worldRoot, pack("new"));

        assertTrue(written, "changed bytes must refresh the extracted pack");
        assertArrayEquals(pack("new"),
                Files.readAllBytes(LoreDatapackExtractor.packPath(worldRoot)));
    }

    @Test
    void removeDeletesOnlyThisModsFile() throws IOException {
        LoreDatapackExtractor.extract(worldRoot, pack("ours"));
        Path foreign = worldRoot.resolve("datapacks").resolve("someone_else.zip");
        Files.write(foreign, pack("theirs"));

        assertTrue(LoreDatapackExtractor.remove(worldRoot),
                "our file must be removed");
        assertFalse(Files.exists(LoreDatapackExtractor.packPath(worldRoot)));
        assertArrayEquals(pack("theirs"), Files.readAllBytes(foreign),
                "a foreign pack must survive the toggle's off state");
    }

    @Test
    void removeWithoutAnExtractionIsANoOp() throws IOException {
        assertFalse(LoreDatapackExtractor.remove(worldRoot),
                "nothing to remove must report no change");
    }

    @Test
    void shippedPackCarriesTheApprovedContent() throws IOException {
        Map<String, byte[]> entries = shippedEntries();

        JsonObject metadata = entry(entries, "pack.mcmeta").getAsJsonObject("pack");
        assertEquals(15, metadata.get("pack_format").getAsInt(),
                "1.20.1 data pack format is 15");

        JsonObject params = entry(entries,
                "data/dragonminez_lore/drop_scaling/curve.json");
        assertEquals(100.0D, params.get("baseline").getAsDouble(),
                "the peak-human baseline");
        assertEquals(1.0D, params.get("stepPerDecade").getAsDouble(),
                "one step per decade");
        assertEquals(0.25D, params.get("min").getAsDouble(),
                "the shipped floor");
        assertEquals(6.0D, params.get("max").getAsDouble(),
                "the approved ceiling above the TOML default of 4.0");

        JsonObject entityTier5 = entry(entries, TIER_TABLE_ROOT
                + "entity/tier5.json");
        assertEquals(4.0D, setCountMax(entityTier5.getAsJsonArray("pools")
                .get(0).getAsJsonObject()),
                "the 1-10 pool becomes 1-4 in the T5 table");
        assertEquals(3.0D, setCountMax(entityTier5.getAsJsonArray("pools")
                .get(4).getAsJsonObject()),
                "the diamond pool keeps its shipped 1-3");

        JsonObject bossTier6 = entry(entries, TIER_TABLE_ROOT
                + "boss/tier6.json");
        assertEquals(4.0D, setCountMax(bossTier6.getAsJsonArray("pools")
                .get(5).getAsJsonObject()),
                "the boss netherite pool is trimmed to 1-4");
    }
}
//?}
