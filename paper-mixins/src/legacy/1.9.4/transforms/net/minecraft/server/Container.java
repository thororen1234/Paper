package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Container implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """

        // CraftBukkit start
        import java.util.HashMap;
        import java.util.Map;
        import org.bukkit.craftbukkit.inventory.CraftInventory;
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.event.Event.Result;
        import org.bukkit.event.inventory.InventoryDragEvent;
        import org.bukkit.event.inventory.InventoryType;
        import org.bukkit.inventory.InventoryView;
        // CraftBukkit end
        """);
        source.insert("after Container/i", """
            private int tickCount; // Spigot

            // CraftBukkit start
            public boolean checkReachable = true;
            public abstract InventoryView getBukkitView();
            public void transferTo(Container other, org.bukkit.craftbukkit.entity.CraftHumanEntity player) {
                InventoryView source = this.getBukkitView(), destination = other.getBukkitView();
                ((CraftInventory) source.getTopInventory()).getInventory().onClose(player);
                ((CraftInventory) source.getBottomInventory()).getInventory().onClose(player);
                ((CraftInventory) destination.getTopInventory()).getInventory().onOpen(player);
                ((CraftInventory) destination.getBottomInventory()).getInventory().onOpen(player);
            }
            // CraftBukkit end
        """);
        source.replace("before Container/a(Slot)/type_cast", "before Container/a(Slot)/return", """
                this.b.add(null); // CraftBukkit - fix decompile error
        """);
        source.replace("before Container/b()/if", "before Container/b()/equal_to",
        //? if >= 1.10.2 {
            """
                    if (!ItemStack.fastMatches(itemstack1, itemstack) || (tickCount % org.spigotmc.SpigotConfig.itemDirtyTicks == 0 && !ItemStack.matches(itemstack1, itemstack))) { // Spigot
        """);
        //?} else {
        /*    """
                    if (!ItemStack.fastMatches(itemstack1, itemstack) || (tickCount % 20 == 0 && !ItemStack.matches(itemstack1, itemstack))) { // Spigot
        """);
        *///?}
        source.insert("after Container/b()/block [2/4]", """
                tickCount++; // Spigot
        """);
        source.replace("Container/a(int, int, InventoryClickType, EntityHuman)/slot", """
                        Slot slot = i < this.c.size() ? this.c.get(i) : null; // Paper - Ensure drag in bounds
        """);
        source.insert("before Container/a(int, int, InventoryClickType, EntityHuman)/while_loop", """
                            Map<Integer, ItemStack> draggedSlots = new HashMap<Integer, ItemStack>(); // CraftBukkit - Store slots from drag in map (raw slot id -> new stack)
        """);
        source.replace("after Container/a(int, int, InventoryClickType, EntityHuman)/minus_assignment", "tail Container/a(int, int, InventoryClickType, EntityHuman)/block [13/78]", """
                                    // slot1.set(itemstack2);
                                    draggedSlots.put(slot1.rawSlotIndex, itemstack2); // CraftBukkit - Put in map instead of setting
        """);
        source.replace("before Container/a(int, int, InventoryClickType, EntityHuman)/assignment [8/41]", "tail Container/a(int, int, InventoryClickType, EntityHuman)/block [16/78]", """
                            // CraftBukkit start - InventoryDragEvent
                            InventoryView view = getBukkitView();
                            org.bukkit.inventory.ItemStack newcursor = CraftItemStack.asCraftMirror(itemstack1);
                            newcursor.setAmount(k);
                            Map<Integer, org.bukkit.inventory.ItemStack> eventmap = new HashMap<Integer, org.bukkit.inventory.ItemStack>();
                            for (Map.Entry<Integer, ItemStack> ditem : draggedSlots.entrySet()) {
                                eventmap.put(ditem.getKey(), CraftItemStack.asBukkitCopy(ditem.getValue()));
        """);
        source.replace("before Container/a(int, int, InventoryClickType, EntityHuman)/call setCarried [1/9]", "tail Container/a(int, int, InventoryClickType, EntityHuman)/block [11/78]", """
                            // It's essential that we set the cursor to the new value here to prevent item duplication if a plugin closes the inventory.
                            ItemStack oldCursor = playerinventory.getCarried();
                            playerinventory.setCarried(CraftItemStack.asNMSCopy(newcursor));

                            InventoryDragEvent event = new InventoryDragEvent(view, (newcursor.getType() != org.bukkit.Material.AIR ? newcursor : null), CraftItemStack.asBukkitCopy(oldCursor), this.dragType == 1, eventmap);
                            entityhuman.world.getServer().getPluginManager().callEvent(event);

                            // Whether or not a change was made to the inventory that requires an update.
                            boolean needsUpdate = event.getResult() != Result.DEFAULT;

                            if (event.getResult() != Result.DENY) {
                                for (Map.Entry<Integer, ItemStack> dslot : draggedSlots.entrySet()) {
                                    view.setItem(dslot.getKey(), CraftItemStack.asBukkitCopy(dslot.getValue()));
                                }
                                // The only time the carried item will be set to null is if the inventory is closed by the server.
                                // If the inventory is closed by the server, then the cursor items are dropped.  This is why we change the cursor early.
                                if (playerinventory.getCarried() != null) {
                                    playerinventory.setCarried(CraftItemStack.asNMSCopy(event.getCursor()));
                                    needsUpdate = true;
                                }
                            } else {
                                playerinventory.setCarried(oldCursor);
                            }

                            if (needsUpdate && entityhuman instanceof EntityPlayer) {
                                ((EntityPlayer) entityhuman).updateInventory(this);
                            }
                            // CraftBukkit end
        """);
        //? if >= 1.10.2 {
        source.replace("head Container/a(int, int, InventoryClickType, EntityHuman)/block [23/78]", "after Container/a(int, int, InventoryClickType, EntityHuman)/call drop [1/4]", """
                                    // Paper start - Backport an event fix - SPIGOT-2806
                                    //entityhuman.drop(playerinventory.getCarried(), true);
                                    ItemStack carried = playerinventory.getCarried();
        """);
        source.insert("tail Container/a(int, int, InventoryClickType, EntityHuman)/block [23/78]", """
                                    entityhuman.drop(carried, true);
                                    // Paper end
        """);
        //?}
        source.replace("head Container/a(int, int, InventoryClickType, EntityHuman)/block [24/78]", "head Container/a(int, int, InventoryClickType, EntityHuman)/block [25/78]", """
                                    // CraftBukkit start - Store a reference, don't drop unless > 0
                                    ItemStack carried = playerinventory.getCarried();
                                    if (carried.count > 0) {
                                        entityhuman.drop(carried.cloneAndSubtract(1), true);
                                    }

                                    if (carried.count == 0) {
                                        // CraftBukkit end
        """);
        source.insert("tail Container/a(int, int, InventoryClickType, EntityHuman)/block [39/78]", """
                                        // CraftBukkit start - Update client cursor if we didn't empty it
                                        } else if (entityhuman instanceof EntityPlayer) {
                                            ((EntityPlayer) entityhuman).playerConnection.sendPacket(new PacketPlayOutSetSlot(-1, -1, entityhuman.inventory.getCarried()));
        """);
        source.insert("after Container/a(int, int, InventoryClickType, EntityHuman)/if [31/64]", """
                                        // CraftBukkit end
        """);
        source.insert("tail Container/a(int, int, InventoryClickType, EntityHuman)/block [49/78]", """
                                            // CraftBukkit start - Update client cursor if we didn't empty it
                                            } else if (entityhuman instanceof EntityPlayer) {
                                                ((EntityPlayer) entityhuman).playerConnection.sendPacket(new PacketPlayOutSetSlot(-1, -1, entityhuman.inventory.getCarried()));
        """);
        source.insert("after Container/a(int, int, InventoryClickType, EntityHuman)/if [40/64]", """
                                            // CraftBukkit end
        """);
        source.replace("before Container/a(int, int, InventoryClickType, EntityHuman)/if [45/66]", "after Container/a(int, int, InventoryClickType, EntityHuman)/plus [2/2]", """
                                        // CraftBukkit start - itemstack3.getMaxStackSize() -> maxStack
                                        int maxStack = Math.min(itemstack3.getMaxStackSize(), slot2.getMaxStackSize());
                                        if (j1 > 0 && j1 + itemstack3.count <= maxStack) {
                                            // CraftBukkit end
        """);
        source.insert("tail Container/a(int, int, InventoryClickType, EntityHuman)/block [52/78]", """
                                        // CraftBukkit start - Update client cursor if we didn't empty it
                                        } else if (entityhuman instanceof EntityPlayer) {
                                            ((EntityPlayer) entityhuman).playerConnection.sendPacket(new PacketPlayOutSetSlot(-1, -1, entityhuman.inventory.getCarried()));
        """);
        source.insert("after Container/a(int, int, InventoryClickType, EntityHuman)/if [43/64]", """
                                        // CraftBukkit end
        """);
        source.insert("after Container/a(int, int, InventoryClickType, EntityHuman)/call f", """
                                // CraftBukkit start - Make sure the client has the right slot contents
                                if (entityhuman instanceof EntityPlayer && slot2.getMaxStackSize() != 64) {
                                    ((EntityPlayer) entityhuman).playerConnection.sendPacket(new PacketPlayOutSetSlot(this.windowId, slot2.rawSlotIndex, slot2.getItem()));
                                    // Updating a crafting inventory makes the client reset the result slot, have to send it again
                                    if (this.getBukkitView().getType() == InventoryType.WORKBENCH || this.getBukkitView().getType() == InventoryType.CRAFTING) {
                                        ((EntityPlayer) entityhuman).playerConnection.sendPacket(new PacketPlayOutSetSlot(this.windowId, 0, this.getSlot(0).getItem()));
                                    }
                                }
                                // CraftBukkit end
        """);
        source.replace("Container/a(ItemStack, int, int, boolean)/less_than_equal", """
                            // CraftBukkit start - itemstack.getMaxStackSize() -> maxStack
                            int maxStack = Math.min(itemstack.getMaxStackSize(), slot.getMaxStackSize());
                            if (l <= maxStack) {
        """);
        source.replace("before Container/a(ItemStack, int, int, boolean)/if [5/10]", "before Container/a(ItemStack, int, int, boolean)/call f [2/3]", """
                            } else if (itemstack1.count < maxStack) {
                                itemstack.count -= maxStack - itemstack1.count;
                                itemstack1.count = maxStack;
                                // CraftBukkit end
        """);
    }
}
