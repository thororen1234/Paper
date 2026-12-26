package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IWorldReader implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before IWorldReader/getChunkAt(int, int, ChunkStatus, boolean)", """
            @Nullable IChunkAccess getChunkIfLoadedImmediately(int x, int z); // Paper - ifLoaded api (we need this since current impl blocks if the chunk is loading)
        """);
    }
}
