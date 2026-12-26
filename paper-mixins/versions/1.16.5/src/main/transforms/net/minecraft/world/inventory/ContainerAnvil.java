package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ContainerAnvil implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ContainerAnvil", """
        // CraftBukkit start
        import org.bukkit.craftbukkit.inventory.CraftInventoryView;
        // CraftBukkit end

        """);
        source.insert("after ContainerAnvil/levelCost", """
            // CraftBukkit start
            public int maximumRepairCost = 40;
            private CraftInventoryView bukkitEntity;
            // CraftBukkit end
        """);
        source.replace("after ContainerAnvil/a(EntityHuman, ItemStack)/call c", "before ContainerAnvil/a(EntityHuman, ItemStack)/equal_to", """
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
                    org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareAnvilEvent(getBukkitView(), ItemStack.b); // CraftBukkit
        """);
        source.replace("head ContainerAnvil/e()/block [6/32]", "before ContainerAnvil/e()/call set [3/7]", """
                                org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareAnvilEvent(getBukkitView(), ItemStack.b); // CraftBukkit
        """);
        source.replace("head ContainerAnvil/e()/block [9/32]", "before ContainerAnvil/e()/call set [4/7]", """
                                org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareAnvilEvent(getBukkitView(), ItemStack.b); // CraftBukkit
        """);
        source.replace("head ContainerAnvil/e()/block [23/32]", "before ContainerAnvil/e()/call set [5/7]", """
                                org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareAnvilEvent(getBukkitView(), ItemStack.b); // CraftBukkit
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
        source.insert("tail ContainerAnvil/a(String)", """
                org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareResultEvent(this, 2); // Paper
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
