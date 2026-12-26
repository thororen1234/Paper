package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Container implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Set", """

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
        source.replace("before Container/b()/if", "before Container/b()/equal_to", """
                    if (!ItemStack.fastMatches(itemstack1, itemstack) || (tickCount % 20 == 0 && !ItemStack.matches(itemstack1, itemstack))) { // Spigot
        """);
        source.insert("after Container/b()/block [2/4]", """
                tickCount++; // Spigot
        """);
        source.replace("Container/clickItem(int, int, int, EntityHuman)/slot", """
                        Slot slot = i < this.c.size() ? this.c.get(i) : null; // Paper - Ensure drag in bounds
        """);
        source.insert("before Container/clickItem(int, int, int, EntityHuman)/while_loop", """
                            Map<Integer, ItemStack> draggedSlots = new HashMap<Integer, ItemStack>(); // CraftBukkit - Store slots from drag in map (raw slot id -> new stack)
        """);
        source.replace("after Container/clickItem(int, int, int, EntityHuman)/minus_assignment", "tail Container/clickItem(int, int, int, EntityHuman)/block [13/69]", """
                                    // slot1.set(itemstack2);
                                    draggedSlots.put(slot1.rawSlotIndex, itemstack2); // CraftBukkit - Put in map instead of setting
        """);
        source.replace("before Container/clickItem(int, int, int, EntityHuman)/assignment [8/38]", "tail Container/clickItem(int, int, int, EntityHuman)/block [16/69]", """
                            // CraftBukkit start - InventoryDragEvent
                            InventoryView view = getBukkitView();
                            org.bukkit.inventory.ItemStack newcursor = CraftItemStack.asCraftMirror(itemstack1);
                            newcursor.setAmount(l);
                            Map<Integer, org.bukkit.inventory.ItemStack> eventmap = new HashMap<Integer, org.bukkit.inventory.ItemStack>();
                            for (Map.Entry<Integer, ItemStack> ditem : draggedSlots.entrySet()) {
                                eventmap.put(ditem.getKey(), CraftItemStack.asBukkitCopy(ditem.getValue()));
        """);
        source.replace("before Container/clickItem(int, int, int, EntityHuman)/call setCarried [1/8]", "tail Container/clickItem(int, int, int, EntityHuman)/block [11/69]", """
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
        source.replace("head Container/clickItem(int, int, int, EntityHuman)/block [24/69]", "head Container/clickItem(int, int, int, EntityHuman)/block [25/69]", """
                                    // CraftBukkit start - Store a reference
                                    ItemStack itemstack4 = playerinventory.getCarried();
                                    if (itemstack4.count > 0) {
                                        entityhuman.drop(itemstack4.cloneAndSubtract(1), true);
                                    }

                                    if (itemstack4.count == 0) {
                                        // CraftBukkit end
        """);
        source.insert("tail Container/clickItem(int, int, int, EntityHuman)/block [39/69]", """
                                        // CraftBukkit start - Update client cursor if we didn't empty it
                                        } else if (entityhuman instanceof EntityPlayer) {
                                            ((EntityPlayer) entityhuman).playerConnection.sendPacket(new PacketPlayOutSetSlot(-1, -1, entityhuman.inventory.getCarried()));
        """);
        source.insert("after Container/clickItem(int, int, int, EntityHuman)/if [31/58]", """
                                        // CraftBukkit end
        """);
        source.insert("tail Container/clickItem(int, int, int, EntityHuman)/block [47/69]", """
                                            // CraftBukkit start - Update client cursor if we didn't empty it
                                            } else if (entityhuman instanceof EntityPlayer) {
                                                ((EntityPlayer) entityhuman).playerConnection.sendPacket(new PacketPlayOutSetSlot(-1, -1, entityhuman.inventory.getCarried()));
        """);
        source.insert("after Container/clickItem(int, int, int, EntityHuman)/if [39/58]", """
                                            // CraftBukkit end
        """);
        source.replace("before Container/clickItem(int, int, int, EntityHuman)/if [44/60]", "after Container/clickItem(int, int, int, EntityHuman)/plus [2/2]", """
                                        // CraftBukkit start - itemstack4.getMaxStackSize() -> maxStack
                                        int maxStack = Math.min(itemstack4.getMaxStackSize(), slot2.getMaxStackSize());
                                        if (k1 > 0 && k1 + itemstack4.count <= maxStack) {
        """);
        source.insert("tail Container/clickItem(int, int, int, EntityHuman)/block [50/69]", """
                                        // CraftBukkit start - Update client cursor if we didn't empty it
                                        } else if (entityhuman instanceof EntityPlayer) {
                                            ((EntityPlayer) entityhuman).playerConnection.sendPacket(new PacketPlayOutSetSlot(-1, -1, entityhuman.inventory.getCarried()));
        """);
        source.insert("after Container/clickItem(int, int, int, EntityHuman)/if [42/58]", """
                                        // CraftBukkit end
        """);
        source.insert("after Container/clickItem(int, int, int, EntityHuman)/call f", """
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
        """);
        source.insert("after Container/a(ItemStack, int, int, boolean)/if [4/9]", """
                            // CraftBukkit end
        """);
    }
}
