package io.papermc.paper.transforms.net.minecraft.world.entity.player;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StackedItemContents implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("StackedItemContents/raw", """
            // Paper start - Improve exact choice recipe ingredients
            private final StackedContents<io.papermc.paper.inventory.recipe.ItemOrExact> raw = new StackedContents<>();
            private io.papermc.paper.inventory.recipe.@Nullable StackedContentsExtrasMap extrasMap;

            public void initializeExtras(final Recipe<?> recipe, final net.minecraft.world.item.crafting.@Nullable CraftingInput input) {
                if (this.extrasMap == null) {
                    this.extrasMap = new io.papermc.paper.inventory.recipe.StackedContentsExtrasMap(this.raw);
                }
                this.extrasMap.initialize(recipe);
                if (input != null) this.extrasMap.accountInput(input);
            }

            public void resetExtras() {
                if (this.extrasMap != null && !this.raw.amounts.isEmpty()) {
                    this.extrasMap.resetExtras();
                }
            }
            // Paper end - Improve exact choice recipe ingredients
        """);
        source.insert("before StackedItemContents/accountSimpleStack(ItemStack)/call isUsableForCrafting", """
                if (this.extrasMap != null && this.extrasMap.accountStack(itemStack, Math.min(itemStack.getMaxStackSize(), itemStack.getCount()))) return; // Paper - Improve exact choice recipe ingredients; Referenced from the accountStack method below
        """);
        source.replace("StackedItemContents/accountStack(ItemStack, int)/call account", """
                    if (this.extrasMap != null && !itemStack.getComponentsPatch().isEmpty() && this.extrasMap.accountStack(itemStack, count)) return; // Paper - Improve exact choice recipe ingredients; if an exact ingredient, don't include it
                    this.raw.account(new io.papermc.paper.inventory.recipe.ItemOrExact.Item(itemStack.typeHolder()), count);
        """);
        source.replace("StackedItemContents/canCraft(Recipe<?>, StackedContents.@Nullable Output<Holder<Item>>)/recipe", """
            public boolean canCraft(final Recipe<?> recipe, final StackedContents.@Nullable Output<io.papermc.paper.inventory.recipe.ItemOrExact> output) { // Paper - Improve exact choice recipe ingredients
        """);
        source.replace("StackedItemContents/canCraft(Recipe<?>, int, StackedContents.@Nullable Output<Holder<Item>>)/recipe", """
            public boolean canCraft(final Recipe<?> recipe, final int amount, final StackedContents.@Nullable Output<io.papermc.paper.inventory.recipe.ItemOrExact> output) { // Paper - Improve exact choice recipe ingredients
        """);
        source.replace("StackedItemContents/canCraft(List<? extends StackedContents.IngredientInfo<Holder<Item>>>, StackedContents.@Nullable Output<Holder<Item>>)/output", """
                final List<? extends StackedContents.IngredientInfo<io.papermc.paper.inventory.recipe.ItemOrExact>> contents, final StackedContents.@Nullable Output<io.papermc.paper.inventory.recipe.ItemOrExact> output // Paper - Improve exact choice recipe ingredients
        """);
        source.replace("StackedItemContents/canCraft(List<? extends StackedContents.IngredientInfo<Holder<Item>>>, int, StackedContents.@Nullable Output<Holder<Item>>)/contents", """
                final List<? extends StackedContents.IngredientInfo<io.papermc.paper.inventory.recipe.ItemOrExact>> contents, // Paper - Improve exact choice recipe ingredients
        """);
        source.replace("StackedItemContents/canCraft(List<? extends StackedContents.IngredientInfo<Holder<Item>>>, int, StackedContents.@Nullable Output<Holder<Item>>)/output", """
                final StackedContents.@Nullable Output<io.papermc.paper.inventory.recipe.ItemOrExact> output // Paper - Improve exact choice recipe ingredients
        """);
        source.replace("StackedItemContents/getBiggestCraftableStack(Recipe<?>, StackedContents.@Nullable Output<Holder<Item>>)/recipe", """
            public int getBiggestCraftableStack(final Recipe<?> recipe, final StackedContents.@Nullable Output<io.papermc.paper.inventory.recipe.ItemOrExact> output) { // Paper - Improve exact choice recipe ingredients
        """);
        source.replace("StackedItemContents/getBiggestCraftableStack(Recipe<?>, int, StackedContents.@Nullable Output<Holder<Item>>)/recipe", """
            public int getBiggestCraftableStack(final Recipe<?> recipe, final int maxSize, final StackedContents.@Nullable Output<io.papermc.paper.inventory.recipe.ItemOrExact> output) { // Paper - Improve exact choice recipe ingredients
        """);
    }
}
