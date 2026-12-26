package io.papermc.paper.transforms.net.minecraft.world.level.levelgen;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NoiseBasedChunkGenerator implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before package", """
        // keep
        """);
        source.replace("before NoiseBasedChunkGenerator/createBiomes(RandomState, Blender, StructureManager, ChunkAccess)/use Util", "tail NoiseBasedChunkGenerator/createBiomes(RandomState, Blender, StructureManager, ChunkAccess)", """
                }, Runnable::run); // Paper - rewrite chunk system
        """);
        source.replace("NoiseBasedChunkGenerator/buildSurface(WorldGenRegion, StructureManager, RandomState, ChunkAccess)/worldGenerationContext", """
                    WorldGenerationContext worldGenerationContext = new WorldGenerationContext(this, level, level.getMinecraftWorld()); // Paper - Flat bedrock generator settings
        """);
        source.replace("NoiseBasedChunkGenerator/applyCarvers(WorldGenRegion, long, RandomState, BiomeManager, StructureManager, ChunkAccess)/access settings", """
                    this, level.registryAccess(), chunk.getHeightAccessorForGeneration(), noiseChunk, random, this.settings.value().surfaceRule(), level.getMinecraftWorld() // Paper - Flat bedrock generator settings
        """);
        source.replace("before NoiseBasedChunkGenerator/fillFromNoise(Blender, RandomState, StructureManager, ChunkAccess)/use Util", "tail NoiseBasedChunkGenerator/fillFromNoise(Blender, RandomState, StructureManager, ChunkAccess)", """
                }, Runnable::run); // Paper - rewrite chunk system
        """);
    }
}
