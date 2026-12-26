package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class HopperBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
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
        source.replace("before HopperBlockEntity/tryMoveItems(Level, BlockPos, BlockState, HopperBlockEntity, BooleanSupplier)/call isEmpty", "before HopperBlockEntity/tryMoveItems(Level, BlockPos, BlockState, HopperBlockEntity, BooleanSupplier)/assignment", """
                        final int fullState = getFullState(blockEntity); // Paper - Perf: Optimize Hoppers
                        if (fullState != HOPPER_EMPTY) { // Paper - Perf: Optimize Hoppers
        """);
        source.replace("before HopperBlockEntity/tryMoveItems(Level, BlockPos, BlockState, HopperBlockEntity, BooleanSupplier)/call inventoryFull", "before HopperBlockEntity/tryMoveItems(Level, BlockPos, BlockState, HopperBlockEntity, BooleanSupplier)/or_assignment", """
                        if (fullState != HOPPER_IS_FULL || flag) { // Paper - Perf: Optimize Hoppers
        """);
        source.insert("before HopperBlockEntity/ejectItems(Level, BlockPos, HopperBlockEntity)", """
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
        source.replace("before HopperBlockEntity/ejectItems(Level, BlockPos, HopperBlockEntity)/i", "after HopperBlockEntity/ejectItems(Level, BlockPos, HopperBlockEntity)/itemstack", """
                        // Paper start - Perf: Optimize Hoppers
                        return hopperPush(world, iinventory, enumdirection, blockEntity);
                        //for (int i = 0; i < blockEntity.getContainerSize(); ++i) {
                        //    ItemStack itemstack = blockEntity.getItem(i);
        """);
        source.replace("before HopperBlockEntity/ejectItems(Level, BlockPos, HopperBlockEntity)/logical_complement", "after HopperBlockEntity/ejectItems(Level, BlockPos, HopperBlockEntity)/oitemstack", """
                        //    if (!itemstack.isEmpty()) {
                        //        int j = itemstack.getCount();
                        //        // CraftBukkit start - Call event when pushing items into other inventories
                        //        ItemStack original = itemstack.copy();
                        //        CraftItemStack oitemstack = CraftItemStack.asCraftMirror(blockEntity.removeItem(i, world.spigotConfig.hopperAmount)); // Spigot
        """);
        source.replace("before HopperBlockEntity/ejectItems(Level, BlockPos, HopperBlockEntity)/destinationInventory", "after HopperBlockEntity/ejectItems(Level, BlockPos, HopperBlockEntity)/if [4/7]", """
                        //        Inventory destinationInventory;
                        //        // Have to special case large chests as they work oddly
                        //        if (iinventory instanceof CompoundContainer) {
                        //            destinationInventory = new org.bukkit.craftbukkit.inventory.CraftInventoryDoubleChest((CompoundContainer) iinventory);
                        //        } else if (iinventory.getOwner() != null) {
                        //            destinationInventory = iinventory.getOwner().getInventory();
                        //        } else {
                        //            destinationInventory = new CraftInventory(iinventory);
                        //        }
        """);
        source.replace("before HopperBlockEntity/ejectItems(Level, BlockPos, HopperBlockEntity)/event", "before HopperBlockEntity/ejectItems(Level, BlockPos, HopperBlockEntity)/if [7/8]", """
                        //        InventoryMoveItemEvent event = new InventoryMoveItemEvent(tileentityhopper.getOwner().getInventory(), oitemstack, destinationInventory, true);
                        //        world.getCraftServer().getPluginManager().callEvent(event);
                        //        if (event.isCancelled()) {
                        //            blockEntity.setItem(i, original);
                        //            blockEntity.setCooldown(world.spigotConfig.hopperTransfer); // Delay hopper checks // Spigot
                        //            return false;
                        //        }
                        //        int origCount = event.getItem().getAmount(); // Spigot
                        //        ItemStack itemstack1 = HopperBlockEntity.addItem(blockEntity, iinventory, CraftItemStack.asNMSCopy(event.getItem()), enumdirection);
                        //        // CraftBukkit end

        """);
        source.replace("before HopperBlockEntity/ejectItems(Level, BlockPos, HopperBlockEntity)/if [7/8]", "after HopperBlockEntity/ejectItems(Level, BlockPos, HopperBlockEntity)/if [6/7]", """
                        //        if (itemstack1.isEmpty()) {
                        //            iinventory.setChanged();
                        //            return true;
                        //        }
        """);
        source.replace("before HopperBlockEntity/ejectItems(Level, BlockPos, HopperBlockEntity)/call setCount", "after HopperBlockEntity/ejectItems(Level, BlockPos, HopperBlockEntity)/for_loop", """
                        //        itemstack.setCount(j);
                        //        // Spigot start
                        //        itemstack.shrink(origCount - itemstack1.getCount());
                        //        if (j <= world.spigotConfig.hopperAmount) {
                        //          // Spigot end
                        //            blockEntity.setItem(i, itemstack);
                        //        }
                        //    }
                        //}
        """);
        source.replace("before HopperBlockEntity/ejectItems(Level, BlockPos, HopperBlockEntity)/return [5/5]", "tail HopperBlockEntity/ejectItems(Level, BlockPos, HopperBlockEntity)/block [5/13]", """
                        // return false;
                        // Paper end - Perf: Optimize Hoppers
        """);
        source.replace("after HopperBlockEntity/isFullContainer(Container, Direction)/for_loop", "before HopperBlockEntity/isFullContainer(Container, Direction)/return [2/2]", "");
        source.insert("before HopperBlockEntity/suckInItems(Level, Hopper)/aint", """
                    skipPullModeEventFire = skipHopperEvents; // Paper - Perf: Optimize Hoppers
        """);
        source.replace("before HopperBlockEntity/tryTakeInItemFromSlot(Hopper, Container, int, Direction, Level)/j", "after HopperBlockEntity/tryTakeInItemFromSlot(Hopper, Container, int, Direction, Level)/oitemstack", """
                    // Paper start - Perf: Optimize Hoppers
                    return hopperPull(world, ihopper, iinventory, itemstack, i);
                //    int j = itemstack.getCount();
                //    // CraftBukkit start - Call event on collection of items from inventories into the hopper
                //    ItemStack original = itemstack.copy();
                //    CraftItemStack oitemstack = CraftItemStack.asCraftMirror(iinventory.removeItem(i, world.spigotConfig.hopperAmount)); // Spigot
        """);
        source.replace("before HopperBlockEntity/tryTakeInItemFromSlot(Hopper, Container, int, Direction, Level)/sourceInventory", "after HopperBlockEntity/tryTakeInItemFromSlot(Hopper, Container, int, Direction, Level)/if [2/6]", """
                //    Inventory sourceInventory;
                //    // Have to special case large chests as they work oddly
                //    if (iinventory instanceof CompoundContainer) {
                //        sourceInventory = new org.bukkit.craftbukkit.inventory.CraftInventoryDoubleChest((CompoundContainer) iinventory);
                //    } else if (iinventory.getOwner() != null) {
                //        sourceInventory = iinventory.getOwner().getInventory();
                //    } else {
                //        sourceInventory = new CraftInventory(iinventory);
                //    }
        """);
        source.replace("HopperBlockEntity/tryTakeInItemFromSlot(Hopper, Container, int, Direction, Level)/event", """
                //    InventoryMoveItemEvent event = new InventoryMoveItemEvent(sourceInventory, oitemstack, ihopper.getOwner().getInventory(), false);
        """);
        source.replace("before HopperBlockEntity/tryTakeInItemFromSlot(Hopper, Container, int, Direction, Level)/call callEvent", "after HopperBlockEntity/tryTakeInItemFromSlot(Hopper, Container, int, Direction, Level)/use original", """
                //    Bukkit.getServer().getPluginManager().callEvent(event);
                //    if (event.isCancelled()) {
                //        iinventory.setItem(i, original);
        """);
        source.replace("before HopperBlockEntity/tryTakeInItemFromSlot(Hopper, Container, int, Direction, Level)/if [5/7]", "after HopperBlockEntity/tryTakeInItemFromSlot(Hopper, Container, int, Direction, Level)/if [4/6]", """
                //        if (ihopper instanceof HopperBlockEntity) {
                //            ((HopperBlockEntity) ihopper).setCooldown(world.spigotConfig.hopperTransfer); // Spigot
                //        }
        """);
        source.replace("before HopperBlockEntity/tryTakeInItemFromSlot(Hopper, Container, int, Direction, Level)/return [1/3]", "before HopperBlockEntity/tryTakeInItemFromSlot(Hopper, Container, int, Direction, Level)/if [6/7]", """
                //        return false;
                //    }
                //    int origCount = event.getItem().getAmount(); // Spigot
                //    ItemStack itemstack1 = HopperBlockEntity.addItem(iinventory, ihopper, CraftItemStack.asNMSCopy(event.getItem()), null);
                //    // CraftBukkit end

        """);
        source.replace("before HopperBlockEntity/tryTakeInItemFromSlot(Hopper, Container, int, Direction, Level)/if [6/7]", "after HopperBlockEntity/tryTakeInItemFromSlot(Hopper, Container, int, Direction, Level)/if [5/6]", """
                //    if (itemstack1.isEmpty()) {
                //        iinventory.setChanged();
                //        return true;
                //    }
        """);
        source.replace("before HopperBlockEntity/tryTakeInItemFromSlot(Hopper, Container, int, Direction, Level)/call setCount", "after HopperBlockEntity/tryTakeInItemFromSlot(Hopper, Container, int, Direction, Level)/if [6/6]", """
                //    itemstack.setCount(j);
                //    // Spigot start
                //    itemstack.shrink(origCount - itemstack1.getCount());
                //    if (j <= world.spigotConfig.hopperAmount) {
                //        // Spigot end
                //        iinventory.setItem(i, itemstack);
                //    }
                    // Paper end - Perf: Optimize Hoppers
        """);
        source.replace("HopperBlockEntity/addItem(Container, ItemEntity)/event", """
                if (InventoryPickupItemEvent.getHandlerList().getRegisteredListeners().length > 0) { // Paper - optimize hoppers
                InventoryPickupItemEvent event = new InventoryPickupItemEvent(getInventory(inventory), (org.bukkit.entity.Item) itemEntity.getBukkitEntity()); // Paper - Perf: Optimize Hoppers; use getInventory() to avoid snapshot creation
        """);
        source.insert("before HopperBlockEntity/addItem(Container, ItemEntity)/itemstack", """
                } // Paper - Perf: Optimize Hoppers
        """);
        source.insert("before HopperBlockEntity/tryMoveInItem(Container, Container, ItemStack, int, Direction)/if [3/9]", """
                        ItemStack leftover = ItemStack.EMPTY; // Paper - Make hoppers respect inventory max stack size
        """);
        source.insert("before HopperBlockEntity/tryMoveInItem(Container, Container, ItemStack, int, Direction)/call split", """
                            leftover = stack; // Paper - Make hoppers respect inventory max stack size
        """);
        source.insert("before HopperBlockEntity/tryMoveInItem(Container, Container, ItemStack, int, Direction)/call setItem", """
                        ignoreTileUpdates = true; // Paper - Perf: Optimize Hoppers
        """);
        source.replace("after HopperBlockEntity/tryMoveInItem(Container, Container, ItemStack, int, Direction)/call setItem", "after HopperBlockEntity/tryMoveInItem(Container, Container, ItemStack, int, Direction)/access EMPTY", """
                        ignoreTileUpdates = false; // Paper - Perf: Optimize Hoppers
                        stack = leftover; // Paper - Make hoppers respect inventory max stack size
        """);
        source.replace("HopperBlockEntity/tryMoveInItem(Container, Container, ItemStack, int, Direction)/j", """
                        int j = Math.min(stack.getMaxStackSize(), to.getMaxStackSize()) - itemstack1.getCount(); // Paper - Make hoppers respect inventory max stack size
        """);
        source.replace("after HopperBlockEntity/getContainerAt(Level, BlockPos)/pos", "tail HopperBlockEntity/getContainerAt(Level, BlockPos)", """
                return HopperBlockEntity.getContainerAt(world, pos, world.getBlockState(pos), (double) pos.getX() + 0.5D, (double) pos.getY() + 0.5D, (double) pos.getZ() + 0.5D, true);
        """);
        source.insert("after HopperBlockEntity/getContainerAt(Level, BlockPos, BlockState, double, double, double)/x", """
                // Paper start - Perf: Optimize Hoppers
                return HopperBlockEntity.getContainerAt(world, pos, state, x, y, z, false);
            }
            @Nullable
            private static Container getContainerAt(Level world, BlockPos pos, BlockState state, double x, double y, double z, boolean optimizeEntities) {
                // Paper end - Perf: Optimize Hoppers
        """);
        source.replace("before HopperBlockEntity/getContainerAt(Level, BlockPos, BlockState, double, double, double)/if", "after HopperBlockEntity/getContainerAt(Level, BlockPos, BlockState, double, double, double)/equal_to", """
                if (iinventory == null && (!optimizeEntities || !world.paperConfig().hopper.ignoreOccludingBlocks || !state.getBukkitMaterial().isOccluding())) { // Paper - Perf: Optimize Hoppers
        """);
        source.replace("after HopperBlockEntity/getEntityContainer(Level, double, double, double)/x", "after HopperBlockEntity/getEntityContainer(Level, double, double, double)/list", """
                List<Entity> list = world.getEntitiesOfClass((Class) Container.class, new AABB(x - 0.5D, y - 0.5D, z - 0.5D, x + 0.5D, y + 0.5D, z + 0.5D), EntitySelector.CONTAINER_ENTITY_SELECTOR); // Paper - Perf: Optimize hoppers
        """);
        source.replace("head HopperBlockEntity/canMergeItems(ItemStack, ItemStack)", "tail HopperBlockEntity/canMergeItems(ItemStack, ItemStack)", """
                return first.getCount() < first.getMaxStackSize() && ItemStack.isSameItemSameComponents(first, second); // Paper - Perf: Optimize Hoppers; used to return true for full itemstacks?!
        """);
    }
}
