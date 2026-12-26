package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ContainerPlayer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.11.2 {
        source.insert("after package", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.inventory.CraftInventoryCrafting;
        import org.bukkit.craftbukkit.inventory.CraftInventoryView;
        // CraftBukkit end
        """);
        //?} else {
        /*source.insert("after use javax", """
        // CraftBukkit start
        import org.bukkit.craftbukkit.inventory.CraftInventoryCrafting;
        import org.bukkit.craftbukkit.inventory.CraftInventoryView;
        // CraftBukkit end
        """);
        *///?}
        source.insert("after ContainerPlayer/owner", """
            // CraftBukkit start
            private CraftInventoryView bukkitEntity = null;
            private PlayerInventory player;
            // CraftBukkit end
        """);
        source.insert("before ContainerPlayer/<init>(PlayerInventory, boolean, EntityHuman)/new SlotResult", """
                // CraftBukkit start
                this.resultInventory = new InventoryCraftResult(); // CraftBukkit - moved to before InventoryCrafting construction
                this.craftInventory = new InventoryCrafting(this, 2, 2, playerinventory.player); // CraftBukkit - pass player
                this.craftInventory.resultInventory = this.resultInventory; // CraftBukkit - let InventoryCrafting know about its result slot
                this.player = playerinventory; // CraftBukkit - save player
                // CraftBukkit end
        """);
        source.replace("ContainerPlayer/<init>(PlayerInventory, boolean, EntityHuman)/enumitemslot", """
                    final EnumItemSlot enumitemslot1 = ContainerPlayer.h[i];
        """);
        //? if >= 1.11.2 {
        source.replace("head ContainerPlayer/<init>(PlayerInventory, boolean, EntityHuman)/anonymous/isAllowed(ItemStack)", "tail ContainerPlayer/<init>(PlayerInventory, boolean, EntityHuman)/anonymous/isAllowed(ItemStack)", """
                            return enumitemslot1 == EntityInsentient.d(itemstack); // CraftBukkit - decompile error
        """);
        //?}
        source.replace("before ContainerPlayer/<init>(PlayerInventory, boolean, EntityHuman)/use IInventory", "tail ContainerPlayer/<init>(PlayerInventory, boolean, EntityHuman)", """
                // this.a((IInventory) this.craftInventory); // CraftBukkit - unneeded since it just sets result slot to empty
        """);
        source.replace("head ContainerPlayer/a(IInventory)", "tail ContainerPlayer/a(IInventory)", """
                // this.resultInventory.setItem(0, CraftingManager.getInstance().craft(this.craftInventory, this.owner.world));
                // CraftBukkit start (Note: the following line would cause an error if called during construction)
                CraftingManager.getInstance().lastCraftView = getBukkitView();
                ItemStack craftResult = CraftingManager.getInstance().craft(this.craftInventory, this.owner.world);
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
