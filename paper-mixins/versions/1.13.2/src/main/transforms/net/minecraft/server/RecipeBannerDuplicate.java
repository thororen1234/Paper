package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RecipeBannerDuplicate implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before RecipeBannerDuplicate", "head RecipeBannerDuplicate", """
        public class RecipeBannerDuplicate extends ShapelessRecipes implements IRecipe { // CraftBukkit - added extends
        """);
        source.insert("before RecipeBannerDuplicate/<init>(MinecraftKey)", """
            // CraftBukkit start - Delegate to new parent class with bogus info
        """);
        source.replace("head RecipeBannerDuplicate/<init>(MinecraftKey)", "tail RecipeBannerDuplicate/<init>(MinecraftKey)", """
                super(minecraftkey, "", new ItemStack(Items.WHITE_BANNER, 0), NonNullList.a(RecipeItemStack.a, RecipeItemStack.a(Items.WHITE_BANNER)));
        """);
        source.insert("after RecipeBannerDuplicate/<init>(MinecraftKey)", """
            // CraftBukkit end
        """);
    }
}
