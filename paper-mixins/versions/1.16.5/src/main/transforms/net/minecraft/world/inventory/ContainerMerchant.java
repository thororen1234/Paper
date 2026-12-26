package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ContainerMerchant implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ContainerMerchant", """
        import org.bukkit.craftbukkit.inventory.CraftInventoryView; // CraftBukkit

        """);
        source.insert("after ContainerMerchant/inventoryMerchant", """

            // CraftBukkit start
            private CraftInventoryView bukkitEntity = null;
            private PlayerInventory player;

            @Override
            public CraftInventoryView getBukkitView() {
                if (bukkitEntity == null) {
                    bukkitEntity = new CraftInventoryView(this.player.player.getBukkitEntity(), new org.bukkit.craftbukkit.inventory.CraftInventoryMerchant(merchant, inventoryMerchant), this);
                }
                return bukkitEntity;
            }
            // CraftBukkit end
        """);
        source.insert("after ContainerMerchant/<init>(int, PlayerInventory, IMerchant)/type_cast", """
                this.player = playerinventory; // CraftBukkit - save player
        """);
        source.replace("head ContainerMerchant/k()", "before ContainerMerchant/k()/entity", """
                if (!this.merchant.getWorld().isClientSide && this.merchant instanceof Entity) { // CraftBukkit - SPIGOT-5035
        """);
    }
}
