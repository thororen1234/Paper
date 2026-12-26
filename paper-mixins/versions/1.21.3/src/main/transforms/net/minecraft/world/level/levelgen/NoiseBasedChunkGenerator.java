package io.papermc.paper.transforms.net.minecraft.world.level.levelgen;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NoiseBasedChunkGenerator implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before NoiseBasedChunkGenerator/createBiomes(RandomState, Blender, StructureManager, ChunkAccess)/use Util", "tail NoiseBasedChunkGenerator/createBiomes(RandomState, Blender, StructureManager, ChunkAccess)", """
                }, Runnable::run); // Paper - rewrite chunk system
        """);
        source.replace("NoiseBasedChunkGenerator/buildSurface(WorldGenRegion, StructureManager, RandomState, ChunkAccess)/worldgenerationcontext", """
                    WorldGenerationContext worldgenerationcontext = new WorldGenerationContext(this, region, region.getMinecraftWorld()); // Paper - Flat bedrock generator settings
        """);
        source.replace("NoiseBasedChunkGenerator/applyCarvers(WorldGenRegion, long, RandomState, BiomeManager, StructureManager, ChunkAccess)/carvingcontext", """
                CarvingContext carvingcontext = new CarvingContext(this, chunkRegion.registryAccess(), chunk.getHeightAccessorForGeneration(), noisechunk, noiseConfig, ((NoiseGeneratorSettings) this.settings.value()).surfaceRule(), chunkRegion.getMinecraftWorld()); // Paper - Flat bedrock generator settings
        """);
        source.replace("before NoiseBasedChunkGenerator/fillFromNoise(Blender, RandomState, StructureManager, ChunkAccess)/use Util", "tail NoiseBasedChunkGenerator/fillFromNoise(Blender, RandomState, StructureManager, ChunkAccess)", """
                }, Runnable::run); // Paper - rewrite chunk system
        """);
    }
}
