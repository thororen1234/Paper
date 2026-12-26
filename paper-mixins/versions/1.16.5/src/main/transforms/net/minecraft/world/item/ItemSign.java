package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemSign implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ItemSign/<init>(Item.Info, Block, Block)", """
            public static BlockPosition openSign; // CraftBukkit

        """);
        source.replace("ItemSign/a(BlockPosition, World, EntityHuman, ItemStack, IBlockData)/type_cast", """
                    // CraftBukkit start - SPIGOT-4678
                    // entityhuman.openSign((TileEntitySign) world.getTileEntity(blockposition));
                    ItemSign.openSign = blockposition;
                    // CraftBukkit end
        """);
    }
}
