package io.papermc.paper.transforms.net.minecraft.world.item.crafting;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractCookingRecipe implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before AbstractCookingRecipe", "head AbstractCookingRecipe",
        //? if >= 1.21.1 {
            """
        public abstract class AbstractCookingRecipe extends io.papermc.paper.inventory.recipe.RecipeBookExactChoiceRecipe<SingleRecipeInput> implements Recipe<SingleRecipeInput> { // Paper - improve exact recipe choices
        """);
        //?} else {
        /*    """
        public abstract class AbstractCookingRecipe extends io.papermc.paper.inventory.recipe.RecipeBookExactChoiceRecipe<Container> implements Recipe<Container> { // Paper - improve exact recipe choices
        """);
        *///?}
        source.insert("tail AbstractCookingRecipe/<init>(RecipeType<?>, String, CookingBookCategory, Ingredient, ItemStack, float, int)", """
                this.checkExactIngredients(); // Paper - improve exact recipe choices
        """);
    }
}
