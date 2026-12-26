package io.papermc.paper.transforms.net.minecraft.server;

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
                return (short) ((blockposition.x & 15) << 8 | (blockposition.z & 15) << 4 | blockposition.y & 15); // Paper - simplify/inline
        """);
        source.replace("head SectionPosition/b(long)", "tail SectionPosition/b(long)", """
                return (int) (i >> 42); // Paper
        """);
        source.replace("before SectionPosition/a()", "tail SectionPosition/a()", """
            public final int a() { // Paper
                return x; // Paper
        """);
        source.replace("before SectionPosition/b()", "tail SectionPosition/b()", """
            public final int b() { // Paper
                return y; // Paper
        """);
        source.replace("before SectionPosition/c()", "tail SectionPosition/c()", """
            public final int c() { // Paper
                return z; // Paper
        """);
        source.replace("before SectionPosition/d()", "tail SectionPosition/d()", """
            public final int d() { // Paper
                return x << 4; // Paper
        """);
        source.replace("before SectionPosition/e()", "tail SectionPosition/e()", """
            public final int e() { // Paper
                return y << 4; // Paper
        """);
        source.replace("before SectionPosition/f()", "tail SectionPosition/f()", """
            public final int f() { // Paper
                return z << 4; // Paper
        """);
        source.replace("before SectionPosition/g()", "tail SectionPosition/g()", """
            public final int g() { // Paper
                return (x << 4) + 15; // Paper
        """);
        source.replace("before SectionPosition/h()", "tail SectionPosition/h()", """
            public final int h() { // Paper
                return (y << 4) + 15; // Paper
        """);
        source.replace("before SectionPosition/r()", "tail SectionPosition/r()", """
            public final int r() { // Paper
                return (z << 4) + 15; // Paper
        """);
        source.insert("before SectionPosition/e(long)", """
            public static long blockToSection(long i) { return e(i); } // Paper - OBFHELPER
        """);
        source.replace("head SectionPosition/e(long)", "tail SectionPosition/e(long)", """
                // b(a(BlockPosition.b(i)), a(BlockPosition.c(i)), a(BlockPosition.d(i)));
                return (((long) (int) (i >> 42) & 4194303L) << 42) | (((long) (int) ((i << 52) >> 56) & 1048575L)) | (((long) (int) ((i << 26) >> 42) & 4194303L) << 20); // Simplify to reduce instruction count
        """);
        source.replace("head SectionPosition/s()", "tail SectionPosition/s()", """
                return new BlockPosition(x << 4, y << 4, z << 4); // Paper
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
        source.replace("head SectionPosition/v()", "tail SectionPosition/v()", """
                return (((long) x & 4194303L) << 42) | (((long) y & 1048575L)) | (((long) z & 4194303L) << 20); // Paper - Simplify to reduce instruction count
        """);
        source.replace("head SectionPosition/w()", "tail SectionPosition/w()", """
                return BlockPosition.a(x << 4, y << 4, z << 4, (x << 4) + 15, (y << 4) + 15, (z << 4) + 15); // Paper - simplify/inline
        """);
        source.replace("head SectionPosition/a(SectionPosition, int)", "tail SectionPosition/a(SectionPosition, int)", """
                return a(sectionposition.x - i, sectionposition.y - i, sectionposition.z - i, sectionposition.x + i, sectionposition.y + i, sectionposition.z + i); // Paper - simplify/inline
        """);
        source.replace("head SectionPosition/b(ChunkCoordIntPair, int)", "tail SectionPosition/b(ChunkCoordIntPair, int)", """
                return a(chunkcoordintpair.x - i, 0, chunkcoordintpair.z - i, chunkcoordintpair.x + i, 15, chunkcoordintpair.z + i); // Paper - simplify/inline
        """);
    }
}
