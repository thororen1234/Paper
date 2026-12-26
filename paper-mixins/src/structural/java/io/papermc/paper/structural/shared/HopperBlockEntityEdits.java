package io.papermc.paper.structural.shared;

import io.papermc.paper.structural.Source;

public final class HopperBlockEntityEdits {

    private HopperBlockEntityEdits() {
    }

    public static void addTransferLogic(final Source source, final String location) {
        source.insert(location, """
            // Paper start - Perf: Optimize Hoppers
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
                container.setChanged(); // original logic always marks source inv as changed even if no move happens.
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
                final io.papermc.paper.event.inventory.PaperInventoryMoveItemEvent event = new io.papermc.paper.event.inventory.PaperInventoryMoveItemEvent(hopper.getOwner(false).getInventory(),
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
                final io.papermc.paper.event.inventory.PaperInventoryMoveItemEvent event = new io.papermc.paper.event.inventory.PaperInventoryMoveItemEvent(sourceInventory, CraftItemStack.asCraftMirror(itemstack), destination, false);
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
            // Paper end - Perf: Optimize Hoppers

        """);
    }

    public static void optimizeTransfers(final Source source) {
        source.insert("before HopperBlockEntity/tryMoveItems(Level, BlockPos, BlockState, HopperBlockEntity, BooleanSupplier)", """
            // Paper start - Perf: Optimize Hoppers
            private static final int HOPPER_EMPTY = 0;
            private static final int HOPPER_HAS_ITEMS = 1;
            private static final int HOPPER_IS_FULL = 2;

            private static int getFullState(final HopperBlockEntity tileEntity) {
                tileEntity.unpackLootTable(null);

                final List<ItemStack> hopperItems = tileEntity.getItems();

                boolean empty = true;
                boolean full = true;

                for (int i = 0, len = hopperItems.size(); i < len; ++i) {
                    final ItemStack stack = hopperItems.get(i);
                    if (stack.isEmpty()) {
                        full = false;
                        continue;
                    }

                    if (!full) {
                        // can't be full
                        return HOPPER_HAS_ITEMS;
                    }

                    empty = false;

                    if (stack.getCount() != stack.getMaxStackSize()) {
                        // can't be full or empty
                        return HOPPER_HAS_ITEMS;
                    }
                }

                return empty ? HOPPER_EMPTY : (full ? HOPPER_IS_FULL : HOPPER_HAS_ITEMS);
            }
            // Paper end - Perf: Optimize Hoppers

        """);
    }
}
