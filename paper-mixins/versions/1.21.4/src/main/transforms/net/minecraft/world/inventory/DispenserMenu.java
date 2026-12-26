package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DispenserMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after DispenserMenu/dispenser", """
            // CraftBukkit start
            private org.bukkit.craftbukkit.inventory.CraftInventoryView bukkitEntity = null;
            private Inventory player;
            // CraftBukkit end
        """);
        source.insert("before DispenserMenu/<init>(int, Inventory, Container)/use checkContainerSize", """
                // CraftBukkit start - Save player
                this.player = playerInventory;
                // CraftBukkit end
        """);
        source.insert("head DispenserMenu/stillValid(Player)/block", """
                if (!this.checkReachable) return true; // CraftBukkit
        """);
        source.insert("tail DispenserMenu", """

            // CraftBukkit start
            @Override
            public org.bukkit.craftbukkit.inventory.CraftInventoryView getBukkitView() {
                if (this.bukkitEntity != null) {
                    return this.bukkitEntity;
                }

                org.bukkit.craftbukkit.inventory.CraftInventory inventory = new org.bukkit.craftbukkit.inventory.CraftInventory(this.dispenser);
                this.bukkitEntity = new org.bukkit.craftbukkit.inventory.CraftInventoryView(this.player.player.getBukkitEntity(), inventory, this);
                return this.bukkitEntity;
            }
            // CraftBukkit end
        """);
    }
}
