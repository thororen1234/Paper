package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SpongeBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before SpongeBlock/removeWaterBreadthFirstSearch(Level, BlockPos)/use tileentity", """
                                // Paper start - Fix SpongeAbsortEvent handling
                                if (block.getHandle().isAir()) {
        """);
        source.insert("after SpongeBlock/removeWaterBreadthFirstSearch(Level, BlockPos)/use tileentity", """
                                }
                                // Paper end - Fix SpongeAbsortEvent handling
        """);
    }
}
