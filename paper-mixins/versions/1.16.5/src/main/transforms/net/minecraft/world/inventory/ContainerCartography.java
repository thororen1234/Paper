package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ContainerCartography implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ContainerCartography", """
        // CraftBukkit start
        import org.bukkit.Location;
        import org.bukkit.craftbukkit.inventory.CraftInventoryCartography;
        import org.bukkit.craftbukkit.inventory.CraftInventoryView;
        import org.bukkit.entity.Player;
        // CraftBukkit end

        """);
        source.insert("before ContainerCartography/containerAccess", """
            // CraftBukkit start
            private CraftInventoryView bukkitEntity = null;
            private Player player;

            @Override
            public CraftInventoryView getBukkitView() {
                if (bukkitEntity != null) {
                    return bukkitEntity;
                }

                CraftInventoryCartography inventory = new CraftInventoryCartography(this.inventory, this.resultInventory);
                bukkitEntity = new CraftInventoryView(this.player, inventory, this);
                return bukkitEntity;
            }
            // CraftBukkit end
        """);
        source.insert("tail ContainerCartography/<init>(int, PlayerInventory, ContainerAccess)/anonymous [1/5]", """

                    // CraftBukkit start
                    @Override
                    public Location getLocation() {
                        return containeraccess.getLocation();
                    }
                    // CraftBukkit end
        """);
        source.insert("tail ContainerCartography/<init>(int, PlayerInventory, ContainerAccess)/anonymous [2/5]", """

                    // CraftBukkit start
                    @Override
                    public Location getLocation() {
                        return containeraccess.getLocation();
                    }
                    // CraftBukkit end
        """);
        source.insert("tail ContainerCartography/<init>(int, PlayerInventory, ContainerAccess)", """
                player = (Player) playerinventory.player.getBukkitEntity(); // CraftBukkit
        """);
        source.insert("head ContainerCartography/canUse(EntityHuman)/block", """
                if (!this.checkReachable) return true; // CraftBukkit
        """);
        source.insert("tail ContainerCartography/a(IInventory)", """
                org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareResultEvent(this, 2); // Paper
        """);
    }
}
