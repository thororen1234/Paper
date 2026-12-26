package io.papermc.paper.transforms.net.minecraft.world.item.crafting;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ShapelessRecipe implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head ShapelessRecipe/matches(CraftingInput, Level)", "tail ShapelessRecipe/matches(CraftingInput, Level)", """
                // Paper start - Improve exact choice recipe ingredients & unwrap ternary
                if (input.ingredientCount() != this.ingredients.size()) {
                    return false;
                }
                if (input.size() == 1 && this.ingredients.size() == 1) {
                    return this.ingredients.getFirst().test(input.getItem(0));
                }
                input.stackedContents().initializeExtras(this, input);
                boolean canCraft = input.stackedContents().canCraft(this, null);
                input.stackedContents().resetExtras();
                return canCraft;
                // Paper end - Improve exact choice recipe ingredients & unwrap ternary
        """);
    }
}
