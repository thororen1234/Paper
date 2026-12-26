package io.papermc.paper.structural.shared;

import io.papermc.paper.structural.Source;

public final class TileEntityHopperEdits {

    private TileEntityHopperEdits() {
    }

    public static void addInventory(final Source source, final String location) {
        source.insert(location, """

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
    }

    public static void addLegacyInventory(final Source source) {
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
    }

    public static void moveInventoryItem(final Source source) {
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
    }
}
