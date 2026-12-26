package io.papermc.paper.transforms.net.minecraft.world.item.crafting;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RecipeManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head RecipeManager/removeRecipe(ResourceKey<Recipe<?>>)", "after RecipeManager/removeRecipe(ResourceKey<Recipe<?>>)/removed", """
                boolean removed = this.recipes.removeRecipe((ResourceKey<Recipe<RecipeInput>>) (ResourceKey) mcKey); // Paper - generic fix
        """);
    }
}
