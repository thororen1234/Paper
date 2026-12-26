package io.papermc.paper.transforms.net.minecraft.world.item.crafting;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StonecutterRecipe implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail StonecutterRecipe", """

            // CraftBukkit start
            @Override
            public org.bukkit.inventory.Recipe toBukkitRecipe(org.bukkit.NamespacedKey id) {
                org.bukkit.craftbukkit.inventory.CraftItemStack result = org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(this.result());

                org.bukkit.craftbukkit.inventory.CraftStonecuttingRecipe recipe = new org.bukkit.craftbukkit.inventory.CraftStonecuttingRecipe(id, result, org.bukkit.craftbukkit.inventory.CraftRecipe.toBukkit(this.input()));
                recipe.setGroup(this.group());

                return recipe;
            }
            // CraftBukkit end
        """);
    }
}
