package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TileEntityHopper implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before TileEntityHopper", """
        // CraftBukkit start
        import org.bukkit.craftbukkit.entity.CraftHumanEntity;
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.entity.HumanEntity;
        import org.bukkit.event.inventory.InventoryMoveItemEvent;
        import org.bukkit.event.inventory.InventoryPickupItemEvent;
        import org.bukkit.inventory.Inventory;
        // CraftBukkit end

        """);
        source.insert("after TileEntityHopper/j", """

            // CraftBukkit start - add fields and methods
            public List<HumanEntity> transaction = new java.util.ArrayList<HumanEntity>();
            private int maxStack = MAX_STACK;

            public List<ItemStack> getContents() {
                return this.items;
            }

            public void onOpen(CraftHumanEntity who) {
                transaction.add(who);
            }

            public void onClose(CraftHumanEntity who) {
                transaction.remove(who);
            }

            public List<HumanEntity> getViewers() {
                return transaction;
            }

            public void setMaxStackSize(int size) {
                maxStack = size;
            }
            // CraftBukkit end
        """);
        source.replace("after TileEntityHopper/load(NBTTagCompound)/int_literal", "after TileEntityHopper/load(NBTTagCompound)/call getString", """
                    this.setCustomName(MCUtil.getBaseComponentFromNbt("CustomName", nbttagcompound)); // Paper - Catch ParseException
        """);
        source.replace("head TileEntityHopper/getMaxStackSize()", "tail TileEntityHopper/getMaxStackSize()", """
                return maxStack; // CraftBukkit
        """);
        source.replace("after TileEntityHopper/tick()/int_literal", "before TileEntityHopper/tick()/return", """
                        // Spigot start
                        boolean result = this.a(() -> {
        """);
        source.insert("after TileEntityHopper/tick()/lambda_expression", """
                        if (!result && this.world.spigotConfig.hopperCheck > 1) {
                            this.setCooldown(this.world.spigotConfig.hopperCheck);
                        }
                        // Spigot end
        """);
        source.replace("TileEntityHopper/a(Supplier<Boolean>)/int_literal", """
                            this.setCooldown(world.spigotConfig.hopperTransfer); // Spigot
        """);
        source.insert("before TileEntityHopper/s()", """
            // Paper start - Optimize Hoppers
            private static boolean skipPullModeEventFire = false;
            private static boolean skipPushModeEventFire = false;
            static boolean skipHopperEvents = false;

            private boolean hopperPush(IInventory iinventory, EnumDirection enumdirection) {
                skipPushModeEventFire = skipHopperEvents;
                boolean foundItem = false;
                for (int i = 0; i < this.getSize(); ++i) {
                    if (!this.getItem(i).isEmpty()) {
                        foundItem = true;
                        ItemStack origItemStack = this.getItem(i);
                        ItemStack itemstack = origItemStack;

                        final int origCount = origItemStack.getCount();
                        final int moved = Math.min(world.spigotConfig.hopperAmount, origCount);
                        origItemStack.setCount(moved);

                        // We only need to fire the event once to give protection plugins a chance to cancel this event
                        // Because nothing uses getItem, every event call should end up the same result.
                        if (!skipPushModeEventFire) {
                            itemstack = callPushMoveEvent(iinventory, itemstack);
                            if (itemstack == null) { // cancelled
                                origItemStack.setCount(origCount);
                                return false;
                            }
                        }
                        final ItemStack itemstack2 = addItem(this, iinventory, itemstack, enumdirection);
                        final int remaining = itemstack2.getCount();
                        if (remaining != moved) {
                            origItemStack = origItemStack.cloneItemStack(true);
                            origItemStack.setCount(origCount - moved + remaining);
                            this.setItem(i, origItemStack);
                            iinventory.update();
                            return true;
                        }
                        origItemStack.setCount(origCount);
                    }
                }
                if (foundItem && world.paperConfig.cooldownHopperWhenFull) { // Inventory was full - cooldown
                    this.setCooldown(world.spigotConfig.hopperTransfer);
                }
                return false;
            }

            private static boolean hopperPull(IHopper ihopper, IInventory iinventory, int i) {
                ItemStack origItemStack = iinventory.getItem(i);
                ItemStack itemstack = origItemStack;
                final int origCount = origItemStack.getCount();
                final World world = ihopper.getWorld();
                final int moved = Math.min(world.spigotConfig.hopperAmount, origCount);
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
                    origItemStack.setCount(origCount - moved + remaining);
                    IGNORE_TILE_UPDATES = true;
                    iinventory.setItem(i, origItemStack);
                    IGNORE_TILE_UPDATES = false;
                    iinventory.update();
                    return true;
                }
                origItemStack.setCount(origCount);

                if (world.paperConfig.cooldownHopperWhenFull) {
                    cooldownHopper(ihopper);
                }

                return false;
            }

            private ItemStack callPushMoveEvent(IInventory iinventory, ItemStack itemstack) {
                Inventory destinationInventory = getInventory(iinventory);
                InventoryMoveItemEvent event = new InventoryMoveItemEvent(this.getOwner(false).getInventory(),
                        CraftItemStack.asCraftMirror(itemstack), destinationInventory, true);
                boolean result = event.callEvent();
                if (!event.calledGetItem && !event.calledSetItem) {
                    skipPushModeEventFire = true;
                }
                if (!result) {
                    cooldownHopper(this);
                    return null;
                }

                if (event.calledSetItem) {
                    return CraftItemStack.asNMSCopy(event.getItem());
                } else {
                    return itemstack;
                }
            }

            private static ItemStack callPullMoveEvent(IHopper hopper, IInventory iinventory, ItemStack itemstack) {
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

            private static Inventory getInventory(IInventory iinventory) {
                Inventory sourceInventory;// Have to special case large chests as they work oddly
                if (iinventory instanceof InventoryLargeChest) {
                    sourceInventory = new org.bukkit.craftbukkit.inventory.CraftInventoryDoubleChest((InventoryLargeChest) iinventory);
                } else if (iinventory instanceof TileEntity) {
                    sourceInventory = ((TileEntity) iinventory).getOwner(false).getInventory();
                } else {
                    sourceInventory = iinventory.getOwner().getInventory();
                }
                return sourceInventory;
            }

            private static void cooldownHopper(IHopper hopper) {
                if (hopper instanceof TileEntityHopper) {
                    ((TileEntityHopper) hopper).setCooldown(hopper.getWorld().spigotConfig.hopperTransfer);
                } else if (hopper instanceof EntityMinecartHopper) {
                    ((EntityMinecartHopper) hopper).setCooldown(hopper.getWorld().spigotConfig.hopperTransfer / 2);
                }
            }

            // Paper end
        """);
        source.insert("before TileEntityHopper/s()/i", """
                        return hopperPush(iinventory, enumdirection); /* // Paper - disable rest
        """);
        source.replace("after TileEntityHopper/s()/itemstack", "after TileEntityHopper/s()/itemstack1", """
                                // ItemStack itemstack1 = addItem(this, iinventory, this.splitStack(i, 1), enumdirection);

                                // CraftBukkit start - Call event when pushing items into other inventories
                                CraftItemStack oitemstack = CraftItemStack.asCraftMirror(this.splitStack(i, world.spigotConfig.hopperAmount)); // Spigot

                                Inventory destinationInventory;
                                // Have to special case large chests as they work oddly
                                if (iinventory instanceof InventoryLargeChest) {
                                    destinationInventory = new org.bukkit.craftbukkit.inventory.CraftInventoryDoubleChest((InventoryLargeChest) iinventory);
                                } else {
                                    destinationInventory = iinventory.getOwner().getInventory();
                                }

                                InventoryMoveItemEvent event = new InventoryMoveItemEvent(this.getOwner().getInventory(), oitemstack.clone(), destinationInventory, true);
                                this.getWorld().getServer().getPluginManager().callEvent(event);
                                if (event.isCancelled()) {
                                    this.setItem(i, itemstack);
                                    this.setCooldown(world.spigotConfig.hopperTransfer); // Spigot
                                    return false;
                                }
                                int origCount = event.getItem().getAmount(); // Spigot
                                ItemStack itemstack1 = addItem(this, iinventory, CraftItemStack.asNMSCopy(event.getItem()), enumdirection);
                                // CraftBukkit end
        """);
        source.insert("before TileEntityHopper/s()/call setItem", """
                                itemstack.subtract(origCount - itemstack1.getCount()); // Spigot
        """);
        source.replace("before TileEntityHopper/s()/return [4/4]", "tail TileEntityHopper/s()/block [5/8]", """
                        return false;*/ // Paper - end commenting out replaced block for Hopper Optimizations
        """);
        source.insert("after TileEntityHopper/a(IHopper)/if [2/6]", """
                    skipPullModeEventFire = skipHopperEvents; // Paper
        """);
        source.insert("after TileEntityHopper/a(IHopper, IInventory, int, EnumDirection)/call b", """
                    return hopperPull(ihopper, iinventory, i); /* // Paper - disable rest
        """);
        source.replace("after TileEntityHopper/a(IHopper, IInventory, int, EnumDirection)/itemstack1", "after TileEntityHopper/a(IHopper, IInventory, int, EnumDirection)/type_cast", """
                    // ItemStack itemstack2 = addItem(iinventory, ihopper, iinventory.splitStack(i, 1), (EnumDirection) null);
                    // CraftBukkit start - Call event on collection of items from inventories into the hopper
                    CraftItemStack oitemstack = CraftItemStack.asCraftMirror(iinventory.splitStack(i, ihopper.getWorld().spigotConfig.hopperAmount)); // Spigot

                    Inventory sourceInventory;
                    // Have to special case large chests as they work oddly
                    if (iinventory instanceof InventoryLargeChest) {
                        sourceInventory = new org.bukkit.craftbukkit.inventory.CraftInventoryDoubleChest((InventoryLargeChest) iinventory);
                    } else {
                        sourceInventory = iinventory.getOwner().getInventory();
                    }

                    InventoryMoveItemEvent event = new InventoryMoveItemEvent(sourceInventory, oitemstack.clone(), ihopper.getOwner().getInventory(), false);

                    ihopper.getWorld().getServer().getPluginManager().callEvent(event);
                    if (event.isCancelled()) {
                        iinventory.setItem(i, itemstack1);

                        if (ihopper instanceof TileEntityHopper) {
                            ((TileEntityHopper) ihopper).setCooldown(ihopper.getWorld().spigotConfig.hopperTransfer); // Spigot
                        } else if (ihopper instanceof EntityMinecartHopper) {
                            ((EntityMinecartHopper) ihopper).setCooldown(ihopper.getWorld().spigotConfig.hopperTransfer / 2); // Spigot
                        }
                        return false;
                    }
                    int origCount = event.getItem().getAmount(); // Spigot
                    ItemStack itemstack2 = addItem(iinventory, ihopper, CraftItemStack.asNMSCopy(event.getItem()), null);
                    // CraftBukkit end
        """);
        source.replace("TileEntityHopper/a(IHopper, IInventory, int, EnumDirection)/call setItem", """
                    itemstack1.subtract(origCount - itemstack2.getCount()); // Spigot
                    iinventory.setItem(i, itemstack1);*/ // Paper - end commenting out replaced block for Hopper Optimizations
        """);
        source.insert("after TileEntityHopper/a(IInventory, EntityItem)/flag", """
                // CraftBukkit start
                InventoryPickupItemEvent event = new InventoryPickupItemEvent(getInventory(iinventory), (org.bukkit.entity.Item) entityitem.getBukkitEntity()); // Paper - use getInventory() to avoid snapshot creation
                entityitem.world.getServer().getPluginManager().callEvent(event);
                if (event.isCancelled()) {
                    return false;
                }
                // CraftBukkit end
        """);
        source.insert("after TileEntityHopper/a(IInventory, IInventory, ItemStack, int, EnumDirection)/call isEmpty", """
                        IGNORE_TILE_UPDATES = true; // Paper
        """);
        source.insert("after TileEntityHopper/a(IInventory, IInventory, ItemStack, int, EnumDirection)/call setItem", """
                        IGNORE_TILE_UPDATES = false; // Paper
        """);
        source.replace("TileEntityHopper/a(IInventory, IInventory, ItemStack, int, EnumDirection)/call setCooldown", """
                                tileentityhopper.setCooldown(tileentityhopper.world.spigotConfig.hopperTransfer - b0); // Spigot
        """);
        source.insert("before TileEntityHopper/a(World, double, double, double)/iblockdata", """
                if ( !world.isLoaded( blockposition ) ) return null; // Spigot
        """);
    }
}
