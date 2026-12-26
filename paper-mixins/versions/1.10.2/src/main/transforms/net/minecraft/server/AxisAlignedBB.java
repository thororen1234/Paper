package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AxisAlignedBB implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before AxisAlignedBB/b(AxisAlignedBB)", """
            public final boolean intersects(AxisAlignedBB intersecting) { return this.b(intersecting); } // Paper - OBFHELPER
        """);
    }
}
