package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemSign implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.14.4 {
        source.insert("head ItemSign", """

            public static BlockPosition openSign; // CraftBukkit
        """);
        //?} else {
        /*source.insert("before ItemSign/<init>(Item.Info)", """
            public static BlockPosition openSign; // CraftBukkit
        \s\s\s\s
        """);
        *///?}
        source.replace("ItemSign/a(BlockPosition, World, EntityHuman, ItemStack, IBlockData)/type_cast", """
                    // CraftBukkit start - SPIGOT-4678
                    // entityhuman.openSign((TileEntitySign) world.getTileEntity(blockposition));
                    ItemSign.openSign = blockposition;
                    // CraftBukkit end
        """);
    }
}
