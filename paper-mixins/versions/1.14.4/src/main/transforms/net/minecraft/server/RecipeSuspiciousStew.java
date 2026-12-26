package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RecipeSuspiciousStew implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before RecipeSuspiciousStew", "head RecipeSuspiciousStew", """
        public class RecipeSuspiciousStew extends ShapelessRecipes { // CraftBukkit - added extends
        """);
        source.insert("before RecipeSuspiciousStew/<init>(MinecraftKey)", """
            // CraftBukkit start - Delegate to new parent class with bogus info
        """);
        source.replace("head RecipeSuspiciousStew/<init>(MinecraftKey)", "tail RecipeSuspiciousStew/<init>(MinecraftKey)", """
                super(minecraftkey, "", new ItemStack(Items.SUSPICIOUS_STEW), NonNullList.a(RecipeItemStack.a, RecipeItemStack.a(Items.BOWL)));
        """);
        source.insert("after RecipeSuspiciousStew/<init>(MinecraftKey)", """
            // CraftBukkit end
        """);
    }
}
