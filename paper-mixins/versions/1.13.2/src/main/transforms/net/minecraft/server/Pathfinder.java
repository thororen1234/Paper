package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Pathfinder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after Pathfinder/c", "after Pathfinder/d", """
            private PathfinderAbstract d; public PathfinderAbstract getPathfinder() { return d; }  // Paper - OBFHELPER
        """);
    }
}
