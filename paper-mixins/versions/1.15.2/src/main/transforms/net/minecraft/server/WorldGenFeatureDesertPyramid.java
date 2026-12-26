package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldGenFeatureDesertPyramid implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head WorldGenFeatureDesertPyramid/getSeed()", "tail WorldGenFeatureDesertPyramid/getSeed()", """
            // Spigot start
            protected int getSeed(World world) {
                return world.spigotConfig.desertSeed;
                // Spigot end
        """);
    }
}
