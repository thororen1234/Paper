package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DropperBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before DropperBlock/dispenseFrom(ServerLevel, BlockState, BlockPos)/call levelEvent", """
                        if (org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockFailedDispenseEvent(level, pos)) // Paper - Add BlockFailedDispenseEvent
        """);
        source.insert("before DropperBlock/dispenseFrom(ServerLevel, BlockState, BlockPos)/call dispense", """
                                if (!org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockPreDispenseEvent(level, pos, itemStack, slot)) return; // Paper - Add BlockPreDispenseEvent
        """);
        source.replace("before DropperBlock/dispenseFrom(ServerLevel, BlockState, BlockPos)/call addItem", "after DropperBlock/dispenseFrom(ServerLevel, BlockState, BlockPos)/call isEmpty [2/2]", """
                                // CraftBukkit start - Fire event when pushing items into other inventories
                                org.bukkit.inventory.ItemStack oitemstack = org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(itemStack.copyWithCount(1));

                                org.bukkit.inventory.Inventory destinationInventory;
                                // Have to special case large chests as they work oddly
                                if (into instanceof net.minecraft.world.CompoundContainer compoundContainer) {
                                    destinationInventory = new org.bukkit.craftbukkit.inventory.CraftInventoryDoubleChest(compoundContainer);
                                } else {
                                    destinationInventory = into.getOwner().getInventory();
                                }

                                org.bukkit.event.inventory.InventoryMoveItemEvent event = new org.bukkit.event.inventory.InventoryMoveItemEvent(blockEntity.getOwner().getInventory(), oitemstack, destinationInventory, true);
                                if (!event.callEvent()) {
                                    return;
                                }
                                remaining = HopperBlockEntity.addItem(blockEntity, into, org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem()), direction.getOpposite());
                                if (event.getItem().equals(oitemstack) && remaining.isEmpty()) {
                                    // CraftBukkit end
        """);
    }
}
