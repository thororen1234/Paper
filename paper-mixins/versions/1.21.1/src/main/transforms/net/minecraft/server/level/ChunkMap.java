package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkMap implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before import com.google.common.collect.ImmutableList", """
        import co.aikar.timings.Timing; // Paper
        """);
        source.insert("before access Lists", """
        import com.google.common.collect.ComparisonChain; // Paper
        """);
        source.replace("after ChunkMap/call byStatus", "before ChunkMap/level", """
            // Paper - rewrite chunk system
        """);
        source.replace("after ChunkMap/modified", "after ChunkMap/mainThreadMailbox", """
            // Paper - rewrite chunk system
        """);
        source.replace("after ChunkMap/distanceManager", "before ChunkMap/storageName", """
            public final AtomicInteger tickingGenerated; // Paper - public
        """);
        source.replace("ChunkMap/unloadQueue", """
            // Paper - rewrite chunk system
        """);
        source.replace("ChunkMap/worldGenContext", """
            public final WorldGenContext worldGenContext; // Paper - public
        """);
        source.insert("before ChunkMap/<init>(ServerLevel, LevelStorageSource.LevelStorageAccess, DataFixer, StructureTemplateManager, Executor, BlockableEventLoop<Runnable>, LightChunkGetter, ChunkGenerator, ChunkProgressListener, ChunkStatusUpdateListener, Supplier<DimensionDataStorage>, int, boolean)", """
            // Paper start
            public final ChunkHolder getUnloadingChunkHolder(int chunkX, int chunkZ) {
                return null; // Paper - rewrite chunk system
            }
            // Paper end

        """);
        source.replace("after ChunkMap/<init>(ServerLevel, LevelStorageSource.LevelStorageAccess, DataFixer, StructureTemplateManager, Executor, BlockableEventLoop<Runnable>, LightChunkGetter, ChunkGenerator, ChunkProgressListener, ChunkStatusUpdateListener, Supplier<DimensionDataStorage>, int, boolean)/call super", "after ChunkMap/<init>(ServerLevel, LevelStorageSource.LevelStorageAccess, DataFixer, StructureTemplateManager, Executor, BlockableEventLoop<Runnable>, LightChunkGetter, ChunkGenerator, ChunkProgressListener, ChunkStatusUpdateListener, Supplier<DimensionDataStorage>, int, boolean)/new ArrayList", """
                // Paper - rewrite chunk system
        """);
        source.replace("after ChunkMap/<init>(ServerLevel, LevelStorageSource.LevelStorageAccess, DataFixer, StructureTemplateManager, Executor, BlockableEventLoop<Runnable>, LightChunkGetter, ChunkGenerator, ChunkProgressListener, ChunkStatusUpdateListener, Supplier<DimensionDataStorage>, int, boolean)/new Long2LongOpenHashMap", "before ChunkMap/<init>(ServerLevel, LevelStorageSource.LevelStorageAccess, DataFixer, StructureTemplateManager, Executor, BlockableEventLoop<Runnable>, LightChunkGetter, ChunkGenerator, ChunkProgressListener, ChunkStatusUpdateListener, Supplier<DimensionDataStorage>, int, boolean)/path", """
                // Paper - rewrite chunk system
        """);
        source.replace("before ChunkMap/<init>(ServerLevel, LevelStorageSource.LevelStorageAccess, DataFixer, StructureTemplateManager, Executor, BlockableEventLoop<Runnable>, LightChunkGetter, ChunkGenerator, ChunkProgressListener, ChunkStatusUpdateListener, Supplier<DimensionDataStorage>, int, boolean)/new ChunkTaskPriorityQueueSorter", "after ChunkMap/<init>(ServerLevel, LevelStorageSource.LevelStorageAccess, DataFixer, StructureTemplateManager, Executor, BlockableEventLoop<Runnable>, LightChunkGetter, ChunkGenerator, ChunkProgressListener, ChunkStatusUpdateListener, Supplier<DimensionDataStorage>, int, boolean)/call hasSkyLight", """
                // Paper - rewrite chunk system
                this.lightEngine = new ThreadedLevelLightEngine(chunkProvider, this, this.level.dimensionType().hasSkyLight(), threadedmailbox1, null); // Paper - rewrite chunk system
        """);
        source.replace("before ChunkMap/<init>(ServerLevel, LevelStorageSource.LevelStorageAccess, DataFixer, StructureTemplateManager, Executor, BlockableEventLoop<Runnable>, LightChunkGetter, ChunkGenerator, ChunkProgressListener, ChunkStatusUpdateListener, Supplier<DimensionDataStorage>, int, boolean)/new WorldGenContext", "tail ChunkMap/<init>(ServerLevel, LevelStorageSource.LevelStorageAccess, DataFixer, StructureTemplateManager, Executor, BlockableEventLoop<Runnable>, LightChunkGetter, ChunkGenerator, ChunkProgressListener, ChunkStatusUpdateListener, Supplier<DimensionDataStorage>, int, boolean)", """
                this.worldGenContext = new WorldGenContext(world, chunkGenerator, structureTemplateManager, this.lightEngine, null); // Paper - rewrite chunk system
        """);
        source.insert("after ChunkMap/<init>(ServerLevel, LevelStorageSource.LevelStorageAccess, DataFixer, StructureTemplateManager, Executor, BlockableEventLoop<Runnable>, LightChunkGetter, ChunkGenerator, ChunkProgressListener, ChunkStatusUpdateListener, Supplier<DimensionDataStorage>, int, boolean)", """

            // Paper start
            // Paper start - Optional per player mob spawns
            public void updatePlayerMobTypeMap(final Entity entity) {
                if (!this.level.paperConfig().entities.spawning.perPlayerMobSpawns) {
                    return;
                }
                final int index = entity.getType().getCategory().ordinal();

                final ca.spottedleaf.moonrise.common.list.ReferenceList<ServerPlayer> inRange =
                    this.level.moonrise$getNearbyPlayers().getPlayers(entity.chunkPosition(), ca.spottedleaf.moonrise.common.misc.NearbyPlayers.NearbyMapType.TICK_VIEW_DISTANCE);
                if (inRange == null) {
                    return;
                }
                final ServerPlayer[] backingSet = inRange.getRawDataUnchecked();
                for (int i = 0, len = inRange.size(); i < len; i++) {
                    ++(backingSet[i].mobCounts[index]);
                }
            }
            // Paper start - per player mob count backoff
            public void updateFailurePlayerMobTypeMap(int chunkX, int chunkZ, net.minecraft.world.entity.MobCategory mobCategory) {
                if (!this.level.paperConfig().entities.spawning.perPlayerMobSpawns) {
                    return;
                }
                int idx = mobCategory.ordinal();
                final ca.spottedleaf.moonrise.common.list.ReferenceList<ServerPlayer> inRange =
                    this.level.moonrise$getNearbyPlayers().getPlayersByChunk(chunkX, chunkZ, ca.spottedleaf.moonrise.common.misc.NearbyPlayers.NearbyMapType.TICK_VIEW_DISTANCE);
                if (inRange == null) {
                    return;
                }
                final ServerPlayer[] backingSet = inRange.getRawDataUnchecked();
                for (int i = 0, len = inRange.size(); i < len; i++) {
                    ++(backingSet[i].mobBackoffCounts[idx]);
                }
            }
            // Paper end - per player mob count backoff
            public int getMobCountNear(final ServerPlayer player, final net.minecraft.world.entity.MobCategory mobCategory) {
                return player.mobCounts[mobCategory.ordinal()] + player.mobBackoffCounts[mobCategory.ordinal()]; // Paper - per player mob count backoff
                // Paper end - Optional per player mob spawns
            }
            // Paper end
        """);
        source.replace("head ChunkMap/isChunkTracked(ServerPlayer, int, int)", "tail ChunkMap/isChunkTracked(ServerPlayer, int, int)", """
                return ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getPlayerChunkLoader().isChunkSent(player, chunkX, chunkZ); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/isChunkOnTrackedBorder(ServerPlayer, int, int)", "tail ChunkMap/isChunkOnTrackedBorder(ServerPlayer, int, int)", """
                return ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getPlayerChunkLoader().isChunkSent(player, chunkX, chunkZ, true); // Paper - rewrite chunk system
        """);
        source.replace("after ChunkMap/getUpdatingChunkIfPresent(long)/pos", "tail ChunkMap/getUpdatingChunkIfPresent(long)", """
                // Paper start - rewrite chunk system
                final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder holder = ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(pos);
                return holder == null ? null : holder.vanillaChunkHolder;
                // Paper end - rewrite chunk system
        """);
        source.replace("after ChunkMap/getVisibleChunkIfPresent(long)/pos", "tail ChunkMap/getVisibleChunkIfPresent(long)", """
                // Paper start - rewrite chunk system
                final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder holder = ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(pos);
                return holder == null ? null : holder.vanillaChunkHolder;
                // Paper end - rewrite chunk system
        """);
        source.replace("head ChunkMap/getChunkQueueLevel(long)", "tail ChunkMap/getChunkQueueLevel(long)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/getChunkRangeFuture(ChunkHolder, int, IntFunction<ChunkStatus>)", "tail ChunkMap/getChunkRangeFuture(ChunkHolder, int, IntFunction<ChunkStatus>)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("ChunkMap/debugFuturesAndCreateReportedException(IllegalStateException, String)/access updatingChunkMap", """
                ca.spottedleaf.moonrise.common.util.ChunkSystem.getUpdatingChunkHolders(this.level).forEach(consumer); // Paper
        """);
        source.replace("before ChunkMap/debugFuturesAndCreateReportedException(IllegalStateException, String)/access visibleChunkMap", "before ChunkMap/debugFuturesAndCreateReportedException(IllegalStateException, String)/crashreport", """
                ca.spottedleaf.moonrise.common.util.ChunkSystem.getVisibleChunkHolders(this.level).forEach(consumer); // Paper
        """);
        source.replace("head ChunkMap/prepareEntityTickingChunk(ChunkHolder)", "tail ChunkMap/prepareEntityTickingChunk(ChunkHolder)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("after ChunkMap/updateChunkScheduling(long, int, ChunkHolder, int)/k", "tail ChunkMap/updateChunkScheduling(long, int, ChunkHolder, int)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("before ChunkMap/close()/try", "tail ChunkMap/close()", """
                throw new UnsupportedOperationException("Use ServerChunkCache#close"); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/saveAllChunks(boolean)", "tail ChunkMap/saveAllChunks(boolean)", """
                ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getChunkTaskScheduler().chunkHolderManager.saveAllChunks(
                    flush, false, false
                );
        """);
        source.replace("head ChunkMap/hasWork()", "tail ChunkMap/hasWork()", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/processUnloads(BooleanSupplier)", "after ChunkMap/processUnloads(BooleanSupplier)/block [6/7]", """
                ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getChunkTaskScheduler().chunkHolderManager.processUnloads(); // Paper - rewrite chunk system
                ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getChunkTaskScheduler().chunkHolderManager.autoSave(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/scheduleUnload(long, ChunkHolder)", "tail ChunkMap/scheduleUnload(long, ChunkHolder)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/promoteChunkMap()", "tail ChunkMap/promoteChunkMap()", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/scheduleChunkLoad(ChunkPos)", "tail ChunkMap/scheduleChunkLoad(ChunkPos)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("after ChunkMap/acquireGeneration(long)/pos", "tail ChunkMap/acquireGeneration(long)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/releaseGeneration(GenerationChunkHolder)/block", "tail ChunkMap/releaseGeneration(GenerationChunkHolder)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("after ChunkMap/applyStep(GenerationChunkHolder, ChunkStep, StaticCache2D<GenerationChunkHolder>)/step", "tail ChunkMap/applyStep(GenerationChunkHolder, ChunkStep, StaticCache2D<GenerationChunkHolder>)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("after ChunkMap/scheduleGenerationTask(ChunkStatus, ChunkPos)/pos", "tail ChunkMap/scheduleGenerationTask(ChunkStatus, ChunkPos)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/runGenerationTask(ChunkGenerationTask)", "tail ChunkMap/runGenerationTask(ChunkGenerationTask)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/runGenerationTasks()/block", "tail ChunkMap/runGenerationTasks()", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/prepareTickingChunk(ChunkHolder)", "tail ChunkMap/prepareTickingChunk(ChunkHolder)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/onChunkReadyToSend(LevelChunk)", "after ChunkMap/onChunkReadyToSend(LevelChunk)/while_loop", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/prepareAccessibleChunk(ChunkHolder)", "tail ChunkMap/prepareAccessibleChunk(ChunkHolder)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/saveChunkIfNeeded(ChunkHolder)", "tail ChunkMap/saveChunkIfNeeded(ChunkHolder)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/save(ChunkAccess)", "tail ChunkMap/save(ChunkAccess)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/isExistingChunkFull(ChunkPos)", "tail ChunkMap/isExistingChunkFull(ChunkPos)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("before ChunkMap/setServerViewDistance(int)", "after ChunkMap/setServerViewDistance(int)/while_loop", """
            public void setServerViewDistance(int watchDistance) { // Paper - public
                // Paper start - rewrite chunk system
                final int clamped = Mth.clamp(watchDistance, 2, ca.spottedleaf.moonrise.common.util.MoonriseConstants.MAX_VIEW_DISTANCE);
                if (clamped == this.serverViewDistance) {
                    return;
        """);
        source.insert("tail ChunkMap/setServerViewDistance(int)", """
                this.serverViewDistance = clamped;
                ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getPlayerChunkLoader().setLoadDistance(this.serverViewDistance + 1);
                // Paper end - rewrite chunk system
        """);
        source.replace("before ChunkMap/getPlayerViewDistance(ServerPlayer)", "tail ChunkMap/getPlayerViewDistance(ServerPlayer)", """
            public int getPlayerViewDistance(ServerPlayer player) { // Paper - public
                return ca.spottedleaf.moonrise.common.util.ChunkSystem.getSendViewDistance(player); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/markChunkPendingToSend(ServerPlayer, ChunkPos)", "after ChunkMap/markChunkPendingToSend(ServerPlayer, ChunkPos)/if", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/markChunkPendingToSend(ServerPlayer, LevelChunk)", "tail ChunkMap/markChunkPendingToSend(ServerPlayer, LevelChunk)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/dropChunk(ServerPlayer, ChunkPos)", "tail ChunkMap/dropChunk(ServerPlayer, ChunkPos)", """
                // Paper - rewrite chunk system
        """);
        source.insert("after ChunkMap/dropChunk(ServerPlayer, ChunkPos)", """

            // Paper start - rewrite chunk system
            @Override
            public CompletableFuture<Optional<CompoundTag>> read(final ChunkPos pos) {
                if (!ca.spottedleaf.moonrise.patches.chunk_system.io.RegionFileIOThread.isRegionFileThread()) {
                    try {
                        return CompletableFuture.completedFuture(
                                Optional.ofNullable(
                                    ca.spottedleaf.moonrise.patches.chunk_system.io.RegionFileIOThread.loadData(
                                                this.level, pos.x, pos.z, ca.spottedleaf.moonrise.patches.chunk_system.io.RegionFileIOThread.RegionFileType.CHUNK_DATA,
                                                 ca.spottedleaf.moonrise.patches.chunk_system.io.RegionFileIOThread.getIOBlockingPriorityForCurrentThread()
                                        )
                                )
                        );
                    } catch (final Throwable thr) {
                        return CompletableFuture.failedFuture(thr);
                    }
                }
                return super.read(pos);
            }

            @Override
            public CompletableFuture<Void> write(final ChunkPos pos, final CompoundTag tag) {
                if (!ca.spottedleaf.moonrise.patches.chunk_system.io.RegionFileIOThread.isRegionFileThread()) {
                    ca.spottedleaf.moonrise.patches.chunk_system.io.RegionFileIOThread.scheduleSave(
                        this.level, pos.x, pos.z, tag,
                        ca.spottedleaf.moonrise.patches.chunk_system.io.RegionFileIOThread.RegionFileType.CHUNK_DATA);
                    return null;
                }
                super.write(pos, tag);
                return null;
            }

            @Override
            public void flushWorker() {
                ca.spottedleaf.moonrise.patches.chunk_system.io.RegionFileIOThread.flush();
            }
            // Paper end - rewrite chunk system
        """);
        source.replace("head ChunkMap/size()", "tail ChunkMap/size()", """
                return ca.spottedleaf.moonrise.common.util.ChunkSystem.getVisibleChunkHolderCount(this.level); // Paper
        """);
        source.replace("head ChunkMap/getChunks()", "tail ChunkMap/getChunks()", """
                return Iterables.unmodifiableIterable(ca.spottedleaf.moonrise.common.util.ChunkSystem.getVisibleChunkHolders(this.level)); // Paper
        """);
        source.replace("after ChunkMap/dumpChunks(Writer)/tickingtracker", "after ChunkMap/dumpChunks(Writer)/call iterator", """
                Iterator<ChunkHolder> objectbidirectionaliterator = ca.spottedleaf.moonrise.common.util.ChunkSystem.getVisibleChunkHolders(this.level).iterator(); // Paper
        """);
        source.replace("before ChunkMap/dumpChunks(Writer)/entry", "after ChunkMap/dumpChunks(Writer)/i", """
                    ChunkHolder playerchunk = objectbidirectionaliterator.next(); // Paper
                    long i = playerchunk.pos.toLong(); // Paper
        """);
        source.replace("after ChunkMap/dumpChunks(Writer)/new ChunkPos", "before ChunkMap/dumpChunks(Writer)/optional", """
                    // Paper - move up
        """);
        source.replace("before ChunkMap/upgradeChunkTag(CompoundTag, ChunkPos)", "head ChunkMap/upgradeChunkTag(CompoundTag, ChunkPos)", """
            public CompoundTag upgradeChunkTag(CompoundTag nbttagcompound, ChunkPos chunkcoordintpair) { // Paper - public
        """);
        source.replace("before ChunkMap/anyPlayerCloseEnoughForSpawning(ChunkPos)", "head ChunkMap/anyPlayerCloseEnoughForSpawning(ChunkPos)", """
            public boolean anyPlayerCloseEnoughForSpawning(ChunkPos pos) { // Paper - public
        """);
        source.replace("ChunkMap/anyPlayerCloseEnoughForSpawning(ChunkPos, boolean)/call pow", """
                final int finalChunkRange = chunkRange; // Paper for lambda below
                //double blockRange = (reducedRange) ? Math.pow(chunkRange << 4, 2) : 16384.0D; // Paper - use from event
                double blockRange = 16384.0D; // Paper
        """);
        source.insert("after ChunkMap/anyPlayerCloseEnoughForSpawning(ChunkPos, boolean)/call next", """
                        // Paper start - PlayerNaturallySpawnCreaturesEvent
                        com.destroystokyo.paper.event.entity.PlayerNaturallySpawnCreaturesEvent event;
                        blockRange = 16384.0D;
                        if (reducedRange) {
                            event = entityplayer.playerNaturallySpawnedEvent;
                            if (event == null || event.isCancelled()) return false;
                            blockRange = (double) ((event.getSpawnRadius() << 4) * (event.getSpawnRadius() << 4));
                        }
                        // Paper end - PlayerNaturallySpawnCreaturesEvent
        """);
        source.insert("after ChunkMap/updatePlayerStatus(ServerPlayer, boolean)/call of", """
                        ((ca.spottedleaf.moonrise.patches.chunk_tick_iteration.ChunkTickDistanceManager)this.distanceManager).moonrise$addPlayer(player, SectionPos.of(player)); // Paper - chunk tick iteration optimisation
        """);
        source.replace("after ChunkMap/updatePlayerStatus(ServerPlayer, boolean)/call setChunkTrackingView", "after ChunkMap/updatePlayerStatus(ServerPlayer, boolean)/call updateChunkTracking", """
                    ca.spottedleaf.moonrise.common.util.ChunkSystem.addPlayerToDistanceMaps(this.level, player); // Paper - rewrite chunk system
        """);
        source.insert("after ChunkMap/updatePlayerStatus(ServerPlayer, boolean)/use sectionposition", """
                        ((ca.spottedleaf.moonrise.patches.chunk_tick_iteration.ChunkTickDistanceManager)this.distanceManager).moonrise$removePlayer(player, SectionPos.of(player)); // Paper - chunk tick iteration optimisation
        """);
        source.replace("ChunkMap/updatePlayerStatus(ServerPlayer, boolean)/call applyChunkTrackingView", """
                    ca.spottedleaf.moonrise.common.util.ChunkSystem.removePlayerFromDistanceMaps(this.level, player); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/move(ServerPlayer)", "after ChunkMap/move(ServerPlayer)/while_loop", """
                // Paper - optimise entity tracker
        """);
        source.insert("after ChunkMap/move(ServerPlayer)/call updatePlayerPos", """
                    ((ca.spottedleaf.moonrise.patches.chunk_tick_iteration.ChunkTickDistanceManager)this.distanceManager).moonrise$updatePlayer(player, sectionposition, sectionposition1, flag, flag1); // Paper - chunk tick iteration optimisation
        """);
        source.replace("ChunkMap/move(ServerPlayer)/call updateChunkTracking", """
                    // Paper - rewrite chunk system
        """);
        source.insert("tail ChunkMap/move(ServerPlayer)", """
                ca.spottedleaf.moonrise.common.util.ChunkSystem.updateMaps(this.level, player); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/updateChunkTracking(ServerPlayer)", "tail ChunkMap/updateChunkTracking(ServerPlayer)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/applyChunkTrackingView(ServerPlayer, ChunkTrackingView)", "tail ChunkMap/applyChunkTrackingView(ServerPlayer, ChunkTrackingView)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("before ChunkMap/getPlayers(ChunkPos, boolean)/set", "after ChunkMap/getPlayers(ChunkPos, boolean)/if", """
                // Paper start - rewrite chunk system
                final ChunkHolder holder = this.getVisibleChunkIfPresent(chunkPos.toLong());
                if (holder == null) {
                    return new ArrayList<>();
                } else {
                    return ((ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkSystemChunkHolder)holder).moonrise$getPlayers(onlyOnWatchDistanceEdge);
        """);
        source.replace("after ChunkMap/getPlayers(ChunkPos, boolean)/while_loop", "tail ChunkMap/getPlayers(ChunkPos, boolean)", """
                // Paper end - rewrite chunk system
        """);
        source.insert("after ChunkMap/addEntity(Entity)/call catchOp", """
                // Paper start - ignore and warn about illegal addEntity calls instead of crashing server
                if (!entity.valid || entity.level() != this.level || this.entityMap.containsKey(entity.getId())) {
                    LOGGER.error("Illegal ChunkMap::addEntity for world " + this.level.getWorld().getName()
                        + ": " + entity  + (this.entityMap.containsKey(entity.getId()) ? " ALREADY CONTAINED (This would have crashed your server)" : ""), new Throwable());
                    return;
                }
                // Paper end - ignore and warn about illegal addEntity calls instead of crashing server
                if (entity instanceof ServerPlayer && ((ServerPlayer) entity).supressTrackerForLogin) return; // Paper - Fire PlayerJoinEvent when Player is actually ready; Delay adding to tracker until after list packets
        """);
        source.insert("after ChunkMap/addEntity(Entity)/call put", """
                            // Paper start - optimise entity tracker
                            if (((ca.spottedleaf.moonrise.patches.entity_tracker.EntityTrackerEntity)entity).moonrise$getTrackedEntity() != null) {
                                throw new IllegalStateException("Entity is already tracked");
                            }
                            ((ca.spottedleaf.moonrise.patches.entity_tracker.EntityTrackerEntity)entity).moonrise$setTrackedEntity(playerchunkmap_entitytracker);
                            // Paper end - optimise entity tracker
        """);
        source.insert("tail ChunkMap/removeEntity(Entity)", """
                ((ca.spottedleaf.moonrise.patches.entity_tracker.EntityTrackerEntity)entity).moonrise$setTrackedEntity(null); // Paper - optimise entity tracker
        """);
        source.insert("before ChunkMap/tick()", """
            // Paper start - optimise entity tracker
            private void newTrackerTick() {
                final ca.spottedleaf.moonrise.common.misc.NearbyPlayers nearbyPlayers = ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getNearbyPlayers();
                final ca.spottedleaf.moonrise.patches.chunk_system.level.entity.server.ServerEntityLookup entityLookup = (ca.spottedleaf.moonrise.patches.chunk_system.level.entity.server.ServerEntityLookup)((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getEntityLookup();;

                final ca.spottedleaf.moonrise.common.list.ReferenceList<net.minecraft.world.entity.Entity> trackerEntities = entityLookup.trackerEntities;
                final Entity[] trackerEntitiesRaw = trackerEntities.getRawDataUnchecked();
                for (int i = 0, len = trackerEntities.size(); i < len; ++i) {
                    final Entity entity = trackerEntitiesRaw[i];
                    final ChunkMap.TrackedEntity tracker = ((ca.spottedleaf.moonrise.patches.entity_tracker.EntityTrackerEntity)entity).moonrise$getTrackedEntity();
                    if (tracker == null) {
                        continue;
                    }
                    ((ca.spottedleaf.moonrise.patches.entity_tracker.EntityTrackerTrackedEntity)tracker).moonrise$tick(nearbyPlayers.getChunk(entity.chunkPosition()));
                    tracker.serverEntity.sendChanges();
                }

                // process unloads
                final ca.spottedleaf.moonrise.common.list.ReferenceList<net.minecraft.world.entity.Entity> unloadedEntities = entityLookup.trackerUnloadedEntities;
                final Entity[] unloadedEntitiesRaw = java.util.Arrays.copyOf(unloadedEntities.getRawDataUnchecked(), unloadedEntities.size());
                unloadedEntities.clear();

                for (final Entity entity : unloadedEntitiesRaw) {
                    final ChunkMap.TrackedEntity tracker = ((ca.spottedleaf.moonrise.patches.entity_tracker.EntityTrackerEntity)entity).moonrise$getTrackedEntity();
                    if (tracker == null) {
                        continue;
                    }
                    ((ca.spottedleaf.moonrise.patches.entity_tracker.EntityTrackerTrackedEntity)tracker).moonrise$clearPlayers();
                }
            }
            // Paper end - optimise entity tracker

        """);
        source.replace("head ChunkMap/tick()", "after ChunkMap/tick()/call updateChunkTracking", """
                // Paper start - optimise entity tracker
                if (true) {
                    this.newTrackerTick();
                    return;
        """);
        source.insert("after ChunkMap/tick()/block [2/8]", """
                // Paper end - optimise entity tracker
                // Paper - rewrite chunk system
        """);
        source.insert("after ChunkMap/tick()/objectiterator", """
                level.timings.tracker1.startTiming(); // Paper
        """);
        source.insert("after ChunkMap/tick()/block [3/8]", """
                level.timings.tracker1.stopTiming(); // Paper
        """);
        source.insert("before ChunkMap/tick()/block [8/8]", """
                    level.timings.tracker2.startTiming(); // Paper
        """);
        source.insert("tail ChunkMap/tick()/block [7/8]", """
                    level.timings.tracker2.stopTiming(); // Paper
        """);
        source.replace("head ChunkMap/waitForLightBeforeSending(ChunkPos, int)", "tail ChunkMap/waitForLightBeforeSending(ChunkPos, int)", """
                // Paper - rewrite chunk system
        """);
        source.replace("before ChunkMap/ChunkDistanceManager", "head ChunkMap/ChunkDistanceManager", """
            public class ChunkDistanceManager extends DistanceManager implements ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkSystemDistanceManager { // Paper - public // Paper - rewrite chunk system
        """);
        source.insert("before ChunkMap/ChunkDistanceManager/isChunkToRemove(long)", """
                // Paper start - rewrite chunk system
                @Override
                public final ChunkMap moonrise$getChunkMap() {
                    return ChunkMap.this;
                }
                // Paper end - rewrite chunk system

        """);
        source.replace("after ChunkMap/ChunkDistanceManager/isChunkToRemove(long)/pos", "tail ChunkMap/ChunkDistanceManager/isChunkToRemove(long)", """
                    throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("before ChunkMap/TrackedEntity", "head ChunkMap/TrackedEntity", """
            public class TrackedEntity implements ca.spottedleaf.moonrise.patches.entity_tracker.EntityTrackerTrackedEntity { // Paper - optimise entity tracker
        """);
        source.replace("ChunkMap/TrackedEntity/seenBy", """
                public final Set<ServerPlayerConnection> seenBy = new it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet<>(); // Paper - Perf: optimise map impl

                // Paper start - optimise entity tracker
                private long lastChunkUpdate = -1L;
                private ca.spottedleaf.moonrise.common.misc.NearbyPlayers.TrackedChunk lastTrackedChunk;

                @Override
                public final void moonrise$tick(final ca.spottedleaf.moonrise.common.misc.NearbyPlayers.TrackedChunk chunk) {
                    if (chunk == null) {
                        this.moonrise$clearPlayers();
                        return;
                    }

                    final ca.spottedleaf.moonrise.common.list.ReferenceList<ServerPlayer> players = chunk.getPlayers(ca.spottedleaf.moonrise.common.misc.NearbyPlayers.NearbyMapType.VIEW_DISTANCE);

                    if (players == null) {
                        this.moonrise$clearPlayers();
                        return;
                    }

                    final long lastChunkUpdate = this.lastChunkUpdate;
                    final long currChunkUpdate = chunk.getUpdateCount();
                    final ca.spottedleaf.moonrise.common.misc.NearbyPlayers.TrackedChunk lastTrackedChunk = this.lastTrackedChunk;
                    this.lastChunkUpdate = currChunkUpdate;
                    this.lastTrackedChunk = chunk;

                    final ServerPlayer[] playersRaw = players.getRawDataUnchecked();

                    for (int i = 0, len = players.size(); i < len; ++i) {
                        final ServerPlayer player = playersRaw[i];
                        this.updatePlayer(player);
                    }

                    if (lastChunkUpdate != currChunkUpdate || lastTrackedChunk != chunk) {
                        // need to purge any players possible not in the chunk list
                        for (final ServerPlayerConnection conn : new java.util.ArrayList<>(this.seenBy)) {
                            final ServerPlayer player = conn.getPlayer();
                            if (!players.contains(player)) {
                                this.removePlayer(player);
                            }
                        }
                    }
                }

                @Override
                public final void moonrise$removeNonTickThreadPlayers() {
                    boolean foundToRemove = false;
                    for (final ServerPlayerConnection conn : this.seenBy) {
                        if (!ca.spottedleaf.moonrise.common.util.TickThread.isTickThreadFor(conn.getPlayer())) {
                            foundToRemove = true;
                            break;
                        }
                    }

                    if (!foundToRemove) {
                        return;
                    }

                    for (final ServerPlayerConnection conn : new java.util.ArrayList<>(this.seenBy)) {
                        ServerPlayer player = conn.getPlayer();
                        if (!ca.spottedleaf.moonrise.common.util.TickThread.isTickThreadFor(player)) {
                            this.removePlayer(player);
                        }
                    }
                }

                @Override
                public final void moonrise$clearPlayers() {
                    this.lastChunkUpdate = -1;
                    this.lastTrackedChunk = null;
                    if (this.seenBy.isEmpty()) {
                        return;
                    }
                    for (final ServerPlayerConnection conn : new java.util.ArrayList<>(this.seenBy)) {
                        ServerPlayer player = conn.getPlayer();
                        this.removePlayer(player);
                    }
                }
                // Paper end - optimise entity tracker
        """);
        source.replace("before ChunkMap/TrackedEntity/updatePlayer(ServerPlayer)/vec3d", "before ChunkMap/TrackedEntity/updatePlayer(ServerPlayer)/i", """
                        // Paper start - remove allocation of Vec3D here
                        // Vec3 vec3d = player.position().subtract(this.entity.position());
                        double vec3d_dx = player.getX() - this.entity.getX();
                        double vec3d_dz = player.getZ() - this.entity.getZ();
                        // Paper end - remove allocation of Vec3D here
        """);
        source.replace("after ChunkMap/TrackedEntity/updatePlayer(ServerPlayer)/d0", "after ChunkMap/TrackedEntity/updatePlayer(ServerPlayer)/d1", """
                        double d1 = vec3d_dx * vec3d_dx + vec3d_dz * vec3d_dz; // Paper
        """);
        source.replace("after ChunkMap/TrackedEntity/updatePlayer(ServerPlayer)/d2", "after ChunkMap/TrackedEntity/updatePlayer(ServerPlayer)/flag", """
                        // Paper start - Configurable entity tracking range by Y
                        boolean flag = d1 <= d2;
                        if (flag && level.paperConfig().entities.trackingRangeY.enabled) {
                            double rangeY = level.paperConfig().entities.trackingRangeY.get(this.entity, -1);
                            if (rangeY != -1) {
                                double vec3d_dy = player.getY() - this.entity.getY();
                                flag = vec3d_dy * vec3d_dy <= rangeY * rangeY;
                            }
                        }
                        flag = flag && this.entity.broadcastToPlayer(player) && ChunkMap.this.isChunkTracked(player, this.entity.chunkPosition().x, this.entity.chunkPosition().z);
                        // Paper end - Configurable entity tracking range by Y
        """);
        source.replace("ChunkMap/TrackedEntity/updatePlayer(ServerPlayer)/call canSee", """
                        if (flag && !player.getBukkitEntity().canSee(this.entity.getBukkitEntity())) { // Paper - only consider hits
        """);
        source.insert("after ChunkMap/TrackedEntity/updatePlayer(ServerPlayer)/call add", """
                                // Paper start - entity tracking events
                                if (io.papermc.paper.event.player.PlayerTrackEntityEvent.getHandlerList().getRegisteredListeners().length == 0 || new io.papermc.paper.event.player.PlayerTrackEntityEvent(player.getBukkitEntity(), this.entity.getBukkitEntity()).callEvent()) {
        """);
        source.insert("after ChunkMap/TrackedEntity/updatePlayer(ServerPlayer)/call addPairing", """
                                }
                                // Paper end - entity tracking events
                                this.serverEntity.onPlayerAdd(); // Paper - fix desync when a player is added to the tracker
        """);
        source.insert("after ChunkMap/TrackedEntity/getEffectiveRange()/j", """
                        j = org.spigotmc.TrackingRange.getEntityTrackingRange(entity, j); // Paper
        """);
    }
}
