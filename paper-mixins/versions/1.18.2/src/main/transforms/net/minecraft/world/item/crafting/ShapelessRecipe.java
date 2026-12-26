package io.papermc.paper.transforms.net.minecraft.world.item.crafting;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ShapelessRecipe implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ShapelessRecipe/matches(CraftingContainer, Level)/j", """
                // Paper start
                java.util.List<ItemStack> providedItems = new java.util.ArrayList<>();
                co.aikar.util.Counter<ItemStack> matchedProvided = new co.aikar.util.Counter<>();
                co.aikar.util.Counter<Ingredient> matchedIngredients = new co.aikar.util.Counter<>();
                // Paper end
        """);
        source.replace("after ShapelessRecipe/matches(CraftingContainer, Level)/call isEmpty", "after ShapelessRecipe/matches(CraftingContainer, Level)/call accountStack", """
                        // Paper start
                        itemstack = itemstack.copy();
                        providedItems.add(itemstack);
                        for (Ingredient ingredient : ingredients) {
                            if (ingredient.test(itemstack)) {
                                matchedProvided.increment(itemstack);
                                matchedIngredients.increment(ingredient);
                            }
                        }
                        // Paper end
        """);
        source.replace("before ShapelessRecipe/matches(CraftingContainer, Level)/return", "tail ShapelessRecipe/matches(CraftingContainer, Level)", """
                // Paper start
                if (matchedProvided.isEmpty() || matchedIngredients.isEmpty()) {
                    return false;
                }
                java.util.List<Ingredient> ingredients = new java.util.ArrayList<>(this.ingredients);
                providedItems.sort(java.util.Comparator.comparingInt((ItemStack c) -> (int) matchedProvided.getCount(c)).reversed());
                ingredients.sort(java.util.Comparator.comparingInt((Ingredient c) -> (int) matchedIngredients.getCount(c)));

                PROVIDED:
                for (ItemStack provided : providedItems) {
                    for (Iterator<Ingredient> itIngredient = ingredients.iterator(); itIngredient.hasNext(); ) {
                        Ingredient ingredient = itIngredient.next();
                        if (ingredient.test(provided)) {
                            itIngredient.remove();
                            continue PROVIDED;
                        }
                    }
                    return false;
                }
                return ingredients.isEmpty();
                // Paper end
        """);
    }
}
