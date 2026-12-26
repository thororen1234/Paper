package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PointedDripstoneBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.21.3 {
        source.replace("PointedDripstoneBlock/onProjectileHit(Level, BlockState, BlockHitResult, Projectile)/use org", """
                            if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(projectile, blockposition, state.getFluidState().createLegacyBlock())) { // Paper - fix wrong block state
        """);
        source.replace("PointedDripstoneBlock/maybeTransferFluid(BlockState, ServerLevel, BlockPos, float)/call setBlockAndUpdate",
        //?} else {
        /*source.replace("before PointedDripstoneBlock/onProjectileHit(Level, BlockState, BlockHitResult, Projectile)/call defaultBlockState", "before PointedDripstoneBlock/onProjectileHit(Level, BlockState, BlockHitResult, Projectile)/return", """
                        if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(projectile, blockposition, state.getFluidState().createLegacyBlock())) { // Paper - fix wrong block state
        """);
        source.replace("before PointedDripstoneBlock/maybeTransferFluid(BlockState, ServerLevel, BlockPos, float)/call setBlockAndUpdate", "before PointedDripstoneBlock/maybeTransferFluid(BlockState, ServerLevel, BlockPos, float)/call pushEntitiesUp",
        *///?}
            """
                                        // Paper start - Call BlockFormEvent
                                        if (org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockFormEvent(world, ((PointedDripstoneBlock.FluidInfo) optional.get()).pos, iblockdata1)) {
        """);
        source.insert("tail PointedDripstoneBlock/maybeTransferFluid(BlockState, ServerLevel, BlockPos, float)/block [10/12]", """
                                        }
                                        // Paper end - Call BlockFormEvent
        """);
    }
}
