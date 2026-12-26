package io.papermc.paper.transforms.net.minecraft.world.item.crafting;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RecipeHolder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before RecipeHolder/equals(Object)", """
            // CraftBukkit start
            public final org.bukkit.inventory.Recipe toBukkitRecipe() {
                return this.value.toBukkitRecipe(org.bukkit.craftbukkit.util.CraftNamespacedKey.fromMinecraft(this.id.location()));
            }
            // CraftBukkit end

        """);
    }
}
