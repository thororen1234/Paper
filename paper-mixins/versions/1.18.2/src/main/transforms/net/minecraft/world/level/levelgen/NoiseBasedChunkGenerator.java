package io.papermc.paper.transforms.net.minecraft.world.level.levelgen;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NoiseBasedChunkGenerator implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after NoiseBasedChunkGenerator/buildSurface(WorldGenRegion, StructureFeatureManager, ChunkAccess)/call getPos", "before NoiseBasedChunkGenerator/buildSurface(WorldGenRegion, StructureFeatureManager, ChunkAccess)/type_cast", """
                    WorldGenerationContext worldgenerationcontext = new WorldGenerationContext(this, region, region.getMinecraftWorld()); // Paper
        """);
        source.replace("after NoiseBasedChunkGenerator/applyCarvers(WorldGenRegion, long, BiomeManager, StructureFeatureManager, ChunkAccess, GenerationStep.Carving)/aquifer", "before NoiseBasedChunkGenerator/applyCarvers(WorldGenRegion, long, BiomeManager, StructureFeatureManager, ChunkAccess, GenerationStep.Carving)/carvingmask", """
                CarvingContext carvingcontext = new CarvingContext(this, chunkRegion.registryAccess(), chunk.getHeightAccessorForGeneration(), noisechunk, chunkRegion.getMinecraftWorld()); // Paper
        """);
    }
}
