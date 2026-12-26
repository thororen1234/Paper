package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockDropper implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.9.4 {
        source.insert("after use javax", """
        // CraftBukkit start
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.event.inventory.InventoryMoveItemEvent;
        // CraftBukkit end
        """);
        //?} else {
        /*source.insert("after package", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.event.inventory.InventoryMoveItemEvent;
        // CraftBukkit end
        """);
        *///?}
        source.replace("before BlockDropper/dispense(World, BlockPosition)/call addItem", "head BlockDropper/dispense(World, BlockPosition)/block [9/11]", """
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
                                world.getServer().getPluginManager().callEvent(event);
                                if (event.isCancelled()) {
                                    return;
                                }
                                itemstack1 = TileEntityHopper.addItem(iinventory, CraftItemStack.asNMSCopy(event.getItem()), enumdirection.opposite());
                                if (event.getItem().equals(oitemstack) && itemstack1 == null) {
                                    // CraftBukkit end
        """);
    }
}
