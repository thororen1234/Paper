package io.papermc.paper.transforms.net.minecraft.world.level.biome;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Biome implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before Biome/getTemperature(BlockPos, int)/l", "tail Biome/getTemperature(BlockPos, int)", """
                return this.getHeightAdjustedTemperature(blockPos, seaLevel); // Paper - optimise random ticking
        """);
    }
}
