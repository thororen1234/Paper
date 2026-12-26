package io.papermc.paper.transforms.net.minecraft.world.level.levelgen;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NoiseBasedChunkGenerator implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.insert("after NoiseBasedChunkGenerator/buildSurface(ChunkAccess, NoiseChunk, RandomState, BiomeManager, Set<Holder<Biome>>, MaterialRule)/materialRule", """
                    , final net.minecraft.server.level.ServerLevel serverLevel // Paper - Flat bedrock generator settings
            """);
            source.replace("NoiseBasedChunkGenerator/buildSurface(ChunkAccess, NoiseChunk, RandomState, BiomeManager, Set<Holder<Biome>>, MaterialRule)/call getHeightAccessorForGeneration", """
                        WorldGenerationContext context = new WorldGenerationContext(this, protoChunk.getHeightAccessorForGeneration(), serverLevel); // Paper - Flat bedrock generator settings
            """);
            source.replace("NoiseBasedChunkGenerator/generateCarvers(ChunkAccess, Blender, NoiseChunk, RandomState, BiomeManager, WorldGenRegion, MaterialRule)/call getHeightAccessorForGeneration", """
                        WorldGenerationContext context = new WorldGenerationContext(this, chunk.getHeightAccessorForGeneration(), carverBiomeRegion.getMinecraftWorld());  // Paper - Flat bedrock generator settings
            """);
            source.insert("before NoiseBasedChunkGenerator/buildTerrain(ChunkAccess, Blender, RandomState, StructureManager, BiomeManager, WorldGenRegion, Set<Holder<Biome>>)/call noiseSettings", """
                    // Paper start - Bukkit chunk generator callbacks
                    return this.buildTerrain(chunk, blender, randomState, structureManager, biomeManager, carverBiomeRegion, possibleBiomes, null);
                }

                public CompletableFuture<ChunkAccess> buildTerrain(
                    final ChunkAccess chunk,
                    final Blender blender,
                    final RandomState randomState,
                    final StructureManager structureManager,
                    final BiomeManager biomeManager,
                    final @Nullable WorldGenRegion carverBiomeRegion,
                    final Set<Holder<Biome>> possibleBiomes,
                    final org.bukkit.craftbukkit.generator.@Nullable CustomChunkGenerator customGenerator
                ) {
                    // Paper end - Bukkit chunk generator callbacks
            """);
            source.insert("before NoiseBasedChunkGenerator/buildTerrain(ChunkAccess, Blender, RandomState, StructureManager, BiomeManager, WorldGenRegion, Set<Holder<Biome>>)/call height", """
                    // Paper start - Bukkit chunk generator callbacks
                    if (customGenerator != null && (noiseSettings.height() <= 0 || SharedConstants.debugVoidTerrain(chunk.getPos()))) {
                        return CompletableFuture.supplyAsync(() -> {
                            customGenerator.fillFromNoise(chunk);
                            customGenerator.buildSurface(chunk);
                            customGenerator.applyCarvers(chunk);
                            return chunk;
                        }, io.papermc.paper.FeatureHooks.getWorldgenExecutor());
                    }
                    // Paper end - Bukkit chunk generator callbacks
            """);
            source.insert("before NoiseBasedChunkGenerator/buildTerrain(ChunkAccess, Blender, RandomState, StructureManager, BiomeManager, WorldGenRegion, Set<Holder<Biome>>)/call doFill", """
                                if (customGenerator == null || customGenerator.shouldGenerateNoise(chunk)) // Paper - Bukkit chunk generator callbacks
            """);
            source.insert("after NoiseBasedChunkGenerator/buildTerrain(ChunkAccess, Blender, RandomState, StructureManager, BiomeManager, WorldGenRegion, Set<Holder<Biome>>)/try [2/4]", """
                            if (customGenerator != null) customGenerator.fillFromNoise(chunk); // Paper - Bukkit chunk generator callbacks
            """);
            source.replace("NoiseBasedChunkGenerator/buildTerrain(ChunkAccess, Blender, RandomState, StructureManager, BiomeManager, WorldGenRegion, Set<Holder<Biome>>)/call buildSurface", """
                                if (customGenerator == null || customGenerator.shouldGenerateSurface(chunk)) // Paper - Bukkit chunk generator callbacks
                                this.buildSurface(chunk, noiseChunk, randomState, biomeManager, possibleBiomes, materialRule, structureManager.level.getMinecraftWorld()); // Paper - Flat bedrock generator settings
            """);
            source.insert("after NoiseBasedChunkGenerator/buildTerrain(ChunkAccess, Blender, RandomState, StructureManager, BiomeManager, WorldGenRegion, Set<Holder<Biome>>)/try [3/4]", """
                            if (customGenerator != null) customGenerator.buildSurface(chunk); // Paper - Bukkit chunk generator callbacks
            """);
            source.insert("before NoiseBasedChunkGenerator/buildTerrain(ChunkAccess, Blender, RandomState, StructureManager, BiomeManager, WorldGenRegion, Set<Holder<Biome>>)/call generateCarvers", """
                                if (customGenerator == null || customGenerator.shouldGenerateCaves(chunk)) // Paper - Bukkit chunk generator callbacks
            """);
            source.insert("after NoiseBasedChunkGenerator/buildTerrain(ChunkAccess, Blender, RandomState, StructureManager, BiomeManager, WorldGenRegion, Set<Holder<Biome>>)/try [4/4]", """
                            if (customGenerator != null) customGenerator.applyCarvers(chunk); // Paper - Bukkit chunk generator callbacks
            """);
            source.replace("NoiseBasedChunkGenerator/buildTerrain(ChunkAccess, Blender, RandomState, StructureManager, BiomeManager, WorldGenRegion, Set<Holder<Biome>>)/call forName", """
                    }, Runnable::run) : CompletableFuture.completedFuture(chunk); // Paper - rewrite chunk system
            """);
        } else {
            source.insert("before NoiseBasedChunkGenerator/buildTerrain(ChunkAccess, Blender, RandomState, StructureManager, WorldGenRegion, Set<Holder<Biome>>)/call value", """
                    // Paper start - custom chunk generator support
                    return this.buildTerrain(chunk, blender, randomState, structureManager, carverBiomeRegion, possibleBiomes, (org.bukkit.craftbukkit.generator.CustomChunkGenerator) null);
                }

                public CompletableFuture<ChunkAccess> buildTerrain(
                    final ChunkAccess chunk,
                    final Blender blender,
                    final RandomState randomState,
                    final StructureManager structureManager,
                    final @Nullable WorldGenRegion carverBiomeRegion,
                    final Set<Holder<Biome>> possibleBiomes,
                    final org.bukkit.craftbukkit.generator.@Nullable CustomChunkGenerator customGenerator
                ) {
                    // Paper end - custom chunk generator support
            """);
            source.insert("before NoiseBasedChunkGenerator/buildTerrain(ChunkAccess, Blender, RandomState, StructureManager, WorldGenRegion, Set<Holder<Biome>>)/call height", """
                    // Paper start - custom chunk generator support
                    if (customGenerator != null && (noiseSettings.height() <= 0 || SharedConstants.debugVoidTerrain(chunk.getPos()))) {
                        return CompletableFuture.supplyAsync(() -> {
                            customGenerator.fillFromNoise(chunk);
                            customGenerator.buildSurface(chunk);
                            customGenerator.applyCarvers(chunk);
                            return chunk;
                        }, io.papermc.paper.FeatureHooks.getWorldgenExecutor());
                    }
                    // Paper end - custom chunk generator support
            """);
            source.replace("before NoiseBasedChunkGenerator/buildTerrain(ChunkAccess, Blender, RandomState, StructureManager, WorldGenRegion, Set<Holder<Biome>>)/call buildTerrain", "after NoiseBasedChunkGenerator/buildTerrain(ChunkAccess, Blender, RandomState, StructureManager, WorldGenRegion, Set<Holder<Biome>>)/call forName", """
                            () -> this.buildTerrain(chunk, blender, randomState, structureManager, carverBiomeRegion, possibleBiomes, noiseSettings, customGenerator), // Paper - custom chunk generator support
                            Runnable::run // Paper - rewrite chunk system
            """);
            source.insert("after NoiseBasedChunkGenerator/buildTerrain(ChunkAccess, Blender, RandomState, StructureManager, WorldGenRegion, Set<Holder<Biome>>, NoiseSettings)/noiseSettings", """
                    , final org.bukkit.craftbukkit.generator.@Nullable CustomChunkGenerator customGenerator // Paper - custom chunk generator support
            """);
            source.replace("NoiseBasedChunkGenerator/buildTerrain(ChunkAccess, Blender, RandomState, StructureManager, WorldGenRegion, Set<Holder<Biome>>, NoiseSettings)/access generateCarvingMask", """
                            carvingMask = (customGenerator != null && !customGenerator.shouldGenerateCaves(chunk)) ? null : this.generateCarvingMask( // Paper - custom chunk generator support
            """);
            source.replace("NoiseBasedChunkGenerator/buildTerrain(ChunkAccess, Blender, RandomState, StructureManager, WorldGenRegion, Set<Holder<Biome>>, NoiseSettings)/call materialRule", """
                            randomState, noiseChunk.cachingSamplers(), noiseChunk.volumeWithBlocks(), this.settings.value().materialRule().value(), chunk, possibleBiomes, structureManager.level.getMinecraftWorld() // Paper - Flat bedrock generator settings
            """);
            source.replace("NoiseBasedChunkGenerator/buildTerrain(ChunkAccess, Blender, RandomState, StructureManager, WorldGenRegion, Set<Holder<Biome>>, NoiseSettings)/call fillChunk", """
                            terrainBuilder.fillChunk(chunk, noiseChunk, carvingMask, structureManager.level.getMinecraftWorld(), customGenerator); // Paper - custom chunk generator support
            """);
        }
    }
}
