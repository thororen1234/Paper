package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldGenWoodlandMansionPieces implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head WorldGenWoodlandMansionPieces/h/<init>()", "tail WorldGenWoodlandMansionPieces/h/<init>()", """
                    super(); // Paper - decompile fix
        """);
        source.replace("head WorldGenWoodlandMansionPieces/f/<init>()", "tail WorldGenWoodlandMansionPieces/f/<init>()", """
                    super(); // Paper - decompile fix
        """);
        source.replace("head WorldGenWoodlandMansionPieces/a/<init>()", "tail WorldGenWoodlandMansionPieces/a/<init>()", """
                    super(); // Paper - decompile fix
        """);
        source.replace("before WorldGenWoodlandMansionPieces/i/a(String, BlockPosition, GeneratorAccess, Random, StructureBoundingBox)/entityevoker", "before WorldGenWoodlandMansionPieces/i/a(String, BlockPosition, GeneratorAccess, Random, StructureBoundingBox)/call di [1/2]", """
                        EntityEvoker entityevoker = EntityTypes.EVOKER.create(generatoraccess.getMinecraftWorld()); // Paper
        """);
        source.replace("before WorldGenWoodlandMansionPieces/i/a(String, BlockPosition, GeneratorAccess, Random, StructureBoundingBox)/entityvindicator", "before WorldGenWoodlandMansionPieces/i/a(String, BlockPosition, GeneratorAccess, Random, StructureBoundingBox)/call di [2/2]", """
                        EntityVindicator entityvindicator = EntityTypes.VINDICATOR.create(generatoraccess.getMinecraftWorld()); // Paper
        """);
    }
}
