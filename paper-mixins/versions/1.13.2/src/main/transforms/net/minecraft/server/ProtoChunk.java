package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ProtoChunk implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ProtoChunk/u", """
            private GeneratorAccess world; // Paper - Anti-Xray
        """);
        source.insert("before ProtoChunk/<init>(int, int, ChunkConverter)", """
            // Paper start - Anti-Xray - Support default constructors
        """);
        source.replace("head ProtoChunk/<init>(int, int, ChunkConverter)", "tail ProtoChunk/<init>(int, int, ChunkConverter)", """
                this(new ChunkCoordIntPair(i, j), chunkconverter, null);
        """);
        source.insert("head ProtoChunk/<init>(ChunkCoordIntPair, ChunkConverter)", """
                this(chunkcoordintpair, chunkconverter, null);
            }

            public ProtoChunk(int i, int j, ChunkConverter chunkconverter, GeneratorAccess world) {
                this(new ChunkCoordIntPair(i, j), chunkconverter, world);
            }

            public ProtoChunk(ChunkCoordIntPair chunkcoordintpair, ChunkConverter chunkconverter, GeneratorAccess world) {
                this.world = world;
            // Paper end
        """);
        source.replace("ProtoChunk/setType(BlockPosition, IBlockData, boolean)/call x", """
                        this.j[j >> 4] = new ChunkSection(j >> 4 << 4, this.x(), this, this.world, true); // Paper - Anti-Xray
        """);
        source.replace("ProtoChunk/a(EnumSkyBlock, boolean, BlockPosition, int)/call x", """
                        this.j[i1] = new ChunkSection(i1 << 4, this.x(), this, this.world, true); // Paper - Anti-Xray
        """);
    }
}
