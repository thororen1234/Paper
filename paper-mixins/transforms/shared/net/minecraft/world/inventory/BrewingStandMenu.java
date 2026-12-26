package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BrewingStandMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after BrewingStandMenu/ingredientSlot", """
            // CraftBukkit start
            private org.bukkit.craftbukkit.inventory.view.@org.jspecify.annotations.Nullable CraftBrewingStandView view = null;
            private final Inventory inventory;
            // CraftBukkit end
        """);
        source.insert("before BrewingStandMenu/<init>(int, Inventory, Container, ContainerData)/call checkContainerSize", """
                this.inventory = inventory; // CraftBukkit
        """);
        source.insert("before BrewingStandMenu/stillValid(Player)/call stillValid", "        if (!this.checkReachable) return true; // CraftBukkit\n");
        source.insert("after BrewingStandMenu/PotionSlot", """
            // CraftBukkit start
            @Override
            public org.bukkit.craftbukkit.inventory.view.CraftBrewingStandView getBukkitView() {
                if (this.view != null) {
                    return this.view;
                }

                org.bukkit.craftbukkit.inventory.CraftInventoryBrewer inventory = new org.bukkit.craftbukkit.inventory.CraftInventoryBrewer(this.brewingStand);
                this.view = new org.bukkit.craftbukkit.inventory.view.CraftBrewingStandView(this.inventory.player.getBukkitEntity(), inventory, this);
                return this.view;
            }
            // CraftBukkit end
        """);
    }
}
