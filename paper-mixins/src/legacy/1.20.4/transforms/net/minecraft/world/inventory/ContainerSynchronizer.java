package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ContainerSynchronizer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail ContainerSynchronizer/sendSlotChange(AbstractContainerMenu, int, ItemStack)",
        //? if >= 1.20.4 {
            """
            default void sendOffHandSlotChange() {} // Paper - Sync offhand slot in menus
        """);
        //?} else {
        /*    """
            default void sendOffHandSlotChange() {} // Paper
        """);
        *///?}
    }
}
