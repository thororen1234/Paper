package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ContainerChest implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.inventory.CraftInventory;
        import org.bukkit.craftbukkit.inventory.CraftInventoryView;
        // CraftBukkit end
        """);
        source.insert(
            //? if >= 1.14.4 {
            "after ContainerChest/d",
            //?} else {
            /*"after ContainerChest/f",
            *///?}
            """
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
        //? if >= 1.14.4 {
        source.insert("before ContainerChest/<init>(Containers<?>, int, PlayerInventory, IInventory, int)/l", """
                // CraftBukkit start - Save player
                this.player = playerinventory;
                // CraftBukkit end

        """);
        source.insert("head ContainerChest/canUse(EntityHuman)/block",
        //?} else {
        /*source.insert("after ContainerChest/<init>(IInventory, IInventory, EntityHuman)/i", """

                // CraftBukkit start - Save player
                // TODO: Should we check to make sure it really is an InventoryPlayer?
                this.player = (PlayerInventory) iinventory;
                // CraftBukkit end
        """);
        source.insert("head ContainerChest/a(EntityHuman)",
        *///?}
            """
                if (!this.checkReachable) return true; // CraftBukkit
        """);
    }
}
