package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CartographyTableMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before CartographyTableMenu/MAP_SLOT", """
            // CraftBukkit start
            private org.bukkit.craftbukkit.inventory.@org.jspecify.annotations.Nullable CraftInventoryView view = null;
            private final org.bukkit.entity.Player player;

            @Override
            public org.bukkit.craftbukkit.inventory.CraftInventoryView getBukkitView() {
                if (this.view != null) {
                    return this.view;
                }

                org.bukkit.craftbukkit.inventory.CraftInventoryCartography inventory = new org.bukkit.craftbukkit.inventory.CraftInventoryCartography(this.container, this.resultContainer);
                this.view = new org.bukkit.craftbukkit.inventory.CraftInventoryView<>(this.player, inventory, this);
                return this.view;
            }
            // CraftBukkit end
        """);
        source.replace("before CartographyTableMenu/container", "after CartographyTableMenu/resultContainer", """
            public final Container container; // Paper - Add missing InventoryHolders - move down
            private final ResultContainer resultContainer; // Paper - Add missing InventoryHolders - move down
        """);
        source.insert("before CartographyTableMenu/<init>(int, Inventory, ContainerLevelAccess)/use access", """
                // Paper start - Add missing InventoryHolders - move down
                this.container = new SimpleContainer(this.createBlockHolder(access), 2) {
                    @Override
                    public void setChanged() {
                        CartographyTableMenu.this.slotsChanged(this);
                        super.setChanged();
                    }
                    // CraftBukkit start
                    @Override
                    public org.bukkit.Location getLocation() {
                        return access.getLocation();
                    }
                    // CraftBukkit end
                };
                this.resultContainer = new ResultContainer(this.createBlockHolder(access)) {
                    @Override
                    public void setChanged() {
                        // CartographyTableMenu.this.slotsChanged(this); // Paper - Add CartographyItemEvent - do not recompute results if the result slot changes - allows to set the result slot via api
                        super.setChanged();
                    }
                    // CraftBukkit start
                    @Override
                    public org.bukkit.Location getLocation() {
                        return access.getLocation();
                    }
                    // CraftBukkit end
                };
                // Paper end - Add missing InventoryHolders - move down
        """);
        source.insert("after CartographyTableMenu/<init>(int, Inventory, ContainerLevelAccess)/call addStandardInventorySlots", """
                this.player = (org.bukkit.entity.Player) inventory.player.getBukkitEntity(); // CraftBukkit
        """);
        source.insert("before CartographyTableMenu/stillValid(Player)/call stillValid", "        if (!this.checkReachable) return true; // CraftBukkit\n");
        source.insert("tail CartographyTableMenu/slotsChanged(Container)", """
                org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareResultEvent(this, RESULT_SLOT); // Paper - Add PrepareResultEvent
        """);
    }
}
