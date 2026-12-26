package io.papermc.paper.transforms.net.minecraft.world.entity.player;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StackedItemContents implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head StackedItemContents", "after StackedItemContents/raw", """
            // Paper start - Improve exact choice recipe ingredients
            private final StackedContents<io.papermc.paper.inventory.recipe.ItemOrExact> raw = new StackedContents<>();
            @Nullable
            private io.papermc.paper.inventory.recipe.StackedContentsExtrasMap extrasMap;
            // Paper start - Improve exact choice recipe ingredients
        """);
        source.insert("head StackedItemContents/accountSimpleStack(ItemStack)", """
                if (this.extrasMap != null && this.extrasMap.accountStack(stack, Math.min(64, stack.getCount()))) return; // Paper - Improve exact choice recipe ingredients; max of 64 due to accountStack method below
        """);
        source.replace("StackedItemContents/accountStack(ItemStack, int)/use min", """
                    if (this.extrasMap != null && !stack.getComponentsPatch().isEmpty() && this.extrasMap.accountStack(stack, min)) return; // Paper - Improve exact choice recipe ingredients; if an exact ingredient, don't include it
                    this.raw.account(new io.papermc.paper.inventory.recipe.ItemOrExact.Item(stack.getItemHolder()), min);
        """);
        source.replace("before StackedItemContents/canCraft(Recipe<?>, StackedContents.Output<Holder<Item>>)", "after StackedItemContents/canCraft(Recipe<?>, StackedContents.Output<Holder<Item>>)/output", """
            public boolean canCraft(Recipe<?> recipe, @Nullable StackedContents.Output<io.papermc.paper.inventory.recipe.ItemOrExact> output) { // Paper - Improve exact choice recipe ingredients
        """);
        source.replace("before StackedItemContents/canCraft(Recipe<?>, int, StackedContents.Output<Holder<Item>>)", "after StackedItemContents/canCraft(Recipe<?>, int, StackedContents.Output<Holder<Item>>)/output", """
            // Paper start - Improve exact choice recipe ingredients
            public void initializeExtras(final Recipe<?> recipe, @Nullable final net.minecraft.world.item.crafting.CraftingInput input) {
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

            public boolean canCraft(Recipe<?> recipe, int maxCount, @Nullable StackedContents.Output<io.papermc.paper.inventory.recipe.ItemOrExact> output) { // Paper - Improve exact choice recipe ingredients
        """);
        source.replace("before StackedItemContents/canCraft(List<? extends StackedContents.IngredientInfo<Holder<Item>>>, StackedContents.Output<Holder<Item>>)", "after StackedItemContents/canCraft(List<? extends StackedContents.IngredientInfo<Holder<Item>>>, StackedContents.Output<Holder<Item>>)/output", """
            public boolean canCraft(List<? extends StackedContents.IngredientInfo<io.papermc.paper.inventory.recipe.ItemOrExact>> ingredients, @Nullable StackedContents.Output<io.papermc.paper.inventory.recipe.ItemOrExact> output) { // Paper - Improve exact choice recipe ingredients
        """);
        source.replace("head StackedItemContents/canCraft(List<? extends StackedContents.IngredientInfo<Holder<Item>>>, int, StackedContents.Output<Holder<Item>>)", "after StackedItemContents/canCraft(List<? extends StackedContents.IngredientInfo<Holder<Item>>>, int, StackedContents.Output<Holder<Item>>)/output", """
                List<? extends StackedContents.IngredientInfo<io.papermc.paper.inventory.recipe.ItemOrExact>> ingredients, int maxCount, @Nullable StackedContents.Output<io.papermc.paper.inventory.recipe.ItemOrExact> output // Paper - Improve exact choice recipe ingredients
        """);
        source.replace("before StackedItemContents/getBiggestCraftableStack(Recipe<?>, StackedContents.Output<Holder<Item>>)", "after StackedItemContents/getBiggestCraftableStack(Recipe<?>, StackedContents.Output<Holder<Item>>)/output", """
            public int getBiggestCraftableStack(Recipe<?> recipe, @Nullable StackedContents.Output<io.papermc.paper.inventory.recipe.ItemOrExact> output) { // Paper - Improve exact choice recipe ingredients
        """);
        source.replace("before StackedItemContents/getBiggestCraftableStack(Recipe<?>, int, StackedContents.Output<Holder<Item>>)", "after StackedItemContents/getBiggestCraftableStack(Recipe<?>, int, StackedContents.Output<Holder<Item>>)/output", """
            public int getBiggestCraftableStack(Recipe<?> recipe, int maxCount, @Nullable StackedContents.Output<io.papermc.paper.inventory.recipe.ItemOrExact> output) { // Paper - Improve exact choice recipe ingredients
        """);
    }
}
