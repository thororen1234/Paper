package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RecipeArmorDye implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before RecipeArmorDye", "head RecipeArmorDye", """
        public class RecipeArmorDye extends ShapelessRecipes implements IRecipe { // CraftBukkit - added extends
        """);
        source.replace("tail RecipeArmorDye/<init>()", "head RecipeArmorDye/<init>()", """
            // CraftBukkit start - Delegate to new parent class with bogus info
            public RecipeArmorDye() {
                super("", new ItemStack(Items.LEATHER_HELMET, 0, 0), NonNullList.a(RecipeItemStack.a, RecipeItemStack.a(Items.DYE)));
            }
            // CraftBukkit end
        """);
    }
}
