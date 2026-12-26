package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockDropper implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access state", """

        // CraftBukkit start
        import net.minecraft.world.InventoryLargeChest;
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.event.inventory.InventoryMoveItemEvent;
        // CraftBukkit end
        """);
        source.insert("after BlockDropper/dispense(WorldServer, BlockPosition)/less_than", """
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockFailedDispenseEvent(worldserver, blockposition)) // Paper - BlockFailedDispenseEvent is called here
        """);
        source.replace("before BlockDropper/dispense(WorldServer, BlockPosition)/call addItem", "head BlockDropper/dispense(WorldServer, BlockPosition)/block [7/8]", """
                            // CraftBukkit start - Fire event when pushing items into other inventories
                            CraftItemStack oitemstack = CraftItemStack.asCraftMirror(itemstack.cloneItemStack().cloneAndSubtract(1));

                            org.bukkit.inventory.Inventory destinationInventory;
                            // Have to special case large chests as they work oddly
                            if (iinventory instanceof InventoryLargeChest) {
                                destinationInventory = new org.bukkit.craftbukkit.inventory.CraftInventoryDoubleChest((InventoryLargeChest) iinventory);
                            } else {
                                destinationInventory = iinventory.getOwner().getInventory();
                            }

                            InventoryMoveItemEvent event = new InventoryMoveItemEvent(tileentitydispenser.getOwner().getInventory(), oitemstack.clone(), destinationInventory, true);
                            worldserver.getServer().getPluginManager().callEvent(event);
                            if (event.isCancelled()) {
                                return;
                            }
                            itemstack1 = TileEntityHopper.addItem(tileentitydispenser, iinventory, CraftItemStack.asNMSCopy(event.getItem()), enumdirection.opposite());
                            if (event.getItem().equals(oitemstack) && itemstack1.isEmpty()) {
                                // CraftBukkit end
        """);
    }
}
