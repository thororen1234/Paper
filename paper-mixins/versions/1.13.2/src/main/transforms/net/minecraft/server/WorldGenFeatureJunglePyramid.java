package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldGenFeatureJunglePyramid implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before WorldGenFeatureJunglePyramid/c()", "tail WorldGenFeatureJunglePyramid/c()", """
            // Spigot start
            protected int c(World world) {
                return world.spigotConfig.jungleSeed;
                // Spigot end
        """);
    }
}
