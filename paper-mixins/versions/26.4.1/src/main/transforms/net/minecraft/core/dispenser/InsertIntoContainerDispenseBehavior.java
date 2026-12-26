package io.papermc.paper.transforms.net.minecraft.core.dispenser;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class InsertIntoContainerDispenseBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before InsertIntoContainerDispenseBehavior/execute(BlockSource, ItemStack)/call addItem", "after InsertIntoContainerDispenseBehavior/execute(BlockSource, ItemStack)/call isEmpty", """
                    // CraftBukkit start - Fire event when pushing items into other inventories
                    org.bukkit.inventory.ItemStack originalItemStack = org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(dispensed.copyWithCount(1));

                    final org.bukkit.inventory.Inventory destinationInventory = HopperBlockEntity.getInventory(into); // don't create snapshots

                    final org.bukkit.event.inventory.InventoryMoveItemEvent event = new org.bukkit.event.inventory.InventoryMoveItemEvent(HopperBlockEntity.getInventory(source.blockEntity()), originalItemStack, destinationInventory, true);
                    if (!event.callEvent()) {
                        return DispenseResult.stoppingFailure();
                    }
                    ItemStack remaining = HopperBlockEntity.addItem(source.blockEntity(), into, org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem()), direction.getOpposite());
                    if (event.getItem().equals(originalItemStack) && remaining.isEmpty()) {
                        // CraftBukkit end
        """);
    }
}
