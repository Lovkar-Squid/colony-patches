package me.lovkar.colonypatches.patch;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

/**
 * Ars Nouveau's Wilden Chimera and a target that is gone in the middle of a leap.
 *
 * The chimera's leap ram (ChimeraLeapRamGoal, Ars Nouveau 5.14.0) crouches for 20 ticks and then
 * jumps at its target. Its tick() notices a missing target and ends the ram, but then carries on and,
 * on the tick of the jump, reads the target's position anyway: a NullPointerException in a ticking
 * entity, which stops the server. That happens when the target is cleared just before the jump, for
 * example because the player died, logged out or ran out of range.
 *
 * With Colony Patches, when the target is gone (null or no longer alive), the leap ram ends once the way
 * the goal itself ends a ram that has no target (its own endRam()), the rest of that tick is skipped, and
 * canContinueToUse() answers false, so the chimera's goal selector stops the goal before its next tick
 * (mixin.arsnouveau.ChimeraLeapRamGoalMixin). A leap at a living target is unchanged. The chimera's other
 * goals check their target before every use and are left as they are.
 */
public final class WildenChimeraLeap {
    private WildenChimeraLeap() {
    }

    /** True when the chimera has no target to leap at: none, or one that died or left the world. */
    public static boolean targetGone(final Mob chimera) {
        final LivingEntity target = chimera.getTarget();
        return target == null || !target.isAlive();
    }
}
