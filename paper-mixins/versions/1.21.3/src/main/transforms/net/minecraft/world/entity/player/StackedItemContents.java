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
            private io.papermc.paper.inventory.recipe.StackedContentsExtrasMap extrasMap = null;
            // Paper start - Improve exact choice recipe ingredients
        """);
        source.insert("head StackedItemContents/accountSimpleStack(ItemStack)", """
                if (this.extrasMap != null && this.extrasMap.accountStack(item, Math.min(64, item.getCount()))) return; // Paper - Improve exact choice recipe ingredients; max of 64 due to accountStack method below
        """);
        source.replace("StackedItemContents/accountStack(ItemStack, int)/use i", """
                    if (this.extrasMap != null && !item.getComponentsPatch().isEmpty() && this.extrasMap.accountStack(item, i)) return; // Paper - Improve exact choice recipe ingredients; if an exact ingredient, don't include it
                    this.raw.account(new io.papermc.paper.inventory.recipe.ItemOrExact.Item(item.getItemHolder()), i);
        """);
        source.replace("before StackedItemContents/convertIngredientContents(Stream<Holder<Item>>)", "tail StackedItemContents/convertIngredientContents(Stream<Holder<Item>>)", """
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

            public static StackedContents.IngredientInfo<io.papermc.paper.inventory.recipe.ItemOrExact> convertIngredientContents(Stream<io.papermc.paper.inventory.recipe.ItemOrExact> items, boolean isExact) {
                List<io.papermc.paper.inventory.recipe.ItemOrExact> list = items.sorted(Comparator.comparingInt(item -> isExact ? ItemStack.hashItemAndComponents(((io.papermc.paper.inventory.recipe.ItemOrExact.Exact) item).stack()) : BuiltInRegistries.ITEM.getId(((io.papermc.paper.inventory.recipe.ItemOrExact.Item) item).item().value()))).toList();
                return new StackedContents.IngredientInfo<>(list, isExact);
                // Paper end - Improve exact choice recipe ingredients
        """);
        source.replace("before StackedItemContents/canCraft(Recipe<?>, StackedContents.Output<Holder<Item>>)", "after StackedItemContents/canCraft(Recipe<?>, StackedContents.Output<Holder<Item>>)/recipe", """
            public boolean canCraft(Recipe<?> recipe, @Nullable StackedContents.Output<io.papermc.paper.inventory.recipe.ItemOrExact> itemCallback) { // Paper - Improve exact choice recipe ingredients
        """);
        source.replace("before StackedItemContents/canCraft(Recipe<?>, int, StackedContents.Output<Holder<Item>>)", "after StackedItemContents/canCraft(Recipe<?>, int, StackedContents.Output<Holder<Item>>)/recipe", """
            public boolean canCraft(Recipe<?> recipe, int quantity, @Nullable StackedContents.Output<io.papermc.paper.inventory.recipe.ItemOrExact> itemCallback) { // Paper - Improve exact choice recipe ingredients
        """);
        source.replace("before StackedItemContents/canCraft(List<StackedContents.IngredientInfo<Holder<Item>>>, StackedContents.Output<Holder<Item>>)", "after StackedItemContents/canCraft(List<StackedContents.IngredientInfo<Holder<Item>>>, StackedContents.Output<Holder<Item>>)/use Item", """
            public boolean canCraft(List<StackedContents.IngredientInfo<io.papermc.paper.inventory.recipe.ItemOrExact>> rawIngredients, @Nullable StackedContents.Output<io.papermc.paper.inventory.recipe.ItemOrExact> itemCallback) { // Paper - Improve exact choice recipe ingredients
        """);
        source.replace("head StackedItemContents/canCraft(List<StackedContents.IngredientInfo<Holder<Item>>>, int, StackedContents.Output<Holder<Item>>)", "after StackedItemContents/canCraft(List<StackedContents.IngredientInfo<Holder<Item>>>, int, StackedContents.Output<Holder<Item>>)/quantity", """
                List<StackedContents.IngredientInfo<io.papermc.paper.inventory.recipe.ItemOrExact>> rawIngredients, int quantity, @Nullable StackedContents.Output<io.papermc.paper.inventory.recipe.ItemOrExact> itemCallback // Paper - Improve exact choice recipe ingredients
        """);
        source.replace("before StackedItemContents/getBiggestCraftableStack(Recipe<?>, StackedContents.Output<Holder<Item>>)", "after StackedItemContents/getBiggestCraftableStack(Recipe<?>, StackedContents.Output<Holder<Item>>)/recipe", """
            public int getBiggestCraftableStack(Recipe<?> recipe, @Nullable StackedContents.Output<io.papermc.paper.inventory.recipe.ItemOrExact> itemCallback) { // Paper - Improve exact choice recipe ingredients
        """);
        source.replace("before StackedItemContents/getBiggestCraftableStack(Recipe<?>, int, StackedContents.Output<Holder<Item>>)", "after StackedItemContents/getBiggestCraftableStack(Recipe<?>, int, StackedContents.Output<Holder<Item>>)/max", """
            public int getBiggestCraftableStack(Recipe<?> recipe, int max, @Nullable StackedContents.Output<io.papermc.paper.inventory.recipe.ItemOrExact> itemCallback) { // Paper - Improve exact choice recipe ingredients
        """);
    }
}
