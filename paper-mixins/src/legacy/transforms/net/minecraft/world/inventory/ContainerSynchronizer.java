package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ContainerSynchronizer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail ContainerSynchronizer/sendSlotChange(AbstractContainerMenu, int, ItemStack)", """
            default void sendOffHandSlotChange() {} // Paper - Sync offhand slot in menus
        """);
        source.insert("tail ContainerSynchronizer", """

            // Paper start - add flag to simplify remote matching logic
            default net.minecraft.server.level.@org.jspecify.annotations.Nullable ServerPlayer player() {
                return null;
            }
            // Paper end - add flag to simplify remote matching logic
        """);
    }
}
