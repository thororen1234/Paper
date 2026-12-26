package io.papermc.paper.structural.shared;

import io.papermc.paper.structural.Source;

public final class WorldGenRegionEdits {

    private WorldGenRegionEdits() {
    }

    public static void addLoadedBlockAccess(final Source source) {
        source.insert("before WorldGenRegion/getBlockState(BlockPos)", """
            // Paper start - if loaded util
            @Nullable
            @Override
            public ChunkAccess getChunkIfLoadedImmediately(int x, int z) {
                return this.getChunk(x, z, ChunkStatus.FULL, false);
            }

            @Override
            public final BlockState getBlockStateIfLoaded(BlockPos blockposition) {
                ChunkAccess chunk = this.getChunkIfLoadedImmediately(blockposition.getX() >> 4, blockposition.getZ() >> 4);
                return chunk == null ? null : chunk.getBlockState(blockposition);
            }

            @Override
            public final FluidState getFluidIfLoaded(BlockPos blockposition) {
                ChunkAccess chunk = this.getChunkIfLoadedImmediately(blockposition.getX() >> 4, blockposition.getZ() >> 4);
                return chunk == null ? null : chunk.getFluidState(blockposition);
            }
            // Paper end

        """);
    }
}
