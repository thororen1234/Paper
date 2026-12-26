package io.papermc.paper.transforms.net.minecraft.world.item.crafting;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CampfireCookingRecipe implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after CampfireCookingRecipe/recipeBookCategory()", """

            // CraftBukkit start
            @Override
            public org.bukkit.inventory.Recipe toBukkitRecipe(org.bukkit.NamespacedKey id) {
                org.bukkit.inventory.ItemStack result = org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitCopy(this.result());

                org.bukkit.craftbukkit.inventory.CraftCampfireRecipe recipe = new org.bukkit.craftbukkit.inventory.CraftCampfireRecipe(id, result, org.bukkit.craftbukkit.inventory.CraftRecipe.toChoice(this.input()), this.experience(), this.cookingTime());
                recipe.setGroup(this.group());
                recipe.setCategory(org.bukkit.craftbukkit.inventory.CraftRecipe.getCategory(this.category()));

                return recipe;
            }
            // CraftBukkit end
        """);
    }
}
