package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ContainerHorse implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.9.4 {
        source.insert("after use javax", """
        // CraftBukkit start
        import org.bukkit.craftbukkit.inventory.CraftInventory;
        import org.bukkit.craftbukkit.inventory.CraftInventoryView;
        import org.bukkit.inventory.InventoryView;
        // CraftBukkit end
        """);
        //?} else {
        /*source.insert("after package", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.inventory.CraftInventory;
        import org.bukkit.craftbukkit.inventory.CraftInventoryView;
        import org.bukkit.inventory.InventoryView;
        // CraftBukkit end
        """);
        *///?}
        source.insert("before ContainerHorse/<init>(IInventory, IInventory, EntityHorse, EntityHuman)", """
            // CraftBukkit start
            org.bukkit.craftbukkit.inventory.CraftInventoryView bukkitEntity;
            PlayerInventory player;

            @Override
            public InventoryView getBukkitView() {
                if (bukkitEntity != null) {
                    return bukkitEntity;
                }

                CraftInventory inventory = new org.bukkit.craftbukkit.inventory.CraftInventoryHorse(this.a);
                return bukkitEntity = new CraftInventoryView(player.player.getBukkitEntity(), inventory, this);
            }

        """);
        source.insert("head ContainerHorse/<init>(IInventory, IInventory, EntityHorse, EntityHuman)", """
                player = (PlayerInventory) iinventory;
                // CraftBukkit end
        """);
    }
}
