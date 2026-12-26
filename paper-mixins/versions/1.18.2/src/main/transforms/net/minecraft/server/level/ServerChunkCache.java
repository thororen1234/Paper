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
                    return this.lastLoadedChunks[cacheKey];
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
                if (Thread.currentThread() != this.mainThread) {
                    this.mainThreadProcessor.execute(() -> {
                        ServerChunkCache.this.getEntityTickingChunkAsync(x, z, onLoad);
                    });
                    return;
                }
                this.getChunkFutureAsynchronously(x, z, 31, ChunkHolder::getEntityTickingChunkFuture, onLoad);
            }

            public void getTickingChunkAsync(int x, int z, java.util.function.Consumer<LevelChunk> onLoad) {
                if (Thread.currentThread() != this.mainThread) {
                    this.mainThreadProcessor.execute(() -> {
                        ServerChunkCache.this.getTickingChunkAsync(x, z, onLoad);
                    });
                    return;
                }
                this.getChunkFutureAsynchronously(x, z, 32, ChunkHolder::getTickingChunkFuture, onLoad);
            }

            public void getFullChunkAsync(int x, int z, java.util.function.Consumer<LevelChunk> onLoad) {
                if (Thread.currentThread() != this.mainThread) {
                    this.mainThreadProcessor.execute(() -> {
                        ServerChunkCache.this.getFullChunkAsync(x, z, onLoad);
                    });
                    return;
                }
                this.getChunkFutureAsynchronously(x, z, 33, ChunkHolder::getFullChunkFuture, onLoad);
            }

            private void getChunkFutureAsynchronously(int x, int z, int ticketLevel, java.util.function.Function<ChunkHolder, CompletableFuture<Either<LevelChunk, ChunkHolder.ChunkLoadingFailure>>> futureGet, java.util.function.Consumer<LevelChunk> onLoad) {
                if (Thread.currentThread() != this.mainThread) {
                    throw new IllegalStateException();
                }
                ChunkPos chunkPos = new ChunkPos(x, z);
                Long identifier = this.chunkFutureAwaitCounter++;
                this.distanceManager.addTicket(TicketType.FUTURE_AWAIT, chunkPos, ticketLevel, identifier);
                this.runDistanceManagerUpdates();

                ChunkHolder chunk = this.chunkMap.getUpdatingChunkIfPresent(chunkPos.toLong());

                if (chunk == null) {
                    throw new IllegalStateException("Expected playerchunk " + chunkPos + " in world '" + this.level.getWorld().getName() + "'");
                }

                CompletableFuture<Either<LevelChunk, ChunkHolder.ChunkLoadingFailure>> future = futureGet.apply(chunk);

                future.whenCompleteAsync((either, throwable) -> {
                    try {
                        if (throwable != null) {
                            if (throwable instanceof ThreadDeath) {
                                throw (ThreadDeath)throwable;
                            }
                            net.minecraft.server.MinecraftServer.LOGGER.error("Failed to complete future await for chunk " + chunkPos.toString() + " in world '" + ServerChunkCache.this.level.getWorld().getName() + "'", throwable);
                        } else if (either.right().isPresent()) {
                            net.minecraft.server.MinecraftServer.LOGGER.error("Failed to complete future await for chunk " + chunkPos.toString() + " in world '" + ServerChunkCache.this.level.getWorld().getName() + "': " + either.right().get().toString());
                        }

                        try {
                            if (onLoad != null) {
                                onLoad.accept(either == null ? null : either.left().orElse(null)); // indicate failure to the callback.
                            }
                        } catch (Throwable thr) {
                            if (thr instanceof ThreadDeath) {
                                throw (ThreadDeath)thr;
                            }
                            net.minecraft.server.MinecraftServer.LOGGER.error("Load callback for future await failed " + chunkPos.toString() + " in world '" + ServerChunkCache.this.level.getWorld().getName() + "'", thr);
                            return;
                        }
                    } finally {
                        // due to odd behaviour with CB unload implementation we need to have these AFTER the load callback.
                        ServerChunkCache.this.distanceManager.addTicket(TicketType.UNKNOWN, chunkPos, ticketLevel, chunkPos);
                        ServerChunkCache.this.distanceManager.removeTicket(TicketType.FUTURE_AWAIT, chunkPos, ticketLevel, identifier);
                    }
                }, this.mainThreadProcessor);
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

            void getChunkAtAsynchronously(int chunkX, int chunkZ, int ticketLevel,
                                          java.util.function.Consumer<ChunkAccess> consumer) {
                this.getChunkAtAsynchronously(chunkX, chunkZ, ticketLevel, (ChunkHolder chunkHolder) -> {
                    if (ticketLevel <= 33) {
                        return (CompletableFuture)chunkHolder.getFullChunkFuture();
                    } else {
                        return chunkHolder.getOrScheduleFuture(ChunkHolder.getStatus(ticketLevel), ServerChunkCache.this.chunkMap);
                    }
                }, consumer);
            }

            void getChunkAtAsynchronously(int chunkX, int chunkZ, int ticketLevel,
                                          java.util.function.Function<ChunkHolder, CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>>> function,
                                          java.util.function.Consumer<ChunkAccess> consumer) {
                if (Thread.currentThread() != this.mainThread) {
                    throw new IllegalStateException();
                }

                ChunkPos chunkPos = new ChunkPos(chunkX, chunkZ);
                Long identifier = Long.valueOf(this.chunkFutureAwaitCounter++);
                this.addTicketAtLevel(TicketType.FUTURE_AWAIT, chunkPos, ticketLevel, identifier);
                this.runDistanceManagerUpdates();

                ChunkHolder chunk = this.chunkMap.getUpdatingChunkIfPresent(chunkPos.toLong());

                if (chunk == null) {
                    throw new IllegalStateException("Expected playerchunk " + chunkPos + " in world '" + this.level.getWorld().getName() + "'");
                }

                CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>> future = function.apply(chunk);

                future.whenCompleteAsync((either, throwable) -> {
                    try {
                        if (throwable != null) {
                            if (throwable instanceof ThreadDeath) {
                                throw (ThreadDeath)throwable;
                            }
                            LOGGER.error("Failed to complete future await for chunk " + chunkPos.toString() + " in world '" + ServerChunkCache.this.level.getWorld().getName() + "'", throwable);
                        } else if (either.right().isPresent()) {
                            LOGGER.error("Failed to complete future await for chunk " + chunkPos.toString() + " in world '" + ServerChunkCache.this.level.getWorld().getName() + "': " + either.right().get().toString());
                        }

                        try {
                            if (consumer != null) {
                                consumer.accept(either == null ? null : either.left().orElse(null)); // indicate failure to the callback.
                            }
                        } catch (Throwable thr) {
                            if (thr instanceof ThreadDeath) {
                                throw (ThreadDeath)thr;
                            }
                            LOGGER.error("Load callback for future await failed " + chunkPos.toString() + " in world '" + ServerChunkCache.this.level.getWorld().getName() + "'", thr);
                            return;
                        }
                    } finally {
                        // due to odd behaviour with CB unload implementation we need to have these AFTER the load callback.
                        ServerChunkCache.this.addTicketAtLevel(TicketType.UNKNOWN, chunkPos, ticketLevel, chunkPos);
                        ServerChunkCache.this.removeTicketAtLevel(TicketType.FUTURE_AWAIT, chunkPos, ticketLevel, identifier);
                    }
                }, this.mainThreadProcessor);
            }

            public <T> void addTicketAtLevel(TicketType<T> ticketType, ChunkPos chunkPos, int ticketLevel, T identifier) {
                this.distanceManager.addTicket(ticketType, chunkPos, ticketLevel, identifier);
            }

            public <T> void removeTicketAtLevel(TicketType<T> ticketType, ChunkPos chunkPos, int ticketLevel, T identifier) {
                this.distanceManager.removeTicket(ticketType, chunkPos, ticketLevel, identifier);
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

                this.getChunkAtAsynchronously(chunkX, chunkZ, net.minecraft.server.MCUtil.getTicketLevelFor(ChunkStatus.EMPTY), (ChunkAccess chunk) -> {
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

            final io.papermc.paper.util.maplist.IteratorSafeOrderedReferenceSet<LevelChunk> tickingChunks = new io.papermc.paper.util.maplist.IteratorSafeOrderedReferenceSet<>(4096, 0.75f, 4096, 0.15, true);
            final io.papermc.paper.util.maplist.IteratorSafeOrderedReferenceSet<LevelChunk> entityTickingChunks = new io.papermc.paper.util.maplist.IteratorSafeOrderedReferenceSet<>(4096, 0.75f, 4096, 0.15, true);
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

                if (Thread.currentThread() == this.mainThread) {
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
            private long asyncLoadSeqCounter;

            public CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>> getChunkAtAsynchronously(int x, int z, boolean gen, boolean isUrgent) {
                if (Thread.currentThread() != this.mainThread) {
                    CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>> future = new CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>>();
                    this.mainThreadProcessor.execute(() -> {
                        this.getChunkAtAsynchronously(x, z, gen, isUrgent).whenComplete((chunk, ex) -> {
                            if (ex != null) {
                                future.completeExceptionally(ex);
                            } else {
                                future.complete(chunk);
                            }
                        });
                    });
                    return future;
                }

                long k = ChunkPos.asLong(x, z);
                ChunkPos chunkPos = new ChunkPos(x, z);

                ChunkAccess ichunkaccess;

                // try cache
                for (int l = 0; l < 4; ++l) {
                    if (k == this.lastChunkPos[l] && ChunkStatus.FULL == this.lastChunkStatus[l]) {
                        ichunkaccess = this.lastChunk[l];
                        if (ichunkaccess != null) { // CraftBukkit - the chunk can become accessible in the meantime TODO for non-null chunks it might also make sense to check that the chunk's state hasn't changed in the meantime

                            // move to first in cache

                            for (int i1 = 3; i1 > 0; --i1) {
                                this.lastChunkPos[i1] = this.lastChunkPos[i1 - 1];
                                this.lastChunkStatus[i1] = this.lastChunkStatus[i1 - 1];
                                this.lastChunk[i1] = this.lastChunk[i1 - 1];
                            }

                            this.lastChunkPos[0] = k;
                            this.lastChunkStatus[0] = ChunkStatus.FULL;
                            this.lastChunk[0] = ichunkaccess;

                            return CompletableFuture.completedFuture(Either.left(ichunkaccess));
                        }
                    }
                }

                if (gen) {
                    return this.bringToFullStatusAsync(x, z, chunkPos, isUrgent);
                }

                ChunkAccess current = this.getChunkAtImmediately(x, z); // we want to bypass ticket restrictions
                if (current != null) {
                    if (!(current instanceof net.minecraft.world.level.chunk.ImposterProtoChunk) && !(current instanceof LevelChunk)) {
                        return CompletableFuture.completedFuture(ChunkHolder.UNLOADED_CHUNK);
                    }
                    // we know the chunk is at full status here (either in read-only mode or the real thing)
                    return this.bringToFullStatusAsync(x, z, chunkPos, isUrgent);
                }

                // here we don't know what status it is and we're not supposed to generate
                // so we asynchronously load empty status
                return this.bringToStatusAsync(x, z, chunkPos, ChunkStatus.EMPTY, isUrgent).thenCompose((either) -> {
                    ChunkAccess chunk = either.left().orElse(null);
                    if (!(chunk instanceof net.minecraft.world.level.chunk.ImposterProtoChunk) && !(chunk instanceof LevelChunk)) {
                        // the chunk on disk was not a full status chunk
                        return CompletableFuture.completedFuture(ChunkHolder.UNLOADED_CHUNK);
                    }
                    // bring to full status if required
                    return this.bringToFullStatusAsync(x, z, chunkPos, isUrgent);
                });
            }

            private CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>> bringToFullStatusAsync(int x, int z, ChunkPos chunkPos, boolean isUrgent) {
                return this.bringToStatusAsync(x, z, chunkPos, ChunkStatus.FULL, isUrgent);
            }

            private CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>> bringToStatusAsync(int x, int z, ChunkPos chunkPos, ChunkStatus status, boolean isUrgent) {
                CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>> future = this.getChunkFutureMainThread(x, z, status, true, isUrgent);
                Long identifier = Long.valueOf(this.asyncLoadSeqCounter++);
                int ticketLevel = net.minecraft.server.MCUtil.getTicketLevelFor(status);
                this.addTicketAtLevel(TicketType.ASYNC_LOAD, chunkPos, ticketLevel, identifier);

                return future.thenComposeAsync((Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure> either) -> {
                    // either left -> success
                    // either right -> failure

                    this.removeTicketAtLevel(TicketType.ASYNC_LOAD, chunkPos, ticketLevel, identifier);
                    this.addTicketAtLevel(TicketType.UNKNOWN, chunkPos, ticketLevel, chunkPos); // allow unloading

                    Optional<ChunkHolder.ChunkLoadingFailure> failure = either.right();

                    if (failure.isPresent()) {
                        // failure
                        throw new IllegalStateException("Chunk failed to load: " + failure.get().toString());
                    }

                    return CompletableFuture.completedFuture(either);
                }, this.mainThreadProcessor);
            }

            public boolean markUrgent(ChunkPos coords) {
                return this.distanceManager.markUrgent(coords);
            }

            public boolean markHighPriority(ChunkPos coords, int priority) {
                return this.distanceManager.markHighPriority(coords, priority);
            }

            public void markAreaHighPriority(ChunkPos center, int priority, int radius) {
                this.distanceManager.markAreaHighPriority(center, priority, radius);
            }

            public void clearAreaPriorityTickets(ChunkPos center, int radius) {
                this.distanceManager.clearAreaPriorityTickets(center, radius);
            }

            public void clearPriorityTickets(ChunkPos coords) {
                this.distanceManager.clearPriorityTickets(coords);
            }
            // Paper end - async chunk io

        """);
        source.insert("after ServerChunkCache/getChunk(int, int, ChunkStatus, boolean)/x", """
                final int x1 = x; final int z1 = z; // Paper - conflict on variable change
        """);
        source.insert("before ServerChunkCache/getChunk(int, int, ChunkStatus, boolean)/call getProfiler", """
                    // Paper start - optimise for loaded chunks
                    LevelChunk ifLoaded = this.getChunkAtIfLoadedMainThread(x, z);
                    if (ifLoaded != null) {
                        return ifLoaded;
                    }
                    // Paper end
        """);
        source.replace("before ServerChunkCache/getChunk(int, int, ChunkStatus, boolean)/call startTiming", "after ServerChunkCache/getChunk(int, int, ChunkStatus, boolean)/completablefuture", """
                    CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>> completablefuture = this.getChunkFutureMainThread(x, z, leastStatus, create, true); // Paper
        """);
        source.insert("before ServerChunkCache/getChunk(int, int, ChunkStatus, boolean)/member_reference", """
                    if (!completablefuture.isDone()) { // Paper
                        // Paper start - async chunk io/loading
                        ChunkPos pair = new ChunkPos(x1, z1); // Paper - Chunk priority
                        this.distanceManager.markUrgent(pair); // Paper - Chunk priority
                        this.level.asyncChunkTaskManager.raisePriority(x1, z1, com.destroystokyo.paper.io.PrioritizedTaskQueue.HIGHEST_PRIORITY);
                        com.destroystokyo.paper.io.chunk.ChunkTaskManager.pushChunkWait(this.level, x1, z1);
                        // Paper end
                        com.destroystokyo.paper.io.SyncLoadFinder.logSyncLoad(this.level, x1, z1); // Paper - sync load info
                        this.level.timings.syncChunkLoad.startTiming(); // Paper
        """);
        source.replace("after ServerChunkCache/getChunk(int, int, ChunkStatus, boolean)/member_reference", "before ServerChunkCache/getChunk(int, int, ChunkStatus, boolean)/call map", """
                        com.destroystokyo.paper.io.chunk.ChunkTaskManager.popChunkWait(); // Paper - async chunk debug
                        this.level.timings.syncChunkLoad.stopTiming(); // Paper
                        this.distanceManager.clearPriorityTickets(pair); // Paper - Chunk priority
                        this.distanceManager.clearUrgent(pair); // Paper - Chunk priority
                    } // Paper
        """);
        source.replace("before ServerChunkCache/getChunkNow(int, int)/string_literal", "after ServerChunkCache/getChunkNow(int, int)/if [3/6]", """
                    return this.getChunkAtIfLoadedMainThread(chunkX, chunkZ); // Paper - optimise for loaded chunks
        """);
        source.insert("before ServerChunkCache/getChunkFutureMainThread(int, int, ChunkStatus, boolean)", """
            private long syncLoadCounter; // Paper - prevent plugin unloads from removing our ticket

        """);
        source.insert("head ServerChunkCache/getChunkFutureMainThread(int, int, ChunkStatus, boolean)", """
                // Paper start - add isUrgent - old sig left in place for dirty nms plugins
                return getChunkFutureMainThread(chunkX, chunkZ, leastStatus, create, false);
            }
            private CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>> getChunkFutureMainThread(int chunkX, int chunkZ, ChunkStatus leastStatus, boolean create, boolean isUrgent) {
                // Paper end
        """);
        source.insert("before ServerChunkCache/getChunkFutureMainThread(int, int, ChunkStatus, boolean)/use create", """
                final Long identifier; // Paper - prevent plugin unloads from removing our ticket
        """);
        source.insert("after ServerChunkCache/getChunkFutureMainThread(int, int, ChunkStatus, boolean)/call addTicket", """
                    identifier = Long.valueOf(this.syncLoadCounter++); // Paper - prevent plugin unloads from removing our ticket
                    this.distanceManager.addTicket(TicketType.REQUIRED_LOAD, chunkcoordintpair, l, identifier); // Paper - prevent plugin unloads from removing our ticket
                    if (isUrgent) this.distanceManager.markUrgent(chunkcoordintpair); // Paper - Chunk priority
        """);
        source.insert("after ServerChunkCache/getChunkFutureMainThread(int, int, ChunkStatus, boolean)/call push", """
                        distanceManager.delayDistanceManagerTick = false; // Paper - Chunk priority - ensure this is never false
        """);
        source.insert("before ServerChunkCache/getChunkFutureMainThread(int, int, ChunkStatus, boolean)/throw", """
                            this.distanceManager.removeTicket(TicketType.REQUIRED_LOAD, chunkcoordintpair, l, identifier); // Paper
        """);
        source.insert("after ServerChunkCache/getChunkFutureMainThread(int, int, ChunkStatus, boolean)/if [3/4]", """

                } else { identifier = null; } // Paper - prevent plugin unloads from removing our ticket
                // Paper start - Chunk priority
                CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>> future = this.chunkAbsent(playerchunk, l) ? ChunkHolder.UNLOADED_CHUNK_FUTURE : playerchunk.getOrScheduleFuture(leastStatus, this.chunkMap);
                // Paper start - prevent plugin unloads from removing our ticket
                if (create && !currentlyUnloading) {
                    future.thenAcceptAsync((either) -> {
                        ServerChunkCache.this.distanceManager.removeTicket(TicketType.REQUIRED_LOAD, chunkcoordintpair, l, identifier);
                    }, ServerChunkCache.this.mainThreadProcessor);
        """);
        source.replace("after ServerChunkCache/getChunkFutureMainThread(int, int, ChunkStatus, boolean)/if [2/4]", "tail ServerChunkCache/getChunkFutureMainThread(int, int, ChunkStatus, boolean)", """
                // Paper end - prevent plugin unloads from removing our ticket
                if (isUrgent) {
                    future.thenAccept(either -> this.distanceManager.clearUrgent(chunkcoordintpair));
                }
                return future;
                // Paper end
        """);
        source.insert("head ServerChunkCache/runDistanceManagerUpdates()", """
                if (distanceManager.delayDistanceManagerTick) return false; // Paper - Chunk priority
                if (this.chunkMap.unloadingPlayerChunk) { LOGGER.error("Cannot tick distance manager while unloading playerchunks", new Throwable()); throw new IllegalStateException("Cannot tick distance manager while unloading playerchunks"); } // Paper
                co.aikar.timings.MinecraftTimings.distanceManagerTick.startTiming(); try { // Paper - add timings for distance manager
        """);
        source.insert("tail ServerChunkCache/runDistanceManagerUpdates()", """
                } finally { co.aikar.timings.MinecraftTimings.distanceManagerTick.stopTiming(); } // Paper - add timings for distance manager
        """);
        source.insert("before ServerChunkCache/isPositionTicking(long)", """
            // Paper start - helper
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
                        int chunkX = net.minecraft.server.MCUtil.getChunkCoordinate(player.getX());
                        int chunkZ = net.minecraft.server.MCUtil.getChunkCoordinate(player.getZ());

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
                    if (this.level.paperConfig.perPlayerMobSpawns) {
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
                        if ((true || this.level.isNaturalSpawningAllowed(chunkcoordintpair)) && this.chunkMap.anyPlayerCloseEnoughForSpawning(holder, chunkcoordintpair, false)) { // Paper - optimise anyPlayerCloseEnoughForSpawning // Paper - replace player chunk loader system
        """);
        source.replace("ServerChunkCache/tickChunks()/conditional_or", """
                            if (flag2 && (this.spawnEnemies || this.spawnFriendlies) && this.level.getWorldBorder().isWithinBounds(chunkcoordintpair) && this.chunkMap.anyPlayerCloseEnoughForSpawning(holder, chunkcoordintpair, true)) { // Spigot // Paper - optimise anyPlayerCloseEnoughForSpawning & optimise chunk tick iteration
        """);
        source.replace("before ServerChunkCache/tickChunks()/call toLong", "before ServerChunkCache/tickChunks()/call tickChunk", """
                            if (true || this.level.shouldTickBlocksAt(chunkcoordintpair.toLong())) { // Paper - replace player chunk loader system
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
        source.insert("before ServerChunkCache/MainThreadExecutor/pollTask()/if", """
                    boolean execChunkTask = com.destroystokyo.paper.io.chunk.ChunkTaskManager.pollChunkWaitQueue() || ServerChunkCache.this.level.asyncChunkTaskManager.pollNextChunkTask(); // Paper
                    ServerChunkCache.this.chunkMap.playerChunkManager.tickMidTick(); // Paper
        """);
        source.replace("ServerChunkCache/MainThreadExecutor/pollTask()/call pollTask", """
                        return super.pollTask() || execChunkTask; // Paper
        """);
        source.insert("before ServerChunkCache/MainThreadExecutor/pollTask()/call run", """
                    chunkMap.chunkLoadConversionCallbackExecutor.run(); // Paper - Add chunk load conversion callback executor to prevent deadlock due to recursion in the chunk task queue sorter
        """);
    }
}
