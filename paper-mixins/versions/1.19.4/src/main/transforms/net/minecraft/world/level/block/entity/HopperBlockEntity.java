package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class HopperBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before HopperBlockEntity/ejectItems(Level, BlockPos, BlockState, Container, HopperBlockEntity)", """
            // Paper start - Optimize Hoppers
            private static boolean skipPullModeEventFire;
            private static boolean skipPushModeEventFire;
            public static boolean skipHopperEvents;

            private static boolean hopperPush(final Level level, final Container destination, final Direction direction, final HopperBlockEntity hopper) {
                skipPushModeEventFire = skipHopperEvents;
                boolean foundItem = false;
                for (int i = 0; i < hopper.getContainerSize(); ++i) {
                    final ItemStack item = hopper.getItem(i);
                    if (!item.isEmpty()) {
                        foundItem = true;
                        ItemStack origItemStack = item;
                        ItemStack movedItem = origItemStack;

                        final int originalItemCount = origItemStack.getCount();
                        final int movedItemCount = Math.min(level.spigotConfig.hopperAmount, originalItemCount);
                        origItemStack.setCount(movedItemCount);

                        // We only need to fire the event once to give protection plugins a chance to cancel this event
                        // Because nothing uses getItem, every event call should end up the same result.
                        if (!skipPushModeEventFire) {
                            movedItem = callPushMoveEvent(destination, movedItem, hopper);
                            if (movedItem == null) { // cancelled
                                origItemStack.setCount(originalItemCount);
                                return false;
                            }
                        }

                        final ItemStack remainingItem = addItem(hopper, destination, movedItem, direction);
                        final int remainingItemCount = remainingItem.getCount();
                        if (remainingItemCount != movedItemCount) {
                            origItemStack = origItemStack.copy(true);
                            origItemStack.setCount(originalItemCount);
                            if (!origItemStack.isEmpty()) {
                                origItemStack.setCount(originalItemCount - movedItemCount + remainingItemCount);
                            }
                            hopper.setItem(i, origItemStack);
                            destination.setChanged();
                            return true;
                        }
                        origItemStack.setCount(originalItemCount);
                    }
                }
                if (foundItem && level.paperConfig().hopper.cooldownWhenFull) { // Inventory was full - cooldown
                    hopper.setCooldown(level.spigotConfig.hopperTransfer);
                }
                return false;
            }

            private static boolean hopperPull(final Level level, final Hopper hopper, final Container container, ItemStack origItemStack, final int i) {
                ItemStack movedItem = origItemStack;
                final int originalItemCount = origItemStack.getCount();
                final int movedItemCount = Math.min(level.spigotConfig.hopperAmount, originalItemCount);
                movedItem.setCount(movedItemCount);

                if (!skipPullModeEventFire) {
                    movedItem = callPullMoveEvent(hopper, container, movedItem);
                    if (movedItem == null) { // cancelled
                        origItemStack.setCount(originalItemCount);
                        // Drastically improve performance by returning true.
                        // No plugin could of relied on the behavior of false as the other call
                        // site for IMIE did not exhibit the same behavior
                        return true;
                    }
                }

                final ItemStack remainingItem = addItem(container, hopper, movedItem, null);
                final int remainingItemCount = remainingItem.getCount();
                if (remainingItemCount != movedItemCount) {
                    origItemStack = origItemStack.copy(true);
                    origItemStack.setCount(originalItemCount);
                    if (!origItemStack.isEmpty()) {
                        origItemStack.setCount(originalItemCount - movedItemCount + remainingItemCount);
                    }

                    ignoreTileUpdates = true;
                    container.setItem(i, origItemStack);
                    ignoreTileUpdates = false;
                    container.setChanged();
                    return true;
                }
                origItemStack.setCount(originalItemCount);

                if (level.paperConfig().hopper.cooldownWhenFull) {
                    cooldownHopper(hopper);
                }

                return false;
            }

            @Nullable
            private static ItemStack callPushMoveEvent(Container iinventory, ItemStack itemstack, HopperBlockEntity hopper) {
                final Inventory destinationInventory = getInventory(iinventory);
                final InventoryMoveItemEvent event = new InventoryMoveItemEvent(hopper.getOwner(false).getInventory(),
                    CraftItemStack.asCraftMirror(itemstack), destinationInventory, true);
                final boolean result = event.callEvent();
                if (!event.calledGetItem && !event.calledSetItem) {
                    skipPushModeEventFire = true;
                }
                if (!result) {
                    cooldownHopper(hopper);
                    return null;
                }

                if (event.calledSetItem) {
                    return CraftItemStack.asNMSCopy(event.getItem());
                } else {
                    return itemstack;
                }
            }

            @Nullable
            private static ItemStack callPullMoveEvent(final Hopper hopper, final Container container, final ItemStack itemstack) {
                final Inventory sourceInventory = getInventory(container);
                final Inventory destination = getInventory(hopper);

                // Mirror is safe as no plugins ever use this item
                final InventoryMoveItemEvent event = new InventoryMoveItemEvent(sourceInventory, CraftItemStack.asCraftMirror(itemstack), destination, false);
                final boolean result = event.callEvent();
                if (!event.calledGetItem && !event.calledSetItem) {
                    skipPullModeEventFire = true;
                }
                if (!result) {
                    cooldownHopper(hopper);
                    return null;
                }

                if (event.calledSetItem) {
                    return CraftItemStack.asNMSCopy(event.getItem());
                } else {
                    return itemstack;
                }
            }

            private static Inventory getInventory(final Container container) {
                final Inventory sourceInventory;
                if (container instanceof CompoundContainer compoundContainer) {
                    // Have to special-case large chests as they work oddly
                    sourceInventory = new org.bukkit.craftbukkit.inventory.CraftInventoryDoubleChest(compoundContainer);
                } else if (container instanceof BlockEntity blockEntity) {
                    sourceInventory = blockEntity.getOwner(false).getInventory();
                } else if (container.getOwner() != null) {
                    sourceInventory = container.getOwner().getInventory();
                } else {
                    sourceInventory = new CraftInventory(container);
                }
                return sourceInventory;
            }

            private static void cooldownHopper(final Hopper hopper) {
                if (hopper instanceof HopperBlockEntity blockEntity && blockEntity.getLevel() != null) {
                    blockEntity.setCooldown(blockEntity.getLevel().spigotConfig.hopperTransfer);
                }
            }

            private static boolean allMatch(Container iinventory, Direction enumdirection, java.util.function.BiPredicate<ItemStack, Integer> test) {
                if (iinventory instanceof WorldlyContainer) {
                    for (int i : ((WorldlyContainer) iinventory).getSlotsForFace(enumdirection)) {
                        if (!test.test(iinventory.getItem(i), i)) {
                            return false;
                        }
                    }
                } else {
                    int size = iinventory.getContainerSize();
                    for (int i = 0; i < size; i++) {
                        if (!test.test(iinventory.getItem(i), i)) {
                            return false;
                        }
                    }
                }
                return true;
            }

            private static boolean anyMatch(Container iinventory, Direction enumdirection, java.util.function.BiPredicate<ItemStack, Integer> test) {
                if (iinventory instanceof WorldlyContainer) {
                    for (int i : ((WorldlyContainer) iinventory).getSlotsForFace(enumdirection)) {
                        if (test.test(iinventory.getItem(i), i)) {
                            return true;
                        }
                    }
                } else {
                    int size = iinventory.getContainerSize();
                    for (int i = 0; i < size; i++) {
                        if (test.test(iinventory.getItem(i), i)) {
                            return true;
                        }
                    }
                }
                return true;
            }
            private static final java.util.function.BiPredicate<ItemStack, Integer> STACK_SIZE_TEST = (itemstack, i) -> itemstack.getCount() >= itemstack.getMaxStackSize();
            private static final java.util.function.BiPredicate<ItemStack, Integer> IS_EMPTY_TEST = (itemstack, i) -> itemstack.isEmpty();
            // Paper end

        """);
        source.replace("before HopperBlockEntity/ejectItems(Level, BlockPos, BlockState, Container, HopperBlockEntity)/i", "after HopperBlockEntity/ejectItems(Level, BlockPos, BlockState, Container, HopperBlockEntity)/oitemstack", """
                        // Paper start - replace logic; MAKE SURE TO CHECK FOR DIFFS ON UPDATES
                        return hopperPush(world, iinventory1, enumdirection, hopper);
                        // for (int i = 0; i < iinventory.getContainerSize(); ++i) {
                        //     if (!iinventory.getItem(i).isEmpty()) {
                        //         ItemStack itemstack = iinventory.getItem(i).copy();
                        //         // ItemStack itemstack1 = addItem(iinventory, iinventory1, iinventory.removeItem(i, 1), enumdirection);

                        //         // CraftBukkit start - Call event when pushing items into other inventories
                        //         CraftItemStack oitemstack = CraftItemStack.asCraftMirror(iinventory.removeItem(i, world.spigotConfig.hopperAmount)); // Spigot
        """);
        source.replace("before HopperBlockEntity/ejectItems(Level, BlockPos, BlockState, Container, HopperBlockEntity)/destinationInventory", "after HopperBlockEntity/ejectItems(Level, BlockPos, BlockState, Container, HopperBlockEntity)/if [4/6]", """
                        //         Inventory destinationInventory;
                        //        // Have to special case large chests as they work oddly
                        //         if (iinventory1 instanceof CompoundContainer) {
                        //             destinationInventory = new org.bukkit.craftbukkit.inventory.CraftInventoryDoubleChest((CompoundContainer) iinventory1);
                        //         } else if (iinventory1.getOwner() != null) {
                        //             destinationInventory = iinventory1.getOwner().getInventory();
                        //         } else {
                        //             destinationInventory = new CraftInventory(iinventory);
                        //         }
        """);
        source.replace("before HopperBlockEntity/ejectItems(Level, BlockPos, BlockState, Container, HopperBlockEntity)/event", "after HopperBlockEntity/ejectItems(Level, BlockPos, BlockState, Container, HopperBlockEntity)/itemstack1", """
                        //         InventoryMoveItemEvent event = new InventoryMoveItemEvent(iinventory.getOwner().getInventory(), oitemstack.clone(), destinationInventory, true);
                        //         world.getCraftServer().getPluginManager().callEvent(event);
                        //         if (event.isCancelled()) {
                        //             hopper.setItem(i, itemstack);
                        //             hopper.setCooldown(world.spigotConfig.hopperTransfer); // Spigot
                        //             return false;
                        //         }
                        //         int origCount = event.getItem().getAmount(); // Spigot
                        //         ItemStack itemstack1 = HopperBlockEntity.addItem(iinventory, iinventory1, CraftItemStack.asNMSCopy(event.getItem()), enumdirection);
        """);
        source.replace("before HopperBlockEntity/ejectItems(Level, BlockPos, BlockState, Container, HopperBlockEntity)/if [7/7]", "after HopperBlockEntity/ejectItems(Level, BlockPos, BlockState, Container, HopperBlockEntity)/if [6/6]", """
                        //         if (itemstack1.isEmpty()) {
                        //             iinventory1.setChanged();
                        //             return true;
                        //         }
        """);
        source.replace("before HopperBlockEntity/ejectItems(Level, BlockPos, BlockState, Container, HopperBlockEntity)/minus", "after HopperBlockEntity/ejectItems(Level, BlockPos, BlockState, Container, HopperBlockEntity)/for_loop", """
                        //         itemstack.shrink(origCount - itemstack1.getCount()); // Spigot
                        //         iinventory.setItem(i, itemstack);
                        //     }
                        // }
        """);
        source.replace("before HopperBlockEntity/ejectItems(Level, BlockPos, BlockState, Container, HopperBlockEntity)/return [5/5]", "tail HopperBlockEntity/ejectItems(Level, BlockPos, BlockState, Container, HopperBlockEntity)/block [5/12]", """
                        // return false;
                        // Paper end
        """);
        source.replace("head HopperBlockEntity/isFullContainer(Container, Direction)", "tail HopperBlockEntity/isFullContainer(Container, Direction)", """
                return allMatch(inventory, direction, STACK_SIZE_TEST); // Paper - no streams
        """);
        source.replace("head HopperBlockEntity/isEmptyContainer(Container, Direction)", "tail HopperBlockEntity/isEmptyContainer(Container, Direction)", """
                return allMatch(inv, facing, IS_EMPTY_TEST);
        """);
        source.replace("before HopperBlockEntity/suckInItems(Level, Hopper)/i", "after HopperBlockEntity/suckInItems(Level, Hopper)/call a", """
                    // Paper start - optimize hoppers and remove streams
                    skipPullModeEventFire = skipHopperEvents;
                    return !HopperBlockEntity.isEmptyContainer(iinventory, enumdirection) && anyMatch(iinventory, enumdirection, (item, i) -> {
                        // Logic copied from below to avoid extra getItem calls
                        if (!item.isEmpty() && canTakeItemFromContainer(hopper, iinventory, item, i, enumdirection)) {
                            return hopperPull(world, hopper, iinventory, item, i);
                        } else {
                            return false;
                        }
                        // Paper end
        """);
        source.insert("before HopperBlockEntity/a(Hopper, Container, int, Direction, Level)", """
            @io.papermc.paper.annotation.DoNotUse // Paper - method unused as logic is inlined above
        """);
        source.replace("before HopperBlockEntity/a(Hopper, Container, int, Direction, Level)/conditional_and", "after HopperBlockEntity/a(Hopper, Container, int, Direction, Level)/oitemstack", """
                // Paper start - replace pull logic; MAKE SURE TO CHECK FOR DIFFS WHEN UPDATING
                if (!itemstack.isEmpty() && HopperBlockEntity.canTakeItemFromContainer(ihopper, iinventory, itemstack, i, enumdirection)) { // If this logic changes, update above. this is left unused incase reflective plugins
                    return hopperPull(world, ihopper, iinventory, itemstack, i);
                    // ItemStack itemstack1 = itemstack.copy();
                    // // ItemStack itemstack2 = addItem(iinventory, ihopper, iinventory.removeItem(i, 1), (EnumDirection) null);
                    // // CraftBukkit start - Call event on collection of items from inventories into the hopper
                    // CraftItemStack oitemstack = CraftItemStack.asCraftMirror(iinventory.removeItem(i, world.spigotConfig.hopperAmount)); // Spigot
        """);
        source.replace("before HopperBlockEntity/a(Hopper, Container, int, Direction, Level)/sourceInventory", "after HopperBlockEntity/a(Hopper, Container, int, Direction, Level)/if [2/5]", """
                    // Inventory sourceInventory;
                    // // Have to special case large chests as they work oddly
                    // if (iinventory instanceof CompoundContainer) {
                    //     sourceInventory = new org.bukkit.craftbukkit.inventory.CraftInventoryDoubleChest((CompoundContainer) iinventory);
                    // } else if (iinventory.getOwner() != null) {
                    //     sourceInventory = iinventory.getOwner().getInventory();
                    // } else {
                    //     sourceInventory = new CraftInventory(iinventory);
                    // }
        """);
        source.replace("HopperBlockEntity/a(Hopper, Container, int, Direction, Level)/event", """
                    // InventoryMoveItemEvent event = new InventoryMoveItemEvent(sourceInventory, oitemstack.clone(), ihopper.getOwner().getInventory(), false);
        """);
        source.replace("before HopperBlockEntity/a(Hopper, Container, int, Direction, Level)/call callEvent", "after HopperBlockEntity/a(Hopper, Container, int, Direction, Level)/call setItem [1/2]", """
                    // Bukkit.getServer().getPluginManager().callEvent(event);
                    // if (event.isCancelled()) {
                    //     iinventory.setItem(i, itemstack1);
        """);
        source.replace("before HopperBlockEntity/a(Hopper, Container, int, Direction, Level)/if [5/6]", "after HopperBlockEntity/a(Hopper, Container, int, Direction, Level)/if [4/5]", """
                        // if (ihopper instanceof HopperBlockEntity) {
                        //     ((HopperBlockEntity) ihopper).setCooldown(world.spigotConfig.hopperTransfer); // Spigot
                        // }
        """);
        source.replace("before HopperBlockEntity/a(Hopper, Container, int, Direction, Level)/return [1/3]", "before HopperBlockEntity/a(Hopper, Container, int, Direction, Level)/if [6/6]", """
                        // return false;
                    // }
                    // int origCount = event.getItem().getAmount(); // Spigot
                    // ItemStack itemstack2 = HopperBlockEntity.addItem(iinventory, ihopper, CraftItemStack.asNMSCopy(event.getItem()), null);
                    // // CraftBukkit end

        """);
        source.replace("before HopperBlockEntity/a(Hopper, Container, int, Direction, Level)/if [6/6]", "after HopperBlockEntity/a(Hopper, Container, int, Direction, Level)/if [5/5]", """
                    // if (itemstack2.isEmpty()) {
                    //     iinventory.setChanged();
                    //     return true;
                    // }
        """);
        source.replace("before HopperBlockEntity/a(Hopper, Container, int, Direction, Level)/minus", "tail HopperBlockEntity/a(Hopper, Container, int, Direction, Level)/block [2/8]", """
                    // itemstack1.shrink(origCount - itemstack2.getCount()); // Spigot
                    // iinventory.setItem(i, itemstack1);
                    // Paper end
        """);
        source.replace("HopperBlockEntity/addItem(Container, ItemEntity)/event", """
                InventoryPickupItemEvent event = new InventoryPickupItemEvent(getInventory(inventory), (org.bukkit.entity.Item) itemEntity.getBukkitEntity()); // Paper - use getInventory() to avoid snapshot creation
        """);
        source.insert("before HopperBlockEntity/tryMoveInItem(Container, Container, ItemStack, int, Direction)/if [3/9]", """
                        ItemStack leftover = ItemStack.EMPTY; // Paper
        """);
        source.insert("before HopperBlockEntity/tryMoveInItem(Container, Container, ItemStack, int, Direction)/call split", """
                            leftover = stack; // Paper
        """);
        source.insert("before HopperBlockEntity/tryMoveInItem(Container, Container, ItemStack, int, Direction)/call setItem", """
                        ignoreTileUpdates = true; // Paper
        """);
        source.replace("after HopperBlockEntity/tryMoveInItem(Container, Container, ItemStack, int, Direction)/call setItem", "after HopperBlockEntity/tryMoveInItem(Container, Container, ItemStack, int, Direction)/access EMPTY", """
                        ignoreTileUpdates = false; // Paper
                        stack = leftover; // Paper
        """);
        source.replace("HopperBlockEntity/tryMoveInItem(Container, Container, ItemStack, int, Direction)/j", """
                        int j = Math.min(stack.getMaxStackSize(), to.getMaxStackSize()) - itemstack1.getCount(); // Paper
        """);
        source.replace("head HopperBlockEntity/getItemsAtAndAbove(Level, Hopper)", "tail HopperBlockEntity/getItemsAtAndAbove(Level, Hopper)", """
                // Paper start - Optimize item suck in. remove streams, restore 1.12 checks. Seriously checking the bowl?!
                double x = hopper.getLevelX();
                double y = hopper.getLevelY();
                double z = hopper.getLevelZ();
                AABB bb = new AABB(x - 0.5D, y, z - 0.5D, x + 0.5D, y + 1.5D, z + 0.5D);
                return world.getEntitiesOfClass(ItemEntity.class, bb, Entity::isAlive);
                // Paper end
        """);
        source.replace("after HopperBlockEntity/getContainerAt(Level, BlockPos)/pos", "tail HopperBlockEntity/getContainerAt(Level, BlockPos)", """
                return HopperBlockEntity.getContainerAt(world, (double) pos.getX() + 0.5D, (double) pos.getY() + 0.5D, (double) pos.getZ() + 0.5D, true); // Paper
        """);
        source.insert("after HopperBlockEntity/getContainerAt(Level, double, double, double)/x", """
                // Paper start - add optimizeEntities parameter
                return HopperBlockEntity.getContainerAt(world, x, y, z, false);
            }
            @Nullable
            private static Container getContainerAt(Level world, double x, double y, double z, final boolean optimizeEntities) {
                // Paper end - add optimizeEntities parameter
        """);
        source.replace("before HopperBlockEntity/getContainerAt(Level, double, double, double)/equal_to", "before HopperBlockEntity/getContainerAt(Level, double, double, double)/list", """
                if (object == null && (!optimizeEntities || !world.paperConfig().hopper.ignoreOccludingBlocks || !org.bukkit.craftbukkit.util.CraftMagicNumbers.getMaterial(block).isOccluding())) { // Paper
        """);
        source.replace("head HopperBlockEntity/canMergeItems(ItemStack, ItemStack)", "tail HopperBlockEntity/canMergeItems(ItemStack, ItemStack)", """
                return first.is(second.getItem()) && first.getDamageValue() == second.getDamageValue() && first.getCount() < first.getMaxStackSize() && ItemStack.tagMatches(first, second); // Paper - used to return true for full itemstacks?!
        """);
    }
}
