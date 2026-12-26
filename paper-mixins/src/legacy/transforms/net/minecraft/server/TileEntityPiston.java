package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TileEntityPiston implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.10.2 {
            "head TileEntityPiston/E_()",
            //?} else {
            /*"head TileEntityPiston/c()",
            *///?}
            """
                if (this.world == null) return; // CraftBukkit
        """);
    }
}
