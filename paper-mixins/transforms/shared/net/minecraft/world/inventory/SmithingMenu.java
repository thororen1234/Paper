package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SmithingMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after SmithingMenu/call standalone", """
            // CraftBukkit start
            private org.bukkit.craftbukkit.inventory.CraftInventoryView bukkitEntity;
            // CraftBukkit end
        """);
        source.insert("after SmithingMenu/slotsChanged(Container)/call set", """
                    org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareResultEvent(this, RESULT_SLOT); // Paper - Add PrepareResultEvent
        """);
        source.replace("SmithingMenu/createResult()/use result", """
                    // CraftBukkit start
                    org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareSmithingEvent(this.getBukkitView(), result);
                    // CraftBukkit end
        """);
        source.insert("after SmithingMenu/hasRecipeError()", """

            // CraftBukkit start
            @Override
            public org.bukkit.craftbukkit.inventory.CraftInventoryView getBukkitView() {
                if (this.bukkitEntity != null) {
                    return this.bukkitEntity;
                }

                org.bukkit.craftbukkit.inventory.CraftInventory inventory = new org.bukkit.craftbukkit.inventory.CraftInventorySmithing(
                        this.access.getLocation(), this.inputSlots, this.resultSlots);
                this.bukkitEntity = new org.bukkit.craftbukkit.inventory.CraftInventoryView(this.player.getBukkitEntity(), inventory, this);
                return this.bukkitEntity;
            }
            // CraftBukkit end
        """);
    }
}
