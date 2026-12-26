package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ContainerFurnace implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.inventory.CraftInventoryFurnace;
        import org.bukkit.craftbukkit.inventory.CraftInventoryView;
        // CraftBukkit end
        """);
        source.insert("before ContainerFurnace/<init>(PlayerInventory, IInventory)", """
            // CraftBukkit start
            private CraftInventoryView bukkitEntity = null;
            private PlayerInventory player;

            @Override
            public CraftInventoryView getBukkitView() {
                if (bukkitEntity != null) {
                    return bukkitEntity;
                }

                CraftInventoryFurnace inventory = new CraftInventoryFurnace((TileEntityFurnace) this.furnace);
                bukkitEntity = new CraftInventoryView(this.player.player.getBukkitEntity(), inventory, this);
                return bukkitEntity;
            }
            // CraftBukkit end

        """);
        source.insert("after ContainerFurnace/<init>(PlayerInventory, IInventory)/new SlotFurnaceResult", """
                this.player = playerinventory; // CraftBukkit - save player
        """);
        source.insert("head ContainerFurnace/canUse(EntityHuman)", """
                if (!this.checkReachable) return true; // CraftBukkit
        """);
    }
}
