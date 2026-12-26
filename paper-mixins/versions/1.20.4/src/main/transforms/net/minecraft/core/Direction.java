package io.papermc.paper.transforms.net.minecraft.core;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Direction implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Direction/<init>(int, int, int, String, Direction.AxisDirection, Direction.Axis, Vec3i)", """
            // Paper start - Perf: Inline shift direction fields
            private final int adjX;
            private final int adjY;
            private final int adjZ;
            // Paper end - Perf: Inline shift direction fields
            // Paper start - optimise collisions
            private static final int RANDOM_OFFSET = 2017601568;
            private Direction opposite;
            static {
                for (final Direction direction : VALUES) {
                    direction.opposite = from3DDataValue(direction.oppositeIndex);
                }
            }

            private final int id = it.unimi.dsi.fastutil.HashCommon.murmurHash3(it.unimi.dsi.fastutil.HashCommon.murmurHash3(this.ordinal() + RANDOM_OFFSET) + RANDOM_OFFSET);

            public final int uniqueId() {
                return this.id;
            }
            // Paper end - optimise collisions

        """);
        source.insert("tail Direction/<init>(int, int, int, String, Direction.AxisDirection, Direction.Axis, Vec3i)", """
                // Paper start - Perf: Inline shift direction fields
                this.adjX = vector.getX();
                this.adjY = vector.getY();
                this.adjZ = vector.getZ();
                // Paper end - Perf: Inline shift direction fields
        """);
        source.replace("head Direction/getStepX()", "tail Direction/getStepX()", """
                return this.adjX; // Paper - Perf: Inline shift direction fields
        """);
        source.replace("head Direction/getStepY()", "tail Direction/getStepY()", """
                return this.adjY; // Paper - Perf: Inline shift direction fields
        """);
        source.replace("head Direction/getStepZ()", "tail Direction/getStepZ()", """
                return this.adjZ; // Paper - Perf: Inline shift direction fields
        """);
    }
}
