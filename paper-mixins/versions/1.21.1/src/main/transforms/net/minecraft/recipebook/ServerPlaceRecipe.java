package io.papermc.paper.transforms.net.minecraft.recipebook;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerPlaceRecipe implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ServerPlaceRecipe/recipeClicked(ServerPlayer, RecipeHolder<R>, boolean)/call clear", """
                        this.stackedContents.initializeExtras(recipe.value(), null); // Paper - Improve exact choice recipe ingredients
        """);
        source.replace("after ServerPlaceRecipe/handleRecipeClicked(RecipeHolder<R>, boolean)/m", "after ServerPlaceRecipe/handleRecipeClicked(RecipeHolder<R>, boolean)/itemStack2", """
                        ItemStack itemStack2 = StackedContents.fromStackingIndexWithExtras(m, this.stackedContents); // Paper - Improve exact choice recipe ingredients
        """);
        source.replace("after ServerPlaceRecipe/addItemToSlot(Integer, int, int, int, int)/slot2", "after ServerPlaceRecipe/addItemToSlot(Integer, int, int, int, int)/itemStack", """
                // Paper start - Improve exact choice recipe ingredients
                ItemStack itemStack = null;
                boolean isExact = false;
                if (this.stackedContents.extrasMap != null && input >= net.minecraft.core.registries.BuiltInRegistries.ITEM.size()) {
                    itemStack = StackedContents.fromStackingIndexExtras(input, this.stackedContents.extrasMap).copy();
                    isExact = true;
                }
                if (itemStack == null) {
                    itemStack = StackedContents.fromStackingIndex(input);
                }
                // Paper end - Improve exact choice recipe ingredients
        """);
        source.replace("before ServerPlaceRecipe/addItemToSlot(Integer, int, int, int, int)/assignment", "before ServerPlaceRecipe/addItemToSlot(Integer, int, int, int, int)/equal_to", """
                        i = this.moveItemToGrid(slot2, itemStack, i, isExact); // Paper - Improve exact choice recipe ingredients
        """);
        source.insert("before ServerPlaceRecipe/moveItemToGrid(Slot, ItemStack, int)", """
            @Deprecated @io.papermc.paper.annotation.DoNotUse // Paper - Improve exact choice recipe ingredients

        """);
        source.replace("head ServerPlaceRecipe/moveItemToGrid(Slot, ItemStack, int)", "after ServerPlaceRecipe/moveItemToGrid(Slot, ItemStack, int)/j", """
                // Paper start - Improve exact choice recipe ingredients
                return this.moveItemToGrid(slot, stack, i, false);
            }
            protected int moveItemToGrid(Slot slot, ItemStack stack, int i, final boolean isExact) {
                int j = isExact ? this.inventory.findSlotMatchingItem(stack) : this.inventory.findSlotMatchingUnusedItem(stack);
                // Paper end - Improve exact choice recipe ingredients
        """);
    }
}
