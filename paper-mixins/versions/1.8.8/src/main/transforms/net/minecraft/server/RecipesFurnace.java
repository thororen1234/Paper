package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RecipesFurnace implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after RecipesFurnace/c", """
            public Map customRecipes = Maps.newHashMap(); // CraftBukkit - add field
        """);
        source.replace("before RecipesFurnace/<init>()", "head RecipesFurnace/<init>()", """
            public RecipesFurnace() { // PAIL: Public
        """);
        source.insert("before RecipesFurnace/registerRecipe(Block, ItemStack, float)", """
            // CraftBukkit start - add method
            public void registerRecipe(ItemStack itemstack, ItemStack itemstack1) {
                this.customRecipes.put(itemstack, itemstack1);
            }
            // CraftBukkit end

        """);
        source.replace("head RecipesFurnace/getResult(ItemStack)", "after RecipesFurnace/getResult(ItemStack)/iterator", """
                // CraftBukkit start - initialize to customRecipes
                boolean vanilla = false;
                Iterator iterator = this.customRecipes.entrySet().iterator();
                // CraftBukkit end
        """);
        source.replace("after RecipesFurnace/getResult(ItemStack)/call hasNext", "after RecipesFurnace/getResult(ItemStack)/null_literal", """
                        // CraftBukkit start - fall back to vanilla recipes
                        if (!vanilla && !recipes.isEmpty()) {
                            iterator = this.recipes.entrySet().iterator();
                            vanilla = true;
                        } else {
                            return null;
                        }
                        // CraftBukkit end
        """);
    }
}
