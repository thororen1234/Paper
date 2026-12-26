package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.placement;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PlacementContext implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("PlacementContext/<init>(WorldGenLevel, ChunkGenerator, Optional<PlacedFeature>)/call super", """
                super(generator, level, level.getLevel()); // Paper - Flat bedrock generator settings
        """);
    }
}
