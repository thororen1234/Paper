package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.surfacebuilders;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NetherCappedSurfaceBuilder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("NetherCappedSurfaceBuilder/apply(Random, ChunkAccess, Biome, int, int, int, double, BlockState, BlockState, int, int, long, SurfaceBuilderBaseConfiguration)/p", """
                for(int p = height; p >= i; --p) { // Paper - fix MC-187716 - use configured height
        """);
    }
}
