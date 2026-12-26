package io.papermc.paper.transforms.net.minecraft.world.entity.ai.village.poi;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PoiManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("PoiManager/parameterized_type", """
        public class PoiManager extends SectionStorage<PoiSection, PoiSection.Packed> implements ca.spottedleaf.moonrise.patches.chunk_system.level.poi.ChunkSystemPoiManager { // Paper - rewrite chunk system
        """);
        if (source.version().equals("26.3")) {
            source.insert("before PoiManager/<init>(RegionStorageInfo, Path, DataFixer, boolean, RegistryAccess, ChunkIOErrorReporter, LevelHeightAccessor)", """
                // Paper start - rewrite chunk system
                private final net.minecraft.server.level.ServerLevel world;

                // the vanilla tracker needs to be replaced because it does not support level removes, and we need level removes
                // to support poi unloading
                private final ca.spottedleaf.moonrise.common.misc.Delayed26WayDistancePropagator3D villageDistanceTracker = new ca.spottedleaf.moonrise.common.misc.Delayed26WayDistancePropagator3D();

                private static final int POI_DATA_SOURCE = 7;

                private static int convertBetweenLevels(final int level) {
                    return POI_DATA_SOURCE - level;
                }

                private void updateDistanceTracking(long section) {
                    if (this.isVillageCenter(section)) {
                        this.villageDistanceTracker.setSource(section, POI_DATA_SOURCE);
                    } else {
                        this.villageDistanceTracker.removeSource(section);
                    }
                }

                @Override
                public Optional<PoiSection> get(final long pos) {
                    final int chunkX = ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkSectionX(pos);
                    final int chunkY = ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkSectionY(pos);
                    final int chunkZ = ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkSectionZ(pos);

                    ca.spottedleaf.moonrise.common.util.TickThread.ensureTickThread(this.world, chunkX, chunkZ, "Accessing poi chunk off-main");

                    final ca.spottedleaf.moonrise.patches.chunk_system.level.poi.PoiChunk ret = ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.world).moonrise$getChunkTaskScheduler().chunkHolderManager.getPoiChunkIfLoaded(chunkX, chunkZ, true);

                    return ret == null ? Optional.empty() : ret.getSectionForVanilla(chunkY);
                }

                @Override
                public Optional<PoiSection> getOrLoad(final long pos) {
                    final int chunkX = ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkSectionX(pos);
                    final int chunkY = ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkSectionY(pos);
                    final int chunkZ = ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkSectionZ(pos);

                    ca.spottedleaf.moonrise.common.util.TickThread.ensureTickThread(this.world, chunkX, chunkZ, "Accessing poi chunk off-main");

                    final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkHolderManager manager = ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.world).moonrise$getChunkTaskScheduler().chunkHolderManager;

                    if (chunkY >= ca.spottedleaf.moonrise.common.util.WorldUtil.getMinSection(this.world) && chunkY <= ca.spottedleaf.moonrise.common.util.WorldUtil.getMaxSection(this.world)) {
                        final ca.spottedleaf.moonrise.patches.chunk_system.level.poi.PoiChunk ret = manager.getPoiChunkIfLoaded(chunkX, chunkZ, true);
                        if (ret != null) {
                            return ret.getSectionForVanilla(chunkY);
                        } else {
                            return manager.loadPoiChunk(chunkX, chunkZ).getSectionForVanilla(chunkY);
                        }
                    }
                    // retain vanilla behavior: do not load section if out of bounds!
                    return Optional.empty();
                }

                @Override
                protected PoiSection getOrCreate(final long pos) {
                    final int chunkX = ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkSectionX(pos);
                    final int chunkY = ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkSectionY(pos);
                    final int chunkZ = ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkSectionZ(pos);

                    ca.spottedleaf.moonrise.common.util.TickThread.ensureTickThread(this.world, chunkX, chunkZ, "Accessing poi chunk off-main");

                    final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkHolderManager manager = ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.world).moonrise$getChunkTaskScheduler().chunkHolderManager;

                    final ca.spottedleaf.moonrise.patches.chunk_system.level.poi.PoiChunk ret = manager.getPoiChunkIfLoaded(chunkX, chunkZ, true);
                    if (ret != null) {
                        return ret.getOrCreateSection(chunkY);
                    } else {
                        return manager.loadPoiChunk(chunkX, chunkZ).getOrCreateSection(chunkY);
                    }
                }

                @Override
                public final net.minecraft.server.level.ServerLevel moonrise$getWorld() {
                    return this.world;
                }

                @Override
                public final void moonrise$onUnload(final long coordinate) { // Paper - rewrite chunk system
                    final int chunkX = ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkX(coordinate);
                    final int chunkZ = ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkZ(coordinate);

                    final int minY = ca.spottedleaf.moonrise.common.util.WorldUtil.getMinSection(this.world);
                    final int maxY = ca.spottedleaf.moonrise.common.util.WorldUtil.getMaxSection(this.world);

                    ca.spottedleaf.moonrise.common.util.TickThread.ensureTickThread(this.world, chunkX, chunkZ, "Unloading poi chunk off-main");
                    for (int sectionY = minY; sectionY <= maxY; ++sectionY) {
                        final long sectionPos = SectionPos.asLong(chunkX, sectionY, chunkZ);
                        this.updateDistanceTracking(sectionPos);
                    }
                }

                @Override
                public final void moonrise$loadInPoiChunk(final ca.spottedleaf.moonrise.patches.chunk_system.level.poi.PoiChunk poiChunk) {
                    final int chunkX = poiChunk.chunkX;
                    final int chunkZ = poiChunk.chunkZ;

                    final int minY = ca.spottedleaf.moonrise.common.util.WorldUtil.getMinSection(this.world);
                    final int maxY = ca.spottedleaf.moonrise.common.util.WorldUtil.getMaxSection(this.world);

                    ca.spottedleaf.moonrise.common.util.TickThread.ensureTickThread(this.world, chunkX, chunkZ, "Loading poi chunk off-main");
                    for (int sectionY = minY; sectionY <= maxY; ++sectionY) {
                        final PoiSection section = poiChunk.getSection(sectionY);
                        if (section != null && !((ca.spottedleaf.moonrise.patches.chunk_system.level.poi.ChunkSystemPoiSection)section).moonrise$isEmpty()) {
                            this.onSectionLoad(SectionPos.asLong(chunkX, sectionY, chunkZ));
                        }
                    }
                }

                @Override
                public final void moonrise$checkConsistency(final net.minecraft.world.level.chunk.ChunkAccess chunk) {
                    final int chunkX = chunk.getPos().x();
                    final int chunkZ = chunk.getPos().z();

                    final int minY = ca.spottedleaf.moonrise.common.util.WorldUtil.getMinSection(chunk);
                    final int maxY = ca.spottedleaf.moonrise.common.util.WorldUtil.getMaxSection(chunk);
                    final LevelChunkSection[] sections = chunk.getSections();
                    for (int section = minY; section <= maxY; ++section) {
                        this.checkConsistencyWithBlocks(SectionPos.of(chunkX, section, chunkZ), sections[section - minY]);
                    }
                }
                // Paper end - rewrite chunk system

            """);
            source.insert("after PoiManager/<init>(RegionStorageInfo, Path, DataFixer, boolean, RegistryAccess, ChunkIOErrorReporter, LevelHeightAccessor)/new PoiManager.DistanceTracker", """
                    this.world = (net.minecraft.server.level.ServerLevel)levelHeightAccessor; // Paper - rewrite chunk system
            """);
        } else {
            source.insert("before PoiManager/<init>(RegionStorageInfo, Path, DataFixer, boolean, HolderGetter.Provider, ServerLevel)", """
                // Paper start - rewrite chunk system
                private final net.minecraft.server.level.ServerLevel world;

                // the vanilla tracker needs to be replaced because it does not support level removes, and we need level removes
                // to support poi unloading
                private final ca.spottedleaf.moonrise.common.misc.Delayed26WayDistancePropagator3D villageDistanceTracker = new ca.spottedleaf.moonrise.common.misc.Delayed26WayDistancePropagator3D();

                private static final int POI_DATA_SOURCE = 7;

                private static int convertBetweenLevels(final int level) {
                    return POI_DATA_SOURCE - level;
                }

                private void updateDistanceTracking(long section) {
                    if (this.isVillageCenter(section)) {
                        this.villageDistanceTracker.setSource(section, POI_DATA_SOURCE);
                    } else {
                        this.villageDistanceTracker.removeSource(section);
                    }
                }

                @Override
                public Optional<PoiSection> get(final long pos) {
                    final int chunkX = ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkSectionX(pos);
                    final int chunkY = ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkSectionY(pos);
                    final int chunkZ = ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkSectionZ(pos);

                    ca.spottedleaf.moonrise.common.util.TickThread.ensureTickThread(this.world, chunkX, chunkZ, "Accessing poi chunk off-main");

                    final ca.spottedleaf.moonrise.patches.chunk_system.level.poi.PoiChunk ret = ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.world).moonrise$getChunkTaskScheduler().chunkHolderManager.getPoiChunkIfLoaded(chunkX, chunkZ, true);

                    return ret == null ? Optional.empty() : ret.getSectionForVanilla(chunkY);
                }

                @Override
                public Optional<PoiSection> getOrLoad(final long pos) {
                    final int chunkX = ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkSectionX(pos);
                    final int chunkY = ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkSectionY(pos);
                    final int chunkZ = ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkSectionZ(pos);

                    ca.spottedleaf.moonrise.common.util.TickThread.ensureTickThread(this.world, chunkX, chunkZ, "Accessing poi chunk off-main");

                    final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkHolderManager manager = ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.world).moonrise$getChunkTaskScheduler().chunkHolderManager;

                    if (chunkY >= ca.spottedleaf.moonrise.common.util.WorldUtil.getMinSection(this.world) && chunkY <= ca.spottedleaf.moonrise.common.util.WorldUtil.getMaxSection(this.world)) {
                        final ca.spottedleaf.moonrise.patches.chunk_system.level.poi.PoiChunk ret = manager.getPoiChunkIfLoaded(chunkX, chunkZ, true);
                        if (ret != null) {
                            return ret.getSectionForVanilla(chunkY);
                        } else {
                            return manager.loadPoiChunk(chunkX, chunkZ).getSectionForVanilla(chunkY);
                        }
                    }
                    // retain vanilla behavior: do not load section if out of bounds!
                    return Optional.empty();
                }

                @Override
                protected PoiSection getOrCreate(final long pos) {
                    final int chunkX = ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkSectionX(pos);
                    final int chunkY = ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkSectionY(pos);
                    final int chunkZ = ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkSectionZ(pos);

                    ca.spottedleaf.moonrise.common.util.TickThread.ensureTickThread(this.world, chunkX, chunkZ, "Accessing poi chunk off-main");

                    final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkHolderManager manager = ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.world).moonrise$getChunkTaskScheduler().chunkHolderManager;

                    final ca.spottedleaf.moonrise.patches.chunk_system.level.poi.PoiChunk ret = manager.getPoiChunkIfLoaded(chunkX, chunkZ, true);
                    if (ret != null) {
                        return ret.getOrCreateSection(chunkY);
                    } else {
                        return manager.loadPoiChunk(chunkX, chunkZ).getOrCreateSection(chunkY);
                    }
                }

                @Override
                public final net.minecraft.server.level.ServerLevel moonrise$getWorld() {
                    return this.world;
                }

                @Override
                public final void moonrise$onUnload(final long coordinate) { // Paper - rewrite chunk system
                    final int chunkX = ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkX(coordinate);
                    final int chunkZ = ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkZ(coordinate);

                    final int minY = ca.spottedleaf.moonrise.common.util.WorldUtil.getMinSection(this.world);
                    final int maxY = ca.spottedleaf.moonrise.common.util.WorldUtil.getMaxSection(this.world);

                    ca.spottedleaf.moonrise.common.util.TickThread.ensureTickThread(this.world, chunkX, chunkZ, "Unloading poi chunk off-main");
                    for (int sectionY = minY; sectionY <= maxY; ++sectionY) {
                        final long sectionPos = SectionPos.asLong(chunkX, sectionY, chunkZ);
                        this.updateDistanceTracking(sectionPos);
                    }
                }

                @Override
                public final void moonrise$loadInPoiChunk(final ca.spottedleaf.moonrise.patches.chunk_system.level.poi.PoiChunk poiChunk) {
                    final int chunkX = poiChunk.chunkX;
                    final int chunkZ = poiChunk.chunkZ;

                    final int minY = ca.spottedleaf.moonrise.common.util.WorldUtil.getMinSection(this.world);
                    final int maxY = ca.spottedleaf.moonrise.common.util.WorldUtil.getMaxSection(this.world);

                    ca.spottedleaf.moonrise.common.util.TickThread.ensureTickThread(this.world, chunkX, chunkZ, "Loading poi chunk off-main");
                    for (int sectionY = minY; sectionY <= maxY; ++sectionY) {
                        final PoiSection section = poiChunk.getSection(sectionY);
                        if (section != null && !((ca.spottedleaf.moonrise.patches.chunk_system.level.poi.ChunkSystemPoiSection)section).moonrise$isEmpty()) {
                            this.onSectionLoad(section, SectionPos.asLong(chunkX, sectionY, chunkZ));
                        }
                    }
                }

                @Override
                public final void moonrise$checkConsistency(final net.minecraft.world.level.chunk.ChunkAccess chunk) {
                    final int chunkX = chunk.getPos().x();
                    final int chunkZ = chunk.getPos().z();

                    final int minY = ca.spottedleaf.moonrise.common.util.WorldUtil.getMinSection(chunk);
                    final int maxY = ca.spottedleaf.moonrise.common.util.WorldUtil.getMaxSection(chunk);
                    final LevelChunkSection[] sections = chunk.getSections();
                    for (int section = minY; section <= maxY; ++section) {
                        this.checkConsistencyWithBlocks(SectionPos.of(chunkX, section, chunkZ), sections[section - minY]);
                    }
                }
                // Paper end - rewrite chunk system

            """);
            source.insert("after PoiManager/<init>(RegionStorageInfo, Path, DataFixer, boolean, HolderGetter.Provider, ServerLevel)/new PoiManager.DistanceTracker", """
                    this.world = level; // Paper - rewrite chunk system
            """);
        }
        source.replace("before PoiManager/getInSquare(Predicate<Holder<PoiType>>, BlockPos, int, PoiManager.Occupancy)/call floorDiv", "after PoiManager/getInSquare(Predicate<Holder<PoiType>>, BlockPos, int, PoiManager.Occupancy)/call filter", """
                // Paper start - optimise POI lookup
                final List<PoiRecord> ret = new java.util.ArrayList<>();

                ca.spottedleaf.moonrise.patches.poi_lookup.PoiAccess.findAnyPoiRecords(
                    (PoiManager)(Object)this, predicate, (Predicate<BlockPos>)null, center, radius, Double.MAX_VALUE, occupancy, ca.spottedleaf.moonrise.patches.poi_lookup.PoiAccess.LOAD_FOR_SEARCHING, Integer.MAX_VALUE, ret
                );

                return ret.stream();
                // Paper end - optimise POI lookup
        """);
        source.replace("before PoiManager/getInRange(Predicate<Holder<PoiType>>, BlockPos, int, PoiManager.Occupancy)/multiply", "after PoiManager/getInRange(Predicate<Holder<PoiType>>, BlockPos, int, PoiManager.Occupancy)/call filter", """
                // Paper start - optimise POI lookup
                final List<PoiRecord> ret = new java.util.ArrayList<>();

                ca.spottedleaf.moonrise.patches.poi_lookup.PoiAccess.findAnyPoiRecords(
                    (PoiManager)(Object)this, predicate, (Predicate<BlockPos>)null, center, radius, (double)((long)radius * (long)radius), occupancy, ca.spottedleaf.moonrise.patches.poi_lookup.PoiAccess.LOAD_FOR_SEARCHING, Integer.MAX_VALUE, ret
                );

                return ret.stream();
                // Paper end - optimise POI lookup
        """);
        source.replace("PoiManager/findAll(Predicate<Holder<PoiType>>, Predicate<BlockPos>, BlockPos, int, PoiManager.Occupancy)/call map", """
                // Paper start - optimise POI lookup
                final List<PoiRecord> ret = new java.util.ArrayList<>();

                ca.spottedleaf.moonrise.patches.poi_lookup.PoiAccess.findAnyPoiRecords(
                    (PoiManager)(Object)this, predicate, filter, center, radius, (double)((long)radius * (long)radius), occupancy, ca.spottedleaf.moonrise.patches.poi_lookup.PoiAccess.LOAD_FOR_SEARCHING, Integer.MAX_VALUE, ret
                );

                return ret.stream().map(PoiRecord::getPos);
                // Paper end - optimise POI lookup
        """);
        source.replace("PoiManager/findAllWithType(Predicate<Holder<PoiType>>, Predicate<BlockPos>, BlockPos, int, PoiManager.Occupancy)/call of", """
                // Paper start - optimise POI lookup
                final List<PoiRecord> ret = new java.util.ArrayList<>();

                ca.spottedleaf.moonrise.patches.poi_lookup.PoiAccess.findAnyPoiRecords(
                    (PoiManager)(Object)this, predicate, filter, center, radius, (double)((long)radius * (long)radius), occupancy, ca.spottedleaf.moonrise.patches.poi_lookup.PoiAccess.LOAD_FOR_SEARCHING, Integer.MAX_VALUE, ret
                );

                return ret.stream().map((final PoiRecord record) -> {
                    return Pair.of(record.getPoiType(), record.getPos());
                });
                // Paper end - optimise POI lookup
        """);
        source.replace("PoiManager/findAllClosestFirstWithType(Predicate<Holder<PoiType>>, Predicate<BlockPos>, BlockPos, int, PoiManager.Occupancy)/call sorted", """
                // Paper start - optimise POI lookup
                final List<PoiRecord> ret = new java.util.ArrayList<>();

                ca.spottedleaf.moonrise.patches.poi_lookup.PoiAccess.findAnyPoiRecords(
                    (PoiManager)(Object)this, predicate, filter, center, radius, (double)((long)radius * (long)radius), occupancy, ca.spottedleaf.moonrise.patches.poi_lookup.PoiAccess.LOAD_FOR_SEARCHING, Integer.MAX_VALUE, ret
                );

                ret.sort((final PoiRecord record1, final PoiRecord record2) -> {
                    return ca.spottedleaf.moonrise.patches.poi_lookup.PoiAccess.compareDistances(center, record1.getPos(), record2.getPos());
                });

                return ret.stream().map((final PoiRecord record) -> {
                    return Pair.of(record.getPoiType(), record.getPos());
                });
                // Paper end - optimise POI lookup
        """);
        source.replace("PoiManager/find(Predicate<Holder<PoiType>>, Predicate<BlockPos>, BlockPos, int, PoiManager.Occupancy)/call findAll", """
                // Paper start - optimise POI lookup
                return Optional.ofNullable(ca.spottedleaf.moonrise.patches.poi_lookup.PoiAccess.findAnyPoiPosition((PoiManager)(Object)this, predicate, filter, center, radius, occupancy, ca.spottedleaf.moonrise.patches.poi_lookup.PoiAccess.LOAD_FOR_SEARCHING));
                // Paper end - optimise POI lookup
        """);
        source.replace("PoiManager/findClosest(Predicate<Holder<PoiType>>, BlockPos, int, PoiManager.Occupancy)/call min", """
                // Paper start - optimise POI lookup
                final PoiRecord closest = ca.spottedleaf.moonrise.patches.poi_lookup.PoiAccess.findNearestPoiRecord(
                    (PoiManager)(Object)this, predicate, null, center, radius, (double)((long)radius * (long)radius), occupancy, ca.spottedleaf.moonrise.patches.poi_lookup.PoiAccess.LOAD_FOR_SEARCHING
                );
                return closest == null ? Optional.empty() : Optional.of(closest.getPos());
                // Paper end - optimise POI lookup
        """);
        source.replace("PoiManager/findClosestWithType(Predicate<Holder<PoiType>>, BlockPos, int, PoiManager.Occupancy)/call map", """
                // Paper start - optimise POI lookup
                final PoiRecord closest = ca.spottedleaf.moonrise.patches.poi_lookup.PoiAccess.findNearestPoiRecord(
                    (PoiManager)(Object)this, predicate, null, center, radius, (double)((long)radius * (long)radius), occupancy, ca.spottedleaf.moonrise.patches.poi_lookup.PoiAccess.LOAD_FOR_SEARCHING
                );
                return closest == null ? Optional.empty() : Optional.of(Pair.of(closest.getPoiType(), closest.getPos()));
                // Paper end - optimise POI lookup
        """);
        source.replace("PoiManager/findClosest(Predicate<Holder<PoiType>>, Predicate<BlockPos>, BlockPos, int, PoiManager.Occupancy)/call min", """
                // Paper start - optimise POI lookup
                final PoiRecord closest = ca.spottedleaf.moonrise.patches.poi_lookup.PoiAccess.findNearestPoiRecord(
                    (PoiManager)(Object)this, predicate, filter, center, radius, (double)((long)radius * (long)radius), occupancy, ca.spottedleaf.moonrise.patches.poi_lookup.PoiAccess.LOAD_FOR_SEARCHING
                );
                return closest == null ? Optional.empty() : Optional.of(closest.getPos());
                // Paper end - optimise POI lookup
        """);
        source.replace("PoiManager/take(Predicate<Holder<PoiType>>, BiPredicate<Holder<PoiType>, BlockPos>, BlockPos, int)/call map", """
                // Paper start - optimise POI lookup
                final PoiRecord record = ca.spottedleaf.moonrise.patches.poi_lookup.PoiAccess.findAnyPoiRecord(
                    (PoiManager)(Object)this, predicate, filter, center, radius, (double)((long)radius * (long)radius), PoiManager.Occupancy.HAS_SPACE, ca.spottedleaf.moonrise.patches.poi_lookup.PoiAccess.LOAD_FOR_SEARCHING
                );

                if (record == null) {
                    return Optional.empty();
                }

                record.acquireTicket();
                return Optional.of(record.getPos());
                // Paper end - optimise POI lookup
        """);
        source.replace("before PoiManager/getRandom(Predicate<Holder<PoiType>>, Predicate<BlockPos>, PoiManager.Occupancy, BlockPos, int, RandomSource)/call getInRange", "after PoiManager/getRandom(Predicate<Holder<PoiType>>, Predicate<BlockPos>, PoiManager.Occupancy, BlockPos, int, RandomSource)/call map", """
                // Paper start - optimise POI lookup
                final List<PoiRecord> list = new java.util.ArrayList<>();
                ca.spottedleaf.moonrise.patches.poi_lookup.PoiAccess.findAnyPoiRecords(
                    (PoiManager)(Object)this, predicate, filter, center, radius, (double)((long)radius * (long)radius), occupancy, ca.spottedleaf.moonrise.patches.poi_lookup.PoiAccess.LOAD_FOR_SEARCHING, Integer.MAX_VALUE, list
                );

                // the old method shuffled the list and then tried to find the first element in it that
                // matched positionPredicate, however we moved positionPredicate into the poi search. This means we can avoid a
                // shuffle entirely, and just pick a random element from list
                if (list.isEmpty()) {
                    return Optional.empty();
                }

                return Optional.ofNullable(list.get(random.nextInt(list.size())).getPos());
                // Paper end - optimise POI lookup
        """);
        source.replace("before PoiManager/sectionsToVillage(SectionPos)/call runAllUpdates", "after PoiManager/sectionsToVillage(SectionPos)/call asLong", """
                // Paper start - rewrite chunk system
                this.villageDistanceTracker.propagateUpdates();
                return convertBetweenLevels(this.villageDistanceTracker.getLevel(ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkSectionKey(sectionPos)));
                // Paper end - rewrite chunk system
        """);
        source.replace("before PoiManager/tick(BooleanSupplier)/call tick", "after PoiManager/tick(BooleanSupplier)/call runAllUpdates", """
                this.villageDistanceTracker.propagateUpdates(); // Paper - rewrite chunk system
        """);
        source.replace("before PoiManager/setDirty(long)/sectionPos", "after PoiManager/setDirty(long)/call update", """
            public void setDirty(final long sectionPos) { // Paper - public
                // Paper start - rewrite chunk system
                final int chunkX = ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkSectionX(sectionPos);
                final int chunkZ = ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkSectionZ(sectionPos);
                final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkHolderManager manager = ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.world).moonrise$getChunkTaskScheduler().chunkHolderManager;
                final ca.spottedleaf.moonrise.patches.chunk_system.level.poi.PoiChunk chunk = manager.getPoiChunkIfLoaded(chunkX, chunkZ, false);
                if (chunk != null) {
                    chunk.setDirty(true);
                }
                this.updateDistanceTracking(sectionPos);
                // Paper end - rewrite chunk system
        """);
        if (source.version().equals("26.3")) {
            source.replace("PoiManager/onSectionLoad(long)/call update", "        this.updateDistanceTracking(sectionPos); // Paper - rewrite chunk system\n");
        } else {
            source.replace("PoiManager/onSectionLoad(PoiSection, long)/call update", """
                    this.updateDistanceTracking(sectionPos); // Paper - rewrite chunk system
            """);
        }
        source.replace("PoiManager/ensureLoadedAndValid(LevelReader, BlockPos, int)/call add", "            // Paper - rewrite chunk system\n");
    }
}
