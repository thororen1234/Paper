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
        source.insert("after ContainerPlayer/owner", """
            // CraftBukkit start
            private CraftInventoryView bukkitEntity = null;
            private PlayerInventory player;
            // CraftBukkit end
        """);
        source.insert("before ContainerPlayer/<init>(PlayerInventory, boolean, EntityHuman)/type_cast", """
                // CraftBukkit start
                this.resultInventory = new InventoryCraftResult(); // CraftBukkit - moved to before InventoryCrafting construction
                this.craftInventory = new InventoryCrafting(this, 2, 2, playerinventory.player); // CraftBukkit - pass player
                this.craftInventory.resultInventory = this.resultInventory; // CraftBukkit - let InventoryCrafting know about its result slot
                this.player = playerinventory; // CraftBukkit - save player
                // CraftBukkit end
        """);
        //? if < 1.13.2 {
        /*source.replace("ContainerPlayer/<init>(PlayerInventory, boolean, EntityHuman)/enumitemslot", """
                    final EnumItemSlot enumitemslot1 = ContainerPlayer.h[i];
        """);
        source.replace("head ContainerPlayer/<init>(PlayerInventory, boolean, EntityHuman)/anonymous/isAllowed(ItemStack)", "tail ContainerPlayer/<init>(PlayerInventory, boolean, EntityHuman)/anonymous/isAllowed(ItemStack)", """
                            return enumitemslot1 == EntityInsentient.d(itemstack); // CraftBukkit - decompile error
        """);
        *///?}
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
