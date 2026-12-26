package io.papermc.paper.transforms.net.minecraft.world.entity.ai.village.poi;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PoiManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before PoiManager", "head PoiManager", """
        public class PoiManager extends SectionStorage<PoiSection> implements ca.spottedleaf.moonrise.patches.chunk_system.level.poi.ChunkSystemPoiManager { // Paper - rewrite chunk system
        """);
        source.insert("after PoiManager/loadedChunks", """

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

                final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkHolderManager manager = ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.world).moonrise$getChunkTaskScheduler().chunkHolderManager;
                final ca.spottedleaf.moonrise.patches.chunk_system.level.poi.PoiChunk ret = manager.getPoiChunkIfLoaded(chunkX, chunkZ, true);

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
                ca.spottedleaf.moonrise.common.util.TickThread.ensureTickThread(this.world, chunkX, chunkZ, "Unloading poi chunk off-main");
                for (int section = this.levelHeightAccessor.getMinSection(); section < this.levelHeightAccessor.getMaxSection(); ++section) {
                    final long sectionPos = SectionPos.asLong(chunkX, section, chunkZ);
                    this.updateDistanceTracking(sectionPos);
                }
            }

            @Override
            public final void moonrise$loadInPoiChunk(final ca.spottedleaf.moonrise.patches.chunk_system.level.poi.PoiChunk poiChunk) {
                final int chunkX = poiChunk.chunkX;
                final int chunkZ = poiChunk.chunkZ;
                ca.spottedleaf.moonrise.common.util.TickThread.ensureTickThread(this.world, chunkX, chunkZ, "Loading poi chunk off-main");
                for (int sectionY = this.levelHeightAccessor.getMinSection(); sectionY < this.levelHeightAccessor.getMaxSection(); ++sectionY) {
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

            @Override
            public final void moonrise$close() throws java.io.IOException {}

            @Override
            public final net.minecraft.nbt.CompoundTag moonrise$read(final int chunkX, final int chunkZ) throws java.io.IOException {
                if (!ca.spottedleaf.moonrise.patches.chunk_system.io.RegionFileIOThread.isRegionFileThread()) {
                    return ca.spottedleaf.moonrise.patches.chunk_system.io.RegionFileIOThread.loadData(
                        this.world, chunkX, chunkZ, ca.spottedleaf.moonrise.patches.chunk_system.io.RegionFileIOThread.RegionFileType.POI_DATA,
                        ca.spottedleaf.moonrise.patches.chunk_system.io.RegionFileIOThread.getIOBlockingPriorityForCurrentThread()
                    );
                }
                return this.moonrise$getRegionStorage().read(new ChunkPos(chunkX, chunkZ));
            }

            @Override
            public final void moonrise$write(final int chunkX, final int chunkZ, final net.minecraft.nbt.CompoundTag data) throws java.io.IOException {
                if (!ca.spottedleaf.moonrise.patches.chunk_system.io.RegionFileIOThread.isRegionFileThread()) {
                    ca.spottedleaf.moonrise.patches.chunk_system.io.RegionFileIOThread.scheduleSave(this.world, chunkX, chunkZ, data, ca.spottedleaf.moonrise.patches.chunk_system.io.RegionFileIOThread.RegionFileType.POI_DATA);
                    return;
                }
                this.moonrise$getRegionStorage().write(new ChunkPos(chunkX, chunkZ), data);
            }
            // Paper end - rewrite chunk system
        """);
        source.insert("tail PoiManager/<init>(RegionStorageInfo, Path, DataFixer, boolean, RegistryAccess, ChunkIOErrorReporter, LevelHeightAccessor)", """
                this.world = (net.minecraft.server.level.ServerLevel)world; // Paper - rewrite chunk system
        """);
        source.replace("head PoiManager/find(Predicate<Holder<PoiType>>, Predicate<BlockPos>, BlockPos, int, PoiManager.Occupancy)/block", "tail PoiManager/find(Predicate<Holder<PoiType>>, Predicate<BlockPos>, BlockPos, int, PoiManager.Occupancy)", """
                // Paper start - re-route to faster logic
                BlockPos ret = io.papermc.paper.util.PoiAccess.findAnyPoiPosition(this, typePredicate, posPredicate, pos, radius, occupationStatus, false);
                return Optional.ofNullable(ret);
                // Paper end
        """);
        source.replace("head PoiManager/findClosest(Predicate<Holder<PoiType>>, BlockPos, int, PoiManager.Occupancy)", "tail PoiManager/findClosest(Predicate<Holder<PoiType>>, BlockPos, int, PoiManager.Occupancy)", """
                // Paper start - re-route to faster logic
                BlockPos ret = io.papermc.paper.util.PoiAccess.findClosestPoiDataPosition(this, typePredicate, null, pos, radius, radius * radius, occupationStatus, false);
                return Optional.ofNullable(ret);
                // Paper end - re-route to faster logic
        """);
        source.replace("head PoiManager/findClosestWithType(Predicate<Holder<PoiType>>, BlockPos, int, PoiManager.Occupancy)/block", "tail PoiManager/findClosestWithType(Predicate<Holder<PoiType>>, BlockPos, int, PoiManager.Occupancy)", """
                // Paper start - re-route to faster logic
                return Optional.ofNullable(io.papermc.paper.util.PoiAccess.findClosestPoiDataTypeAndPosition(
                    this, typePredicate, null, pos, radius, radius * radius, occupationStatus, false
                ));
                // Paper end - re-route to faster logic
        """);
        source.replace("head PoiManager/findClosest(Predicate<Holder<PoiType>>, Predicate<BlockPos>, BlockPos, int, PoiManager.Occupancy)/block", "tail PoiManager/findClosest(Predicate<Holder<PoiType>>, Predicate<BlockPos>, BlockPos, int, PoiManager.Occupancy)", """
                // Paper start - re-route to faster logic
                BlockPos ret = io.papermc.paper.util.PoiAccess.findClosestPoiDataPosition(this, typePredicate, posPredicate, pos, radius, radius * radius, occupationStatus, false);
                return Optional.ofNullable(ret);
                // Paper end - re-route to faster logic
        """);
        source.replace("head PoiManager/take(Predicate<Holder<PoiType>>, BiPredicate<Holder<PoiType>, BlockPos>, BlockPos, int)", "after PoiManager/take(Predicate<Holder<PoiType>>, BiPredicate<Holder<PoiType>, BlockPos>, BlockPos, int)/call findFirst", """
                // Paper start - re-route to faster logic
                final @javax.annotation.Nullable PoiRecord closest = io.papermc.paper.util.PoiAccess.findClosestPoiDataRecord(
                    this, typePredicate, biPredicate, pos, radius, radius * radius, Occupancy.HAS_SPACE, false
                );
                return Optional.ofNullable(closest)
                    // Paper end - re-route to faster logic
        """);
        source.replace("head PoiManager/getRandom(Predicate<Holder<PoiType>>, Predicate<BlockPos>, PoiManager.Occupancy, BlockPos, int, RandomSource)/block", "tail PoiManager/getRandom(Predicate<Holder<PoiType>>, Predicate<BlockPos>, PoiManager.Occupancy, BlockPos, int, RandomSource)", """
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
        source.replace("head PoiManager/sectionsToVillage(SectionPos)", "tail PoiManager/sectionsToVillage(SectionPos)", """
                this.villageDistanceTracker.propagateUpdates(); // Paper - rewrite chunk system
                return convertBetweenLevels(this.villageDistanceTracker.getLevel(ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkSectionKey(pos))); // Paper - rewrite chunk system
        """);
        source.replace("head PoiManager/tick(BooleanSupplier)/block", "tail PoiManager/tick(BooleanSupplier)", """
                this.villageDistanceTracker.propagateUpdates(); // Paper - rewrite chunk system
        """);
        source.replace("head PoiManager/setDirty(long)", "tail PoiManager/setDirty(long)", """
            public void setDirty(long pos) { // Paper - public
                // Paper start - rewrite chunk system
                final int chunkX = ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkSectionX(pos);
                final int chunkZ = ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkSectionZ(pos);
                final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkHolderManager manager = ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.world).moonrise$getChunkTaskScheduler().chunkHolderManager;
                final ca.spottedleaf.moonrise.patches.chunk_system.level.poi.PoiChunk chunk = manager.getPoiChunkIfLoaded(chunkX, chunkZ, false);
                if (chunk != null) {
                    chunk.setDirty(true);
                }
                this.updateDistanceTracking(pos);
                // Paper end - rewrite chunk system
        """);
        source.replace("after PoiManager/onSectionLoad(long)/pos", "tail PoiManager/onSectionLoad(long)", """
                this.updateDistanceTracking(pos); // Paper - rewrite chunk system
        """);
        source.replace("PoiManager/ensureLoadedAndValid(LevelReader, BlockPos, int)/call add", """
                    // Paper - rewrite chunk system
        """);
    }
}
