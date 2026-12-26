package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ContainerDispenser implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.inventory.CraftInventory;
        import org.bukkit.craftbukkit.inventory.CraftInventoryView;
        // CraftBukkit end
        """);
        source.insert("after ContainerDispenser/items", """
            // CraftBukkit start
            private CraftInventoryView bukkitEntity = null;
            private PlayerInventory player;
            // CraftBukkit end
        """);
        //? if >= 1.14.4 {
        source.insert("after ContainerDispenser/<init>(int, PlayerInventory, IInventory)/call super", """
                // CraftBukkit start - Save player
                this.player = playerinventory;
                // CraftBukkit end

        """);
        source.insert("head ContainerDispenser/canUse(EntityHuman)/block",
        //?} else {
        /*source.insert("after ContainerDispenser/<init>(IInventory, IInventory)/access items", """
                // CraftBukkit start - Save player
                // TODO: Should we check to make sure it really is an InventoryPlayer?
                this.player = (PlayerInventory)iinventory;
                // CraftBukkit end
        """);
        source.insert("head ContainerDispenser/a(EntityHuman)",
        *///?}
            """
                if (!this.checkReachable) return true; // CraftBukkit
        """);
        source.insert("tail ContainerDispenser", """

            // CraftBukkit start
            @Override
            public CraftInventoryView getBukkitView() {
                if (bukkitEntity != null) {
                    return bukkitEntity;
                }

                CraftInventory inventory = new CraftInventory(this.items);
                bukkitEntity = new CraftInventoryView(this.player.player.getBukkitEntity(), inventory, this);
                return bukkitEntity;
            }
            // CraftBukkit end
        """);
    }
}
