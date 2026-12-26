package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldGenMegaTreeProvider implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before WorldGenMegaTreeProvider/a(GeneratorAccess, ChunkGenerator<?>, BlockPosition, IBlockData, Random, int, int)/iblockdata1", """
                    setTreeType(worldgenfeatureconfigured); // CraftBukkit
        """);
    }
}
