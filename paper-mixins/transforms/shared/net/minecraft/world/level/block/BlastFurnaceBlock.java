package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlastFurnaceBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before BlastFurnaceBlock/openContainer(Level, BlockPos, Player)/instance_of", "after BlastFurnaceBlock/openContainer(Level, BlockPos, Player)/call openMenu", """
                if (blockEntity instanceof BlastFurnaceBlockEntity && player.openMenu((MenuProvider)blockEntity).isPresent()) { // Paper - Fix InventoryOpenEvent cancellation
        """);
    }
}
