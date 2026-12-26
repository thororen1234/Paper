package io.papermc.paper.transforms.net.minecraft.world.phys;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AABB implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after AABB/<init>(double, double, double, double, double, double)", """

            // Paper start
            public AABB(double minX, double minY, double minZ, double maxX, double maxY, double maxZ, boolean dummy) {
                this.minX = minX;
                this.minY = minY;
                this.minZ = minZ;
                this.maxX = maxX;
                this.maxY = maxY;
                this.maxZ = maxZ;
            }
            // Paper end
        """);
        //? if >= 1.20.4 {
        source.replace("head AABB/getDirection(AABB, Vec3, double[], Direction, double, double, double)", "before AABB/getDirection(AABB, Vec3, double[], Direction, double, double, double)/box", """
            public static Direction getDirection( // Paper - optimise collisions - public
        """);
        //?}
    }
}
