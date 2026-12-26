package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SmokerBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before SmokerBlock/openContainer(Level, BlockPos, Player)/if", "after SmokerBlock/openContainer(Level, BlockPos, Player)/type_cast", """
                if (blockEntity instanceof SmokerBlockEntity && player.openMenu((MenuProvider)blockEntity).isPresent()) { // Paper - Fix InventoryOpenEvent cancellation
        """);
    }
}
