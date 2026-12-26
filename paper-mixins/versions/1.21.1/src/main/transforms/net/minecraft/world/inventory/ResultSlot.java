package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ResultSlot implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after ResultSlot/onTake(Player, ItemStack)/j", "after ResultSlot/onTake(Player, ItemStack)/call level", """
                NonNullList<ItemStack> nonNullList = player.level().getRecipeManager().getRemainingItemsFor(RecipeType.CRAFTING, craftingInput, player.level(), this.craftSlots.getCurrentRecipe()); // Paper - Perf: Improve mass crafting; check last recipe used first
        """);
    }
}
