package io.papermc.paper.transforms.net.minecraft.recipebook;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerPlaceRecipe implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ServerPlaceRecipe/placeRecipe(ServerPlaceRecipe.CraftingMenuAccess<R>, int, int, List<Slot>, List<Slot>, Inventory, RecipeHolder<R>, boolean, boolean)/call fillStackedContents", """
                availableItems.initializeExtras(recipe.value(), null); // Paper - Improve exact choice recipe ingredients
        """);
        source.replace("ServerPlaceRecipe/placeRecipe(RecipeHolder<R>, StackedItemContents)/new ArrayList<>", """
                List<io.papermc.paper.inventory.recipe.ItemOrExact> itemsUsedPerIngredient = new ArrayList<>(); // Paper - Improve exact choice recipe ingredients
        """);
        source.replace("ServerPlaceRecipe/placeRecipe(RecipeHolder<R>, StackedItemContents)/itemUsed", """
                                io.papermc.paper.inventory.recipe.ItemOrExact itemUsed = itemsUsedPerIngredient.get(ingredientIndex); // Paper - Improve exact choice recipe ingredients
        """);
        source.replace("before ServerPlaceRecipe/clampToMaxStackSize(int, List<Holder<Item>>)", "after ServerPlaceRecipe/clampToMaxStackSize(int, List<Holder<Item>>)/call min", """
            // Paper start - Improve exact choice recipe ingredients
            private static int clampToMaxStackSize(int value, final List<io.papermc.paper.inventory.recipe.ItemOrExact> items) {
                for (io.papermc.paper.inventory.recipe.ItemOrExact item : items) {
                    value = Math.min(value, item.getMaxStackSize());
                    // Paper end - Improve exact choice recipe ingredients
        """);
        source.replace("ServerPlaceRecipe/moveItemToGrid(Slot, Holder<Item>, int)/count", """
            private int moveItemToGrid(final Slot targetSlot, final io.papermc.paper.inventory.recipe.ItemOrExact itemInInventory, final int count) { // Paper - Improve exact choice recipe ingredients
        """);
    }
}
