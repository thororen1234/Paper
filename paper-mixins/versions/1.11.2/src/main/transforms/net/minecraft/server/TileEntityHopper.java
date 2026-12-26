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
        source.insert("after TileEntityHopper/g", """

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
        source.replace("head TileEntityHopper/getMaxStackSize()", "tail TileEntityHopper/getMaxStackSize()", """
                return maxStack; // CraftBukkit
        """);
        source.replace("TileEntityHopper/F_()/call o", """
                        // Spigot start
                        if (!this.o() && this.world.spigotConfig.hopperCheck > 1) {
                            this.setCooldown(this.world.spigotConfig.hopperCheck);
                        }
                        // Spigot end
        """);
        source.insert("head TileEntityHopper/o()", """
                mayAcceptItems = false; // Paper - at the beginning of a tick, assume we can't accept items
        """);
        source.insert("after TileEntityHopper/o()/call r", """
                            mayAcceptItems = true; // Paper - flag this hopper to be able to accept items
        """);
        source.replace("TileEntityHopper/o()/int_literal", """
                            this.setCooldown(world.spigotConfig.hopperTransfer); // Spigot
        """);
        source.replace("after TileEntityHopper/o()/if [2/5]", "before TileEntityHopper/o()/return [2/3]", "");
        source.insert("after TileEntityHopper/o()", """

            // Paper start
            private boolean mayAcceptItems = false;

            public boolean canAcceptItems() {
                return mayAcceptItems;
            }
            // Paper end
        """);
        source.replace("after TileEntityHopper/s()/itemstack", "after TileEntityHopper/s()/itemstack1", """
                                // ItemStack itemstack1 = addItem(this, iinventory, this.splitStack(i, 1), enumdirection);
        """);
        source.insert("before TileEntityHopper/s()/use itemstack1", """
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
                                // Paper start
                                org.bukkit.inventory.ItemStack eventStack = event.getItem();
                                int origCount = eventStack.getAmount(); // Spigot
                                ItemStack itemstack1 = addItem(this, iinventory, CraftItemStack.asNMSCopy(eventStack), enumdirection);
                                // Paper end
        """);
        source.replace("TileEntityHopper/s()/call update", """
                                    if (eventStack.equals(oitemstack)) { // Paper
                                        iinventory.update();
                                    } else {
                                        this.setItem(i, itemstack);
                                    }
                                    // CraftBukkit end
        """);
        source.insert("before TileEntityHopper/s()/call setItem", """
                                itemstack.subtract(origCount - itemstack1.getCount()); // Spigot
        """);
        source.insert("before TileEntityHopper/a(IHopper)", """
            // Paper start - split methods, and only do entity lookup if in pull mode
        """);
        source.replace("head TileEntityHopper/a(IHopper)", "after TileEntityHopper/a(IHopper)/iinventory", """
                IInventory iinventory = getInventory(ihopper, !(ihopper instanceof TileEntityHopper) || !ihopper.getWorld().paperConfig.isHopperPushBased);

                return acceptItem(ihopper, iinventory);
            }

            public static boolean acceptItem(IHopper ihopper, IInventory iinventory) {
                // Paper end
        """);
        source.replace("after TileEntityHopper/a(IHopper)/if [3/6]", "after TileEntityHopper/a(IHopper)/call E", """
                } else if (!ihopper.getWorld().paperConfig.isHopperPushBased || !(ihopper instanceof TileEntityHopper)) { // Paper - only search for entities in 'pull mode'
                    Iterator iterator = a(ihopper.getWorld(), ihopper.E(), ihopper.F(), ihopper.G()).iterator(); // Change getHopperLookupBoundingBox() if this ever changes
        """);
        source.replace("after TileEntityHopper/a(IHopper, IInventory, int, EnumDirection)/itemstack1", "after TileEntityHopper/a(IHopper, IInventory, int, EnumDirection)/type_cast", """
                    // ItemStack itemstack2 = addItem(iinventory, ihopper, iinventory.splitStack(i, 1), (EnumDirection) null);
                    // CraftBukkit start - Call event on collection of items from inventories into the hopper
                    CraftItemStack oitemstack = CraftItemStack.asCraftMirror(iinventory.splitStack(i, ihopper.getWorld().spigotConfig.hopperAmount)); // Spigot
        """);
        source.insert("before TileEntityHopper/a(IHopper, IInventory, int, EnumDirection)/use itemstack2", """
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
                    // Paper start
                    org.bukkit.inventory.ItemStack eventStack = event.getItem();
                    int origCount = eventStack.getAmount(); // Spigot
                    ItemStack itemstack2 = addItem(iinventory, ihopper, CraftItemStack.asNMSCopy(eventStack), null);
                    // Paper end
        """);
        source.replace("TileEntityHopper/a(IHopper, IInventory, int, EnumDirection)/call update", """
                        if (eventStack.equals(oitemstack)) { // Paper
                            iinventory.update();
                        } else {
                            iinventory.setItem(i, itemstack1);
                        }
                        // CraftBukkit end
        """);
        source.insert("before TileEntityHopper/a(IHopper, IInventory, int, EnumDirection)/call setItem", """
                    itemstack1.subtract(origCount - itemstack2.getCount()); // Spigot
        """);
        source.insert("before TileEntityHopper/a(IInventory, IInventory, EntityItem)", """
            public static boolean putDropInInventory(IInventory iinventory, IInventory iinventory1, EntityItem entityitem) { return a(iinventory, iinventory1, entityitem); } // Paper - OBFHELPER
        """);
        source.insert("before TileEntityHopper/a(IInventory, IInventory, EntityItem)/itemstack", """
                    // CraftBukkit start
                    InventoryPickupItemEvent event = new InventoryPickupItemEvent(iinventory1.getOwner().getInventory(), (org.bukkit.entity.Item) entityitem.getBukkitEntity());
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
        source.replace("before TileEntityHopper/I()/plus", "tail TileEntityHopper/I()", """
                // Paper start - don't search for entities in push mode
                World world = getWorld();
                return getInventory(world, this.E() + (double) enumdirection.getAdjacentX(), this.F() + (double) enumdirection.getAdjacentY(), this.G() + (double) enumdirection.getAdjacentZ(), !world.paperConfig.isHopperPushBased);
                // Paper end
        """);
        source.replace("before TileEntityHopper/b(IHopper)", "tail TileEntityHopper/b(IHopper)", """
            // Paper start - add option to search for entities
            public static IInventory b(IHopper hopper) {
                return getInventory(hopper, true);
            }

            public static IInventory getInventory(IHopper ihopper, boolean searchForEntities) {
                return getInventory(ihopper.getWorld(), ihopper.E(), ihopper.F() + 1.0D, ihopper.G(), searchForEntities);
                // Paper end
        """);
        source.replace("head TileEntityHopper/a(World, double, double, double)", "tail TileEntityHopper/a(World, double, double, double)", """
                return world.a(EntityItem.class, new AxisAlignedBB(d0 - 0.5D, d1, d2 - 0.5D, d0 + 0.5D, d1 + 1.5D, d2 + 0.5D), IEntitySelector.a); // Change getHopperLookupBoundingBox(double, double, double) if the bounding box calculation is ever changed
        """);
        source.insert("before TileEntityHopper/b(World, double, double, double)", """
            // Paper start
            public AxisAlignedBB getHopperLookupBoundingBox() {
                return getHopperLookupBoundingBox(this.getX(), this.getY(), this.getZ());
            }

            private static AxisAlignedBB getHopperLookupBoundingBox(double d0, double d1, double d2) {
                // Change this if a(World, double, double, double) above ever changes
                return new AxisAlignedBB(d0 - 0.5D, d1, d2 - 0.5D, d0 + 0.5D, d1 + 1.5D, d2 + 0.5D);
            }
            // Paper end

            // Paper start - add option to searchForEntities
        """);
        source.insert("head TileEntityHopper/b(World, double, double, double)", """
                return getInventory(world, d0, d1, d2, true);
            }

            public static IInventory getInventory(World world, double d0, double d1, double d2, boolean searchForEntities) {
                // Paper end
        """);
        source.insert("after TileEntityHopper/b(World, double, double, double)/blockposition", """
                if ( !world.isLoaded( blockposition ) ) return null; // Spigot
        """);
        source.replace("before TileEntityHopper/b(World, double, double, double)/equal_to", "before TileEntityHopper/b(World, double, double, double)/list", """
                if (object == null && searchForEntities) { // Paper - only if searchForEntities
        """);
        source.insert("before TileEntityHopper/J()", """
            boolean isCooledDown() { return J(); } // Paper - OBFHELPER
        """);
    }
}
