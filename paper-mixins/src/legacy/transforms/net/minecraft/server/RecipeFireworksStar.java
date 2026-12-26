package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RecipeFireworksStar implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before RecipeFireworksStar", "head RecipeFireworksStar",
        //? if >= 1.14.4 {
            """
        public class RecipeFireworksStar extends ShapelessRecipes { // CraftBukkit - added extends
        """);
        //?} else {
        /*    """
        public class RecipeFireworksStar extends ShapelessRecipes implements IRecipe { // CraftBukkit - added extends
        """);
        *///?}
        source.replace("after RecipeFireworksStar/c", "head RecipeFireworksStar/block", """
            private static final Map<Item, ItemFireworks.EffectType> d = (Map) SystemUtils.a(Maps.newHashMap(), (hashmap) -> { // CraftBukkit - decompile error
        """);
        source.insert("before RecipeFireworksStar/<init>(MinecraftKey)", """
            // CraftBukkit start - Delegate to new parent class with bogus info
        """);
        source.replace("head RecipeFireworksStar/<init>(MinecraftKey)", "tail RecipeFireworksStar/<init>(MinecraftKey)",
        //? if >= 1.14.4 {
            """
                super(minecraftkey, "", new ItemStack(Items.FIREWORK_STAR), NonNullList.a(RecipeItemStack.a, RecipeItemStack.a(Items.GUNPOWDER)));
        """);
        //?} else {
        /*    """
                super(minecraftkey, "", new ItemStack(Items.FIREWORK_STAR, 0), NonNullList.a(RecipeItemStack.a, RecipeItemStack.a(Items.GUNPOWDER)));
        """);
        *///?}
        source.insert("after RecipeFireworksStar/<init>(MinecraftKey)", """
            // CraftBukkit end
        """);
    }
}
