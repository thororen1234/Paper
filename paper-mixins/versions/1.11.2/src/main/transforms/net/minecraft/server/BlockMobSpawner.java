package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockMobSpawner implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BlockMobSpawner/dropNaturally(World, BlockPosition, IBlockData, float, int)/j", """
                /* CraftBukkit start - Delegate to getExpDrop
        """);
        source.insert("tail BlockMobSpawner/dropNaturally(World, BlockPosition, IBlockData, float, int)", """
                */
            }

            @Override
            public int getExpDrop(World world, IBlockData iblockdata, int enchantmentLevel) {
                int j = 15 + world.random.nextInt(15) + world.random.nextInt(15);

                return j;
                // CraftBukkit end
        """);
    }
}
