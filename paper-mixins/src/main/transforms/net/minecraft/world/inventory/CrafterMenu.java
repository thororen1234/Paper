package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CrafterMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after CrafterMenu/container", """
            // CraftBukkit start
            private org.bukkit.craftbukkit.inventory.view.@org.jspecify.annotations.Nullable CraftCrafterView view = null;

            @Override
            public org.bukkit.craftbukkit.inventory.view.CraftCrafterView getBukkitView() {
                if (this.view != null) {
                    return this.view;
                }

                org.bukkit.craftbukkit.inventory.CraftInventoryCrafter inventory = new org.bukkit.craftbukkit.inventory.CraftInventoryCrafter(this.container, this.resultContainer);
                this.view = new org.bukkit.craftbukkit.inventory.view.CraftCrafterView(this.player.getBukkitEntity(), inventory, this);
                return this.view;
            }
            // CraftBukkit end
        """);
        source.insert("before CrafterMenu/stillValid(Player)/call stillValid", "        if (!this.checkReachable) return true; // CraftBukkit\n");
        source.replace("CrafterMenu/refreshRecipeResult()/call map", """
                    // Paper start - Fire PrepareItemCraftEvent for Crafter preview
                    final java.util.Optional<net.minecraft.world.item.crafting.RecipeHolder<net.minecraft.world.item.crafting.CraftingRecipe>> potentialResults = CrafterBlock.getPotentialResults(level, craftInput);
                    this.container.setCurrentRecipe(potentialResults.orElse(null));
                    ItemStack result = org.bukkit.craftbukkit.event.CraftEventFactory.callPreCraftEvent(
                        this.container,
                        this.resultContainer,
                        potentialResults.map(recipe -> recipe.value().assemble(craftInput)).orElse(ItemStack.EMPTY),
                        this.getBukkitView(),
                        potentialResults.map(net.minecraft.world.item.crafting.RecipeHolder::value).orElse(null) instanceof net.minecraft.world.item.crafting.RepairItemRecipe);
                    // Paper end - Fire PrepareItemCraftEvent for Crafter preview
        """);
    }
}
