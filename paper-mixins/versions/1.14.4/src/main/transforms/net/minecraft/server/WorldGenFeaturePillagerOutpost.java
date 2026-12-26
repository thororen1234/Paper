package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldGenFeaturePillagerOutpost implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head WorldGenFeaturePillagerOutpost/getSeed()", "tail WorldGenFeaturePillagerOutpost/getSeed()", """
            // Spigot start
            protected int getSeed(World world) {
                return world.spigotConfig.outpostSeed;
                // Spigot end
        """);
    }
}
