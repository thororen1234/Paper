package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ContainerChest implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ContainerChest", """
        // CraftBukkit start
        import net.minecraft.world.InventoryLargeChest;
        import org.bukkit.craftbukkit.inventory.CraftInventory;
        import org.bukkit.craftbukkit.inventory.CraftInventoryView;
        // CraftBukkit end

        """);
        source.insert("after ContainerChest/d", """
            // CraftBukkit start
            private CraftInventoryView bukkitEntity = null;
            private PlayerInventory player;

            @Override
            public CraftInventoryView getBukkitView() {
                if (bukkitEntity != null) {
                    return bukkitEntity;
                }

                CraftInventory inventory;
                if (this.container instanceof PlayerInventory) {
                    inventory = new org.bukkit.craftbukkit.inventory.CraftInventoryPlayer((PlayerInventory) this.container);
                } else if (this.container instanceof InventoryLargeChest) {
                    inventory = new org.bukkit.craftbukkit.inventory.CraftInventoryDoubleChest((InventoryLargeChest) this.container);
                } else {
                    inventory = new CraftInventory(this.container);
                }

                bukkitEntity = new CraftInventoryView(this.player.player.getBukkitEntity(), inventory, this);
                return bukkitEntity;
            }
            // CraftBukkit end
        """);
        source.insert("before ContainerChest/<init>(Containers<?>, int, PlayerInventory, IInventory, int)/l", """
                // CraftBukkit start - Save player
                this.player = playerinventory;
                // CraftBukkit end

        """);
        source.insert("head ContainerChest/canUse(EntityHuman)/block", """
                if (!this.checkReachable) return true; // CraftBukkit
        """);
    }
}
