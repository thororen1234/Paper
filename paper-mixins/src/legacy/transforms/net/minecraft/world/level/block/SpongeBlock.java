package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SpongeBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.21.3 {
            "before SpongeBlock/removeWaterBreadthFirstSearch(Level, BlockPos)/use tileentity",
            //?} else {
            /*"before SpongeBlock/removeWaterBreadthFirstSearch(Level, BlockPos)/call dropResources",
            *///?}
            """
                                // Paper start - Fix SpongeAbsortEvent handling
                                if (block.getHandle().isAir()) {
        """);
        source.insert(
            //? if >= 1.21.3 {
            "after SpongeBlock/removeWaterBreadthFirstSearch(Level, BlockPos)/use tileentity",
            //?} else {
            /*"after SpongeBlock/removeWaterBreadthFirstSearch(Level, BlockPos)/call dropResources",
            *///?}
            """
                                }
                                // Paper end - Fix SpongeAbsortEvent handling
        """);
    }
}
