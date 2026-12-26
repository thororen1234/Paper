package io.papermc.paper.transforms.net.minecraft.recipebook;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerPlaceRecipe implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ServerPlaceRecipe/recipeClicked(ServerPlayer, RecipeHolder<? extends Recipe<C>>, boolean)/call clear", """
                        this.stackedContents.initialize(recipe.value()); // Paper - Improve exact choice recipe ingredients
        """);
        //? if >= 1.20.6 {
        source.replace("after ServerPlaceRecipe/handleRecipeClicked(RecipeHolder<? extends Recipe<C>>, boolean)/m", "after ServerPlaceRecipe/handleRecipeClicked(RecipeHolder<? extends Recipe<C>>, boolean)/itemStack2", """
                        ItemStack itemStack2 = StackedContents.fromStackingIndexWithExtras(m, this.stackedContents); // Paper - Improve exact choice recipe ingredients
        """);
        //?} else {
        /*source.replace("after ServerPlaceRecipe/handleRecipeClicked(RecipeHolder<? extends Recipe<C>>, boolean)/m", "after ServerPlaceRecipe/handleRecipeClicked(RecipeHolder<? extends Recipe<C>>, boolean)/n", """
                        int n = StackedContents.maxStackSizeFromStackingIndex(m, this.stackedContents); // Paper - Improve exact choice recipe ingredients
        """);
        *///?}
        source.replace("after ServerPlaceRecipe/addItemToSlot(Iterator<Integer>, int, int, int, int)/slot2", "before ServerPlaceRecipe/addItemToSlot(Iterator<Integer>, int, int, int, int)/if", """
                // Paper start - Improve exact choice recipe ingredients
                final int itemId = inputs.next();
                ItemStack itemStack = null;
                boolean isExact = false;
                if (this.stackedContents.extrasMap != null && itemId >= net.minecraft.core.registries.BuiltInRegistries.ITEM.size()) {
                    itemStack = StackedContents.fromStackingIndexExtras(itemId, this.stackedContents.extrasMap).copy();
                    isExact = true;
                }
                if (itemStack == null) {
                    itemStack = StackedContents.fromStackingIndex(itemId);
                }
                // Paper end - Improve exact choice recipe ingredients
        """);
        source.replace("after ServerPlaceRecipe/addItemToSlot(Iterator<Integer>, int, int, int, int)/i", "after ServerPlaceRecipe/addItemToSlot(Iterator<Integer>, int, int, int, int)/call moveItemToGrid", """
                        this.moveItemToGrid(slot2, itemStack, isExact); // Paper - Improve exact choice recipe ingredients
        """);
        source.insert("before ServerPlaceRecipe/moveItemToGrid(Slot, ItemStack)", """
            @Deprecated @io.papermc.paper.annotation.DoNotUse // Paper - Improve exact choice recipe ingredients
        """);
        source.replace("head ServerPlaceRecipe/moveItemToGrid(Slot, ItemStack)", "after ServerPlaceRecipe/moveItemToGrid(Slot, ItemStack)/i", """
                // Paper start - Improve exact choice recipe ingredients
                this.moveItemToGrid(slot, stack, false);
            }
            protected void moveItemToGrid(Slot slot, ItemStack stack, final boolean isExact) {
                int i = isExact ? this.inventory.findSlotMatchingItem(stack) : this.inventory.findSlotMatchingUnusedItem(stack);
                // Paper end - Improve exact choice recipe ingredients
        """);
    }
}
