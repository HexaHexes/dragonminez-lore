package org.bitwisemadness.dragonminezlore;

import com.mojang.logging.LogUtils;
//? if neoforge {
/*import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
*///?} elif forge {
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import org.bitwisemadness.dragonminezlore.config.ClientConfig;
import org.bitwisemadness.dragonminezlore.config.ServerConfig;
 //?} else {
/*import net.fabricmc.api.ModInitializer;
 *///?}
import org.slf4j.Logger;

/**
 * Mod entry point.
 *
 * <p>The loader differences live in the versioned comments above and below:
 * NeoForge injects the mod event bus into the constructor, Forge takes none,
 * and Fabric uses a {@code ModInitializer} entrypoint declared in
 * {@code fabric.mod.json} (the per-loader templates in
 * {@code src/main/templates/<loader>} carry each loader's metadata file).
 * The Forge constructor registers the SERVER config - the patcher's knobs
 * (issue #3). NeoForge only runs this tree's GameTest harness and Fabric
 * keeps template parity; the patcher itself is Forge-line code.</p>
 */
//? if neoforge {
/*@Mod(DragonMineZLore.MOD_ID)
public final class DragonMineZLore {
*///?} elif forge {
@Mod(DragonMineZLore.MOD_ID)
public final class DragonMineZLore {
//?} else {
/*public final class DragonMineZLore implements ModInitializer {
 *///?}

    public static final String MOD_ID = "dragonminez_lore";
    public static final Logger LOGGER = LogUtils.getLogger();

    //? if neoforge {
    /*public DragonMineZLore(IEventBus modBus) {
        LOGGER.info("DragonMine Z: Lore Accuracy Support initialized");
    }
    *///?} elif forge {
    public DragonMineZLore() {
        LOGGER.info("DragonMine Z: Lore Accuracy Support initialized");
        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER,
                ServerConfig.SPEC, "dragonminez_lore-server.toml");
        // Issue #24's guard gate runs client-side; a remote client never
        // loads the server spec, so the eligibility knobs ship in the
        // client file the pack distributes with the mod.
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT,
                ClientConfig.SPEC, "dragonminez_lore-client.toml");
    }
     //?} else {
    /*@Override
    public void onInitialize() {
        LOGGER.info("DragonMine Z: Lore Accuracy Support initialized");
    }
     *///?}
}
