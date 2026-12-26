package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractContainerMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access server", """
        import net.minecraft.network.chat.Component;
        import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
        """);
        source.insert("after AbstractContainerMenu/suppressRemoteUpdates", """
            // CraftBukkit start
            public boolean checkReachable = true;
            public abstract org.bukkit.inventory.InventoryView getBukkitView();
            public void transferTo(AbstractContainerMenu other, org.bukkit.craftbukkit.entity.CraftHumanEntity player) {
                org.bukkit.inventory.InventoryView source = this.getBukkitView(), destination = other.getBukkitView();
                ((org.bukkit.craftbukkit.inventory.CraftInventory) source.getTopInventory()).getInventory().onClose(player);
                ((org.bukkit.craftbukkit.inventory.CraftInventory) source.getBottomInventory()).getInventory().onClose(player);
                ((org.bukkit.craftbukkit.inventory.CraftInventory) destination.getTopInventory()).getInventory().onOpen(player);
                ((org.bukkit.craftbukkit.inventory.CraftInventory) destination.getBottomInventory()).getInventory().onOpen(player);
            }
            private Component title;
            public final Component getTitle() {
                // Paper start - return chat component with empty text instead of throwing error
                // Preconditions.checkState(this.title != null, "Title not set");
                if (this.title == null){
                    return Component.literal("");
                }
                // Paper end - return chat component with empty text instead of throwing error
                return this.title;
            }
            public final void setTitle(Component title) {
                com.google.common.base.Preconditions.checkState(this.title == null, "Title already set");
                this.title = title;
            }
            // CraftBukkit end
        """);
        source.insert("after AbstractContainerMenu/sendAllDataToRemote()/call toIntArray", """
                    this.synchronizer.sendOffHandSlotChange(); // Paper - Sync offhand slot in menus; update player's offhand since the offhand slot is not added to the slots for menus but can be changed by swapping from a menu slot
        """);
        source.insert("before AbstractContainerMenu/removeSlotListener(ContainerListener)", """
            // CraftBukkit start
            public void broadcastCarriedItem() {
                this.remoteCarried = this.getCarried().copy();
                if (this.synchronizer != null) {
                    this.synchronizer.sendCarriedChange(this, this.remoteCarried);
                }
            }
            // CraftBukkit end

        """);
        source.replace("AbstractContainerMenu/triggerSlotListeners(int, ItemStack, Supplier<ItemStack>)/call slotChanged", """
                        containerListener.slotChanged(this, slotIndex, itemStack, itemStack1); // Paper - Add PlayerInventorySlotChangeEvent
        """);
        source.insert("before AbstractContainerMenu/doClick(int, int, ClickType, Player)/slot [1/4]", """
                        if (slotId < 0) return; // Paper - Add slot sanity checks to container clicks
        """);
        source.insert("after AbstractContainerMenu/doClick(int, int, ClickType, Player)/count [1/2]", """
                            java.util.Map<Integer, ItemStack> draggedSlots = new java.util.HashMap<>(); // CraftBukkit - Store slots from drag in map (raw slot id -> new stack)
        """);
        source.replace("after AbstractContainerMenu/doClick(int, int, ClickType, Player)/minus_assignment", "tail AbstractContainerMenu/doClick(int, int, ClickType, Player)/block [15/64]", """
                                    // slot1.setByPlayer(itemStack.copyWithCount(min1));
                                    draggedSlots.put(slot1.index, itemStack.copyWithCount(min1)); // CraftBukkit - Put in map instead of setting
                                }
                            }

                            // CraftBukkit start - InventoryDragEvent
                            org.bukkit.inventory.InventoryView view = this.getBukkitView();
                            org.bukkit.inventory.ItemStack newcursor = org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemStack);
                            newcursor.setAmount(count);
                            java.util.Map<Integer, org.bukkit.inventory.ItemStack> eventmap = new java.util.HashMap<>();
                            for (java.util.Map.Entry<Integer, ItemStack> ditem : draggedSlots.entrySet()) {
                                eventmap.put(ditem.getKey(), org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitCopy(ditem.getValue()));
                            }

                            // It's essential that we set the cursor to the new value here to prevent item duplication if a plugin closes the inventory.
                            ItemStack oldCursor = this.getCarried();
                            this.setCarried(org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(newcursor));

                            org.bukkit.event.inventory.InventoryDragEvent event = new org.bukkit.event.inventory.InventoryDragEvent(view, (newcursor.getType() != org.bukkit.Material.AIR ? newcursor : null), org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitCopy(oldCursor), this.quickcraftType == 1, eventmap);
                            player.level().getCraftServer().getPluginManager().callEvent(event);

                            // Whether or not a change was made to the inventory that requires an update.
                            boolean needsUpdate = event.getResult() != org.bukkit.event.Event.Result.DEFAULT;

                            if (event.getResult() != org.bukkit.event.Event.Result.DENY) {
                                for (java.util.Map.Entry<Integer, ItemStack> dslot : draggedSlots.entrySet()) {
                                    view.setItem(dslot.getKey(), org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitCopy(dslot.getValue()));
        """);
        source.insert("tail AbstractContainerMenu/doClick(int, int, ClickType, Player)/block [14/64]", """
                                // The only time the carried item will be set to null is if the inventory is closed by the server.
                                // If the inventory is closed by the server, then the cursor items are dropped.  This is why we change the cursor early.
                                if (this.getCarried() != null) {
                                    this.setCarried(org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getCursor()));
                                    needsUpdate = true;
                                }
                            } else {
                                this.setCarried(oldCursor);
        """);
        source.replace("before AbstractContainerMenu/doClick(int, int, ClickType, Player)/call setCount", "tail AbstractContainerMenu/doClick(int, int, ClickType, Player)/block [11/64]", """
                            if (needsUpdate && player instanceof ServerPlayer) {
                                this.sendAllDataToRemote();
                            }
                            // CraftBukkit end
        """);
        source.replace("head AbstractContainerMenu/doClick(int, int, ClickType, Player)/block [21/64]", "after AbstractContainerMenu/doClick(int, int, ClickType, Player)/call drop [1/5]", """
                                // CraftBukkit start
                                ItemStack carried = this.getCarried();
        """);
        source.insert("tail AbstractContainerMenu/doClick(int, int, ClickType, Player)/block [21/64]", """
                                player.drop(carried, true);
                                // CraftBukkit end
        """);
        source.insert("after AbstractContainerMenu/doClick(int, int, ClickType, Player)/call setChanged", """
                        // CraftBukkit start - Make sure the client has the right slot contents
                        if (player instanceof ServerPlayer serverPlayer && slot.getMaxStackSize() != 64) {
                            serverPlayer.connection.send(new ClientboundContainerSetSlotPacket(this.containerId, this.incrementStateId(), slot.index, slot.getItem()));
                            // Updating a crafting inventory makes the client reset the result slot, have to send it again
                            if (this.getBukkitView().getType() == org.bukkit.event.inventory.InventoryType.WORKBENCH || this.getBukkitView().getType() == org.bukkit.event.inventory.InventoryType.CRAFTING) {
                                serverPlayer.connection.send(new ClientboundContainerSetSlotPacket(this.containerId, this.incrementStateId(), 0, this.getSlot(0).getItem()));
                            }
                        }
                        // CraftBukkit end
        """);
        source.insert("before AbstractContainerMenu/doClick(int, int, ClickType, Player)/item", """
                    if (slotId < 0) return; // Paper - Add slot sanity checks to container clicks
        """);
        source.insert("before AbstractContainerMenu/removed(Player)/use dropOrPlaceInInventory", """
                        this.setCarried(ItemStack.EMPTY); // CraftBukkit - SPIGOT-4556 - from below
        """);
        source.replace("AbstractContainerMenu/removed(Player)/access EMPTY", """
                        // this.setCarried(ItemStack.EMPTY); // CraftBukkit - moved up
        """);
        source.insert("head AbstractContainerMenu/moveItemStackTo(ItemStack, int, int, boolean)", """
                // Paper start - Add PlayerTradeEvent and PlayerPurchaseEvent
                return this.moveItemStackTo(stack, startIndex, endIndex, reverseDirection, false);
            }
            protected boolean moveItemStackTo(ItemStack stack, int startIndex, int endIndex, boolean reverseDirection, boolean isCheck) {
                if (isCheck) {
                    stack = stack.copy();
                }
                // Paper end - Add PlayerTradeEvent and PlayerPurchaseEvent
        """);
        source.insert("before AbstractContainerMenu/moveItemStackTo(ItemStack, int, int, boolean)/call isSameItemSameComponents", """
                        // Paper start - Add PlayerTradeEvent and PlayerPurchaseEvent; clone if only a check
                        if (isCheck) {
                            item = item.copy();
                        }
                        // Paper end - Add PlayerTradeEvent and PlayerPurchaseEvent
        """);
        source.insert("before AbstractContainerMenu/moveItemStackTo(ItemStack, int, int, boolean)/use slot [3/4]", """
                                if (!isCheck) { // Paper - Add PlayerTradeEvent and PlayerPurchaseEvent
        """);
        source.insert("before AbstractContainerMenu/moveItemStackTo(ItemStack, int, int, boolean)/use flag [1/4]", """
                                } // Paper - Add PlayerTradeEvent and PlayerPurchaseEvent
        """);
        source.insert("before AbstractContainerMenu/moveItemStackTo(ItemStack, int, int, boolean)/use slot [4/4]", """
                                 if (!isCheck) { // Paper - Add PlayerTradeEvent and PlayerPurchaseEvent
        """);
        source.insert("before AbstractContainerMenu/moveItemStackTo(ItemStack, int, int, boolean)/use flag [2/4]", """
                                } // Paper - Add PlayerTradeEvent and PlayerPurchaseEvent
        """);
        source.insert("before AbstractContainerMenu/moveItemStackTo(ItemStack, int, int, boolean)/use itemx", """
                        // Paper start - Add PlayerTradeEvent and PlayerPurchaseEvent
                        if (isCheck) {
                            itemx = itemx.copy();
                        }
                        // Paper end - Add PlayerTradeEvent and PlayerPurchaseEvent
        """);
        source.insert("before AbstractContainerMenu/moveItemStackTo(ItemStack, int, int, boolean)/call min", """
                            // Paper start - Add PlayerTradeEvent and PlayerPurchaseEvent
                            if (isCheck) {
                                stack.shrink(Math.min(stack.getCount(), i1));
                            } else {
                            // Paper end - Add PlayerTradeEvent and PlayerPurchaseEvent
        """);
        source.insert("before AbstractContainerMenu/moveItemStackTo(ItemStack, int, int, boolean)/use flag [3/4]", """
                            } // Paper - Add PlayerTradeEvent and PlayerPurchaseEvent
        """);
        source.insert("head AbstractContainerMenu/getCarried()", """
                // CraftBukkit start
                if (this.carried.isEmpty()) {
                    this.setCarried(ItemStack.EMPTY);
                }
                // CraftBukkit end
        """);
        source.insert("tail AbstractContainerMenu", """

            // Paper start - Add missing InventoryHolders
            // The reason this is a supplier, is that the createHolder method uses the bukkit InventoryView#getTopInventory to get the inventory in question
            // and that can't be obtained safely until the AbstractContainerMenu has been fully constructed. Using a supplier lazily
            // initializes the InventoryHolder safely.
            protected final Supplier<org.bukkit.inventory.BlockInventoryHolder> createBlockHolder(final ContainerLevelAccess context) {
                //noinspection ConstantValue
                com.google.common.base.Preconditions.checkArgument(context != null, "context was null");
                return () -> context.createBlockHolder(this);
            }
            // Paper end - Add missing InventoryHolders
        """);
    }
}
