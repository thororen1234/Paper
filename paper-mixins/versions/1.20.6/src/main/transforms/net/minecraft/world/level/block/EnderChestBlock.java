package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EnderChestBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after EnderChestBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/blockPos", "after EnderChestBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/call getBlockState", """
                    if (world.getBlockState(blockPos).isRedstoneConductor(world, blockPos)) { // Paper - diff on change; make sure that EnderChest#isBlocked uses the same logic
        """);
    }
}
