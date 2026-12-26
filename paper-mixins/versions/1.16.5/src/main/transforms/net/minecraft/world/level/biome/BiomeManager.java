package io.papermc.paper.transforms.net.minecraft.world.level.biome;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BiomeManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BiomeManager/a(BlockPosition)", """
            public BiomeBase getBiome(BlockPosition blockposition) { return a(blockposition); } // Paper - OBFHELPER
        """);
    }
}
