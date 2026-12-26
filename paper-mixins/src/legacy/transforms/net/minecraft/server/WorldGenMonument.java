package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldGenMonument implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("WorldGenMonument/a(ChunkGenerator<?>, Random, int, int, int, int)/call a", """
                ((SeededRandom) random).a(chunkgenerator.getSeed(), k2, l2, chunkgenerator.getWorld().spigotConfig.monumentSeed); // Spigot
        """);
    }
}
