package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BiomeStorage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail BiomeStorage", """

            // CraftBukkit start
            public void setBiome(int i, int j, int k, BiomeBase biome) {
                int l = i & BiomeStorage.b;
                int i1 = MathHelper.clamp(j, 0, BiomeStorage.c);
                int j1 = k & BiomeStorage.b;

                this.h[i1 << BiomeStorage.e + BiomeStorage.e | j1 << BiomeStorage.e | l] = biome;
            }
            // CraftBukkit end
        """);
    }
}
