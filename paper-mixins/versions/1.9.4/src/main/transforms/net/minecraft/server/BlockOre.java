package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockOre implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BlockOre/dropNaturally(World, BlockPosition, IBlockData, float, int)/not_equal_to", """
                /* CraftBukkit start - Delegated to getExpDrop
        """);
        source.insert("after BlockOre/dropNaturally(World, BlockPosition, IBlockData, float, int)/if [1/2]", """
                // */
        """);
        source.insert("tail BlockOre/dropNaturally(World, BlockPosition, IBlockData, float, int)", """
            }

            @Override
            public int getExpDrop(World world, IBlockData iblockdata, int i) {
                if (this.getDropType(iblockdata, world.random, i) != Item.getItemOf(this)) {
                    int j = 0;

                    if (this == Blocks.COAL_ORE) {
                        j = MathHelper.nextInt(world.random, 0, 2);
                    } else if (this == Blocks.DIAMOND_ORE) {
                        j = MathHelper.nextInt(world.random, 3, 7);
                    } else if (this == Blocks.EMERALD_ORE) {
                        j = MathHelper.nextInt(world.random, 3, 7);
                    } else if (this == Blocks.LAPIS_ORE) {
                        j = MathHelper.nextInt(world.random, 2, 5);
                    } else if (this == Blocks.QUARTZ_ORE) {
                        j = MathHelper.nextInt(world.random, 2, 5);
                    }

                    return j;
                }

                return 0;
                // CraftBukkit end
        """);
        source.insert("before BlockOre/getDropData(IBlockData)", """
            public int getDropData(World world, BlockPosition blockposition) {
                return 0;
            }

        """);
    }
}
