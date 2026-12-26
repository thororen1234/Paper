package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldGenFeatureShipwreck implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before WorldGenFeatureShipwreck/c()", "tail WorldGenFeatureShipwreck/c()", """
            // Spigot start
            protected int c(World world) {
                return world.spigotConfig.shipwreckSeed;
                // Spigot end
        """);
    }
}
