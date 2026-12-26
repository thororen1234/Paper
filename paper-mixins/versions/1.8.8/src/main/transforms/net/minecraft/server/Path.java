package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Path implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Path/a", """
            private PathPoint[] a = new PathPoint[128]; // CraftBukkit - reduce default size
        """);
    }
}
