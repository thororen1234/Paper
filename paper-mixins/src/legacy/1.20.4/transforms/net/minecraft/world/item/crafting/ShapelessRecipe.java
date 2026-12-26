package io.papermc.paper.transforms.net.minecraft.world.item.crafting;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ShapelessRecipe implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ShapelessRecipe", "head ShapelessRecipe", """
        public class ShapelessRecipe extends io.papermc.paper.inventory.recipe.RecipeBookExactChoiceRecipe<CraftingContainer> implements CraftingRecipe { // Paper - improve exact recipe choices
        """);
        source.insert("tail ShapelessRecipe/<init>(String, CraftingBookCategory, ItemStack, NonNullList<Ingredient>)", """
                this.checkExactIngredients(); // Paper - improve exact recipe choices
        """);
        source.insert("before ShapelessRecipe/matches(CraftingContainer, Level)/i", """
                autorecipestackmanager.initialize(this); // Paper - better exact choice recipes
        """);
    }
}
