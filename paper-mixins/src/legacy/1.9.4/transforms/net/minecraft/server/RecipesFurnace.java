package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RecipesFurnace implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.10.2 {
        source.replace("after RecipesFurnace/a", "after RecipesFurnace/recipes", """
            public Map<ItemStack, ItemStack> recipes = Maps.newHashMap();
        """);
        source.insert("after RecipesFurnace/experience", """
            public Map<ItemStack,ItemStack> customRecipes = Maps.newHashMap(); // CraftBukkit - add field
            public Map<ItemStack,Float> customExperience = Maps.newHashMap(); // CraftBukkit - add field
        """);
        //?} else {
        /*source.replace("RecipesFurnace/c", """
            private Map<ItemStack, Float> c = Maps.newHashMap(); // PAIL: rename
            public Map<ItemStack,ItemStack> customRecipes = Maps.newHashMap(); // CraftBukkit - add field
            public Map<ItemStack,Float> customExperience = Maps.newHashMap(); // CraftBukkit - add field
        """);
        *///?}
        source.insert("before RecipesFurnace/registerRecipe(Block, ItemStack, float)", """
            // CraftBukkit start - add method
            public void registerRecipe(ItemStack itemstack, ItemStack itemstack1, float f) {
                this.customRecipes.put(itemstack, itemstack1);
            }
            // CraftBukkit end

        """);
        source.replace("after RecipesFurnace/getResult(ItemStack)/modifiers", "after RecipesFurnace/getResult(ItemStack)/iterator", """
                // CraftBukkit start - initialize to customRecipes
                boolean vanilla = false;
                Iterator<Entry<ItemStack, ItemStack>> iterator = this.customRecipes.entrySet().iterator();
                // CraftBukkit end
        """);
        source.replace("after RecipesFurnace/getResult(ItemStack)/call hasNext", "after RecipesFurnace/getResult(ItemStack)/null_literal", """
                        // CraftBukkit start - fall back to vanilla recipes
                        if (!vanilla && !this.recipes.isEmpty()) {
                            iterator = this.recipes.entrySet().iterator();
                            vanilla = true;
                        } else {
                            return null;
                        }
                        // CraftBukkit end
        """);
        source.replace("head RecipesFurnace/b(ItemStack)", "after RecipesFurnace/b(ItemStack)/iterator", """
                // CraftBukkit start - initialize to customRecipes
                boolean vanilla = false;
                Iterator<Entry<ItemStack, Float>> iterator = this.customExperience.entrySet().iterator();
                // CraftBukkit end
        """);
        source.replace("after RecipesFurnace/b(ItemStack)/call hasNext", "after RecipesFurnace/b(ItemStack)/float_literal",
        //? if >= 1.10.2 {
            """
                        // CraftBukkit start - fall back to vanilla recipes
                        if (!vanilla && !this.experience.isEmpty()) {
                            iterator = this.experience.entrySet().iterator();
                            vanilla = true;
                        } else {
                            return 0.0F;
                        }
                        // CraftBukkit end
        """);
        //?} else {
        /*    """
                        // CraftBukkit start - fall back to vanilla recipes
                        if (!vanilla && !this.c.isEmpty()) {
                            iterator = this.c.entrySet().iterator();
                            vanilla = true;
                        } else {
                            return 0.0F;
                        }
                        // CraftBukkit end
        """);
        *///?}
    }
}
