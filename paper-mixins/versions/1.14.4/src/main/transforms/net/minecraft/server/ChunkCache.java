package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkCache implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ChunkCache/<init>(World, BlockPosition, BlockPosition)/call getChunkAt", """
                        this.c[k - this.a][l - this.b] = world.getChunkIfLoadedImmediately(k, l); // Paper
        """);
        source.insert("before ChunkCache/getChunkAt(int, int, ChunkStatus, boolean)", """
            // Paper start - if loaded util
            @Nullable
            @Override
            public IChunkAccess getChunkIfLoadedImmediately(int x, int z) {
                IChunkAccess chunk = this.getChunkAt(x, z, ChunkStatus.FULL, false);
                if (chunk instanceof ChunkEmpty) {
                    return null;
                }
                return chunk;
            }

            @Override
            public Fluid getFluidIfLoaded(BlockPosition blockposition) {
                IChunkAccess chunk = this.getChunkIfLoadedImmediately(blockposition.getX() >> 4, blockposition.getZ() >> 4);
                return chunk == null ? null : chunk.getFluid(blockposition);
            }

            @Override
            public IBlockData getTypeIfLoaded(BlockPosition blockposition) {
                IChunkAccess chunk = this.getChunkIfLoadedImmediately(blockposition.getX() >> 4, blockposition.getZ() >> 4);
                return chunk == null ? null : chunk.getType(blockposition);
            }
            // Paper end

        """);
        source.replace("before ChunkCache/isChunkLoaded(int, int)/return", "tail ChunkCache/isChunkLoaded(int, int)", """
                return k >= 0 && k < this.c.length && l >= 0 && l < this.c[k].length && this.c[k][l] != null; // Paper - We don't always load chunks
        """);
    }
}
