package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkCoordIntPair implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.13.2 {
        source.insert("before ChunkCoordIntPair/a()", """
            public long asLong() { return a(); } // Paper
        """);
        //?}
        source.insert("before ChunkCoordIntPair/a(int, int)", """
            public static long asLong(final BlockPosition pos) { return a(pos.getX() >> 4, pos.getZ() >> 4); } // Paper - OBFHELPER
            public static long asLong(int x, int z) { return a(x, z); } // Paper - OBFHELPER
        """);
    }
}
