package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SmokerBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before SmokerBlock/openContainer(Level, BlockPos, Player)/instance_of", "after SmokerBlock/openContainer(Level, BlockPos, Player)/call openMenu", """
                if (blockEntity instanceof SmokerBlockEntity smoker && player.openMenu(smoker).isPresent()) { // Paper - Fix InventoryOpenEvent cancellation
        """);
    }
}
