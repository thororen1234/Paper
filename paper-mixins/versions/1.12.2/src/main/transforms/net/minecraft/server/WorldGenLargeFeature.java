package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldGenLargeFeature implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after WorldGenLargeFeature/a(int, int)/j1", "after WorldGenLargeFeature/a(int, int)/random", """
                Random random = this.g.a(i1, j1, this.g.spigotConfig.largeFeatureSeed); // Spigot
        """);
        source.replace("before WorldGenLargeFeature/getNearestGeneratedFeature(World, BlockPosition, boolean)/return", "tail WorldGenLargeFeature/getNearestGeneratedFeature(World, BlockPosition, boolean)", """
                return a(world, this, blockposition, this.d, 8, this.g.spigotConfig.largeFeatureSeed, false, 100, flag); // Spigot
        """);
    }
}
