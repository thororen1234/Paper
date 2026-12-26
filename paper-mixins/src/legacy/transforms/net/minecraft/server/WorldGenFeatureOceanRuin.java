package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldGenFeatureOceanRuin implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head WorldGenFeatureOceanRuin/getSeed()", "tail WorldGenFeatureOceanRuin/getSeed()", """
            // Spigot start
            protected int getSeed(World world) {
                return world.spigotConfig.oceanSeed;
                // Spigot end
        """);
    }
}
