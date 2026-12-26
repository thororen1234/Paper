package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractContainerMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head AbstractContainerMenu/getTitle()", "before AbstractContainerMenu/getTitle()/return", """
                // Paper start - return chat component with empty text instead of throwing error
                // Preconditions.checkState(this.title != null, "Title not set");
                if (this.title == null){
                    return Component.literal("");
                }
                // Paper end - return chat component with empty text instead of throwing error
        """);
        source.insert("after AbstractContainerMenu/sendAllDataToRemote()/call toIntArray", """
                    this.synchronizer.sendOffHandSlotChange(); // Paper - Sync offhand slot in menus; update player's offhand since the offhand slot is not added to the slots for menus but can be changed by swapping from a menu slot
        """);
        source.replace("AbstractContainerMenu/triggerSlotListeners(int, ItemStack, Supplier<ItemStack>)/call slotChanged", """
                        icrafting.slotChanged(this, slot, itemstack1, itemstack2); // Paper - Add PlayerInventorySlotChangeEvent
        """);
        source.replace("before AbstractContainerMenu/synchronizeSlotToRemote(int, ItemStack, Supplier<ItemStack>)/call matches", "before AbstractContainerMenu/synchronizeSlotToRemote(int, ItemStack, Supplier<ItemStack>)/itemstack2", """
                    if (!this.matchesRemote(itemstack1, stack)) { // Paper - add flag to simplify remote matching logic
        """);
        source.insert("after AbstractContainerMenu/synchronizeSlotToRemote(int, ItemStack, Supplier<ItemStack>)", """

            // Paper start - add flag to simplify remote matching logic
            private boolean matchesRemote(final ItemStack stack, final ItemStack other) {
                if (this.synchronizer != null && this.synchronizer.player() != null && this.synchronizer.player().getBukkitEntity().simplifyContainerDesyncCheck()) {
                    // Only check the item type and count
                    return stack == other || (stack.getCount() == other.getCount() && ItemStack.isSameItem(stack, other));
                }
                return ItemStack.matches(stack, other);
            }
            // Paper end - add flag to simplify remote matching logic
        """);
        source.replace("before AbstractContainerMenu/synchronizeCarriedToRemote()/call matches", "before AbstractContainerMenu/synchronizeCarriedToRemote()/call copy", """
                    if (!this.matchesRemote(this.getCarried(), this.remoteCarried)) { // Paper - add flag to simplify remote matching logic
        """);
        source.insert("head AbstractContainerMenu/doClick(int, int, ClickType, Player)/block [8/71]", """
                        if (slotIndex < 0) return; // Paper - Add slot sanity checks to container clicks
        """);
        source.replace("before AbstractContainerMenu/doClick(int, int, ClickType, Player)/if [10/52]", "head AbstractContainerMenu/doClick(int, int, ClickType, Player)/block [12/71]", """
                            if (this.quickcraftSlots.size() == 1) { // Paper - Fix CraftBukkit drag system
        """);
        source.insert("after AbstractContainerMenu/doClick(int, int, ClickType, Player)/access SWAP", """
                            if (slotIndex < 0) return; // Paper - Add slot sanity checks to container clicks
        """);
        source.insert("head AbstractContainerMenu/moveItemStackTo(ItemStack, int, int, boolean)", """
                // Paper start - Add PlayerTradeEvent and PlayerPurchaseEvent
                return this.moveItemStackTo(stack, startIndex, endIndex, fromLast, false);
            }
            protected boolean moveItemStackTo(ItemStack stack, int startIndex, int endIndex, boolean fromLast, boolean isCheck) {
                if (isCheck) {
                    stack = stack.copy();
                }
                // Paper end - Add PlayerTradeEvent and PlayerPurchaseEvent
        """);
        source.insert("before AbstractContainerMenu/moveItemStackTo(ItemStack, int, int, boolean)/call isSameItemSameComponents", """
                        // Paper start - Add PlayerTradeEvent and PlayerPurchaseEvent; clone if only a check
                        if (isCheck) {
                            itemstack1 = itemstack1.copy();
                        }
                        // Paper end - Add PlayerTradeEvent and PlayerPurchaseEvent
        """);
        source.insert("after AbstractContainerMenu/moveItemStackTo(ItemStack, int, int, boolean)/call setCount [2/3]", """
                                if (!isCheck) { // Paper - Add PlayerTradeEvent and PlayerPurchaseEvent
        """);
        source.insert("before AbstractContainerMenu/moveItemStackTo(ItemStack, int, int, boolean)/assignment [5/12]", """
                                } // Paper - Add PlayerTradeEvent and PlayerPurchaseEvent
        """);
        source.insert("after AbstractContainerMenu/moveItemStackTo(ItemStack, int, int, boolean)/call setCount [3/3]", """
                                if (!isCheck) { // Paper - Add PlayerTradeEvent and PlayerPurchaseEvent
        """);
        source.insert("before AbstractContainerMenu/moveItemStackTo(ItemStack, int, int, boolean)/assignment [6/12]", """
                                } // Paper - Add PlayerTradeEvent and PlayerPurchaseEvent
        """);
        source.insert("before AbstractContainerMenu/moveItemStackTo(ItemStack, int, int, boolean)/call mayPlace", """
                        // Paper start - Add PlayerTradeEvent and PlayerPurchaseEvent
                        if (isCheck) {
                            itemstack1 = itemstack1.copy();
                        }
                        // Paper end - Add PlayerTradeEvent and PlayerPurchaseEvent
        """);
        source.insert("before AbstractContainerMenu/moveItemStackTo(ItemStack, int, int, boolean)/call min", """
                            // Paper start - Add PlayerTradeEvent and PlayerPurchaseEvent
                            if (isCheck) {
                                stack.shrink(Math.min(stack.getCount(), l));
                            } else {
                            // Paper end - Add PlayerTradeEvent and PlayerPurchaseEvent
        """);
        source.insert("before AbstractContainerMenu/moveItemStackTo(ItemStack, int, int, boolean)/assignment [12/12]", """
                            } // Paper - Add PlayerTradeEvent and PlayerPurchaseEvent
        """);
        source.insert("tail AbstractContainerMenu", """

            // Paper start - Add missing InventoryHolders
            // The reason this is a supplier, is that the createHolder method uses the bukkit InventoryView#getTopInventory to get the inventory in question
            // and that can't be obtained safely until the AbstractContainerMenu has been fully constructed. Using a supplier lazily
            // initializes the InventoryHolder safely.
            protected final Supplier<org.bukkit.inventory.BlockInventoryHolder> createBlockHolder(final ContainerLevelAccess context) {
                //noinspection ConstantValue
                Preconditions.checkArgument(context != null, "context was null");
                return () -> context.createBlockHolder(this);
            }
            // Paper end - Add missing InventoryHolders
        """);
    }
}
