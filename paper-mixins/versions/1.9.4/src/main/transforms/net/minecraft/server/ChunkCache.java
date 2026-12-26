package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkCache implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ChunkCache/<init>(World, BlockPosition, BlockPosition, int)/call getChunkAt", """
                        this.c[l - this.a][i1 - this.b] = world.getChunkIfLoaded(l, i1); // Paper
        """);
    }
}
