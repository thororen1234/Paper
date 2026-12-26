package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RecipeTippedArrow implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before RecipeTippedArrow", "head RecipeTippedArrow", """
        public class RecipeTippedArrow extends ShapedRecipes implements IRecipe { // CraftBukkit
        """);
        source.replace("tail RecipeTippedArrow/<init>()", "head RecipeTippedArrow/<init>()", """
            // CraftBukkit start
            public RecipeTippedArrow() {
                super("", 3, 3, NonNullList.a(RecipeItemStack.a,
                        RecipeItemStack.a(Items.ARROW), RecipeItemStack.a(Items.ARROW), RecipeItemStack.a(Items.ARROW),
                        RecipeItemStack.a(Items.ARROW), RecipeItemStack.a(Items.LINGERING_POTION), RecipeItemStack.a(Items.ARROW),
                        RecipeItemStack.a(Items.ARROW), RecipeItemStack.a(Items.ARROW), RecipeItemStack.a(Items.ARROW)),
                        new ItemStack(Items.TIPPED_ARROW, 8));
            }
            // CraftBukkit end
        """);
    }
}
