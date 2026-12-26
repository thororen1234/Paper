package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class HorseInventoryMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after HorseInventoryMenu/SLOT_HORSE_INVENTORY_START", """
            // CraftBukkit start
            org.bukkit.craftbukkit.inventory.CraftInventoryView bukkitEntity;
            Inventory player;

            @Override
            public org.bukkit.inventory.InventoryView getBukkitView() {
                if (this.bukkitEntity != null) {
                    return this.bukkitEntity;
                }

                return this.bukkitEntity = new org.bukkit.craftbukkit.inventory.CraftInventoryView(this.player.player.getBukkitEntity(), this.horseContainer.getOwner().getInventory(), this);
            }
            // CraftBukkit end
        """);
        source.insert("before HorseInventoryMenu/<init>(int, Inventory, Container, AbstractHorse, int)/access horseContainer", """
                this.player = inventory; // CraftBukkit - save player
        """);
    }
}
