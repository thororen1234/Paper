package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockDropper implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.event.inventory.InventoryMoveItemEvent;
        // CraftBukkit end
        """);
        source.replace("before BlockDropper/dispense(World, BlockPosition)/call addItem",
            //? if >= 1.13.2 {
            "head BlockDropper/dispense(World, BlockPosition)/block [7/8]",
            //?} else {
            /*"head BlockDropper/dispense(World, BlockPosition)/block [8/9]",
            *///?}
            """
                            // CraftBukkit start - Fire event when pushing items into other inventories
                            CraftItemStack oitemstack = CraftItemStack.asCraftMirror(itemstack.cloneItemStack().cloneAndSubtract(1));

                            org.bukkit.inventory.Inventory destinationInventory = TileEntityHopper.getInventory(iinventory);

                            InventoryMoveItemEvent event = new InventoryMoveItemEvent(TileEntityHopper.getInventory(tileentitydispenser), oitemstack.clone(), destinationInventory, true);
                            world.getServer().getPluginManager().callEvent(event);
                            if (event.isCancelled()) {
                                return;
                            }
                            itemstack1 = TileEntityHopper.addItem(tileentitydispenser, iinventory, CraftItemStack.asNMSCopy(event.getItem()), enumdirection.opposite());
                            if (event.getItem().equals(oitemstack) && itemstack1.isEmpty()) {
                                // CraftBukkit end
        """);
    }
}
