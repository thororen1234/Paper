package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldGenPackedIce2 implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head WorldGenPackedIce2/generate(World, Random, BlockPosition)/block [10/21]", "tail WorldGenPackedIce2/generate(World, Random, BlockPosition)/block [10/21]", """
                                        world.setTypeUpdate(blockposition.a(i1, k, j1), Blocks.PACKED_ICE.getBlockData()); // Spigot
        """);
        source.replace("head WorldGenPackedIce2/generate(World, Random, BlockPosition)/block [12/21]", "tail WorldGenPackedIce2/generate(World, Random, BlockPosition)/block [12/21]", """
                                            world.setTypeUpdate(blockposition.a(i1, -k, j1), Blocks.PACKED_ICE.getBlockData()); // Spigot
        """);
        source.replace("after WorldGenPackedIce2/generate(World, Random, BlockPosition)/use block1", "after WorldGenPackedIce2/generate(World, Random, BlockPosition)/call a [8/8]", """
                                        world.setTypeUpdate(blockposition1, Blocks.PACKED_ICE.getBlockData()); // Spigot
        """);
    }
}
