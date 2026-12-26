package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TileEntityBanner implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.10.2 {
            "after TileEntityBanner/a(ItemStack)/call d",
            //?} else {
            /*"after TileEntityBanner/a(ItemStack)/type_cast",
            *///?}
            """
                        // CraftBukkit start
                        while (this.patterns.size() > 20) {
                            this.patterns.remove(20);
                        }
                        // CraftBukkit end
        """);
        source.insert("after TileEntityBanner/a(NBTTagCompound)/int_literal", """
                // CraftBukkit start
                while (this.patterns.size() > 20) {
                    this.patterns.remove(20);
                }
                // CraftBukkit end
        """);
    }
}
