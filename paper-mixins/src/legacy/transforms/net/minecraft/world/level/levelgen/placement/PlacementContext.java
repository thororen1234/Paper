package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.placement;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PlacementContext implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head PlacementContext/<init>(WorldGenLevel, ChunkGenerator, Optional<PlacedFeature>)", "after PlacementContext/<init>(WorldGenLevel, ChunkGenerator, Optional<PlacedFeature>)/call super",
        //? if >= 1.20.4 {
            """
                super(generator, world, world.getLevel()); // Paper - Flat bedrock generator settings
        """);
        //?} else {
        /*    """
                super(generator, world, world.getLevel()); // Paper
        """);
        *///?}
    }
}
