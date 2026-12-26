package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LevelReader implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.21.3 {
            "before LevelReader", "after LevelReader/modifiers",
            //?} else {
            /*"before LevelReader", "head LevelReader",
            *///?}
            """
        public interface LevelReader extends ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemLevelReader, BlockAndTintGetter, CollisionGetter, SignalGetter, BiomeManager.NoiseBiomeSource { // Paper - rewrite chunk system

            // Paper start - rewrite chunk system
            @Override
            public default ChunkAccess moonrise$syncLoadNonFull(final int chunkX, final int chunkZ, final ChunkStatus status) {
                if (status == null || status.isOrAfter(ChunkStatus.FULL)) {
                    throw new IllegalArgumentException("Status: " + status.toString());
                }
                return ((LevelReader)this).getChunk(chunkX, chunkZ, status, true);
            }
            // Paper end - rewrite chunk system

        """);
        //? if >= 1.21.3 {
        source.insert("before LevelReader/hasChunk(int, int)", """
            @Nullable ChunkAccess getChunkIfLoadedImmediately(int x, int z); // Paper - ifLoaded api (we need this since current impl blocks if the chunk is loading)
            @Nullable default ChunkAccess getChunkIfLoadedImmediately(BlockPos pos) { return this.getChunkIfLoadedImmediately(pos.getX() >> 4, pos.getZ() >> 4);}

        """);
        //?} else {
        /*source.insert("after LevelReader/getChunk(int, int, ChunkStatus, boolean)", """

            @Nullable ChunkAccess getChunkIfLoadedImmediately(int x, int z); // Paper - ifLoaded api (we need this since current impl blocks if the chunk is loading)
            @Nullable default ChunkAccess getChunkIfLoadedImmediately(BlockPos pos) { return this.getChunkIfLoadedImmediately(pos.getX() >> 4, pos.getZ() >> 4);}
        """);
        *///?}
    }
}
