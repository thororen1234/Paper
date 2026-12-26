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

            @Override
            public List<ItemStack> getContents() {
                return this.items;
            }

            @Override
            public void onOpen(org.bukkit.craftbukkit.entity.CraftHumanEntity player) {
                this.transaction.add(player);
            }

            @Override
            public void onClose(org.bukkit.craftbukkit.entity.CraftHumanEntity player) {
                this.transaction.remove(player);
            }

            @Override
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
        if (source.version().equals("26.3")) {
            source.replace("HopperBlockEntity/pushItemsTick(Level, BlockPos, BlockState, HopperBlockEntity)/call suckInItems", """
                        // Spigot start
                        boolean result = tryMoveItems(level, pos, state, entity, () -> suckInItems(level, entity));
                        if (!result && entity.level.spigotConfig.hopperCheck > 1) {
                            entity.setCooldown(entity.level.spigotConfig.hopperCheck);
                        }
                        // Spigot end
            """);
        } else {
            source.replace("HopperBlockEntity/pushItemsTick(Level, BlockPos, BlockState, HopperBlockEntity)/call suckInItems", """
                        // Spigot start
                        boolean result = tryMoveItems(level, pos, state, entity, () -> suckInItems(level, entity));
                        if (!result && entity.level.paperConfig().tickRates.hopperCheck > 1) {
                            entity.setCooldown(entity.level.paperConfig().tickRates.hopperCheck);
                        }
                        // Spigot end
            """);
        }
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
                    final int fullState = getFullState(entity); // Paper - Perf: Optimize Hoppers
                    if (fullState != HOPPER_EMPTY) { // Paper - Perf: Optimize Hoppers
        """);
        source.replace("HopperBlockEntity/tryMoveItems(Level, BlockPos, BlockState, HopperBlockEntity, BooleanSupplier)/call inventoryFull", """
                    if (changed || fullState != HOPPER_IS_FULL) { // Paper - Perf: Optimize Hoppers
        """);
        if (source.version().equals("26.3")) {
            source.replace("HopperBlockEntity/tryMoveItems(Level, BlockPos, BlockState, HopperBlockEntity, BooleanSupplier)/call setCooldown", """
                            entity.setCooldown(level.spigotConfig.hopperTransfer); // Spigot
            """);
            source.insert("before HopperBlockEntity/ejectItems(Level, BlockPos, HopperBlockEntity)", """
                // Paper start - Perf: Optimize Hoppers
                public static boolean skipHopperEvents;
                private static boolean skipPullModeEventFire;
                private static boolean skipPushModeEventFire;

                private static boolean hopperPush(final Level level, final Container destination, final Direction direction, final HopperBlockEntity hopper) {
                    skipPushModeEventFire = skipHopperEvents;
                    final long disallowedSlots = callPrepareTransferEvent(level, hopper, destination, true); // Paper - Add PrepareHopperTransferEvent
                    boolean foundItem = false;
                    for (int i = 0; i < hopper.getContainerSize(); ++i) {
                        if (isSlotDisallowed(disallowedSlots, i)) continue; // Paper - Add PrepareHopperTransferEvent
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

                    Container updatedContainer = container;
                    if (container instanceof net.minecraft.world.CompoundContainer compoundContainer) {
                        updatedContainer = i >= compoundContainer.container1.getContainerSize() ? compoundContainer.container2 : compoundContainer.container1;
                    }
                    updatedContainer.setChanged();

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
                        org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(itemStack),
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
                    final io.papermc.paper.event.inventory.PaperInventoryMoveItemEvent event = new io.papermc.paper.event.inventory.PaperInventoryMoveItemEvent(sourceInventory, org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(itemstack), destination, false);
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

                private static void applyCooldown(final Hopper hopper) {
                    if (hopper instanceof HopperBlockEntity blockEntity && blockEntity.getLevel() != null) {
                        blockEntity.setCooldown(blockEntity.getLevel().spigotConfig.hopperTransfer);
                    }
                }

                private static boolean allMatch(Container container, Direction direction, java.util.function.BiPredicate<ItemStack, Integer> test) {
                    if (container instanceof WorldlyContainer worldlyContainer) {
                        for (int slot : worldlyContainer.getSlotsForFace(direction)) {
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
                    if (container instanceof WorldlyContainer worldlyContainer) {
                        for (int slot : worldlyContainer.getSlotsForFace(direction)) {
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
                private static final java.util.function.BiPredicate<ItemStack, Integer> STACK_SIZE_TEST = (itemStack, _) -> itemStack.getCount() >= itemStack.getMaxStackSize();
                private static final java.util.function.BiPredicate<ItemStack, Integer> IS_EMPTY_TEST = (itemStack, _) -> itemStack.isEmpty();
                // Paper end - Perf: Optimize Hoppers

            """);
        } else {
            source.replace("HopperBlockEntity/tryMoveItems(Level, BlockPos, BlockState, HopperBlockEntity, BooleanSupplier)/call setCooldown", """
                            entity.setCooldown(level.paperConfig().tickRates.hopperTransfer); // Spigot
            """);
            source.insert("before HopperBlockEntity/ejectItems(Level, BlockPos, HopperBlockEntity)", """
                // Paper start - Perf: Optimize Hoppers
                public static boolean skipHopperEvents;
                private static boolean skipPullModeEventFire;
                private static boolean skipPushModeEventFire;

                private static boolean hopperPush(final Level level, final Container destination, final Direction direction, final HopperBlockEntity hopper) {
                    skipPushModeEventFire = skipHopperEvents;
                    final long disallowedSlots = callPrepareTransferEvent(level, hopper, destination, true); // Paper - Add PrepareHopperTransferEvent
                    boolean foundItem = false;
                    for (int i = 0; i < hopper.getContainerSize(); ++i) {
                        if (isSlotDisallowed(disallowedSlots, i)) continue; // Paper - Add PrepareHopperTransferEvent
                        final ItemStack item = hopper.getItem(i);
                        if (!item.isEmpty()) {
                            foundItem = true;
                            ItemStack origItemStack = item;
                            ItemStack movedItem = origItemStack;

                            final int originalItemCount = origItemStack.getCount();
                            final int movedItemCount = Math.min(level.paperConfig().hopper.amount, originalItemCount);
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
                        hopper.setCooldown(level.paperConfig().tickRates.hopperTransfer);
                    }
                    return false;
                }

                private static boolean hopperPull(final Level level, final Hopper hopper, final Container container, ItemStack origItemStack, final int i) {
                    ItemStack movedItem = origItemStack;
                    final int originalItemCount = origItemStack.getCount();
                    final int movedItemCount = Math.min(level.paperConfig().hopper.amount, originalItemCount);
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

                    Container updatedContainer = container;
                    if (container instanceof net.minecraft.world.CompoundContainer compoundContainer) {
                        updatedContainer = i >= compoundContainer.container1.getContainerSize() ? compoundContainer.container2 : compoundContainer.container1;
                    }
                    updatedContainer.setChanged();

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
                        org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(itemStack),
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
                    final io.papermc.paper.event.inventory.PaperInventoryMoveItemEvent event = new io.papermc.paper.event.inventory.PaperInventoryMoveItemEvent(sourceInventory, org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(itemstack), destination, false);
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

                private static void applyCooldown(final Hopper hopper) {
                    if (hopper instanceof HopperBlockEntity blockEntity && blockEntity.getLevel() != null) {
                        blockEntity.setCooldown(blockEntity.getLevel().paperConfig().tickRates.hopperTransfer);
                    }
                }

                private static boolean allMatch(Container container, Direction direction, java.util.function.BiPredicate<ItemStack, Integer> test) {
                    if (container instanceof WorldlyContainer worldlyContainer) {
                        for (int slot : worldlyContainer.getSlotsForFace(direction)) {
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
                    if (container instanceof WorldlyContainer worldlyContainer) {
                        for (int slot : worldlyContainer.getSlotsForFace(direction)) {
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
                private static final java.util.function.BiPredicate<ItemStack, Integer> STACK_SIZE_TEST = (itemStack, _) -> itemStack.getCount() >= itemStack.getMaxStackSize();
                private static final java.util.function.BiPredicate<ItemStack, Integer> IS_EMPTY_TEST = (itemStack, _) -> itemStack.isEmpty();
                // Paper end - Perf: Optimize Hoppers

            """);
        }
        source.replace("before HopperBlockEntity/ejectItems(Level, BlockPos, HopperBlockEntity)/call getContainerSize", "after HopperBlockEntity/ejectItems(Level, BlockPos, HopperBlockEntity)/if [4/5]", """
                return hopperPush(level, container, direction, self); // Paper - Perf: Optimize Hoppers
            }
        """);
        source.replace("before HopperBlockEntity/ejectItems(Level, BlockPos, HopperBlockEntity)/call setCount", "after HopperBlockEntity/ejectItems(Level, BlockPos, HopperBlockEntity)/if [3/5]", """
            // Paper start - Add PrepareHopperTransferEvent
            private static long callPrepareTransferEvent(final Level level, final Container source, final Container destination, final boolean didSourceInitiate) {
                if (io.papermc.paper.event.inventory.PrepareHopperTransferEvent.getHandlerList().getRegisteredListeners().length == 0 || level.paperConfig().hopper.disableMoveEvent || source.isEmpty()) {
                    return 0L;
        """);
        if (source.version().equals("26.3")) {
            source.replace("after HopperBlockEntity/ejectItems(Level, BlockPos, HopperBlockEntity)/for_loop", "tail HopperBlockEntity/ejectItems(Level, BlockPos, HopperBlockEntity)", """
                    final io.papermc.paper.event.inventory.PaperPrepareHopperTransferEvent event = new io.papermc.paper.event.inventory.PaperPrepareHopperTransferEvent(getInventory(source), getInventory(destination), didSourceInitiate);
                    event.callEvent();
                    return event.getDisallowedSlots();
                }

                private static boolean isSlotDisallowed(final long disallowedSlots, final int slot) {
                    return (disallowedSlots & (1L << slot)) != 0;
                }

                private static org.bukkit.inventory.Inventory getInventory(final Container container) {
                    final org.bukkit.inventory.Inventory sourceInventory;
                    if (container instanceof net.minecraft.world.CompoundContainer compoundContainer) {
                        // Have to special-case large chests as they work oddly
                        sourceInventory = new org.bukkit.craftbukkit.inventory.CraftInventoryDoubleChest(compoundContainer);
                    // Paper start - Perf: Optimize Hoppers
                    } else if (container instanceof BlockEntity blockEntity) {
                        sourceInventory = blockEntity.getOwner(false).getInventory();
                    // Paper end - Perf: Optimize Hoppers
                    } else if (container.getOwner() != null) {
                        sourceInventory = container.getOwner().getInventory();
                    } else {
                        sourceInventory = new org.bukkit.craftbukkit.inventory.CraftInventory(container);
                    }
                    return sourceInventory;
            """);
        } else {
            source.replace("after HopperBlockEntity/ejectItems(Level, BlockPos, HopperBlockEntity)/for_loop", "tail HopperBlockEntity/ejectItems(Level, BlockPos, HopperBlockEntity)", """
                    final io.papermc.paper.event.inventory.PaperPrepareHopperTransferEvent event = new io.papermc.paper.event.inventory.PaperPrepareHopperTransferEvent(getInventory(source), getInventory(destination), didSourceInitiate);
                    event.callEvent();
                    return event.getDisallowedSlots();
                }

                private static boolean isSlotDisallowed(final long disallowedSlots, final int slot) {
                    return (disallowedSlots & (1L << slot)) != 0;
                }

                public static org.bukkit.inventory.Inventory getInventory(final Container container) {
                    final org.bukkit.inventory.Inventory sourceInventory;
                    if (container instanceof net.minecraft.world.CompoundContainer compoundContainer) {
                        // Have to special-case large chests as they work oddly
                        sourceInventory = new org.bukkit.craftbukkit.inventory.CraftInventoryDoubleChest(compoundContainer);
                    // Paper start - Perf: Optimize Hoppers
                    } else if (container instanceof BlockEntity blockEntity) {
                        sourceInventory = blockEntity.getOwner(false).getInventory();
                    // Paper end - Perf: Optimize Hoppers
                    } else if (container.getOwner() != null) {
                        sourceInventory = container.getOwner().getInventory();
                    } else {
                        sourceInventory = new org.bukkit.craftbukkit.inventory.CraftInventory(container);
                    }
                    return sourceInventory;
            """);
        }
        source.insert("after HopperBlockEntity/ejectItems(Level, BlockPos, HopperBlockEntity)", "    // Paper end - Add PrepareHopperTransferEvent\n");
        source.insert("after HopperBlockEntity/suckInItems(Level, Hopper)/direction", """
                    skipPullModeEventFire = skipHopperEvents; // Paper - Perf: Optimize Hoppers
                    final long disallowedSlots = callPrepareTransferEvent(level, container, hopper, false); // Paper - Add PrepareHopperTransferEvent
        """);
        source.replace("HopperBlockEntity/suckInItems(Level, Hopper)/call tryTakeInItemFromSlot", """
                        if (isSlotDisallowed(disallowedSlots, slot)) continue; // Paper - Add PrepareHopperTransferEvent
                        if (tryTakeInItemFromSlot(hopper, container, slot, direction, level)) { // Spigot
        """);
        source.replace("HopperBlockEntity/tryTakeInItemFromSlot(Hopper, Container, int, Direction)/slot", """
            private static boolean tryTakeInItemFromSlot(final Hopper hopper, final Container container, final int slot, final Direction direction, final Level level) { // Spigot
        """);
        source.replace("before HopperBlockEntity/tryTakeInItemFromSlot(Hopper, Container, int, Direction)/call getCount", "after HopperBlockEntity/tryTakeInItemFromSlot(Hopper, Container, int, Direction)/if [3/3]", """
                    return hopperPull(level, hopper, container, itemStack, slot); // Paper - Perf: Optimize Hoppers
        """);
        source.insert("before HopperBlockEntity/addItem(Container, ItemEntity)/call copy", """
                // CraftBukkit start
                if (org.bukkit.event.inventory.InventoryPickupItemEvent.getHandlerList().getRegisteredListeners().length > 0) { // Paper - optimize hoppers
                org.bukkit.event.inventory.InventoryPickupItemEvent event = new org.bukkit.event.inventory.InventoryPickupItemEvent(
                    getInventory(container), (org.bukkit.entity.Item) entity.getBukkitEntity() // Paper - Perf: Optimize Hoppers; use getInventory() to avoid snapshot creation
                );
                if (!event.callEvent()) {
                    return false;
                }
                // CraftBukkit end
                } // Paper - Perf: Optimize Hoppers
        """);
        source.replace("HopperBlockEntity/addItem(Container, ItemEntity)/call discard", """
                    entity.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.PICKUP); // CraftBukkit - add Bukkit remove cause
        """);
        source.insert("before HopperBlockEntity/tryMoveInItem(Container, Container, ItemStack, int, Direction)/call setItem", """
                        // Spigot start - SPIGOT-6693, SimpleContainer#setItem
                        ItemStack leftover = ItemStack.EMPTY; // Paper - Make hoppers respect inventory max stack size
                        if (!itemStack.isEmpty() && itemStack.getCount() > container.getMaxStackSize()) {
                            leftover = itemStack; // Paper - Make hoppers respect inventory max stack size
                            itemStack = itemStack.split(container.getMaxStackSize());
                        }
                        // Spigot end
                        ignoreBlockEntityUpdates = true; // Paper - Perf: Optimize Hoppers
        """);
        source.replace("HopperBlockEntity/tryMoveInItem(Container, Container, ItemStack, int, Direction)/access EMPTY", """
                        ignoreBlockEntityUpdates = false; // Paper - Perf: Optimize Hoppers
                        itemStack = leftover; // Paper - Make hoppers respect inventory max stack size
        """);
        source.replace("HopperBlockEntity/tryMoveInItem(Container, Container, ItemStack, int, Direction)/call getMaxStackSize", """
                        int space = Math.min(itemStack.getMaxStackSize(), container.getMaxStackSize()) - current.getCount(); // Paper - Make hoppers respect inventory max stack size
        """);
        if (source.version().equals("26.3")) {
            source.replace("HopperBlockEntity/tryMoveInItem(Container, Container, ItemStack, int, Direction)/call setCooldown", """
                                hopperBlockEntity.setCooldown(hopperBlockEntity.level.spigotConfig.hopperTransfer - skipTickCount); // Spigot
            """);
        } else {
            source.replace("HopperBlockEntity/tryMoveInItem(Container, Container, ItemStack, int, Direction)/call setCooldown", """
                                hopperBlockEntity.setCooldown(hopperBlockEntity.level.paperConfig().tickRates.hopperTransfer - skipTickCount); // Spigot
            """);
        }
        source.insert("before HopperBlockEntity/getAttachedContainer(Level, BlockPos, HopperBlockEntity)", """
            // CraftBukkit start
            private static @Nullable Container runHopperInventorySearchEvent(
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
        source.replace("HopperBlockEntity/getAttachedContainer(Level, BlockPos, HopperBlockEntity)/call relative", """
                // Paper start
                BlockPos searchPosition = blockPos.relative(self.facing);
                Container inventory = getContainerAt(level, searchPosition);
                if (org.bukkit.event.inventory.HopperInventorySearchEvent.getHandlerList().getRegisteredListeners().length == 0) return inventory;

                org.bukkit.craftbukkit.block.CraftBlock hopper = org.bukkit.craftbukkit.block.CraftBlock.at(level, blockPos);
                org.bukkit.craftbukkit.block.CraftBlock searchBlock = org.bukkit.craftbukkit.block.CraftBlock.at(level, searchPosition);
                return HopperBlockEntity.runHopperInventorySearchEvent(
                    inventory,
                    hopper,
                    searchBlock,
                    org.bukkit.event.inventory.HopperInventorySearchEvent.ContainerType.DESTINATION
                );
                // Paper end
        """);
        source.replace("HopperBlockEntity/getSourceContainer(Level, Hopper, BlockPos, BlockState)/call getLevelX", """
                // Paper start
                final Container inventory = HopperBlockEntity.getContainerAt(level, pos, state, hopper.getLevelX(), hopper.getLevelY() + 1.0, hopper.getLevelZ());
                if (org.bukkit.event.inventory.HopperInventorySearchEvent.getHandlerList().getRegisteredListeners().length == 0) return inventory;

                final BlockPos hopperPos = BlockPos.containing(hopper.getLevelX(), hopper.getLevelY(), hopper.getLevelZ());
                org.bukkit.craftbukkit.block.CraftBlock hopperBlock = org.bukkit.craftbukkit.block.CraftBlock.at(level, hopperPos);
                org.bukkit.craftbukkit.block.CraftBlock containerBlock = org.bukkit.craftbukkit.block.CraftBlock.at(level, hopperPos.above());
                return HopperBlockEntity.runHopperInventorySearchEvent(
                    inventory,
                    hopperBlock,
                    containerBlock,
                    org.bukkit.event.inventory.HopperInventorySearchEvent.ContainerType.SOURCE
                );
                // Paper end
        """);
        source.replace("HopperBlockEntity/getContainerAt(Level, BlockPos)/call getX", """
                return getContainerAt(level, pos, level.getBlockState(pos), pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, true); // Paper - Optimize hoppers
        """);
        source.insert("before HopperBlockEntity/getContainerAt(Level, BlockPos, BlockState, double, double, double)/call getBlockContainer", """
                // Paper start - Perf: Optimize Hoppers
                return getContainerAt(level, pos, state, x, y, z, false);
            }
            private static @Nullable Container getContainerAt(
                final Level level, final BlockPos pos, final BlockState state, final double x, final double y, final double z,
                final boolean optimizeEntities
            ) {
                // Paper end - Perf: Optimize Hoppers
        """);
        source.replace("HopperBlockEntity/getContainerAt(Level, BlockPos, BlockState, double, double, double)/equal_to", """
                if (result == null && (!optimizeEntities || !level.paperConfig().hopper.ignoreOccludingBlocks || !state.getBukkitMaterial().isOccluding())) { // Paper - Perf: Optimize Hoppers
        """);
        if (source.version().equals("26.3")) {
            source.insert("before HopperBlockEntity/getBlockContainer(Level, BlockPos, BlockState)/call getBlock", """
                    if (!level.spigotConfig.hopperCanLoadChunks && !level.hasChunkAt(pos)) return null; // Spigot
            """);
        } else {
            source.insert("before HopperBlockEntity/getBlockContainer(Level, BlockPos, BlockState)/call getBlock", """
                    if (!level.paperConfig().hopper.canLoadChunks && !level.hasChunkAt(pos)) return null; // Spigot
            """);
        }
        source.replace("before HopperBlockEntity/getEntityContainer(Level, double, double, double)/call getEntities", "after HopperBlockEntity/getEntityContainer(Level, double, double, double)/plus", """
                List<Entity> entities = level.getEntitiesOfClass( // Paper - Perf: Optimize hoppers
                    (Class) Container.class, new AABB(x - 0.5, y - 0.5, z - 0.5, x + 0.5, y + 0.5, z + 0.5), EntitySelector.CONTAINER_ENTITY_SELECTOR // Paper - Perf: Optimize hoppers
        """);
        source.replace("HopperBlockEntity/canMergeItems(ItemStack, ItemStack)/call getCount", """
                return a.getCount() < a.getMaxStackSize() && ItemStack.isSameItemSameComponents(a, b); // Paper - Perf: Optimize Hoppers; used to return true for full itemstacks?!
        """);
    }
}
