package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BiomeMesa implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("BiomeMesa/a(World, Random, ChunkSnapshot, int, int, double)/call nextInt",
        //? if >= 1.10.2 {
            """
                    if (i2 <= (world.paperConfig.generateFlatBedrock ? 0 : random.nextInt(5))) { // Paper - Configurable flat bedrock
        """);
        //?} else if >= 1.9.4 {
        /*    """
                    if (l1 <= (world.paperConfig.generateFlatBedrock ? 0 : random.nextInt(5))) { // Paper - Configurable flat bedrock
        """);
        *///?} else {
        /*    """
                    if (l1 <= (world.paperSpigotConfig.generateFlatBedrock ? 0 : random.nextInt(5))) { // PaperSpigot - Configurable flat bedrock
        """);
        *///?}
    }
}
