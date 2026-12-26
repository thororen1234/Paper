package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RecipesBanner implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before RecipesBanner/AddRecipe", "head RecipesBanner/AddRecipe", """
            static class AddRecipe extends ShapelessRecipes implements IRecipe { // CraftBukkit - added extends
        """);
        source.replace("tail RecipesBanner/AddRecipe/<init>()", "head RecipesBanner/AddRecipe/<init>()", """
                // CraftBukkit start - Delegate to new parent class with bogus info
                private AddRecipe() {
                    super(new ItemStack(Items.BANNER, 0, 0), java.util.Arrays.asList(new ItemStack(Items.BANNER)));
                }
                // CraftBukkit end
        """);
        source.replace("before RecipesBanner/DuplicateRecipe", "head RecipesBanner/DuplicateRecipe", """
            static class DuplicateRecipe extends ShapelessRecipes implements IRecipe { // CraftBukkit - added extends
        """);
        source.replace("tail RecipesBanner/DuplicateRecipe/<init>()", "head RecipesBanner/DuplicateRecipe/<init>()", """
                // CraftBukkit start - Delegate to new parent class with bogus info
                private DuplicateRecipe() {
                    super(new ItemStack(Items.BANNER, 0, 0), java.util.Arrays.asList(new ItemStack(Items.DYE, 0, 5)));
                }
                // CraftBukkit end
        """);
    }
}
