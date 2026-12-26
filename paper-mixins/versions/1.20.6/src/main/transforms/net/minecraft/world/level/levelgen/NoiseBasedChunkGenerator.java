package io.papermc.paper.transforms.net.minecraft.world.level.levelgen;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NoiseBasedChunkGenerator implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before NoiseBasedChunkGenerator/createBiomes(Executor, RandomState, Blender, StructureManager, ChunkAccess)/call backgroundExecutor", "tail NoiseBasedChunkGenerator/createBiomes(Executor, RandomState, Blender, StructureManager, ChunkAccess)", """
                }), executor); // Paper - run with supplied executor
        """);
        source.replace("after NoiseBasedChunkGenerator/buildSurface(WorldGenRegion, StructureManager, RandomState, ChunkAccess)/call getPos", "after NoiseBasedChunkGenerator/buildSurface(WorldGenRegion, StructureManager, RandomState, ChunkAccess)/worldgenerationcontext", """
                    WorldGenerationContext worldgenerationcontext = new WorldGenerationContext(this, region, region.getMinecraftWorld()); // Paper - Flat bedrock generator settings
        """);
        source.replace("after NoiseBasedChunkGenerator/applyCarvers(WorldGenRegion, long, RandomState, BiomeManager, StructureManager, ChunkAccess, GenerationStep.Carving)/aquifer", "before NoiseBasedChunkGenerator/applyCarvers(WorldGenRegion, long, RandomState, BiomeManager, StructureManager, ChunkAccess, GenerationStep.Carving)/carvingmask", """
                CarvingContext carvingcontext = new CarvingContext(this, chunkRegion.registryAccess(), chunk.getHeightAccessorForGeneration(), noisechunk, noiseConfig, ((NoiseGeneratorSettings) this.settings.value()).surfaceRule(), chunkRegion.getMinecraftWorld()); // Paper - Flat bedrock generator settings
        """);
        source.replace("NoiseBasedChunkGenerator/fillFromNoise(Executor, Blender, RandomState, StructureManager, ChunkAccess)/throwable", """
                    }), executor).whenCompleteAsync((ichunkaccess1, throwable) -> { // Paper - run with supplied executor
        """);
    }
}
