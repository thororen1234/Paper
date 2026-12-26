package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LoadingChunkTracker implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("LoadingChunkTracker/setLevel(long, int)/call add", "                // Paper - rewrite chunk system\n");
    }
}
