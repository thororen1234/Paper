package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ShulkerBoxMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ShulkerBoxMenu/container", """
            // CraftBukkit start
            private org.bukkit.craftbukkit.inventory.@org.jspecify.annotations.Nullable CraftInventoryView view;
            private final Inventory inventory;

            @Override
            public org.bukkit.craftbukkit.inventory.CraftInventoryView getBukkitView() {
                if (this.view != null) {
                    return this.view;
                }

                this.view = new org.bukkit.craftbukkit.inventory.CraftInventoryView(this.inventory.player.getBukkitEntity(), new org.bukkit.craftbukkit.inventory.CraftInventory(this.container), this);
                return this.view;
            }

            @Override
            public void startOpen() {
                this.container.startOpen(this.inventory.player);
            }
            // CraftBukkit end
        """);
        source.replace("ShulkerBoxMenu/<init>(int, Inventory, Container)/call startOpen", """
                this.inventory = inventory; // CraftBukkit
                // container.startOpen(inventory.player); // Paper - don't startOpen until menu actually opens
        """);
        source.insert("before ShulkerBoxMenu/stillValid(Player)/call stillValid", "        if (!this.checkReachable) return true; // CraftBukkit\n");
    }
}
