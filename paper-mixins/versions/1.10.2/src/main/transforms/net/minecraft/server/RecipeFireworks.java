package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RecipeFireworks implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before RecipeFireworks", "head RecipeFireworks", """
        public class RecipeFireworks extends ShapelessRecipes implements IRecipe { // CraftBukkit - added extends
        """);
        source.replace("tail RecipeFireworks/<init>()", "head RecipeFireworks/<init>()", """
            // CraftBukkit start - Delegate to new parent class with bogus info
            public RecipeFireworks() {
                super(new ItemStack(Items.FIREWORKS, 0, 0), java.util.Arrays.asList(new ItemStack(Items.GUNPOWDER, 0, 5)));
            }
            // CraftBukkit end
        """);
    }
}
