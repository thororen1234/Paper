package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathNavigationRegion implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access Entity", """
        import net.minecraft.server.level.ServerLevel;
        """);
        source.insert("before PathNavigationRegion/getBlockEntity(BlockPos)", """
            // Paper start - if loaded util
            private ChunkAccess getChunkIfLoaded(int x, int z) {
                int k = x - this.centerX;
                int l = z - this.centerZ;

                if (k >= 0 && k < this.chunks.length && l >= 0 && l < this.chunks[k].length) { // Paper - if this changes, update getChunkIfLoaded below
                    return this.chunks[k][l];
                }
                return null;
            }
            @Override
            public FluidState getFluidIfLoaded(BlockPos blockposition) {
                ChunkAccess chunk = getChunkIfLoaded(blockposition.getX() >> 4, blockposition.getZ() >> 4);
                return chunk == null ? null : chunk.getFluidState(blockposition);
            }

            @Override
            public BlockState getTypeIfLoaded(BlockPos blockposition) {
                ChunkAccess chunk = getChunkIfLoaded(blockposition.getX() >> 4, blockposition.getZ() >> 4);
                return chunk == null ? null : chunk.getBlockState(blockposition);
            }
            // Paper end

        """);
    }
}
