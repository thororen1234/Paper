package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ContainerShulkerBox implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ContainerShulkerBox", """
        // CraftBukkit start
        import org.bukkit.craftbukkit.inventory.CraftInventory;
        import org.bukkit.craftbukkit.inventory.CraftInventoryView;
        // CraftBukkit end

        """);
        source.insert("after ContainerShulkerBox/c", """
            // CraftBukkit start
            private CraftInventoryView bukkitEntity;
            private PlayerInventory player;

            @Override
            public CraftInventoryView getBukkitView() {
                if (bukkitEntity != null) {
                    return bukkitEntity;
                }

                bukkitEntity = new CraftInventoryView(this.player.player.getBukkitEntity(), new CraftInventory(this.c), this);
                return bukkitEntity;
            }
            // CraftBukkit end
        """);
        source.insert("before ContainerShulkerBox/<init>(int, PlayerInventory, IInventory)/call startOpen", """
                this.player = playerinventory; // CraftBukkit - save player
        """);
        source.insert("head ContainerShulkerBox/canUse(EntityHuman)/block", """
                if (!this.checkReachable) return true; // Paper - Add reachable override for ContainerShulkerBox
        """);
    }
}
