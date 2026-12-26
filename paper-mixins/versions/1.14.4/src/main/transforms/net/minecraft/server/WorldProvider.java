package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldProvider implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("tail WorldProvider/getDimensionManager()", "tail WorldProvider", """
            public DimensionManager getDimensionManager() { return this.f; } // CraftBukkit
        """);
    }
}
