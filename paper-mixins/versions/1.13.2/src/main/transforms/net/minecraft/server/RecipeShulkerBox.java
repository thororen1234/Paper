package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RecipeShulkerBox implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before RecipeShulkerBox", "head RecipeShulkerBox", """
        public class RecipeShulkerBox extends ShapelessRecipes implements IRecipe { // CraftBukkit - added extends
        """);
        source.insert("before RecipeShulkerBox/<init>(MinecraftKey)", """
            // CraftBukkit start - Delegate to new parent class with bogus info
        """);
        source.replace("head RecipeShulkerBox/<init>(MinecraftKey)", "tail RecipeShulkerBox/<init>(MinecraftKey)", """
                super(minecraftkey, "", new ItemStack(Blocks.WHITE_SHULKER_BOX, 0), NonNullList.a(RecipeItemStack.a, RecipeItemStack.a(Items.BONE_MEAL)));
        """);
        source.insert("after RecipeShulkerBox/<init>(MinecraftKey)", """
            // CraftBukkit end
        """);
    }
}
