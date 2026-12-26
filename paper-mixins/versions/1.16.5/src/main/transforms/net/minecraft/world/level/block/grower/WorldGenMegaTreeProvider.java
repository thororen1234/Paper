package io.papermc.paper.transforms.net.minecraft.world.level.block.grower;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldGenMegaTreeProvider implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after WorldGenMegaTreeProvider/a(WorldServer, ChunkGenerator, BlockPosition, IBlockData, Random, int, int)/type_cast", """
                    setTreeType(worldgenfeatureconfigured); // CraftBukkit
        """);
    }
}
