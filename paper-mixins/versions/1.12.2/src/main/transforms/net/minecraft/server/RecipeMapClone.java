package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RecipeMapClone implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before RecipeMapClone", "head RecipeMapClone", """
        public class RecipeMapClone extends ShapelessRecipes implements IRecipe { // CraftBukkit - added extends
        """);
        source.replace("tail RecipeMapClone/<init>()", "head RecipeMapClone/<init>()", """
            // CraftBukkit start - Delegate to new parent class
            public RecipeMapClone() {
                super("", new ItemStack(Items.MAP, 0, -1), NonNullList.a(RecipeItemStack.a, RecipeItemStack.a(Items.MAP)));
            }
            // CraftBukkit end
        """);
    }
}
