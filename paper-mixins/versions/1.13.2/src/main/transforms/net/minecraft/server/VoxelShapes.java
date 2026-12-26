package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class VoxelShapes implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Iterator", """
        import java.util.List; // paper
        """);
        source.insert("before VoxelShapes/b(VoxelShape, VoxelShape, EnumDirection)", """
            // Paper start - copy of above without the use of the streams API
            public static double a(EnumDirection.EnumAxis enumdirection_enumaxis, AxisAlignedBB axisalignedbb, List<VoxelShape> shapes, double d0) {
                for (Iterator iterator = shapes.iterator(); iterator.hasNext(); d0 = ((VoxelShape) iterator.next()).a(enumdirection_enumaxis, axisalignedbb, d0)) {
                    // Paper end
                    if (Math.abs(d0) < 1.0E-7D) {
                        return 0.0D;
                    }
                }

                return d0;
            }

        """);
    }
}
