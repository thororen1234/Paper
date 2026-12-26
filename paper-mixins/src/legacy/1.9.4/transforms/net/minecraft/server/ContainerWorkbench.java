package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ContainerWorkbench implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """
        // CraftBukkit start
        import org.bukkit.craftbukkit.inventory.CraftInventoryCrafting;
        import org.bukkit.craftbukkit.inventory.CraftInventoryView;
        // CraftBukkit end
        """);
        source.replace("before ContainerWorkbench/int_literal", "before ContainerWorkbench/g", """
            public InventoryCrafting craftInventory; // CraftBukkit - move initialization into constructor
            public IInventory resultInventory; // CraftBukkit - move initialization into constructor
        """);
        source.insert("after ContainerWorkbench/h", """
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
        source.replace("head ContainerWorkbench/a(IInventory)", "tail ContainerWorkbench/a(IInventory)", """
                // this.resultInventory.setItem(0, CraftingManager.getInstance().craft(this.craftInventory, this.g));
                // CraftBukkit start
                CraftingManager.getInstance().lastCraftView = getBukkitView();
                ItemStack craftResult = CraftingManager.getInstance().craft(this.craftInventory, this.g);
                this.resultInventory.setItem(0, craftResult);
                if (super.listeners.size() < 1) {
                    return;
                }
                // See CraftBukkit PR #39
                if (craftResult != null && craftResult.getItem() == Items.FILLED_MAP) {
                    return;
                }
                EntityPlayer player = (EntityPlayer) super.listeners.get(0); // TODO: Is this _always_ correct? Seems like it.
                player.playerConnection.sendPacket(new PacketPlayOutSetSlot(player.activeContainer.windowId, 0, craftResult));
                // CraftBukkit end
        """);
        source.insert("head ContainerWorkbench/a(EntityHuman)", """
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
