package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ContainerBeacon implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        import org.bukkit.craftbukkit.inventory.CraftInventoryView; // CraftBukkit
        """);
        source.insert("after ContainerBeacon/f", """
            // CraftBukkit start
            private CraftInventoryView bukkitEntity = null;
            private PlayerInventory player;
            // CraftBukkit end
        """);
        source.insert("head ContainerBeacon/<init>(IInventory, IInventory)", """
                player = (PlayerInventory) iinventory; // CraftBukkit - TODO: check this
        """);
        source.insert("head ContainerBeacon/canUse(EntityHuman)", """
                if (!this.checkReachable) return true; // CraftBukkit
        """);
        source.insert("tail ContainerBeacon", """

            // CraftBukkit start
            @Override
            public CraftInventoryView getBukkitView() {
                if (bukkitEntity != null) {
                    return bukkitEntity;
                }

                org.bukkit.craftbukkit.inventory.CraftInventory inventory = new org.bukkit.craftbukkit.inventory.CraftInventoryBeacon((TileEntityBeacon) this.beacon); // TODO - check this
                bukkitEntity = new CraftInventoryView(this.player.player.getBukkitEntity(), inventory, this);
                return bukkitEntity;
            }
            // CraftBukkit end
        """);
    }
}
