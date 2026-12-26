package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RecipeArmorDye implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before RecipeArmorDye", "head RecipeArmorDye", """
        public class RecipeArmorDye extends ShapelessRecipes implements IRecipe { // CraftBukkit - added extends
        """);
        source.insert("before RecipeArmorDye/<init>(MinecraftKey)", """
            // CraftBukkit start - Delegate to new parent class with bogus info
        """);
        source.replace("head RecipeArmorDye/<init>(MinecraftKey)", "tail RecipeArmorDye/<init>(MinecraftKey)", """
                super(minecraftkey, "", new ItemStack(Items.LEATHER_HELMET, 0), NonNullList.a(RecipeItemStack.a, RecipeItemStack.a(Items.BONE_MEAL)));
        """);
        source.insert("after RecipeArmorDye/<init>(MinecraftKey)", """
            // CraftBukkit end
        """);
    }
}
