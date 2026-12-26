package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.structure;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StructureCheck implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("StructureCheck/climateSampler", """
            private final ThreadLocal<Climate.Sampler> moonrise$climateSampler; // Paper - rewrite chunk system - reuse sampling caches per thread
        """);
        source.replace("before StructureCheck/loadedChunks", "after StructureCheck/new LongOpenHashSet", """
            // Paper start - rewrite chunk system
            // make sure to purge entries from the maps to prevent memory leaks
            private static final int CHUNK_TOTAL_LIMIT = 50 * (2 * 100 + 1) * (2 * 100 + 1); // cache 50 structure lookups
            private static final int PER_FEATURE_CHECK_LIMIT = 50 * (2 * 100 + 1) * (2 * 100 + 1); // cache 50 structure lookups
            private final ca.spottedleaf.moonrise.common.map.SynchronisedLong2ObjectMap<it.unimi.dsi.fastutil.objects.Object2IntMap<Structure>> loadedChunksSafe = new ca.spottedleaf.moonrise.common.map.SynchronisedLong2ObjectMap<>(CHUNK_TOTAL_LIMIT);
            private final java.util.concurrent.ConcurrentHashMap<Structure, ca.spottedleaf.moonrise.common.map.SynchronisedLong2BooleanMap> featureChecksSafe = new java.util.concurrent.ConcurrentHashMap<>();
            // Paper end - rewrite chunk system
            private final LongSet chunksWithoutStartsInStorage = it.unimi.dsi.fastutil.longs.LongSets.synchronize(new LongOpenHashSet()); // Paper - rewrite chunk system - synchronised
            // Paper start - also store level stem
            private final ResourceKey<net.minecraft.world.level.dimension.LevelStem> levelStem;
        """);
        if (source.version().equals("26.3")) {
            source.insert("before StructureCheck/<init>(ChunkScanAccess, RegistryAccess, StructureTemplateManager, ResourceKey<Level>, ChunkGenerator, RandomState, LevelHeightAccessor, BiomeSource, long, DataFixer)/storageAccess", """
                    final ResourceKey<net.minecraft.world.level.dimension.LevelStem> levelStem,
                // Paper end - also store level stem
            """);
            source.replace("StructureCheck/<init>(ChunkScanAccess, RegistryAccess, StructureTemplateManager, ResourceKey<Level>, ChunkGenerator, RandomState, LevelHeightAccessor, BiomeSource, long, DataFixer)/call build", """
                    this.moonrise$climateSampler = ThreadLocal.withInitial(() -> randomState.createClimateSampler(SamplerContext.builder().enableCaches().build())); // Paper - rewrite chunk system - reuse sampling caches per thread
            """);
            source.insert("after StructureCheck/<init>(ChunkScanAccess, RegistryAccess, StructureTemplateManager, ResourceKey<Level>, ChunkGenerator, RandomState, LevelHeightAccessor, BiomeSource, long, DataFixer)/use fixerUpper", """
                    this.levelStem = levelStem; // Paper - also store level stem
            """);
            source.insert("before StructureCheck/checkStart(ChunkPos, Structure, StructurePlacement, boolean)", """
                // Paper start - add missing structure salt configs
                @Nullable
                private Integer getSaltOverride(Structure type) {
                    if (this.heightAccessor instanceof net.minecraft.server.level.ServerLevel serverLevel) {
                        if (type instanceof net.minecraft.world.level.levelgen.structure.structures.MineshaftStructure) {
                            return serverLevel.spigotConfig.mineshaftSeed;
                        } else if (type instanceof net.minecraft.world.level.levelgen.structure.structures.BuriedTreasureStructure) {
                            return serverLevel.spigotConfig.buriedTreasureSeed;
                        }
                    }
                    return null;
                }
                // Paper end - add missing structure seed configs

            """);
        } else {
            source.insert("before StructureCheck/<init>(ChunkScanAccess, HolderGetter.Provider, StructureTemplateManager, ResourceKey<Level>, ChunkGenerator, RandomState, LevelHeightAccessor, BiomeSource, long, DataFixer)/storageAccess", """
                    final ResourceKey<net.minecraft.world.level.dimension.LevelStem> levelStem,
                // Paper end - also store level stem
            """);
            source.replace("StructureCheck/<init>(ChunkScanAccess, HolderGetter.Provider, StructureTemplateManager, ResourceKey<Level>, ChunkGenerator, RandomState, LevelHeightAccessor, BiomeSource, long, DataFixer)/call build", """
                    this.moonrise$climateSampler = ThreadLocal.withInitial(() -> randomState.createClimateSampler(SamplerContext.builder().enableCaches().build())); // Paper - rewrite chunk system - reuse sampling caches per thread
            """);
            source.insert("after StructureCheck/<init>(ChunkScanAccess, HolderGetter.Provider, StructureTemplateManager, ResourceKey<Level>, ChunkGenerator, RandomState, LevelHeightAccessor, BiomeSource, long, DataFixer)/access seed", """
                    this.levelStem = levelStem; // Paper - also store level stem
            """);
            source.insert("before StructureCheck/checkStart(ChunkPos, Structure, StructurePlacement, boolean)", """
                // Paper start - add missing structure salt configs
                @Nullable
                private Integer getSaltOverride(Structure type) {
                    if (this.heightAccessor instanceof net.minecraft.server.level.ServerLevel serverLevel) {
                        if (type instanceof net.minecraft.world.level.levelgen.structure.structures.MineshaftStructure) {
                            return serverLevel.paperConfig().structureSeeds.intSeed(net.minecraft.world.level.levelgen.structure.BuiltinStructureSets.MINESHAFTS); // Paper - Configurable structure set seeds
                        } else if (type instanceof net.minecraft.world.level.levelgen.structure.structures.BuriedTreasureStructure) {
                            return serverLevel.paperConfig().structureSeeds.intSeed(net.minecraft.world.level.levelgen.structure.BuiltinStructureSets.BURIED_TREASURES); // Paper - Configurable structure set seeds
                        }
                    }
                    return null;
                }
                // Paper end - add missing structure seed configs

            """);
        }
        source.replace("StructureCheck/checkStart(ChunkPos, Structure, StructurePlacement, boolean)/call get", """
                Object2IntMap<Structure> cachedResult = this.loadedChunksSafe.get(posKey); // Paper - rewrite chunk system
        """);
        source.replace("StructureCheck/checkStart(ChunkPos, Structure, StructurePlacement, boolean)/call x", """
                if (!placement.applyAdditionalChunkRestrictions(pos.x(), pos.z(), this.seed, this.getSaltOverride(structure))) { // Paper - add missing structure seed configs
        """);
        source.replace("StructureCheck/checkStart(ChunkPos, Structure, StructurePlacement, boolean)/isFeatureChunk", """
                // Paper start - rewrite chunk system
                boolean isFeatureChunk = this.featureChecksSafe
                    .computeIfAbsent(structure, k -> new ca.spottedleaf.moonrise.common.map.SynchronisedLong2BooleanMap(PER_FEATURE_CHECK_LIMIT))
                    .getOrCompute(posKey, k -> this.canCreateStructure(pos, structure));
                // Paper end - rewrite chunk system
        """);
        source.replace("StructureCheck/canCreateStructure(ChunkPos, Structure)/access climateSampler", """
                            this.moonrise$climateSampler.get(), // Paper - rewrite chunk system - reuse sampling caches per thread
        """);
        if (source.version().equals("26.3")) {
            source.replace("StructureCheck/tryLoadFromStorage(ChunkPos, Structure, boolean)/call getTypeNameForDataFixer", """
                            chunkTag, ChunkMap.getChunkDataFixContextTag(this.dimension, this.chunkGenerator.getTypeNameForDataFixer(), this.levelStem) // Paper - pass level stem
            """);
            source.replace("StructureCheck/tryLoadFromStorage(ChunkPos, Structure, boolean)/call updateToCurrentVersion", """
                            fixedChunkTag = ca.spottedleaf.dataconverter.minecraft.MCDataConverter.convertTag(ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry.CHUNK, DataFixTypes.CHUNK, chunkTag, version, ca.spottedleaf.dataconverter.minecraft.util.Version.getCurrentVersion()); // Paper - replace chunk converter
            """);
        } else {
            source.replace("StructureCheck/tryLoadFromStorage(ChunkPos, Structure, boolean)/call join", """
                        structureData = this.storageScanner.scanStructures(pos).join(); // TODO - snapshot - this was rewritten so need handle the logic for steam levelStem here or when storageScanner its crated
            """);
        }
        source.replace("before StructureCheck/storeFullResults(long, Object2IntMap<Structure>)/call put", "after StructureCheck/storeFullResults(long, Object2IntMap<Structure>)/call values", """
                // Paper start - rewrite chunk system
                this.loadedChunksSafe.put(posKey, deduplicateEmptyMap(starts));
                // once we insert into loadedChunks, we don't really need to be very careful about removing everything
                // from this map, as everything that checks this map uses loadedChunks first
                // so, one way or another it's a race condition that doesn't matter
                for (ca.spottedleaf.moonrise.common.map.SynchronisedLong2BooleanMap value : this.featureChecksSafe.values()) {
                    value.remove(posKey);
                }
                // Paper end - rewrite chunk system
        """);
        source.replace("before StructureCheck/incrementReference(ChunkPos, Structure)/call compute", "after StructureCheck/incrementReference(ChunkPos, Structure)/call isEmpty", """
                this.loadedChunksSafe.compute(chunkPos.pack(), (key, counts) -> { // Paper start - rewrite chunk system
                    if (counts == null) {
        """);
        source.insert("after StructureCheck/incrementReference(ChunkPos, Structure)/parameterized_type", """
                    } else {
                        counts = counts instanceof Object2IntOpenHashMap<Structure> fastClone ? fastClone.clone() : new Object2IntOpenHashMap<>(counts);
        """);
        source.insert("after StructureCheck/incrementReference(ChunkPos, Structure)/if", "            // Paper end - rewrite chunk system\n");
    }
}
