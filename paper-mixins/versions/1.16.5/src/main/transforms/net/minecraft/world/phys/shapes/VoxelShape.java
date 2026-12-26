package io.papermc.paper.transforms.net.minecraft.world.phys.shapes;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class VoxelShape implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before VoxelShape/a(double, double, double)", """
            public final VoxelShape offset(double x, double y, double z) { return this.a(x, y, z); } // Paper - OBFHELPER
        """);
    }
}
