package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldGenFeatureShipwreck implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head WorldGenFeatureShipwreck/getSeed()", "tail WorldGenFeatureShipwreck/getSeed()", """
            // Spigot start
            protected int getSeed(World world) {
                return world.spigotConfig.shipwreckSeed;
                // Spigot end
        """);
    }
}
