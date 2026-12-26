package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractContainerMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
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

                private net.minecraft.network.chat.@Nullable Component title;
                public final net.minecraft.network.chat.Component getTitle() {
                    // Paper start - return chat component with empty text instead of throwing error
                    if (this.title == null) {
                        return net.minecraft.network.chat.Component.empty();
                    }
                    // Paper end - return chat component with empty text instead of throwing error
                    return this.title;
                }

                public final void setTitle(net.minecraft.network.chat.Component title) {
                    com.google.common.base.Preconditions.checkState(this.title == null, "Title already set");
                    this.title = title;
                }

                public void startOpen() {}
                // CraftBukkit end
            """);
            source.insert("after AbstractContainerMenu/sendAllDataToRemote()/call toIntArray", """
                        this.synchronizer.sendOffHandSlotChange(); // Paper - Sync offhand slot in menus; update player's offhand since the offhand slot is not added to the slots for menus but can be changed by swapping from a menu slot
                    }
                }

                // Paper start
                public void forceHeldSlot(final net.minecraft.world.InteractionHand hand) {
                    this.sendAllDataToRemote();
                }

                public void forceHeldSlotAndArmor(final net.minecraft.world.InteractionHand hand) {
                    this.sendAllDataToRemote();
                }

                public void forceSlot(final Container container, final int slot) {
                    final int slotsIndex = this.findSlot(container, slot).orElse(-1);
                    if (slotsIndex == -1) {
                        return;
                    }

                    final ItemStack item = this.slots.get(slotsIndex).getItem();
                    this.remoteSlots.get(slotsIndex).force(item);

                    if (this.synchronizer != null) {
                        this.synchronizer.sendSlotChange(this, slotsIndex, item.copy());
            """);
            source.insert("after AbstractContainerMenu/sendAllDataToRemote()", """
                // Paper end

                // CraftBukkit start - from synchronizeCarriedToRemote
                public void broadcastCarriedItem() {
                    ItemStack carried = this.getCarried();
                    this.remoteCarried.force(carried);
                    if (this.synchronizer != null) {
                        this.synchronizer.sendCarriedChange(this, carried.copy());
                    }
                }
                // CraftBukkit end
            """);
        } else {
            source.insert("after AbstractContainerMenu/suppressRemoteUpdates", """
                // CraftBukkit start
                public boolean checkReachable = true;
                public java.util.function.@Nullable Predicate<? super org.bukkit.entity.HumanEntity> validator; // Paper - InventoryViewBuilder#validator
                public abstract org.bukkit.inventory.InventoryView getBukkitView();

                public void transferTo(AbstractContainerMenu other, org.bukkit.craftbukkit.entity.CraftHumanEntity player) {
                    org.bukkit.inventory.InventoryView source = this.getBukkitView(), destination = other.getBukkitView();
                    ((org.bukkit.craftbukkit.inventory.CraftInventory) source.getTopInventory()).getInventory().onClose(player);
                    ((org.bukkit.craftbukkit.inventory.CraftInventory) source.getBottomInventory()).getInventory().onClose(player);
                    ((org.bukkit.craftbukkit.inventory.CraftInventory) destination.getTopInventory()).getInventory().onOpen(player);
                    ((org.bukkit.craftbukkit.inventory.CraftInventory) destination.getBottomInventory()).getInventory().onOpen(player);
                }

                private net.minecraft.network.chat.@Nullable Component title;
                public final net.minecraft.network.chat.Component getTitle() {
                    // Paper start - return chat component with empty text instead of throwing error
                    if (this.title == null) {
                        return net.minecraft.network.chat.Component.empty();
                    }
                    // Paper end - return chat component with empty text instead of throwing error
                    return this.title;
                }

                public final void setTitle(net.minecraft.network.chat.Component title) {
                    com.google.common.base.Preconditions.checkState(this.title == null, "Title already set");
                    this.title = title;
                }

                public void startOpen() {}
                // CraftBukkit end
            """);
            source.insert("after AbstractContainerMenu/sendAllDataToRemote()/call toIntArray", """
                        this.synchronizer.sendOffHandSlotChange(); // Paper - Sync offhand slot in menus; update player's offhand since the offhand slot is not added to the slots for menus but can be changed by swapping from a menu slot
            """);
            source.insert("before AbstractContainerMenu/removeSlotListener(ContainerListener)", """
                // Paper start
                public void forceHeldSlot(final net.minecraft.world.InteractionHand hand) {
                    this.sendAllDataToRemote();
                }

                public void forceHeldSlotAndArmor(final net.minecraft.world.InteractionHand hand) {
                    this.sendAllDataToRemote();
                }

                public void forceSlot(final Container container, final int slot) {
                    final int slotsIndex = this.findSlot(container, slot).orElse(-1);
                    if (slotsIndex == -1) {
                        return;
                    }

                    final ItemStack item = this.slots.get(slotsIndex).getItem();
                    this.remoteSlots.get(slotsIndex).force(item);

                    if (this.synchronizer != null) {
                        this.synchronizer.sendSlotChange(this, slotsIndex, item.copy());
                    }
                }
                // Paper end

                // CraftBukkit start - from synchronizeCarriedToRemote
                public void broadcastCarriedItem() {
                    ItemStack carried = this.getCarried();
                    this.remoteCarried.force(carried);
                    if (this.synchronizer != null) {
                        this.synchronizer.sendCarriedChange(this, carried.copy());
                    }
                }
                // CraftBukkit end

            """);
        }
        source.replace("AbstractContainerMenu/triggerSlotListeners(int, ItemStack, Supplier<ItemStack>)/call slotChanged", """
                        containerListener.slotChanged(this, i, localExpected, newItem); // Paper - Add PlayerInventorySlotChangeEvent
        """);
        source.insert("before AbstractContainerMenu/doClick(int, int, ContainerInput, Player)/call get [1/8]", """
                        if (slotIndex < 0) return; // Paper - Add slot sanity checks to container clicks
        """);
        source.insert("after AbstractContainerMenu/doClick(int, int, ContainerInput, Player)/remaining", """
                            it.unimi.dsi.fastutil.ints.Int2ObjectMap<net.minecraft.world.item.ItemStack> draggedSlots = new it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap<>(); // CraftBukkit - Store slots from drag in map (raw slot id -> new stack)
        """);
        source.replace("AbstractContainerMenu/doClick(int, int, ContainerInput, Player)/call copyWithCount", """
                                    // slot.setByPlayer(source.copyWithCount(newCount));
                                    draggedSlots.put(slot.index, source.copyWithCount(newCount)); // CraftBukkit - Put in map instead of setting
        """);
        if (source.version().equals("26.3")) {
            source.replace("before AbstractContainerMenu/doClick(int, int, ContainerInput, Player)/call setCount", "after AbstractContainerMenu/doClick(int, int, ContainerInput, Player)/call setCarried [1/7]", """
                                // CraftBukkit start - InventoryDragEvent
                                org.bukkit.inventory.InventoryView view = this.getBukkitView();
                                org.bukkit.inventory.ItemStack newCarried = org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(source);
                                newCarried.setAmount(remaining);
                                java.util.Map<Integer, org.bukkit.inventory.ItemStack> eventMap = new java.util.HashMap<>();
                                for (it.unimi.dsi.fastutil.ints.Int2ObjectMap.Entry<net.minecraft.world.item.ItemStack> entry : draggedSlots.int2ObjectEntrySet()) {
                                    eventMap.put(entry.getIntKey(), org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitCopy(entry.getValue()));
                                }

                                // It's essential that we set the cursor to the new value here to prevent item duplication if a plugin closes the inventory.
                                ItemStack oldCarried = this.getCarried();
                                this.setCarried(org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(newCarried));

                                org.bukkit.event.inventory.InventoryDragEvent event = new org.bukkit.event.inventory.InventoryDragEvent(
                                    view,
                                    newCarried,
                                    org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitCopy(oldCarried),
                                    this.quickcraftType == QUICKCRAFT_TYPE_GREEDY,
                                    eventMap
                                );
                                event.callEvent();

                                if (event.getResult() != org.bukkit.event.Event.Result.DENY) {
                                    for (final it.unimi.dsi.fastutil.ints.Int2ObjectMap.Entry<net.minecraft.world.item.ItemStack> entry : draggedSlots.int2ObjectEntrySet()) {
                                        view.setItem(entry.getIntKey(), org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitCopy(entry.getValue()));
                                    }
                                    this.setCarried(org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getCursor()));
                                } else {
                                    this.setCarried(oldCarried);
                                }
                                // CraftBukkit end
            """);
        } else {
            source.replace("before AbstractContainerMenu/doClick(int, int, ContainerInput, Player)/call setCount", "after AbstractContainerMenu/doClick(int, int, ContainerInput, Player)/call setCarried [1/7]", """
                                // CraftBukkit start - InventoryDragEvent
                                org.bukkit.inventory.InventoryView view = this.getBukkitView();
                                org.bukkit.inventory.ItemStack newCarried = org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(source);
                                newCarried.setAmount(remaining);
                                java.util.Map<Integer, org.bukkit.inventory.ItemStack> eventMap = new java.util.HashMap<>();
                                for (it.unimi.dsi.fastutil.ints.Int2ObjectMap.Entry<net.minecraft.world.item.ItemStack> entry : draggedSlots.int2ObjectEntrySet()) {
                                    eventMap.put(entry.getIntKey(), org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitCopy(entry.getValue()));
                                }

                                // It's essential that we set the cursor to the new value here to prevent item duplication if a plugin closes the inventory.
                                ItemStack oldCarried = this.getCarried();
                                this.setCarried(org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(newCarried));

                                org.bukkit.event.inventory.InventoryDragEvent event = new org.bukkit.event.inventory.InventoryDragEvent(
                                    view,
                                    newCarried,
                                    org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitCopy(oldCarried),
                                    this.quickcraftType == QUICKCRAFT_TYPE_GREEDY,
                                    eventMap
                                );
                                event.callEvent();

                                if (event.getResult() != org.bukkit.event.Event.Result.DENY) {
                                    for (final it.unimi.dsi.fastutil.ints.Int2ObjectMap.Entry<net.minecraft.world.item.ItemStack> entry : draggedSlots.int2ObjectEntrySet()) {
                                        this.getSlot(entry.getIntKey()).setByPlayer(entry.getValue());
                                    }
                                    this.setCarried(org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getCursor()));
                                } else {
                                    this.setCarried(oldCarried);
                                }
                                // CraftBukkit end
            """);
        }
        source.replace("AbstractContainerMenu/doClick(int, int, ContainerInput, Player)/call drop [1/5]", """
                                // CraftBukkit start
                                ItemStack carried = this.getCarried();
        """);
        source.insert("before AbstractContainerMenu/doClick(int, int, ContainerInput, Player)/block [22/64]", """
                                player.drop(carried, true, Prediction.PREDICTED);
                                // CraftBukkit end
        """);
        if (source.version().equals("26.3")) {
            source.insert("after AbstractContainerMenu/doClick(int, int, ContainerInput, Player)/call setChanged", """
                            // CraftBukkit start - Make sure the client has the right slot contents
                            if (player instanceof ServerPlayer serverPlayer && slot.getMaxStackSize() != Container.MAX_STACK) {
                                serverPlayer.connection.send(new net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket(this.containerId, this.incrementStateId(), slot.index, slot.getItem()));
                                // Updating a crafting inventory makes the client reset the result slot, have to send it again
                                if (this.getBukkitView().getType() == org.bukkit.event.inventory.InventoryType.WORKBENCH || this.getBukkitView().getType() == org.bukkit.event.inventory.InventoryType.CRAFTING) {
                                    serverPlayer.connection.send(new net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket(this.containerId, this.incrementStateId(), 0, this.getSlot(0).getItem()));
                                }
                            }
                            // CraftBukkit end
            """);
        } else {
            source.insert("after AbstractContainerMenu/doClick(int, int, ContainerInput, Player)/call setChanged", """
                            // CraftBukkit start - Make sure the client has the right slot contents
                            if (player instanceof ServerPlayer serverPlayer && slot.container.getMaxStackSize() != Container.MAX_STACK) { // Paper - only a container limit the client cannot know of; a slot's own limit is part of the menu the client builds
                                serverPlayer.connection.send(new net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket(this.containerId, this.incrementStateId(), slot.index, slot.getItem()));
                                // Updating a crafting inventory makes the client reset the result slot, have to send it again
                                if (this.getBukkitView().getType() == org.bukkit.event.inventory.InventoryType.WORKBENCH || this.getBukkitView().getType() == org.bukkit.event.inventory.InventoryType.CRAFTING) {
                                    serverPlayer.connection.send(new net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket(this.containerId, this.incrementStateId(), 0, this.getSlot(0).getItem()));
                                }
                            }
                            // CraftBukkit end
            """);
        }
        source.insert("after AbstractContainerMenu/doClick(int, int, ContainerInput, Player)/access SWAP", """
                    if (slotIndex < 0) return; // Paper - Add slot sanity checks to container clicks
        """);
        source.replace("AbstractContainerMenu/doClick(int, int, ContainerInput, Player)/call drop [5/5]", """
                            // CraftBukkit start - SPIGOT-8010: break loop
                            if (player.drop(itemStack, true, Prediction.PREDICTED) == null) {
                                break;
                            }
                            // CraftBukkit end - SPIGOT-8010: break loop
        """);
        source.insert("before AbstractContainerMenu/removed(Player)/call dropOrPlaceInInventory", """
                        this.setCarried(ItemStack.EMPTY); // CraftBukkit - SPIGOT-4556 - from below
        """);
        source.replace("AbstractContainerMenu/removed(Player)/call setCarried", "                // this.setCarried(ItemStack.EMPTY); // CraftBukkit - moved up\n");
        source.replace("AbstractContainerMenu/dropOrPlaceInInventory(Player, ItemStack)/call isRemoved", """
                    boolean playerRemovedNotChangingDimension = !serverPlayer.isAlive() && serverPlayer.getRemovalReason() != Entity.RemovalReason.CHANGED_DIMENSION; // Paper - Make sure player is dead (https://github.com/PaperMC/Paper/pull/13002)
        """);
        if (source.version().equals("26.4.1")) {
            source.insert("before AbstractContainerMenu/stillValid(Player)", """
                @org.jetbrains.annotations.ApiStatus.OverrideOnly // Paper - InventoryViewBuilder#validator; use stillValidWithApi
            """);
            source.insert("before AbstractContainerMenu/moveItemStackTo(ItemStack, int, int, boolean)", """
                // Paper start - InventoryViewBuilder#validator
                public final boolean stillValidWithApi(final Player player) {
                    if (!this.stillValid(player)) {
                        return false;
                    }
                    if (this.validator == null) {
                        return true;
                    }
                    try {
                        return this.validator.test(player.getBukkitEntity());
                    } catch (final Exception e) {
                        LOGGER.error("Exception testing validator of menu {} for player {}", this, player.getScoreboardName(), e);
                        return false;
                    }
                }
                // Paper end - InventoryViewBuilder#validator

            """);
        }
        source.insert("before AbstractContainerMenu/moveItemStackTo(ItemStack, int, int, boolean)/anythingChanged", """
                // Paper start - Add PlayerTradeEvent and PlayerPurchaseEvent
                return this.moveItemStackTo(itemStack, startSlot, endSlot, backwards, false);
            }
            protected boolean moveItemStackTo(ItemStack itemStack, final int startSlot, final int endSlot, final boolean backwards, final boolean isCheck) { // Paper - Add PlayerTradeEvent and PlayerPurchaseEvent - non-final itemStack
                if (isCheck) {
                    itemStack = itemStack.copy();
                }
                // Paper end - Add PlayerTradeEvent and PlayerPurchaseEvent
        """);
        source.insert("before AbstractContainerMenu/moveItemStackTo(ItemStack, int, int, boolean)/call isSameItemSameComponents", """
                        // Paper start - Add PlayerTradeEvent and PlayerPurchaseEvent; clone if only a check
                        if (isCheck) {
                            target = target.copy();
                        }
                        // Paper end - Add PlayerTradeEvent and PlayerPurchaseEvent
        """);
        source.insert("before AbstractContainerMenu/moveItemStackTo(ItemStack, int, int, boolean)/call setChanged [1/3]", """
                                if (!isCheck) { // Paper - Add PlayerTradeEvent and PlayerPurchaseEvent
        """);
        source.insert("before AbstractContainerMenu/moveItemStackTo(ItemStack, int, int, boolean)/use anythingChanged [1/4]", """
                                } // Paper - Add PlayerTradeEvent and PlayerPurchaseEvent
        """);
        source.insert("before AbstractContainerMenu/moveItemStackTo(ItemStack, int, int, boolean)/call setChanged [2/3]", """
                                if (!isCheck) { // Paper - Add PlayerTradeEvent and PlayerPurchaseEvent
        """);
        source.insert("before AbstractContainerMenu/moveItemStackTo(ItemStack, int, int, boolean)/use anythingChanged [2/4]", """
                                } // Paper - Add PlayerTradeEvent and PlayerPurchaseEvent
        """);
        source.insert("before AbstractContainerMenu/moveItemStackTo(ItemStack, int, int, boolean)/call mayPlace", """
                        // Paper start - Add PlayerTradeEvent and PlayerPurchaseEvent
                        if (isCheck) {
                            target = target.copy();
                        }
                        // Paper end - Add PlayerTradeEvent and PlayerPurchaseEvent
        """);
        source.insert("before AbstractContainerMenu/moveItemStackTo(ItemStack, int, int, boolean)/call min", """
                            // Paper start - Add PlayerTradeEvent and PlayerPurchaseEvent
                            if (isCheck) {
                                itemStack.shrink(Math.min(itemStack.getCount(), maxStackSize));
                            } else {
                            // Paper end - Add PlayerTradeEvent and PlayerPurchaseEvent
        """);
        source.insert("before AbstractContainerMenu/moveItemStackTo(ItemStack, int, int, boolean)/use anythingChanged [3/4]", """
                            } // Paper - Add PlayerTradeEvent and PlayerPurchaseEvent
        """);
        source.insert("before AbstractContainerMenu/getCarried()/use this", """
                // CraftBukkit start
                if (this.carried.isEmpty()) {
                    this.setCarried(ItemStack.EMPTY);
                }
                // CraftBukkit end
        """);
        source.insert("after AbstractContainerMenu/incrementStateId()", """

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
