package io.papermc.paper.transforms.net.minecraft.server.level.progress;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LoggerChunkProgressListener implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after LoggerChunkProgressListener/LOGGER", "before LoggerChunkProgressListener/count", """
            private int maxCount; // Paper - remove final
        """);
        source.insert("head LoggerChunkProgressListener/<init>(int)", """
                // Paper start - Configurable Keep Spawn Loaded range per world
                this.setChunkRadius(radius); // Move to method
            }

            @Override
            public void setChunkRadius(int radius) {
                // Paper end - Configurable Keep Spawn Loaded range per world
        """);
    }
}
