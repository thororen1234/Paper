package io.papermc.paper.transforms.net.minecraft.world.level.biome;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BiomeManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before BiomeManager/getFiddle(long)/call floorMod", "after BiomeManager/getFiddle(long)/minus", """
                return (double)(((rval >> 24) & (1024 - 1)) - (1024/2)) * (0.9 / 1024.0); // Paper - avoid floorMod, fp division, and fp subtraction
        """);
    }
}
