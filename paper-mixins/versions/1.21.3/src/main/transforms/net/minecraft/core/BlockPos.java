package io.papermc.paper.transforms.net.minecraft.core;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockPos implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before BlockPos/use Mth", "after BlockPos/PACKED_Z_MASK", """
            // Paper start - Optimize Bit Operations by inlining
            public static final int PACKED_HORIZONTAL_LENGTH = 26;
            public static final int PACKED_Y_LENGTH = 12;
            private static final long PACKED_X_MASK = 67108863;
            private static final long PACKED_Y_MASK = 4095;
            private static final long PACKED_Z_MASK = 67108863;
        """);
        source.replace("before BlockPos/Z_OFFSET", "after BlockPos/divide", """
            private static final int Z_OFFSET = 12;
            private static final int X_OFFSET = 38;
            public static final int MAX_HORIZONTAL_COORDINATE = 33554431;
            // Paper end - Optimize Bit Operations by inlining
        """);
        source.insert("before BlockPos/offset(long, Direction)", """
            public static long getAdjacent(int baseX, int baseY, int baseZ, Direction enumdirection) { return asLong(baseX + enumdirection.getStepX(), baseY + enumdirection.getStepY(), baseZ + enumdirection.getStepZ()); } // Paper
        """);
        source.replace("head BlockPos/offset(long, int, int, int)", "tail BlockPos/offset(long, int, int, int)", """
                return asLong((int) (value >> 38) + x, (int) ((value << 52) >> 52) + y, (int) ((value << 26) >> 38) + z); // Paper - simplify/inline
        """);
        source.replace("head BlockPos/getX(long)", "tail BlockPos/getX(long)", """
                return (int) (packedPos >> 38); // Paper - simplify/inline
        """);
        source.replace("head BlockPos/getY(long)", "tail BlockPos/getY(long)", """
                return (int) ((packedPos << 52) >> 52); // Paper - simplify/inline
        """);
        source.replace("head BlockPos/getZ(long)", "tail BlockPos/getZ(long)", """
                return (int) ((packedPos << 26) >> 38);  // Paper - simplify/inline
        """);
        source.replace("head BlockPos/of(long)", "tail BlockPos/of(long)", """
                return new BlockPos((int) (packedPos >> 38), (int) ((packedPos << 52) >> 52), (int) ((packedPos << 26) >> 38)); // Paper - simplify/inline
        """);
        source.replace("head BlockPos/asLong(int, int, int)", "tail BlockPos/asLong(int, int, int)", """
                return (((long) x & (long) 67108863) << 38) | (((long) y & (long) 4095)) | (((long) z & (long) 67108863) << 12); // Paper - inline constants and simplify
        """);
        source.replace("head BlockPos/above()/block", "tail BlockPos/above()", """
                return new BlockPos(this.getX(), this.getY() + 1, this.getZ()); // Paper - Perf: Optimize BlockPosition
        """);
        source.replace("head BlockPos/above(int)/block", "tail BlockPos/above(int)", """
                return distance == 0 ? this.immutable() : new BlockPos(this.getX(), this.getY() + distance, this.getZ()); // Paper - Perf: Optimize BlockPosition
        """);
        source.replace("head BlockPos/below()/block", "tail BlockPos/below()", """
                return new BlockPos(this.getX(), this.getY() - 1, this.getZ()); // Paper - Perf: Optimize BlockPosition
        """);
        source.replace("head BlockPos/below(int)/block", "tail BlockPos/below(int)", """
                return i == 0 ? this.immutable() : new BlockPos(this.getX(), this.getY() - i, this.getZ()); // Paper - Perf: Optimize BlockPosition
        """);
        source.replace("head BlockPos/north()/block", "tail BlockPos/north()", """
                return new BlockPos(this.getX(), this.getY(), this.getZ() - 1); // Paper - Perf: Optimize BlockPosition
        """);
        source.replace("head BlockPos/north(int)/block", "tail BlockPos/north(int)", """
                return distance == 0 ? this.immutable() : new BlockPos(this.getX(), this.getY(), this.getZ() - distance); // Paper - Perf: Optimize BlockPosition
        """);
        source.replace("head BlockPos/south()/block", "tail BlockPos/south()", """
                return new BlockPos(this.getX(), this.getY(), this.getZ() + 1); // Paper - Perf: Optimize BlockPosition
        """);
        source.replace("head BlockPos/south(int)/block", "tail BlockPos/south(int)", """
                return distance == 0 ? this.immutable() : new BlockPos(this.getX(), this.getY(), this.getZ() + distance); // Paper - Perf: Optimize BlockPosition
        """);
        source.replace("head BlockPos/west()/block", "tail BlockPos/west()", """
                return new BlockPos(this.getX() - 1, this.getY(), this.getZ()); // Paper - Perf: Optimize BlockPosition
        """);
        source.replace("head BlockPos/west(int)/block", "tail BlockPos/west(int)", """
                return distance == 0 ? this.immutable() : new BlockPos(this.getX() - distance, this.getY(), this.getZ()); // Paper - Perf: Optimize BlockPosition
        """);
        source.replace("head BlockPos/east()/block", "tail BlockPos/east()", """
                return new BlockPos(this.getX() + 1, this.getY(), this.getZ()); // Paper - Perf: Optimize BlockPosition
        """);
        source.replace("head BlockPos/east(int)/block", "tail BlockPos/east(int)", """
                return distance == 0 ? this.immutable() : new BlockPos(this.getX() + distance, this.getY(), this.getZ()); // Paper - Perf: Optimize BlockPosition
        """);
        source.insert("head BlockPos/relative(Direction)/block", """
                // Paper start - Perf: Optimize BlockPosition
                switch(direction) {
                    case UP:
                        return new BlockPos(this.getX(), this.getY() + 1, this.getZ());
                    case DOWN:
                        return new BlockPos(this.getX(), this.getY() - 1, this.getZ());
                    case NORTH:
                        return new BlockPos(this.getX(), this.getY(), this.getZ() - 1);
                    case SOUTH:
                        return new BlockPos(this.getX(), this.getY(), this.getZ() + 1);
                    case WEST:
                        return new BlockPos(this.getX() - 1, this.getY(), this.getZ());
                    case EAST:
                        return new BlockPos(this.getX() + 1, this.getY(), this.getZ());
                    default:
        """);
        source.insert("tail BlockPos/relative(Direction)", """
                }
                // Paper end - Perf: Optimize BlockPosition
        """);
        source.replace("before BlockPos/withinManhattan(BlockPos, int, int, int)/j", "after BlockPos/withinManhattan(BlockPos, int, int, int)/l", """
                // Paper start - rename variables to fix conflict with anonymous class (remap fix)
                int centerX = center.getX();
                int centerY = center.getY();
                int centerZ = center.getZ();
                // Paper end
        """);
        source.replace("BlockPos/withinManhattan(BlockPos, int, int, int)/anonymous/computeNext()/call getZ", """
                                this.cursor.setZ(centerZ - (this.cursor.getZ() - centerZ)); // Paper - remap fix
        """);
        source.replace("BlockPos/withinManhattan(BlockPos, int, int, int)/anonymous/computeNext()/plus", """
                                        blockPos = this.cursor.set(centerX + i, centerY + j, centerZ + k); // Paper - remap fix
        """);
        source.replace("before BlockPos/betweenClosed(int, int, int, int, int, int)/anonymous/computeNext()/i", "after BlockPos/betweenClosed(int, int, int, int, int, int)/anonymous/computeNext()/l", """
                                int offsetX = this.index % i; // Paper - decomp fix
                                int u = this.index / i; // Paper - decomp fix
                                int offsetY = u % j; // Paper - decomp fix
                                int offsetZ = u / j; // Paper - decomp fix
        """);
        source.replace("BlockPos/betweenClosed(int, int, int, int, int, int)/anonymous/computeNext()/plus", """
                                return this.cursor.set(startX + offsetX, startY + offsetY, startZ + offsetZ); // Paper - decomp fix
        """);
        source.replace("head BlockPos/MutableBlockPos/set(int, int, int)", "after BlockPos/MutableBlockPos/set(int, int, int)/use z", """
                    this.x = x; // Paper - Perf: Manually inline methods in BlockPosition
                    this.y = y; // Paper - Perf: Manually inline methods in BlockPosition
                    this.z = z; // Paper - Perf: Manually inline methods in BlockPosition
        """);
        source.replace("head BlockPos/MutableBlockPos/setX(int)/block", "after BlockPos/MutableBlockPos/setX(int)/use i", """
                    this.x = i; // Paper - Perf: Manually inline methods in BlockPosition
        """);
        source.replace("head BlockPos/MutableBlockPos/setY(int)/block", "after BlockPos/MutableBlockPos/setY(int)/use i", """
                    this.y = i; // Paper - Perf: Manually inline methods in BlockPosition
        """);
        source.replace("head BlockPos/MutableBlockPos/setZ(int)/block", "after BlockPos/MutableBlockPos/setZ(int)/use i", """
                    this.z = i; // Paper - Perf: Manually inline methods in BlockPosition
        """);
    }
}
