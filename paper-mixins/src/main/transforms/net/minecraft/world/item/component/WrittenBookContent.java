package io.papermc.paper.transforms.net.minecraft.world.item.component;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WrittenBookContent implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.replace("WrittenBookContent/resolveForItem(ItemStack, ResolutionContext, HolderLookup.Provider)/call resolved", """
                    if (io.papermc.paper.configuration.GlobalConfiguration.get().itemValidation.resolveSelectorsInBooks && content != null && !content.resolved()) { // Paper - Disable component selector resolving in books by default
            """);
        } else {
            source.replace("WrittenBookContent/resolveForItem(ItemStack, ResolutionContext, HolderGetter.Provider)/call resolved", """
                    if (io.papermc.paper.configuration.GlobalConfiguration.get().itemValidation.resolveSelectorsInBooks && content != null && !content.resolved()) { // Paper - Disable component selector resolving in books by default
            """);
        }
    }
}
