package org.bitwisemadness.dragonminezlore;

//? if forge {
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Pins the shipped lorepack inventory (charter #1 requirement 2, the
 * migration from dragonminez-lightmans#33): the drop curve, the
 * adjusted Lightman's tier loot tables and - delivered on the owner's
 * refresh ruling - Sparking's arena/tournament roster content, copied
 * verbatim from the Sparking jar so this pack owns the datapack
 * surface (world-level pack, same-path override of the jar's copy).
 */
class LorepackContentTest {

    /** The complete expected inventory, relative to src/lorepack. */
    private static final List<String> INVENTORY = List.of(
            "pack.mcmeta",
            "data/dragonminez_lore/drop_scaling/curve.json",
            "data/lightmanscurrency/loot_tables/loot_addons/boss/tier5.json",
            "data/lightmanscurrency/loot_tables/loot_addons/boss/tier6.json",
            "data/lightmanscurrency/loot_tables/loot_addons/entity/tier5.json",
            "data/lightmanscurrency/loot_tables/loot_addons/entity/tier6.json",
            "data/dmzsparking/arena/tenkaichi_roster.json",
            "data/dmzsparking/tournament/roster.json");

    /** Locates the repo's lorepack from any stonecutter working dir. */
    private static Path lorepack() {
        Path probe = Paths.get("").toAbsolutePath();
        for (int up = 0; up < 6; up++) {
            Path candidate = probe.resolve(
                    Paths.get("src", "lorepack"));
            if (Files.isDirectory(candidate)) {
                return candidate;
            }
            probe = probe.getParent();
            if (probe == null) {
                break;
            }
        }
        throw new AssertionError("src/lorepack must be locatable from "
                + Paths.get("").toAbsolutePath());
    }

    @Test
    void theFullDatapackInventoryShips() throws IOException {
        long files;
        try (var walk = Files.walk(lorepack())) {
            files = walk.filter(Files::isRegularFile).count();
        }
        assertEquals(INVENTORY.size(), files,
                "the charter's migration inventory - any addition or "
                        + "loss updates this list consciously");
        for (String entry : INVENTORY) {
            assertTrue(Files.isRegularFile(lorepack().resolve(entry)),
                    entry + " must ship");
        }
    }

    @Test
    void theSparkingRostersParseWithTheirEras() {
        JsonObject tenkaichi = parse("data/dmzsparking/arena/"
                + "tenkaichi_roster.json");
        JsonObject tournament = parse(
                "data/dmzsparking/tournament/roster.json");
        assertTrue(tenkaichi.has("eras"),
                "the arena roster carries its eras");
        assertTrue(tenkaichi.getAsJsonArray("eras").size() > 0,
                "with at least one era");
        assertTrue(tournament.has("eras"),
                "the tournament roster carries its eras");
        assertTrue(tournament.getAsJsonArray("eras").size() > 0,
                "with at least one era");
    }

    private static JsonObject parse(String relative) {
        try {
            String text = new String(Files.readAllBytes(
                    lorepack().resolve(relative)), StandardCharsets.UTF_8);
            return JsonParser.parseString(text).getAsJsonObject();
        } catch (IOException | RuntimeException failure) {
            throw new AssertionError(relative + " must parse", failure);
        }
    }
}
//?}
