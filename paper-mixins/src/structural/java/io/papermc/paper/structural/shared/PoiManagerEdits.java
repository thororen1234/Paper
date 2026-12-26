package io.papermc.paper.structural.shared;

import io.papermc.paper.structural.Source;

public final class PoiManagerEdits {

    private PoiManagerEdits() {
    }

    public static void addChunkSystemAccess(final Source source) {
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
                final int chunkX = chunk.getPos().x;
                final int chunkZ = chunk.getPos().z;

                final int minY = ca.spottedleaf.moonrise.common.util.WorldUtil.getMinSection(chunk);
                final int maxY = ca.spottedleaf.moonrise.common.util.WorldUtil.getMaxSection(chunk);
                final LevelChunkSection[] sections = chunk.getSections();
                for (int section = minY; section <= maxY; ++section) {
                    this.checkConsistencyWithBlocks(SectionPos.of(chunkX, section, chunkZ), sections[section - minY]);
                }
            }
            // Paper end - rewrite chunk system

        """);
    }

    public static void findRandomPointOfInterest(final Source source, final String start, final String end) {
        source.replace(start, end, """
                // Paper start - re-route to faster logic
                List<PoiRecord> list = new java.util.ArrayList<>();
                io.papermc.paper.util.PoiAccess.findAnyPoiRecords(
                    this, typePredicate, positionPredicate, pos, radius, occupationStatus, false, Integer.MAX_VALUE, list
                );

                // the old method shuffled the list and then tried to find the first element in it that
                // matched positionPredicate, however we moved positionPredicate into the poi search. This means we can avoid a
                // shuffle entirely, and just pick a random element from list
                if (list.isEmpty()) {
                    return Optional.empty();
                }

                return Optional.of(list.get(random.nextInt(list.size())).getPos());
                // Paper end - re-route to faster logic
        """);
    }
}
