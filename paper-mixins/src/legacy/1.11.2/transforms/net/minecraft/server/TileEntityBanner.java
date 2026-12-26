package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TileEntityBanner implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.13.2 {
            "after TileEntityBanner/a(ItemStack, EnumColor)/call clone",
            //?} else {
            /*"after TileEntityBanner/a(ItemStack, boolean)/call getList",
            *///?}
            """
                    // CraftBukkit start
                    while (this.patterns.size() > 20) {
                        this.patterns.remove(20);
                    }
                    // CraftBukkit end
        """);
        //? if >= 1.13.2 {
        source.replace("TileEntityBanner/load(NBTTagCompound)/call a", """
                    this.a = MCUtil.getBaseComponentFromNbt("CustomName", nbttagcompound); // Paper - Catch ParseException
        """);
        source.insert("after TileEntityBanner/load(NBTTagCompound)/call getList",
        //?} else if >= 1.12.2 {
        /*source.insert("after TileEntityBanner/load(NBTTagCompound)/call getList",
        *///?} else {
        /*source.insert("after TileEntityBanner/a(NBTTagCompound)/call getList",
        *///?}
            """
                // CraftBukkit start
                while (this.patterns.size() > 20) {
                    this.patterns.remove(20);
                }
                // CraftBukkit end
        """);
    }
}
