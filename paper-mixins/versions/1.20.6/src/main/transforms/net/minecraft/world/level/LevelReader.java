package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LevelReader implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after LevelReader/getChunk(int, int, ChunkStatus, boolean)", """

            // Paper start - rewrite chunk system
            default ChunkAccess syncLoadNonFull(int chunkX, int chunkZ, ChunkStatus status) {
                if (status == null || status.isOrAfter(ChunkStatus.FULL)) {
                    throw new IllegalArgumentException("Status: " + status.toString());
                }
                return this.getChunk(chunkX, chunkZ, status, true);
            }
            // Paper end - rewrite chunk system

            @Nullable ChunkAccess getChunkIfLoadedImmediately(int x, int z); // Paper - ifLoaded api (we need this since current impl blocks if the chunk is loading)
            @Nullable default ChunkAccess getChunkIfLoadedImmediately(BlockPos pos) { return this.getChunkIfLoadedImmediately(pos.getX() >> 4, pos.getZ() >> 4);}
        """);
    }
}
