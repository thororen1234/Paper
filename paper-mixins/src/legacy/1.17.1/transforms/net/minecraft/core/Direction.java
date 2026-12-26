package io.papermc.paper.transforms.net.minecraft.core;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Direction implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after Direction/BY_NORMAL", """
            // Paper start
            private final int adjX;
            private final int adjY;
            private final int adjZ;
            // Paper end
        """);
        source.insert("tail Direction/<init>(int, int, int, String, Direction.AxisDirection, Direction.Axis, Vec3i)", """
                // Paper start
                this.adjX = vector.getX();
                this.adjY = vector.getY();
                this.adjZ = vector.getZ();
                // Paper end
        """);
        source.replace("head Direction/getStepX()", "tail Direction/getStepX()", """
                return this.adjX; // Paper
        """);
        source.replace("head Direction/getStepY()", "tail Direction/getStepY()", """
                return this.adjY; // Paper
        """);
        source.replace("head Direction/getStepZ()", "tail Direction/getStepZ()", """
                return this.adjZ; // Paper
        """);
    }
}
