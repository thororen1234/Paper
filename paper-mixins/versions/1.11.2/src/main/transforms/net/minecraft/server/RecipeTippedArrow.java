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
                super(3, 3, new ItemStack[]{
                    new ItemStack(Items.ARROW, 0), new ItemStack(Items.ARROW, 0), new ItemStack(Items.ARROW, 0),
                    new ItemStack(Items.ARROW, 0), new ItemStack(Items.LINGERING_POTION, 0), new ItemStack(Items.ARROW, 0),
                    new ItemStack(Items.ARROW, 0), new ItemStack(Items.ARROW, 0), new ItemStack(Items.ARROW, 0)
                }, new ItemStack(Items.TIPPED_ARROW, 8));
            }
            // CraftBukkit end
        """);
    }
}
