package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.structure;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StructureCheck implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("StructureCheck/dimension", """
            private final ResourceKey<net.minecraft.world.level.dimension.LevelStem> dimension; // Paper - fix missing CB diff
        """);
        source.replace("before StructureCheck/loadedChunks", "after StructureCheck/use Map", """
            // Paper start - rewrite chunk system
            // make sure to purge entries from the maps to prevent memory leaks
            private static final int CHUNK_TOTAL_LIMIT = 50 * (2 * 100 + 1) * (2 * 100 + 1); // cache 50 structure lookups
            private static final int PER_FEATURE_CHECK_LIMIT = 50 * (2 * 100 + 1) * (2 * 100 + 1); // cache 50 structure lookups
            private final ca.spottedleaf.moonrise.common.map.SynchronisedLong2ObjectMap<it.unimi.dsi.fastutil.objects.Object2IntMap<Structure>> loadedChunksSafe = new ca.spottedleaf.moonrise.common.map.SynchronisedLong2ObjectMap<>(CHUNK_TOTAL_LIMIT);
            private final java.util.concurrent.ConcurrentHashMap<Structure, ca.spottedleaf.moonrise.common.map.SynchronisedLong2BooleanMap> featureChecksSafe = new java.util.concurrent.ConcurrentHashMap<>();
            // Paper end - rewrite chunk system
        """);
        source.replace("StructureCheck/<init>(ChunkScanAccess, RegistryAccess, StructureTemplateManager, ResourceKey<Level>, ChunkGenerator, RandomState, LevelHeightAccessor, BiomeSource, long, DataFixer)/dimension", """
                ResourceKey<net.minecraft.world.level.dimension.LevelStem> dimension, // Paper - fix missing CB diff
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
        source.replace("StructureCheck/checkStart(ChunkPos, Structure, StructurePlacement, boolean)/map", """
                Object2IntMap<Structure> map = this.loadedChunksSafe.get(packedChunkPos); // Paper - rewrite chunk system
        """);
        source.replace("StructureCheck/checkStart(ChunkPos, Structure, StructurePlacement, boolean)/access x", """
                    } else if (!placement.applyAdditionalChunkRestrictions(chunkPos.x, chunkPos.z, this.seed, this.getSaltOverride(structure))) { // Paper - add missing structure seed configs
        """);
        source.replace("before StructureCheck/checkStart(ChunkPos, Structure, StructurePlacement, boolean)/flag", "after StructureCheck/checkStart(ChunkPos, Structure, StructurePlacement, boolean)/l", """
                        // Paper start - rewrite chunk system
                        boolean flag = this.featureChecksSafe
                            .computeIfAbsent(structure, structure1 -> new ca.spottedleaf.moonrise.common.map.SynchronisedLong2BooleanMap(PER_FEATURE_CHECK_LIMIT))
                            .getOrCompute(packedChunkPos, l -> this.canCreateStructure(chunkPos, structure));
                        // Paper end - rewrite chunk system
        """);
        source.replace("StructureCheck/tryLoadFromStorage(ChunkPos, Structure, boolean, long)/assignment", """
                            compoundTag1 = ca.spottedleaf.dataconverter.minecraft.MCDataConverter.convertTag(ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry.CHUNK, compoundTag, version, net.minecraft.SharedConstants.getCurrentVersion().getDataVersion().getVersion()); // Paper - replace chunk converter
        """);
        source.replace("head StructureCheck/storeFullResults(long, Object2IntMap<Structure>)", "tail StructureCheck/storeFullResults(long, Object2IntMap<Structure>)", """
                // Paper start - rewrite chunk system
                this.loadedChunksSafe.put(chunkPos, deduplicateEmptyMap(structureChunks));
                // once we insert into loadedChunks, we don't really need to be very careful about removing everything
                // from this map, as everything that checks this map uses loadedChunks first
                // so, one way or another it's a race condition that doesn't matter
                for (ca.spottedleaf.moonrise.common.map.SynchronisedLong2BooleanMap value : this.featureChecksSafe.values()) {
                    value.remove(chunkPos);
                }
                // Paper end - rewrite chunk system
        """);
        source.replace("head StructureCheck/incrementReference(ChunkPos, Structure)", "after StructureCheck/incrementReference(ChunkPos, Structure)/call isEmpty", """
                this.loadedChunksSafe.compute(pos.toLong(), (_long, map) -> { // Paper start - rewrite chunk system
                    if (map == null) {
        """);
        source.insert("after StructureCheck/incrementReference(ChunkPos, Structure)/assignment", """
                    } else {
                        map = map instanceof Object2IntOpenHashMap<Structure> fastClone ? fastClone.clone() : new Object2IntOpenHashMap<>(map);
        """);
        source.insert("after StructureCheck/incrementReference(ChunkPos, Structure)/if", """
                    // Paper end - rewrite chunk system
        """);
    }
}
