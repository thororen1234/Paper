package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FurnaceBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before FurnaceBlock/openContainer(Level, BlockPos, Player)/instance_of", "after FurnaceBlock/openContainer(Level, BlockPos, Player)/call openMenu", """
                if (blockEntity instanceof FurnaceBlockEntity && player.openMenu((MenuProvider)blockEntity).isPresent()) { // Paper - Fix InventoryOpenEvent cancellation
        """);
    }
}
