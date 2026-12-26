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
            public static long getAdjacentFromBlockPos(int x, int y, int z, Direction direction) {
                return (((long) ((x >> 4) + direction.getStepX()) & 4194303L) << 42) | (((long) ((y >> 4) + direction.getStepY()) & 1048575L)) | (((long) ((z >> 4) + direction.getStepZ()) & 4194303L) << 20);
            }
            public static long getAdjacentFromSectionPos(int x, int y, int z, Direction direction) {
                return (((long) (x + direction.getStepX()) & 4194303L) << 42) | (((long) ((y) + direction.getStepY()) & 1048575L)) | (((long) (z + direction.getStepZ()) & 4194303L) << 20);
            }
            // Paper end
        """);
        source.replace("head SectionPos/offset(long, int, int, int)", "tail SectionPos/offset(long, int, int, int)", """
                return (((long) ((int) (packed >> 42) + dx) & 4194303L) << 42) | (((long) ((int) (packed << 44 >> 44) + dy) & 1048575L)) | (((long) ((int) (packed << 22 >> 42) + dz) & 4194303L) << 20); // Simplify to reduce instruction count
        """);
        source.replace("head SectionPos/sectionRelativePos(BlockPos)", "tail SectionPos/sectionRelativePos(BlockPos)", """
                return (short) ((pos.getX() & 15) << 8 | (pos.getZ() & 15) << 4 | pos.getY() & 15); // Paper - simplify/inline
        """);
        source.replace("before SectionPos/minBlockX()", "tail SectionPos/minBlockX()", """
            public final int minBlockX() { // Paper - final
                return this.getX() << 4; // Paper - inline
        """);
        source.replace("before SectionPos/minBlockY()", "tail SectionPos/minBlockY()", """
            public final int minBlockY() { // Paper - final
                return this.getY() << 4; // Paper - inline
        """);
        source.replace("before SectionPos/minBlockZ()", "tail SectionPos/minBlockZ()", """
            public final int minBlockZ() { // Paper - final
                return this.getZ() << 4; // Paper - inline
        """);
        source.replace("head SectionPos/blockToSection(long)", "tail SectionPos/blockToSection(long)", """
                return (((long) (int) (levelPos >> 42) & 4194303L) << 42) | (((long) (int) ((levelPos << 52) >> 56) & 1048575L)) | (((long) (int) ((levelPos << 26) >> 42) & 4194303L) << 20); // Simplify to reduce instruction count
        """);
        source.insert("before SectionPos/asLong(int, int, int)", """
            // Paper start
            public static long blockPosAsSectionLong(int x, int y, int z) {
                return (((long) (x >> 4) & 4194303L) << 42) | (((long) (y >> 4) & 1048575L)) | (((long) (z >> 4) & 4194303L) << 20);
            }
            // Paper end
        """);
        source.replace("head SectionPos/asLong(int, int, int)", "tail SectionPos/asLong(int, int, int)", """
                return ((x & 4194303L) << 42) | ((y & 1048575L)) | ((z & 4194303L) << 20); // Paper - Simplify to reduce instruction count
        """);
        source.replace("head SectionPos/asLong()", "tail SectionPos/asLong()", """
                return ((this.getX() & 4194303L) << 42) | ((this.getY() & 1048575L)) | ((this.getZ() & 4194303L) << 20); // Paper - Simplify to reduce instruction count
        """);
        source.replace("head SectionPos/cube(SectionPos, int)", "tail SectionPos/cube(SectionPos, int)", """
                return betweenClosedStream(center.getX() - radius, center.getY() - radius, center.getZ() - radius, center.getX() + radius, center.getY() + radius, center.getZ() + radius); // Paper - simplify/inline
        """);
        source.replace("before SectionPos/aroundChunk(ChunkPos, int, int, int)", "after SectionPos/aroundChunk(ChunkPos, int, int, int)/x", """
            public static Stream<SectionPos> aroundChunk(ChunkPos chunkPos, int radius, int minY, int maxY) { // Paper - fix params
        """);
        source.replace("before SectionPos/aroundChunk(ChunkPos, int, int, int)/plus", "tail SectionPos/aroundChunk(ChunkPos, int, int, int)", """
                return betweenClosedStream(i - radius, minY, i1 - radius, i + radius, maxY, i1 + radius); // Paper - simplify/inline
        """);
    }
}
