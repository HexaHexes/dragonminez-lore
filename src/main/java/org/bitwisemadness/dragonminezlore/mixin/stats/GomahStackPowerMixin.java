package org.bitwisemadness.dragonminezlore.mixin.stats;

//? if forge {
import com.dragonminez.common.init.EntityAttributes;
import com.dragonminez.common.init.entities.worldboss.AllWorldBossesEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import org.bitwisemadness.dragonminezlore.config.ServerConfig;
import org.bitwisemadness.dragonminezlore.scaling.WorldBossRebalance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//?}

/**
 * Gomah's demon-eye stacks, kept on the lore row (issue #66).
 *
 * <p>Gomah is the one world boss whose ki is rewritten <em>outside</em>
 * {@code applyFixedStats()}: {@code applyStackPower()} sets the ki base
 * to {@code baseKi() * stackMultiplier()} every time his eye stacks
 * change, and it also runs from inside {@code applyFixedStats()} and
 * from NBT load. Re-asserting the row after the sibling mixin would
 * therefore be undone on the first stack change - and leaving it alone
 * would pin his ki at the hardcoded {@code 180,315} (that is
 * {@code baseKi()} = {@code bossDamage(120,210)}) against a ki row of
 * {@code 7.5e10}.</p>
 *
 * <p>So this injects at the tail of that method instead and rescales
 * rather than overwrites: by the time it runs the base is exactly
 * {@code baseKi() * stackMultiplier}, so dividing the current base by
 * the public {@code baseKi()} recovers the stack multiplier and the row
 * takes its place. The demon-eye scaling survives intact - it just
 * now multiplies the lore number instead of the hardcoded one. The
 * sibling {@code MULTIPLY_TOTAL} modifier DMZ puts on melee is left
 * untouched, so melee keeps scaling the same way it always did. The
 * row-side counterpart is {@code WorldBossRebalance.kiWriteHeld(int)},
 * which keeps {@code apply()} from flattening this base back to the
 * bare row while the stacks are live.</p>
 */
//? if forge {
@Mixin(value = AllWorldBossesEntity.Gomah.class)
public final class GomahStackPowerMixin {

    private GomahStackPowerMixin() {
    }

    /**
     * Rescales the ki base this method just wrote onto the derived
     * row, preserving the stack multiplier.
     *
     * @param callback carries the stock control flow, unused
     */
    @Inject(method = "applyStackPower", at = @At("RETURN"), remap = false)
    private void lore$rowStackedKi(CallbackInfo callback) {
        if (!ServerConfig.worldBossLoreStats()) {
            return;
        }
        AllWorldBossesEntity.Gomah self =
                (AllWorldBossesEntity.Gomah) (Object) this;
        if (self.level().isClientSide()) {
            return;
        }
        double[] row = WorldBossRebalance.rowFor(self);
        double dmzBase = AllWorldBossesEntity.Gomah.baseKi();
        if (row == null || dmzBase <= 0.0D) {
            return;
        }
        AttributeInstance ki = self.getAttribute(
                EntityAttributes.KI_BLAST_DAMAGE.get());
        if (ki == null) {
            return;
        }
        // baseKi() * stackMultiplier / baseKi() == stackMultiplier.
        ki.setBaseValue(row[2] * (ki.getBaseValue() / dmzBase));
    }
}
//?}
