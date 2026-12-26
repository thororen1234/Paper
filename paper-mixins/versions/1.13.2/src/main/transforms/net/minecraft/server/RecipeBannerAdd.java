package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RecipeBannerAdd implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before RecipeBannerAdd", "head RecipeBannerAdd", """
        public class RecipeBannerAdd extends ShapelessRecipes implements IRecipe { // CraftBukkit - added extends
        """);
        source.insert("before RecipeBannerAdd/<init>(MinecraftKey)", """
            // CraftBukkit start - Delegate to new parent class with bogus info
        """);
        source.replace("head RecipeBannerAdd/<init>(MinecraftKey)", "tail RecipeBannerAdd/<init>(MinecraftKey)", """
                super(minecraftkey, "", new ItemStack(Items.WHITE_BANNER, 0), NonNullList.a(RecipeItemStack.a, RecipeItemStack.a(Items.WHITE_BANNER)));
        """);
        source.insert("after RecipeBannerAdd/<init>(MinecraftKey)", """
            // CraftBukkit end
        """);
    }
}
