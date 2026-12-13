package org.bitwisemadness.dragonminezlore.patch;

//? if forge {
import com.dragonminez.common.config.ConfigManager;
import java.util.List;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import org.bitwisemadness.dragonminezlore.DragonMineZLore;
import org.bitwisemadness.dragonminezlore.config.PatchMode;
import org.bitwisemadness.dragonminezlore.config.ServerConfig;

/**
 * The patcher engine's hook and module registry (issue #3) behind its
 * run-mode gate (issue #26): one {@code ServerStartedEvent} pass runs
 * every correction category, each behind its own config toggle, after
 * both source mods have written their configs for the boot.
 *
 * <p>The {@code patchMode} master picks the stance: {@code always} runs
 * the pass every boot - an update or regeneration re-creates the source
 * values, and the next boot re-applies the lore corrections on top
 * (idempotently - see {@link JsonFilePatch}); {@code once} runs the
 * pass a single time and then rewrites the config key to {@code off},
 * so the config file itself is the state; {@code off} runs nothing and
 * the source mods' configs stay stock. The flip happens only after the
 * whole pass completed without throwing - a failing module leaves
 * {@code once} in place to retry next boot. A module that finds no
 * files (fresh install, feature unused) is a no-op - corrections only
 * ever touch files the source mods already created, so materialising
 * defaults is a per-category decision, not the engine's.</p>
 */
@Mod.EventBusSubscriber(modid = DragonMineZLore.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class LorePatcher {

    /** Every correction category, in application order. */
    private static final List<PatchModule> MODULES = List.of(
            new TournamentStatsPatch(), new HitsToKillPatch(),
            new LimitBreakerDonorsPatch(), new Ssj4QuestUnlockPatch(),
            new Ssj4FpMergePatch(), new FormEconomyPatch(),
            new DaimaLimitBreakerPatch(), new LimitBreakerVisualsPatch(),
            new Ssj5ScrubPatch(), new FormMultiplierPatch(),
            new PatchMobStats(), new WorldBossPartyPatch());

    private LorePatcher() {
    }

    /**
     * Runs the enabled categories once the server has started, under
     * the current run mode.
     *
     * @param event the server, fully started
     */
    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        runPatchPass(MODULES);
        reloadSourceConfigs();
    }

    /**
     * Pushes the patched files into DMZ's live config (owner report:
     * "the patcher doesn't work on the first run - restart needed").
     * The source mods load their configs at {@code ServerAboutToStart}
     * - before this pass - and nothing re-reads them afterwards, so
     * without this the running server keeps pre-patch values until the
     * next restart: first boots behave unpatched, and dmzsparking's
     * installer (its mod id sorts before ours on the same event)
     * re-adding {@code oozaru.supersaiyan4fp} mid-phase survives in
     * memory even though this pass deletes it from the file. A missing
     * DMZ or a failed reload degrades to a warning - the patched files
     * still stand for the next boot.
     */
    static void reloadSourceConfigs() {
        if (!ModList.get().isLoaded("dragonminez")) {
            return;
        }
        try {
            ConfigManager.reload();
            DragonMineZLore.LOGGER.info("Reloaded the DMZ configs - "
                    + "the patched values are live this boot");
        } catch (RuntimeException failure) {
            DragonMineZLore.LOGGER.warn("Could not reload the DMZ configs "
                    + "({}); the patched files apply on the next restart",
                    failure.toString());
        }
    }

    /**
     * The mode gate and the once-flip (issue #26): {@code off} returns
     * before any module; otherwise every module runs in order, and
     * {@code once} rewrites the mode to {@code off} only after the
     * whole pass completed - a module that throws propagates and skips
     * the flip, leaving {@code once} to retry next boot. Package-private
     * so tests can drive the gate with stub modules.
     *
     * @param modules the correction categories to run, in order
     */
    static void runPatchPass(List<PatchModule> modules) {
        String mode = ServerConfig.patchMode();
        if (PatchMode.OFF.equals(mode)) {
            return;
        }
        for (PatchModule module : modules) {
            module.apply();
        }
        if (PatchMode.ONCE.equals(mode)) {
            ServerConfig.setPatchModeOff();
            DragonMineZLore.LOGGER.info("patchMode: once pass complete - set "
                    + "to off; re-set to 'once' to run again");
        }
    }
}
//?}
