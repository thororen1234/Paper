package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ProtoChunk implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ProtoChunk/u", """
            private final GeneratorAccess world; // Paper - Anti-Xray
        """);
        source.insert("head ProtoChunk/<init>(ChunkCoordIntPair, ChunkConverter)", """
                // Paper start - add world parameter
                this(chunkcoordintpair, chunkconverter, (GeneratorAccess)null);
            }
            public ProtoChunk(ChunkCoordIntPair chunkcoordintpair, ChunkConverter chunkconverter, GeneratorAccess world) {
                // Paper end
        """);
        source.replace("after ProtoChunk/<init>(ChunkCoordIntPair, ChunkConverter)/access EMPTY", "tail ProtoChunk/<init>(ChunkCoordIntPair, ChunkConverter)", """
                }, chunkcoordintpair), world); // Paper - add world parameter
        """);
        source.insert("head ProtoChunk/<init>(ChunkCoordIntPair, ChunkConverter, ChunkSection[], ProtoChunkTickList<Block>, ProtoChunkTickList<FluidType>)", """
                // Paper start - add world parameter
                this(chunkcoordintpair, chunkconverter, achunksection, protochunkticklist, protochunkticklist1, (GeneratorAccess)null);
            }
            public ProtoChunk(ChunkCoordIntPair chunkcoordintpair, ChunkConverter chunkconverter, @Nullable ChunkSection[] achunksection, ProtoChunkTickList<Block> protochunkticklist, ProtoChunkTickList<FluidType> protochunkticklist1, GeneratorAccess world) {
                this.world = world;
                // Paper end
        """);
        source.insert("after ProtoChunk/<init>(ChunkCoordIntPair, ChunkConverter, ChunkSection[], ProtoChunkTickList<Block>, ProtoChunkTickList<FluidType>)", """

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
        source.replace("after ProtoChunk/a(int)/equal_to", "after ProtoChunk/a(int)/assignment", """
                    this.j[i] = new ChunkSection(i << 4, this, this.world, true); // Paper - Anti-Xray
        """);
    }
}
