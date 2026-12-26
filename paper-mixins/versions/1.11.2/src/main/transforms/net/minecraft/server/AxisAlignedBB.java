package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AxisAlignedBB implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before AxisAlignedBB/c(AxisAlignedBB)", """
            public final boolean intersects(AxisAlignedBB intersecting) { return this.c(intersecting); } // Paper - OBFHELPER
        """);
    }
}
