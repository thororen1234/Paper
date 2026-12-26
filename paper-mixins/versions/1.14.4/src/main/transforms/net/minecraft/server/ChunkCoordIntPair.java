package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkCoordIntPair implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ChunkCoordIntPair/pair(int, int)", "head ChunkCoordIntPair/pair(int, int)", """
            public static long asLong(final BlockPosition pos) { return pair(pos.getX() >> 4, pos.getZ() >> 4); } // Paper - OBFHELPER
            public static long asLong(int x, int z) { return pair(x, z); } // Paper - OBFHELPER
                public static long pair(int i, int j) {
        """);
    }
}
