package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DropperBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access Container", """
        import net.minecraft.world.CompoundContainer;
        """);
        source.replace("DropperBlock/DISPENSE_BEHAVIOUR", """
            private static final DispenseItemBehavior DISPENSE_BEHAVIOUR = new DefaultDispenseItemBehavior(true); // CraftBukkit
        """);
        source.insert("before DropperBlock/dispenseFrom(ServerLevel, BlockState, BlockPos)/call levelEvent", """
                        if (org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockFailedDispenseEvent(level, pos)) // Paper - Add BlockFailedDispenseEvent
        """);
        source.insert("before DropperBlock/dispenseFrom(ServerLevel, BlockState, BlockPos)/call dispense", """
                                if (!org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockPreDispenseEvent(level, pos, item, randomSlot)) return; // Paper - Add BlockPreDispenseEvent
        """);
        source.replace("before DropperBlock/dispenseFrom(ServerLevel, BlockState, BlockPos)/call addItem", "after DropperBlock/dispenseFrom(ServerLevel, BlockState, BlockPos)/call isEmpty [2/2]", """
                                // CraftBukkit start - Fire event when pushing items into other inventories
                                org.bukkit.craftbukkit.inventory.CraftItemStack oitemstack = org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(item.copyWithCount(1));

                                org.bukkit.inventory.Inventory destinationInventory;
                                // Have to special case large chests as they work oddly
                                if (containerAt instanceof CompoundContainer) {
                                    destinationInventory = new org.bukkit.craftbukkit.inventory.CraftInventoryDoubleChest((CompoundContainer) containerAt);
                                } else {
                                    destinationInventory = containerAt.getOwner().getInventory();
                                }

                                org.bukkit.event.inventory.InventoryMoveItemEvent event = new org.bukkit.event.inventory.InventoryMoveItemEvent(dispenserBlockEntity.getOwner().getInventory(), oitemstack, destinationInventory, true);
                                level.getCraftServer().getPluginManager().callEvent(event);
                                if (event.isCancelled()) {
                                    return;
                                }
                                itemStack = HopperBlockEntity.addItem(dispenserBlockEntity, containerAt, org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem()), direction.getOpposite());
                                if (event.getItem().equals(oitemstack) && itemStack.isEmpty()) {
                                    // CraftBukkit end

        """);
    }
}
