package io.papermc.paper.transforms.net.minecraft.core;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SectionPos implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("SectionPos/of(BlockPos)/call getX", "        return new SectionPos(pos.getX() >> 4, pos.getY() >> 4, pos.getZ() >> 4); // Paper\n");
        source.replace("SectionPos/of(long)/call x", """
                return new SectionPos((int) (sectionNode >> 42), (int) (sectionNode << 44 >> 44), (int) (sectionNode << 22 >> 42)); // Paper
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
        source.replace("SectionPos/offset(long, int, int, int)/call x", """
                return (((long) ((int) (sectionNode >> 42) + stepX) & 4194303L) << 42) | (((long) ((int) (sectionNode << 44 >> 44) + stepY) & 1048575L)) | (((long) ((int) (sectionNode << 22 >> 42) + stepZ) & 4194303L) << 20); // Paper - Simplify to reduce instruction count
        """);
        source.replace("before SectionPos/sectionRelativePos(BlockPos)/call getX", "after SectionPos/sectionRelativePos(BlockPos)/or", """
                return (short) ((pos.getX() & 15) << 8 | (pos.getZ() & 15) << 4 | pos.getY() & 15); // Paper - simplify/inline
        """);
        source.replace("before SectionPos/minBlockX()", "after SectionPos/minBlockX()/call x", """
            public final int minBlockX() { // Paper - final
                return this.getX() << 4; // Paper - inline
        """);
        source.replace("before SectionPos/minBlockY()", "after SectionPos/minBlockY()/call y", """
            public final int minBlockY() { // Paper - final
                return this.getY() << 4; // Paper - inline
        """);
        source.replace("before SectionPos/minBlockZ()", "after SectionPos/minBlockZ()/call z", """
            public final int minBlockZ() { // Paper - final
                return this.getZ() << 4; // Paper - inline
        """);
        source.replace("SectionPos/blockToSection(long)/call asLong", """
                return (((long) (int) (blockNode >> 42) & 4194303L) << 42) | (((long) (int) ((blockNode << 52) >> 56) & 1048575L)) | (((long) (int) ((blockNode << 26) >> 42) & 4194303L) << 20); // Paper - Simplify to reduce instruction count
        """);
        source.insert("before SectionPos/asLong(int, int, int)", """
            // Paper start
            public static long blockPosAsSectionLong(int x, int y, int z) {
                return (((long) (x >> 4) & 4194303L) << 42) | (((long) (y >> 4) & 1048575L)) | (((long) (z >> 4) & 4194303L) << 20);
            }
            // Paper end
        """);
        source.replace("before SectionPos/asLong(int, int, int)/node", "after SectionPos/asLong(int, int, int)/or", """
                return ((x & 4194303L) << 42) | ((y & 1048575L)) | ((z & 4194303L) << 20); // Paper - Simplify to reduce instruction count
        """);
        source.replace("SectionPos/asLong()/call x", """
                return ((this.getX() & 4194303L) << 42) | ((this.getY() & 1048575L)) | ((this.getZ() & 4194303L) << 20); // Paper - Simplify to reduce instruction count
        """);
        source.replace("before SectionPos/cube(SectionPos, int)/call x", "after SectionPos/cube(SectionPos, int)/call betweenClosedStream", """
                return betweenClosedStream(center.getX() - radius, center.getY() - radius, center.getZ() - radius, center.getX() + radius, center.getY() + radius, center.getZ() + radius); // Paper - simplify/inline
        """);
    }
}
