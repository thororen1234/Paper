package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class HopperMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after HopperMenu/hopper", """
            // CraftBukkit start
            private org.bukkit.craftbukkit.inventory.@org.jspecify.annotations.Nullable CraftInventoryView view = null;
            private final Inventory inventory;

            @Override
            public org.bukkit.craftbukkit.inventory.CraftInventoryView getBukkitView() {
                if (this.view != null) {
                    return this.view;
                }

                org.bukkit.craftbukkit.inventory.CraftInventory inventory = new org.bukkit.craftbukkit.inventory.CraftInventory(this.hopper);
                this.view = new org.bukkit.craftbukkit.inventory.CraftInventoryView(this.inventory.player.getBukkitEntity(), inventory, this);
                return this.view;
            }
            // CraftBukkit end
        """);
        source.insert("before HopperMenu/<init>(int, Inventory, Container)/call checkContainerSize", "        this.inventory = inventory; // CraftBukkit\n");
        source.insert("before HopperMenu/stillValid(Player)/call stillValid", "        if (!this.checkReachable) return true; // CraftBukkit\n");
    }
}
