package org.bitwisemadness.dragonminezlore.lang;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import org.bitwisemadness.dragonminezlore.DragonMineZLore;

/**
 * This mod's own lang file as the final word for its keys (owner
 * report: the display-name renames never reached the menu - dmzsparking
 * ships the same form-name keys and its resource pack wins forge's
 * cross-mod lang merge, a priority order that cannot be verified or
 * influenced from the server side). The bridge mixin consults this
 * class on every {@code getOrDefault}: whenever our file defines a
 * key, our value is returned no matter which jar won the merge.
 *
 * <p>The map is loaded lazily from the jar resource on first use and
 * cached (volatile; a benign cross-thread race just loads identical
 * content twice) - nothing runs in any {@code <clinit>}, keeping the
 * mixin free of static-init ordering hazards.</p>
 */
public final class OwnLangOverrides {

    /** Where our display names live inside this jar. */
    private static final String RESOURCE =
            "assets/dragonminez_lore/lang/en_us.json";

    /** The cached file contents (null until the first lookup). */
    private static volatile Map<String, String> cached;

    private OwnLangOverrides() {
    }

    /**
     * Our value for a lang key, or null when this mod's file does not
     * define it (the caller then keeps whatever the merge produced).
     *
     * @param key the translation key
     * @return our value or null
     */
    public static String get(String key) {
        Map<String, String> map = cached;
        if (map == null) {
            map = load();
            cached = map;
        }
        return map.get(key);
    }

    /** Reads the lang file from this jar; an empty map on any failure. */
    private static Map<String, String> load() {
        Map<String, String> map = new HashMap<>();
        try (InputStream stream = OwnLangOverrides.class.getClassLoader()
                .getResourceAsStream(RESOURCE)) {
            if (stream == null) {
                DragonMineZLore.LOGGER.warn("Language bridge: {} missing "
                        + "from the jar - the merge result stands", RESOURCE);
                return map;
            }
            JsonObject json = new Gson().fromJson(
                    new InputStreamReader(stream, StandardCharsets.UTF_8),
                    JsonObject.class);
            json.entrySet().forEach(entry -> map.put(entry.getKey(),
                    entry.getValue().getAsString()));
        } catch (IOException | RuntimeException failure) {
            DragonMineZLore.LOGGER.warn("Language bridge: could not read "
                    + "{} ({}) - the merge result stands", RESOURCE,
                    failure.toString());
        }
        return map;
    }
}
