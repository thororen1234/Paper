package io.papermc.paper.transforms.net.minecraft.world.item.crafting;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ShapedRecipe implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ShapedRecipe", "head ShapedRecipe", """
        public class ShapedRecipe extends io.papermc.paper.inventory.recipe.RecipeBookExactChoiceRecipe<CraftingContainer> implements CraftingRecipe { // Paper - improve exact recipe choices
        """);
        source.insert("tail ShapedRecipe/<init>(String, CraftingBookCategory, ShapedRecipePattern, ItemStack, boolean)", """
                this.checkExactIngredients(); // Paper - improve exact recipe choices
        """);
        //? if >= 1.20.6 {
        source.replace("before ShapedRecipe/toBukkitRecipe(NamespacedKey)/if", "after ShapedRecipe/toBukkitRecipe(NamespacedKey)/not_equal_to", """
                    if (choice != RecipeChoice.empty()) { // Paper
        """);
        //?}
    }
}
