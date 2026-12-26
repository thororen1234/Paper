package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RecipesBanner implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before RecipesBanner", "head RecipesBanner", """
        // CraftBukkit - decompile weirdness
        public class RecipesBanner {
        """);
        source.replace("tail RecipesBanner/AddRecipe/<init>()", "head RecipesBanner/AddRecipe/<init>()", """
            public static class AddRecipe extends ShapelessRecipes implements IRecipe { // CraftBukkit - added extends

                // CraftBukkit start - Delegate to new parent class with bogus info
                public AddRecipe() {
                    super("", new ItemStack(Items.BANNER, 0, 0), NonNullList.a(RecipeItemStack.a, RecipeItemStack.a(Items.BANNER)));
                }
                // CraftBukkit end
        """);
        source.replace("before RecipesBanner/DuplicateRecipe", "head RecipesBanner/DuplicateRecipe", """
            public static class DuplicateRecipe extends ShapelessRecipes implements IRecipe { // CraftBukkit - added extends
        """);
        source.replace("tail RecipesBanner/DuplicateRecipe/<init>()", "head RecipesBanner/DuplicateRecipe/<init>()", """
                // CraftBukkit start - Delegate to new parent class with bogus info
                public DuplicateRecipe() {
                    super("", new ItemStack(Items.BANNER, 0, 0), NonNullList.a(RecipeItemStack.a, RecipeItemStack.a(Items.DYE)));
                }
                // CraftBukkit end
        """);
    }
}
