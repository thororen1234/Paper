package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IRecipe implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail IRecipe", """

            org.bukkit.inventory.Recipe toBukkitRecipe(); // CraftBukkit

            java.util.List<ItemStack> getIngredients(); // Spigot
        """);
    }
}
