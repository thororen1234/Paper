package io.papermc.paper.transforms.net.minecraft.world.item.crafting;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BrewingRecipe implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after BrewingRecipe/Factory", """

            // Paper start - Recipe API
            @Override
            public org.bukkit.inventory.Recipe toBukkitRecipe(final org.bukkit.NamespacedKey id) {
                return new org.bukkit.inventory.BrewingRecipe(
                    id,
                    org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitCopy(this.output),
                    org.bukkit.craftbukkit.inventory.CraftRecipe.toChoice(this.input.ingredient()),
                    org.bukkit.craftbukkit.inventory.CraftRecipe.toChoice(this.reagent.ingredient())
                );
            }
            // Paper end - Recipe API
        """);
    }
}
