package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AxisAlignedBB implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before AxisAlignedBB/b(double, double, double)", """
            public final AxisAlignedBB expand(double x, double y, double z) { return b(x, y, z); } // Paper - OBFHELPER
        """);
        source.insert("after AxisAlignedBB/b(double, double, double)", """

            // Paper start
            public AxisAlignedBB grow(double d0) {
                return grow(d0, d0, d0);
            }
            // Paper end
        """);
        source.insert("before AxisAlignedBB/c(Vec3D)", """
            public final boolean contains(Vec3D vec3d) { return c(vec3d); } // Paper - OBFHELPER
        """);
        source.insert("before AxisAlignedBB/b(Vec3D, Vec3D)", """
            public final Optional<Vec3D> calculateIntercept(Vec3D vec3d, Vec3D vec3d1) { return b(vec3d, vec3d1); } // Paper - OBFHELPER
        """);
    }
}
