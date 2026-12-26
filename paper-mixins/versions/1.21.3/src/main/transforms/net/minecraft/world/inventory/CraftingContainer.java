package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CraftingContainer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before CraftingContainer/getCurrentRecipe()", "after CraftingContainer/getCurrentRecipe()/modifiers", """
            default RecipeHolder<net.minecraft.world.item.crafting.CraftingRecipe> getCurrentRecipe() { // Paper - use correct generic
        """);
        source.replace("before CraftingContainer/setCurrentRecipe(RecipeHolder<?>)", "tail CraftingContainer/setCurrentRecipe(RecipeHolder<?>)", """
            default void setCurrentRecipe(RecipeHolder<net.minecraft.world.item.crafting.CraftingRecipe> recipe) { // Paper - use correct generic
        """);
    }
}
