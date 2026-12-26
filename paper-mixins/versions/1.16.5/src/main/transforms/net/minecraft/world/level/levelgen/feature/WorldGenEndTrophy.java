package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.feature;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldGenEndTrophy implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("WorldGenEndTrophy/a", """
            public static final BlockPosition a = BlockPosition.ZERO; public static BlockPosition getPosition() { return a; } // Paper - OBFHELPER
        """);
        source.replace("before WorldGenEndTrophy/a(GeneratorAccessSeed, ChunkGenerator, Random, BlockPosition, WorldGenFeatureEmptyConfiguration)", "head WorldGenEndTrophy/a(GeneratorAccessSeed, ChunkGenerator, Random, BlockPosition, WorldGenFeatureEmptyConfiguration)", """
            public boolean generate(GeneratorAccessSeed generatoraccessseed, ChunkGenerator chunkgenerator, Random random, BlockPosition blockposition, WorldGenFeatureEmptyConfiguration worldgenfeatureemptyconfiguration) { // Paper - decompile fix
        """);
    }
}
