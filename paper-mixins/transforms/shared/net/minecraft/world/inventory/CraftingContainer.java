package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CraftingContainer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before CraftingContainer/asCraftInput()", """
            // CraftBukkit start
            default net.minecraft.world.item.crafting.@org.jspecify.annotations.Nullable RecipeHolder<net.minecraft.world.item.crafting.CraftingRecipe> getCurrentRecipe() {
                return null;
            }

            default void setCurrentRecipe(net.minecraft.world.item.crafting.@org.jspecify.annotations.Nullable RecipeHolder<net.minecraft.world.item.crafting.CraftingRecipe> recipe) {
            }
            // CraftBukkit end

        """);
    }
}
