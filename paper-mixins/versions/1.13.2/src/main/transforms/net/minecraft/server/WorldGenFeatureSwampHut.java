package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldGenFeatureSwampHut implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before WorldGenFeatureSwampHut/c()", "tail WorldGenFeatureSwampHut/c()", """
            // Spigot start
            protected int c(World world) {
                return world.spigotConfig.swampSeed;
                // Spigot end
        """);
    }
}
