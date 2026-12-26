package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TileEntityBanner implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after TileEntityBanner/a(ItemStack, boolean)/call getList", """
                    // CraftBukkit start
                    while (this.patterns.size() > 20) {
                        this.patterns.remove(20);
                    }
                    // CraftBukkit end
        """);
        source.insert("after TileEntityBanner/load(NBTTagCompound)/call getList", """
                // CraftBukkit start
                while (this.patterns.size() > 20) {
                    this.patterns.remove(20);
                }
                // CraftBukkit end
        """);
    }
}
