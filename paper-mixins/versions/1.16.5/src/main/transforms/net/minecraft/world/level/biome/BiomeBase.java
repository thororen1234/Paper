package io.papermc.paper.transforms.net.minecraft.world.level.biome;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BiomeBase implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access structure", """
        import net.minecraft.world.level.levelgen.structure.StructureStart;
        """);
        source.insert("before BiomeBase/b", """
            // Paper start
            private static class dProxy extends BiomeBase.d {
                private dProxy(Precipitation biomebase_precipitation, float f, TemperatureModifier biomebase_temperaturemodifier, float f1) {
                    super(biomebase_precipitation, f, biomebase_temperaturemodifier, f1);
                }
            };
            // Paper end
        """);
        source.replace("head BiomeBase/block [1/15]", "head BiomeBase/block [2/15]", """
                return instance.group(dProxy.a.forGetter((biomebase) -> { // Paper
        """);
        source.replace("head BiomeBase/block [9/15]", "head BiomeBase/block [10/15]", """
                return instance.group(dProxy.a.forGetter((biomebase) -> { // Paper
        """);
        source.replace("before BiomeBase/a(StructureManager, ChunkGenerator, RegionLimitedWorldAccess, long, SeededRandom, BlockPosition)/call forEach", "before BiomeBase/a(StructureManager, ChunkGenerator, RegionLimitedWorldAccess, long, SeededRandom, BlockPosition)/exception", """
                                // Paper start - remove structure streams
                                for (StructureStart<?> structureStart : structuremanager.getFeatureStarts(SectionPosition.a(blockposition), structuregenerator)) {
                                    structureStart.a(regionlimitedworldaccess, structuremanager, chunkgenerator, seededrandom, new StructureBoundingBox(k1, l1, k1 + 15, l1 + 15), new ChunkCoordIntPair(i1, j1));
                                }
                                // Paper end
        """);
    }
}
