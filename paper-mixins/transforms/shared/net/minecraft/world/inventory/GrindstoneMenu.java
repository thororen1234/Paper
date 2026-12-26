package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GrindstoneMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before GrindstoneMenu/MAX_NAME_LENGTH", """
            // CraftBukkit start
            private org.bukkit.craftbukkit.inventory.@org.jspecify.annotations.Nullable CraftInventoryView view = null;
            private final org.bukkit.entity.Player player;

            @Override
            public org.bukkit.craftbukkit.inventory.CraftInventoryView getBukkitView() {
                if (this.view != null) {
                    return this.view;
                }

                org.bukkit.craftbukkit.inventory.CraftInventoryGrindstone inventory = new org.bukkit.craftbukkit.inventory.CraftInventoryGrindstone(this.repairSlots, this.resultSlots);
                this.view = new org.bukkit.craftbukkit.inventory.CraftInventoryView(this.player, inventory, this);
                return this.view;
            }
            // CraftBukkit end
        """);
        source.replace("before GrindstoneMenu/resultSlots", "after GrindstoneMenu/anonymous", """
            private final Container resultSlots; // Paper - Add missing InventoryHolders - move down
            final Container repairSlots; // Paper - Add missing InventoryHolders - move down
        """);
        source.insert("before GrindstoneMenu/<init>(int, Inventory, ContainerLevelAccess)/use access", """
                // Paper start - Add missing InventoryHolders
                this.resultSlots = new ResultContainer(this.createBlockHolder(access)); // Paper - Add missing InventoryHolders
                this.repairSlots = new SimpleContainer(this.createBlockHolder(access), 2) { // Paper - Add missing InventoryHolders
                    @Override
                    public void setChanged() {
                        super.setChanged();
                        GrindstoneMenu.this.slotsChanged(this);
                    }
                    // CraftBukkit start
                    @Override
                    public org.bukkit.Location getLocation() {
                        return access.getLocation();
                    }
                    // CraftBukkit end
                };
                // Paper end - Add missing InventoryHolders
        """);
        source.replace("GrindstoneMenu/<init>(int, Inventory, ContainerLevelAccess)/anonymous/onTake(Player, ItemStack)/call award", """
                                // Paper start - Fire BlockExpEvent on grindstone use
                                org.bukkit.event.block.BlockExpEvent event = new org.bukkit.event.block.BlockExpEvent(org.bukkit.craftbukkit.block.CraftBlock.at(level, pos), this.getExperienceAmount(level));
                                event.callEvent();
                                ExperienceOrb.awardWithDirection(serverLevel, Vec3.atCenterOf(pos), Vec3.ZERO, event.getExpToDrop(), org.bukkit.entity.ExperienceOrb.SpawnReason.GRINDSTONE, player, null);
                                // Paper end - Fire BlockExpEvent on grindstone use
        """);
        source.insert("after GrindstoneMenu/<init>(int, Inventory, ContainerLevelAccess)/call addStandardInventorySlots", """
                this.player = (org.bukkit.entity.Player) inventory.player.getBukkitEntity(); // CraftBukkit
        """);
        source.insert("after GrindstoneMenu/slotsChanged(Container)/call createResult", """
                    org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareResultEvent(this, RESULT_SLOT); // Paper - Add PrepareResultEvent
        """);
        source.replace("GrindstoneMenu/createResult()/call setItem", """
                org.bukkit.craftbukkit.event.CraftEventFactory.callPrepareGrindstoneEvent(this.getBukkitView(), this.computeResult(this.repairSlots.getItem(0), this.repairSlots.getItem(1))); // CraftBukkit
                this.sendAllDataToRemote(); // CraftBukkit - SPIGOT-6686: Always send completed inventory to stay in sync with client
        """);
        source.insert("before GrindstoneMenu/stillValid(Player)/call stillValid", "        if (!this.checkReachable) return true; // CraftBukkit\n");
    }
}
