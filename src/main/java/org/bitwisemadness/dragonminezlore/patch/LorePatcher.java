package org.bitwisemadness.dragonminezlore.patch;

//? if forge {
import java.util.List;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.bitwisemadness.dragonminezlore.DragonMineZLore;
import org.bitwisemadness.dragonminezlore.config.ServerConfig;

/**
 * The patcher engine's hook and module registry (issue #3): one
 * {@code ServerStartedEvent} pass runs every correction category, each
 * behind its own config toggle, after both source mods have written
 * their configs for the boot. The master switch gates everything; a
 * module that finds no files (fresh install, feature unused) is a
 * no-op - corrections only ever touch files the source mods already
 * created, so materialising defaults is a per-category decision, not the
 * engine's.
 *
 * <p>Running on every start is the point: an update or regeneration
 * re-creates the source values, and the next boot re-applies the lore
 * corrections on top (idempotently - see {@link JsonFilePatch}).</p>
 */
@Mod.EventBusSubscriber(modid = DragonMineZLore.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class LorePatcher {

    /** Every correction category, in application order. */
    private static final List<PatchModule> MODULES = List.of(
            new TournamentStatsPatch());

    private LorePatcher() {
    }

    /**
     * Runs every enabled category once the server has started.
     *
     * @param event the server, fully started
     */
    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!ServerConfig.patchConfigs()) {
            return;
        }
        for (PatchModule module : MODULES) {
            module.apply();
        }
    }
}
//?}
