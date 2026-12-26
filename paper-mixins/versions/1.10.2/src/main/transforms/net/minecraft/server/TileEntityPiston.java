package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TileEntityPiston implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head TileEntityPiston/E_()", """
                if (this.world == null) return; // CraftBukkit
        """);
    }
}
