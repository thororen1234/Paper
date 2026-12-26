package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ShulkerBoxMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ShulkerBoxMenu/container", """
            // CraftBukkit start
            private org.bukkit.craftbukkit.inventory.CraftInventoryView bukkitEntity;
            private Inventory player;

            @Override
            public org.bukkit.craftbukkit.inventory.CraftInventoryView getBukkitView() {
                if (this.bukkitEntity != null) {
                    return this.bukkitEntity;
                }

                this.bukkitEntity = new org.bukkit.craftbukkit.inventory.CraftInventoryView(this.player.player.getBukkitEntity(), new org.bukkit.craftbukkit.inventory.CraftInventory(this.container), this);
                return this.bukkitEntity;
            }
            // CraftBukkit end
        """);
        source.insert("before ShulkerBoxMenu/<init>(int, Inventory, Container)/access player", """
                this.player = playerInventory; // CraftBukkit - save player
        """);
        source.insert("head ShulkerBoxMenu/stillValid(Player)/block", """
                if (!this.checkReachable) return true; // CraftBukkit
        """);
    }
}
