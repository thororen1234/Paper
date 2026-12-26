package io.papermc.paper.transforms.net.minecraft.world.item.crafting;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RecipeItemStack implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after RecipeItemStack/d", """
            public boolean exact; // CraftBukkit
        """);
        source.insert("before RecipeItemStack/test(ItemStack)/call getItem", """
                            // CraftBukkit start
                            if (exact) {
                                if (itemstack1.getItem() == itemstack.getItem() && ItemStack.equals(itemstack, itemstack1)) {
                                    return true;
                                }

                                continue;
                            }
                            // CraftBukkit end
        """);
    }
}
