package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ContainerSmithing implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ContainerSmithing", """
        import org.bukkit.craftbukkit.inventory.CraftInventoryView; // CraftBukkit

        """);
        source.insert("after ContainerSmithing/i", """
            // CraftBukkit start
            private CraftInventoryView bukkitEntity;
            // CraftBukkit end
        """);
        source.replace("after ContainerSmithing/e()/call isEmpty", "tail ContainerSmithing/e()/block [2/3]", """
                    org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareSmithingEvent(getBukkitView(), ItemStack.b); // CraftBukkit
        """);
        source.replace("after ContainerSmithing/e()/use IRecipe", "after ContainerSmithing/e()/use itemstack", """
                    // CraftBukkit start
                    org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareSmithingEvent(getBukkitView(), itemstack);
                    // CraftBukkit end
        """);
        source.insert("tail ContainerSmithing/e()", """
                org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareResultEvent(this, 2); // Paper
        """);
        source.insert("tail ContainerSmithing", """

            // CraftBukkit start
            @Override
            public CraftInventoryView getBukkitView() {
                if (bukkitEntity != null) {
                    return bukkitEntity;
                }

                org.bukkit.craftbukkit.inventory.CraftInventory inventory = new org.bukkit.craftbukkit.inventory.CraftInventorySmithing(
                        containerAccess.getLocation(), this.repairInventory, this.resultInventory);
                bukkitEntity = new CraftInventoryView(this.player.getBukkitEntity(), inventory, this);
                return bukkitEntity;
            }
            // CraftBukkit end
        """);
    }
}
