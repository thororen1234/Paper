package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TransientCraftingContainer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after TransientCraftingContainer/transaction", "after TransientCraftingContainer/currentRecipe", """
            private RecipeHolder<net.minecraft.world.item.crafting.CraftingRecipe> currentRecipe; // Paper - use correct generic
        """);
        source.replace("head TransientCraftingContainer/getCurrentRecipe()", "head TransientCraftingContainer/getCurrentRecipe()/block", """
            public RecipeHolder<net.minecraft.world.item.crafting.CraftingRecipe> getCurrentRecipe() { // Paper - use correct generic
        """);
        source.replace("head TransientCraftingContainer/setCurrentRecipe(RecipeHolder<?>)", "head TransientCraftingContainer/setCurrentRecipe(RecipeHolder<?>)/block", """
            public void setCurrentRecipe(RecipeHolder<net.minecraft.world.item.crafting.CraftingRecipe> currentRecipe) { // Paper - use correct generic
        """);
    }
}
