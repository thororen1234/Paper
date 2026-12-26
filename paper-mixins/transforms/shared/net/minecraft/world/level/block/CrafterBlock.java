package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CrafterBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after CrafterBlock/dispenseFrom(BlockState, ServerLevel, BlockPos)/call assemble", """
                        // CraftBukkit start
                        org.bukkit.event.block.CrafterCraftEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callCrafterCraftEvent(pos, level, results, pickedRecipe);
                        if (event.isCancelled()) {
                            return;
                        }
                        results = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getResult());
                        // CraftBukkit end
        """);
        if (source.version().equals("26.3")) {
            source.insert("after CrafterBlock/dispenseItem(ServerLevel, BlockPos, CrafterBlockEntity, ItemStack, BlockState, RecipeHolder<?>)/call getMaxStackSize", """
                        // CraftBukkit start - InventoryMoveItemEvent
                        org.bukkit.inventory.ItemStack oitemstack = org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(remaining);

                        org.bukkit.inventory.Inventory destinationInventory;
                        // Have to special case large chests as they work oddly
                        if (into instanceof net.minecraft.world.CompoundContainer compoundContainer) {
                            destinationInventory = new org.bukkit.craftbukkit.inventory.CraftInventoryDoubleChest(compoundContainer);
                        } else {
                            destinationInventory = into.getOwner().getInventory();
                        }

                        org.bukkit.event.inventory.InventoryMoveItemEvent event = new org.bukkit.event.inventory.InventoryMoveItemEvent(blockEntity.getOwner().getInventory(), oitemstack, destinationInventory, true);
                        level.getCraftServer().getPluginManager().callEvent(event);
                        remaining = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem());
            """);
        } else {
            source.insert("after CrafterBlock/dispenseItem(ServerLevel, BlockPos, CrafterBlockEntity, ItemStack, BlockState, RecipeHolder<?>)/call getMaxStackSize", """
                        // CraftBukkit start - InventoryMoveItemEvent
                        org.bukkit.inventory.ItemStack oitemstack = org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(remaining);

                        org.bukkit.inventory.Inventory destinationInventory = HopperBlockEntity.getInventory(into); // don't create snapshots

                        org.bukkit.event.inventory.InventoryMoveItemEvent event = new org.bukkit.event.inventory.InventoryMoveItemEvent(HopperBlockEntity.getInventory(blockEntity), oitemstack, destinationInventory, true);
                        level.getCraftServer().getPluginManager().callEvent(event);
                        remaining = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem());
            """);
        }
        source.insert("before CrafterBlock/dispenseItem(ServerLevel, BlockPos, CrafterBlockEntity, ItemStack, BlockState, RecipeHolder<?>)/call copyWithCount", """
                        if (event.isCancelled()) {
                            break;
                        }
                        // CraftBukkit end
        """);
        if (source.version().equals("26.3")) {
            source.insert("before CrafterBlock/dispenseItem(ServerLevel, BlockPos, CrafterBlockEntity, ItemStack, BlockState, RecipeHolder<?>)/call isEmpty [3/4]", """
                        // CraftBukkit start - InventoryMoveItemEvent
                        org.bukkit.inventory.ItemStack oitemstack = org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(remaining);

                        org.bukkit.inventory.Inventory destinationInventory;
                        // Have to special case large chests as they work oddly
                        if (into instanceof net.minecraft.world.CompoundContainer compoundContainer) {
                            destinationInventory = new org.bukkit.craftbukkit.inventory.CraftInventoryDoubleChest(compoundContainer);
                        } else {
                            destinationInventory = into.getOwner().getInventory();
                        }

                        org.bukkit.event.inventory.InventoryMoveItemEvent event = new org.bukkit.event.inventory.InventoryMoveItemEvent(blockEntity.getOwner().getInventory(), oitemstack, destinationInventory, true);
                        level.getCraftServer().getPluginManager().callEvent(event);
                        remaining = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem());
            """);
        } else {
            source.insert("before CrafterBlock/dispenseItem(ServerLevel, BlockPos, CrafterBlockEntity, ItemStack, BlockState, RecipeHolder<?>)/call isEmpty [3/4]", """
                        // CraftBukkit start - InventoryMoveItemEvent
                        org.bukkit.inventory.ItemStack oitemstack = org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(remaining);

                        org.bukkit.inventory.Inventory destinationInventory = HopperBlockEntity.getInventory(into); // don't create snapshots

                        org.bukkit.event.inventory.InventoryMoveItemEvent event = new org.bukkit.event.inventory.InventoryMoveItemEvent(HopperBlockEntity.getInventory(blockEntity), oitemstack, destinationInventory, true);
                        level.getCraftServer().getPluginManager().callEvent(event);
                        remaining = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem());
            """);
        }
        source.insert("before CrafterBlock/dispenseItem(ServerLevel, BlockPos, CrafterBlockEntity, ItemStack, BlockState, RecipeHolder<?>)/oldSize", """
                        if (event.isCancelled()) {
                            break;
                        }
                        // CraftBukkit end
        """);
    }
}
