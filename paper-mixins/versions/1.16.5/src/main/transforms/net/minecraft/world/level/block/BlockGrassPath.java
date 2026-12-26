package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockGrassPath implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head BlockGrassPath/tickAlways(IBlockData, WorldServer, BlockPosition, Random)/block", """
                // CraftBukkit start - do not fade if the block is valid here
                if (iblockdata.canPlace(worldserver, blockposition)) {
                    return;
                }
                // CraftBukkit end
        """);
    }
}
