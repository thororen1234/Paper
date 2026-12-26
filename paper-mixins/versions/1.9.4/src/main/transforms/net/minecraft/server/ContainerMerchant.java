package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ContainerMerchant implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """
        import org.bukkit.craftbukkit.inventory.CraftInventoryView; // CraftBukkit
        """);
        source.insert("after ContainerMerchant/g", """

            // CraftBukkit start
            private CraftInventoryView bukkitEntity = null;
            private PlayerInventory player;

            @Override
            public CraftInventoryView getBukkitView() {
                if (bukkitEntity == null) {
                    bukkitEntity = new CraftInventoryView(this.player.player.getBukkitEntity(), new org.bukkit.craftbukkit.inventory.CraftInventoryMerchant((InventoryMerchant) f), this);
                }
                return bukkitEntity;
            }
            // CraftBukkit end
        """);
        source.insert("after ContainerMerchant/<init>(PlayerInventory, IMerchant, World)/type_cast", """
                this.player = playerinventory; // CraftBukkit - save player
        """);
    }
}
