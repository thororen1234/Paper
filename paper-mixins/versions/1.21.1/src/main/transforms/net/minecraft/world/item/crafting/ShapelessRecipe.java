package io.papermc.paper.transforms.net.minecraft.world.item.crafting;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ShapelessRecipe implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ShapelessRecipe", "head ShapelessRecipe", """
        public class ShapelessRecipe extends io.papermc.paper.inventory.recipe.RecipeBookExactChoiceRecipe<CraftingInput> implements CraftingRecipe { // Paper - improve exact recipe choices
        """);
        source.insert("tail ShapelessRecipe/<init>(String, CraftingBookCategory, ItemStack, NonNullList<Ingredient>)", """
                this.checkExactIngredients(); // Paper - improve exact recipe choices
        """);
        source.replace("head ShapelessRecipe/matches(CraftingInput, Level)", "tail ShapelessRecipe/matches(CraftingInput, Level)", """
                // Paper start - unwrap ternary & better exact choice recipes
                if (input.ingredientCount() != this.ingredients.size()) {
                    return false;
                }
                if (input.size() == 1 && this.ingredients.size() == 1) {
                    return this.ingredients.getFirst().test(input.getItem(0));
                }
                input.stackedContents().initializeExtras(this, input); // setup stacked contents for this recipe
                final boolean canCraft = input.stackedContents().canCraft(this, null);
                input.stackedContents().resetExtras();
                return canCraft;
                // Paper end - unwrap ternary & better exact choice recipes
        """);
    }
}
