package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.structure;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StructureCheck implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("StructureCheck/dimension", """
            private final ResourceKey<net.minecraft.world.level.dimension.LevelStem> dimension; // Paper - fix missing CB diff
        """);
        source.replace("after StructureCheck/fixerUpper", "after StructureCheck/featureChecks", """
            // Paper start - rewrite chunk system - synchronise this class
            // additionally, make sure to purge entries from the maps so it does not leak memory
            private static final int CHUNK_TOTAL_LIMIT = 50 * (2 * 100 + 1) * (2 * 100 + 1); // cache 50 structure lookups
            private static final int PER_FEATURE_CHECK_LIMIT = 50 * (2 * 100 + 1) * (2 * 100 + 1); // cache 50 structure lookups

            private final SynchronisedLong2ObjectMap<Object2IntMap<Structure>> loadedChunksSafe = new SynchronisedLong2ObjectMap<>(CHUNK_TOTAL_LIMIT);
            private final java.util.concurrent.ConcurrentHashMap<Structure, SynchronisedLong2BooleanMap> featureChecksSafe = new java.util.concurrent.ConcurrentHashMap<>();

            private static final class SynchronisedLong2ObjectMap<V> {
                private final it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap<V> map = new it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap<>();
                private final int limit;

                public SynchronisedLong2ObjectMap(final int limit) {
                    this.limit = limit;
                }

                // must hold lock on map
                private void purgeEntries() {
                    while (this.map.size() > this.limit) {
                        this.map.removeLast();
                    }
                }

                public V get(final long key) {
                    synchronized (this.map) {
                        return this.map.getAndMoveToFirst(key);
                    }
                }

                public V put(final long key, final V value) {
                    synchronized (this.map) {
                        final V ret = this.map.putAndMoveToFirst(key, value);
                        this.purgeEntries();
                        return ret;
                    }
                }

                public V compute(final long key, final java.util.function.BiFunction<? super Long, ? super V, ? extends V> remappingFunction) {
                    synchronized (this.map) {
                        // first, compute the value - if one is added, it will be at the last entry
                        this.map.compute(key, remappingFunction);
                        // move the entry to first, just in case it was added at last
                        final V ret = this.map.getAndMoveToFirst(key);
                        // now purge the last entries
                        this.purgeEntries();

                        return ret;
                    }
                }
            }

            private static final class SynchronisedLong2BooleanMap {
                private final it.unimi.dsi.fastutil.longs.Long2BooleanLinkedOpenHashMap map = new it.unimi.dsi.fastutil.longs.Long2BooleanLinkedOpenHashMap();
                private final int limit;

                public SynchronisedLong2BooleanMap(final int limit) {
                    this.limit = limit;
                }

                // must hold lock on map
                private void purgeEntries() {
                    while (this.map.size() > this.limit) {
                        this.map.removeLastBoolean();
                    }
                }

                public boolean remove(final long key) {
                    synchronized (this.map) {
                        return this.map.remove(key);
                    }
                }

                // note:
                public boolean getOrCompute(final long key, final it.unimi.dsi.fastutil.longs.Long2BooleanFunction ifAbsent) {
                    synchronized (this.map) {
                        if (this.map.containsKey(key)) {
                            return this.map.getAndMoveToFirst(key);
                        }
                    }

                    final boolean put = ifAbsent.get(key);

                    synchronized (this.map) {
                        if (this.map.containsKey(key)) {
                            return this.map.getAndMoveToFirst(key);
                        }
                        this.map.putAndMoveToFirst(key, put);

                        this.purgeEntries();

                        return put;
                    }
                }
            }
            // Paper end - rewrite chunk system - synchronise this class
        """);
        source.replace("StructureCheck/<init>(ChunkScanAccess, RegistryAccess, StructureTemplateManager, ResourceKey<Level>, ChunkGenerator, RandomState, LevelHeightAccessor, BiomeSource, long, DataFixer)/worldKey", """
                ResourceKey<net.minecraft.world.level.dimension.LevelStem> worldKey, // Paper - fix missing CB diff
        """);
        //? if >= 1.20.6 {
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
        source.replace("after StructureCheck/checkStart(ChunkPos, Structure, StructurePlacement, boolean)/l", "after StructureCheck/checkStart(ChunkPos, Structure, StructurePlacement, boolean)/call get",
        //?} else {
        /*source.replace("after StructureCheck/checkStart(ChunkPos, Structure, boolean)/l", "after StructureCheck/checkStart(ChunkPos, Structure, boolean)/call get",
        *///?}
            """
                Object2IntMap<Structure> object2IntMap = this.loadedChunksSafe.get(l); // Paper - rewrite chunk system - synchronise this class
        """);
        //? if >= 1.20.6 {
        source.replace("StructureCheck/checkStart(ChunkPos, Structure, StructurePlacement, boolean)/call applyAdditionalChunkRestrictions", """
                    } else if (!placement.applyAdditionalChunkRestrictions(pos.x, pos.z, this.seed, this.getSaltOverride(type))) { // Paper - add missing structure seed configs
        """);
        source.replace("StructureCheck/checkStart(ChunkPos, Structure, StructurePlacement, boolean)/bl",
        //?} else {
        /*source.replace("StructureCheck/checkStart(ChunkPos, Structure, boolean)/bl",
        *///?}
            """
                        boolean bl = this.featureChecksSafe // Paper - rewrite chunk system - synchronise this class
                            .computeIfAbsent(type, structure2 -> new SynchronisedLong2BooleanMap(PER_FEATURE_CHECK_LIMIT)) // Paper - rewrite chunk system - synchronise this class
                            .getOrCompute(l, chunkPos -> this.canCreateStructure(pos, type)); // Paper - rewrite chunk system - synchronise this class
        """);
        source.replace("before StructureCheck/tryLoadFromStorage(ChunkPos, Structure, boolean, long)/assignment", "before StructureCheck/tryLoadFromStorage(ChunkPos, Structure, boolean, long)/var12", """
                            compoundTag2 = ca.spottedleaf.dataconverter.minecraft.MCDataConverter.convertTag(ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry.CHUNK, compoundTag, i, net.minecraft.SharedConstants.getCurrentVersion().getDataVersion().getVersion()); // Paper - replace chunk converter
        """);
        source.replace("head StructureCheck/storeFullResults(long, Object2IntMap<Structure>)", "tail StructureCheck/storeFullResults(long, Object2IntMap<Structure>)", """
                // Paper start - rewrite chunk system - synchronise this class
                this.loadedChunksSafe.put(pos, deduplicateEmptyMap(referencesByStructure));
                // once we insert into loadedChunks, we don't really need to be very careful about removing everything
                // from this map, as everything that checks this map uses loadedChunks first
                // so, one way or another it's a race condition that doesn't matter
                for (SynchronisedLong2BooleanMap value : this.featureChecksSafe.values()) {
                    value.remove(pos);
                }
                // Paper end - rewrite chunk system - synchronise this class
        """);
        source.replace("head StructureCheck/incrementReference(ChunkPos, Structure)", "before StructureCheck/incrementReference(ChunkPos, Structure)/assignment", """
                this.loadedChunksSafe.compute(pos.toLong(), (posx, referencesByStructure) -> { // Paper start - rewrite chunk system - synchronise this class
                    // make this COW so that we do not mutate state that may be currently in use
                    if (referencesByStructure == null) {
        """);
        source.insert("after StructureCheck/incrementReference(ChunkPos, Structure)/assignment", """
                    } else {
                        referencesByStructure = referencesByStructure instanceof Object2IntOpenHashMap<Structure> fastClone ? fastClone.clone() : new Object2IntOpenHashMap<>(referencesByStructure);
        """);
        source.insert("after StructureCheck/incrementReference(ChunkPos, Structure)/if", """
                    // Paper end - rewrite chunk system - synchronise this class
        """);
    }
}
