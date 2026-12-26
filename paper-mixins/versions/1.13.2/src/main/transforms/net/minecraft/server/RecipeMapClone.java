package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RecipeMapClone implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before RecipeMapClone", "head RecipeMapClone", """
        public class RecipeMapClone extends ShapelessRecipes implements IRecipe { // CraftBukkit - added extends
        """);
        source.insert("before RecipeMapClone/<init>(MinecraftKey)", """
            // CraftBukkit start - Delegate to new parent class
        """);
        source.replace("head RecipeMapClone/<init>(MinecraftKey)", "tail RecipeMapClone/<init>(MinecraftKey)", """
                super(minecraftkey, "", new ItemStack(Items.MAP, 0), NonNullList.a(RecipeItemStack.a, RecipeItemStack.a(Items.MAP)));
        """);
        source.insert("after RecipeMapClone/<init>(MinecraftKey)", """
            // CraftBukkit end
        """);
    }
}
