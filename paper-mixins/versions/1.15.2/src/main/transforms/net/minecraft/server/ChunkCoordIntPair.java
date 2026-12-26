package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkCoordIntPair implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ChunkCoordIntPair/z", """
            public final long longKey; // Paper
        """);
        source.insert("tail ChunkCoordIntPair/<init>(int, int)", """
                this.longKey = pair(this.x, this.z); // Paper
        """);
        source.insert("tail ChunkCoordIntPair/<init>(BlockPosition)", """
                this.longKey = pair(this.x, this.z); // Paper
        """);
        source.insert("tail ChunkCoordIntPair/<init>(long)", """
                this.longKey = pair(this.x, this.z); // Paper
        """);
        source.replace("head ChunkCoordIntPair/pair()", "tail ChunkCoordIntPair/pair()", """
                return longKey; // Paper
        """);
        source.replace("before ChunkCoordIntPair/pair(int, int)", "head ChunkCoordIntPair/pair(int, int)", """
            public static long asLong(final BlockPosition pos) { return pair(pos.getX() >> 4, pos.getZ() >> 4); } // Paper - OBFHELPER
            public static long asLong(int x, int z) { return pair(x, z); } // Paper - OBFHELPER
                public static long pair(int i, int j) {
        """);
        source.insert("before ChunkCoordIntPair/d()", """
            public int getBlockX() { return d(); } // Paper - OBFHELPER
        """);
        source.insert("before ChunkCoordIntPair/e()", """
            public int getBlockZ() { return e(); } // Paper - OBFHELPER
        """);
        source.insert("before ChunkCoordIntPair/l()", """
            public final BlockPosition asPosition() { return l(); } // Paper - OBFHELPER
        """);
    }
}
