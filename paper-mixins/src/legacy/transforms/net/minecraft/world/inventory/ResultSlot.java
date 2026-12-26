package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ResultSlot implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ResultSlot/getRemainingItems(CraftingInput, Level)/use RecipeType", """
                        .getRecipeFor(RecipeType.CRAFTING, input, serverLevel, this.craftSlots.getCurrentRecipe()) // Paper - Perf: Improve mass crafting; check last recipe used first
        """);
    }
}
