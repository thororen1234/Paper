package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class HopperBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after access function", "after access Collectors", "");
        source.replace("after access Shapes", "after access Bukkit", "");
        source.insert("after HopperBlockEntity/inventoryFull()", """
            // Paper start - Optimize Hoppers
            private static boolean skipPullModeEventFire = false;
            private static boolean skipPushModeEventFire = false;
            public static boolean skipHopperEvents = false;

            private static boolean hopperPush(Level level, BlockPos pos, Container destination, Direction enumdirection, HopperBlockEntity hopper) {
                skipPushModeEventFire = skipHopperEvents;
                boolean foundItem = false;
                for (int i = 0; i < hopper.getContainerSize(); ++i) {
                    ItemStack item = hopper.getItem(i);
                    if (!item.isEmpty()) {
                        foundItem = true;
                        ItemStack origItemStack = item;
                        ItemStack itemstack = origItemStack;

                        final int origCount = origItemStack.getCount();
                        final int moved = Math.min(level.spigotConfig.hopperAmount, origCount);
                        origItemStack.setCount(moved);

                        // We only need to fire the event once to give protection plugins a chance to cancel this event
                        // Because nothing uses getItem, every event call should end up the same result.
                        if (!skipPushModeEventFire) {
                            itemstack = callPushMoveEvent(destination, itemstack, hopper);
                            if (itemstack == null) { // cancelled
                                origItemStack.setCount(origCount);
                                return false;
                            }
                        }
                        final ItemStack itemstack2 = addItem(hopper, destination, itemstack, enumdirection);
                        final int remaining = itemstack2.getCount();
                        if (remaining != moved) {
                            origItemStack = origItemStack.cloneItemStack(true);
                            origItemStack.setCount(origCount);
                            if (!origItemStack.isEmpty()) {
                                origItemStack.setCount(origCount - moved + remaining);
                            }
                            hopper.setItem(i, origItemStack);
                            destination.setChanged();
                            return true;
                        }
                        origItemStack.setCount(origCount);
                    }
                }
                if (foundItem && level.paperConfig.cooldownHopperWhenFull) { // Inventory was full - cooldown
                    hopper.setCooldown(level.spigotConfig.hopperTransfer);
                }
                return false;
            }

            private static boolean hopperPull(Level level, Hopper ihopper, Container iinventory, ItemStack origItemStack, int i) {
                ItemStack itemstack = origItemStack;
                final int origCount = origItemStack.getCount();
                final int moved = Math.min(level.spigotConfig.hopperAmount, origCount);
                itemstack.setCount(moved);

                if (!skipPullModeEventFire) {
                    itemstack = callPullMoveEvent(ihopper, iinventory, itemstack);
                    if (itemstack == null) { // cancelled
                        origItemStack.setCount(origCount);
                        // Drastically improve performance by returning true.
                        // No plugin could of relied on the behavior of false as the other call
                        // site for IMIE did not exhibit the same behavior
                        return true;
                    }
                }

                final ItemStack itemstack2 = addItem(iinventory, ihopper, itemstack, null);
                final int remaining = itemstack2.getCount();
                if (remaining != moved) {
                    origItemStack = origItemStack.cloneItemStack(true);
                    origItemStack.setCount(origCount);
                    if (!origItemStack.isEmpty()) {
                        origItemStack.setCount(origCount - moved + remaining);
                    }
                    IGNORE_TILE_UPDATES = true;
                    iinventory.setItem(i, origItemStack);
                    IGNORE_TILE_UPDATES = false;
                    iinventory.setChanged();
                    return true;
                }
                origItemStack.setCount(origCount);

                if (level.paperConfig.cooldownHopperWhenFull) {
                    cooldownHopper(ihopper);
                }

                return false;
            }

            private static ItemStack callPushMoveEvent(Container iinventory, ItemStack itemstack, HopperBlockEntity hopper) {
                Inventory destinationInventory = getInventory(iinventory);
                InventoryMoveItemEvent event = new InventoryMoveItemEvent(hopper.getOwner(false).getInventory(),
                    CraftItemStack.asCraftMirror(itemstack), destinationInventory, true);
                boolean result = event.callEvent();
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

            private static ItemStack callPullMoveEvent(Hopper hopper, Container iinventory, ItemStack itemstack) {
                Inventory sourceInventory = getInventory(iinventory);
                Inventory destination = getInventory(hopper);

                InventoryMoveItemEvent event = new InventoryMoveItemEvent(sourceInventory,
                    // Mirror is safe as we no plugins ever use this item
                    CraftItemStack.asCraftMirror(itemstack), destination, false);
                boolean result = event.callEvent();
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

            private static Inventory getInventory(Container iinventory) {
                Inventory sourceInventory;// Have to special case large chests as they work oddly
                if (iinventory instanceof CompoundContainer) {
                    sourceInventory = new org.bukkit.craftbukkit.inventory.CraftInventoryDoubleChest((CompoundContainer) iinventory);
                } else if (iinventory instanceof BlockEntity) {
                    sourceInventory = ((BlockEntity) iinventory).getOwner(false).getInventory();
                } else {
                    sourceInventory = iinventory.getOwner().getInventory();
                }
                return sourceInventory;
            }

            private static void cooldownHopper(Hopper hopper) {
                if (hopper instanceof HopperBlockEntity blockEntity) {
                    blockEntity.setCooldown(blockEntity.getLevel().spigotConfig.hopperTransfer);
                } else if (hopper instanceof MinecartHopper blockEntity) {
                    blockEntity.setCooldown(blockEntity.getLevel().spigotConfig.hopperTransfer / 2);
                }
            }
            // Paper end
        """);
        source.insert("before HopperBlockEntity/ejectItems(Level, BlockPos, BlockState, Container, HopperBlockEntity)/i", """
                        return hopperPush(world, blockposition, iinventory1, enumdirection, hopper); /* // Paper - disable rest
        """);
        source.replace("before HopperBlockEntity/ejectItems(Level, BlockPos, BlockState, Container, HopperBlockEntity)/return [5/5]", "tail HopperBlockEntity/ejectItems(Level, BlockPos, BlockState, Container, HopperBlockEntity)/block [5/11]", """
                        return false;*/ // Paper - end commenting out replaced block for Hopper Optimizations
        """);
        source.replace("head HopperBlockEntity/isFullContainer(Container, Direction)", "tail HopperBlockEntity/isFullContainer(Container, Direction)", """
                return allMatch(inventory, direction, STACK_SIZE_TEST); // Paper - no streams
        """);
        source.replace("head HopperBlockEntity/isEmptyContainer(Container, Direction)", "tail HopperBlockEntity/isEmptyContainer(Container, Direction)", """
                // Paper start
                return allMatch(inv, facing, IS_EMPTY_TEST);
        """);
        source.insert("after HopperBlockEntity/isEmptyContainer(Container, Direction)", """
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
        source.replace("before HopperBlockEntity/suckInItems(Level, Hopper)/i", "after HopperBlockEntity/suckInItems(Level, Hopper)/call a", """
                    // Paper start - optimize hoppers and remove streams
                    skipPullModeEventFire = skipHopperEvents;
                    return !HopperBlockEntity.isEmptyContainer(iinventory, enumdirection) && anyMatch(iinventory, enumdirection, (item, i) -> {
                        // Logic copied from below to avoid extra getItem calls
                        if (!item.isEmpty() && canTakeItemFromContainer(iinventory, item, i, enumdirection)) {
                            return hopperPull(world, hopper, iinventory, item, i);
                        } else {
                            return false;
                        }
                        // Paper end
        """);
        source.insert("before HopperBlockEntity/a(Hopper, Container, int, Direction, Level)", """
            // Paper - method unused as logic is inlined above
        """);
        source.replace("before HopperBlockEntity/a(Hopper, Container, int, Direction, Level)/conditional_and", "before HopperBlockEntity/a(Hopper, Container, int, Direction, Level)/call copy", """
                if (!itemstack.isEmpty() && HopperBlockEntity.canTakeItemFromContainer(iinventory, itemstack, i, enumdirection)) { // If this logic changes, update above. this is left inused incase reflective plugins
                    return hopperPull(world, ihopper, iinventory, itemstack, i); /* // Paper - disable rest
        """);
        source.replace("after HopperBlockEntity/a(Hopper, Container, int, Direction, Level)/minus", "tail HopperBlockEntity/a(Hopper, Container, int, Direction, Level)/block [2/8]", """
                    iinventory.setItem(i, itemstack1);*/ // Paper - end commenting out replaced block for Hopper Optimizations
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
                        IGNORE_TILE_UPDATES = true; // Paper
        """);
        source.replace("after HopperBlockEntity/tryMoveInItem(Container, Container, ItemStack, int, Direction)/call setItem", "after HopperBlockEntity/tryMoveInItem(Container, Container, ItemStack, int, Direction)/access EMPTY", """
                        IGNORE_TILE_UPDATES = false; // Paper
                        stack = leftover; // Paper
        """);
        source.replace("HopperBlockEntity/tryMoveInItem(Container, Container, ItemStack, int, Direction)/j", """
                        int j = Math.min(stack.getMaxStackSize(), to.getMaxStackSize()) - itemstack1.getCount(); // Paper
        """);
        source.replace("head HopperBlockEntity/getItemsAtAndAbove(Level, Hopper)", "tail HopperBlockEntity/getItemsAtAndAbove(Level, Hopper)", """
                // Paper start - Optimize item suck in. remove streams, restore 1.12 checks. Seriously checking the bowl?!
                double d0 = hopper.getLevelX();
                double d1 = hopper.getLevelY();
                double d2 = hopper.getLevelZ();
                AABB bb = new AABB(d0 - 0.5D, d1, d2 - 0.5D, d0 + 0.5D, d1 + 1.5D, d2 + 0.5D);
                return world.getEntitiesOfClass(ItemEntity.class, bb, Entity::isAlive);
                // Paper end
        """);
        source.replace("after HopperBlockEntity/getContainerAt(Level, BlockPos)/pos", "tail HopperBlockEntity/getContainerAt(Level, BlockPos)", """
                return HopperBlockEntity.getContainerAt(world, (double) pos.getX() + 0.5D, (double) pos.getY() + 0.5D, (double) pos.getZ() + 0.5D, true); // Paper
        """);
        source.insert("before HopperBlockEntity/getContainerAt(Level, double, double, double)", """
            public static Container getContainerAt(Level world, double x, double y, double z) { return getContainerAt(world, x, y, z, false); } // Paper - overload to default false
        """);
        source.replace("head HopperBlockEntity/getContainerAt(Level, double, double, double)", "after HopperBlockEntity/getContainerAt(Level, double, double, double)/x", """
            private static Container getContainerAt(Level world, double x, double y, double z, boolean optimizeEntities) {
        """);
        source.replace("before HopperBlockEntity/getContainerAt(Level, double, double, double)/equal_to", "before HopperBlockEntity/getContainerAt(Level, double, double, double)/list", """
                if (object == null && (!optimizeEntities || !world.paperConfig.hoppersIgnoreOccludingBlocks || !org.bukkit.craftbukkit.util.CraftMagicNumbers.getMaterial(block).isOccluding())) { // Paper
        """);
    }
}
