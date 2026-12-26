package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ContainerHopper implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ContainerHopper", """
        // CraftBukkit start
        import org.bukkit.craftbukkit.inventory.CraftInventory;
        import org.bukkit.craftbukkit.inventory.CraftInventoryView;
        // CraftBukkit end

        """);
        source.insert("after ContainerHopper/hopper", """

            // CraftBukkit start
            private CraftInventoryView bukkitEntity = null;
            private PlayerInventory player;

            @Override
            public CraftInventoryView getBukkitView() {
                if (bukkitEntity != null) {
                    return bukkitEntity;
                }

                CraftInventory inventory = new CraftInventory(this.hopper);
                bukkitEntity = new CraftInventoryView(this.player.player.getBukkitEntity(), inventory, this);
                return bukkitEntity;
            }
            // CraftBukkit end
        """);
        source.insert("before ContainerHopper/<init>(int, PlayerInventory, IInventory)/use a", """
                this.player = playerinventory; // CraftBukkit - save player
        """);
        source.insert("head ContainerHopper/canUse(EntityHuman)/block", """
                if (!this.checkReachable) return true; // CraftBukkit
        """);
    }
}
