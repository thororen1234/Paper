package io.papermc.paper.transforms.net.minecraft.world.level.levelgen;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkTerrainBuilder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ChunkTerrainBuilder/mutablePos", """
            // Paper start - optimise chunk generation
            private static final ThreadLocal<ca.spottedleaf.moonrise.patches.chunk_gen.buffer_alloc.ThreadLocalFixedDensityBufferCache> BUFFERS = ThreadLocal.withInitial(() -> {
                return new ca.spottedleaf.moonrise.patches.chunk_gen.buffer_alloc.ThreadLocalFixedDensityBufferCache();
            });
            // Paper end - optimise chunk generation
        """);
        source.insert("before ChunkTerrainBuilder/<init>(RandomState, DensitySamplerSet, DensityVolume, MaterialRule, BiomeResolver, Set<Holder<Biome>>)/block", """
                , final net.minecraft.server.level.ServerLevel level // Paper - Flat bedrock generator settings
        """);
        source.replace("ChunkTerrainBuilder/<init>(RandomState, DensitySamplerSet, DensityVolume, MaterialRule, BiomeResolver, Set<Holder<Biome>>)/new MaterialRuleContext", """
                this.ruleContext = new MaterialRuleContext(randomState.materialSystem(), randomState, expectedVolume, densitySamplers, biomeResolver, possibleBiomes, level); // Paper - Flat bedrock generator settings
                // Paper start - optimise chunk generation - provide a buffer allocator to significantly reduce memory allocations, the rule is compiled below which is where densities are prefilled
                final ca.spottedleaf.moonrise.patches.chunk_gen.buffer_alloc.ThreadLocalFixedDensityBufferCache allocator = BUFFERS.get();
                // note: a builder created while another is in use on this thread falls back to unpooled buffers
                this.ruleContext.moonrise$setDensityBufferAllocator(allocator == null ? null : allocator.acquire());
                BUFFERS.set(null);
                // Paper end - optimise chunk generation
        """);
        source.replace("ChunkTerrainBuilder/fillChunk(ChunkAccess, NoiseChunk, CarvingMask)/chunk", """
            // Paper start - custom chunk generator support
            public void fillChunk(final ChunkAccess chunk, final NoiseChunk noiseChunk, final @Nullable CarvingMask carvingMask
                , final net.minecraft.server.level.ServerLevel serverLevel
                , final org.bukkit.craftbukkit.generator.@Nullable CustomChunkGenerator customGenerator
            ) {
                final boolean generateSurface = customGenerator == null || customGenerator.shouldGenerateSurface(chunk);
                final boolean generateNoise = customGenerator == null || customGenerator.shouldGenerateNoise(chunk);
                final BlockState noiseFallbackBlockState = customGenerator == null ? null : customGenerator.getLegacyDefaultNoiseBlockState();
            // Paper end - custom chunk generator support
        """);
        source.insert("before ChunkTerrainBuilder/fillChunk(ChunkAccess, NoiseChunk, CarvingMask)/try", """
                final NoiseColumnProvider noiseColumnProvider = noiseColumnProviderFor(chunk, noiseChunk, serverLevel, customGenerator, generateNoise); // Paper - custom chunk generator support
        """);
        source.replace("ChunkTerrainBuilder/fillChunk(ChunkAccess, NoiseChunk, CarvingMask)/call prepareColumn", """
                            NoiseColumn column = noiseColumnProvider.prepareColumn(x, z); // Paper - custom chunk generator support
        """);
        source.replace("ChunkTerrainBuilder/fillChunk(ChunkAccess, NoiseChunk, CarvingMask)/call getBiome", """
                            Holder<Biome> surfaceBiome = !generateSurface ? SKIP_SURFACE_BIOME : chunk.getBiome(blockX, initialHeight, blockZ); // Paper - custom chunk generator support
        """);
        source.replace("ChunkTerrainBuilder/fillChunk(ChunkAccess, NoiseChunk, CarvingMask)/call aquifer", """
                            this.fillColumn(chunk, column, blockX, blockZ, carvingColumn, noiseChunk.aquifer(), generateSurface, noiseFallbackBlockState); // Paper - custom chunk generator support
        """);
        source.insert("before ChunkTerrainBuilder/fillChunk(ChunkAccess, NoiseChunk, CarvingMask)/block [8/9]", """

                    // Paper start - custom chunk generator support
                    if (customGenerator != null) {
                        customGenerator.buildSurface(chunk);
                        customGenerator.applyCarvers(chunk);
                    }
                    // Paper end - custom chunk generator support
        """);
        source.insert("after ChunkTerrainBuilder/fillChunk(ChunkAccess, NoiseChunk, CarvingMask)/enhanced_for_loop [2/2]", """
                    // Paper start - optimise chunk generation - release the buffer allocator once the chunk is filled
                    final ca.spottedleaf.moonrise.patches.chunk_gen.buffer_alloc.ThreadLocalFixedDensityBufferCache allocator = this.ruleContext.moonrise$removeDensityBufferAllocator();
                    if (allocator != null) {
                        allocator.release();
                        BUFFERS.set(allocator);
                    }
                    // Paper end - optimise chunk generation
        """);
        source.insert("after ChunkTerrainBuilder/fillColumn(ChunkAccess, NoiseColumn, int, int, CarvingMask.@Nullable Column, Aquifer)/aquifer", """
                , final boolean generateSurface // Paper - custom chunk generator support
                , final BlockState noiseFallbackBlockState // Paper - custom chunk generator support
        """);
        source.replace("ChunkTerrainBuilder/fillColumn(ChunkAccess, NoiseColumn, int, int, CarvingMask.@Nullable Column, Aquifer)/call tryApply [1/2]", """
                            BlockState block = !generateSurface ? noiseFallbackBlockState : this.ruleEvaluator.tryApply(blockX, blockY, blockZ); // Paper - custom chunk generator support
        """);
        source.insert("after ChunkTerrainBuilder/setBlock(ChunkAccess, int, int, int, BlockState)", """

            // Paper start - custom chunk generator support - support legacy noise generation
            // Mojang merged noise directly into a per-column generation. The legacy chunk generator however
            // only knows how to apply noise to an entire chunk.
            // To resolve this, if we have a custom generator available, we'll instead populate a fake proto chunk with the noise chunk data manually
            // (if the generate requests it via shouldGenerateNoise), then run the chunk generator over the proto chunk and finally
            // convert the proto chunks blocks back into noise block states between AIR, the fluids and SOLID for any other block.
            private static final Holder<Biome> SKIP_SURFACE_BIOME = Holder.direct(null);

            interface NoiseColumnProvider {
                NoiseColumn prepareColumn(int x, int z);
            }

            private NoiseColumnProvider noiseColumnProviderFor(
                final ChunkAccess chunk,
                final NoiseChunk noiseChunk,
                final net.minecraft.server.level.ServerLevel serverLevel,
                final org.bukkit.craftbukkit.generator.@Nullable CustomChunkGenerator customGenerator,
                final boolean generateNoise
            ) {
                if (customGenerator == null) return noiseChunk::prepareColumn;

                final DensityVolume volume = noiseChunk.volume();
                final net.minecraft.world.level.chunk.ProtoChunk generatorStorage = new net.minecraft.world.level.chunk.ProtoChunk(
                    chunk.getPos(),
                    net.minecraft.world.level.chunk.UpgradeData.EMPTY,
                    serverLevel,
                    serverLevel.palettedContainerFactory(),
                    null
                );

                // The generator wants a prefilled noise chunk from mojang.
                // This concept no longer exists. So instead we just consider all SOLID blocks stone, no matter the dimension as a "good enough" fallback.
                // We could attempt to parse a default block by dimension, however this is mutable by datapacks.
                if (generateNoise) {
                    for (int x = 0; x < volume.sizeX(); x++) {
                        final int localX = SectionPos.sectionRelative(volume.blockX(x));

                        for (int z = 0; z < volume.sizeZ(); z++) {
                            final int localZ = SectionPos.sectionRelative(volume.blockZ(z));

                            final NoiseColumn noiseColumn = noiseChunk.prepareColumn(x, z);
                            for (int y = noiseColumn.topIndexY(); y >= 0; y--) {
                                final BlockState noiseBlockState = java.util.Objects.requireNonNullElse(noiseColumn.getBlockForIndex(y), customGenerator.getLegacyDefaultNoiseBlockState());
                                setBlock(
                                    generatorStorage,
                                    localX,
                                    noiseColumn.blockY(y),
                                    localZ,
                                    noiseBlockState
                                );
                            }
                        }
                    }
                }

                customGenerator.fillFromNoise(generatorStorage, chunk);

                // Plugin generators are not bound by the noise settings of a dimension. So we need our columns to instead be the entire world height.
                final LevelHeightAccessor heightAccessor = chunk.getHeightAccessorForGeneration();
                final int minBlockY = heightAccessor.getMinY();
                final int maxBlockY = heightAccessor.getMaxY();

                // We will be reading these maxYs a total of 5 times per column.
                // Store them ahead of time instead.
                final int sizeX = volume.sizeX();
                final int sizeZ = volume.sizeZ();
                final int[] maxYs = new int[sizeX * sizeZ];
                for (int x = 0; x < sizeX; x++) {
                    final int localX = SectionPos.sectionRelative(volume.blockX(x));
                    for (int z = 0; z < sizeZ; z++) {
                        final int localZ = SectionPos.sectionRelative(volume.blockZ(z));
                        maxYs[x * sizeZ + z] = maxY(generatorStorage, minBlockY, maxBlockY, localX, localZ);
                    }
                }

                // Provide a different noise column here.
                // This is a lot more expensive than the vanilla flow.
                // Also size the column across the entire dimension height to allow plugins writing noise outside of noise gen volume.
                final NoiseColumn column = new NoiseColumn(minBlockY, heightAccessor.getHeight());
                return (x, z) -> {
                    java.util.Arrays.fill(column.blocks, NoiseColumn.AIR);
                    column.fluidUpdates.clear();
                    final int topIndexY = maxYs[x * sizeZ + z];
                    column.topIndexY = topIndexY;
                    column.surfaceGradientX = maxYs[Math.min(x + 1, sizeX - 1) * sizeZ + z] - maxYs[Math.max(x - 1, 0) * sizeZ + z];
                    column.surfaceGradientZ = maxYs[x * sizeZ + Math.min(z + 1, sizeZ - 1)] - maxYs[x * sizeZ + Math.max(z - 1, 0)];

                    if (topIndexY >= 0) {
                        final int localX = SectionPos.sectionRelative(volume.blockX(x));
                        final int localZ = SectionPos.sectionRelative(volume.blockZ(z));
                        visitColumnNonAirTopDown(generatorStorage, minBlockY, minBlockY + topIndexY, localX, localZ, (y, noiseBlock) -> {
                            if (noiseBlock.liquid()) {
                                column.blocks[y] = noiseBlock;
                                if (noiseChunk.aquifer().shouldScheduleFluidUpdate()) column.fluidUpdates.set(y);
                            } else {
                                column.blocks[y] = NoiseColumn.SOLID;
                            }
                            return false;
                        });
                    }

                    return column;
                };
            }

            private static int maxY(final ChunkAccess storage, final int minBlockY, final int maxBlockY, final int localX, final int localZ) {
                return visitColumnNonAirTopDown(storage, minBlockY, maxBlockY, localX, localZ, (_, _) -> true);
            }

            interface ColumnBlockVisitor {
                boolean visit(int indexY, BlockState state);
            }

            private static int visitColumnNonAirTopDown(
                final ChunkAccess generatorStorage, final int minBlockY, final int maxBlockY, final int localX, final int localZ,
                final ColumnBlockVisitor visitor
            ) {
                final int minSectionIdx = generatorStorage.getSectionIndex(minBlockY);
                final int maxSectionIdx = generatorStorage.getSectionIndex(maxBlockY);
                for (int sectionIdx = maxSectionIdx; sectionIdx >= minSectionIdx; sectionIdx--) {
                    final LevelChunkSection section = generatorStorage.getSection(sectionIdx);
                    if (section.hasOnlyAir()) continue;

                    // Technically, maxBlockY and minBlockY could give us *partial* sections.
                    // We hence *could* be reading blocks above the maxBlockY if said block is not the edge of a section.
                    // However, this does not actually happen, generation is constraint to section steps.
                    final int baseY = (sectionIdx - minSectionIdx) << 4;
                    for (int y = baseY + 15; y >= baseY; y--) {
                        final BlockState blockState = section.getBlockState(localX, y & 15, localZ);
                        if (blockState != NoiseColumn.AIR && visitor.visit(y, blockState)) {
                            return y;
                        }
                    }
                }

                return -1;
            }
            // Paper end - custom chunk generator support - support legacy noise generation
        """);
    }
}
