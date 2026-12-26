package io.papermc.paper.transforms.net.minecraft.recipebook;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerPlaceRecipe implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ServerPlaceRecipe/placeRecipe(ServerPlaceRecipe.CraftingMenuAccess<R>, int, int, List<Slot>, List<Slot>, Inventory, RecipeHolder<R>, boolean, boolean)/call fillStackedContents", """
                    stackedItemContents.initializeExtras(recipe.value(), null); // Paper - Improve exact choice recipe ingredients
        """);
        source.replace("ServerPlaceRecipe/placeRecipe(RecipeHolder<R>, StackedItemContents)/list", """
                List<io.papermc.paper.inventory.recipe.ItemOrExact> list = new ArrayList<>(); // Paper - Improve exact choice recipe ingredients
        """);
        source.replace("ServerPlaceRecipe/placeRecipe(RecipeHolder<R>, StackedItemContents)/holder", """
                                io.papermc.paper.inventory.recipe.ItemOrExact holder = list.get(item1); // Paper - Improve exact choice recipe ingredients
        """);
        source.replace("before ServerPlaceRecipe/clampToMaxStackSize(int, List<Holder<Item>>)", "after ServerPlaceRecipe/clampToMaxStackSize(int, List<Holder<Item>>)/call min", """
            // Paper start - Improve exact choice recipe ingredients
            private static int clampToMaxStackSize(int amount, List<io.papermc.paper.inventory.recipe.ItemOrExact> items) {
                for (io.papermc.paper.inventory.recipe.ItemOrExact holder : items) {
                    amount = Math.min(amount, holder.getMaxStackSize());
                    // Paper end - Improve exact choice recipe ingredients
        """);
        source.replace("before ServerPlaceRecipe/moveItemToGrid(Slot, Holder<Item>, int)", "after ServerPlaceRecipe/moveItemToGrid(Slot, Holder<Item>, int)/item", """
            private int moveItemToGrid(Slot slot, io.papermc.paper.inventory.recipe.ItemOrExact item, int count) { // Paper - Improve exact choice recipe ingredients
        """);
    }
}
