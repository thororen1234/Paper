package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldGenStronghold implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head WorldGenStronghold/getNearestGeneratedFeature(World, BlockPosition, boolean)", """
                this.g = world; // Paper
        """);
    }
}
