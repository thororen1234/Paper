package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RecipesFurnace implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after RecipesFurnace/a", "after RecipesFurnace/recipes", """
            public Map<ItemStack, ItemStack> recipes = Maps.newHashMap();
        """);
        source.insert("after RecipesFurnace/experience", """
            public Map<ItemStack,ItemStack> customRecipes = Maps.newHashMap(); // CraftBukkit - add field
            public Map<ItemStack,Float> customExperience = Maps.newHashMap(); // CraftBukkit - add field
        """);
        source.insert("before RecipesFurnace/registerRecipe(Block, ItemStack, float)", """
            // CraftBukkit start - add method
            public void registerRecipe(ItemStack itemstack, ItemStack itemstack1, float f) {
                this.customRecipes.put(itemstack, itemstack1);
                this.customExperience.put(itemstack, f);
            }
            // CraftBukkit end

        """);
        source.replace("head RecipesFurnace/getResult(ItemStack)", "after RecipesFurnace/getResult(ItemStack)/iterator", """
                // CraftBukkit start - initialize to customRecipes
                boolean vanilla = false;
                Iterator<Entry<ItemStack, ItemStack>> iterator = this.customRecipes.entrySet().iterator();
                // CraftBukkit end
        """);
        source.replace("after RecipesFurnace/getResult(ItemStack)/call hasNext", "tail RecipesFurnace/getResult(ItemStack)/block [3/3]", """
                        // CraftBukkit start - fall back to vanilla recipes
                        if (!vanilla && !this.recipes.isEmpty()) {
                            iterator = this.recipes.entrySet().iterator();
                            vanilla = true;
                        } else {
                            return ItemStack.a;
                        }
                        // CraftBukkit end
        """);
        source.replace("head RecipesFurnace/b(ItemStack)", "after RecipesFurnace/b(ItemStack)/iterator", """
                // CraftBukkit start - initialize to customRecipes
                boolean vanilla = false;
                Iterator<Entry<ItemStack, Float>> iterator = this.customExperience.entrySet().iterator();
                // CraftBukkit end
        """);
        source.replace("after RecipesFurnace/b(ItemStack)/call hasNext", "after RecipesFurnace/b(ItemStack)/float_literal", """
                        // CraftBukkit start - fall back to vanilla recipes
                        if (!vanilla && !this.experience.isEmpty()) {
                            iterator = this.experience.entrySet().iterator();
                            vanilla = true;
                        } else {
                            return 0.0F;
                        }
                        // CraftBukkit end
        """);
    }
}
