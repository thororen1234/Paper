package io.papermc.paper.transforms.net.minecraft.world.item.crafting;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IRecipeComplex implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail IRecipeComplex", """

            // CraftBukkit start
            @Override
            public org.bukkit.inventory.Recipe toBukkitRecipe() {
                return new org.bukkit.craftbukkit.inventory.CraftComplexRecipe(this);
            }
            // CraftBukkit end
        """);
    }
}
