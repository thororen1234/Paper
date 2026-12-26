package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ContainerWorkbench implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ContainerWorkbench", """
        // CraftBukkit start
        import org.bukkit.craftbukkit.inventory.CraftInventoryCrafting;
        import org.bukkit.craftbukkit.inventory.CraftInventoryView;
        // CraftBukkit end

        """);
        source.insert("after ContainerWorkbench/f", """
            // CraftBukkit start
            private CraftInventoryView bukkitEntity = null;
            private PlayerInventory player;
            // CraftBukkit end
        """);
        source.replace("after ContainerWorkbench/<init>(int, PlayerInventory, ContainerAccess)/call super", "after ContainerWorkbench/<init>(int, PlayerInventory, ContainerAccess)/new InventoryCrafting", """
                // CraftBukkit start - Switched order of IInventory construction and stored player
        """);
        source.insert("after ContainerWorkbench/<init>(int, PlayerInventory, ContainerAccess)/new InventoryCraftResult", """
                this.craftInventory = new InventoryCrafting(this, 3, 3, playerinventory.player); // CraftBukkit - pass player
                this.craftInventory.resultInventory = this.resultInventory;
                this.player = playerinventory;
                // CraftBukkit end
        """);
        source.replace("before ContainerWorkbench/a(int, World, EntityHuman, InventoryCrafting, InventoryCraftResult)", "head ContainerWorkbench/a(int, World, EntityHuman, InventoryCrafting, InventoryCraftResult)", """
            protected static void a(int i, World world, EntityHuman entityhuman, InventoryCrafting inventorycrafting, InventoryCraftResult inventorycraftresult, Container container) { // CraftBukkit
        """);
        source.insert("after ContainerWorkbench/a(int, World, EntityHuman, InventoryCrafting, InventoryCraftResult)/if [2/3]", """
                    itemstack = org.bukkit.craftbukkit.event.CraftEventFactory.callPreCraftEvent(inventorycrafting, inventorycraftresult, itemstack, container.getBukkitView(), false); // CraftBukkit
        """);
        source.replace("after ContainerWorkbench/a(IInventory)/world", "after ContainerWorkbench/a(IInventory)/use a", """
                    a(this.windowId, world, this.f, this.craftInventory, this.resultInventory, this); // CraftBukkit
        """);
        source.insert("head ContainerWorkbench/canUse(EntityHuman)/block", """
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
