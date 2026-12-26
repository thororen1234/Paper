package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WrittenBookItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after WrittenBookItem/resolveBookComponents(ItemStack, CommandSourceStack, Player)/compoundTag", "after WrittenBookItem/resolveBookComponents(ItemStack, CommandSourceStack, Player)/not_equal_to",
        //? if >= 1.20.4 {
            """
                if (io.papermc.paper.configuration.GlobalConfiguration.get().itemValidation.resolveSelectorsInBooks && compoundTag != null && !compoundTag.getBoolean("resolved")) { // Paper - Disable component selector resolving in books by default
        """);
        //?} else {
        /*    """
                if (io.papermc.paper.configuration.GlobalConfiguration.get().itemValidation.resolveSelectorsInBooks && compoundTag != null && !compoundTag.getBoolean("resolved")) { // Paper
        """);
        *///?}
    }
}
