package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerChunkCache implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ServerChunkCache/CHUNK_STATUSES", """
            public static final org.slf4j.Logger LOGGER = com.mojang.logging.LogUtils.getLogger(); // Paper
        """);
        source.insert("after ServerChunkCache/lastSpawnState", """
            // Paper start
            public final io.papermc.paper.util.maplist.IteratorSafeOrderedReferenceSet<LevelChunk> tickingChunks = new io.papermc.paper.util.maplist.IteratorSafeOrderedReferenceSet<>(4096, 0.75f, 4096, 0.15, true);
            public final io.papermc.paper.util.maplist.IteratorSafeOrderedReferenceSet<LevelChunk> entityTickingChunks = new io.papermc.paper.util.maplist.IteratorSafeOrderedReferenceSet<>(4096, 0.75f, 4096, 0.15, true);
            final com.destroystokyo.paper.util.concurrent.WeakSeqLock loadedChunkMapSeqLock = new com.destroystokyo.paper.util.concurrent.WeakSeqLock();
            final it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap<LevelChunk> loadedChunkMap = new it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap<>(8192, 0.5f);
            final java.util.concurrent.atomic.AtomicLong chunkFutureAwaitCounter = new java.util.concurrent.atomic.AtomicLong(); // Paper - chunk system rewrite
            private final LevelChunk[] lastLoadedChunks = new LevelChunk[4 * 4];
            // Paper end
        """);
        source.replace("after ServerChunkCache/isChunkLoaded(int, int)", "before ServerChunkCache/getLightEngine()", """
            // CraftBukkit end
            // Paper start
            private static int getChunkCacheKey(int x, int z) {
                return x & 3 | ((z & 3) << 2);
            }

            public void addLoadedChunk(LevelChunk chunk) {
                this.loadedChunkMapSeqLock.acquireWrite();
                try {
                    this.loadedChunkMap.put(chunk.coordinateKey, chunk);
                } finally {
                    this.loadedChunkMapSeqLock.releaseWrite();
                }

                // rewrite cache if we have to
                // we do this since we also cache null chunks
                int cacheKey = getChunkCacheKey(chunk.locX, chunk.locZ);

                this.lastLoadedChunks[cacheKey] = chunk;
            }

            public void removeLoadedChunk(LevelChunk chunk) {
                this.loadedChunkMapSeqLock.acquireWrite();
                try {
                    this.loadedChunkMap.remove(chunk.coordinateKey);
                } finally {
                    this.loadedChunkMapSeqLock.releaseWrite();
                }

                // rewrite cache if we have to
                // we do this since we also cache null chunks
                int cacheKey = getChunkCacheKey(chunk.locX, chunk.locZ);

                LevelChunk cachedChunk = this.lastLoadedChunks[cacheKey];
                if (cachedChunk != null && cachedChunk.coordinateKey == chunk.coordinateKey) {
                    this.lastLoadedChunks[cacheKey] = null;
                }
            }

            public final LevelChunk getChunkAtIfLoadedMainThread(int x, int z) {
                int cacheKey = getChunkCacheKey(x, z);

                LevelChunk cachedChunk = this.lastLoadedChunks[cacheKey];
                if (cachedChunk != null && cachedChunk.locX == x & cachedChunk.locZ == z) {
                    return cachedChunk;
                }

                long chunkKey = ChunkPos.asLong(x, z);

                cachedChunk = this.loadedChunkMap.get(chunkKey);
                // Skipping a null check to avoid extra instructions to improve inline capability
                this.lastLoadedChunks[cacheKey] = cachedChunk;
                return cachedChunk;
            }

            public final LevelChunk getChunkAtIfLoadedMainThreadNoCache(int x, int z) {
                return this.loadedChunkMap.get(ChunkPos.asLong(x, z));
            }

            @Nullable
            public ChunkAccess getChunkAtImmediately(int x, int z) {
                ChunkHolder holder = this.chunkMap.getVisibleChunkIfPresent(ChunkPos.asLong(x, z));
                if (holder == null) {
                    return null;
                }

                return holder.getLastAvailable();
            }

            public <T> void addTicketAtLevel(TicketType<T> ticketType, ChunkPos chunkPos, int ticketLevel, T identifier) {
                this.distanceManager.addTicket(ticketType, chunkPos, ticketLevel, identifier);
            }

            public <T> void removeTicketAtLevel(TicketType<T> ticketType, ChunkPos chunkPos, int ticketLevel, T identifier) {
                this.distanceManager.removeTicket(ticketType, chunkPos, ticketLevel, identifier);
            }

            // "real" get chunk if loaded
            // Note: Partially copied from the getChunkAt method below
            @Nullable
            public LevelChunk getChunkAtIfCachedImmediately(int x, int z) {
                long k = ChunkPos.asLong(x, z);

                // Note: Bypass cache since we need to check ticket level, and to make this MT-Safe

                ChunkHolder playerChunk = this.getVisibleChunkIfPresent(k);
                if (playerChunk == null) {
                    return null;
                }

                return playerChunk.getFullChunkNowUnchecked();
            }

            @Nullable
            public LevelChunk getChunkAtIfLoadedImmediately(int x, int z) {
                long k = ChunkPos.asLong(x, z);

                if (io.papermc.paper.util.TickThread.isTickThread()) { // Paper - rewrite chunk system
                    return this.getChunkAtIfLoadedMainThread(x, z);
                }

                LevelChunk ret = null;
                long readlock;
                do {
                    readlock = this.loadedChunkMapSeqLock.acquireRead();
                    try {
                        ret = this.loadedChunkMap.get(k);
                    } catch (Throwable thr) {
                        if (thr instanceof ThreadDeath) {
                            throw (ThreadDeath)thr;
                        }
                        // re-try, this means a CME occurred...
                        continue;
                    }
                } while (!this.loadedChunkMapSeqLock.tryReleaseRead(readlock));

                return ret;
            }
            // Paper end

        """);
        source.replace("after ServerChunkCache/getChunk(int, int, ChunkStatus, boolean)/x", "before ServerChunkCache/getChunk(int, int, ChunkStatus, boolean)/call supplyAsync", """
                final int x1 = x; final int z1 = z; // Paper - conflict on variable change
                if (!io.papermc.paper.util.TickThread.isTickThread()) { // Paper - rewrite chunk system
        """);
        source.insert("before ServerChunkCache/getChunk(int, int, ChunkStatus, boolean)/call getProfiler", """
                    // Paper start - Perf: Optimise getChunkAt calls for loaded chunks
                    LevelChunk ifLoaded = this.getChunkAtIfLoadedMainThread(x, z);
                    if (ifLoaded != null) {
                        return ifLoaded;
                    }
                    // Paper end - Perf: Optimise getChunkAt calls for loaded chunks
        """);
        source.replace("before ServerChunkCache/getChunk(int, int, ChunkStatus, boolean)/l", "after ServerChunkCache/getChunk(int, int, ChunkStatus, boolean)/for_loop", """
                    // Paper - rewrite chunk system - there are no correct callbacks to remove items from cache in the new chunk system
        """);
        source.replace("before ServerChunkCache/getChunk(int, int, ChunkStatus, boolean)/call startTiming", "after ServerChunkCache/getChunk(int, int, ChunkStatus, boolean)/completablefuture", """
                    CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>> completablefuture = this.getChunkFutureMainThread(x, z, leastStatus, create, true); // Paper
        """);
        source.insert("before ServerChunkCache/getChunk(int, int, ChunkStatus, boolean)/member_reference", """
                    if (!completablefuture.isDone()) { // Paper
                        io.papermc.paper.chunk.system.scheduling.ChunkTaskScheduler.pushChunkWait(this.level, x1, z1); // Paper - rewrite chunk system
                        com.destroystokyo.paper.io.SyncLoadFinder.logSyncLoad(this.level, x, z); // Paper - Add debug for sync chunk loads
                        this.level.timings.syncChunkLoad.startTiming(); // Paper
        """);
        source.replace("after ServerChunkCache/getChunk(int, int, ChunkStatus, boolean)/member_reference", "before ServerChunkCache/getChunk(int, int, ChunkStatus, boolean)/call map", """
                        io.papermc.paper.chunk.system.scheduling.ChunkTaskScheduler.popChunkWait(); // Paper - rewrite chunk system
                        this.level.timings.syncChunkLoad.stopTiming(); // Paper
                    } // Paper
        """);
        source.replace("after ServerChunkCache/getChunkNow(int, int)/chunkX", "after ServerChunkCache/getChunkNow(int, int)/call currentThread", """
                if (!io.papermc.paper.util.TickThread.isTickThread()) { // Paper - rewrite chunk system
        """);
        source.replace("before ServerChunkCache/getChunkNow(int, int)/string_literal", "after ServerChunkCache/getChunkNow(int, int)/if [3/6]", """
                    return this.getChunkAtIfLoadedMainThread(chunkX, chunkZ); // Paper - Perf: Optimise getChunkAt calls for loaded chunks
        """);
        source.replace("head ServerChunkCache/getChunkFuture(int, int, ChunkStatus, boolean)", "after ServerChunkCache/getChunkFuture(int, int, ChunkStatus, boolean)/flag1", """
                boolean flag1 = io.papermc.paper.util.TickThread.isTickThread(); // Paper - rewrite chunk system
        """);
        source.replace("head ServerChunkCache/getChunkFutureMainThread(int, int, ChunkStatus, boolean)", "after ServerChunkCache/getChunkFutureMainThread(int, int, ChunkStatus, boolean)/playerchunk", """
                // Paper start - add isUrgent - old sig left in place for dirty nms plugins
                return getChunkFutureMainThread(chunkX, chunkZ, leastStatus, create, false);
            }
            private CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>> getChunkFutureMainThread(int chunkX, int chunkZ, ChunkStatus leastStatus, boolean create, boolean isUrgent) {
                // Paper start - rewrite chunk system
                io.papermc.paper.util.TickThread.ensureTickThread(this.level, chunkX, chunkZ, "Scheduling chunk load off-main");
                int minLevel = ChunkLevel.byStatus(leastStatus);
                io.papermc.paper.chunk.system.scheduling.NewChunkHolder chunkHolder = this.level.chunkTaskScheduler.chunkHolderManager.getChunkHolder(chunkX, chunkZ);
        """);
        source.replace("after ServerChunkCache/getChunkFutureMainThread(int, int, ChunkStatus, boolean)/playerchunk", "after ServerChunkCache/getChunkFutureMainThread(int, int, ChunkStatus, boolean)/call getProfiler", """

                boolean needsFullScheduling = leastStatus == ChunkStatus.FULL && (chunkHolder == null || !chunkHolder.getChunkStatus().isOrAfter(FullChunkStatus.FULL));
        """);
        source.replace("before ServerChunkCache/getChunkFutureMainThread(int, int, ChunkStatus, boolean)/call push", "after ServerChunkCache/getChunkFutureMainThread(int, int, ChunkStatus, boolean)/if [3/4]", """
                if ((chunkHolder == null || chunkHolder.getTicketLevel() > minLevel || needsFullScheduling) && !create) {
                    return ChunkHolder.UNLOADED_CHUNK_FUTURE;
        """);
        source.replace("before ServerChunkCache/getChunkFutureMainThread(int, int, ChunkStatus, boolean)/return", "tail ServerChunkCache/getChunkFutureMainThread(int, int, ChunkStatus, boolean)", """
                io.papermc.paper.chunk.system.scheduling.NewChunkHolder.ChunkCompletion chunkCompletion = chunkHolder == null ? null : chunkHolder.getLastChunkCompletion();
                if (needsFullScheduling || chunkCompletion == null || !chunkCompletion.genStatus().isOrAfter(leastStatus)) {
                    // schedule
                    CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>> ret = new CompletableFuture<>();
                    Consumer<ChunkAccess> complete = (ChunkAccess chunk) -> {
                        if (chunk == null) {
                            ret.complete(Either.right(ChunkHolder.ChunkLoadingFailure.UNLOADED));
                        } else {
                            ret.complete(Either.left(chunk));
                        }
                    };

                    this.level.chunkTaskScheduler.scheduleChunkLoad(
                        chunkX, chunkZ, leastStatus, true,
                        isUrgent ? ca.spottedleaf.concurrentutil.executor.standard.PrioritisedExecutor.Priority.BLOCKING : ca.spottedleaf.concurrentutil.executor.standard.PrioritisedExecutor.Priority.NORMAL,
                        complete
                    );

                    return ret;
                } else {
                    // can return now
                    return CompletableFuture.completedFuture(Either.left(chunkCompletion.chunk()));
                }
                // Paper end - rewrite chunk system
        """);
        source.replace("ServerChunkCache/chunkAbsent(ChunkHolder, int)", """
            // Paper - rewrite chunk system
        """);
        source.replace("after ServerChunkCache/hasChunk(int, int)/x", "tail ServerChunkCache/hasChunk(int, int)", """
                return this.getChunkAtIfLoadedImmediately(x, z) != null; // Paper - rewrite chunk system
        """);
        source.replace("before ServerChunkCache/getChunkForLighting(int, int)/l", "after ServerChunkCache/getChunkForLighting(int, int)/prefix_decrement", """
                    // Paper start - rewrite chunk system
                    ChunkStatus status = playerchunk.getChunkHolderStatus();
                    if (status != null && !status.isOrAfter(ChunkStatus.LIGHT.getParent())) {
                        return null;
        """);
        source.insert("after ServerChunkCache/getChunkForLighting(int, int)/while_loop", """
                    return playerchunk.getAvailableChunkNow();
                    // Paper end - rewrite chunk system
        """);
        source.replace("before ServerChunkCache/runDistanceManagerUpdates()", "tail ServerChunkCache/runDistanceManagerUpdates()", """
            public boolean runDistanceManagerUpdates() { // Paper - public
                return this.level.chunkTaskScheduler.chunkHolderManager.processTicketUpdates(); // Paper - rewrite chunk system
        """);
        source.insert("before ServerChunkCache/isPositionTicking(long)", """
            // Paper start
            public boolean isPositionTicking(Entity entity) {
                return this.isPositionTicking(ChunkPos.asLong(net.minecraft.util.Mth.floor(entity.getX()) >> 4, net.minecraft.util.Mth.floor(entity.getZ()) >> 4));
            }
            // Paper end

        """);
        source.replace("head ServerChunkCache/isPositionTicking(long)", "tail ServerChunkCache/isPositionTicking(long)", """
                // Paper start - replace player chunk loader system
                ChunkHolder holder = this.chunkMap.getVisibleChunkIfPresent(pos);
                return holder != null && holder.isTickingReady();
                // Paper end - replace player chunk loader system
        """);
        source.insert("before ServerChunkCache/save(boolean)/call saveAllChunks", """
                try (co.aikar.timings.Timing timed = level.timings.chunkSaveData.startTiming()) { // Paper - Timings
        """);
        source.insert("tail ServerChunkCache/save(boolean)", """
                } // Paper - Timings
        """);
        source.insert("after ServerChunkCache/save(boolean)", """

            // Paper start - Incremental chunk and player saving; duplicate save, but call incremental
            public void saveIncrementally() {
                this.runDistanceManagerUpdates();
                try (co.aikar.timings.Timing timed = level.timings.chunkSaveData.startTiming()) { // Paper - Timings
                    this.chunkMap.saveIncrementally();
                } // Paper - Timings
            }
            // Paper end - Incremental chunk and player saving
        """);
        source.replace("before ServerChunkCache/close(boolean)", "after ServerChunkCache/close(boolean)/call save", """
            public void close(boolean save) { // Paper - rewrite chunk system
                this.level.chunkTaskScheduler.chunkHolderManager.close(save, true); // Paper - rewrite chunk system
                // Paper start - Write SavedData IO async
                try {
                    this.dataStorage.close();
                } catch (IOException exception) {
                    LOGGER.error("Failed to close persistent world data", exception);
        """);
        source.replace("after ServerChunkCache/close(boolean)/if", "tail ServerChunkCache/close(boolean)", """
                // Paper end - Write SavedData IO async
        """);
        source.insert("head ServerChunkCache/purgeUnload()", """
                if (true) return; // Paper - tickets will be removed later, this behavior isn't really well accounted for by the chunk system
        """);
        source.insert("after ServerChunkCache/tick(BooleanSupplier, boolean)/parenthesized", """
                    this.level.timings.chunks.startTiming(); // Paper - timings
                    this.chunkMap.level.playerChunkLoader.tick(); // Paper - replace player chunk loader - this is mostly required to account for view distance changes
        """);
        source.replace("after ServerChunkCache/tick(BooleanSupplier, boolean)/call tickChunks", "before ServerChunkCache/tick(BooleanSupplier, boolean)/call tick [1/2]", """
                    this.level.timings.chunks.stopTiming(); // Paper - timings
        """);
        source.replace("after ServerChunkCache/tick(BooleanSupplier, boolean)/call tick [1/2]", "tail ServerChunkCache/tick(BooleanSupplier, boolean)/block [2/2]", "");
        source.replace("before ServerChunkCache/tickChunks()/list", "after ServerChunkCache/tickChunks()/iterator", """
                    // Paper - optimise chunk tick iteration
                    if (this.level.getServer().tickRateManager().runsNormally()) this.level.timings.chunkTicks.startTiming(); // Paper
        """);
        source.replace("ServerChunkCache/tickChunks()/block [3/11]", """
                    // Paper - optimise chunk tick iteration
        """);
        source.insert("before ServerChunkCache/tickChunks()/k", """
                        this.level.timings.countNaturalMobs.startTiming(); // Paper - timings
        """);
        source.replace("after ServerChunkCache/tickChunks()/k", "after ServerChunkCache/tickChunks()/call createState", """
                        // Paper start - Optional per player mob spawns
                        int naturalSpawnChunkCount = k;
                        NaturalSpawner.SpawnState spawnercreature_d; // moved down
                        if ((this.spawnFriendlies || this.spawnEnemies) && this.level.paperConfig().entities.spawning.perPlayerMobSpawns) { // don't count mobs when animals and monsters are disabled
                            // re-set mob counts
                            for (ServerPlayer player : this.level.players) {
                                // Paper start - per player mob spawning backoff
                                for (int ii = 0; ii < ServerPlayer.MOBCATEGORY_TOTAL_ENUMS; ii++) {
                                    player.mobCounts[ii] = 0;

                                    int newBackoff = player.mobBackoffCounts[ii] - 1; // TODO make configurable bleed // TODO use nonlinear algorithm?
                                    if (newBackoff < 0) {
                                        newBackoff = 0;
                                    }
                                    player.mobBackoffCounts[ii] = newBackoff;
                                }
                                // Paper end - per player mob spawning backoff
                            }
                            spawnercreature_d = NaturalSpawner.createState(naturalSpawnChunkCount, this.level.getAllEntities(), this::getFullChunk, null, true);
                        } else {
                            spawnercreature_d = NaturalSpawner.createState(naturalSpawnChunkCount, this.level.getAllEntities(), this::getFullChunk, !this.level.paperConfig().entities.spawning.perPlayerMobSpawns ? new LocalMobCapCalculator(this.chunkMap) : null, false);
                        }
                        // Paper end - Optional per player mob spawns
                        this.level.timings.countNaturalMobs.stopTiming(); // Paper - timings
        """);
        source.replace("before ServerChunkCache/tickChunks()/call shuffle", "before ServerChunkCache/tickChunks()/l", """
                        // Paper start - optimise chunk tick iteration
                        ChunkMap playerChunkMap = this.chunkMap;
                        for (ServerPlayer player : this.level.players) {
                            if (!player.affectsSpawning || player.isSpectator()) {
                                playerChunkMap.playerMobSpawnMap.remove(player);
                                player.playerNaturallySpawnedEvent = null;
                                player.lastEntitySpawnRadiusSquared = -1.0;
                                continue;
                            }

                            int viewDistance = io.papermc.paper.chunk.system.ChunkSystem.getTickViewDistance(player);

                            // copied and modified from isOutisdeRange
                            int chunkRange = (int)level.spigotConfig.mobSpawnRange;
                            chunkRange = (chunkRange > viewDistance) ? viewDistance : chunkRange;
                            chunkRange = (chunkRange > DistanceManager.MOB_SPAWN_RANGE) ? DistanceManager.MOB_SPAWN_RANGE : chunkRange;

                            com.destroystokyo.paper.event.entity.PlayerNaturallySpawnCreaturesEvent event = new com.destroystokyo.paper.event.entity.PlayerNaturallySpawnCreaturesEvent(player.getBukkitEntity(), (byte)chunkRange);
                            event.callEvent();
                            if (event.isCancelled() || event.getSpawnRadius() < 0) {
                                playerChunkMap.playerMobSpawnMap.remove(player);
                                player.playerNaturallySpawnedEvent = null;
                                player.lastEntitySpawnRadiusSquared = -1.0;
                                continue;
                            }

                            int range = Math.min(event.getSpawnRadius(), DistanceManager.MOB_SPAWN_RANGE); // limit to max spawn range
                            int chunkX = io.papermc.paper.util.CoordinateUtils.getChunkCoordinate(player.getX());
                            int chunkZ = io.papermc.paper.util.CoordinateUtils.getChunkCoordinate(player.getZ());

                            playerChunkMap.playerMobSpawnMap.addOrUpdate(player, chunkX, chunkZ, range);
                            player.lastEntitySpawnRadiusSquared = (double)((range << 4) * (range << 4)); // used in anyPlayerCloseEnoughForSpawning
                            player.playerNaturallySpawnedEvent = event;
                        }
                        // Paper end - optimise chunk tick iteration
        """);
        source.replace("after ServerChunkCache/tickChunks()/flag1", "after ServerChunkCache/tickChunks()/iterator1", """
                        // Paper - optimise chunk tick iteration
        """);
        source.replace("before ServerChunkCache/tickChunks()/block [6/11]", "after ServerChunkCache/tickChunks()/chunk1", """
                        int chunksTicked = 0; // Paper
                        // Paper start - optimise chunk tick iteration
                        io.papermc.paper.util.player.NearbyPlayers nearbyPlayers = this.chunkMap.getNearbyPlayers(); // Paper - optimise chunk tick iteration
                        Iterator<LevelChunk> chunkIterator;
                        if (this.level.paperConfig().entities.spawning.perPlayerMobSpawns) {
                            chunkIterator = this.tickingChunks.iterator();
                        } else {
                            chunkIterator = this.tickingChunks.unsafeIterator();
                            List<LevelChunk> shuffled = Lists.newArrayListWithCapacity(this.tickingChunks.size());
                            while (chunkIterator.hasNext()) {
                                shuffled.add(chunkIterator.next());
                            }
                            Util.shuffle(shuffled, this.level.random);
                            chunkIterator = shuffled.iterator();
                        }
                        try {
                        // Paper end - optimise chunk tick iteration
                        while (chunkIterator.hasNext()) {
                            LevelChunk chunk1 = chunkIterator.next();
                            // Paper end - optimise chunk tick iteration
        """);
        source.replace("before ServerChunkCache/tickChunks()/call isNaturalSpawningAllowed", "before ServerChunkCache/tickChunks()/call incrementInhabitedTime", """
                            // Paper start - optimise chunk tick iteration
                            com.destroystokyo.paper.util.maplist.ReferenceList<ServerPlayer> playersNearby
                                = nearbyPlayers.getPlayers(chunkcoordintpair, io.papermc.paper.util.player.NearbyPlayers.NearbyMapType.SPAWN_RANGE);
                            if (playersNearby == null) {
                                continue;
                            }
                            Object[] rawData = playersNearby.getRawData();
                            boolean spawn = false;
                            boolean tick = false;
                            for (int itr = 0, len = playersNearby.size(); itr < len; ++itr) {
                                ServerPlayer player = (ServerPlayer)rawData[itr];
                                if (player.isSpectator()) {
                                    continue;
                                }

                                double distance = ChunkMap.euclideanDistanceSquared(chunkcoordintpair, player);
                                spawn |= player.lastEntitySpawnRadiusSquared >= distance;
                                tick |= ((double)io.papermc.paper.util.player.NearbyPlayers.SPAWN_RANGE_VIEW_DISTANCE_BLOCKS) * ((double)io.papermc.paper.util.player.NearbyPlayers.SPAWN_RANGE_VIEW_DISTANCE_BLOCKS) >= distance;
                                if (spawn & tick) {
                                    break;
                                }
                            }
                            if (tick && chunk1.chunkStatus.isOrAfter(net.minecraft.server.level.FullChunkStatus.ENTITY_TICKING)) {
                                // Paper end - optimise chunk tick iteration
        """);
        source.replace("ServerChunkCache/tickChunks()/conditional_or", """
                                if (spawn && flag && (this.spawnEnemies || this.spawnFriendlies) && this.level.getWorldBorder().isWithinBounds(chunkcoordintpair)) { // Spigot // Paper - optimise chunk tick iteration
        """);
        source.replace("before ServerChunkCache/tickChunks()/call toLong", "before ServerChunkCache/tickChunks()/call tickChunk", """
                                if (true || this.level.shouldTickBlocksAt(chunkcoordintpair.toLong())) { // Paper - optimise chunk tick iteration
        """);
        source.replace("after ServerChunkCache/tickChunks()/call tickChunk", "after ServerChunkCache/tickChunks()/call stopTiming", """
                                    if ((chunksTicked++ & 1) == 0) net.minecraft.server.MinecraftServer.getServer().executeMidTickTasks(); // Paper
        """);
        source.insert("after ServerChunkCache/tickChunks()/block [6/11]", """
                        // Paper start - optimise chunk tick iteration
                        } finally {
                            if (chunkIterator instanceof io.papermc.paper.util.maplist.IteratorSafeOrderedReferenceSet.Iterator safeIterator) {
                                safeIterator.finishedIterating();
                            }
                        }
                        // Paper end - optimise chunk tick iteration
                        this.level.timings.chunkTicks.stopTiming(); // Paper
        """);
        source.insert("before ServerChunkCache/tickChunks()/call tickCustomSpawners", """
                            try (co.aikar.timings.Timing ignored = this.level.timings.miscMobSpawning.startTiming()) { // Paper - timings
        """);
        source.insert("after ServerChunkCache/tickChunks()/call tickCustomSpawners", """
                            } // Paper - timings
        """);
        source.replace("ServerChunkCache/tickChunks()/call forEach", """
                    // Paper - optimise chunk tick iteration
                        this.level.timings.broadcastChunkUpdates.startTiming(); // Paper - timing
                    // Paper start - optimise chunk tick iteration
                    if (!this.chunkMap.needsChangeBroadcasting.isEmpty()) {
                        it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet<ChunkHolder> copy = this.chunkMap.needsChangeBroadcasting.clone();
                        this.chunkMap.needsChangeBroadcasting.clear();
                        for (ChunkHolder holder : copy) {
                            holder.broadcastChanges(holder.getFullChunkNowUnchecked()); // LevelChunks are NEVER unloaded
                            if (holder.needsBroadcastChanges()) {
                                // I DON'T want to KNOW what DUMB plugins might be doing.
                                this.chunkMap.needsChangeBroadcasting.add(holder);
                            }
                        }
                    }
                    // Paper end - optimise chunk tick iteration
                        this.level.timings.broadcastChunkUpdates.stopTiming(); // Paper - timing
                    // Paper - optimise chunk tick iteration
        """);
        source.replace("ServerChunkCache/getFullChunk(long, Consumer<LevelChunk>)/call left", """
                    // Paper start - rewrite chunk system
                    LevelChunk chunk = playerchunk.getFullChunk();
                    if (chunk != null) {
                        chunkConsumer.accept(chunk);
                    }
                    // Paper end - rewrite chunk system
        """);
        source.replace("before ServerChunkCache/MainThreadExecutor/pollTask()/try", "before ServerChunkCache/MainThreadExecutor/pollTask()/if", "");
        source.replace("after ServerChunkCache/MainThreadExecutor/pollTask()/boolean_literal", "after ServerChunkCache/MainThreadExecutor/pollTask()/call pollTask", "");
        source.replace("after ServerChunkCache/MainThreadExecutor/pollTask()/if", "tail ServerChunkCache/MainThreadExecutor/pollTask()", """
                    return super.pollTask() | ServerChunkCache.this.level.chunkTaskScheduler.executeMainThreadTask(); // Paper - rewrite chunk system
        """);
    }
}
