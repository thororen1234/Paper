package io.papermc.paper.transforms.net.minecraft.world.item.crafting;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Ingredient implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before Ingredient", "after Ingredient/use Holder", """
        public final class Ingredient implements StackedContents.IngredientInfo<io.papermc.paper.inventory.recipe.ItemOrExact>, Predicate<ItemStack> { // Paper - Improve exact choice recipe ingredients
        """);
        source.insert("after Ingredient/values", """
            // CraftBukkit start
            @javax.annotation.Nullable
            private java.util.Set<ItemStack> itemStacks; // Paper - Improve exact choice recipe ingredients

            public boolean isExact() {
                return this.itemStacks != null;
            }

            @javax.annotation.Nullable
            public java.util.Set<ItemStack> itemStacks() { // Paper - Improve exact choice recipe ingredients
                return this.itemStacks;
            }

            public static Ingredient ofStacks(java.util.List<ItemStack> stacks) {
                Ingredient recipe = Ingredient.of(stacks.stream().map(ItemStack::getItem));
                // Paper start - Improve exact choice recipe ingredients
                recipe.itemStacks = net.minecraft.world.item.ItemStackLinkedSet.createTypeAndComponentsSet();
                recipe.itemStacks.addAll(stacks);
                recipe.itemStacks = java.util.Collections.unmodifiableSet(recipe.itemStacks);
                // Paper end - Improve exact choice recipe ingredients
                return recipe;
            }
            // CraftBukkit end
        """);
        source.insert("head Ingredient/test(ItemStack)/block", """
                // CraftBukkit start
                if (this.isExact()) {
                    return this.itemStacks.contains(stack); // Paper - Improve exact choice recipe ingredients (hashing FTW!)
                }
                // CraftBukkit end
        """);
        source.insert("before Ingredient/acceptsItem(Holder<Item>)", """
            // Paper start - Improve exact choice recipe ingredients
        """);
        source.replace("head Ingredient/acceptsItem(Holder<Item>)", "tail Ingredient/acceptsItem(Holder<Item>)", """
            public boolean acceptsItem(final io.papermc.paper.inventory.recipe.ItemOrExact itemOrExact) {
                return switch (itemOrExact) {
                    case io.papermc.paper.inventory.recipe.ItemOrExact.Item(final Holder<Item> item) ->
                        !this.isExact() && this.values.contains(item);
                    case io.papermc.paper.inventory.recipe.ItemOrExact.Exact(final ItemStack exact) ->
                        this.isExact() && this.itemStacks.contains(exact);
                };
                // Paper end - Improve exact choice recipe ingredients
        """);
        source.replace("head Ingredient/equals(Object)/block", "tail Ingredient/equals(Object)", """
                return other instanceof Ingredient ingredient && Objects.equals(this.values, ingredient.values) && Objects.equals(this.itemStacks, ingredient.itemStacks); // CraftBukkit
        """);
        source.insert("head Ingredient/display()", """
                // Paper start - show exact ingredients in recipe book
                if (this.isExact()) {
                    return new SlotDisplay.Composite(this.itemStacks().stream().<SlotDisplay>map(SlotDisplay.ItemStackSlotDisplay::new).toList());
                }
                // Paper end - show exact ingredients in recipe book
        """);
    }
}
