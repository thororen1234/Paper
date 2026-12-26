package io.papermc.paper.transforms.net.minecraft.server.level.progress;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkProgressListener implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail ChunkProgressListener", """

            void setChunkRadius(int radius); // Paper - Configurable Keep Spawn Loaded range per world
        """);
    }
}
