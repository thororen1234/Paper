package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RecipeShulkerBox implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before RecipeShulkerBox", "head RecipeShulkerBox", """
        // CraftBukkit - decompile weirdness
        public class RecipeShulkerBox {
        """);
        source.replace("tail RecipeShulkerBox/Dye/<init>()", "head RecipeShulkerBox/Dye/<init>()", """
            public static class Dye extends ShapelessRecipes implements IRecipe { // CraftBukkit - added extends

                // CraftBukkit start - Delegate to new parent class with bogus info
                public Dye() {
                    super("", new ItemStack(Blocks.WHITE_SHULKER_BOX, 0, 0), NonNullList.a(RecipeItemStack.a, RecipeItemStack.a(Items.DYE)));
                }
                // CraftBukkit end
        """);
    }
}
