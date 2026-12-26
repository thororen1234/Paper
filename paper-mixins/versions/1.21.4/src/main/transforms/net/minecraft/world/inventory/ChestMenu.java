package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChestMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ChestMenu/containerRows", """
            // CraftBukkit start
            private org.bukkit.craftbukkit.inventory.CraftInventoryView bukkitEntity = null;
            private Inventory player;

            @Override
            public org.bukkit.craftbukkit.inventory.CraftInventoryView getBukkitView() {
                if (this.bukkitEntity != null) {
                    return this.bukkitEntity;
                }

                org.bukkit.craftbukkit.inventory.CraftInventory inventory;
                if (this.container instanceof Inventory) {
                    inventory = new org.bukkit.craftbukkit.inventory.CraftInventoryPlayer((Inventory) this.container);
                } else if (this.container instanceof net.minecraft.world.CompoundContainer) {
                    inventory = new org.bukkit.craftbukkit.inventory.CraftInventoryDoubleChest((net.minecraft.world.CompoundContainer) this.container);
                } else {
                    inventory = new org.bukkit.craftbukkit.inventory.CraftInventory(this.container);
                }

                this.bukkitEntity = new org.bukkit.craftbukkit.inventory.CraftInventoryView(this.player.player.getBukkitEntity(), inventory, this);
                return this.bukkitEntity;
            }
            // CraftBukkit end
        """);
        source.insert("before ChestMenu/<init>(MenuType<?>, int, Inventory, Container, int)/i", """
                // CraftBukkit start - Save player
                this.player = playerInventory;
                // CraftBukkit end
        """);
        source.insert("head ChestMenu/stillValid(Player)/block", """
                if (!this.checkReachable) return true; // CraftBukkit
        """);
    }
}
