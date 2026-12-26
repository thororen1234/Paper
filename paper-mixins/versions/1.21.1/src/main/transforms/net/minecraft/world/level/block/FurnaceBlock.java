package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FurnaceBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before FurnaceBlock/openContainer(Level, BlockPos, Player)/if", "after FurnaceBlock/openContainer(Level, BlockPos, Player)/type_cast", """
                if (blockEntity instanceof FurnaceBlockEntity && player.openMenu((MenuProvider)blockEntity).isPresent()) { // Paper - Fix InventoryOpenEvent cancellation
        """);
    }
}
