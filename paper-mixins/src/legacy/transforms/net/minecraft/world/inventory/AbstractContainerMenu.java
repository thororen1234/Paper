package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractContainerMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if < 1.19.4 {
        /*source.insert("after access chat", """
        import net.minecraft.network.chat.TextComponent;
        """);
        *///?}
        source.replace("head AbstractContainerMenu/getTitle()", "before AbstractContainerMenu/getTitle()/return",
        //? if >= 1.19.4 {
            """
                // Paper start - return chat component with empty text instead of throwing error
                // Preconditions.checkState(this.title != null, "Title not set");
                if(this.title == null){
                    return Component.literal("");
                }
                // Paper end
        """);
        source.insert("after AbstractContainerMenu/sendAllDataToRemote()/call toIntArray", """
                    this.synchronizer.sendOffHandSlotChange(); // Paper - update player's offhand since the offhand slot is not added to the slots for menus but can be changed by swapping from a menu slot
        """);
        source.replace("AbstractContainerMenu/triggerSlotListeners(int, ItemStack, Supplier<ItemStack>)/call slotChanged", """
                        icrafting.slotChanged(this, slot, itemstack1, itemstack2); // Paper
        """);
        //?} else {
        /*    """
                // Paper start - return chat component with empty text instead of throwing error
                // Preconditions.checkState(this.title != null, "Title not set");
                if(this.title == null){
                    return new TextComponent("");
                }
                // Paper end
        """);
        source.replace("head AbstractContainerMenu/doClick(int, int, ClickType, Player)/block [8/70]", "after AbstractContainerMenu/doClick(int, int, ClickType, Player)/call get [1/8]", """
                        slot = slotIndex < this.slots.size() ? this.slots.get(slotIndex) : null; // Paper - Ensure drag in bounds
        """);
        *///?}
        source.insert("head AbstractContainerMenu/moveItemStackTo(ItemStack, int, int, boolean)", """
                // Paper start
                return this.moveItemStackTo(stack, startIndex, endIndex, fromLast, false);
            }
            protected boolean moveItemStackTo(ItemStack stack, int startIndex, int endIndex, boolean fromLast, boolean isCheck) {
                if (isCheck) {
                    stack = stack.copy();
                }
                // Paper end
        """);
        source.insert("before AbstractContainerMenu/moveItemStackTo(ItemStack, int, int, boolean)/call isSameItemSameTags", """
                        // Paper start - clone if only a check
                        if (isCheck) {
                            itemstack1 = itemstack1.copy();
                        }
                        // Paper end
        """);
        source.insert("after AbstractContainerMenu/moveItemStackTo(ItemStack, int, int, boolean)/call setCount [2/3]", """
                                if (!isCheck) { // Paper - dont update if only a check
        """);
        source.insert("before AbstractContainerMenu/moveItemStackTo(ItemStack, int, int, boolean)/assignment [4/10]", """
                                } // Paper
        """);
        source.insert("after AbstractContainerMenu/moveItemStackTo(ItemStack, int, int, boolean)/call setCount [3/3]", """
                                if (!isCheck) { // Paper - dont update if only a check
        """);
        source.insert("before AbstractContainerMenu/moveItemStackTo(ItemStack, int, int, boolean)/assignment [5/10]", """
                                } // Paper
        """);
        source.insert("before AbstractContainerMenu/moveItemStackTo(ItemStack, int, int, boolean)/call mayPlace", """
                        // Paper start - clone if only a check
                        if (isCheck) {
                            itemstack1 = itemstack1.copy();
                        }
                        // Paper end
        """);
        source.insert("after AbstractContainerMenu/moveItemStackTo(ItemStack, int, int, boolean)/greater_than", """
                                // Paper start - dont set slot if only check
                                if (isCheck) {
                                    stack.shrink(slot.getMaxStackSize());
                                } else {
                                // Paper end
        """);
        source.insert("tail AbstractContainerMenu/moveItemStackTo(ItemStack, int, int, boolean)/block [21/24]", """
                                } // Paper
        """);
        source.insert("head AbstractContainerMenu/moveItemStackTo(ItemStack, int, int, boolean)/block [22/24]", """
                                // Paper start - dont set slot if only check
                                if (isCheck) {
                                    stack.shrink(stack.getCount());
                                } else {
                                // Paper end
        """);
        source.insert("tail AbstractContainerMenu/moveItemStackTo(ItemStack, int, int, boolean)/block [22/24]", """
                                } // Paper
        """);
        source.insert("before AbstractContainerMenu/moveItemStackTo(ItemStack, int, int, boolean)/call setChanged [3/3]", """
                            if (!isCheck) { // Paper - dont update if only check
        """);
        source.insert("before AbstractContainerMenu/moveItemStackTo(ItemStack, int, int, boolean)/assignment [10/10]", """
                            } // Paper
        """);
    }
}
