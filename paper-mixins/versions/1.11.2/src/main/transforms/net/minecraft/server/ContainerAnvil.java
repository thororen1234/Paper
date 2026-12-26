package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ContainerAnvil implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Logger", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.inventory.CraftInventoryView;
        // CraftBukkit end
        """);
        source.replace("after ContainerAnvil/k", "after ContainerAnvil/l", """
            public String l; // PAIL: private -> public
        """);
        source.insert("after ContainerAnvil/m", """
            // CraftBukkit start
            private CraftInventoryView bukkitEntity;
            private PlayerInventory player;
            // CraftBukkit end
        """);
        source.insert("head ContainerAnvil/<init>(PlayerInventory, World, BlockPosition, EntityHuman)", """
                this.player = playerinventory; // CraftBukkit
        """);
        source.replace("head ContainerAnvil/e()/block [2/32]", "after ContainerAnvil/e()/int_literal [6/43]", """
                    org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareAnvilEvent(getBukkitView(), ItemStack.a); // CraftBukkit
        """);
        source.replace("head ContainerAnvil/e()/block [7/32]", "before ContainerAnvil/e()/assignment [5/34]", """
                                org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareAnvilEvent(getBukkitView(), ItemStack.a); // CraftBukkit
        """);
        source.replace("head ContainerAnvil/e()/block [10/32]", "after ContainerAnvil/e()/call setItem [3/5]", """
                                org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareAnvilEvent(getBukkitView(), ItemStack.a); // CraftBukkit
        """);
        source.replace("head ContainerAnvil/e()/block [23/32]", "after ContainerAnvil/e()/call setItem [4/5]", """
                                org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareAnvilEvent(getBukkitView(), ItemStack.a); // CraftBukkit
        """);
        source.replace("before ContainerAnvil/e()/call setItem [5/5]", "before ContainerAnvil/e()/call b", """
                    org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareAnvilEvent(getBukkitView(), itemstack1); // CraftBukkit
        """);
        source.insert("head ContainerAnvil/a(EntityHuman)", """
                if (!this.checkReachable) return true; // CraftBukkit
        """);
        source.insert("tail ContainerAnvil", """

            // CraftBukkit start
            @Override
            public void b() {
                super.b();

                for (int i = 0; i < this.listeners.size(); ++i) {
                    ICrafting icrafting = (ICrafting) this.listeners.get(i);

                    icrafting.setContainerData(this, 0, this.a);
                }
            }

            @Override
            public CraftInventoryView getBukkitView() {
                if (bukkitEntity != null) {
                    return bukkitEntity;
                }

                org.bukkit.craftbukkit.inventory.CraftInventory inventory = new org.bukkit.craftbukkit.inventory.CraftInventoryAnvil(
                        new org.bukkit.Location(i.getWorld(), j.getX(), j.getY(), j.getZ()), this.h, this.g, this);
                bukkitEntity = new CraftInventoryView(this.player.player.getBukkitEntity(), inventory, this);
                return bukkitEntity;
            }
            // CraftBukkit end
        """);
    }
}
