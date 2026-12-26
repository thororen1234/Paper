package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RecipeBookClone implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before RecipeBookClone", "head RecipeBookClone", """
        public class RecipeBookClone extends ShapelessRecipes implements IRecipe { // CraftBukkit - added extends
        """);
        source.insert("before RecipeBookClone/<init>(MinecraftKey)", """
            // CraftBukkit start - Delegate to new parent class with bogus info
        """);
        source.replace("head RecipeBookClone/<init>(MinecraftKey)", "tail RecipeBookClone/<init>(MinecraftKey)", """
                super(minecraftkey, "", new ItemStack(Items.WRITTEN_BOOK, 0), NonNullList.a(RecipeItemStack.a, RecipeItemStack.a(Items.WRITABLE_BOOK)));
        """);
        source.insert("after RecipeBookClone/<init>(MinecraftKey)", """
            // CraftBukkit end
        """);
    }
}
