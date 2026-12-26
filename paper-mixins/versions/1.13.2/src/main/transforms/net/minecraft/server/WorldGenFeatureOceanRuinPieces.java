package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldGenFeatureOceanRuinPieces implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before WorldGenFeatureOceanRuinPieces/a/a(String, BlockPosition, GeneratorAccess, Random, StructureBoundingBox)/entitydrowned", "before WorldGenFeatureOceanRuinPieces/a/a(String, BlockPosition, GeneratorAccess, Random, StructureBoundingBox)/call di", """
                        EntityDrowned entitydrowned = EntityTypes.DROWNED.create(generatoraccess.getMinecraftWorld()); // Paper
        """);
    }
}
