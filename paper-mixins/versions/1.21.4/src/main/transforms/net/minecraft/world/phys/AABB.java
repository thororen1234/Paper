package io.papermc.paper.transforms.net.minecraft.world.phys;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AABB implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head AABB/getDirection(AABB, Vec3, double[], Direction, double, double, double)", "after AABB/getDirection(AABB, Vec3, double[], Direction, double, double, double)/aabb", """
            public static Direction getDirection(AABB aabb, Vec3 start, double[] minDistance, @Nullable Direction facing, double deltaX, double deltaY, double deltaZ) { // Paper - optimise collisions - public
        """);
    }
}
