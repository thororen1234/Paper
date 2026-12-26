package io.papermc.paper.transforms.net.minecraft.core;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SectionPosition implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head SectionPosition/a(BlockPosition)", "tail SectionPosition/a(BlockPosition)", """
                return new SectionPosition(blockposition.getX() >> 4, blockposition.getY() >> 4, blockposition.getZ() >> 4); // Paper
        """);
        source.replace("head SectionPosition/a(long)", "tail SectionPosition/a(long)", """
                return new SectionPosition((int) (i >> 42), (int) (i << 44 >> 44), (int) (i << 22 >> 42)); // Paper
        """);
        source.insert("before SectionPosition/a(long, int, int, int)", """
            // Paper start
            public static long getAdjacentFromBlockPos(int x, int y, int z, EnumDirection enumdirection) {
                return (((long) ((x >> 4) + enumdirection.getAdjacentX()) & 4194303L) << 42) | (((long) ((y >> 4) + enumdirection.getAdjacentY()) & 1048575L)) | (((long) ((z >> 4) + enumdirection.getAdjacentZ()) & 4194303L) << 20);
            }
            public static long getAdjacentFromSectionPos(int x, int y, int z, EnumDirection enumdirection) {
                return (((long) (x + enumdirection.getAdjacentX()) & 4194303L) << 42) | (((long) ((y) + enumdirection.getAdjacentY()) & 1048575L)) | (((long) (z + enumdirection.getAdjacentZ()) & 4194303L) << 20);
            }
            // Paper end
        """);
        source.replace("head SectionPosition/a(long, int, int, int)", "tail SectionPosition/a(long, int, int, int)", """
                return (((long) ((int) (i >> 42) + j) & 4194303L) << 42) | (((long) ((int) (i << 44 >> 44) + k) & 1048575L)) | (((long) ((int) (i << 22 >> 42) + l) & 4194303L) << 20); // Simplify to reduce instruction count
        """);
        source.replace("head SectionPosition/b(BlockPosition)", "tail SectionPosition/b(BlockPosition)", """
                return (short) ((blockposition.getX() & 15) << 8 | (blockposition.getZ() & 15) << 4 | blockposition.getY() & 15); // Paper - simplify/inline
        """);
        source.replace("before SectionPosition/d()", "tail SectionPosition/d()", """
            public final int d() { // Paper
                return this.getX() << 4; // Paper
        """);
        source.replace("before SectionPosition/e()", "tail SectionPosition/e()", """
            public final int e() { // Paper
                return this.getY() << 4; // Paper
        """);
        source.replace("before SectionPosition/f()", "tail SectionPosition/f()", """
            public final int f() { // Paper
                return this.getZ() << 4; // Paper
        """);
        source.insert("before SectionPosition/e(long)", """
            public static long blockToSection(long i) { return e(i); } // Paper - OBFHELPER
        """);
        source.replace("head SectionPosition/e(long)", "tail SectionPosition/e(long)", """
                // b(a(BlockPosition.b(i)), a(BlockPosition.c(i)), a(BlockPosition.d(i)));
                return (((long) (int) (i >> 42) & 4194303L) << 42) | (((long) (int) ((i << 52) >> 56) & 1048575L)) | (((long) (int) ((i << 26) >> 42) & 4194303L) << 20); // Simplify to reduce instruction count
        """);
        source.insert("before SectionPosition/b(int, int, int)", """
            // Paper start
            public static long blockPosAsSectionLong(int i, int j, int k) {
                return (((long) (i >> 4) & 4194303L) << 42) | (((long) (j >> 4) & 1048575L)) | (((long) (k >> 4) & 4194303L) << 20);
            }
            // Paper end
            public static long asLong(int i, int j, int k) { return b(i, j, k); } // Paper - OBFHELPER
        """);
        source.replace("head SectionPosition/b(int, int, int)", "tail SectionPosition/b(int, int, int)", """
                return (((long) i & 4194303L) << 42) | (((long) j & 1048575L)) | (((long) k & 4194303L) << 20); // Paper - Simplify to reduce instruction count
        """);
        source.replace("head SectionPosition/s()", "tail SectionPosition/s()", """
                return (((long) getX() & 4194303L) << 42) | (((long) getY() & 1048575L)) | (((long) getZ() & 4194303L) << 20); // Paper - Simplify to reduce instruction count
        """);
        source.replace("head SectionPosition/a(SectionPosition, int)", "tail SectionPosition/a(SectionPosition, int)", """
                return a(sectionposition.getX() - i, sectionposition.getY() - i, sectionposition.getZ() - i, sectionposition.getX() + i, sectionposition.getY() + i, sectionposition.getZ() + i); // Paper - simplify/inline
        """);
        source.replace("head SectionPosition/b(ChunkCoordIntPair, int)", "tail SectionPosition/b(ChunkCoordIntPair, int)", """
                return a(chunkcoordintpair.x - i, 0, chunkcoordintpair.z - i, chunkcoordintpair.x + i, 15, chunkcoordintpair.z + i); // Paper - simplify/inline
        """);
    }
}
