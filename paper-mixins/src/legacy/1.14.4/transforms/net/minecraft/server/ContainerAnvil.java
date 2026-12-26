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
        source.insert("after ContainerAnvil/<init>(int, PlayerInventory, ContainerAccess)/call super", """
                this.playerInventory = playerinventory; // CraftBukkit
        """);
        source.insert(
            //? if >= 1.15.2 {
            "after ContainerAnvil/<init>(int, PlayerInventory, ContainerAccess)/anonymous/a(EntityHuman, ItemStack)/call e",
            //?} else {
            /*"after ContainerAnvil/<init>(int, PlayerInventory, ContainerAccess)/anonymous/a(EntityHuman, ItemStack)/call a_",
            *///?}
            """
                                // Paper start
                                com.destroystokyo.paper.event.block.AnvilDamagedEvent event = new com.destroystokyo.paper.event.block.AnvilDamagedEvent(getBukkitView(), iblockdata1 != null ? org.bukkit.craftbukkit.block.data.CraftBlockData.fromData(iblockdata1) : null);
                                if (!event.callEvent()) {
                                    return;
                                } else if (event.getDamageState() == com.destroystokyo.paper.event.block.AnvilDamagedEvent.DamageState.BROKEN) {
                                    iblockdata1 = null;
                                } else {
                                    iblockdata1 = ((org.bukkit.craftbukkit.block.data.CraftBlockData) event.getDamageState().getMaterial().createBlockData()).getState().set(BlockAnvil.FACING, iblockdata.get(BlockAnvil.FACING));
                                }
                                // Paper end
        """);
        source.replace("head ContainerAnvil/e()/block [2/32]", "before ContainerAnvil/e()/call set [2/7]", """
                    org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareAnvilEvent(getBukkitView(), ItemStack.a); // CraftBukkit
        """);
        source.replace("head ContainerAnvil/e()/block [6/32]", "before ContainerAnvil/e()/call set [3/7]", """
                                org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareAnvilEvent(getBukkitView(), ItemStack.a); // CraftBukkit
        """);
        source.replace("head ContainerAnvil/e()/block [9/32]", "before ContainerAnvil/e()/call set [4/7]", """
                                org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareAnvilEvent(getBukkitView(), ItemStack.a); // CraftBukkit
        """);
        source.replace("head ContainerAnvil/e()/block [23/32]", "before ContainerAnvil/e()/call set [5/7]", """
                                org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareAnvilEvent(getBukkitView(), ItemStack.a); // CraftBukkit
        """);
        source.replace("before ContainerAnvil/e()/if [21/25]", "tail ContainerAnvil/e()/block [28/32]", """
                    if (b1 == i && b1 > 0 && this.levelCost.get() >= maximumRepairCost) { // CraftBukkit
                        this.levelCost.set(maximumRepairCost - 1); // CraftBukkit
        """);
        source.replace("before ContainerAnvil/e()/if [22/25]", "head ContainerAnvil/e()/block [29/32]", """
                    if (this.levelCost.get() >= maximumRepairCost && !this.player.abilities.canInstantlyBuild) { // CraftBukkit
        """);
        source.replace("before ContainerAnvil/e()/call setItem [5/5]", "before ContainerAnvil/e()/call c", """
                    org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareAnvilEvent(getBukkitView(), itemstack1); // CraftBukkit
        """);
        source.insert("before ContainerAnvil/canUse(EntityHuman)/world", """
                if (!this.checkReachable) return true; // CraftBukkit
        """);
        source.insert("tail ContainerAnvil", """

            // CraftBukkit start
            @Override
            public CraftInventoryView getBukkitView() {
                if (bukkitEntity != null) {
                    return bukkitEntity;
                }

                org.bukkit.craftbukkit.inventory.CraftInventory inventory = new org.bukkit.craftbukkit.inventory.CraftInventoryAnvil(
                        containerAccess.getLocation(), this.repairInventory, this.resultInventory, this);
                bukkitEntity = new CraftInventoryView(this.player.getBukkitEntity(), inventory, this);
                return bukkitEntity;
            }
            // CraftBukkit end
        """);
    }
}
