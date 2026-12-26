package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ContainerShulkerBox implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.inventory.CraftInventory;
        import org.bukkit.craftbukkit.inventory.CraftInventoryView;
        // CraftBukkit end
        """);
        source.insert("after ContainerShulkerBox/a", """
            // CraftBukkit start
            private CraftInventoryView bukkitEntity;
            private PlayerInventory player;

            @Override
            public CraftInventoryView getBukkitView() {
                if (bukkitEntity != null) {
                    return bukkitEntity;
                }

                bukkitEntity = new CraftInventoryView(this.player.player.getBukkitEntity(), new CraftInventory(this.a), this);
                return bukkitEntity;
            }
            // CraftBukkit end
        """);
        source.insert("before ContainerShulkerBox/<init>(PlayerInventory, IInventory, EntityHuman)/call startOpen", """
                this.player = playerinventory; // CraftBukkit - save player
        """);
    }
}
