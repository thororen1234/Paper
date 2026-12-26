package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ContainerAnvil implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Logger", """

        import org.bukkit.craftbukkit.inventory.CraftInventoryView; // CraftBukkit
        """);
        source.insert("after ContainerAnvil/m", """
            // CraftBukkit start
            private CraftInventoryView bukkitEntity = null;
            private PlayerInventory player;
            // CraftBukkit end
        """);
        source.insert("head ContainerAnvil/<init>(PlayerInventory, World, BlockPosition, EntityHuman)", """
                this.player = playerinventory; // CraftBukkit
        """);
        source.insert("head ContainerAnvil/a(EntityHuman)", """
                if (!this.checkReachable) return true; // CraftBukkit
        """);
        source.insert("tail ContainerAnvil", """

            // CraftBukkit start
            @Override
            public CraftInventoryView getBukkitView() {
                if (bukkitEntity != null) {
                    return bukkitEntity;
                }

                org.bukkit.craftbukkit.inventory.CraftInventory inventory = new org.bukkit.craftbukkit.inventory.CraftInventoryAnvil(this.h, this.g);
                bukkitEntity = new CraftInventoryView(this.player.player.getBukkitEntity(), inventory, this);
                return bukkitEntity;
            }
            // CraftBukkit end
        """);
    }
}
