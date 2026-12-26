package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PointedDripstoneBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before PointedDripstoneBlock/onProjectileHit(Level, BlockState, BlockHitResult, Projectile)/call isCancelled", "before PointedDripstoneBlock/onProjectileHit(Level, BlockState, BlockHitResult, Projectile)/return", """
                    if (CraftEventFactory.callEntityChangeBlockEvent(projectile, blockposition, state.getFluidState().createLegacyBlock()).isCancelled()) { // Paper
        """);
        source.replace("before PointedDripstoneBlock/maybeTransferFluid(BlockState, ServerLevel, BlockPos, float)/call setBlockAndUpdate", "before PointedDripstoneBlock/maybeTransferFluid(BlockState, ServerLevel, BlockPos, float)/call pushEntitiesUp", """
                                        // Paper start
                                        if (org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockFormEvent(world, ((PointedDripstoneBlock.FluidInfo) optional.get()).pos, iblockdata1)) {
        """);
        source.insert("tail PointedDripstoneBlock/maybeTransferFluid(BlockState, ServerLevel, BlockPos, float)/block [10/12]", """
                                        }
                                        //Paper end
        """);
    }
}
