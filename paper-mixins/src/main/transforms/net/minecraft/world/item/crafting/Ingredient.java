package io.papermc.paper.transforms.net.minecraft.world.item.crafting;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Ingredient implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Ingredient/use Holder", """
        public final class Ingredient implements Predicate<ItemStack>, StackedContents.IngredientInfo<io.papermc.paper.inventory.recipe.ItemOrExact> { // Paper - Improve exact choice recipe ingredients
        """);
        source.insert("after Ingredient/values", """
            public java.util.function.@org.jspecify.annotations.Nullable Predicate<ItemStack> stackPredicate; // Paper - add PredicateChoice
            // CraftBukkit start
            private java.util.@org.jspecify.annotations.Nullable Set<ItemStack> itemStacks; // Paper - Improve exact choice recipe ingredients

            public boolean isExact() {
                return this.itemStacks != null;
            }

            public java.util.@org.jspecify.annotations.Nullable Set<ItemStack> itemStacks() { // Paper - Improve exact choice recipe ingredients
                return this.itemStacks;
            }

            public static Ingredient ofStacks(java.util.List<ItemStack> stacks) {
                Ingredient ingredient = Ingredient.of(stacks.stream().map(ItemStack::getItem));
                // Paper start - Improve exact choice recipe ingredients
                ingredient.itemStacks = net.minecraft.world.item.ItemStackLinkedSet.createTypeAndComponentsSet();
                ingredient.itemStacks.addAll(stacks);
                ingredient.itemStacks = java.util.Collections.unmodifiableSet(ingredient.itemStacks);
                // Paper end - Improve exact choice recipe ingredients
                return ingredient;
            }
            // CraftBukkit end
        """);
        source.insert("before Ingredient/test(ItemStack)/call is", """
                // Paper start - add PredicateChoice
                if (this.stackPredicate != null) {
                    return this.stackPredicate.test(input);
                }
                // Paper end - add PredicateChoice
                // CraftBukkit start
                if (this.isExact()) {
                    return this.itemStacks.contains(input); // Paper - Improve exact choice recipe ingredients (hashing FTW!)
                }
                // CraftBukkit end
        """);
        source.insert("before Ingredient/acceptsItem(Holder<Item>)", "    // Paper start - Improve exact choice recipe ingredients\n");
        source.replace("before Ingredient/acceptsItem(Holder<Item>)/item", "after Ingredient/acceptsItem(Holder<Item>)/call contains", """
            public boolean acceptsItem(final io.papermc.paper.inventory.recipe.ItemOrExact itemOrExact) {
                return switch (itemOrExact) {
                    case io.papermc.paper.inventory.recipe.ItemOrExact.Item(final Holder<Item> item) ->
                        !this.isExact() && this.values.contains(item);
                    case io.papermc.paper.inventory.recipe.ItemOrExact.Exact(final ItemStack exact) -> {
                        if (this.stackPredicate != null) {
                            yield this.stackPredicate.test(exact);
                        }
                        if (this.isExact()) {
                            yield this.itemStacks.contains(exact);
                        }
                        // A plain, usable item can be routed to the Exact pool because it also matched a
                        // predicate/exact ingredient in the same recipe; a regular ingredient must still be
                        // able to draw from that shared pool (the picker's per-key count keeps it double-count free).
                        yield net.minecraft.world.entity.player.Inventory.isUsableForCrafting(exact) && exact.is(this.values);
                    }
                };
                // Paper end - Improve exact choice recipe ingredients
        """);
        source.replace("Ingredient/equals(Object)/call equals", """
                return o instanceof Ingredient other && Objects.equals(this.values, other.values) && Objects.equals(this.itemStacks, other.itemStacks); // CraftBukkit
        """);
        source.insert("before Ingredient/display()/new SlotDisplay.TagSlotDisplay", """
                // Paper start - show exact ingredients in recipe book
                if (this.isExact()) {
                    return new SlotDisplay.Composite(this.itemStacks().stream().map(ItemStackTemplate::fromNonEmptyStack).<SlotDisplay>map(SlotDisplay.ItemStackSlotDisplay::new).toList());
                }
                // Paper end - show exact ingredients in recipe book
        """);
    }
}
