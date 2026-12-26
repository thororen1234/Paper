package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkCache implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access core", """
        import net.minecraft.server.level.WorldServer;
        """);
        source.replace("after ChunkCache/d", "after ChunkCache/e", """
            protected final World e; protected final World getWorld() { return e; } // Paper - OBFHELPER
        """);
        source.replace("ChunkCache/<init>(World, BlockPosition, BlockPosition)/use ichunkprovider", """
                        this.c[k - this.a][l - this.b] = ((WorldServer)world).getChunkProvider().getChunkAtIfLoadedMainThreadNoCache(k, l); // Paper
        """);
        source.replace("before ChunkCache/a(int, int)/if", "after ChunkCache/a(int, int)/less_than", """
                if (k >= 0 && k < this.c.length && l >= 0 && l < this.c[k].length) { // Paper - if this changes, update getChunkIfLoaded below
        """);
        source.insert("after ChunkCache/c(int, int)", """

            // Paper start - if loaded util
            private IChunkAccess getChunkIfLoaded(int x, int z) {
                int k = x - this.a;
                int l = z - this.b;

                if (k >= 0 && k < this.c.length && l >= 0 && l < this.c[k].length) {
                    return this.c[k][l];
                }
                return null;
            }
            @Override
            public Fluid getFluidIfLoaded(BlockPosition blockposition) {
                IChunkAccess chunk = getChunkIfLoaded(blockposition.getX() >> 4, blockposition.getZ() >> 4);
                return chunk == null ? null : chunk.getFluid(blockposition);
            }

            @Override
            public IBlockData getTypeIfLoaded(BlockPosition blockposition) {
                IChunkAccess chunk = getChunkIfLoaded(blockposition.getX() >> 4, blockposition.getZ() >> 4);
                return chunk == null ? null : chunk.getType(blockposition);
            }
            // Paper end
        """);
    }
}
