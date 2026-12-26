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
                        int fullState = getFullState(blockEntity); // Paper - Perf: Optimize Hoppers

                        if (fullState != HOPPER_EMPTY) { // Paper - Perf: Optimize Hopperss
        """);
        source.replace("before HopperBlockEntity/tryMoveItems(Level, BlockPos, BlockState, HopperBlockEntity, BooleanSupplier)/call inventoryFull", "before HopperBlockEntity/tryMoveItems(Level, BlockPos, BlockState, HopperBlockEntity, BooleanSupplier)/or_assignment", """
                        if (fullState != HOPPER_IS_FULL || flag) { // Paper - Perf: Optimize Hoppers
        """);
        source.insert("before HopperBlockEntity/ejectItems(Level, BlockPos, BlockState, Container, HopperBlockEntity)", """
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
                        // Paper end - Perf: Optimize Hoppers
        """);
        source.replace("head HopperBlockEntity/isFullContainer(Container, Direction)", "tail HopperBlockEntity/isFullContainer(Container, Direction)", """
                // Paper start - Perf: Optimize Hoppers
                if (inventory instanceof WorldlyContainer worldlyContainer) {
                    for (final int slot : worldlyContainer.getSlotsForFace(direction)) {
                        final ItemStack stack = inventory.getItem(slot);
                        if (stack.getCount() < stack.getMaxStackSize()) {
                            return false;
                        }
                    }
                    return true;
                } else {
                    for (int slot = 0, max = inventory.getContainerSize(); slot < max; ++slot) {
                        final ItemStack stack = inventory.getItem(slot);
                        if (stack.getCount() < stack.getMaxStackSize()) {
                            return false;
                        }
                    }
                    return true;
                }
                // Paper end - Perf: Optimize Hoppers
        """);
        source.replace("head HopperBlockEntity/isEmptyContainer(Container, Direction)", "tail HopperBlockEntity/isEmptyContainer(Container, Direction)", """
                return allMatch(inv, facing, IS_EMPTY_TEST); // Paper - Perf: Optimize Hoppers
        """);
        source.replace("before HopperBlockEntity/suckInItems(Level, Hopper)/i", "after HopperBlockEntity/suckInItems(Level, Hopper)/call anyMatch", """
                    // Paper start - Perf: Optimize Hoppers
                    skipPullModeEventFire = skipHopperEvents;
                    // merge container isEmpty check and move logic into one loop
                    if (iinventory instanceof WorldlyContainer worldlyContainer) {
                        for (final int slot : worldlyContainer.getSlotsForFace(enumdirection)) {
                            ItemStack item = worldlyContainer.getItem(slot);
                            if (item.isEmpty() || !canTakeItemFromContainer(hopper, iinventory, item, slot, enumdirection)) {
                                continue;
                            }
                            if (hopperPull(world, hopper, iinventory, item, slot)) {
                                return true;
                            }
                        }
                        return false;
                    } else {
                        for (int slot = 0, max = iinventory.getContainerSize(); slot < max; ++slot) {
                            ItemStack item = iinventory.getItem(slot);
                            if (item.isEmpty() || !canTakeItemFromContainer(hopper, iinventory, item, slot, enumdirection)) {
                                continue;
                            }
                            if (hopperPull(world, hopper, iinventory, item, slot)) {
                                return true;
                            }
                        }
                        return false;
                    }
                    // Paper end - Perf: Optimize Hoppers
        """);
        source.insert("before HopperBlockEntity/a(Hopper, Container, int, Direction, Level)", """
            @io.papermc.paper.annotation.DoNotUse // Paper - method unused as logic is inlined above
        """);
        source.replace("before HopperBlockEntity/a(Hopper, Container, int, Direction, Level)/conditional_and", "after HopperBlockEntity/a(Hopper, Container, int, Direction, Level)/oitemstack", """
                // Paper start - Perf: Optimize Hoppers; replace pull logic; MAKE SURE TO CHECK FOR DIFFS WHEN UPDATING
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
        source.insert("before HopperBlockEntity/getItemsAtAndAbove(Level, Hopper)", """
            // Paper start - Perf: Optimize Hoppers
            static final AABB HOPPER_ITEM_SUCK_OVERALL = Hopper.SUCK.bounds();
            static final AABB[] HOPPER_ITEM_SUCK_INDIVIDUAL = Hopper.SUCK.toAabbs().toArray(new AABB[0]);
            // Paper end - Perf: Optimize Hoppers

        """);
        source.replace("head HopperBlockEntity/getItemsAtAndAbove(Level, Hopper)", "tail HopperBlockEntity/getItemsAtAndAbove(Level, Hopper)", """
                // Paper start - Perf: Optimize Hoppers
                // eliminate multiple getEntitiesOfClass() but maintain the voxelshape collision by moving
                // the individual AABB checks into the predicate
                final double shiftX = hopper.getLevelX() - 0.5D;
                final double shiftY = hopper.getLevelY() - 0.5D;
                final double shiftZ = hopper.getLevelZ() - 0.5D;
                return world.getEntitiesOfClass(ItemEntity.class, HOPPER_ITEM_SUCK_OVERALL.move(shiftX, shiftY, shiftZ), (final Entity entity) -> {
                    if (!entity.isAlive()) { // EntitySelector.ENTITY_STILL_ALIVE
                        return false;
                    }

                    for (final AABB aabb : HOPPER_ITEM_SUCK_INDIVIDUAL) {
                        if (aabb.move(shiftX, shiftY, shiftZ).intersects(entity.getBoundingBox())) {
                            return true;
                        }
                    }

                    return false;
                });
                // Paper end - Perf: Optimize Hoppers
        """);
        source.replace("after HopperBlockEntity/getContainerAt(Level, BlockPos)/pos", "tail HopperBlockEntity/getContainerAt(Level, BlockPos)", """
                return HopperBlockEntity.getContainerAt(world, (double) pos.getX() + 0.5D, (double) pos.getY() + 0.5D, (double) pos.getZ() + 0.5D, true); // Paper - Perf: Optimize Hoppers
        """);
        source.insert("after HopperBlockEntity/getContainerAt(Level, double, double, double)/x", """
                // Paper start - Perf: Optimize Hoppers
                return HopperBlockEntity.getContainerAt(world, x, y, z, false);
            }
            @Nullable
            private static Container getContainerAt(Level world, double x, double y, double z, final boolean optimizeEntities) {
                // Paper end - Perf: Optimize Hoppers
        """);
        source.replace("before HopperBlockEntity/getContainerAt(Level, double, double, double)/equal_to", "after HopperBlockEntity/getContainerAt(Level, double, double, double)/list", """
                if (object == null && (!optimizeEntities || !world.paperConfig().hopper.ignoreOccludingBlocks || !iblockdata.getBukkitMaterial().isOccluding())) { // Paper - Perf: Optimize Hoppers
                    List<Entity> list = world.getEntitiesOfClass((Class)Container.class, new AABB(x - 0.5D, y - 0.5D, z - 0.5D, x + 0.5D, y + 0.5D, z + 0.5D), EntitySelector.CONTAINER_ENTITY_SELECTOR); // Paper - Perf: Optimize Hoppers
        """);
        source.replace("head HopperBlockEntity/canMergeItems(ItemStack, ItemStack)", "tail HopperBlockEntity/canMergeItems(ItemStack, ItemStack)", """
                return first.getCount() < first.getMaxStackSize() && first.is(second.getItem()) && first.getDamageValue() == second.getDamageValue() && ((first.isEmpty() && second.isEmpty()) || java.util.Objects.equals(first.getTag(), second.getTag())); // Paper - Perf: Optimize Hoppers; used to return true for full itemstacks?!
        """);
    }
}
