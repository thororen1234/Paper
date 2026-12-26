package io.papermc.paper.transforms.net.minecraft.core;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Direction implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before Direction", "head Direction", """
        public enum Direction implements StringRepresentable, ca.spottedleaf.moonrise.patches.collisions.util.CollisionDirection { // Paper - optimise collisions
        """);
        source.insert("before Direction/<init>(int, int, int, String, Direction.AxisDirection, Direction.Axis, Vec3i)", """
            // Paper start - Perf: Inline shift direction fields
            private final int adjX;
            private final int adjY;
            private final int adjZ;
            // Paper end - Perf: Inline shift direction fields
            // Paper start - optimise collisions
            private static final int RANDOM_OFFSET = 2017601568;
            private Direction opposite;
            private Quaternionf rotation;
            private int id;
            private int stepX;
            private int stepY;
            private int stepZ;

            private Quaternionf getRotationUncached() {
                switch ((Direction)(Object)this) {
                    case DOWN: {
                        return new Quaternionf().rotationX(3.1415927F);
                    }
                    case UP: {
                        return new Quaternionf();
                    }
                    case NORTH: {
                        return new Quaternionf().rotationXYZ(1.5707964F, 0.0F, 3.1415927F);
                    }
                    case SOUTH: {
                        return new Quaternionf().rotationX(1.5707964F);
                    }
                    case WEST: {
                        return new Quaternionf().rotationXYZ(1.5707964F, 0.0F, 1.5707964F);
                    }
                    case EAST: {
                        return new Quaternionf().rotationXYZ(1.5707964F, 0.0F, -1.5707964F);
                    }
                    default: {
                        throw new IllegalStateException();
                    }
                }
            }

            @Override
            public final int moonrise$uniqueId() {
                return this.id;
            }
            // Paper end - optimise collisions

        """);
        source.insert("tail Direction/<init>(int, int, int, String, Direction.AxisDirection, Direction.Axis, Vec3i)",
        //? if >= 1.21.4 {
            """
                // Paper start - Perf: Inline shift direction fields
                this.adjX = normal.getX();
                this.adjY = normal.getY();
                this.adjZ = normal.getZ();
                // Paper end - Perf: Inline shift direction fields
        """);
        //?} else {
        /*    """
                // Paper start - Perf: Inline shift direction fields
                this.adjX = vector.getX();
                this.adjY = vector.getY();
                this.adjZ = vector.getZ();
                // Paper end - Perf: Inline shift direction fields
        """);
        *///?}
        source.replace("head Direction/getRotation()", "tail Direction/getRotation()", """
                // Paper start - optimise collisions
                try {
                    return (Quaternionf)this.rotation.clone();
                } catch (final CloneNotSupportedException ex) {
                    throw new InternalError(ex);
                }
                // Paper end - optimise collisions
        """);
        source.replace("head Direction/getOpposite()", "tail Direction/getOpposite()", """
                return this.opposite; // Paper - optimise collisions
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
        source.insert("tail Direction", """

            // Paper start - optimise collisions
            static {
                for (final Direction direction : VALUES) {
                    ((Direction)(Object)direction).opposite = from3DDataValue(((Direction)(Object)direction).oppositeIndex);
                    ((Direction)(Object)direction).rotation = ((Direction)(Object)direction).getRotationUncached();
                    ((Direction)(Object)direction).id = it.unimi.dsi.fastutil.HashCommon.murmurHash3(it.unimi.dsi.fastutil.HashCommon.murmurHash3(direction.ordinal() + RANDOM_OFFSET) + RANDOM_OFFSET);
                    ((Direction)(Object)direction).stepX = ((Direction)(Object)direction).normal.getX();
                    ((Direction)(Object)direction).stepY = ((Direction)(Object)direction).normal.getY();
                    ((Direction)(Object)direction).stepZ = ((Direction)(Object)direction).normal.getZ();
                }
            }
            // Paper end - optimise collisions
        """);
    }
}
