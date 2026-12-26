package io.papermc.paper.transforms.net.minecraft.server.level.progress;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldLoadListener implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail WorldLoadListener", """

            void setChunkRadius(int radius); // Paper - allow changing chunk radius
        """);
    }
}
