package io.papermc.paper.transforms.net.minecraft.world.phys;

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
        source.insert("before AxisAlignedBB/c(AxisAlignedBB)", """
            public final boolean intersects(AxisAlignedBB axisalignedbb) { return this.c(axisalignedbb); } // Paper - OBFHELPER
        """);
        source.insert("before AxisAlignedBB/a(double, double, double, double, double, double)", """
            public final boolean intersects(double d0, double d1, double d2, double d3, double d4, double d5) { return a(d0, d1, d2, d3, d4, d5); } // Paper - OBFHELPER
        """);
        source.insert("before AxisAlignedBB/d(Vec3D)", """
            public final boolean contains(Vec3D vec3d) { return d(vec3d); } // Paper - OBFHELPER
        """);
        source.insert("before AxisAlignedBB/a()", """
            public final double getAverageSideLength(){return a();} // Paper - OBFHELPER
        """);
        source.insert("before AxisAlignedBB/b(Vec3D, Vec3D)", """
            public final Optional<Vec3D> calculateIntercept(Vec3D vec3d, Vec3D vec3d1) { return b(vec3d, vec3d1); } // Paper - OBFHELPER
        """);
    }
}
