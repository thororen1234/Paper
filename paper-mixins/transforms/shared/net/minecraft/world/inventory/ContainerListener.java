package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ContainerListener implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ContainerListener/dataChanged(AbstractContainerMenu, int, int)", """

            // Paper start - Add PlayerInventorySlotChangeEvent
            default void slotChanged(AbstractContainerMenu containerToSend, int dataSlotIndex, ItemStack oldStack, ItemStack stack) {
                slotChanged(containerToSend, dataSlotIndex, stack);
            }
            // Paper end - Add PlayerInventorySlotChangeEvent
        """);
    }
}
