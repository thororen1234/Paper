package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DispenserMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after DispenserMenu/dispenser", """
            // CraftBukkit start
            private org.bukkit.craftbukkit.inventory.@org.jspecify.annotations.Nullable CraftInventoryView view = null;
            private final Inventory inventory;
            // CraftBukkit end
        """);
        source.insert("before DispenserMenu/<init>(int, Inventory, Container)/call checkContainerSize", """
                // CraftBukkit start - Save player
                this.inventory = inventory;
                // CraftBukkit end
        """);
        source.insert("before DispenserMenu/stillValid(Player)/call stillValid", "        if (!this.checkReachable) return true; // CraftBukkit\n");
        source.insert("after DispenserMenu/removed(Player)", """

            // CraftBukkit start
            @Override
            public org.bukkit.craftbukkit.inventory.CraftInventoryView getBukkitView() {
                if (this.view != null) {
                    return this.view;
                }

                org.bukkit.craftbukkit.inventory.CraftInventory inventory = new org.bukkit.craftbukkit.inventory.CraftInventory(this.dispenser);
                this.view = new org.bukkit.craftbukkit.inventory.CraftInventoryView(this.inventory.player.getBukkitEntity(), inventory, this);
                return this.view;
            }
            // CraftBukkit end
        """);
    }
}
