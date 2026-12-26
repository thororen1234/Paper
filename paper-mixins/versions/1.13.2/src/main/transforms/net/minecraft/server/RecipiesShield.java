package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RecipiesShield implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before RecipiesShield", "head RecipiesShield", """
        public class RecipiesShield extends ShapelessRecipes implements IRecipe { // CraftBukkit - added extends
        """);
        source.insert("before RecipiesShield/<init>(MinecraftKey)", """
            // CraftBukkit start - Delegate to new parent class with bogus info
        """);
        source.replace("head RecipiesShield/<init>(MinecraftKey)", "tail RecipiesShield/<init>(MinecraftKey)", """
                super(minecraftkey, "", new ItemStack(Items.SHIELD, 0), NonNullList.a(RecipeItemStack.a, RecipeItemStack.a(Items.WHITE_BANNER)));
        """);
        source.insert("after RecipiesShield/<init>(MinecraftKey)", """
            // CraftBukkit end
        """);
    }
}
