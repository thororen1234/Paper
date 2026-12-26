package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RecipeFireworks implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before RecipeFireworks", "head RecipeFireworks", """
        public class RecipeFireworks extends ShapelessRecipes implements IRecipe { // CraftBukkit - added extends
        """);
        source.insert("before RecipeFireworks/<init>(MinecraftKey)", """
            // CraftBukkit start - Delegate to new parent class with bogus info
        """);
        source.replace("head RecipeFireworks/<init>(MinecraftKey)", "tail RecipeFireworks/<init>(MinecraftKey)", """
                super(minecraftkey, "", new ItemStack(Items.FIREWORK_ROCKET, 0), NonNullList.a(RecipeItemStack.a, RecipeItemStack.a(Items.GUNPOWDER)));
        """);
        source.insert("after RecipeFireworks/<init>(MinecraftKey)", """
            // CraftBukkit end
        """);
    }
}
