package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;
import io.papermc.paper.structural.shared.HopperBlockEntityEdits;

public final class HopperBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        HopperBlockEntityEdits.optimizeTransfers(source);
        source.replace("before HopperBlockEntity/tryMoveItems(Level, BlockPos, BlockState, HopperBlockEntity, BooleanSupplier)/call isEmpty", "before HopperBlockEntity/tryMoveItems(Level, BlockPos, BlockState, HopperBlockEntity, BooleanSupplier)/assignment", """
                        final int fullState = getFullState(blockEntity); // Paper - Perf: Optimize Hoppers
                        if (fullState != HOPPER_EMPTY) { // Paper - Perf: Optimize Hoppers
        """);
        source.replace("before HopperBlockEntity/tryMoveItems(Level, BlockPos, BlockState, HopperBlockEntity, BooleanSupplier)/call inventoryFull", "before HopperBlockEntity/tryMoveItems(Level, BlockPos, BlockState, HopperBlockEntity, BooleanSupplier)/or_assignment", """
                        if (fullState != HOPPER_IS_FULL || flag) { // Paper - Perf: Optimize Hoppers
        """);
        HopperBlockEntityEdits.addTransferLogic(source, "before HopperBlockEntity/ejectItems(Level, BlockPos, HopperBlockEntity)");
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
