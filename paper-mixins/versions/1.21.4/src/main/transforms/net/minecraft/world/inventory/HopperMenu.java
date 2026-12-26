package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class HopperMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after HopperMenu/hopper", """
            // CraftBukkit start
            private org.bukkit.craftbukkit.inventory.CraftInventoryView bukkitEntity = null;
            private Inventory player;

            @Override
            public org.bukkit.craftbukkit.inventory.CraftInventoryView getBukkitView() {
                if (this.bukkitEntity != null) {
                    return this.bukkitEntity;
                }

                org.bukkit.craftbukkit.inventory.CraftInventory inventory = new org.bukkit.craftbukkit.inventory.CraftInventory(this.hopper);
                this.bukkitEntity = new org.bukkit.craftbukkit.inventory.CraftInventoryView(this.player.player.getBukkitEntity(), inventory, this);
                return this.bukkitEntity;
            }
            // CraftBukkit end
        """);
        source.insert("before HopperMenu/<init>(int, Inventory, Container)/use checkContainerSize", """
                this.player = playerInventory; // CraftBukkit - save player
        """);
        source.insert("head HopperMenu/stillValid(Player)/block", """
                if (!this.checkReachable) return true; // CraftBukkit
        """);
    }
}
