package io.papermc.paper.transforms.net.minecraft.world.level.levelgen;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldgenRandom implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("WorldgenRandom/setLargeFeatureWithSalt(long, int, int, int)/plus", """
                long result = x * 341873128712L + z * 132897987541L + seed + blend; // Paper - diff on change for CustomChunkGenerator
        """);
    }
}
