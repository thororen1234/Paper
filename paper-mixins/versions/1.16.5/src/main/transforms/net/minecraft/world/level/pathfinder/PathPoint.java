package io.papermc.paper.transforms.net.minecraft.world.level.pathfinder;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathPoint implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before PathPoint/a", "after PathPoint/c", """
            public final int a; public final int getX() { return a; } // Paper - OBFHELPER
            public final int b; public final int getY() { return b; } // Paper - OBFHELPER
            public final int c; public final int getZ() { return c; } // Paper - OBFHELPER
        """);
    }
}
