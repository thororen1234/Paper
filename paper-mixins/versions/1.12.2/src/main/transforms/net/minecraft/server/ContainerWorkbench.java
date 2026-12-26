package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ContainerWorkbench implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.inventory.CraftInventoryCrafting;
        import org.bukkit.craftbukkit.inventory.CraftInventoryView;
        // CraftBukkit end
        """);
        source.replace("before ContainerWorkbench/int_literal", "before ContainerWorkbench/g", """
            public InventoryCrafting craftInventory; // CraftBukkit - move initialization into constructor
            public InventoryCraftResult resultInventory; // CraftBukkit - move initialization into constructor
        """);
        source.insert("after ContainerWorkbench/i", """
            // CraftBukkit start
            private CraftInventoryView bukkitEntity = null;
            private PlayerInventory player;
            // CraftBukkit end
        """);
        source.insert("head ContainerWorkbench/<init>(PlayerInventory, World, BlockPosition)", """
                // CraftBukkit start - Switched order of IInventory construction and stored player
                this.resultInventory = new InventoryCraftResult();
                this.craftInventory = new InventoryCrafting(this, 3, 3, playerinventory.player); // CraftBukkit - pass player
                this.craftInventory.resultInventory = this.resultInventory;
                this.player = playerinventory;
                // CraftBukkit end
        """);
        source.insert("head ContainerWorkbench/canUse(EntityHuman)", """
                if (!this.checkReachable) return true; // CraftBukkit
        """);
        source.insert("tail ContainerWorkbench", """

            // CraftBukkit start
            @Override
            public CraftInventoryView getBukkitView() {
                if (bukkitEntity != null) {
                    return bukkitEntity;
                }

                CraftInventoryCrafting inventory = new CraftInventoryCrafting(this.craftInventory, this.resultInventory);
                bukkitEntity = new CraftInventoryView(this.player.player.getBukkitEntity(), inventory, this);
                return bukkitEntity;
            }
            // CraftBukkit end
        """);
    }
}
