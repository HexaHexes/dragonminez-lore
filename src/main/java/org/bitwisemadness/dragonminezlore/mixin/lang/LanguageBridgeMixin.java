package org.bitwisemadness.dragonminezlore.mixin.lang;

//? if forge || neoforge {
import net.minecraft.locale.Language;
import org.bitwisemadness.dragonminezlore.DragonMineZLore;
import org.bitwisemadness.dragonminezlore.lang.OwnLangOverrides;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The language bridge (owner report: our display-name renames never
 * reached the menu - dmzsparking ships the same form-name keys and its
 * resource pack wins forge's cross-mod lang merge). Instead of depending
 * on that priority order (unverifiable and uncontrollable from here),
 * this mixin makes this mod's lang file the final word: any key our
 * file defines is served by {@link OwnLangOverrides}, overriding
 * whatever the merge produced.
 *
 * <p>Proof and safety: {@code net.minecraft.locale.Language} loads
 * server-side too (forge's {@code LanguageHook.loadForgeAndMCLangs}
 * via {@code ServerLifecycleHooks}), so the class initializes on every
 * boot and the static-init injection logs one proof line. The override
 * handler runs at {@code getOrDefault} RETURN with no fields of its own
 * (the map lives in {@link OwnLangOverrides}, loaded lazily) - no
 * static-init ordering hazards (the spike lesson).</p>
 */
@Mixin(Language.class)
public abstract class LanguageBridgeMixin {

    private LanguageBridgeMixin() {
    }

    /**
     * One proof line when the target class initializes - server boots
     * included, since forge loads Language server-side.
     *
     * @param callback the injection callback
     */
    @Inject(method = "<clinit>", at = @At("RETURN"))
    private static void dragonminezlore$logBridgeInstalled(
            CallbackInfo callback) {
        DragonMineZLore.LOGGER.info("language bridge installed - this "
                + "mod's lang file is the final word for its keys");
    }

    /**
     * Serves our value for any key this mod's file defines.
     *
     * @param key      the translation key being resolved
     * @param callback the result to override when we own the key
     */
    @Inject(method = "getOrDefault", at = @At("RETURN"),
            cancellable = true)
    private void dragonminezlore$serveOwnValue(String key,
            CallbackInfoReturnable<String> callback) {
        String own = OwnLangOverrides.get(key);
        if (own != null) {
            callback.setReturnValue(own);
        }
    }
}
//?}
