//? if neoforge {
/*package org.bitwisemadness.dragonminezlore.gametest;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.bitwisemadness.dragonminezlore.DragonMineZLore;

/^*
 * Smoke test: proves the mod loads and the GameTest harness runs.
 *
 * <p>Replace this with real tests for your mod's behaviour. Keep the
 * {@code expectedTests} count in {@code build.gradle} in sync with the number
 * of {@code @GameTest} methods here, or the harness fails the run.</p>
 ^/
@GameTestHolder(DragonMineZLore.MOD_ID)
@PrefixGameTestTemplate(false)
public final class SmokeGameTests {

    private SmokeGameTests() {
    }

    /^* The mod is loaded and the empty structure template resolves. ^/
    @GameTest(template = "empty")
    public static void mod_loads(GameTestHelper helper) {
        helper.succeed();
    }
}
*///?}
//? if forge {
package org.bitwisemadness.dragonminezlore.gametest;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import com.dragonminez.common.combat.logic.player.PlayerAttackHelper;
import org.bitwisemadness.dragonminezlore.DragonMineZLore;

/**
 * Smoke tests (forge variant): prove the mod loads, the GameTest harness
 * runs, and - critically - that the classes our server mixins target are
 * actually loaded under the harness. {@code PlayerAttackHelper} is loaded
 * lazily in normal play (first combat / client render), which let an
 * invalid {@code @Inject} descriptor pass every prior gate until a client
 * connected; loading it here forces the mixin apply, and {@code require:
 * 1} crashes this boot on a bad target.
 *
 * <p>Keep the {@code expectedTests} count in {@code build.forge.gradle} in
 * sync with the number of {@code @GameTest} methods here.</p>
 */
@GameTestHolder(DragonMineZLore.MOD_ID)
@PrefixGameTestTemplate(false)
public final class SmokeGameTests {

    private SmokeGameTests() {
    }

    /** The mod is loaded and the empty structure template resolves. */
    @GameTest(template = "empty")
    public static void mod_loads(GameTestHelper helper) {
        helper.succeed();
    }

    /** Forces PlayerAttackHelper to load so its mixin applies (pure math call). */
    @GameTest(template = "empty")
    public static void mixin_targets_load(GameTestHelper helper) {
        if (PlayerAttackHelper.getMeleeAnimationSpeed(1.0F) <= 0.0F) {
            throw new IllegalStateException("unexpected animation speed");
        }
        // The SSJ4 FP merge mixin targets dmzsparking's MasterTrials,
        // a lazily-loaded foreign class - force it so the target (and
        // the mixin) apply here, not first at a live trial.
        try {
            Class.forName("com.yami.dmzsparking.form.MasterTrials");
        } catch (ClassNotFoundException exception) {
            throw new IllegalStateException(
                    "MasterTrials must be on the gametest classpath",
                    exception);
        }
        helper.succeed();
    }
}
//?}
