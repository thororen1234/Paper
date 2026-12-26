package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockMobSpawner implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BlockMobSpawner/dropNaturally(IBlockData, WorldServer, BlockPosition, ItemStack)/i", """
                /* CraftBukkit start - Delegate to getExpDrop
        """);
        source.insert("tail BlockMobSpawner/dropNaturally(IBlockData, WorldServer, BlockPosition, ItemStack)", """
                */
            }

            @Override
            public int getExpDrop(IBlockData iblockdata, WorldServer worldserver, BlockPosition blockposition, ItemStack itemstack) {
                int i = 15 + worldserver.random.nextInt(15) + worldserver.random.nextInt(15);

                return i;
                // CraftBukkit end
        """);
    }
}
