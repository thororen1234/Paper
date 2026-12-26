package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class HopperBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before HopperBlockEntity/<init>(BlockPos, BlockState)", """
            // CraftBukkit start - add fields and methods
            public List<org.bukkit.entity.HumanEntity> transaction = new java.util.ArrayList<>();
            private int maxStack = MAX_STACK;

            public List<ItemStack> getContents() {
                return this.items;
            }

            public void onOpen(org.bukkit.craftbukkit.entity.CraftHumanEntity player) {
                this.transaction.add(player);
            }

            public void onClose(org.bukkit.craftbukkit.entity.CraftHumanEntity player) {
                this.transaction.remove(player);
            }

            public java.util.List<org.bukkit.entity.HumanEntity> getViewers() {
                return this.transaction;
            }

            @Override
            public int getMaxStackSize() {
                return this.maxStack;
            }

            public void setMaxStackSize(int size) {
                this.maxStack = size;
            }
            // CraftBukkit end


        """);
        source.replace("HopperBlockEntity/pushItemsTick(Level, BlockPos, BlockState, HopperBlockEntity)/use pos", """
                    // Spigot start
                    boolean result = tryMoveItems(level, pos, state, blockEntity, () -> {
                        return suckInItems(level, blockEntity);
                    });
                    if (!result && blockEntity.level.spigotConfig.hopperCheck > 1) {
                        blockEntity.setCooldown(blockEntity.level.spigotConfig.hopperCheck);
                    }
                    // Spigot end
        """);
        source.insert("before HopperBlockEntity/tryMoveItems(Level, BlockPos, BlockState, HopperBlockEntity, BooleanSupplier)", """
            // Paper start - Perf: Optimize Hoppers
            private static final int HOPPER_EMPTY = 0;
            private static final int HOPPER_HAS_ITEMS = 1;
            private static final int HOPPER_IS_FULL = 2;

            private static int getFullState(final HopperBlockEntity hopper) {
                hopper.unpackLootTable(null);

                final List<ItemStack> hopperItems = hopper.items;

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
        source.replace("HopperBlockEntity/tryMoveItems(Level, BlockPos, BlockState, HopperBlockEntity, BooleanSupplier)/call isEmpty", """
                        final int fullState = getFullState(blockEntity); // Paper - Perf: Optimize Hoppers
                        if (fullState != HOPPER_EMPTY) { // Paper - Perf: Optimize Hoppers
        """);
        source.replace("before HopperBlockEntity/tryMoveItems(Level, BlockPos, BlockState, HopperBlockEntity, BooleanSupplier)/call inventoryFull", "after HopperBlockEntity/tryMoveItems(Level, BlockPos, BlockState, HopperBlockEntity, BooleanSupplier)/or_assignment", """
                        if (fullState != HOPPER_IS_FULL || flag) { // Paper - Perf: Optimize Hoppers
                            flag |= validator.getAsBoolean(); // Paper - note: this is not a validator, it's what adds/sucks in items
        """);
        source.replace("HopperBlockEntity/tryMoveItems(Level, BlockPos, BlockState, HopperBlockEntity, BooleanSupplier)/int_literal", """
                            blockEntity.setCooldown(level.spigotConfig.hopperTransfer); // Spigot
        """);
        source.insert("before HopperBlockEntity/ejectItems(Level, BlockPos, HopperBlockEntity)", """
            // Paper start - Perf: Optimize Hoppers
            public static boolean skipHopperEvents;
            private static boolean skipPullModeEventFire;
            private static boolean skipPushModeEventFire;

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
                        // No plugin could have relied on the behavior of false as the other call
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

                    ignoreBlockEntityUpdates = true;
                    container.setItem(i, origItemStack);
                    ignoreBlockEntityUpdates = false;
                    container.setChanged();
                    return true;
                }
                origItemStack.setCount(originalItemCount);

                if (level.paperConfig().hopper.cooldownWhenFull) {
                    applyCooldown(hopper);
                }

                return false;
            }

            @Nullable
            private static ItemStack callPushMoveEvent(Container destination, ItemStack itemStack, HopperBlockEntity hopper) {
                final org.bukkit.inventory.Inventory destinationInventory = getInventory(destination);
                final io.papermc.paper.event.inventory.PaperInventoryMoveItemEvent event = new io.papermc.paper.event.inventory.PaperInventoryMoveItemEvent(
                    hopper.getOwner(false).getInventory(),
                    org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemStack),
                    destinationInventory,
                    true
                );
                final boolean result = event.callEvent();
                if (!event.calledGetItem && !event.calledSetItem) {
                    skipPushModeEventFire = true;
                }
                if (!result) {
                    applyCooldown(hopper);
                    return null;
                }

                if (event.calledSetItem) {
                    return org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem());
                } else {
                    return itemStack;
                }
            }

            @Nullable
            private static ItemStack callPullMoveEvent(final Hopper hopper, final Container container, final ItemStack itemstack) {
                final org.bukkit.inventory.Inventory sourceInventory = getInventory(container);
                final org.bukkit.inventory.Inventory destination = getInventory(hopper);

                // Mirror is safe as no plugins ever use this item
                final io.papermc.paper.event.inventory.PaperInventoryMoveItemEvent event = new io.papermc.paper.event.inventory.PaperInventoryMoveItemEvent(sourceInventory, org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemstack), destination, false);
                final boolean result = event.callEvent();
                if (!event.calledGetItem && !event.calledSetItem) {
                    skipPullModeEventFire = true;
                }
                if (!result) {
                    applyCooldown(hopper);
                    return null;
                }

                if (event.calledSetItem) {
                    return org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem());
                } else {
                    return itemstack;
                }
            }

            private static org.bukkit.inventory.Inventory getInventory(final Container container) {
                final org.bukkit.inventory.Inventory sourceInventory;
                if (container instanceof net.minecraft.world.CompoundContainer compoundContainer) {
                    // Have to special-case large chests as they work oddly
                    sourceInventory = new org.bukkit.craftbukkit.inventory.CraftInventoryDoubleChest(compoundContainer);
                } else if (container instanceof BlockEntity blockEntity) {
                    sourceInventory = blockEntity.getOwner(false).getInventory();
                } else if (container.getOwner() != null) {
                    sourceInventory = container.getOwner().getInventory();
                } else {
                    sourceInventory = new org.bukkit.craftbukkit.inventory.CraftInventory(container);
                }
                return sourceInventory;
            }

            private static void applyCooldown(final Hopper hopper) {
                if (hopper instanceof HopperBlockEntity blockEntity && blockEntity.getLevel() != null) {
                    blockEntity.setCooldown(blockEntity.getLevel().spigotConfig.hopperTransfer);
                }
            }

            private static boolean allMatch(Container container, Direction direction, java.util.function.BiPredicate<ItemStack, Integer> test) {
                if (container instanceof WorldlyContainer) {
                    for (int slot : ((WorldlyContainer) container).getSlotsForFace(direction)) {
                        if (!test.test(container.getItem(slot), slot)) {
                            return false;
                        }
                    }
                } else {
                    int size = container.getContainerSize();
                    for (int slot = 0; slot < size; slot++) {
                        if (!test.test(container.getItem(slot), slot)) {
                            return false;
                        }
                    }
                }
                return true;
            }

            private static boolean anyMatch(Container container, Direction direction, java.util.function.BiPredicate<ItemStack, Integer> test) {
                if (container instanceof WorldlyContainer) {
                    for (int slot : ((WorldlyContainer) container).getSlotsForFace(direction)) {
                        if (test.test(container.getItem(slot), slot)) {
                            return true;
                        }
                    }
                } else {
                    int size = container.getContainerSize();
                    for (int slot = 0; slot < size; slot++) {
                        if (test.test(container.getItem(slot), slot)) {
                            return true;
                        }
                    }
                }
                return true;
            }
            private static final java.util.function.BiPredicate<ItemStack, Integer> STACK_SIZE_TEST = (itemStack, i) -> itemStack.getCount() >= itemStack.getMaxStackSize();
            private static final java.util.function.BiPredicate<ItemStack, Integer> IS_EMPTY_TEST = (itemStack, i) -> itemStack.isEmpty();
            // Paper end - Perf: Optimize Hoppers

        """);
        source.replace("before HopperBlockEntity/ejectItems(Level, BlockPos, HopperBlockEntity)/i", "tail HopperBlockEntity/ejectItems(Level, BlockPos, HopperBlockEntity)/block [5/9]", """
                        // Paper start - Perf: Optimize Hoppers
                        return hopperPush(level, attachedContainer, opposite, blockEntity);
                        //for (int i = 0; i < blockEntity.getContainerSize(); i++) {
                        //    ItemStack item = blockEntity.getItem(i);
                        //    if (!item.isEmpty()) {
                        //        int count = item.getCount();
                        //        // CraftBukkit start - Call event when pushing items into other inventories
                        //        ItemStack original = item.copy();
                        //        org.bukkit.craftbukkit.inventory.CraftItemStack oitemstack = org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(
                        //            blockEntity.removeItem(i, level.spigotConfig.hopperAmount)
                        //        ); // Spigot

                        //        org.bukkit.inventory.Inventory destinationInventory;
                        //        // Have to special case large chests as they work oddly
                        //        if (attachedContainer instanceof final net.minecraft.world.CompoundContainer compoundContainer) {
                        //            destinationInventory = new org.bukkit.craftbukkit.inventory.CraftInventoryDoubleChest(compoundContainer);
                        //        } else if (attachedContainer.getOwner() != null) {
                        //            destinationInventory = attachedContainer.getOwner().getInventory();
                        //        } else {
                        //            destinationInventory = new org.bukkit.craftbukkit.inventory.CraftInventory(attachedContainer);
                        //        }

                        //        org.bukkit.event.inventory.InventoryMoveItemEvent event = new org.bukkit.event.inventory.InventoryMoveItemEvent(
                        //            blockEntity.getOwner().getInventory(),
                        //            oitemstack,
                        //            destinationInventory,
                        //            true
                        //        );
                        //        if (!event.callEvent()) {
                        //            blockEntity.setItem(i, original);
                        //            blockEntity.setCooldown(level.spigotConfig.hopperTransfer); // Delay hopper checks // Spigot
                        //            return false;
                        //        }
                        //        int origCount = event.getItem().getAmount(); // Spigot
                        //        ItemStack itemStack = HopperBlockEntity.addItem(blockEntity, attachedContainer, org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem()), opposite);
                        //        // CraftBukkit end

                        //        if (itemStack.isEmpty()) {
                        //            attachedContainer.setChanged();
                        //            return true;
                        //        }

                        //        item.setCount(count);
                        //        // Spigot start
                        //        item.shrink(origCount - itemStack.getCount());
                        //        if (count <= level.spigotConfig.hopperAmount) {
                        //            // Spigot end
                        //            blockEntity.setItem(i, item);
                        //        }
                        //    }
                        //}

                        //return false;
                        // Paper end - Perf: Optimize Hoppers
        """);
        source.insert("after HopperBlockEntity/suckInItems(Level, Hopper)/direction", """
                    skipPullModeEventFire = skipHopperEvents; // Paper - Perf: Optimize Hoppers
        """);
        source.replace("HopperBlockEntity/suckInItems(Level, Hopper)/use i", """
                        if (tryTakeInItemFromSlot(hopper, sourceContainer, i, direction, level)) { // Spigot
        """);
        source.replace("before HopperBlockEntity/tryTakeInItemFromSlot(Hopper, Container, int, Direction)", "after HopperBlockEntity/tryTakeInItemFromSlot(Hopper, Container, int, Direction)/slot", """
            private static boolean tryTakeInItemFromSlot(Hopper hopper, Container container, int slot, Direction direction, Level level) { // Spigot
        """);
        source.replace("before HopperBlockEntity/tryTakeInItemFromSlot(Hopper, Container, int, Direction)/count", "after HopperBlockEntity/tryTakeInItemFromSlot(Hopper, Container, int, Direction)/if [3/3]", """
                    // Paper start - Perf: Optimize Hoppers
                    return hopperPull(level, hopper, container, item, slot);
                    //int count = item.getCount();
                    //// CraftBukkit start - Call event on collection of items from inventories into the hopper
                    //ItemStack original = item.copy();
                    //org.bukkit.craftbukkit.inventory.CraftItemStack oitemstack = org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(
                    //    container.removeItem(slot, level.spigotConfig.hopperAmount) // Spigot
                    //);

                    //org.bukkit.inventory.Inventory sourceInventory;
                    //// Have to special case large chests as they work oddly
                    //if (container instanceof final net.minecraft.world.CompoundContainer compoundContainer) {
                    //    sourceInventory = new org.bukkit.craftbukkit.inventory.CraftInventoryDoubleChest(compoundContainer);
                    //} else if (container.getOwner() != null) {
                    //    sourceInventory = container.getOwner().getInventory();
                    //} else {
                    //    sourceInventory = new org.bukkit.craftbukkit.inventory.CraftInventory(container);
                    //}

                    //org.bukkit.event.inventory.InventoryMoveItemEvent event = new org.bukkit.event.inventory.InventoryMoveItemEvent(
                    //    sourceInventory,
                    //    oitemstack,
                    //    hopper.getOwner().getInventory(),
                    //    false
                    //);

                    //if (!event.callEvent()) {
                    //    container.setItem(slot, original);

                    //    if (hopper instanceof final HopperBlockEntity hopperBlockEntity) {
                    //        hopperBlockEntity.setCooldown(level.spigotConfig.hopperTransfer); // Spigot
                    //    }

                    //    return false;
                    //}
                    //int origCount = event.getItem().getAmount(); // Spigot
                    //ItemStack itemStack = HopperBlockEntity.addItem(container, hopper, org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem()), null);
                    //// CraftBukkit end

                    //if (itemStack.isEmpty()) {
                    //    container.setChanged();
                    //    return true;
                    //}

                    //item.setCount(count);
                    //// Spigot start
                    //item.shrink(origCount - itemStack.getCount());
                    //if (count <= level.spigotConfig.hopperAmount) {
                    //    // Spigot end
                    //    container.setItem(slot, item);
                    //}
                    // Paper end - Perf: Optimize Hoppers
        """);
        source.insert("before HopperBlockEntity/addItem(Container, ItemEntity)/call copy", """
                // CraftBukkit start
                if (org.bukkit.event.inventory.InventoryPickupItemEvent.getHandlerList().getRegisteredListeners().length > 0) { // Paper - optimize hoppers
                org.bukkit.event.inventory.InventoryPickupItemEvent event = new org.bukkit.event.inventory.InventoryPickupItemEvent(
                    getInventory(container), (org.bukkit.entity.Item) item.getBukkitEntity() // Paper - Perf: Optimize Hoppers; use getInventory() to avoid snapshot creation
                );
                if (!event.callEvent()) {
                    return false;
                }
                // CraftBukkit end
                } // Paper - Perf: Optimize Hoppers
        """);
        source.replace("HopperBlockEntity/addItem(Container, ItemEntity)/call discard", """
                    item.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.PICKUP); // CraftBukkit - add Bukkit remove cause
        """);
        source.insert("before HopperBlockEntity/tryMoveInItem(Container, Container, ItemStack, int, Direction)/call setItem", """
                        // Spigot start - SPIGOT-6693, SimpleContainer#setItem
                        ItemStack leftover = ItemStack.EMPTY; // Paper - Make hoppers respect inventory max stack size
                        if (!stack.isEmpty() && stack.getCount() > destination.getMaxStackSize()) {
                            leftover = stack; // Paper - Make hoppers respect inventory max stack size
                            stack = stack.split(destination.getMaxStackSize());
                        }
                        // Spigot end
                        ignoreBlockEntityUpdates = true; // Paper - Perf: Optimize Hoppers
        """);
        source.replace("HopperBlockEntity/tryMoveInItem(Container, Container, ItemStack, int, Direction)/access EMPTY", """
                        ignoreBlockEntityUpdates = false; // Paper - Perf: Optimize Hoppers
                        stack = leftover; // Paper - Make hoppers respect inventory max stack size
        """);
        source.replace("HopperBlockEntity/tryMoveInItem(Container, Container, ItemStack, int, Direction)/i", """
                        int i = Math.min(stack.getMaxStackSize(), destination.getMaxStackSize()) - item.getCount(); // Paper - Make hoppers respect inventory max stack size
        """);
        source.replace("HopperBlockEntity/tryMoveInItem(Container, Container, ItemStack, int, Direction)/call setCooldown", """
                            hopperBlockEntity.setCooldown(hopperBlockEntity.level.spigotConfig.hopperTransfer - min); // Spigot
        """);
        source.insert("before HopperBlockEntity/getAttachedContainer(Level, BlockPos, HopperBlockEntity)", """
            // CraftBukkit start
            @Nullable
            private static Container runHopperInventorySearchEvent(
                Container container,
                org.bukkit.craftbukkit.block.CraftBlock hopper,
                org.bukkit.craftbukkit.block.CraftBlock searchLocation,
                org.bukkit.event.inventory.HopperInventorySearchEvent.ContainerType containerType
            ) {
                org.bukkit.event.inventory.HopperInventorySearchEvent event = new org.bukkit.event.inventory.HopperInventorySearchEvent(
                    (container != null) ? new org.bukkit.craftbukkit.inventory.CraftInventory(container) : null,
                    containerType,
                    hopper,
                    searchLocation
                );
                event.callEvent();
                return (event.getInventory() != null) ? ((org.bukkit.craftbukkit.inventory.CraftInventory) event.getInventory()).getInventory() : null;
            }
            // CraftBukkit end

        """);
        source.replace("head HopperBlockEntity/getAttachedContainer(Level, BlockPos, HopperBlockEntity)/block", "tail HopperBlockEntity/getAttachedContainer(Level, BlockPos, HopperBlockEntity)", """
                // CraftBukkit start
                BlockPos searchPosition = pos.relative(blockEntity.facing);
                Container inventory = getContainerAt(level, searchPosition);

                org.bukkit.craftbukkit.block.CraftBlock hopper = org.bukkit.craftbukkit.block.CraftBlock.at(level, pos);
                org.bukkit.craftbukkit.block.CraftBlock searchBlock = org.bukkit.craftbukkit.block.CraftBlock.at(level, searchPosition);
                return HopperBlockEntity.runHopperInventorySearchEvent(
                    inventory,
                    hopper,
                    searchBlock,
                    org.bukkit.event.inventory.HopperInventorySearchEvent.ContainerType.DESTINATION
                );
                // CraftBukkit end
        """);
        source.replace("head HopperBlockEntity/getSourceContainer(Level, Hopper, BlockPos, BlockState)/block", "tail HopperBlockEntity/getSourceContainer(Level, Hopper, BlockPos, BlockState)", """
                // CraftBukkit start
                final Container inventory = HopperBlockEntity.getContainerAt(level, pos, state, hopper.getLevelX(), hopper.getLevelY() + 1.0D, hopper.getLevelZ());

                final BlockPos blockPosition = BlockPos.containing(hopper.getLevelX(), hopper.getLevelY(), hopper.getLevelZ());
                org.bukkit.craftbukkit.block.CraftBlock hopperBlock = org.bukkit.craftbukkit.block.CraftBlock.at(level, blockPosition);
                org.bukkit.craftbukkit.block.CraftBlock containerBlock = org.bukkit.craftbukkit.block.CraftBlock.at(level, blockPosition.above());
                return HopperBlockEntity.runHopperInventorySearchEvent(
                    inventory,
                    hopperBlock,
                    containerBlock,
                    org.bukkit.event.inventory.HopperInventorySearchEvent.ContainerType.SOURCE
                );
                // CraftBukkit end
        """);
        source.replace("head HopperBlockEntity/getContainerAt(Level, BlockPos)/block", "tail HopperBlockEntity/getContainerAt(Level, BlockPos)", """
                return getContainerAt(level, pos, level.getBlockState(pos), pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, true); // Paper - Optimize hoppers
        """);
        source.insert("before HopperBlockEntity/getContainerAt(Level, BlockPos, BlockState, double, double, double)/use pos", """
                // Paper start - Perf: Optimize Hoppers
                return HopperBlockEntity.getContainerAt(level, pos, state, x, y, z, false);
            }
            @Nullable
            private static Container getContainerAt(Level level, BlockPos pos, BlockState state, double x, double y, double z, final boolean optimizeEntities) {
                // Paper end - Perf: Optimize Hoppers
        """);
        source.replace("before HopperBlockEntity/getContainerAt(Level, BlockPos, BlockState, double, double, double)/if", "after HopperBlockEntity/getContainerAt(Level, BlockPos, BlockState, double, double, double)/equal_to", """
                if (blockContainer == null && (!optimizeEntities || !level.paperConfig().hopper.ignoreOccludingBlocks || !state.getBukkitMaterial().isOccluding())) { // Paper - Perf: Optimize Hoppers
        """);
        source.insert("before HopperBlockEntity/getBlockContainer(Level, BlockPos, BlockState)/use Block", """
                if (!level.spigotConfig.hopperCanLoadChunks && !level.hasChunkAt(pos)) return null; // Spigot
        """);
        source.replace("head HopperBlockEntity/getEntityContainer(Level, double, double, double)/block", "after HopperBlockEntity/getEntityContainer(Level, double, double, double)/plus", """
                List<Entity> entities = level.getEntitiesOfClass(
                    (Class) Container.class, new AABB(x - 0.5, y - 0.5, z - 0.5, x + 0.5, y + 0.5, z + 0.5), EntitySelector.CONTAINER_ENTITY_SELECTOR // Paper - Perf: Optimize hoppers
        """);
        source.replace("head HopperBlockEntity/canMergeItems(ItemStack, ItemStack)", "tail HopperBlockEntity/canMergeItems(ItemStack, ItemStack)", """
                return stack1.getCount() < stack1.getMaxStackSize() && ItemStack.isSameItemSameComponents(stack1, stack2); // Paper - Perf: Optimize Hoppers; used to return true for full itemstacks?!
        """);
    }
}
