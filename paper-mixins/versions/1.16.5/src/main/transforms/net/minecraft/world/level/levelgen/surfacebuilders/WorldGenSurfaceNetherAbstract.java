package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.surfacebuilders;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldGenSurfaceNetherAbstract implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("WorldGenSurfaceNetherAbstract/a(Random, IChunkAccess, BiomeBase, int, int, int, double, IBlockData, IBlockData, int, long, WorldGenSurfaceConfigurationBase)/k2", """
                for (int k2 = k; k2 >= 0; --k2) { // Paper - fix MC-187716 - use configured height
        """);
    }
}
