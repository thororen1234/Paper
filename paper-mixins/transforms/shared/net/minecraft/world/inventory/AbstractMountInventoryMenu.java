package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractMountInventoryMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before AbstractMountInventoryMenu/SLOT_SADDLE", "after AbstractMountInventoryMenu/SLOT_INVENTORY_START", """
            public static final int SLOT_SADDLE = 0; // Paper - fix missing static
            public static final int SLOT_BODY_ARMOR = 1; // Paper - fix missing static
            public static final int SLOT_INVENTORY_START = 2; // Paper - fix missing static
        """);
        source.insert("before AbstractMountInventoryMenu/<init>(int, Inventory, Container, LivingEntity)", """
            // CraftBukkit start
            private org.bukkit.craftbukkit.inventory.@org.jspecify.annotations.Nullable CraftInventoryView view;
            private final Inventory inventory;

            @Override
            public org.bukkit.inventory.InventoryView getBukkitView() {
                if (this.view != null) {
                    return this.view;
                }

                return this.view = new org.bukkit.craftbukkit.inventory.CraftInventoryView(this.inventory.player.getBukkitEntity(), this.mountContainer.getOwner().getInventory(), this);
            }
            // CraftBukkit end

        """);
        source.insert("before AbstractMountInventoryMenu/<init>(int, Inventory, Container, LivingEntity)/access mountContainer", """
                this.inventory = playerInventory; // CraftBukkit
        """);
        source.insert("before AbstractMountInventoryMenu/stillValid(Player)/call hasInventoryChanged", """
                if (!this.checkReachable) return true; // CraftBukkit
        """);
    }
}
