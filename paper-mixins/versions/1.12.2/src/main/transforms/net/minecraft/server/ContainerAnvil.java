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
        source.insert("after ContainerAnvil/m", """
            // CraftBukkit start
            private int lastLevelCost;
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
        source.replace("head ContainerAnvil/e()/block [6/32]", "before ContainerAnvil/e()/assignment [5/35]", """
                                org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareAnvilEvent(getBukkitView(), ItemStack.a); // CraftBukkit
        """);
        source.replace("head ContainerAnvil/e()/block [9/32]", "after ContainerAnvil/e()/call setItem [3/5]", """
                                org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareAnvilEvent(getBukkitView(), ItemStack.a); // CraftBukkit
        """);
        source.replace("head ContainerAnvil/e()/block [23/32]", "after ContainerAnvil/e()/call setItem [4/5]", """
                                org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareAnvilEvent(getBukkitView(), ItemStack.a); // CraftBukkit
        """);
        source.replace("before ContainerAnvil/e()/call setItem [5/5]", "before ContainerAnvil/e()/call b", """
                    org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareAnvilEvent(getBukkitView(), itemstack1); // CraftBukkit
        """);
        source.insert("head ContainerAnvil/canUse(EntityHuman)", """
                if (!this.checkReachable) return true; // CraftBukkit
        """);
        source.insert("tail ContainerAnvil", """

            // CraftBukkit start
            @Override
            public void b() {
                super.b();

                for (int i = 0; i < this.listeners.size(); ++i) {
                    ICrafting icrafting = (ICrafting) this.listeners.get(i);

                    //if (this.lastLevelCost != this.levelCost) { // Paper - this was the wrong solution to this, fixing it correctly in CraftPlayer
                        icrafting.setContainerData(this, 0, this.levelCost);
                    //} // Paper
                }

                this.lastLevelCost = this.levelCost;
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
