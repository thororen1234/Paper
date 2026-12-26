package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldGenLargeFeature implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after WorldGenLargeFeature/a(int, int)/j1", "after WorldGenLargeFeature/a(int, int)/random",
        //? if >= 1.9.4 {
            """
                Random random = this.g.a(i1, j1, this.g.spigotConfig.largeFeatureSeed); // Spigot
        """);
        //?} else {
        /*    """
                Random random = this.c.a(i1, j1, this.c.spigotConfig.largeFeatureSeed); // Spigot
        """);
        *///?}
    }
}
