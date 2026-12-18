package me.lovkar.colonypatches.mixin.safepaths;

import me.lovkar.colonypatches.patch.GroundUnderRails;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.Coerce;

/**
 * Safe Paths does not turn the ground under a rail (or a pressure plate, redstone dust, a torch...) into a
 * dirt path, because the block on top would lose its support and drop (see GroundUnderRails). Named by
 * string, so the mixin is simply skipped without Safe Paths. The trample counter of such a block is never
 * touched; everything else in Safe Paths, including restoring unused paths, runs as before.
 */
@Mixin(targets = "com.ahmetakif.safepaths.PathCreationEvent", remap = false)
public abstract class PathCreationEventMixin {
    /** handleTrample(ServerLevel, PathMemorySavedData, BlockPos, BlockState, long, LivingEntity): private static. */
    @Inject(method = "handleTrample", at = @At("HEAD"), cancellable = true, remap = false)
    private static void colony_patches$keepGroundUnderRails(final ServerLevel level, @Coerce final Object memory,
            final BlockPos pos, final BlockState state, final long gameTime, final LivingEntity entity,
            final CallbackInfo ci) {
        if (GroundUnderRails.mustStayFirm(level, pos)) {
            ci.cancel();
        }
    }
}
