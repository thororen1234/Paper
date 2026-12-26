package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockMobSpawner implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BlockMobSpawner/dropNaturally(IBlockData, World, BlockPosition, float, int)/j", """
                /* CraftBukkit start - Delegate to getExpDrop
        """);
        source.insert("tail BlockMobSpawner/dropNaturally(IBlockData, World, BlockPosition, float, int)", """
                */
            }

            @Override
            public int getExpDrop(IBlockData iblockdata, World world, BlockPosition blockposition, int enchantmentLevel) {
                int j = 15 + world.random.nextInt(15) + world.random.nextInt(15);

                return j;
                // CraftBukkit end
        """);
    }
}
