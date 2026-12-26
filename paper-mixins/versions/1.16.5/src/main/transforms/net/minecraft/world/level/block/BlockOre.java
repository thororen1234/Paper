package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockOre implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BlockOre/dropNaturally(IBlockData, WorldServer, BlockPosition, ItemStack)/equal_to", """
                /* CraftBukkit start - Delegated to getExpDrop
        """);
        source.insert("after BlockOre/dropNaturally(IBlockData, WorldServer, BlockPosition, ItemStack)/if [1/2]", """
                // */
        """);
        source.insert("tail BlockOre", """

            @Override
            public int getExpDrop(IBlockData iblockdata, WorldServer worldserver, BlockPosition blockposition, ItemStack itemstack) {
                if (EnchantmentManager.getEnchantmentLevel(Enchantments.SILK_TOUCH, itemstack) == 0) {
                    int i = this.a(worldserver.random);

                    if (i > 0) {
                        return i;
                    }
                }

                return 0;
                // CraftBukkit end
            }
        """);
    }
}
