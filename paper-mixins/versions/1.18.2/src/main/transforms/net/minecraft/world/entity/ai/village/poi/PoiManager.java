package io.papermc.paper.transforms.net.minecraft.world.entity.ai.village.poi;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PoiManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access DataFixer", """
        import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap; // Paper
        """);
        source.replace("before PoiManager/distanceTracker", "before PoiManager/loadedChunks", """
            // Paper start - unload poi data
            // the vanilla tracker needs to be replaced because it does not support level removes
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
            // Paper end - unload poi data
        """);
        source.insert("after PoiManager/loadedChunks", """
            public final net.minecraft.server.level.ServerLevel world; // Paper // Paper public
        """);
        source.replace("after PoiManager/<init>(Path, DataFixer, boolean, LevelHeightAccessor)/call super", "tail PoiManager/<init>(Path, DataFixer, boolean, LevelHeightAccessor)", """
                if (world == null) { throw new IllegalStateException("world must be non-null"); } // Paper - require non-null
                this.world = (net.minecraft.server.level.ServerLevel)world; // Paper
        """);
        source.insert("after PoiManager/<init>(Path, DataFixer, boolean, LevelHeightAccessor)", """

            // Paper start - actually unload POI data
            private final java.util.TreeSet<QueuedUnload> queuedUnloads = new java.util.TreeSet<>();
            private final Long2ObjectOpenHashMap<QueuedUnload> queuedUnloadsByCoordinate = new Long2ObjectOpenHashMap<>();

            static final class QueuedUnload implements Comparable<QueuedUnload> {

                private final long unloadTick;
                private final long coordinate;

                public QueuedUnload(long unloadTick, long coordinate) {
                    this.unloadTick = unloadTick;
                    this.coordinate = coordinate;
                }

                @Override
                public int compareTo(QueuedUnload other) {
                    if (other.unloadTick == this.unloadTick) {
                        return Long.compare(this.coordinate, other.coordinate);
                    } else {
                        return Long.compare(this.unloadTick, other.unloadTick);
                    }
                }

                @Override
                public int hashCode() {
                    int hash = 1;
                    hash = hash * 31 + Long.hashCode(this.unloadTick);
                    hash = hash * 31 + Long.hashCode(this.coordinate);
                    return hash;
                }

                @Override
                public boolean equals(Object obj) {
                    if (obj == null || obj.getClass() != QueuedUnload.class) {
                        return false;
                    }
                    QueuedUnload other = (QueuedUnload)obj;
                    return other.unloadTick == this.unloadTick && other.coordinate == this.coordinate;
                }
            }

            long determineDelay(long coordinate) {
                if (this.isEmpty(coordinate)) {
                    return 5 * 60 * 20;
                } else {
                    return 60 * 20;
                }
            }

            public void queueUnload(long coordinate, long minTarget) {
                io.papermc.paper.util.TickThread.softEnsureTickThread("async poi unload queue");
                QueuedUnload unload = new QueuedUnload(minTarget + this.determineDelay(coordinate), coordinate);
                QueuedUnload existing = this.queuedUnloadsByCoordinate.put(coordinate, unload);
                if (existing != null) {
                    this.queuedUnloads.remove(existing);
                }
                this.queuedUnloads.add(unload);
            }

            public void dequeueUnload(long coordinate) {
                io.papermc.paper.util.TickThread.softEnsureTickThread("async poi unload dequeue");
                QueuedUnload unload = this.queuedUnloadsByCoordinate.remove(coordinate);
                if (unload != null) {
                    this.queuedUnloads.remove(unload);
                }
            }

            public void pollUnloads(BooleanSupplier canSleepForTick) {
                io.papermc.paper.util.TickThread.softEnsureTickThread("async poi unload");
                long currentTick = net.minecraft.server.MinecraftServer.currentTickLong;
                net.minecraft.server.level.ServerChunkCache chunkProvider = this.world.getChunkSource();
                net.minecraft.server.level.ChunkMap playerChunkMap = chunkProvider.chunkMap;
                // copied target determination from PlayerChunkMap

                java.util.Iterator<QueuedUnload> iterator = this.queuedUnloads.iterator();
                for (int i = 0; iterator.hasNext() && (i < 200 || this.queuedUnloads.size() > 2000 || canSleepForTick.getAsBoolean()); i++) {
                    QueuedUnload unload = iterator.next();
                    if (unload.unloadTick > currentTick) {
                        break;
                    }

                    long coordinate = unload.coordinate;

                    iterator.remove();
                    this.queuedUnloadsByCoordinate.remove(coordinate);

                    if (playerChunkMap.getUnloadingChunkHolder(net.minecraft.server.MCUtil.getCoordinateX(coordinate), net.minecraft.server.MCUtil.getCoordinateZ(coordinate)) != null
                        || playerChunkMap.getUpdatingChunkIfPresent(coordinate) != null) {
                        continue;
                    }

                    this.unloadData(coordinate);
                }
            }

            @Override
            public void unloadData(long coordinate) {
                io.papermc.paper.util.TickThread.softEnsureTickThread("async unloading poi data");
                super.unloadData(coordinate);
            }

            @Override
            protected void onUnload(long coordinate) {
                io.papermc.paper.util.TickThread.softEnsureTickThread("async poi unload callback");
                this.loadedChunks.remove(coordinate);
                int chunkX = net.minecraft.server.MCUtil.getCoordinateX(coordinate);
                int chunkZ = net.minecraft.server.MCUtil.getCoordinateZ(coordinate);
                for (int section = this.levelHeightAccessor.getMinSection(); section < this.levelHeightAccessor.getMaxSection(); ++section) {
                    long sectionPos = SectionPos.asLong(chunkX, section, chunkZ);
                    this.updateDistanceTracking(sectionPos);
                }
            }
            // Paper end - actually unload POI data
        """);
        source.replace("head PoiManager/find(Predicate<PoiType>, Predicate<BlockPos>, BlockPos, int, PoiManager.Occupancy)", "tail PoiManager/find(Predicate<PoiType>, Predicate<BlockPos>, BlockPos, int, PoiManager.Occupancy)", """
                // Paper start - re-route to faster logic
                BlockPos ret = io.papermc.paper.util.PoiAccess.findAnyPoiPosition(this, typePredicate, posPredicate, pos, radius, occupationStatus, false);
                return Optional.ofNullable(ret);
                // Paper end - re-route to faster logic
        """);
        source.replace("head PoiManager/findClosest(Predicate<PoiType>, BlockPos, int, PoiManager.Occupancy)", "tail PoiManager/findClosest(Predicate<PoiType>, BlockPos, int, PoiManager.Occupancy)", """
                // Paper start - re-route to faster logic
                BlockPos ret = io.papermc.paper.util.PoiAccess.findClosestPoiDataPosition(this, typePredicate, null, pos, radius, radius*radius, occupationStatus, false);
                return Optional.ofNullable(ret);
                // Paper end - re-route to faster logic
        """);
        source.replace("head PoiManager/findClosest(Predicate<PoiType>, Predicate<BlockPos>, BlockPos, int, PoiManager.Occupancy)", "tail PoiManager/findClosest(Predicate<PoiType>, Predicate<BlockPos>, BlockPos, int, PoiManager.Occupancy)", """
                // Paper start - re-route to faster logic
                BlockPos ret = io.papermc.paper.util.PoiAccess.findClosestPoiDataPosition(this, typePredicate, posPredicate, pos, radius, radius * radius, occupationStatus, false);
                return Optional.ofNullable(ret);
                // Paper end - re-route to faster logic
        """);
        source.replace("head PoiManager/take(Predicate<PoiType>, Predicate<BlockPos>, BlockPos, int)", "tail PoiManager/take(Predicate<PoiType>, Predicate<BlockPos>, BlockPos, int)", """
                // Paper start - re-route to faster logic
                PoiRecord ret = io.papermc.paper.util.PoiAccess.findAnyPoiRecord(
                    this, typePredicate, positionPredicate, pos, radius, PoiManager.Occupancy.HAS_SPACE, false
                );
                if (ret == null) {
                    return Optional.empty();
                }
                ret.acquireTicket();
                return Optional.of(ret.getPos());
                // Paper end - re-route to faster logic
        """);
        source.replace("head PoiManager/getRandom(Predicate<PoiType>, Predicate<BlockPos>, PoiManager.Occupancy, BlockPos, int, Random)", "tail PoiManager/getRandom(Predicate<PoiType>, Predicate<BlockPos>, PoiManager.Occupancy, BlockPos, int, Random)", """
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
                // Paper start - async chunk io
                while (!this.dirty.isEmpty() && shouldKeepTicking.getAsBoolean() && !this.world.noSave()) { // Paper - unload POI data - don't write to disk if saving is disabled
                    ChunkPos chunkcoordintpair = SectionPos.of(this.dirty.firstLong()).chunk();

                    net.minecraft.nbt.CompoundTag data;
                    try (co.aikar.timings.Timing ignored1 = this.world.timings.poiSaveDataSerialization.startTiming()) {
                        data = this.getData(chunkcoordintpair);
                    }
                    com.destroystokyo.paper.io.PaperFileIOThread.Holder.INSTANCE.scheduleSave(this.world,
                        chunkcoordintpair.x, chunkcoordintpair.z, data, null, com.destroystokyo.paper.io.PrioritizedTaskQueue.NORMAL_PRIORITY);
                }
                // Paper start - unload POI data
                if (!this.world.noSave()) { // don't write to disk if saving is disabled
                    this.pollUnloads(shouldKeepTicking);
                }
                // Paper end - unload POI data
                // Paper end
                this.villageDistanceTracker.propagateUpdates(); // Paper - replace distance tracking until
        """);
        source.replace("before PoiManager/setDirty(long)/call update", "tail PoiManager/setDirty(long)", """
                this.updateDistanceTracking(pos); // Paper - move to new distance tracking util
        """);
        source.replace("after PoiManager/onSectionLoad(long)/pos", "tail PoiManager/onSectionLoad(long)", """
                this.updateDistanceTracking(pos); // Paper - move to new distance tracking util
        """);
        source.replace("after PoiManager/DistanceTracker/getLevelFromSource(long)/id", "tail PoiManager/DistanceTracker/getLevelFromSource(long)", """
                    return PoiManager.this.isVillageCenter(id) ? 0 : 7; // Paper - unload poi data - diff on change, this specifies the source level to use for distance tracking
        """);
        source.insert("before PoiManager/Occupancy", """
            // Paper start - Asynchronous chunk io
            @javax.annotation.Nullable
            @Override
            public net.minecraft.nbt.CompoundTag read(ChunkPos chunkcoordintpair) throws java.io.IOException {
                if (this.world != null && Thread.currentThread() != com.destroystokyo.paper.io.PaperFileIOThread.Holder.INSTANCE) {
                    net.minecraft.nbt.CompoundTag ret = com.destroystokyo.paper.io.PaperFileIOThread.Holder.INSTANCE
                        .loadChunkDataAsyncFuture(this.world, chunkcoordintpair.x, chunkcoordintpair.z, com.destroystokyo.paper.io.IOUtil.getPriorityForCurrentThread(),
                            true, false, true).join().poiData;

                    if (ret == com.destroystokyo.paper.io.PaperFileIOThread.FAILURE_VALUE) {
                        throw new java.io.IOException("See logs for further detail");
                    }
                    return ret;
                }
                return super.read(chunkcoordintpair);
            }

            @Override
            public void write(ChunkPos chunkcoordintpair, net.minecraft.nbt.CompoundTag nbttagcompound) throws java.io.IOException {
                if (this.world != null && Thread.currentThread() != com.destroystokyo.paper.io.PaperFileIOThread.Holder.INSTANCE) {
                    com.destroystokyo.paper.io.PaperFileIOThread.Holder.INSTANCE.scheduleSave(
                        this.world, chunkcoordintpair.x, chunkcoordintpair.z, nbttagcompound, null,
                        com.destroystokyo.paper.io.IOUtil.getPriorityForCurrentThread());
                    return;
                }
                super.write(chunkcoordintpair, nbttagcompound);
            }
            // Paper end

        """);
    }
}
