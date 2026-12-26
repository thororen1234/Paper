package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BiomeMesa implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("BiomeMesa/a(World, Random, ChunkSnapshot, int, int, double)/call nextInt", """
                    if (i2 <= (world.paperConfig.generateFlatBedrock ? 0 : random.nextInt(5))) { // Paper - Configurable flat bedrock
        """);
        source.insert("before BiomeMesa/a/a(World, Random)/int_literal", """
                    if (world.paperConfig.disableMesaAdditionalGold) return; // Paper
        """);
    }
}
