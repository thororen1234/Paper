package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CrafterBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access Container", """
        import net.minecraft.world.CompoundContainer;
        """);
        source.insert("after CrafterBlock/dispenseFrom(BlockState, ServerLevel, BlockPos)/itemStack", """
                        // CraftBukkit start
                        org.bukkit.event.block.CrafterCraftEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callCrafterCraftEvent(pos, level, crafterBlockEntity, itemStack, recipeHolder);
                        if (event.isCancelled()) {
                            return;
                        }
                        itemStack = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getResult());
                        // CraftBukkit end
        """);
        source.insert("after CrafterBlock/dispenseItem(ServerLevel, BlockPos, CrafterBlockEntity, ItemStack, BlockState, RecipeHolder<?>)/instance_of", """
                    // CraftBukkit start - InventoryMoveItemEvent
                    org.bukkit.craftbukkit.inventory.CraftItemStack oitemstack = org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemStack);

                    org.bukkit.inventory.Inventory destinationInventory;
                    // Have to special case large chests as they work oddly
                    if (containerAt instanceof CompoundContainer) {
                        destinationInventory = new org.bukkit.craftbukkit.inventory.CraftInventoryDoubleChest((CompoundContainer) containerAt);
                    } else {
                        destinationInventory = containerAt.getOwner().getInventory();
                    }

                    org.bukkit.event.inventory.InventoryMoveItemEvent event = new org.bukkit.event.inventory.InventoryMoveItemEvent(crafter.getOwner().getInventory(), oitemstack, destinationInventory, true);
                    level.getCraftServer().getPluginManager().callEvent(event);
                    itemStack = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem());
        """);
        source.insert("before CrafterBlock/dispenseItem(ServerLevel, BlockPos, CrafterBlockEntity, ItemStack, BlockState, RecipeHolder<?>)/itemStack1", """
                        if (event.isCancelled()) {
                            break;
                        }
                        // CraftBukkit end
        """);
        source.insert("head CrafterBlock/dispenseItem(ServerLevel, BlockPos, CrafterBlockEntity, ItemStack, BlockState, RecipeHolder<?>)/block [5/9]", """
                    // CraftBukkit start - InventoryMoveItemEvent
                    org.bukkit.craftbukkit.inventory.CraftItemStack oitemstack = org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemStack);

                    org.bukkit.inventory.Inventory destinationInventory;
                    // Have to special case large chests as they work oddly
                    if (containerAt instanceof CompoundContainer) {
                        destinationInventory = new org.bukkit.craftbukkit.inventory.CraftInventoryDoubleChest((CompoundContainer) containerAt);
                    } else {
                        destinationInventory = containerAt.getOwner().getInventory();
                    }

                    org.bukkit.event.inventory.InventoryMoveItemEvent event = new org.bukkit.event.inventory.InventoryMoveItemEvent(crafter.getOwner().getInventory(), oitemstack, destinationInventory, true);
                    level.getCraftServer().getPluginManager().callEvent(event);
                    itemStack = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem());
        """);
        source.insert("before CrafterBlock/dispenseItem(ServerLevel, BlockPos, CrafterBlockEntity, ItemStack, BlockState, RecipeHolder<?>)/count", """
                        if (event.isCancelled()) {
                            break;
                        }
                        // CraftBukkit end
        """);
    }
}
