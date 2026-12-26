package io.papermc.paper.transforms.net.minecraft.world.item.component;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemContainerContents implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ItemContainerContents/c", "        .apply(ByteBufCodecs::increaseDepth) // Paper - Track codec depth\n");
    }
}
