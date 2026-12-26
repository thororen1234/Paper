package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathNavigationRegion implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access Entity", """
        import net.minecraft.server.level.ServerLevel;
        """);
        source.replace("before PathNavigationRegion/getChunk(int, int)/if", "after PathNavigationRegion/getChunk(int, int)/less_than",
        //? if >= 1.21.4 {
            """
                if (i >= 0 && i < this.chunks.length && i1 >= 0 && i1 < this.chunks[i].length) { // Paper - if this changes, update getChunkIfLoaded below
        """);
        //?} else {
        /*    """
                if (i >= 0 && i < this.chunks.length && j >= 0 && j < this.chunks[i].length) { // Paper - if this changes, update getChunkIfLoaded below
        """);
        *///?}
        source.insert("before PathNavigationRegion/getWorldBorder()", """
            // Paper start - if loaded util
            private @Nullable ChunkAccess getChunkIfLoaded(int x, int z) {
                // Based on getChunk(int, int)
                int xx = x - this.centerX;
                int zz = z - this.centerZ;

                if (xx >= 0 && xx < this.chunks.length && zz >= 0 && zz < this.chunks[xx].length) {
                    return this.chunks[xx][zz];
                }
                return null;
            }
            @Override
            public final FluidState getFluidIfLoaded(BlockPos blockposition) {
                ChunkAccess chunk = getChunkIfLoaded(blockposition.getX() >> 4, blockposition.getZ() >> 4);
                return chunk == null ? null : chunk.getFluidState(blockposition);
            }

            @Override
            public final BlockState getBlockStateIfLoaded(BlockPos blockposition) {
                ChunkAccess chunk = getChunkIfLoaded(blockposition.getX() >> 4, blockposition.getZ() >> 4);
                return chunk == null ? null : chunk.getBlockState(blockposition);
            }
            // Paper end

        """);
    }
}
