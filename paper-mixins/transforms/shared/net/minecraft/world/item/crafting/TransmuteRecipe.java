package io.papermc.paper.transforms.net.minecraft.world.item.crafting;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TransmuteRecipe implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before TransmuteRecipe/getSerializer()", """
            // CraftBukkit start
            @Override
            public org.bukkit.inventory.Recipe toBukkitRecipe(org.bukkit.NamespacedKey id) {
                return new org.bukkit.craftbukkit.inventory.CraftTransmuteRecipe(
                    id,
                    org.bukkit.craftbukkit.inventory.CraftItemType.minecraftToBukkit(this.result.item().orElseGet(() -> this.input.values.iterator().next()).value()),
                    org.bukkit.craftbukkit.inventory.CraftRecipe.toChoice(this.input),
                    org.bukkit.craftbukkit.inventory.CraftRecipe.toChoice(this.material)
                );
            }
            // CraftBukkit end

        """);
    }
}
