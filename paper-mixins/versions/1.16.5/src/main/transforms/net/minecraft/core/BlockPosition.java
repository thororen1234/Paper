package io.papermc.paper.transforms.net.minecraft.core;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockPosition implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before BlockPosition/f", "after BlockPosition/m", """
            // Paper start - static constants
            private static final int f = 26;
            private static final int g = 26;
            private static final int h = 12;
            private static final long i = 67108863;
            private static final long j = 4095;
            private static final long k = 67108863;
            private static final int l = 12;
            private static final int m = 38;
            // Paper end
        """);
        source.insert("before BlockPosition/a(long, EnumDirection)", """
            public static long getAdjacent(int baseX, int baseY, int baseZ, EnumDirection enumdirection) { return asLong(baseX + enumdirection.getAdjacentX(), baseY + enumdirection.getAdjacentY(), baseZ + enumdirection.getAdjacentZ()); } // Paper
        """);
        source.replace("head BlockPosition/a(long, int, int, int)", "tail BlockPosition/a(long, int, int, int)", """
                return a((int) (i >> 38) + j, (int) ((i << 52) >> 52) + k, (int) ((i << 26) >> 38) + l); // Paper - simplify/inline
        """);
        source.replace("head BlockPosition/b(long)", "tail BlockPosition/b(long)", """
                return (int) (i >> 38); // Paper - simplify/inline
        """);
        source.replace("head BlockPosition/c(long)", "tail BlockPosition/c(long)", """
                return (int) ((i << 52) >> 52); // Paper - simplify/inline
        """);
        source.replace("head BlockPosition/d(long)", "tail BlockPosition/d(long)", """
                return (int) ((i << 26) >> 38);  // Paper - simplify/inline
        """);
        source.replace("head BlockPosition/fromLong(long)", "tail BlockPosition/fromLong(long)", """
                return new BlockPosition((int) (i >> 38), (int) ((i << 52) >> 52), (int) ((i << 26) >> 38)); // Paper - simplify/inline
        """);
        source.insert("before BlockPosition/a(int, int, int)", """
            public static long asLong(int x, int y, int z) { return a(x, y, z); } // Paper - OBFHELPER
        """);
        source.replace("head BlockPosition/a(int, int, int)", "tail BlockPosition/a(int, int, int)", """
                return (((long) i & (long) 67108863) << 38) | (((long) j & (long) 4095)) | (((long) k & (long) 67108863) << 12); // Paper - inline constants and simplify
        """);
        source.insert("before BlockPosition/b(int, int, int)", """
            public final BlockPosition add(int i, int j, int k) {return b(i, j, k);} // Paper - OBFHELPER
        """);
        source.insert("before BlockPosition/a(BaseBlockPosition)", """
            public final BlockPosition add(BaseBlockPosition baseblockposition) { return this.a(baseblockposition); } // Paper - OBFHELPER
        """);
        source.replace("head BlockPosition/up()/block", "tail BlockPosition/up()", """
                return new BlockPosition(this.getX(), this.getY() + 1, this.getZ()); // Paper - Optimize BlockPosition
        """);
        source.replace("after BlockPosition/up(int)/i", "tail BlockPosition/up(int)", """
                return i == 0 ? this : new BlockPosition(this.getX(), this.getY() + i, this.getZ()); // Paper - Optimize BlockPosition
        """);
        source.replace("head BlockPosition/down()/block", "tail BlockPosition/down()", """
                return new BlockPosition(this.getX(), this.getY() - 1, this.getZ()); // Paper - Optimize BlockPosition
        """);
        source.replace("after BlockPosition/down(int)/i", "tail BlockPosition/down(int)", """
                return i == 0 ? this : new BlockPosition(this.getX(), this.getY() - i, this.getZ()); // Paper - Optimize BlockPosition
        """);
        source.replace("head BlockPosition/north()", "tail BlockPosition/north()", """
                return new BlockPosition(this.getX(), this.getY(), this.getZ() - 1); // Paper - Optimize BlockPosition
        """);
        source.replace("head BlockPosition/north(int)", "tail BlockPosition/north(int)", """
                return i == 0 ? this : new BlockPosition(this.getX(), this.getY(), this.getZ() - i); // Paper - Optimize BlockPosition
        """);
        source.replace("head BlockPosition/south()", "tail BlockPosition/south()", """
                return new BlockPosition(this.getX(), this.getY(), this.getZ() + 1); // Paper - Optimize BlockPosition
        """);
        source.replace("head BlockPosition/south(int)", "tail BlockPosition/south(int)", """
                return i == 0 ? this : new BlockPosition(this.getX(), this.getY(), this.getZ() + i); // Paper - Optimize BlockPosition
        """);
        source.replace("head BlockPosition/west()", "tail BlockPosition/west()", """
                return new BlockPosition(this.getX() - 1, this.getY(), this.getZ()); // Paper - Optimize BlockPosition
        """);
        source.replace("head BlockPosition/west(int)", "tail BlockPosition/west(int)", """
                return i == 0 ? this : new BlockPosition(this.getX() - i, this.getY(), this.getZ()); // Paper - Optimize BlockPosition
        """);
        source.replace("head BlockPosition/east()", "tail BlockPosition/east()", """
                return new BlockPosition(this.getX() + 1, this.getY(), this.getZ()); // Paper - Optimize BlockPosition
        """);
        source.replace("head BlockPosition/east(int)", "tail BlockPosition/east(int)", """
                return i == 0 ? this : new BlockPosition(this.getX() + i, this.getY(), this.getZ()); // Paper - Optimize BlockPosition
        """);
        source.replace("head BlockPosition/shift(EnumDirection)", "tail BlockPosition/shift(EnumDirection)", """
                // Paper Start - Optimize BlockPosition
                switch(enumdirection) {
                    case UP:
                        return new BlockPosition(this.getX(), this.getY() + 1, this.getZ());
                    case DOWN:
                        return new BlockPosition(this.getX(), this.getY() - 1, this.getZ());
                    case NORTH:
                        return new BlockPosition(this.getX(), this.getY(), this.getZ() - 1);
                    case SOUTH:
                        return new BlockPosition(this.getX(), this.getY(), this.getZ() + 1);
                    case WEST:
                        return new BlockPosition(this.getX() - 1, this.getY(), this.getZ());
                    case EAST:
                        return new BlockPosition(this.getX() + 1, this.getY(), this.getZ());
                    default:
                        return new BlockPosition(this.getX() + enumdirection.getAdjacentX(), this.getY() + enumdirection.getAdjacentY(), this.getZ() + enumdirection.getAdjacentZ());
                }
                // Paper End
        """);
        source.replace("before BlockPosition/a(BlockPosition, int, int, int)", "after BlockPosition/a(BlockPosition, int, int, int)/l", """
            public static Iterable<BlockPosition> a(BlockPosition blockposition, int p_i, int p_j, int p_k) { // Paper - decompile issues - variable name conflicts to inner class field refs
                int l_decompiled = p_i + p_j + p_k; // Paper - decompile issues
        """);
        source.replace("before BlockPosition/a(BlockPosition, int, int, int)/anonymous/computeNext()/use l", "before BlockPosition/a(BlockPosition, int, int, int)/anonymous/computeNext()/type_cast", """
                                            if (this.i > l_decompiled) { // Paper - use proper l above (first line of this method)
        """);
        source.replace("BlockPosition/a(BlockPosition, int, int, int)/anonymous/computeNext()/use i", """
                                            this.j = Math.min(p_i, this.i); // Paper - decompile issues
        """);
        source.replace("BlockPosition/a(BlockPosition, int, int, int)/anonymous/computeNext()/use j", """
                                        this.k = Math.min(p_j, this.i - Math.abs(this.l)); // Paper - decompile issues
        """);
        source.replace("before BlockPosition/a(BlockPosition, int, int, int)/anonymous/computeNext()/less_than_equal", "before BlockPosition/a(BlockPosition, int, int, int)/anonymous/computeNext()/int_literal", """
                                    if (j2 <= p_k) { // Paper - decompile issues
        """);
        source.replace("before BlockPosition/a(BlockPosition, int, EnumDirection, EnumDirection)", "head BlockPosition/a(BlockPosition, int, EnumDirection, EnumDirection)", """
            public static Iterable<BlockPosition.MutableBlockPosition> a(BlockPosition blockposition, int I, EnumDirection enumdirection, EnumDirection enumdirection1) { // Paper - decompile fix
        """);
        source.replace("after BlockPosition/a(BlockPosition, int, EnumDirection, EnumDirection)/anonymous/f", "after BlockPosition/a(BlockPosition, int, EnumDirection, EnumDirection)/anonymous/g", """
                        private final int g = 4 * I;
        """);
        source.insert("before BlockPosition/MutableBlockPosition/d(int, int, int)", """
                public final BlockPosition.MutableBlockPosition setValues(int i, int j, int k) { return d(i, j, k);} // Paper - OBFHELPER
        """);
        source.insert("before BlockPosition/MutableBlockPosition/c(double, double, double)", """
                public final BlockPosition.MutableBlockPosition setValues(double d0, double d1, double d2) { return c(d0, d1, d2);} // Paper - OBFHELPER
        """);
        source.insert("before BlockPosition/MutableBlockPosition/g(BaseBlockPosition)", """
                public final BlockPosition.MutableBlockPosition setValues(final BaseBlockPosition baseblockposition) { return this.g(baseblockposition); } // Paper - OBFHELPER
        """);
        source.insert("before BlockPosition/MutableBlockPosition/e(int, int, int)", """
                public BlockPosition.MutableBlockPosition withOffset(int x, int y, int z) { return e(x, y, z); } // Paper - OBFHELPER
        """);
        source.insert("before BlockPosition/MutableBlockPosition/o(int)", """
                /* // Paper start - comment out useless overrides @Override
        """);
        source.replace("before BlockPosition/MutableBlockPosition/q(int)", "head BlockPosition/MutableBlockPosition/q(int)", "");
        source.insert("after BlockPosition/MutableBlockPosition/q(int)", """
                */ // Paper end
        """);
    }
}
