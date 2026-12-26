package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathNavigationRegion implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("PathNavigationRegion/getChunk(int, int)/less_than", """
                if (xc >= 0 && xc < this.chunks.length && zc >= 0 && zc < this.chunks[xc].length) { // Paper - if this changes, update getChunkIfLoaded below
        """);
        source.insert("before PathNavigationRegion/getWorldBorder()", """
            // Paper start - if loaded util
            @Nullable
            private ChunkAccess getChunkIfLoaded(int x, int z) {
                // Based on getChunk(int, int)
                int xx = x - this.centerX;
                int zz = z - this.centerZ;

                if (xx >= 0 && xx < this.chunks.length && zz >= 0 && zz < this.chunks[xx].length) {
                    return this.chunks[xx][zz];
                }
                return null;
            }

            @Nullable
            @Override
            public final FluidState getFluidIfLoaded(BlockPos pos) {
                ChunkAccess chunk = getChunkIfLoaded(pos.getX() >> 4, pos.getZ() >> 4);
                return chunk == null ? null : chunk.getFluidState(pos);
            }

            @Nullable
            @Override
            public final BlockState getBlockStateIfLoaded(BlockPos pos) {
                ChunkAccess chunk = getChunkIfLoaded(pos.getX() >> 4, pos.getZ() >> 4);
                return chunk == null ? null : chunk.getBlockState(pos);
            }
            // Paper end

        """);
    }
}
