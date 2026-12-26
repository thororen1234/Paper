package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BrewingStandBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after BrewingStandBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/blockEntity", "after BrewingStandBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/type_cast", """
                    if (blockEntity instanceof BrewingStandBlockEntity && player.openMenu((BrewingStandBlockEntity)blockEntity).isPresent()) { // Paper - Fix InventoryOpenEvent cancellation
        """);
    }
}
