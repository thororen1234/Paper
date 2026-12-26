package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockOre implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BlockOre/dropNaturally(IBlockData, World, BlockPosition, float, int)/not_equal_to", """
                /* CraftBukkit start - Delegated to getExpDrop
        """);
        source.insert("after BlockOre/dropNaturally(IBlockData, World, BlockPosition, float, int)/if [1/2]", """
                // */
        """);
        source.insert("tail BlockOre/dropNaturally(IBlockData, World, BlockPosition, float, int)", """
            }

            @Override
            public int getExpDrop(IBlockData iblockdata, World world, BlockPosition blockposition, int enchantmentLevel) {
                if (this.getDropType(iblockdata, world, blockposition, enchantmentLevel) != this) {
                    int j = 0;

                    if (this == Blocks.COAL_ORE) {
                        j = MathHelper.nextInt(world.random, 0, 2);
                    } else if (this == Blocks.DIAMOND_ORE) {
                        j = MathHelper.nextInt(world.random, 3, 7);
                    } else if (this == Blocks.EMERALD_ORE) {
                        j = MathHelper.nextInt(world.random, 3, 7);
                    } else if (this == Blocks.LAPIS_ORE) {
                        j = MathHelper.nextInt(world.random, 2, 5);
                    } else if (this == Blocks.NETHER_QUARTZ_ORE) {
                        j = MathHelper.nextInt(world.random, 2, 5);
                    }

                    return j;
                }

                return 0;
                // CraftBukkit end
        """);
    }
}
