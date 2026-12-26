package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldGenMonument implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after WorldGenMonument/a(int, int)/j1", "after WorldGenMonument/a(int, int)/random", """
                Random random = this.g.a(i1, j1, this.g.spigotConfig.monumentSeed); // Spigot
        """);
        source.replace("before WorldGenMonument/getNearestGeneratedFeature(World, BlockPosition, boolean)/return", "tail WorldGenMonument/getNearestGeneratedFeature(World, BlockPosition, boolean)", """
                return a(world, this, blockposition, this.d, this.h, this.g.spigotConfig.monumentSeed, true, 100, flag); // Spigot
        """);
    }
}
