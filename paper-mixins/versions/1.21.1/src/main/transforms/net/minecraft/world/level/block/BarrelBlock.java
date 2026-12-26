package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BarrelBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after BarrelBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/blockEntity", "after BarrelBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/type_cast", """
                    if (blockEntity instanceof BarrelBlockEntity && player.openMenu((BarrelBlockEntity)blockEntity).isPresent()) { // Paper - Fix InventoryOpenEvent cancellation
        """);
    }
}
