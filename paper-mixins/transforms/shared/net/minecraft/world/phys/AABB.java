package io.papermc.paper.transforms.net.minecraft.world.phys;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AABB implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("AABB/getDirection(AABB, Vec3, double[], Direction, double, double, double)/annotation [1/2]", """
            public static @Nullable Direction getDirection( // Paper - optimise collisions - public
        """);
    }
}
