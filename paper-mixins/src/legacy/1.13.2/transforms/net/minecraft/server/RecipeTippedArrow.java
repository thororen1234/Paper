package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RecipeTippedArrow implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before RecipeTippedArrow", "head RecipeTippedArrow",
        //? if >= 1.14.4 {
            """
        public class RecipeTippedArrow extends ShapedRecipes { // CraftBukkit
        """);
        //?} else {
        /*    """
        public class RecipeTippedArrow extends ShapedRecipes implements IRecipe { // CraftBukkit
        """);
        *///?}
        source.insert("before RecipeTippedArrow/<init>(MinecraftKey)", """
            // CraftBukkit start
        """);
        source.replace("head RecipeTippedArrow/<init>(MinecraftKey)", "tail RecipeTippedArrow/<init>(MinecraftKey)", """
                super(minecraftkey, "", 3, 3, NonNullList.a(RecipeItemStack.a,
                        RecipeItemStack.a(Items.ARROW), RecipeItemStack.a(Items.ARROW), RecipeItemStack.a(Items.ARROW),
                        RecipeItemStack.a(Items.ARROW), RecipeItemStack.a(Items.LINGERING_POTION), RecipeItemStack.a(Items.ARROW),
                        RecipeItemStack.a(Items.ARROW), RecipeItemStack.a(Items.ARROW), RecipeItemStack.a(Items.ARROW)),
                        new ItemStack(Items.TIPPED_ARROW, 8));
        """);
        source.insert("after RecipeTippedArrow/<init>(MinecraftKey)", """
            // CraftBukkit end
        """);
    }
}
