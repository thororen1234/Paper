package io.papermc.paper.transforms.net.minecraft.world.entity.player;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Inventory implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head Inventory/hasRemainingSpaceForItem(ItemStack, ItemStack)", "tail Inventory/hasRemainingSpaceForItem(ItemStack, ItemStack)",
        //? if >= 1.20.6 {
            """
                return !existingStack.isEmpty() && existingStack.isStackable() && existingStack.getCount() < this.getMaxStackSize(existingStack) && ItemStack.isSameItemSameComponents(existingStack, stack); // Paper - check if itemstack is stackable first
        """);
        //?} else {
        /*    """
                return !existingStack.isEmpty() && existingStack.isStackable() && existingStack.getCount() < existingStack.getMaxStackSize() && existingStack.getCount() < this.getMaxStackSize() && ItemStack.isSameItemSameTags(existingStack, stack); // Paper - check if itemstack is stackable first
        """);
        *///?}
        source.replace("head Inventory/pickSlot(int)", "after Inventory/pickSlot(int)/assignment", """
                // Paper start - Add PlayerPickItemEvent
                pickSlot(slot, this.getSuitableHotbarSlot());
            }

            public void pickSlot(int slot, int targetSlot) {
                this.selected = targetSlot;
                // Paper end - Add PlayerPickItemEvent
        """);
    }
}
