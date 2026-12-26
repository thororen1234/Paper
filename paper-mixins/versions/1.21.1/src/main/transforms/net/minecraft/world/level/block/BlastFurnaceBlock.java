package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlastFurnaceBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before BlastFurnaceBlock/openContainer(Level, BlockPos, Player)/if", "after BlastFurnaceBlock/openContainer(Level, BlockPos, Player)/type_cast", """
                if (blockEntity instanceof BlastFurnaceBlockEntity && player.openMenu((MenuProvider)blockEntity).isPresent()) { // Paper - Fix InventoryOpenEvent cancellation
        """);
    }
}
