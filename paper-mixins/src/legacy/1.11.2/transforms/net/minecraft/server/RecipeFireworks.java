package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RecipeFireworks implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before RecipeFireworks", "head RecipeFireworks", """
        public class RecipeFireworks extends ShapelessRecipes implements IRecipe { // CraftBukkit - added extends
        """);
        source.insert(
            //? if >= 1.13.2 {
            "before RecipeFireworks/<init>(MinecraftKey)",
            //?} else {
            /*"before RecipeFireworks/<init>()",
            *///?}
            """
            // CraftBukkit start - Delegate to new parent class with bogus info
        """);
        //? if >= 1.13.2 {
        source.replace("head RecipeFireworks/<init>(MinecraftKey)", "tail RecipeFireworks/<init>(MinecraftKey)", """
                super(minecraftkey, "", new ItemStack(Items.FIREWORK_ROCKET, 0), NonNullList.a(RecipeItemStack.a, RecipeItemStack.a(Items.GUNPOWDER)));
        """);
        source.insert("after RecipeFireworks/<init>(MinecraftKey)",
        //?} else if >= 1.12.2 {
        /*source.insert("head RecipeFireworks/<init>()", """
                super("", new ItemStack(Items.FIREWORKS, 0, 0), NonNullList.a(RecipeItemStack.a, RecipeItemStack.a(Items.GUNPOWDER)));
        """);
        source.insert("after RecipeFireworks/<init>()",
        *///?} else {
        /*source.insert("head RecipeFireworks/<init>()", """
                super(new ItemStack(Items.FIREWORKS, 0, 0), java.util.Arrays.asList(new ItemStack(Items.GUNPOWDER, 0, 5)));
        """);
        source.insert("after RecipeFireworks/<init>()",
        *///?}
            """
            // CraftBukkit end
        """);
    }
}
