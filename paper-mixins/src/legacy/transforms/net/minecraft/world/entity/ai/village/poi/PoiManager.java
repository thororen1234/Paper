package io.papermc.paper.transforms.net.minecraft.world.entity.ai.village.poi;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PoiManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before PoiManager/distanceTracker", "after PoiManager/loadedChunks",
        //? if >= 1.20.6 {
            """
            // Paper start - rewrite chunk system
            // the vanilla tracker needs to be replaced because it does not support level removes
            public final net.minecraft.server.level.ServerLevel world;
            private final io.papermc.paper.util.misc.Delayed26WayDistancePropagator3D villageDistanceTracker = new io.papermc.paper.util.misc.Delayed26WayDistancePropagator3D();
            static final int POI_DATA_SOURCE = 7;
            public static int convertBetweenLevels(final int level) {
                return POI_DATA_SOURCE - level;
            }

            protected void updateDistanceTracking(long section) {
                if (this.isVillageCenter(section)) {
                    this.villageDistanceTracker.setSource(section, POI_DATA_SOURCE);
                } else {
                    this.villageDistanceTracker.removeSource(section);
                }
            }
            // Paper end - rewrite chunk system
        """);
        source.insert("before PoiManager/<init>(RegionStorageInfo, Path, DataFixer, boolean, RegistryAccess, LevelHeightAccessor)/new SimpleRegionStorage", """
                    // Paper start
                    storageKey,
                    directory,
                    dsync,
                    // Paper end
        """);
        source.replace("after PoiManager/<init>(RegionStorageInfo, Path, DataFixer, boolean, RegistryAccess, LevelHeightAccessor)/call super", "tail PoiManager/<init>(RegionStorageInfo, Path, DataFixer, boolean, RegistryAccess, LevelHeightAccessor)",
        //?} else {
        /*    """
            // Paper start - rewrite chunk system
            // the vanilla tracker needs to be replaced because it does not support level removes
            public final net.minecraft.server.level.ServerLevel world;
            private final io.papermc.paper.util.misc.Delayed26WayDistancePropagator3D villageDistanceTracker = new io.papermc.paper.util.misc.Delayed26WayDistancePropagator3D();
            static final int POI_DATA_SOURCE = 7;
            public static int convertBetweenLevels(final int level) {
                return POI_DATA_SOURCE - level;
            }

            protected void updateDistanceTracking(long section) {
                if (this.isVillageCenter(section)) {
                    this.villageDistanceTracker.setSource(section, POI_DATA_SOURCE);
                } else {
                    this.villageDistanceTracker.removeSource(section);
                }
            }
            // Paper end - rewrite chunk system

        """);
        source.replace("after PoiManager/<init>(Path, DataFixer, boolean, RegistryAccess, LevelHeightAccessor)/call super", "tail PoiManager/<init>(Path, DataFixer, boolean, RegistryAccess, LevelHeightAccessor)",
        *///?}
            """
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
                this.villageDistanceTracker.propagateUpdates(); // Paper - replace distance tracking util
                return convertBetweenLevels(this.villageDistanceTracker.getLevel(io.papermc.paper.util.CoordinateUtils.getChunkSectionKey(pos))); // Paper - replace distance tracking util
        """);
        source.replace("head PoiManager/tick(BooleanSupplier)/block", "tail PoiManager/tick(BooleanSupplier)", """
                this.villageDistanceTracker.propagateUpdates(); // Paper - rewrite chunk system
        """);
        source.replace("head PoiManager/setDirty(long)", "tail PoiManager/setDirty(long)", """
            public void setDirty(long pos) {
                // Paper start - rewrite chunk system
                int chunkX = io.papermc.paper.util.CoordinateUtils.getChunkSectionX(pos);
                int chunkZ = io.papermc.paper.util.CoordinateUtils.getChunkSectionZ(pos);
                io.papermc.paper.chunk.system.scheduling.ChunkHolderManager manager = this.world.chunkTaskScheduler.chunkHolderManager;
                io.papermc.paper.chunk.system.poi.PoiChunk chunk = manager.getPoiChunkIfLoaded(chunkX, chunkZ, false);
                if (chunk != null) {
                    chunk.setDirty(true);
                }
                this.updateDistanceTracking(pos);
                // Paper end - rewrite chunk system
        """);
        source.replace("after PoiManager/onSectionLoad(long)/pos", "tail PoiManager/onSectionLoad(long)", """
                this.updateDistanceTracking(pos); // Paper - move to new distance tracking util
        """);
        source.insert("after PoiManager/onSectionLoad(long)", """

            // Paper start - rewrite chunk system
            @Override
            public Optional<PoiSection> get(long pos) {
                int chunkX = io.papermc.paper.util.CoordinateUtils.getChunkSectionX(pos);
                int chunkY = io.papermc.paper.util.CoordinateUtils.getChunkSectionY(pos);
                int chunkZ = io.papermc.paper.util.CoordinateUtils.getChunkSectionZ(pos);

                io.papermc.paper.util.TickThread.ensureTickThread(this.world, chunkX, chunkZ, "Accessing poi chunk off-main");

                io.papermc.paper.chunk.system.scheduling.ChunkHolderManager manager = this.world.chunkTaskScheduler.chunkHolderManager;
                io.papermc.paper.chunk.system.poi.PoiChunk ret = manager.getPoiChunkIfLoaded(chunkX, chunkZ, true);

                return ret == null ? Optional.empty() : ret.getSectionForVanilla(chunkY);
            }

            @Override
            public Optional<PoiSection> getOrLoad(long pos) {
                int chunkX = io.papermc.paper.util.CoordinateUtils.getChunkSectionX(pos);
                int chunkY = io.papermc.paper.util.CoordinateUtils.getChunkSectionY(pos);
                int chunkZ = io.papermc.paper.util.CoordinateUtils.getChunkSectionZ(pos);

                io.papermc.paper.util.TickThread.ensureTickThread(this.world, chunkX, chunkZ, "Accessing poi chunk off-main");

                io.papermc.paper.chunk.system.scheduling.ChunkHolderManager manager = this.world.chunkTaskScheduler.chunkHolderManager;

                if (chunkY >= io.papermc.paper.util.WorldUtil.getMinSection(this.world) &&
                    chunkY <= io.papermc.paper.util.WorldUtil.getMaxSection(this.world)) {
                    io.papermc.paper.chunk.system.poi.PoiChunk ret = manager.getPoiChunkIfLoaded(chunkX, chunkZ, true);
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
            protected PoiSection getOrCreate(long pos) {
                int chunkX = io.papermc.paper.util.CoordinateUtils.getChunkSectionX(pos);
                int chunkY = io.papermc.paper.util.CoordinateUtils.getChunkSectionY(pos);
                int chunkZ = io.papermc.paper.util.CoordinateUtils.getChunkSectionZ(pos);

                io.papermc.paper.util.TickThread.ensureTickThread(this.world, chunkX, chunkZ, "Accessing poi chunk off-main");

                io.papermc.paper.chunk.system.scheduling.ChunkHolderManager manager = this.world.chunkTaskScheduler.chunkHolderManager;

                io.papermc.paper.chunk.system.poi.PoiChunk ret = manager.getPoiChunkIfLoaded(chunkX, chunkZ, true);
                if (ret != null) {
                    return ret.getOrCreateSection(chunkY);
                } else {
                    return manager.loadPoiChunk(chunkX, chunkZ).getOrCreateSection(chunkY);
                }
            }

            public void onUnload(long coordinate) { // Paper - rewrite chunk system
                int chunkX = io.papermc.paper.util.MCUtil.getCoordinateX(coordinate);
                int chunkZ = io.papermc.paper.util.MCUtil.getCoordinateZ(coordinate);
                io.papermc.paper.util.TickThread.ensureTickThread(this.world, chunkX, chunkZ, "Unloading poi chunk off-main");
                for (int section = this.levelHeightAccessor.getMinSection(); section < this.levelHeightAccessor.getMaxSection(); ++section) {
                    long sectionPos = SectionPos.asLong(chunkX, section, chunkZ);
                    this.updateDistanceTracking(sectionPos);
                }
            }

            public void loadInPoiChunk(io.papermc.paper.chunk.system.poi.PoiChunk poiChunk) {
                int chunkX = poiChunk.chunkX;
                int chunkZ = poiChunk.chunkZ;
                io.papermc.paper.util.TickThread.ensureTickThread(this.world, chunkX, chunkZ, "Loading poi chunk off-main");
                for (int sectionY = this.levelHeightAccessor.getMinSection(); sectionY < this.levelHeightAccessor.getMaxSection(); ++sectionY) {
                    PoiSection section = poiChunk.getSection(sectionY);
                    if (section != null && !section.isEmpty()) {
                        this.onSectionLoad(SectionPos.asLong(chunkX, sectionY, chunkZ));
                    }
                }
            }

            public void checkConsistency(net.minecraft.world.level.chunk.ChunkAccess chunk) {
                int chunkX = chunk.getPos().x;
                int chunkZ = chunk.getPos().z;
                int minY = io.papermc.paper.util.WorldUtil.getMinSection(chunk);
                int maxY = io.papermc.paper.util.WorldUtil.getMaxSection(chunk);
                LevelChunkSection[] sections = chunk.getSections();
                for (int section = minY; section <= maxY; ++section) {
                    this.checkConsistencyWithBlocks(SectionPos.of(chunkX, section, chunkZ), sections[section - minY]);
                }
            }
            // Paper end - rewrite chunk system
        """);
        source.replace("PoiManager/ensureLoadedAndValid(LevelReader, BlockPos, int)/call add", """
                    // Paper - rewrite chunk system
        """);
        source.replace("after PoiManager/DistanceTracker/getLevelFromSource(long)/id", "tail PoiManager/DistanceTracker/getLevelFromSource(long)", """
                    return PoiManager.this.isVillageCenter(id) ? 0 : 7; // Paper - rewrite chunk system - diff on change, this specifies the source level to use for distance tracking
        """);
        source.insert("before PoiManager/Occupancy", """
            // Paper start - Asynchronous chunk io
            @javax.annotation.Nullable
            @Override
            public net.minecraft.nbt.CompoundTag read(ChunkPos chunkcoordintpair) throws java.io.IOException {
                // Paper start - rewrite chunk system
                if (!io.papermc.paper.chunk.system.io.RegionFileIOThread.isRegionFileThread()) {
                    return io.papermc.paper.chunk.system.io.RegionFileIOThread.loadData(
                        this.world, chunkcoordintpair.x, chunkcoordintpair.z, io.papermc.paper.chunk.system.io.RegionFileIOThread.RegionFileType.POI_DATA,
                        io.papermc.paper.chunk.system.io.RegionFileIOThread.getIOBlockingPriorityForCurrentThread()
                    );
                }
                // Paper end - rewrite chunk system
                return super.read(chunkcoordintpair);
            }

            @Override
            public void write(ChunkPos chunkcoordintpair, net.minecraft.nbt.CompoundTag nbttagcompound) throws java.io.IOException {
                // Paper start - rewrite chunk system
                if (!io.papermc.paper.chunk.system.io.RegionFileIOThread.isRegionFileThread()) {
                    io.papermc.paper.chunk.system.io.RegionFileIOThread.scheduleSave(
                        this.world, chunkcoordintpair.x, chunkcoordintpair.z, nbttagcompound,
                        io.papermc.paper.chunk.system.io.RegionFileIOThread.RegionFileType.POI_DATA);
                    return;
                }
                // Paper end - rewrite chunk system
                super.write(chunkcoordintpair, nbttagcompound);
            }
            // Paper end

        """);
    }
}
