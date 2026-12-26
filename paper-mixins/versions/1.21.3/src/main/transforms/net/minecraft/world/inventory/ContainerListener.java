package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ContainerListener implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail ContainerListener/dataChanged(AbstractContainerMenu, int, int)", """
            // Paper start - Add PlayerInventorySlotChangeEvent
            default void slotChanged(AbstractContainerMenu handler, int slotId, ItemStack oldStack, ItemStack stack) {
                slotChanged(handler, slotId, stack);
            }
            // Paper end - Add PlayerInventorySlotChangeEvent

        """);
    }
}
