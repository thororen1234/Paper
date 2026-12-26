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
        source.insert("after ContainerAnvil/player", """
            // CraftBukkit start
            public int maximumRepairCost = 40;
            private int lastLevelCost;
            private CraftInventoryView bukkitEntity;
            private PlayerInventory playerInventory;
            // CraftBukkit end
        """);
        source.insert("head ContainerAnvil/<init>(PlayerInventory, World, BlockPosition, EntityHuman)", """
                this.playerInventory = playerinventory; // CraftBukkit
        """);
        source.insert("after ContainerAnvil/<init>(PlayerInventory, World, BlockPosition, EntityHuman)/anonymous/a(EntityHuman, ItemStack)/call a_", """
                                // Paper start
                                com.destroystokyo.paper.event.block.AnvilDamagedEvent event = new com.destroystokyo.paper.event.block.AnvilDamagedEvent(getBukkitView(), iblockdata1 != null ? org.bukkit.craftbukkit.block.data.CraftBlockData.fromData(iblockdata1) : null);
                                if (!event.callEvent()) {
                                    return itemstack;
                                } else if (event.getDamageState() == com.destroystokyo.paper.event.block.AnvilDamagedEvent.DamageState.BROKEN) {
                                    iblockdata1 = null;
                                } else {
                                    iblockdata1 = ((org.bukkit.craftbukkit.block.data.CraftBlockData) event.getDamageState().getMaterial().createBlockData()).getState().set(BlockAnvil.FACING, iblockdata.get(BlockAnvil.FACING));
                                }
                                // Paper end
        """);
        source.replace("head ContainerAnvil/d()/block [2/32]", "after ContainerAnvil/d()/int_literal [6/43]", """
                    org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareAnvilEvent(getBukkitView(), ItemStack.a); // CraftBukkit
        """);
        source.replace("head ContainerAnvil/d()/block [6/32]", "before ContainerAnvil/d()/assignment [5/35]", """
                                org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareAnvilEvent(getBukkitView(), ItemStack.a); // CraftBukkit
        """);
        source.replace("head ContainerAnvil/d()/block [9/32]", "after ContainerAnvil/d()/call setItem [3/5]", """
                                org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareAnvilEvent(getBukkitView(), ItemStack.a); // CraftBukkit
        """);
        source.replace("head ContainerAnvil/d()/block [23/32]", "after ContainerAnvil/d()/call setItem [4/5]", """
                                org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareAnvilEvent(getBukkitView(), ItemStack.a); // CraftBukkit
        """);
        source.replace("before ContainerAnvil/d()/if [21/25]", "tail ContainerAnvil/d()/block [28/32]", """
                    if (b1 == i && b1 > 0 && this.levelCost >= maximumRepairCost) { // CraftBukkit
                        this.levelCost = maximumRepairCost - 1; // CraftBukkit
        """);
        source.replace("before ContainerAnvil/d()/if [22/25]", "head ContainerAnvil/d()/block [29/32]", """
                    if (this.levelCost >= maximumRepairCost && !this.player.abilities.canInstantlyBuild) { // CraftBukkit
        """);
        source.replace("before ContainerAnvil/d()/call setItem [5/5]", "before ContainerAnvil/d()/call b [2/2]", """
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
                        new org.bukkit.Location(world.getWorld(), position.getX(), position.getY(), position.getZ()), this.repairInventory, this.resultInventory, this);
                bukkitEntity = new CraftInventoryView(this.player.getBukkitEntity(), inventory, this);
                return bukkitEntity;
            }
            // CraftBukkit end
        """);
    }
}
