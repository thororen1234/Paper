package io.papermc.paper.transforms.net.minecraft.world.entity.player;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StackedContents implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after StackedContents/contents", """
            @Nullable public io.papermc.paper.inventory.recipe.StackedContentsExtraMap extrasMap = null; // Paper - Improve exact choice recipe ingredients
        """);
        source.insert("head StackedContents/accountSimpleStack(ItemStack)", """
                if (this.extrasMap != null && !stack.getComponentsPatch().isEmpty() && this.extrasMap.accountStack(stack, Math.min(64, stack.getCount()))) return; // Paper - Improve exact choice recipe ingredients; max of 64 due to accountStack method below
        """);
        source.insert("after StackedContents/accountStack(ItemStack, int)/j", """
                    if (this.extrasMap != null && !stack.getComponentsPatch().isEmpty() && this.extrasMap.accountStack(stack, j)) return; // Paper - Improve exact choice recipe ingredients; if an exact ingredient, don't include it
        """);
        source.insert("before StackedContents/clear()", """
            // Paper start - Improve exact choice recipe ingredients
            public void initializeExtras(final Recipe<?> recipe, @Nullable final net.minecraft.world.item.crafting.CraftingInput input) {
                this.extrasMap = new io.papermc.paper.inventory.recipe.StackedContentsExtraMap(this, recipe);
                if (input != null) this.extrasMap.accountInput(input);
            }

            public void resetExtras() {
                if (this.extrasMap != null && !this.contents.isEmpty()) {
                    this.extrasMap.resetExtras();
                }
                this.extrasMap = null;
            }

            public static ItemStack fromStackingIndexWithExtras(final int itemId, @Nullable final StackedContents contents) {
                if (contents != null && contents.extrasMap != null && itemId >= BuiltInRegistries.ITEM.size()) {
                    return fromStackingIndexExtras(itemId, contents.extrasMap);
                }
                return fromStackingIndex(itemId);
            }

            public static ItemStack fromStackingIndexExtras(final int itemId, final io.papermc.paper.inventory.recipe.StackedContentsExtraMap extrasMap) {
                return extrasMap.getById(itemId).copy();
            }
            // Paper end - Improve exact choice recipe ingredients

        """);
        source.replace("after StackedContents/RecipePicker/<init>(Recipe<?>)/i", "after StackedContents/RecipePicker/<init>(Recipe<?>)/intList", """
                        IntList intList = this.getStackingIds(this.ingredients.get(i)); // Paper - Improve exact choice recipe ingredients
        """);
        source.replace("after StackedContents/RecipePicker/getUniqueAvailableIngredientItems()/ingredient", "after StackedContents/RecipePicker/getUniqueAvailableIngredientItems()/call addAll", """
                        intCollection.addAll(this.getStackingIds(ingredient)); // Paper - Improve exact choice recipe ingredients
        """);
        source.replace("StackedContents/RecipePicker/getMinIngredientCount()/k", """
                        for (int k : this.getStackingIds(ingredient)) { // Paper - Improve exact choice recipe ingredients
        """);
        source.insert("tail StackedContents/RecipePicker", """

                // Paper start - Improve exact choice recipe ingredients
                private IntList getStackingIds(final Ingredient ingredient) {
                    if (StackedContents.this.extrasMap != null) {
                        final IntList ids = StackedContents.this.extrasMap.extraStackingIds.get(ingredient);
                        if (ids != null) {
                            return ids;
                        }
                    }
                    return ingredient.getStackingIds();
                }
                // Paper end - Improve exact choice recipe ingredients
        """);
    }
}
