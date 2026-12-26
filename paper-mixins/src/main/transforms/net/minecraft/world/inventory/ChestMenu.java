package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChestMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ChestMenu/containerRows", """
            // CraftBukkit start
            private org.bukkit.craftbukkit.inventory.@org.jspecify.annotations.Nullable CraftInventoryView view = null;
            private final Inventory inventory;

            @Override
            public org.bukkit.craftbukkit.inventory.CraftInventoryView getBukkitView() {
                if (this.view != null) {
                    return this.view;
                }

                org.bukkit.craftbukkit.inventory.CraftInventory inventory;
                if (this.container instanceof Inventory) {
                    inventory = new org.bukkit.craftbukkit.inventory.CraftInventoryPlayer((Inventory) this.container);
                } else if (this.container instanceof net.minecraft.world.CompoundContainer) {
                    inventory = new org.bukkit.craftbukkit.inventory.CraftInventoryDoubleChest((net.minecraft.world.CompoundContainer) this.container);
                } else {
                    inventory = new org.bukkit.craftbukkit.inventory.CraftInventory(this.container);
                }

                this.view = new org.bukkit.craftbukkit.inventory.CraftInventoryView(this.inventory.player.getBukkitEntity(), inventory, this);
                return this.view;
            }

            @Override
            public void startOpen() {
                this.container.startOpen(this.inventory.player);
            }
            // CraftBukkit end
        """);
        source.replace("ChestMenu/<init>(MenuType<?>, int, Inventory, Container, int)/call startOpen", """
                // container.startOpen(playerInventory.player); // Paper - don't startOpen until menu actually opens
                // CraftBukkit start - Save player
                this.inventory = inventory;
                // CraftBukkit end
        """);
        source.insert("before ChestMenu/stillValid(Player)/call stillValid", "        if (!this.checkReachable) return true; // CraftBukkit\n");
    }
}
