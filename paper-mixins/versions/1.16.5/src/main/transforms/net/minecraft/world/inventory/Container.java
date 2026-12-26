package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Container implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access server", """
        import net.minecraft.network.chat.ChatComponentText;
        """);
        source.insert("after access TileEntity", """

        // CraftBukkit start
        import com.google.common.base.Preconditions;
        import java.util.HashMap;
        import java.util.Map;
        import net.minecraft.network.chat.IChatBaseComponent;
        import net.minecraft.network.protocol.game.PacketPlayOutSetSlot;
        import org.bukkit.craftbukkit.inventory.CraftInventory;
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.event.Event.Result;
        import org.bukkit.event.inventory.InventoryDragEvent;
        import org.bukkit.event.inventory.InventoryType;
        import org.bukkit.inventory.InventoryView;
        // CraftBukkit end
        """);
        source.insert("after Container/k", """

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
            private IChatBaseComponent title;
            public final IChatBaseComponent getTitle() {
                // Paper start - return chat component with empty text instead of throwing error
                // Preconditions.checkState(this.title != null, "Title not set");
                if(this.title == null){
                    return new ChatComponentText("");
                }
                // Paper end
                return this.title;
            }
            public final void setTitle(IChatBaseComponent title) {
                Preconditions.checkState(this.title == null, "Title already set");
                this.title = title;
            }
            // CraftBukkit end
        """);
        source.replace("before Container/a(ContainerProperty)", "head Container/a(ContainerProperty)", """
            protected ContainerProperty addDataSlot(ContainerProperty containerproperty) { return a(containerproperty); } protected ContainerProperty a(ContainerProperty containerproperty) { // Paper - OBFHELPER
        """);
        source.insert("before Container/c()", """
            public final void notifyListeners() { this.c(); } // Paper - OBFHELPER
        """);
        source.replace("Container/b(int, int, InventoryClickType, EntityHuman)/slot", """
                        Slot slot = i < this.slots.size() ? this.slots.get(i) : null; // Paper - Ensure drag in bounds
        """);
        source.insert("before Container/b(int, int, InventoryClickType, EntityHuman)/while_loop", """
                            Map<Integer, ItemStack> draggedSlots = new HashMap<Integer, ItemStack>(); // CraftBukkit - Store slots from drag in map (raw slot id -> new stack)
        """);
        source.replace("after Container/b(int, int, InventoryClickType, EntityHuman)/minus_assignment", "tail Container/b(int, int, InventoryClickType, EntityHuman)/block [13/69]", """
                                    // slot1.set(itemstack4);
                                    draggedSlots.put(slot1.rawSlotIndex, itemstack4); // CraftBukkit - Put in map instead of setting
        """);
        source.replace("before Container/b(int, int, InventoryClickType, EntityHuman)/call setCount [2/3]", "tail Container/b(int, int, InventoryClickType, EntityHuman)/block [11/69]", """
                            // CraftBukkit start - InventoryDragEvent
                            InventoryView view = getBukkitView();
                            org.bukkit.inventory.ItemStack newcursor = CraftItemStack.asCraftMirror(itemstack2);
                            newcursor.setAmount(k);
                            Map<Integer, org.bukkit.inventory.ItemStack> eventmap = new HashMap<Integer, org.bukkit.inventory.ItemStack>();
                            for (Map.Entry<Integer, ItemStack> ditem : draggedSlots.entrySet()) {
                                eventmap.put(ditem.getKey(), CraftItemStack.asBukkitCopy(ditem.getValue()));
                            }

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
        source.replace("head Container/b(int, int, InventoryClickType, EntityHuman)/block [21/69]", "after Container/b(int, int, InventoryClickType, EntityHuman)/call drop [1/4]", """
                                    // CraftBukkit start
                                    ItemStack carried = playerinventory.getCarried();
        """);
        source.insert("tail Container/b(int, int, InventoryClickType, EntityHuman)/block [21/69]", """
                                    entityhuman.drop(carried, true);
                                    // CraftBukkit start
        """);
        source.insert("tail Container/b(int, int, InventoryClickType, EntityHuman)/block [29/69]", """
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
        source.replace("Container/b(EntityHuman)/call drop", """
                    // CraftBukkit start - SPIGOT-4556
                    ItemStack carried = playerinventory.getCarried();
        """);
        source.insert("after Container/b(EntityHuman)/call setCarried", """
                    entityhuman.drop(carried, false);
                    // CraftBukkit end
        """);
        source.insert("before Container/a(int, int)", """
            public void setData(int index, int value) { this.a(index, value); } // Paper - OBFHELPER
        """);
    }
}
