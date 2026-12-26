package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CraftingMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before CraftingMenu/slotChangedCraftingGrid(AbstractContainerMenu, ServerLevel, Player, CraftingContainer, ResultContainer, RecipeHolder<CraftingRecipe>)/optional", """
                if (recipe == null) recipe = craftingInventory.getCurrentRecipe(); // Paper - Perf: Improve mass crafting; check last recipe used first
        """);
    }
}
