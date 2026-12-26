package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IChunkAccess implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before IChunkAccess/setType(BlockPosition, IBlockData, boolean)", """
            IBlockData getType(final int x, final int y, final int z); // Paper
        """);
    }
}
