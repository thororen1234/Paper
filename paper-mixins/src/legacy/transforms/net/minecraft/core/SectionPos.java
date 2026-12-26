package io.papermc.paper.transforms.net.minecraft.core;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SectionPos implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head SectionPos/of(BlockPos)", "tail SectionPos/of(BlockPos)", """
                return new SectionPos(pos.getX() >> 4, pos.getY() >> 4, pos.getZ() >> 4); // Paper
        """);
        source.replace("head SectionPos/of(long)", "tail SectionPos/of(long)", """
                return new SectionPos((int) (packed >> 42), (int) (packed << 44 >> 44), (int) (packed << 22 >> 42)); // Paper
        """);
        source.insert("before SectionPos/offset(long, int, int, int)", """
            // Paper start
            public static long getAdjacentFromBlockPos(int x, int y, int z, Direction enumdirection) {
                return (((long) ((x >> 4) + enumdirection.getStepX()) & 4194303L) << 42) | (((long) ((y >> 4) + enumdirection.getStepY()) & 1048575L)) | (((long) ((z >> 4) + enumdirection.getStepZ()) & 4194303L) << 20);
            }
            public static long getAdjacentFromSectionPos(int x, int y, int z, Direction enumdirection) {
                return (((long) (x + enumdirection.getStepX()) & 4194303L) << 42) | (((long) ((y) + enumdirection.getStepY()) & 1048575L)) | (((long) (z + enumdirection.getStepZ()) & 4194303L) << 20);
            }
            // Paper end
        """);
        source.replace("head SectionPos/offset(long, int, int, int)", "tail SectionPos/offset(long, int, int, int)", """
                return (((long) ((int) (packed >> 42) + x) & 4194303L) << 42) | (((long) ((int) (packed << 44 >> 44) + y) & 1048575L)) | (((long) ((int) (packed << 22 >> 42) + z) & 4194303L) << 20); // Simplify to reduce instruction count
        """);
        source.replace("head SectionPos/sectionRelativePos(BlockPos)", "tail SectionPos/sectionRelativePos(BlockPos)", """
                return (short) ((pos.getX() & 15) << 8 | (pos.getZ() & 15) << 4 | pos.getY() & 15); // Paper - simplify/inline
        """);
        source.replace("before SectionPos/minBlockX()", "tail SectionPos/minBlockX()", """
            public final int minBlockX() { // Paper - make final
                return this.getX() << 4; // Paper - inline
        """);
        source.replace("before SectionPos/minBlockY()", "tail SectionPos/minBlockY()", """
            public final int minBlockY() { // Paper - make final
                return this.getY() << 4; // Paper - inline
        """);
        source.replace("before SectionPos/minBlockZ()", "tail SectionPos/minBlockZ()", """
            public int minBlockZ() { // Paper - make final
                return this.getZ() << 4; // Paper - inline
        """);
        source.replace("head SectionPos/blockToSection(long)", "tail SectionPos/blockToSection(long)", """
                // b(a(BlockPosition.b(i)), a(BlockPosition.c(i)), a(BlockPosition.d(i)));
                return (((long) (int) (blockPos >> 42) & 4194303L) << 42) | (((long) (int) ((blockPos << 52) >> 56) & 1048575L)) | (((long) (int) ((blockPos << 26) >> 42) & 4194303L) << 20); // Simplify to reduce instruction count
        """);
        source.insert("before SectionPos/asLong(int, int, int)", """
            // Paper start
            public static long blockPosAsSectionLong(int i, int j, int k) {
                return (((long) (i >> 4) & 4194303L) << 42) | (((long) (j >> 4) & 1048575L)) | (((long) (k >> 4) & 4194303L) << 20);
            }
            // Paper end

        """);
        source.replace("head SectionPos/asLong(int, int, int)", "tail SectionPos/asLong(int, int, int)", """
                return (((long) x & 4194303L) << 42) | (((long) y & 1048575L)) | (((long) z & 4194303L) << 20); // Paper - Simplify to reduce instruction count
        """);
        source.replace("head SectionPos/asLong()", "tail SectionPos/asLong()", """
                return (((long) getX() & 4194303L) << 42) | (((long) getY() & 1048575L)) | (((long) getZ() & 4194303L) << 20); // Paper - Simplify to reduce instruction count
        """);
        source.replace("head SectionPos/cube(SectionPos, int)", "tail SectionPos/cube(SectionPos, int)", """
                return betweenClosedStream(center.getX() - radius, center.getY() - radius, center.getZ() - radius, center.getX() + radius, center.getY() + radius, center.getZ() + radius); // Paper - simplify/inline
        """);
        source.replace("head SectionPos/aroundChunk(ChunkPos, int, int, int)", "tail SectionPos/aroundChunk(ChunkPos, int, int, int)",
        //? if >= 1.21.3 {
            """
                return betweenClosedStream(center.x - radius, minY, center.z - radius, center.x + radius, maxY, center.z + radius); // Paper - simplify/inline
        """);
        //?} else {
        /*    """
                return betweenClosedStream(center.x - radius, 0, center.z - radius, center.x + radius, 15, center.z + radius); // Paper - simplify/inline
        """);
        *///?}
    }
}
