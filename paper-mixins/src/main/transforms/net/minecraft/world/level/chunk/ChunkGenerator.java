package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkGenerator implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.replace("before ChunkGenerator/createState(HolderLookup<StructureSet>, RandomState, long)", "after ChunkGenerator/createState(HolderLookup<StructureSet>, RandomState, long)/call getOrigin", """
                public ChunkGeneratorStructureState createState(final HolderLookup<StructureSet> structureSets, final RandomState randomState, final long legacyLevelSeed, final org.spigotmc.SpigotWorldConfig conf) { // Spigot
                    return ChunkGeneratorStructureState.createForNormal(randomState, legacyLevelSeed, this.getOrigin(randomState), this.biomeSource, structureSets, conf); // Spigot
            """);
            source.replace("ChunkGenerator/createBiomes(RandomState, Blender, StructureManager, ChunkAccess)/call forName", """
                    }, Runnable::run); // Paper - rewrite chunk system
            """);
            source.replace("ChunkGenerator/doCreateBiomes(Blender, RandomState, ChunkAccess)/call acquireDensityBufferPool", """
                    // Paper start - optimise chunk generation - use thread local allocator
                    final ca.spottedleaf.moonrise.patches.chunk_gen.buffer_alloc.ThreadLocalDensityBufferArena threadLocalAllocator = ca.spottedleaf.moonrise.patches.chunk_gen.buffer_alloc.ThreadLocalDensityBufferArena.acquire();
                    DensityBufferPool bufferPool = threadLocalAllocator == null ? randomState.acquireDensityBufferPool() : threadLocalAllocator;
                    // Paper end - optimise chunk generation - use thread local allocator
            """);
            source.replace("ChunkGenerator/doCreateBiomes(Blender, RandomState, ChunkAccess)/call releaseDensityBufferPool", """
                        // Paper start - optimise chunk generation - use thread local allocator
                        if (!(bufferPool instanceof ca.spottedleaf.moonrise.patches.chunk_gen.buffer_alloc.ThreadLocalDensityBufferArena threadLocalDensityBufferArena)) {
                            randomState.releaseDensityBufferPool(bufferPool);
                        } else {
                            ca.spottedleaf.moonrise.patches.chunk_gen.buffer_alloc.ThreadLocalDensityBufferArena.release(threadLocalDensityBufferArena);
                        }
                        // Paper end - optimise chunk generation - use thread local allocator
            """);
        } else {
            source.replace("before ChunkGenerator/createState(HolderLookup<StructureSet>, RandomState, long)", "after ChunkGenerator/createState(HolderLookup<StructureSet>, RandomState, long)/call getOrigin", """
                public ChunkGeneratorStructureState createState(final HolderLookup<StructureSet> structureSets, final RandomState randomState, final long legacyLevelSeed, final io.papermc.paper.configuration.WorldConfiguration conf) { // Spigot
                    return ChunkGeneratorStructureState.createForNormal(randomState, legacyLevelSeed, this.getOrigin(randomState), this.biomeSource, structureSets, conf); // Spigot
            """);
            source.replace("ChunkGenerator/createNoiseBiomes(RandomState, Blender, ProtoChunk, PalettedContainerFactory)/call forName", """
                    }, Runnable::run); // Paper - rewrite chunk system
            """);
            source.replace("ChunkGenerator/doCreateNoiseBiomes(Blender, RandomState, ProtoChunk, PalettedContainerFactory)/call acquireDensityBufferPool", """
                    // Paper start - optimise chunk generation - use thread local allocator
                    final ca.spottedleaf.moonrise.patches.chunk_gen.buffer_alloc.ThreadLocalDensityBufferArena threadLocalAllocator = ca.spottedleaf.moonrise.patches.chunk_gen.buffer_alloc.ThreadLocalDensityBufferArena.acquire();
                    DensityBufferPool bufferPool = threadLocalAllocator == null ? randomState.acquireDensityBufferPool() : threadLocalAllocator;
                    // Paper end - optimise chunk generation - use thread local allocator
            """);
            source.replace("ChunkGenerator/doCreateNoiseBiomes(Blender, RandomState, ProtoChunk, PalettedContainerFactory)/call releaseDensityBufferPool", """
                        // Paper start - optimise chunk generation - use thread local allocator
                        if (!(bufferPool instanceof ca.spottedleaf.moonrise.patches.chunk_gen.buffer_alloc.ThreadLocalDensityBufferArena threadLocalDensityBufferArena)) {
                            randomState.releaseDensityBufferPool(bufferPool);
                        } else {
                            ca.spottedleaf.moonrise.patches.chunk_gen.buffer_alloc.ThreadLocalDensityBufferArena.release(threadLocalDensityBufferArena);
                        }
                        // Paper end - optimise chunk generation - use thread local allocator
            """);
            source.replace("ChunkGenerator/createBiomes(NoiseBiomeResolver, RandomState, ChunkAccess)/call forName", """
                    }, Runnable::run); // Paper - rewrite chunk system
            """);
        }
        source.replace("ChunkGenerator/findNearestMapStructure(ServerLevel, HolderSet<Structure>, BlockPos, int, boolean)/pos", """
                final ServerLevel level, HolderSet<Structure> wantedStructures, BlockPos pos, int maxSearchRadius, boolean createReference
        """);
        source.replace("ChunkGenerator/findNearestMapStructure(ServerLevel, HolderSet<Structure>, BlockPos, int, boolean)/call options", """
                if (!level.worldGenSettings.options().generateStructures()) { // CraftBukkit
        """);
        source.insert("before ChunkGenerator/findNearestMapStructure(ServerLevel, HolderSet<Structure>, BlockPos, int, boolean)/call getChunkSource", """
                // Paper start - StructuresLocateEvent
                final org.bukkit.World bukkitWorld = level.getWorld();
                final org.bukkit.Location origin = org.bukkit.craftbukkit.util.CraftLocation.toBukkit(pos, level);
                final List<org.bukkit.generator.structure.Structure> apiStructures = wantedStructures.stream().map(org.bukkit.craftbukkit.generator.structure.CraftStructure::minecraftHolderToBukkit).toList();
                if (!apiStructures.isEmpty()) {
                    final io.papermc.paper.event.world.StructuresLocateEvent event = new io.papermc.paper.event.world.StructuresLocateEvent(bukkitWorld, origin, apiStructures, maxSearchRadius, createReference);
                    if (!event.callEvent()) {
                        return null;
                    }
                    if (event.getResult() != null) {
                        return Pair.of(io.papermc.paper.util.MCUtil.toBlockPos(event.getResult().pos()), org.bukkit.craftbukkit.generator.structure.CraftStructure.bukkitToMinecraftHolder(event.getResult().structure()));
                    }
                    pos = org.bukkit.craftbukkit.util.CraftLocation.toBlockPos(event.getOrigin());
                    maxSearchRadius = event.getRadius();
                    createReference = event.shouldFindUnexplored();
                    wantedStructures = HolderSet.direct(org.bukkit.craftbukkit.generator.structure.CraftStructure::bukkitToMinecraftHolder, event.getStructures());
                }
                // Paper end
        """);
        source.insert("before ChunkGenerator/getNearestGeneratedStructure(Set<Holder<Structure>>, ServerLevel, StructureManager, BlockPos, boolean, ConcentricRingsStructurePlacement)/call x", """
                    if (!level.paperConfig().environment.locateStructuresOutsideWorldBorder && !level.getWorldBorder().isChunkInBounds(chunkPos.x(), chunkPos.z())) continue; // Paper - Bound treasure maps to world border
        """);
        source.replace("before ChunkGenerator/getNearestGeneratedStructure(Set<Holder<Structure>>, LevelReader, StructureManager, int, int, int, boolean, long, RandomSpreadStructurePlacement)/z", "after ChunkGenerator/getNearestGeneratedStructure(Set<Holder<Structure>>, LevelReader, StructureManager, int, int, int, boolean, long, RandomSpreadStructurePlacement)/use xEdge", """
                    // Paper start - Perf: iterate over border chunks instead of entire square chunk area
                    for (int z = -radius; z <= radius; z += xEdge ? 1 : radius * 2) {
                        // boolean zEdge = z == -radius || z == radius;
                        // if (xEdge || zEdge) {
                        if (true) {
                            // Paper end - Perf: iterate over border chunks instead of entire square chunk area
        """);
        source.replace("ChunkGenerator/getStructureGeneratingAt(Set<Holder<Structure>>, LevelReader, StructureManager, boolean, StructurePlacement, ChunkPos)/call x", """
                        ChunkAccess chunk = ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemLevelReader)level).moonrise$syncLoadNonFull(chunkTarget.x(), chunkTarget.z(), ChunkStatus.STRUCTURE_STARTS); // Paper - rewrite chunk system
        """);
        source.replace("ChunkGenerator/applyBiomeDecoration(WorldGenLevel, ChunkAccess, StructureManager)/level", """
            public void addVanillaDecorations(final WorldGenLevel level, final ChunkAccess chunk, final StructureManager structureManager) { // CraftBukkit - rename
        """);
        if (source.version().equals("26.3")) {
            source.replace("ChunkGenerator/applyBiomeDecoration(WorldGenLevel, ChunkAccess, StructureManager)/call getAll", """
                                // Paper start - optimise chunk generation
                                // We do not need to search the entire biome section, as the biome section is never
                                // modified after being created - meaning that the palette only contains entries
                                // that are present in the section (provided that the palette is NOT global).
                                final PalettedContainerRO<Holder<Biome>> biomes = section.getBiomes();
                                if (((PalettedContainer<Holder<Biome>>)biomes).data.palette() instanceof GlobalPalette<Holder<Biome>>) {
                                    biomes.getAll(possibleBiomes::add);
                                } else {
                                    biomes.forEachInPalette(possibleBiomes::add);
                                }
                                // Paper end - optimise chunk generation
            """);
        }
        source.replace("ChunkGenerator/applyBiomeDecoration(WorldGenLevel, ChunkAccess, StructureManager)/call setFeatureSeed [2/2]", """
                                    // Paper start - Configurable feature seeds; change populationSeed used in random
                                    long featurePopulationSeed = decorationSeed;
                                    final long configFeatureSeed = level.getMinecraftWorld().paperConfig().featureSeeds.features.getLong(feature.feature());
                                    if (configFeatureSeed != -1) {
                                        featurePopulationSeed = random.setDecorationSeed(configFeatureSeed, origin.getX(), origin.getZ()); // See WorldgenRandom.setDecorationSeed from above
                                    }
                                    random.setFeatureSeed(featurePopulationSeed, globalIndexOfFeature, stepIndex);
                                    // Paper end - Configurable feature seeds
        """);
        if (source.version().equals("26.3")) {
            source.insert("tail ChunkGenerator/applyBiomeDecoration(WorldGenLevel, ChunkAccess, StructureManager)", """
                    this.fixSnow(level, chunk); // Paper - fix MC-119599
                }

                // Paper start - fix MC-119599
                private static final int FEATURES_RADIUS = 1;

                private void fixSnow(final WorldGenLevel level, final ChunkAccess center) {
                    final ChunkPos centerPos = center.getPos();
                    if (SharedConstants.debugVoidTerrain(centerPos)) {
                        return;
                    }
                    if (!ca.spottedleaf.moonrise.common.PlatformHooks.get().configFixMC119599(level.getLevel())) {
                        return;
                    }

                    final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

                    final int cx = centerPos.x();
                    final int cz = centerPos.z();

                    // Biome lookups use the same zoom as Vanilla's level.getBiome, which reads noise biomes up to one chunk
                    // outside the chunk being processed, so up to 2 chunks from the center. The region only allows status
                    // checked access to its direct dependencies (TERRAIN within radius 1), so read the cached chunks directly:
                    // FEATURES requires TERRAIN at radius 1, which requires BIOMES at radius 1, so every chunk within
                    // radius 2 has completed BIOMES.
                    final BiomeManager biomeManager = new BiomeManager((final int quartX, final int quartY, final int quartZ) -> {
                        final int chunkX = QuartPos.toSection(quartX);
                        final int chunkZ = QuartPos.toSection(quartZ);
                        if (Math.max(Math.abs(chunkX - cx), Math.abs(chunkZ - cz)) > (FEATURES_RADIUS + 1)) {
                            throw new IllegalStateException("Biome lookup at chunk (" + chunkX + "," + chunkZ + ") is outside radius " + (FEATURES_RADIUS + 1) + " of (" + cx + "," + cz + ")");
                        }
                        return level.getChunk(chunkX, chunkZ).getNoiseBiome(quartX, quartY, quartZ);
                    }, BiomeManager.obfuscateSeed(level.getSeed()));
                    for (int dz = -FEATURES_RADIUS; dz <= FEATURES_RADIUS; ++dz) {
                        for (int dx = -FEATURES_RADIUS; dx <= FEATURES_RADIUS; ++dx) {
                            final int chunkX = dx + cx;
                            final int chunkZ = dz + cz;
                            final ChunkAccess chunk = level.getChunk(chunkX, chunkZ);

                            if (!(chunk instanceof ProtoChunk protoChunk) || (protoChunk instanceof ImposterProtoChunk || protoChunk.isUpgrading())
                                || ((dx != 0 || dz != 0) && protoChunk.getPersistedStatus().isBefore(ChunkStatus.FEATURES))) {
                                continue;
                            }

                            final int seaLevel = level.getSeaLevel();
                            final net.minecraft.world.level.block.state.BlockState defaultSnowBlock = net.minecraft.world.level.block.Blocks.SNOW.defaultBlockState();
                            for (int lz = 0; lz < 16; ++lz) {
                                for (int lx = 0; lx < 16; ++lx) {
                                    final int blockX = (chunkX << 4) | lx;
                                    final int blockZ = (chunkZ << 4) | lz;

                                    final int heightWithoutLeaves = protoChunk.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, blockX, blockZ) + 1;

                                    pos.set(blockX, heightWithoutLeaves, blockZ);

                                    final Biome biome = biomeManager.getBiome(pos).value();

                                    if (biome.getPrecipitationAt(pos, seaLevel) != Biome.Precipitation.SNOW) {
                                        continue;
                                    }

                                    final int heightWithLeaves = protoChunk.getHeight(Heightmap.Types.MOTION_BLOCKING, blockX, blockZ) + 1;

                                    boolean first = true;
                                    for (int y = heightWithoutLeaves; y <= heightWithLeaves; ++y) {
                                        pos.setY(y);

                                        final net.minecraft.world.level.block.state.BlockState current = protoChunk.getBlockState(pos);

                                        // note: light is not generated here (TERRAIN), so really it's 0...
                                        if (!current.isAir() || !defaultSnowBlock.canSurvive(level, pos)) {
                                            continue;
                                        }

                                        level.setBlock(pos, defaultSnowBlock, net.minecraft.world.level.block.Block.UPDATE_CLIENTS);

                                        if (first) {
                                            first = false;
                                            pos.setY(y - 1);
                                            final net.minecraft.world.level.block.state.BlockState below = protoChunk.getBlockState(pos);
                                            if (below.hasProperty(net.minecraft.world.level.block.SnowyBlock.SNOWY)) {
                                                level.setBlock(pos, below.setValue(net.minecraft.world.level.block.SnowyBlock.SNOWY, true), net.minecraft.world.level.block.Block.UPDATE_CLIENTS);
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
            """);
        } else {
            source.insert("tail ChunkGenerator/applyBiomeDecoration(WorldGenLevel, ChunkAccess, StructureManager)", """
                    this.fixSnow(level, chunk); // Paper - fix MC-119599
                }

                // Paper start - fix MC-119599
                private static final int FEATURES_RADIUS = 1;

                private void fixSnow(final WorldGenLevel level, final ChunkAccess center) {
                    final ChunkPos centerPos = center.getPos();
                    if (SharedConstants.debugVoidTerrain(centerPos)) {
                        return;
                    }
                    if (!ca.spottedleaf.moonrise.common.PlatformHooks.get().configFixMC119599(level.getLevel())) {
                        return;
                    }

                    final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

                    final int cx = centerPos.x();
                    final int cz = centerPos.z();

                    for (int dz = -FEATURES_RADIUS; dz <= FEATURES_RADIUS; ++dz) {
                        for (int dx = -FEATURES_RADIUS; dx <= FEATURES_RADIUS; ++dx) {
                            final int chunkX = dx + cx;
                            final int chunkZ = dz + cz;
                            final ChunkAccess chunk = level.getChunk(chunkX, chunkZ);

                            if (!(chunk instanceof ProtoChunk protoChunk) || (protoChunk instanceof ImposterProtoChunk || protoChunk.isUpgrading())
                                || ((dx != 0 || dz != 0) && protoChunk.getPersistedStatus().isBefore(ChunkStatus.FEATURES))) {
                                continue;
                            }

                            final int seaLevel = level.getSeaLevel();
                            final net.minecraft.world.level.block.state.BlockState defaultSnowBlock = net.minecraft.world.level.block.Blocks.SNOW.defaultBlockState();
                            for (int lz = 0; lz < 16; ++lz) {
                                for (int lx = 0; lx < 16; ++lx) {
                                    final int blockX = (chunkX << 4) | lx;
                                    final int blockZ = (chunkZ << 4) | lz;

                                    final int heightWithoutLeaves = protoChunk.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, blockX, blockZ) + 1;

                                    pos.set(blockX, heightWithoutLeaves, blockZ);

                                    final Biome biome = protoChunk.getBiome(blockX, heightWithoutLeaves, blockZ).value();

                                    if (biome.getPrecipitationAt(pos, seaLevel) != Biome.Precipitation.SNOW) {
                                        continue;
                                    }

                                    final int heightWithLeaves = protoChunk.getHeight(Heightmap.Types.MOTION_BLOCKING, blockX, blockZ) + 1;

                                    boolean first = true;
                                    for (int y = heightWithoutLeaves; y <= heightWithLeaves; ++y) {
                                        pos.setY(y);

                                        final net.minecraft.world.level.block.state.BlockState current = protoChunk.getBlockState(pos);

                                        // note: light is not generated here (TERRAIN), so really it's 0...
                                        if (!current.isAir() || !defaultSnowBlock.canSurvive(level, pos)) {
                                            continue;
                                        }

                                        level.setBlock(pos, defaultSnowBlock, net.minecraft.world.level.block.Block.UPDATE_CLIENTS);

                                        if (first) {
                                            first = false;
                                            pos.setY(y - 1);
                                            final net.minecraft.world.level.block.state.BlockState below = protoChunk.getBlockState(pos);
                                            if (below.hasProperty(net.minecraft.world.level.block.SnowyBlock.SNOWY)) {
                                                level.setBlock(pos, below.setValue(net.minecraft.world.level.block.SnowyBlock.SNOWY, true), net.minecraft.world.level.block.Block.UPDATE_CLIENTS);
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
            """);
        }
        source.insert("after ChunkGenerator/applyBiomeDecoration(WorldGenLevel, ChunkAccess, StructureManager)", """
            // Paper end - fix MC-119599

            // CraftBukkit start
            public void applyBiomeDecoration(final WorldGenLevel level, final ChunkAccess chunk, final StructureManager structureManager) {
                this.applyBiomeDecoration(level, chunk, structureManager, true);
            }

            public void applyBiomeDecoration(
                final WorldGenLevel level, final ChunkAccess chunk, final StructureManager structureManager, final boolean addVanillaDecorations
            ) {
                if (addVanillaDecorations) {
                    this.addVanillaDecorations(level, chunk, structureManager);
                }

                org.bukkit.World world = level.getMinecraftWorld().getWorld();
                // only call when a populator is present (prevents unnecessary entity conversion)
                if (!world.getPopulators().isEmpty()) {
                    org.bukkit.craftbukkit.generator.CraftLimitedRegion limitedRegion = new org.bukkit.craftbukkit.generator.CraftLimitedRegion(level, chunk.getPos());
                    int x = chunk.getPos().x();
                    int z = chunk.getPos().z();
                    for (org.bukkit.generator.BlockPopulator populator : world.getPopulators()) {
                        WorldgenRandom seededrandom = new WorldgenRandom(new net.minecraft.world.level.levelgen.LegacyRandomSource(level.getSeed()));
                        seededrandom.setDecorationSeed(level.getSeed(), x, z);
                        populator.populate(world, new org.bukkit.craftbukkit.util.RandomSourceWrapper.RandomWrapper(seededrandom), x, z, limitedRegion);
                    }
                    limitedRegion.saveEntities();
                    limitedRegion.breakLink();
                }
            }
            // CraftBukkit end
        """);
        if (source.version().equals("26.3")) {
            source.replace("ChunkGenerator/createStructures(RegistryAccess, ChunkGeneratorStructureState, StructureManager, ChunkAccess, StructureTemplateManager, ResourceKey<Level>)/call isStructureChunk", """
                                    if (featurePlacement.isStructureChunk(state, sourceChunkPos.x(), sourceChunkPos.z(), featurePlacement instanceof net.minecraft.world.level.chunk.ChunkGeneratorStructureState.KeyedRandomSpreadStructurePlacement keyed ? keyed.key : null)) { // Paper - Add missing structure set seed configs
            """);
            source.insert("before ChunkGenerator/tryGenerateStructure(StructureSet.StructureSelectionEntry, StructureManager, RegistryAccess, RandomState, StructureTemplateManager, long, ChunkAccess, ChunkPos, ResourceKey<Level>, Climate.Sampler)/call setStartForStructure", """
                        // CraftBukkit start
                        BoundingBox box = start.getBoundingBox();
                        org.bukkit.event.world.AsyncStructureSpawnEvent event = new org.bukkit.event.world.AsyncStructureSpawnEvent(structureManager.level.getMinecraftWorld().getWorld(), org.bukkit.craftbukkit.generator.structure.CraftStructure.minecraftToBukkit(structure), new org.bukkit.util.BoundingBox(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ()), sourceChunkPos.x(), sourceChunkPos.z());
                        org.bukkit.Bukkit.getPluginManager().callEvent(event);
                        if (event.isCancelled()) {
                            return true;
                        }
                        // CraftBukkit end
            """);
        } else {
            source.replace("ChunkGenerator/createStructures(HolderGetter.Provider, ChunkGeneratorStructureState, StructureManager, ChunkAccess, StructureTemplateManager, ResourceKey<Level>)/call x", """
                        return featurePlacement.isStructureChunk(state, sourceChunkPos.x(), sourceChunkPos.z(), featurePlacement instanceof net.minecraft.world.level.chunk.ChunkGeneratorStructureState.KeyedRandomSpreadStructurePlacement keyed ? keyed.key : null); // Paper - Add missing structure set seed configs
            """);
            source.replace("ChunkGenerator/createStructures(HolderGetter.Provider, ChunkGeneratorStructureState, StructureManager, ChunkAccess, StructureTemplateManager, ResourceKey<Level>)/call forName", """
                            Runnable::run // Paper - rewrite chunk system
            """);
            source.insert("before ChunkGenerator/createStructuresForSets(List<Holder<StructureSet>>, HolderGetter.Provider, ChunkGeneratorStructureState, StructureManager, ChunkAccess, StructureTemplateManager, ResourceKey<Level>)/call fetchReferences", """
                                // CraftBukkit start
                                BoundingBox box = start.getBoundingBox();
                                org.bukkit.event.world.AsyncStructureSpawnEvent event = new org.bukkit.event.world.AsyncStructureSpawnEvent(structureManager.level.getMinecraftWorld().getWorld(), org.bukkit.craftbukkit.generator.structure.CraftStructure.minecraftToBukkit(start.getStructure()), new org.bukkit.util.BoundingBox(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ()), centerChunk.getPos().x(), centerChunk.getPos().z());
                                org.bukkit.Bukkit.getPluginManager().callEvent(event);
                                if (event.isCancelled()) {
                                    return;
                                }
                                // CraftBukkit end
            """);
        }
    }
}
