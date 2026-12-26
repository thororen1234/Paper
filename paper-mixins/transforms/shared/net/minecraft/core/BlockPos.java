package io.papermc.paper.transforms.net.minecraft.core;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockPos implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before BlockPos/call log2", "after BlockPos/PACKED_Z_MASK", """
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
            public static long getAdjacent(int baseX, int baseY, int baseZ, Direction direction) { return asLong(baseX + direction.getStepX(), baseY + direction.getStepY(), baseZ + direction.getStepZ()); } // Paper
        """);
        source.replace("BlockPos/offset(long, int, int, int)/call getX", """
                return asLong((int) (blockNode >> 38) + stepX, (int) ((blockNode << 52) >> 52) + stepY, (int) ((blockNode << 26) >> 38) + stepZ); // Paper - simplify/inlin
        """);
        source.replace("BlockPos/getX(long)/minus", "        return (int) (blockNode >> 38); // Paper - simplify/inline\n");
        source.replace("BlockPos/getY(long)/minus", "        return (int) ((blockNode << 52) >> 52); // Paper - simplify/inline\n");
        source.replace("BlockPos/getZ(long)/minus", "        return (int) ((blockNode << 26) >> 38); // Paper - simplify/inline\n");
        source.replace("BlockPos/of(long)/call getX", """
                return new BlockPos((int) (blockNode >> 38), (int) ((blockNode << 52) >> 52), (int) ((blockNode << 26) >> 38)); // Paper - simplify/inline
        """);
        source.replace("before BlockPos/asLong(int, int, int)/node", "after BlockPos/asLong(int, int, int)/or", """
                return ((x & 67108863L) << 38) | ((y & 4095L)) | ((z & 67108863L) << 12); // Paper - inline constants and simplify
        """);
        source.replace("BlockPos/above()/call relative", "        return new BlockPos(this.getX(), this.getY() + 1, this.getZ()); // Paper - Perf: Optimize BlockPos\n");
        source.replace("BlockPos/above(int)/call relative", """
                return steps == 0 ? this.immutable() : new BlockPos(this.getX(), this.getY() + steps, this.getZ()); // Paper - Perf: Optimize BlockPos
        """);
        source.replace("BlockPos/below()/call relative", "        return new BlockPos(this.getX(), this.getY() - 1, this.getZ()); // Paper - Perf: Optimize BlockPos\n");
        source.replace("BlockPos/below(int)/call relative", """
                return steps == 0 ? this.immutable() : new BlockPos(this.getX(), this.getY() - steps, this.getZ()); // Paper - Perf: Optimize BlockPos
        """);
        source.replace("BlockPos/north()/call relative", "        return new BlockPos(this.getX(), this.getY(), this.getZ() - 1); // Paper - Perf: Optimize BlockPos\n");
        source.replace("BlockPos/north(int)/call relative", """
                return steps == 0 ? this.immutable() : new BlockPos(this.getX(), this.getY(), this.getZ() - steps); // Paper - Perf: Optimize BlockPos
        """);
        source.replace("BlockPos/south()/call relative", "        return new BlockPos(this.getX(), this.getY(), this.getZ() + 1); // Paper - Perf: Optimize BlockPos\n");
        source.replace("BlockPos/south(int)/call relative", """
                return steps == 0 ? this.immutable() : new BlockPos(this.getX(), this.getY(), this.getZ() + steps); // Paper - Perf: Optimize BlockPos
        """);
        source.replace("BlockPos/west()/call relative", "        return new BlockPos(this.getX() - 1, this.getY(), this.getZ()); // Paper - Perf: Optimize BlockPos\n");
        source.replace("BlockPos/west(int)/call relative", """
                return steps == 0 ? this.immutable() : new BlockPos(this.getX() - steps, this.getY(), this.getZ()); // Paper - Perf: Optimize BlockPos
        """);
        source.replace("BlockPos/east()/call relative", "        return new BlockPos(this.getX() + 1, this.getY(), this.getZ()); // Paper - Perf: Optimize BlockPos\n");
        source.replace("BlockPos/east(int)/call relative", """
                return steps == 0 ? this.immutable() : new BlockPos(this.getX() + steps, this.getY(), this.getZ()); // Paper - Perf: Optimize BlockPos
        """);
        source.replace("BlockPos/relative(Direction)/call getX", """
                // Paper start - Perf: Optimize BlockPos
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
                        return new BlockPos(this.getX() + direction.getStepX(), this.getY() + direction.getStepY(), this.getZ() + direction.getStepZ());
                }
                // Paper end - Perf: Optimize BlockPos
        """);
        source.replace("before BlockPos/MutableBlockPos/set(int, int, int)/call setX", "after BlockPos/MutableBlockPos/set(int, int, int)/call setZ", """
                    this.x = x; // Paper - Perf: Manually inline methods in BlockPos
                    this.y = y; // Paper - Perf: Manually inline methods in BlockPos
                    this.z = z; // Paper - Perf: Manually inline methods in BlockPos
        """);
        source.replace("BlockPos/MutableBlockPos/setX(int)/call setX", "            this.x = x; // Paper - Perf: Manually inline methods in BlockPos\n");
        source.replace("BlockPos/MutableBlockPos/setY(int)/call setY", "            this.y = y; // Paper - Perf: Manually inline methods in BlockPos\n");
        source.replace("BlockPos/MutableBlockPos/setZ(int)/call setZ", "            this.z = z; // Paper - Perf: Manually inline methods in BlockPos\n");
    }
}
