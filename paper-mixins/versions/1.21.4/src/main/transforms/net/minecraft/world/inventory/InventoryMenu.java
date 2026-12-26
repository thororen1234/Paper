package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class InventoryMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access resources", """
        import net.minecraft.network.chat.Component;
        """);
        source.insert("after InventoryMenu/owner", """
            // CraftBukkit start
            private org.bukkit.craftbukkit.inventory.CraftInventoryView bukkitEntity = null;
            // CraftBukkit end
        """);
        source.replace("head InventoryMenu/<init>(Inventory, boolean, Player)", "after InventoryMenu/<init>(Inventory, boolean, Player)/use super", """
                // CraftBukkit start
                super((MenuType) null, 0, 2, 2, playerInventory); // CraftBukkit - save player
                this.setTitle(Component.translatable("container.crafting")); // SPIGOT-4722: Allocate title for player inventory
                // CraftBukkit end
        """);
        source.insert("tail InventoryMenu", """

            // CraftBukkit start
            @Override
            public org.bukkit.craftbukkit.inventory.CraftInventoryView getBukkitView() {
                if (this.bukkitEntity != null) {
                    return this.bukkitEntity;
                }

                org.bukkit.craftbukkit.inventory.CraftInventoryCrafting inventory = new org.bukkit.craftbukkit.inventory.CraftInventoryCrafting(this.craftSlots, this.resultSlots);
                this.bukkitEntity = new org.bukkit.craftbukkit.inventory.CraftInventoryView(this.owner.getBukkitEntity(), inventory, this);
                return this.bukkitEntity;
            }
            // CraftBukkit end
        """);
    }
}
