package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ItemBlock/interactWith(ItemStack, EntityHuman, World, BlockPosition, EnumDirection, float, float, float)/null_literal", "before ItemBlock/interactWith(ItemStack, EntityHuman, World, BlockPosition, EnumDirection, float, float, float)/i", """
                } else if (world.a(this.a, blockposition, false, enumdirection, entityhuman, itemstack)) { // PaperSpigot - Pass entityhuman instead of null
        """);
    }
}
