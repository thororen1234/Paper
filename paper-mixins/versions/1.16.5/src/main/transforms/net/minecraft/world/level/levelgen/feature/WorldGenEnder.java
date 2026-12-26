package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.feature;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldGenEnder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before WorldGenEnder/a(GeneratorAccessSeed, ChunkGenerator, Random, BlockPosition, WorldGenFeatureEndSpikeConfiguration)", "head WorldGenEnder/a(GeneratorAccessSeed, ChunkGenerator, Random, BlockPosition, WorldGenFeatureEndSpikeConfiguration)", """
            public boolean generate(GeneratorAccessSeed generatoraccessseed, ChunkGenerator chunkgenerator, Random random, BlockPosition blockposition, WorldGenFeatureEndSpikeConfiguration worldgenfeatureendspikeconfiguration) { // Paper - decompile fix
        """);
        source.insert("after WorldGenEnder/a(WorldAccess, Random, WorldGenFeatureEndSpikeConfiguration, WorldGenEnder.Spike)/float_literal", """
                entityendercrystal.generatedByDragonFight = true;
        """);
    }
}
