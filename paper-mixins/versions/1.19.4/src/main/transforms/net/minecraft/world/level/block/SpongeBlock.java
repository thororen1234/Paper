package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SpongeBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after SpongeBlock/removeWaterBreadthFirstSearch(Level, BlockPos)/tileentity", "after SpongeBlock/removeWaterBreadthFirstSearch(Level, BlockPos)/call dropResources", """
                                // Paper start
                                if (block.getHandle().getMaterial() == Material.AIR) {
                                    dropResources(iblockdata, world, blockposition2, tileentity);
                                }
                                // Paper end
        """);
    }
}
