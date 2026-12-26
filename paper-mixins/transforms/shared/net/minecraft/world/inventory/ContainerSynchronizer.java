package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ContainerSynchronizer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ContainerSynchronizer/createSlot()", """

            default void sendOffHandSlotChange() {} // Paper - Sync offhand slot in menus
        """);
    }
}
