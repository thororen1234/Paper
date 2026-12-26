package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CraftingMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after CraftingMenu/slotChangedCraftingGrid(AbstractContainerMenu, Level, Player, CraftingContainer, ResultContainer)/itemstack", "after CraftingMenu/slotChangedCraftingGrid(AbstractContainerMenu, Level, Player, CraftingContainer, ResultContainer)/optional", """
                    final RecipeHolder<?> currentRecipe = craftingInventory.getCurrentRecipe(); // Paper - Perf: Improve mass crafting; check last recipe used first
                    Optional<RecipeHolder<CraftingRecipe>> optional = currentRecipe == null ? world.getServer().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, craftingInventory, world) : world.getServer().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, craftingInventory, world, currentRecipe.id()).map(com.mojang.datafixers.util.Pair::getSecond); // Paper - Perf: Improve mass crafting; check last recipe used first
        """);
    }
}
