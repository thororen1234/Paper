package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RecipeFireworksFade implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before RecipeFireworksFade", "head RecipeFireworksFade", """
        public class RecipeFireworksFade extends ShapelessRecipes implements IRecipe { // CraftBukkit - added extends
        """);
        source.insert("before RecipeFireworksFade/<init>(MinecraftKey)", """
            // CraftBukkit start - Delegate to new parent class with bogus info
        """);
        source.replace("head RecipeFireworksFade/<init>(MinecraftKey)", "tail RecipeFireworksFade/<init>(MinecraftKey)", """
                super(minecraftkey, "", new ItemStack(Items.FIREWORK_STAR, 0), NonNullList.a(RecipeItemStack.a, RecipeItemStack.a(Items.FIREWORK_STAR, Items.BONE_MEAL)));
        """);
        source.insert("after RecipeFireworksFade/<init>(MinecraftKey)", """
            // CraftBukkit end
        """);
    }
}
