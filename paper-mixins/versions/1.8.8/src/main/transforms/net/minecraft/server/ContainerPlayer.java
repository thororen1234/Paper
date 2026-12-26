package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ContainerPlayer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.inventory.CraftInventoryCrafting;
        import org.bukkit.craftbukkit.inventory.CraftInventoryView;
        // CraftBukkit end
        """);
        source.insert("after ContainerPlayer/h", """
            // CraftBukkit start
            private CraftInventoryView bukkitEntity = null;
            private PlayerInventory player;
            // CraftBukkit end
        """);
        source.insert("before ContainerPlayer/<init>(PlayerInventory, boolean, EntityHuman)/new SlotResult", """
                this.resultInventory = new InventoryCraftResult(); // CraftBukkit - moved to before InventoryCrafting construction
                this.craftInventory = new InventoryCrafting(this, 2, 2, playerinventory.player); // CraftBukkit - pass player
                this.craftInventory.resultInventory = this.resultInventory; // CraftBukkit - let InventoryCrafting know about its result slot
                this.player = playerinventory; // CraftBukkit - save player
        """);
        source.replace("ContainerPlayer/<init>(PlayerInventory, boolean, EntityHuman)/i", """
                // CraftBukkit - fixed multiple decompiler errors below, good luck
        """);
        source.replace("before ContainerPlayer/<init>(PlayerInventory, boolean, EntityHuman)/block [2/7]", "head ContainerPlayer/<init>(PlayerInventory, boolean, EntityHuman)/block [2/7]", """
                for (int i = 0; i < 2; ++i) {
        """);
        source.replace("before ContainerPlayer/<init>(PlayerInventory, boolean, EntityHuman)/block [4/7]", "after ContainerPlayer/<init>(PlayerInventory, boolean, EntityHuman)/minus", """
                for (int ii = 0; ii < 4; ++ii) {
                    final int i = ii;
                    this.a(new Slot(playerinventory, playerinventory.getSize() - 1 - ii, 8, 8 + ii * 18) {
        """);
        source.replace("before ContainerPlayer/<init>(PlayerInventory, boolean, EntityHuman)/block [5/7]", "head ContainerPlayer/<init>(PlayerInventory, boolean, EntityHuman)/block [5/7]", """
                for (int i = 0; i < 3; ++i) {
        """);
        source.replace("before ContainerPlayer/<init>(PlayerInventory, boolean, EntityHuman)/block [7/7]", "head ContainerPlayer/<init>(PlayerInventory, boolean, EntityHuman)/block [7/7]", """
                for (int i = 0; i < 9; ++i) {
        """);
        source.replace("before ContainerPlayer/<init>(PlayerInventory, boolean, EntityHuman)/use IInventory", "tail ContainerPlayer/<init>(PlayerInventory, boolean, EntityHuman)", """
                // this.a((IInventory) this.craftInventory); // CraftBukkit - unneeded since it just sets result slot to empty
        """);
        source.replace("head ContainerPlayer/a(IInventory)", "tail ContainerPlayer/a(IInventory)", """
                // this.resultInventory.setItem(0, CraftingManager.getInstance().craft(this.craftInventory, this.h.world));
                // CraftBukkit start (Note: the following line would cause an error if called during construction)
                CraftingManager.getInstance().lastCraftView = getBukkitView();
                ItemStack craftResult = CraftingManager.getInstance().craft(this.craftInventory, this.h.world);
                this.resultInventory.setItem(0, craftResult);
                if (super.listeners.size() < 1) {
                    return;
                }

                EntityPlayer player = (EntityPlayer) super.listeners.get(0); // TODO: Is this _always_ correct? Seems like it.
                player.playerConnection.sendPacket(new PacketPlayOutSetSlot(player.activeContainer.windowId, 0, craftResult));
                // CraftBukkit end
        """);
        source.insert("tail ContainerPlayer", """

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
