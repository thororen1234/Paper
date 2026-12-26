package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldGenFeatureRandomScattered implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("WorldGenFeatureRandomScattered/a(ChunkGenerator<?>, Random, int, int, int, int)/call c", """
                ((SeededRandom) random).a(chunkgenerator.getSeed(), k2, l2, this.c(chunkgenerator.getWorld())); // Spigot
        """);
        source.replace("tail WorldGenFeatureRandomScattered/c()", "tail WorldGenFeatureRandomScattered", """
            protected abstract int c(World world); // Spigot
        """);
    }
}
