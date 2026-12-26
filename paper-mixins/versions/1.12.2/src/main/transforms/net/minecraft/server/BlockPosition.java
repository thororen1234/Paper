package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockPosition implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BlockPosition/a(double, double, double)", """
            public BlockPosition add(double x, double y, double z) { return this.a(x, y, z); } // Paper - OBFHELPER
        """);
        source.replace("head BlockPosition/up()", "tail BlockPosition/up()", """
                return new BlockPosition(this.getX(), this.getY() + 1, this.getZ()); // Paper - Optimize BlockPosition
        """);
        source.replace("head BlockPosition/up(int)", "tail BlockPosition/up(int)", """
                return i == 0 ? this : new BlockPosition(this.getX(), this.getY() + i, this.getZ()); // Paper - Optimize BlockPosition
        """);
        source.replace("head BlockPosition/down()", "tail BlockPosition/down()", """
                return new BlockPosition(this.getX(), this.getY() - 1, this.getZ()); // Paper - Optimize BlockPosition
        """);
        source.replace("head BlockPosition/down(int)", "tail BlockPosition/down(int)", """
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
        source.replace("head BlockPosition/shift(EnumDirection, int)", "tail BlockPosition/shift(EnumDirection, int)", """
                // Paper Start - Optimize BlockPosition
                if (i == 0) {
                    return this;
                }
                switch(enumdirection) {
                    case UP:
                        return new BlockPosition(this.getX(), this.getY() + i, this.getZ());
                    case DOWN:
                        return new BlockPosition(this.getX(), this.getY() - i, this.getZ());
                    case NORTH:
                        return new BlockPosition(this.getX(), this.getY(), this.getZ() - i);
                    case SOUTH:
                        return new BlockPosition(this.getX(), this.getY(), this.getZ() + i);
                    case WEST:
                        return new BlockPosition(this.getX() - i, this.getY(), this.getZ());
                    case EAST:
                        return new BlockPosition(this.getX() + i, this.getY(), this.getZ());
                    default:
                        return new BlockPosition(this.getX() + enumdirection.getAdjacentX() * i, this.getY() + enumdirection.getAdjacentY() * i, this.getZ() + enumdirection.getAdjacentZ() * i);
                }
                // Paper End
        """);
        source.replace("before BlockPosition/b(int, int, int, int, int, int)/anonymous/iterator()/anonymous/a()/conditional_and", "before BlockPosition/b(int, int, int, int, int, int)/anonymous/iterator()/anonymous/a()/type_cast", """
                                // Paper start - b, c, d, refer to x, y, z, and as such, a, b, c of BaseBlockPosition
                                } else if (((BaseBlockPosition)this.b).a == l && ((BaseBlockPosition)this.b).b == i1 && ((BaseBlockPosition)this.b).c == j1) {
        """);
        source.replace("before BlockPosition/b(int, int, int, int, int, int)/anonymous/iterator()/anonymous/a()/if [3/5]", "tail BlockPosition/b(int, int, int, int, int, int)/anonymous/iterator()/anonymous/a()/block [7/7]", """
                                    if (((BaseBlockPosition) this.b).a < l) {
                                        ++((BaseBlockPosition) this.b).a;
                                    } else if (((BaseBlockPosition) this.b).b < i1) {
                                        ((BaseBlockPosition) this.b).a = i;
                                        ++((BaseBlockPosition) this.b).b;
                                    } else if (((BaseBlockPosition) this.b).c < j1) {
                                        ((BaseBlockPosition) this.b).a = i;
                                        ((BaseBlockPosition) this.b).b = j;
                                        ++((BaseBlockPosition) this.b).c;
        """);
        source.insert("after BlockPosition/b(int, int, int, int, int, int)/anonymous/iterator()/anonymous/a()/if [2/2]", """
                                    // Paper end
        """);
        source.insert("before BlockPosition/PooledBlockPosition/s()", """
                public static BlockPosition.PooledBlockPosition aquire() { return s(); } // Paper - OBFHELPER
        """);
        source.insert("before BlockPosition/PooledBlockPosition/t()", """
                public void free() { t(); } // Paper - OBFHELPER
        """);
        source.insert("before BlockPosition/MutableBlockPosition/b", """
                // Paper start - Remove variables
                /*
        """);
        source.insert("after BlockPosition/MutableBlockPosition/d", """
                // Paper start
                @Override
                public boolean isValidLocation() {
                    return b >= -30000000 && d >= -30000000 && b < 30000000 && d < 30000000 && c >= 0 && c < 256;
                }
                @Override
                public boolean isInvalidYLocation() {
                    return c < 0 || c >= 256;
                }
                */
                // Paper end
        """);
        source.replace("after BlockPosition/MutableBlockPosition/<init>(int, int, int)/call super", "tail BlockPosition/MutableBlockPosition/<init>(int, int, int)", """
                    // Paper start - Modify base position variables
                    ((BaseBlockPosition) this).a = i;
                    ((BaseBlockPosition) this).b = j;
                    ((BaseBlockPosition) this).c = k;
                    // Paper end
        """);
        source.insert("before BlockPosition/MutableBlockPosition/getX()", """
                // Paper start - Use superclass methods
                /*
        """);
        source.insert("after BlockPosition/MutableBlockPosition/getZ()", """
                */
                // Paper end
        """);
        source.insert("before BlockPosition/MutableBlockPosition/c(int, int, int)", """
                public void setValues(int x, int y, int z) { c(x, y, z); } // Paper - OBFHELPER
        """);
        source.replace("head BlockPosition/MutableBlockPosition/c(int, int, int)", "before BlockPosition/MutableBlockPosition/c(int, int, int)/return", """
                    // Paper start - Modify base position variables
                    ((BaseBlockPosition) this).a = i;
                    ((BaseBlockPosition) this).b = j;
                    ((BaseBlockPosition) this).c = k;
                    // Paper end
        """);
        source.replace("head BlockPosition/MutableBlockPosition/c(EnumDirection, int)", "tail BlockPosition/MutableBlockPosition/c(EnumDirection, int)", """
                    return this.c(this.getX() + enumdirection.getAdjacentX() * i, this.getY() + enumdirection.getAdjacentY() * i, this.getZ() + enumdirection.getAdjacentZ() * i); // Paper - USE THE BLEEPING GETTERS
        """);
        source.replace("head BlockPosition/MutableBlockPosition/p(int)", "tail BlockPosition/MutableBlockPosition/p(int)", """
                    ((BaseBlockPosition) this).b = i; // Paper - Modify base variable
        """);
    }
}
