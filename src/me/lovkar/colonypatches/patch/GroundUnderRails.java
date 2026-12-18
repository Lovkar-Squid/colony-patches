package me.lovkar.colonypatches.patch;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Safe Paths and the ground under a rail.
 *
 * Safe Paths (2.5.1) turns the block an entity stands on into a dirt path once enough path creators
 * (players and, with MineColonies, citizens) have walked over it. A rail has no collision, so an entity
 * walking along a rail line stands on the block UNDER the rail, and that block gets trampled. Safe Paths
 * only asks whether the new path can survive at that spot and never looks at the block above. A dirt path
 * is 15/16 of a block high, so it has no full top face, and a rail needs one to stay up: the neighbour
 * update that follows the conversion drops the rail as an item. MineColonies colonists walk rail lines every
 * day, so rails kept falling off.
 *
 * Pressure plates, redstone dust, torches, buttons, levers, signs and banners need firm ground in the same
 * way and are walked through in the same way, so they are protected too. Everything else stays as Safe
 * Paths has it: a ground block with nothing above it, with grass, snow or a fluid on it (replaceable) or
 * with a plant on it (BushBlock: flowers, saplings, crops and mushrooms, which trampling is meant to break)
 * is still trampled.
 *
 * Blocks with a collision shape (carpets, slabs, fences...) are not covered by this rule: an entity cannot
 * walk through them, and Safe Paths' own check of whether the new path can survive there applies as before.
 *
 * Used by mixin.safepaths.PathCreationEventMixin, which keeps such a block from counting passes at all.
 * Restoring an unused path to its original terrain is not touched.
 */
public final class GroundUnderRails {
    private GroundUnderRails() {
    }

    /** True when the block above {@code ground} must keep its support, so {@code ground} must not become a path. */
    public static boolean mustStayFirm(final BlockGetter level, final BlockPos ground) {
        final BlockPos abovePos = ground.above();
        final BlockState above = level.getBlockState(abovePos);
        if (above.is(BlockTags.RAILS)) {
            return true;
        }
        if (above.isAir() || above.canBeReplaced() || above.getBlock() instanceof BushBlock) {
            return false;
        }
        return above.getCollisionShape(level, abovePos).isEmpty();
    }
}
