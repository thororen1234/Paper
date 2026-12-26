package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ProtoChunk implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after ProtoChunk/s", "after ProtoChunk/t", """
            private final Map<WorldGenStage.Features, BitSet> t;public BitSet getCarvingMaskIfSet(WorldGenStage.Features worldgenstage_features) { return this.t.get(worldgenstage_features); } // Paper
            // Paper end
        """);
        source.insert("after ProtoChunk/u", """
            private final World world; // Paper - Anti-Xray - Add world
        """);
        source.replace("before ProtoChunk/<init>(ChunkCoordIntPair, ChunkConverter)", "head ProtoChunk/<init>(ChunkCoordIntPair, ChunkConverter)", """
            // Paper start - Anti-Xray - Add world
            @Deprecated public ProtoChunk(ChunkCoordIntPair chunkcoordintpair, ChunkConverter chunkconverter) { this(chunkcoordintpair, chunkconverter, null); } // Notice for updates: Please make sure this constructor isn't used anywhere
            public ProtoChunk(ChunkCoordIntPair chunkcoordintpair, ChunkConverter chunkconverter, World world) {
                // Paper end
        """);
        source.replace("after ProtoChunk/<init>(ChunkCoordIntPair, ChunkConverter)/access EMPTY", "tail ProtoChunk/<init>(ChunkCoordIntPair, ChunkConverter)", """
                }, chunkcoordintpair), world); // Paper - Anti-Xray - Add world
        """);
        source.replace("before ProtoChunk/<init>(ChunkCoordIntPair, ChunkConverter, ChunkSection[], ProtoChunkTickList<Block>, ProtoChunkTickList<FluidType>)", "head ProtoChunk/<init>(ChunkCoordIntPair, ChunkConverter, ChunkSection[], ProtoChunkTickList<Block>, ProtoChunkTickList<FluidType>)", """
            // Paper start - Anti-Xray - Add world
            @Deprecated public ProtoChunk(ChunkCoordIntPair chunkcoordintpair, ChunkConverter chunkconverter, @Nullable ChunkSection[] achunksection, ProtoChunkTickList<Block> protochunkticklist, ProtoChunkTickList<FluidType> protochunkticklist1) { this(chunkcoordintpair, chunkconverter, achunksection, protochunkticklist, protochunkticklist1, null); } // Notice for updates: Please make sure this constructor isn't used anywhere
            public ProtoChunk(ChunkCoordIntPair chunkcoordintpair, ChunkConverter chunkconverter, @Nullable ChunkSection[] achunksection, ProtoChunkTickList<Block> protochunkticklist, ProtoChunkTickList<FluidType> protochunkticklist1, World world) {
                this.world = world;
                // Paper end
        """);
        source.insert("before ProtoChunk/getType(BlockPosition)", """
            // Paper start - If loaded util
            @Override
            public Fluid getFluidIfLoaded(BlockPosition blockposition) {
                return this.getFluid(blockposition);
            }

            @Override
            public IBlockData getTypeIfLoaded(BlockPosition blockposition) {
                return this.getType(blockposition);
            }
            // Paper end

        """);
        source.replace("before ProtoChunk/getType(BlockPosition)/i", "after ProtoChunk/getType(BlockPosition)/call b", """
                return getType(blockposition.getX(), blockposition.getY(), blockposition.getZ());
            }
            // Paper start
            public IBlockData getType(final int x, final int y, final int z) {
                if (y < 0 || y >= 256) {
        """);
        source.replace("before ProtoChunk/getType(BlockPosition)/right_shift", "after ProtoChunk/getType(BlockPosition)/and", """
                    ChunkSection chunksection = this.getSections()[y >> 4];
                    return chunksection == Chunk.EMPTY_CHUNK_SECTION || chunksection.c() ? Blocks.AIR.getBlockData() : chunksection.getType(x & 15, y & 15, z & 15);
        """);
        source.insert("after ProtoChunk/getType(BlockPosition)", """
            // Paper end
        """);
        source.replace("after ProtoChunk/a(int)/equal_to", "after ProtoChunk/a(int)/assignment", """
                    this.j[i] = new ChunkSection(i << 4, this, this.world, true); // Paper - Anti-Xray - Add parameters
        """);
    }
}
