package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RecipeBookClone implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before RecipeBookClone", "head RecipeBookClone", """
        public class RecipeBookClone extends ShapelessRecipes implements IRecipe { // CraftBukkit - added extends
        """);
        source.replace("tail RecipeBookClone/<init>()", "head RecipeBookClone/<init>()", """
            // CraftBukkit start - Delegate to new parent class
            public RecipeBookClone() {
                super(new ItemStack(Items.WRITTEN_BOOK, 0, -1), java.util.Arrays.asList(new ItemStack(Items.WRITABLE_BOOK, 0, 0)));
            }
            // CraftBukkit end
        """);
    }
}
