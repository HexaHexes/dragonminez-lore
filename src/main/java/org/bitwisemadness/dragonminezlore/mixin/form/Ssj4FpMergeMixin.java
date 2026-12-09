package org.bitwisemadness.dragonminezlore.mixin.form;

//? if forge {
import com.dragonminez.common.stats.StatsData;
import com.yami.dmzsparking.form.MasterTrials;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
//?}

/**
 * The SSJ4 Full Power merge, trial side (owner ruling, option 2):
 * {@code MasterTrials.needs} reads the FP entry in two places that do
 * not degrade when the form is deleted - the mastery need
 * ({@code max(oozaru.4fp, supersaiyan.4fp)}) and the stance need
 * (active form == {@code supersaiyan4fp} in either group). Both reads
 * re-point at SSJ4: the mastery lookup maps the form argument, and the
 * stance comparison treats SSJ4 as the required stance.
 *
 * <p>The other FP reads need no code: {@code fpLevel()} null-falls-back
 * to its shipped constant 9, which keeps the order need
 * ({@code superforms == 9}), the {@code skill > 9} guards and the
 * breakthrough's grant working untouched.</p>
 *
 * <p>Mixin rules (docs/mixin-rules.md): instruction-based
 * {@code @Redirect} only, targets pinned to dmzsparking-1.5.1 (mod
 * methods - {@code remap = false}), static handlers for the static
 * {@code needs} method, the original logic re-implemented over public
 * APIs (no private-member access from the mixin). The argument-dispatch
 * handlers need no ordinals: only the {@code supersaiyan4fp} argument
 * is mapped, every other call passes through unchanged. The force-load
 * GameTest loads {@code MasterTrials} so the target class (and this
 * mixin) apply at boot.</p>
 */
//? if forge {
@Mixin(value = MasterTrials.class)
public final class Ssj4FpMergeMixin {

    private Ssj4FpMergeMixin() {
    }

    /**
     * The mastery need reads FP's mastery - with FP deleted that is
     * always 0 and the trial would lock. Map the form to SSJ4 (the
     * merged step's home) and read the same mastery store the original
     * call used.
     *
     * @param stats the player's stats
     * @param group the form group the need reads
     * @param form  the form name the need reads
     * @return the mapped form's mastery
     */
    @Redirect(method = "needs", remap = false, at = @At(value = "INVOKE",
            target = "com/yami/dmzsparking/form/MasterTrials.mastery"
                    + "(Lcom/dragonminez/common/stats/StatsData;"
                    + "Ljava/lang/String;Ljava/lang/String;)D"))
    private static double lore$mapFpMastery(StatsData stats, String group,
            String form) {
        String mapped = "supersaiyan4fp".equals(form) ? "supersaiyan4"
                : form;
        return stats.getCharacter().getFormMasteries()
                .getMastery(group, mapped);
    }

    /**
     * The stance need compares the active form against
     * {@code supersaiyan4fp} in either group - with FP deleted that is
     * never true and the trial would lock. SSJ4 (either group) is the
     * stance the merged line stands in. Every other String comparison
     * in the method passes through unchanged.
     *
     * @param self  the active form name (the receiver)
     * @param other the compared name (the {@code supersaiyan4fp} literal
     *              when this is the stance check)
     * @return whether the stance matches
     */
    @Redirect(method = "needs", remap = false, at = @At(value = "INVOKE",
            target = "java/lang/String.equals(Ljava/lang/Object;)Z"))
    private static boolean lore$mapFpStance(String self, Object other) {
        if ("supersaiyan4fp".equals(other)) {
            return "supersaiyan4".equals(self);
        }
        return self.equals(other);
    }
}
//?}
