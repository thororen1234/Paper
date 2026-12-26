package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ProtoChunkExtension implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head ProtoChunkExtension/<init>(Chunk)", "after ProtoChunkExtension/<init>(Chunk)/call super", """
                super(chunk.getPos(), ChunkConverter.a, chunk.world); // Paper - Anti-Xray - Add parameter
        """);
        source.insert("after ProtoChunkExtension/getType(BlockPosition)", """
            // Paper start
            public final IBlockData getType(final int x, final int y, final int z) {
                return this.a.getBlockData(x, y, z);
            }
            // Paper end
        """);
    }
}
