package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Pathfinder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after Pathfinder/d", "after Pathfinder/e", """
            private PathfinderAbstract e; public PathfinderAbstract getPathfinder() { return this.e; }  // Paper - OBFHELPER
        """);
    }
}
