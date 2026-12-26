package io.papermc.paper.transforms.net.minecraft.world.item.crafting;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DyeRecipe implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after DyeRecipe/display()", """

            // CraftBukkit start
            @Override
            public org.bukkit.inventory.Recipe toBukkitRecipe(org.bukkit.NamespacedKey id) {
                org.bukkit.inventory.ItemStack result = org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitCopy(this.result);
                org.bukkit.craftbukkit.inventory.CraftComplexRecipe recipe = new org.bukkit.craftbukkit.inventory.CraftComplexRecipe(id, result, this);
                recipe.setGroup(this.group());
                recipe.setCategory(org.bukkit.craftbukkit.inventory.CraftRecipe.getCategory(this.category()));
                return recipe;
            }
            // CraftBukkit end
        """);
    }
}
