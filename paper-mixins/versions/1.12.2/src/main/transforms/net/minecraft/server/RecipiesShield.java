package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RecipiesShield implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before RecipiesShield", "head RecipiesShield", """
        // CraftBukkit - decompile weirdness
        public class RecipiesShield {
        """);
        source.replace("tail RecipiesShield/Decoration/<init>()", "head RecipiesShield/Decoration/<init>()", """
            public static class Decoration extends ShapelessRecipes implements IRecipe { // CraftBukkit - added extends

                // CraftBukkit start - Delegate to new parent class with bogus info
                public Decoration() {
                    super("", new ItemStack(Items.SHIELD, 0, 0), NonNullList.a(RecipeItemStack.a, RecipeItemStack.a(Items.BANNER)));
                }
                // CraftBukkit end
        """);
    }
}
