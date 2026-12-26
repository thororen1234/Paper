package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldBorder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after WorldBorder/l", """
            public WorldServer world; // CraftBukkit
        """);
        source.insert("before WorldBorder/isInBounds(ChunkCoordIntPair)", """
            // CraftBukkit start - split method
        """);
        source.replace("head WorldBorder/isInBounds(ChunkCoordIntPair)", "tail WorldBorder/isInBounds(ChunkCoordIntPair)", """
                return isInBounds(chunkcoordintpair.x, chunkcoordintpair.z);
            }

            // Inlined the getters from ChunkCoordIntPair
            public boolean isInBounds(long chunkcoords) {
                return isInBounds(org.bukkit.craftbukkit.util.LongHash.msw(chunkcoords), org.bukkit.craftbukkit.util.LongHash.lsw(chunkcoords));
            }

            // Inlined the getters from ChunkCoordIntPair
            public boolean isInBounds(int x, int z) {
                return (double) ((x  << 4) + 15) > this.b() && (double) (x << 4) < this.d() && (double) ((z  << 4) + 15) > this.c() && (double) (x << 4) < this.e();
        """);
        source.insert("head WorldBorder/a(IWorldBorderListener)", """
                if (a.contains(iworldborderlistener)) return; // CraftBukkit
        """);
    }
}
