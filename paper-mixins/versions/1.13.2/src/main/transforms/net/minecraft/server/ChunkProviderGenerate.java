package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkProviderGenerate implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ChunkProviderGenerate/a(BiomeBase[], int, int, int, double[])/if [1/8]", """
                                // CraftBukkit start - fix MC-54738
                                if (f5 < -1.8F) {
                                    f5 = -1.8F;
                                }
                                // CraftBukkit end
        """);
    }
}
