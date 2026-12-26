package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TileEntityHopper implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access List", """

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

            public ItemStack[] getContents() {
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
        source.replace("TileEntityHopper/m()/call d", """
                            this.d(world.spigotConfig.hopperTransfer); // Spigot
        """);
        source.replace("after TileEntityHopper/m()/if [2/5]", "before TileEntityHopper/m()/return [2/3]", """
                    // PaperSpigot start
                    if (world.paperSpigotConfig.useHopperCheck && !this.n()) {
                        this.d(world.spigotConfig.hopperCheck);
                    }
                    // PaperSpigot end
        """);
        source.replace("after TileEntityHopper/r()/itemstack", "after TileEntityHopper/r()/itemstack1", """
                                // ItemStack itemstack1 = addItem(iinventory, this.splitStack(i, 1), enumdirection);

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
                                    this.d(world.spigotConfig.hopperTransfer); // Spigot
                                    return false;
                                }
                                int origCount = event.getItem().getAmount(); // Spigot
                                ItemStack itemstack1 = addItem(iinventory, CraftItemStack.asNMSCopy(event.getItem()), enumdirection);
        """);
        source.replace("TileEntityHopper/r()/call update", """
                                    if (event.getItem().equals(oitemstack)) {
                                        iinventory.update();
                                    } else {
                                        this.setItem(i, itemstack);
                                    }
                                    // CraftBukkit end
        """);
        source.replace("after TileEntityHopper/r()/if [4/4]", "before TileEntityHopper/r()/call setItem", """
                                itemstack.count -= origCount - itemstack1.count; // Spigot
        """);
        source.replace("after TileEntityHopper/a(IHopper, IInventory, int, EnumDirection)/itemstack1", "after TileEntityHopper/a(IHopper, IInventory, int, EnumDirection)/type_cast", """
                    // ItemStack itemstack2 = addItem(ihopper, iinventory.splitStack(i, 1), (EnumDirection) null);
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
                            ((TileEntityHopper) ihopper).d(ihopper.getWorld().spigotConfig.hopperTransfer); // Spigot
                        } else if (ihopper instanceof EntityMinecartHopper) {
                            ((EntityMinecartHopper) ihopper).m(ihopper.getWorld().spigotConfig.hopperTransfer / 2); // Spigot
                        }
                        return false;
                    }
                    int origCount = event.getItem().getAmount(); // Spigot
                    ItemStack itemstack2 = addItem(ihopper, CraftItemStack.asNMSCopy(event.getItem()), null);
        """);
        source.replace("after TileEntityHopper/a(IHopper, IInventory, int, EnumDirection)/equal_to", "after TileEntityHopper/a(IHopper, IInventory, int, EnumDirection)/call update", """
                        if (event.getItem().equals(oitemstack)) {
                            iinventory.update();
                        } else {
                            iinventory.setItem(i, itemstack1);
                        }
                        // CraftBukkit end
        """);
        source.insert("after TileEntityHopper/a(IHopper, IInventory, int, EnumDirection)/if [2/2]", """
                    itemstack1.count -= origCount - itemstack2.count; // Spigot
        """);
        source.insert("before TileEntityHopper/a(IInventory, EntityItem)/itemstack", """
                    // CraftBukkit start
                    InventoryPickupItemEvent event = new InventoryPickupItemEvent(iinventory.getOwner().getInventory(), (org.bukkit.entity.Item) entityitem.getBukkitEntity());
                    entityitem.world.getServer().getPluginManager().callEvent(event);
                    if (event.isCancelled()) {
                        return false;
                    }
                    // CraftBukkit end
        """);
        source.replace("after TileEntityHopper/c(IInventory, ItemStack, int, EnumDirection)/call o", "after TileEntityHopper/c(IInventory, ItemStack, int, EnumDirection)/call d", """
                                tileentityhopper.d(tileentityhopper.world.spigotConfig.hopperTransfer); // Spigot
        """);
        source.insert("after TileEntityHopper/b(World, double, double, double)/blockposition", """
                if ( !world.isLoaded( blockposition ) ) return null; // Spigot
        """);
    }
}
