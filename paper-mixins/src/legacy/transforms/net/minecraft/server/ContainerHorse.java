package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ContainerHorse implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.inventory.CraftInventoryView;
        import org.bukkit.inventory.InventoryView;
        // CraftBukkit end
        """);
        source.insert("before ContainerHorse/<init>(IInventory, IInventory, EntityHorseAbstract, EntityHuman)", """
            // CraftBukkit start
            org.bukkit.craftbukkit.inventory.CraftInventoryView bukkitEntity;
            PlayerInventory player;

            @Override
            public InventoryView getBukkitView() {
                if (bukkitEntity != null) {
                    return bukkitEntity;
                }

                return bukkitEntity = new CraftInventoryView(player.player.getBukkitEntity(), a.getOwner().getInventory(), this);
            }

        """);
        source.insert("head ContainerHorse/<init>(IInventory, IInventory, EntityHorseAbstract, EntityHuman)", """
                player = (PlayerInventory) iinventory;
                // CraftBukkit end
        """);
    }
}
