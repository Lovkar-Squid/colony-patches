package me.lovkar.colonypatches.mixin.arsnouveau;

import com.hollingsworth.arsnouveau.common.entity.WildenChimera;
import me.lovkar.colonypatches.patch.WildenChimeraLeap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The Wilden Chimera's leap ram stops when its target is gone instead of jumping at a target that is
 * not there (see WildenChimeraLeap). Named by string, so the mixin is simply skipped without Ars Nouveau.
 */
@Mixin(targets = "com.hollingsworth.arsnouveau.common.entity.goal.chimera.ChimeraLeapRamGoal", remap = false)
public abstract class ChimeraLeapRamGoalMixin {
    @Shadow(remap = false)
    WildenChimera boss;

    @Shadow(remap = false)
    boolean finished;

    @Shadow(remap = false)
    public abstract void endRam();

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true, remap = false)
    private void colony_patches$noLeapWithoutTarget(final CallbackInfo ci) {
        if (colony_patches$endedWithoutTarget()) {
            ci.cancel();
        }
    }

    @Inject(method = "canContinueToUse", at = @At("HEAD"), cancellable = true, remap = false)
    private void colony_patches$stopWithoutTarget(final CallbackInfoReturnable<Boolean> cir) {
        if (colony_patches$endedWithoutTarget()) {
            cir.setReturnValue(false);
        }
    }

    /** Target gone: end the ram once, as the goal does itself when it sees no target (cooldown, flags off). */
    private boolean colony_patches$endedWithoutTarget() {
        if (!WildenChimeraLeap.targetGone(boss)) {
            return false;
        }
        if (!finished) {
            endRam();
        }
        return true;
    }
}
