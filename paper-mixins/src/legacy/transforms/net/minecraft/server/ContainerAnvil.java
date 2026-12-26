package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ContainerAnvil implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Logger", """

         // CraftBukkit start
        import org.bukkit.craftbukkit.inventory.CraftInventoryView;
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.event.inventory.PrepareAnvilEvent;
        // CraftBukkit end
        """);
        source.insert("after ContainerAnvil/m", """
            // CraftBukkit start
            private CraftInventoryView bukkitEntity = null;
            private PlayerInventory player;
            // CraftBukkit end
        """);
        source.insert("head ContainerAnvil/<init>(PlayerInventory, World, BlockPosition, EntityHuman)", """
                this.player = playerinventory; // CraftBukkit
        """);
        source.replace("head ContainerAnvil/e()/block [2/29]", "after ContainerAnvil/e()/type_cast [1/7]", """
                    org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareAnvilEvent(getBukkitView(), null); // CraftBukkit
        """);
        source.replace("head ContainerAnvil/e()/block [6/29]", "after ContainerAnvil/e()/type_cast [2/7]", """
                                org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareAnvilEvent(getBukkitView(), null); // CraftBukkit
        """);
        source.replace("head ContainerAnvil/e()/block [9/29]", "after ContainerAnvil/e()/type_cast [3/7]", """
                                org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareAnvilEvent(getBukkitView(), null); // CraftBukkit
        """);
        source.replace("before ContainerAnvil/e()/call setItem [4/4]", "before ContainerAnvil/e()/call b", """
                    org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareAnvilEvent(getBukkitView(), itemstack1); // CraftBukkit
        """);
        source.insert("head ContainerAnvil/a(EntityHuman)", """
                if (!this.checkReachable) return true; // CraftBukkit
        """);
        source.insert("before ContainerAnvil/SyntheticClass_1", """
            // CraftBukkit start
            @Override
            public CraftInventoryView getBukkitView() {
                if (bukkitEntity != null) {
                    return bukkitEntity;
                }

                org.bukkit.craftbukkit.inventory.CraftInventory inventory = new org.bukkit.craftbukkit.inventory.CraftInventoryAnvil(
                        new org.bukkit.Location(i.getWorld(), j.getX(), j.getY(), j.getZ()), this.h, this.g);
                bukkitEntity = new CraftInventoryView(this.player.player.getBukkitEntity(), inventory, this);
                return bukkitEntity;
            }
            // CraftBukkit end

        """);
    }
}
