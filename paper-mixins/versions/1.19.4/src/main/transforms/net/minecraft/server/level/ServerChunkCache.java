package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerChunkCache implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access LevelStorageSource", """
        import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet; // Paper
        """);
        source.insert("before ServerChunkCache/CHUNK_STATUSES", """
            public static final org.slf4j.Logger LOGGER = com.mojang.logging.LogUtils.getLogger(); // Paper
        """);
        source.insert("after ServerChunkCache/lastSpawnState", """
            // Paper start
            final com.destroystokyo.paper.util.concurrent.WeakSeqLock loadedChunkMapSeqLock = new com.destroystokyo.paper.util.concurrent.WeakSeqLock();
            final it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap<LevelChunk> loadedChunkMap = new it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap<>(8192, 0.5f);

            private final LevelChunk[] lastLoadedChunks = new LevelChunk[4 * 4];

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

            public final LevelChunk getChunkAtMainThread(int x, int z) {
                LevelChunk ret = this.getChunkAtIfLoadedMainThread(x, z);
                if (ret != null) {
                    return ret;
                }
                return (LevelChunk)this.getChunk(x, z, ChunkStatus.FULL, true);
            }

            long chunkFutureAwaitCounter; // Paper - private -> package private

            public void getEntityTickingChunkAsync(int x, int z, java.util.function.Consumer<LevelChunk> onLoad) {
                io.papermc.paper.chunk.system.ChunkSystem.scheduleTickingState(
                    this.level, x, z, ChunkHolder.FullChunkStatus.ENTITY_TICKING, true,
                    ca.spottedleaf.concurrentutil.executor.standard.PrioritisedExecutor.Priority.NORMAL, onLoad
                );
            }

            public void getTickingChunkAsync(int x, int z, java.util.function.Consumer<LevelChunk> onLoad) {
                io.papermc.paper.chunk.system.ChunkSystem.scheduleTickingState(
                    this.level, x, z, ChunkHolder.FullChunkStatus.TICKING, true,
                    ca.spottedleaf.concurrentutil.executor.standard.PrioritisedExecutor.Priority.NORMAL, onLoad
                );
            }

            public void getFullChunkAsync(int x, int z, java.util.function.Consumer<LevelChunk> onLoad) {
                io.papermc.paper.chunk.system.ChunkSystem.scheduleTickingState(
                    this.level, x, z, ChunkHolder.FullChunkStatus.BORDER, true,
                    ca.spottedleaf.concurrentutil.executor.standard.PrioritisedExecutor.Priority.NORMAL, onLoad
                );
            }

            void chunkLoadAccept(int chunkX, int chunkZ, ChunkAccess chunk, java.util.function.Consumer<ChunkAccess> consumer) {
                try {
                    consumer.accept(chunk);
                } catch (Throwable throwable) {
                    if (throwable instanceof ThreadDeath) {
                        throw (ThreadDeath)throwable;
                    }
                    LOGGER.error("Load callback for chunk " + chunkX + "," + chunkZ + " in world '" + this.level.getWorld().getName() + "' threw an exception", throwable);
                }
            }

            void getChunkAtAsynchronously(int chunkX, int chunkZ, int ticketLevel,
                                          java.util.function.Consumer<ChunkAccess> consumer) {
                if (ticketLevel <= 33) {
                    this.getFullChunkAsync(chunkX, chunkZ, (java.util.function.Consumer)consumer);
                    return;
                }

                io.papermc.paper.chunk.system.ChunkSystem.scheduleChunkLoad(
                    this.level, chunkX, chunkZ, ChunkHolder.getStatus(ticketLevel), true,
                    ca.spottedleaf.concurrentutil.executor.standard.PrioritisedExecutor.Priority.NORMAL, consumer
                );
            }


            public final void getChunkAtAsynchronously(int chunkX, int chunkZ, ChunkStatus status, boolean gen, boolean allowSubTicketLevel, java.util.function.Consumer<ChunkAccess> onLoad) {
                // try to fire sync
                int chunkStatusTicketLevel = 33 + ChunkStatus.getDistance(status);
                ChunkHolder playerChunk = this.chunkMap.getUpdatingChunkIfPresent(io.papermc.paper.util.CoordinateUtils.getChunkKey(chunkX, chunkZ));
                if (playerChunk != null) {
                    ChunkStatus holderStatus = playerChunk.getChunkHolderStatus();
                    ChunkAccess immediate = playerChunk.getAvailableChunkNow();
                    if (immediate != null) {
                        if (allowSubTicketLevel ? immediate.getStatus().isOrAfter(status) : (playerChunk.getTicketLevel() <= chunkStatusTicketLevel && holderStatus != null && holderStatus.isOrAfter(status))) {
                            this.chunkLoadAccept(chunkX, chunkZ, immediate, onLoad);
                            return;
                        } else {
                            if (gen || (!allowSubTicketLevel && immediate.getStatus().isOrAfter(status))) {
                                this.getChunkAtAsynchronously(chunkX, chunkZ, chunkStatusTicketLevel, onLoad);
                                return;
                            } else {
                                this.chunkLoadAccept(chunkX, chunkZ, null, onLoad);
                                return;
                            }
                        }
                    }
                }

                // need to fire async

                if (gen && !allowSubTicketLevel) {
                    this.getChunkAtAsynchronously(chunkX, chunkZ, chunkStatusTicketLevel, onLoad);
                    return;
                }

                this.getChunkAtAsynchronously(chunkX, chunkZ, io.papermc.paper.util.MCUtil.getTicketLevelFor(ChunkStatus.EMPTY), (ChunkAccess chunk) -> {
                    if (chunk == null) {
                        throw new IllegalStateException("Chunk cannot be null");
                    }

                    if (!chunk.getStatus().isOrAfter(status)) {
                        if (gen) {
                            this.getChunkAtAsynchronously(chunkX, chunkZ, chunkStatusTicketLevel, onLoad);
                            return;
                        } else {
                            ServerChunkCache.this.chunkLoadAccept(chunkX, chunkZ, null, onLoad);
                            return;
                        }
                    } else {
                        if (allowSubTicketLevel) {
                            ServerChunkCache.this.chunkLoadAccept(chunkX, chunkZ, chunk, onLoad);
                            return;
                        } else {
                            this.getChunkAtAsynchronously(chunkX, chunkZ, chunkStatusTicketLevel, onLoad);
                            return;
                        }
                    }
                });
            }
            // Paper end

            // Paper start
            @Nullable
            public ChunkAccess getChunkAtImmediately(int x, int z) {
                ChunkHolder holder = this.chunkMap.getVisibleChunkIfPresent(ChunkPos.asLong(x, z));
                if (holder == null) {
                    return null;
                }

                return holder.getLastAvailable();
            }

            // this will try to avoid chunk neighbours for lighting
            public final ChunkAccess getFullStatusChunkAt(int chunkX, int chunkZ) {
                LevelChunk ifLoaded = this.getChunkAtIfLoadedImmediately(chunkX, chunkZ);
                if (ifLoaded != null) {
                    return ifLoaded;
                }

                ChunkAccess empty = this.getChunk(chunkX, chunkZ, ChunkStatus.EMPTY, true);
                if (empty != null && empty.getStatus().isOrAfter(ChunkStatus.FULL)) {
                    return empty;
                }
                return this.getChunk(chunkX, chunkZ, ChunkStatus.FULL, true);
            }

            public final ChunkAccess getFullStatusChunkAtIfLoaded(int chunkX, int chunkZ) {
                LevelChunk ifLoaded = this.getChunkAtIfLoadedImmediately(chunkX, chunkZ);
                if (ifLoaded != null) {
                    return ifLoaded;
                }

                ChunkAccess ret = this.getChunkAtImmediately(chunkX, chunkZ);
                if (ret != null && ret.getStatus().isOrAfter(ChunkStatus.FULL)) {
                    return ret;
                } else {
                    return null;
                }
            }

            public <T> void addTicketAtLevel(TicketType<T> ticketType, ChunkPos chunkPos, int ticketLevel, T identifier) {
                this.distanceManager.addTicket(ticketType, chunkPos, ticketLevel, identifier);
            }

            public <T> void removeTicketAtLevel(TicketType<T> ticketType, ChunkPos chunkPos, int ticketLevel, T identifier) {
                this.distanceManager.removeTicket(ticketType, chunkPos, ticketLevel, identifier);
            }

            public final io.papermc.paper.util.maplist.IteratorSafeOrderedReferenceSet<LevelChunk> tickingChunks = new io.papermc.paper.util.maplist.IteratorSafeOrderedReferenceSet<>(4096, 0.75f, 4096, 0.15, true);
            public final io.papermc.paper.util.maplist.IteratorSafeOrderedReferenceSet<LevelChunk> entityTickingChunks = new io.papermc.paper.util.maplist.IteratorSafeOrderedReferenceSet<>(4096, 0.75f, 4096, 0.15, true);
            // Paper end
        """);
        source.insert("before ServerChunkCache/getChunk(int, int, ChunkStatus, boolean)", """
            // Paper start - "real" get chunk if loaded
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
            // Paper start - async chunk io
            public CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>> getChunkAtAsynchronously(int x, int z, boolean gen, boolean isUrgent) {
                CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>> ret = new CompletableFuture<>();

                ca.spottedleaf.concurrentutil.executor.standard.PrioritisedExecutor.Priority priority;
                if (isUrgent) {
                    priority = ca.spottedleaf.concurrentutil.executor.standard.PrioritisedExecutor.Priority.HIGHER;
                } else {
                    priority = ca.spottedleaf.concurrentutil.executor.standard.PrioritisedExecutor.Priority.NORMAL;
                }

                io.papermc.paper.chunk.system.ChunkSystem.scheduleChunkLoad(this.level, x, z, gen, ChunkStatus.FULL, true, priority, (chunk) -> {
                    if (chunk == null) {
                        ret.complete(ChunkHolder.UNLOADED_CHUNK);
                    } else {
                        ret.complete(Either.left(chunk));
                    }
                });

                return ret;
            }
            // Paper end - async chunk io

        """);
        source.replace("after ServerChunkCache/getChunk(int, int, ChunkStatus, boolean)/x", "before ServerChunkCache/getChunk(int, int, ChunkStatus, boolean)/call supplyAsync", """
                final int x1 = x; final int z1 = z; // Paper - conflict on variable change
                if (!io.papermc.paper.util.TickThread.isTickThread()) { // Paper - rewrite chunk system
        """);
        source.insert("before ServerChunkCache/getChunk(int, int, ChunkStatus, boolean)/call getProfiler", """
                    // Paper start - optimise for loaded chunks
                    LevelChunk ifLoaded = this.getChunkAtIfLoadedMainThread(x, z);
                    if (ifLoaded != null) {
                        return ifLoaded;
                    }
                    // Paper end
        """);
        source.replace("before ServerChunkCache/getChunk(int, int, ChunkStatus, boolean)/l", "after ServerChunkCache/getChunk(int, int, ChunkStatus, boolean)/for_loop", """
                    // Paper - rewrite chunk system - there are no correct callbacks to remove items from cache in the new chunk system
        """);
        source.replace("before ServerChunkCache/getChunk(int, int, ChunkStatus, boolean)/call startTiming", "after ServerChunkCache/getChunk(int, int, ChunkStatus, boolean)/completablefuture", """
                    CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>> completablefuture = this.getChunkFutureMainThread(x, z, leastStatus, create, true); // Paper
        """);
        source.insert("before ServerChunkCache/getChunk(int, int, ChunkStatus, boolean)/member_reference", """
                    if (!completablefuture.isDone()) { // Paper
                        // Paper start - async chunk io/loading
                        io.papermc.paper.chunk.system.scheduling.ChunkTaskScheduler.pushChunkWait(this.level, x1, z1); // Paper - rewrite chunk system
                        // Paper end
                        com.destroystokyo.paper.io.SyncLoadFinder.logSyncLoad(this.level, x1, z1); // Paper - sync load info
                        this.level.timings.syncChunkLoad.startTiming(); // Paper
        """);
        source.replace("after ServerChunkCache/getChunk(int, int, ChunkStatus, boolean)/member_reference", "before ServerChunkCache/getChunk(int, int, ChunkStatus, boolean)/call map", """
                        io.papermc.paper.chunk.system.scheduling.ChunkTaskScheduler.popChunkWait(); // Paper - async chunk debug  // Paper - rewrite chunk system
                        this.level.timings.syncChunkLoad.stopTiming(); // Paper
                    } // Paper
        """);
        source.replace("after ServerChunkCache/getChunkNow(int, int)/chunkX", "after ServerChunkCache/getChunkNow(int, int)/call currentThread", """
                if (!io.papermc.paper.util.TickThread.isTickThread()) { // Paper - rewrite chunk system
        """);
        source.replace("before ServerChunkCache/getChunkNow(int, int)/string_literal", "after ServerChunkCache/getChunkNow(int, int)/if [3/6]", """
                    return this.getChunkAtIfLoadedMainThread(chunkX, chunkZ); // Paper - optimise for loaded chunks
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
                int minLevel = 33 + ChunkStatus.getDistance(leastStatus);
                io.papermc.paper.chunk.system.scheduling.NewChunkHolder chunkHolder = this.level.chunkTaskScheduler.chunkHolderManager.getChunkHolder(chunkX, chunkZ);
        """);
        source.replace("after ServerChunkCache/getChunkFutureMainThread(int, int, ChunkStatus, boolean)/playerchunk", "after ServerChunkCache/getChunkFutureMainThread(int, int, ChunkStatus, boolean)/call getProfiler", """

                boolean needsFullScheduling = leastStatus == ChunkStatus.FULL && (chunkHolder == null || !chunkHolder.getChunkStatus().isOrAfter(ChunkHolder.FullChunkStatus.BORDER));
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
        source.replace("head ServerChunkCache/runDistanceManagerUpdates()", "tail ServerChunkCache/runDistanceManagerUpdates()", """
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

            // Paper start - duplicate save, but call incremental
            public void saveIncrementally() {
                this.runDistanceManagerUpdates();
                try (co.aikar.timings.Timing timed = level.timings.chunkSaveData.startTiming()) { // Paper - Timings
                    this.chunkMap.saveIncrementally();
                } // Paper - Timings
            }
            // Paper end
        """);
        source.replace("before ServerChunkCache/close(boolean)", "tail ServerChunkCache/close(boolean)", """
            public void close(boolean save) { // Paper - rewrite chunk system
                this.level.chunkTaskScheduler.chunkHolderManager.close(save, true); // Paper - rewrite chunk system
        """);
        source.insert("head ServerChunkCache/purgeUnload()", """
                if (true) return; // Paper - tickets will be removed later, this behavior isn't really well accounted for by the chunk system
        """);
        source.insert("after ServerChunkCache/tick(BooleanSupplier, boolean)/parenthesized", """
                    this.level.timings.chunks.startTiming(); // Paper - timings
                    this.chunkMap.playerChunkManager.tick(); // Paper - this is mostly is to account for view distance changes
        """);
        source.insert("after ServerChunkCache/tick(BooleanSupplier, boolean)/call tickChunks", """
                    this.level.timings.chunks.stopTiming(); // Paper - timings
        """);
        source.insert("before ServerChunkCache/tickChunks()/worlddata", """
                    // Paper start - optimize isOutisdeRange
                    ChunkMap playerChunkMap = this.chunkMap;
                    for (ServerPlayer player : this.level.players) {
                        if (!player.affectsSpawning || player.isSpectator()) {
                            playerChunkMap.playerMobSpawnMap.remove(player);
                            continue;
                        }

                        int viewDistance = this.chunkMap.getEffectiveViewDistance();

                        // copied and modified from isOutisdeRange
                        int chunkRange = level.spigotConfig.mobSpawnRange;
                        chunkRange = (chunkRange > viewDistance) ? (byte)viewDistance : chunkRange;
                        chunkRange = (chunkRange > DistanceManager.MOB_SPAWN_RANGE) ? DistanceManager.MOB_SPAWN_RANGE : chunkRange;

                        com.destroystokyo.paper.event.entity.PlayerNaturallySpawnCreaturesEvent event = new com.destroystokyo.paper.event.entity.PlayerNaturallySpawnCreaturesEvent(player.getBukkitEntity(), (byte)chunkRange);
                        event.callEvent();
                        if (event.isCancelled() || event.getSpawnRadius() < 0 || playerChunkMap.playerChunkTickRangeMap.getLastViewDistance(player) == -1) {
                            playerChunkMap.playerMobSpawnMap.remove(player);
                            continue;
                        }

                        int range = Math.min(event.getSpawnRadius(), 32); // limit to max view distance
                        int chunkX = io.papermc.paper.util.MCUtil.getChunkCoordinate(player.getX());
                        int chunkZ = io.papermc.paper.util.MCUtil.getChunkCoordinate(player.getZ());

                        playerChunkMap.playerMobSpawnMap.addOrUpdate(player, chunkX, chunkZ, range);
                        player.lastEntitySpawnRadiusSquared = (double)((range << 4) * (range << 4)); // used in anyPlayerCloseEnoughForSpawning
                        player.playerNaturallySpawnedEvent = event;
                    }
                    // Paper end - optimize isOutisdeRange
        """);
        source.insert("before ServerChunkCache/tickChunks()/l", """
                    this.level.timings.countNaturalMobs.startTiming(); // Paper - timings
        """);
        source.replace("after ServerChunkCache/tickChunks()/l", "after ServerChunkCache/tickChunks()/call createState", """
                    // Paper start - per player mob spawning
                    NaturalSpawner.SpawnState spawnercreature_d; // moved down
                    if ((this.spawnFriendlies || this.spawnEnemies) && this.chunkMap.playerMobDistanceMap != null) { // don't count mobs when animals and monsters are disabled
                        // re-set mob counts
                        for (ServerPlayer player : this.level.players) {
                            Arrays.fill(player.mobCounts, 0);
                        }
                        spawnercreature_d = NaturalSpawner.createState(l, this.level.getAllEntities(), this::getFullChunk, null, true);
                    } else {
                        spawnercreature_d = NaturalSpawner.createState(l, this.level.getAllEntities(), this::getFullChunk, this.chunkMap.playerMobDistanceMap == null ? new LocalMobCapCalculator(this.chunkMap) : null, false);
                    }
                    // Paper end
                    this.level.timings.countNaturalMobs.stopTiming(); // Paper - timings
        """);
        source.replace("before ServerChunkCache/tickChunks()/list", "after ServerChunkCache/tickChunks()/iterator", """
                    // Paper - moved down
                    this.level.timings.chunkTicks.startTiming(); // Paper
        """);
        source.replace("ServerChunkCache/tickChunks()/block [4/11]", """
                    // Paper - moved down
        """);
        source.replace("before ServerChunkCache/tickChunks()/call shuffle", "after ServerChunkCache/tickChunks()/iterator1", """
                    // Paper - only shuffle if per-player mob spawning is disabled
                    // Paper - moved natural spawn event up
                    // Paper start - optimise chunk tick iteration
                    Iterator<LevelChunk> iterator1;
                    if (this.level.paperConfig().entities.spawning.perPlayerMobSpawns) {
                        iterator1 = this.entityTickingChunks.iterator();
                    } else {
                        iterator1 = this.entityTickingChunks.unsafeIterator();
                        List<LevelChunk> shuffled = Lists.newArrayListWithCapacity(this.entityTickingChunks.size());
                        while (iterator1.hasNext()) {
                            shuffled.add(iterator1.next());
                        }
                        Collections.shuffle(shuffled);
                        iterator1 = shuffled.iterator();
                    }
        """);
        source.insert("before ServerChunkCache/tickChunks()/block [6/11]", """
                    int chunksTicked = 0; // Paper
                    try {
        """);
        source.replace("before ServerChunkCache/tickChunks()/chunkproviderserver_a", "after ServerChunkCache/tickChunks()/chunk1", """
                        LevelChunk chunk1 = iterator1.next();
                        ChunkHolder holder = chunk1.playerChunk;
                        if (holder != null) {
                            // Paper - move down
                        // Paper end - optimise chunk tick iteration
        """);
        source.replace("before ServerChunkCache/tickChunks()/call isNaturalSpawningAllowed", "before ServerChunkCache/tickChunks()/call incrementInhabitedTime", """
                        if ((true || this.level.isNaturalSpawningAllowed(chunkcoordintpair)) && this.chunkMap.anyPlayerCloseEnoughForSpawning(holder, chunkcoordintpair, false)) { // Paper - optimise anyPlayerCloseEnoughForSpawning // Paper - the chunk is known ticking
        """);
        source.replace("ServerChunkCache/tickChunks()/conditional_or", """
                            if (flag2 && (this.spawnEnemies || this.spawnFriendlies) && this.level.getWorldBorder().isWithinBounds(chunkcoordintpair) && this.chunkMap.anyPlayerCloseEnoughForSpawning(holder, chunkcoordintpair, true)) { // Spigot // Paper - optimise anyPlayerCloseEnoughForSpawning & optimise chunk tick iteration
        """);
        source.replace("before ServerChunkCache/tickChunks()/call toLong", "before ServerChunkCache/tickChunks()/call tickChunk", """
                            if (true || this.level.shouldTickBlocksAt(chunkcoordintpair.toLong())) { // Paper - the chunk is known ticking
        """);
        source.replace("after ServerChunkCache/tickChunks()/call tickChunk", "tail ServerChunkCache/tickChunks()/block [9/11]", """
                                if ((chunksTicked++ & 1) == 0) net.minecraft.server.MinecraftServer.getServer().executeMidTickTasks(); // Paper
                            }
                        }
                        // Paper start - optimise chunk tick iteration
                        }
                    }

                    } finally {
                        if (iterator1 instanceof io.papermc.paper.util.maplist.IteratorSafeOrderedReferenceSet.Iterator safeIterator) {
                            safeIterator.finishedIterating();
                        }
                    }
                    // Paper end - optimise chunk tick iteration
                    this.level.timings.chunkTicks.stopTiming(); // Paper
                    gameprofilerfiller.popPush("customSpawners");
                    if (flag2) {
                        try (co.aikar.timings.Timing ignored = this.level.timings.miscMobSpawning.startTiming()) { // Paper - timings
                        this.level.tickCustomSpawners(this.spawnEnemies, this.spawnFriendlies);
                        } // Paper - timings
                    }
                    gameprofilerfiller.pop();
                    // Paper start - use set of chunks requiring updates, rather than iterating every single one loaded
                    gameprofilerfiller.popPush("broadcast");
                    this.level.timings.broadcastChunkUpdates.startTiming(); // Paper - timing
                    if (!this.chunkMap.needsChangeBroadcasting.isEmpty()) {
                        ReferenceOpenHashSet<ChunkHolder> copy = this.chunkMap.needsChangeBroadcasting.clone();
                        this.chunkMap.needsChangeBroadcasting.clear();
                        for (ChunkHolder holder : copy) {
                            holder.broadcastChanges(holder.getFullChunkNowUnchecked()); // LevelChunks are NEVER unloaded
                            if (holder.needsBroadcastChanges()) {
                                // I DON'T want to KNOW what DUMB plugins might be doing.
                                this.chunkMap.needsChangeBroadcasting.add(holder);
        """);
        source.replace("after ServerChunkCache/tickChunks()/block [6/11]", "after ServerChunkCache/tickChunks()/call tickCustomSpawners", """
                    this.level.timings.broadcastChunkUpdates.stopTiming(); // Paper - timing
                    gameprofilerfiller.pop();
                    // Paper end - use set of chunks requiring updates, rather than iterating every single one loaded
                    // Paper start - controlled flush for entity tracker packets
                    List<net.minecraft.network.Connection> disabledFlushes = new java.util.ArrayList<>(this.level.players.size());
                    for (ServerPlayer player : this.level.players) {
                        net.minecraft.server.network.ServerGamePacketListenerImpl connection = player.connection;
                        if (connection != null) {
                            connection.connection.disableAutomaticFlush();
                            disabledFlushes.add(connection.connection);
                        }
        """);
        source.replace("after ServerChunkCache/tickChunks()/if [6/6]", "before ServerChunkCache/tickChunks()/call tick [2/2]", """
                    try { // Paper end - controlled flush for entity tracker packets
        """);
        source.replace("after ServerChunkCache/tickChunks()/call tick [2/2]", "tail ServerChunkCache/tickChunks()/block [3/11]", """
                    // Paper start - controlled flush for entity tracker packets
                    } finally {
                        for (net.minecraft.network.Connection networkManager : disabledFlushes) {
                            networkManager.enableAutomaticFlush();
                        }
                    }
                    // Paper end - controlled flush for entity tracker packets
        """);
        source.replace("ServerChunkCache/getFullChunk(long, Consumer<LevelChunk>)/call left", """
                    // Paper start - rewrite chunk system
                    LevelChunk chunk = playerchunk.getFullChunk();
                    if (chunk != null) {
                        chunkConsumer.accept(chunk);
                    }
                    // Paper end - rewrite chunk system
        """);
        source.replace("before ServerChunkCache/MainThreadExecutor/pollTask()/try", "before ServerChunkCache/MainThreadExecutor/pollTask()/if", """
                    ServerChunkCache.this.chunkMap.playerChunkManager.tickMidTick();
        """);
        source.replace("after ServerChunkCache/MainThreadExecutor/pollTask()/boolean_literal", "after ServerChunkCache/MainThreadExecutor/pollTask()/call pollTask", "");
        source.replace("after ServerChunkCache/MainThreadExecutor/pollTask()/if", "tail ServerChunkCache/MainThreadExecutor/pollTask()", """
                    return super.pollTask() | ServerChunkCache.this.level.chunkTaskScheduler.executeMainThreadTask(); // Paper - rewrite chunk system
        """);
    }
}
