package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockPosition implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before BlockPosition/a(Dynamic<T>)/if", "after BlockPosition/a(Dynamic<T>)/i [1/3]", """
                if (ofint.tryAdvance((Consumer<? super Integer>) (i) -> { // Paper - decomile fix
        """);
        source.replace("BlockPosition/a(Dynamic<T>)/i [2/3]", """
                }) && ofint.tryAdvance((Consumer<? super Integer>) (i) -> { // Paper - decompile fix
        """);
        source.replace("after BlockPosition/a(Dynamic<T>)/parenthesized", "after BlockPosition/a(Dynamic<T>)/i [3/3]", """
                    ofint.tryAdvance((Consumer<? super Integer>) (i) -> { // Paper - decompile fix
        """);
        source.insert("before BlockPosition/b(int, int, int)", """
            public BlockPosition add(int i, int j, int k) {return b(i, j, k);} // Paper - OBFHELPER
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
        source.insert("before BlockPosition/immutableCopy()", """
            @Deprecated // We'll replace this...
            public BlockPosition asImmutable() { return immutableCopy(); } // Paper - OBFHELPER
        """);
        source.replace("head BlockPosition/MutableBlockPosition", "before BlockPosition/MutableBlockPosition/b", """
                // Paper start - comment out
                /*
        """);
        source.insert("after BlockPosition/MutableBlockPosition/d", """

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
        source.replace("head BlockPosition/MutableBlockPosition/<init>(int, int, int)", "after BlockPosition/MutableBlockPosition/<init>(int, int, int)/call super", """
                    // Paper start
                    super(i, j, k);
                    /*
        """);
        source.replace("after BlockPosition/MutableBlockPosition/<init>(int, int, int)/use j", "tail BlockPosition/MutableBlockPosition/<init>(int, int, int)", """
                    this.d = k;*/
                    // Paper end
        """);
        source.insert("before BlockPosition/MutableBlockPosition/getX()", """

                /*
                // Paper start - use parent getters
        """);
        source.replace("tail BlockPosition/MutableBlockPosition/getZ()", "after BlockPosition/MutableBlockPosition/getZ()", """
                }*/
                // Paper end
        """);
        source.insert("before BlockPosition/MutableBlockPosition/d(int, int, int)", """
                public BlockPosition.MutableBlockPosition setValues(int i, int j, int k) { return d(i, j, k);} // Paper - OBFHELPER
        """);
        source.replace("head BlockPosition/MutableBlockPosition/d(int, int, int)", "before BlockPosition/MutableBlockPosition/d(int, int, int)/return", """
                    // Paper start - use xyz
                    this.x = i;
                    this.y = j;
                    this.z = k;
                    // Paper end
        """);
        source.insert("before BlockPosition/MutableBlockPosition/c(double, double, double)", """
                public BlockPosition.MutableBlockPosition setValues(double d0, double d1, double d2) { return c(d0, d1, d2);} // Paper - OBFHELPER
        """);
        source.replace("head BlockPosition/MutableBlockPosition/c(EnumDirection, int)", "tail BlockPosition/MutableBlockPosition/c(EnumDirection, int)", """
                    return this.d(this.x + enumdirection.getAdjacentX() * i, this.y + enumdirection.getAdjacentY() * i, this.z + enumdirection.getAdjacentZ() * i);
        """);
        source.replace("head BlockPosition/MutableBlockPosition/e(int, int, int)", "tail BlockPosition/MutableBlockPosition/e(int, int, int)", """
                    return this.d(this.x + i, this.y + j, this.z + k);
        """);
        source.replace("head BlockPosition/MutableBlockPosition/o(int)", "tail BlockPosition/MutableBlockPosition/o(int)", """
                    this.x = i; // Paper change to x
        """);
        source.replace("head BlockPosition/MutableBlockPosition/p(int)", "tail BlockPosition/MutableBlockPosition/p(int)", """
                    this.y = i; // Paper change to y
        """);
        source.replace("head BlockPosition/MutableBlockPosition/q(int)", "tail BlockPosition/MutableBlockPosition/q(int)", """
                    this.z = i; // Paper change to z
        """);
    }
}
