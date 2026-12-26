package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemRecord implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head ItemRecord/interactWith(ItemStack, EntityHuman, World, BlockPosition, EnumDirection, float, float, float)/block [4/5]", """
                        // CraftBukkit Start
                        /*
        """);
        source.insert("after ItemRecord/interactWith(ItemStack, EntityHuman, World, BlockPosition, EnumDirection, float, float, float)/call b", """
                        */
                        // CraftBukkit End
        """);
    }
}
