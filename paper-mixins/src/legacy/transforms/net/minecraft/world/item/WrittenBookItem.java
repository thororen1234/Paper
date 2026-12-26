package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WrittenBookItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.21.3 {
            "WrittenBookItem/resolveBookComponents(ItemStack, CommandSourceStack, Player)/call resolved",
            //?} else {
            /*"after WrittenBookItem/resolveBookComponents(ItemStack, CommandSourceStack, Player)/call get", "after WrittenBookItem/resolveBookComponents(ItemStack, CommandSourceStack, Player)/call resolved",
            *///?}
            """
                if (io.papermc.paper.configuration.GlobalConfiguration.get().itemValidation.resolveSelectorsInBooks && writtenBookContent != null && !writtenBookContent.resolved()) { // Paper - Disable component selector resolving in books by default
        """);
    }
}
