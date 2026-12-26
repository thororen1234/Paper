package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldGenEndCityPieces implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("WorldGenEndCityPieces/Piece/a(String, BlockPosition, GeneratorAccess, Random, StructureBoundingBox)/entityshulker", """
                        EntityShulker entityshulker = EntityTypes.SHULKER.create(generatoraccess.getMinecraftWorld()); // Paper
        """);
    }
}
