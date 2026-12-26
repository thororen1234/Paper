package io.papermc.paper.transforms.net.minecraft.world.item.crafting;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ShapelessRecipes implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ShapelessRecipes", """
        // CraftBukkit start
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.craftbukkit.inventory.CraftRecipe;
        import org.bukkit.craftbukkit.inventory.CraftShapelessRecipe;
        // CraftBukkit end

        """);
        source.insert("after ShapelessRecipes/<init>(MinecraftKey, String, ItemStack, NonNullList<RecipeItemStack>)", """

            // CraftBukkit start
            @SuppressWarnings("unchecked")
            public org.bukkit.inventory.ShapelessRecipe toBukkitRecipe() {
                CraftItemStack result = CraftItemStack.asCraftMirror(this.result);
                CraftShapelessRecipe recipe = new CraftShapelessRecipe(result, this);
                recipe.setGroup(this.group);

                for (RecipeItemStack list : this.ingredients) {
                    recipe.addIngredient(CraftRecipe.toBukkit(list));
                }
                return recipe;
            }
            // CraftBukkit end
        """);
        source.insert("before ShapelessRecipes/a(InventoryCrafting, World)/j", """
                // Paper start
                java.util.List<ItemStack> providedItems = new java.util.ArrayList<>();
                co.aikar.util.Counter<ItemStack> matchedProvided = new co.aikar.util.Counter<>();
                co.aikar.util.Counter<RecipeItemStack> matchedIngredients = new co.aikar.util.Counter<>();
                // Paper end
        """);
        source.replace("after ShapelessRecipes/a(InventoryCrafting, World)/call isEmpty", "tail ShapelessRecipes/a(InventoryCrafting, World)/block [3/3]", """
                        // Paper start
                        itemstack = itemstack.cloneItemStack();
                        providedItems.add(itemstack);
                        for (RecipeItemStack ingredient : ingredients) {
                            if (ingredient.test(itemstack)) {
                                matchedProvided.increment(itemstack);
                                matchedIngredients.increment(ingredient);
                            }
                        }
                        // Paper end
        """);
        source.replace("before ShapelessRecipes/a(InventoryCrafting, World)/return", "tail ShapelessRecipes/a(InventoryCrafting, World)", """
                // Paper start
                if (matchedProvided.isEmpty() || matchedIngredients.isEmpty()) {
                    return false;
                }
                java.util.List<RecipeItemStack> ingredients = new java.util.ArrayList<>(this.ingredients);
                providedItems.sort(java.util.Comparator.comparingInt((ItemStack c) -> (int) matchedProvided.getCount(c)).reversed());
                ingredients.sort(java.util.Comparator.comparingInt((RecipeItemStack c) -> (int) matchedIngredients.getCount(c)));

                PROVIDED:
                for (ItemStack provided : providedItems) {
                    for (Iterator<RecipeItemStack> itIngredient = ingredients.iterator(); itIngredient.hasNext(); ) {
                        RecipeItemStack ingredient = itIngredient.next();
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
