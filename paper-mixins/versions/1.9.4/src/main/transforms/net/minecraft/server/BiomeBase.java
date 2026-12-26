package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BiomeBase implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head BiomeBase/a(BiomeBase)", "tail BiomeBase/a(BiomeBase)", """
                return BiomeBase.REGISTRY_ID.a(biomebase); // Paper - decompile fix
        """);
        source.replace("after BiomeBase/b(World, Random, ChunkSnapshot, int, int, double)/l1", "head BiomeBase/b(World, Random, ChunkSnapshot, int, int, double)/block [3/17]", """
                    if (l1 <= (world.paperConfig.generateFlatBedrock ? 0 : random.nextInt(5))) { // Paper - Configurable flat bedrock
        """);
    }
}
