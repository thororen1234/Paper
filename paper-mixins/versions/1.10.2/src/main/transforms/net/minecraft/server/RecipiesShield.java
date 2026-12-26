package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RecipiesShield implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before RecipiesShield/Decoration", "head RecipiesShield/Decoration", """
            static class Decoration extends ShapelessRecipes implements IRecipe { // CraftBukkit - added extends
        """);
        source.replace("tail RecipiesShield/Decoration/<init>()", "head RecipiesShield/Decoration/<init>()", """
                // CraftBukkit start - Delegate to new parent class with bogus info
                private Decoration() {
                    super(new ItemStack(Items.SHIELD, 0 ,0), java.util.Arrays.asList(new ItemStack(Items.BANNER, 0, 0)));
                }
                // CraftBukkit end
        """);
    }
}
