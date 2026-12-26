package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkProviderServer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """
        import com.destroystokyo.paper.exception.ServerInternalException;
        import org.apache.logging.log4j.LogManager;
        import org.apache.logging.log4j.Logger;
        """);
        source.replace("after ChunkProviderServer/b", "after ChunkProviderServer/c", """
            private static final List<ChunkStatus> c = ChunkStatus.a(); static final List<ChunkStatus> getPossibleChunkStatuses() { return ChunkProviderServer.c; } // Paper - OBFHELPER
        """);
        source.replace("after ChunkProviderServer/world", "after ChunkProviderServer/serverThread", """
            public final Thread serverThread; // Paper - private -> public
        """);
        source.replace("after ChunkProviderServer/lightEngine", "before ChunkProviderServer/playerChunkMap", """
            public final ChunkProviderServer.a serverThreadQueue; // Paper private -> public
        """);
        source.insert("after ChunkProviderServer/cacheChunk", """

            // Paper start
            final com.destroystokyo.paper.util.concurrent.WeakSeqLock loadedChunkMapSeqLock = new com.destroystokyo.paper.util.concurrent.WeakSeqLock();
            final it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap<Chunk> loadedChunkMap = new it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap<>(8192, 0.5f);

            private final Chunk[] lastLoadedChunks = new Chunk[4 * 4];
            private final long[] lastLoadedChunkKeys = new long[4 * 4];

            {
                java.util.Arrays.fill(this.lastLoadedChunkKeys, MCUtil.INVALID_CHUNK_KEY);
            }

            private static int getCacheKey(int x, int z) {
                return x & 3 | ((z & 3) << 2);
            }

            void addLoadedChunk(Chunk chunk) {
                this.loadedChunkMapSeqLock.acquireWrite();
                try {
                    this.loadedChunkMap.put(chunk.coordinateKey, chunk);
                } finally {
                    this.loadedChunkMapSeqLock.releaseWrite();
                }

                // rewrite cache if we have to
                // we do this since we also cache null chunks
                int cacheKey = getCacheKey(chunk.getPos().x, chunk.getPos().z);

                long cachedKey = this.lastLoadedChunkKeys[cacheKey];
                if (cachedKey == chunk.coordinateKey) {
                    this.lastLoadedChunks[cacheKey] = chunk;
                }
            }

            void removeLoadedChunk(Chunk chunk) {
                this.loadedChunkMapSeqLock.acquireWrite();
                try {
                    this.loadedChunkMap.remove(chunk.coordinateKey);
                } finally {
                    this.loadedChunkMapSeqLock.releaseWrite();
                }

                // rewrite cache if we have to
                // we do this since we also cache null chunks
                int cacheKey = getCacheKey(chunk.getPos().x, chunk.getPos().z);

                long cachedKey = this.lastLoadedChunkKeys[cacheKey];
                if (cachedKey == chunk.coordinateKey) {
                    this.lastLoadedChunks[cacheKey] = null;
                }
            }

            public Chunk getChunkAtIfLoadedMainThread(int x, int z) {
                int cacheKey = getCacheKey(x, z);
                long chunkKey = MCUtil.getCoordinateKey(x, z);

                long cachedKey = this.lastLoadedChunkKeys[cacheKey];
                if (cachedKey == chunkKey) {
                    return this.lastLoadedChunks[cacheKey];
                }

                Chunk ret = this.loadedChunkMap.get(chunkKey);

                this.lastLoadedChunkKeys[cacheKey] = chunkKey;
                this.lastLoadedChunks[cacheKey] = ret;

                return ret;
            }

            public Chunk getChunkAtIfLoadedMainThreadNoCache(int x, int z) {
                return this.loadedChunkMap.get(MCUtil.getCoordinateKey(x, z));
            }

            public Chunk getChunkAtMainThread(int x, int z) {
                Chunk ret = this.getChunkAtIfLoadedMainThread(x, z);
                if (ret != null) {
                    return ret;
                }
                return (Chunk)this.getChunkAt(x, z, ChunkStatus.FULL, true);
            }

            private long chunkFutureAwaitCounter;

            public void getEntityTickingChunkAsync(int x, int z, java.util.function.Consumer<Chunk> onLoad) {
                if (Thread.currentThread() != this.serverThread) {
                    this.serverThreadQueue.execute(() -> {
                        ChunkProviderServer.this.getEntityTickingChunkAsync(x, z, onLoad);
                    });
                    return;
                }
                this.getChunkFutureAsynchronously(x, z, 31, PlayerChunk::getEntityTickingFuture, onLoad);
            }

            public void getTickingChunkAsync(int x, int z, java.util.function.Consumer<Chunk> onLoad) {
                if (Thread.currentThread() != this.serverThread) {
                    this.serverThreadQueue.execute(() -> {
                        ChunkProviderServer.this.getTickingChunkAsync(x, z, onLoad);
                    });
                    return;
                }
                this.getChunkFutureAsynchronously(x, z, 32, PlayerChunk::getTickingFuture, onLoad);
            }

            public void getFullChunkAsync(int x, int z, java.util.function.Consumer<Chunk> onLoad) {
                if (Thread.currentThread() != this.serverThread) {
                    this.serverThreadQueue.execute(() -> {
                        ChunkProviderServer.this.getFullChunkAsync(x, z, onLoad);
                    });
                    return;
                }
                this.getChunkFutureAsynchronously(x, z, 33, PlayerChunk::getFullChunkFuture, onLoad);
            }

            private void getChunkFutureAsynchronously(int x, int z, int ticketLevel, Function<PlayerChunk, CompletableFuture<Either<Chunk, PlayerChunk.Failure>>> futureGet, java.util.function.Consumer<Chunk> onLoad) {
                if (Thread.currentThread() != this.serverThread) {
                    throw new IllegalStateException();
                }
                ChunkCoordIntPair chunkPos = new ChunkCoordIntPair(x, z);
                Long identifier = Long.valueOf(this.chunkFutureAwaitCounter++);
                this.addTicketAtLevel(TicketType.FUTURE_AWAIT, chunkPos, ticketLevel, identifier);
                this.tickDistanceManager();

                PlayerChunk chunk = this.playerChunkMap.getUpdatingChunk(chunkPos.pair());

                if (chunk == null) {
                    throw new IllegalStateException("Expected playerchunk " + chunkPos + " in world '" + this.world.getWorld().getName() + "'");
                }

                CompletableFuture<Either<Chunk, PlayerChunk.Failure>> future = futureGet.apply(chunk);

                future.whenCompleteAsync((either, throwable) -> {
                    try {
                        if (throwable != null) {
                            if (throwable instanceof ThreadDeath) {
                                throw (ThreadDeath)throwable;
                            }
                            MinecraftServer.LOGGER.fatal("Failed to complete future await for chunk " + chunkPos.toString() + " in world '" + ChunkProviderServer.this.world.getWorld().getName() + "'", throwable);
                        } else if (either.right().isPresent()) {
                            MinecraftServer.LOGGER.fatal("Failed to complete future await for chunk " + chunkPos.toString() + " in world '" + ChunkProviderServer.this.world.getWorld().getName() + "': " + either.right().get().toString());
                        }

                        try {
                            if (onLoad != null) {
                                playerChunkMap.callbackExecutor.execute(() -> {
                                    onLoad.accept(either == null ? null : either.left().orElse(null)); // indicate failure to the callback.
                                });
                            }
                        } catch (Throwable thr) {
                            if (thr instanceof ThreadDeath) {
                                throw (ThreadDeath)thr;
                            }
                            MinecraftServer.LOGGER.fatal("Load callback for future await failed " + chunkPos.toString() + " in world '" + ChunkProviderServer.this.world.getWorld().getName() + "'", thr);
                            return;
                        }
                    } finally {
                        // due to odd behaviour with CB unload implementation we need to have these AFTER the load callback.
                        ChunkProviderServer.this.addTicketAtLevel(TicketType.UNKNOWN, chunkPos, ticketLevel, chunkPos);
                        ChunkProviderServer.this.removeTicketAtLevel(TicketType.FUTURE_AWAIT, chunkPos, ticketLevel, identifier);
                    }
                }, this.serverThreadQueue);
            }
            // Paper end

            // Paper start - rewrite ticklistserver
            public final boolean isTickingReadyMainThread(BlockPosition pos) {
                PlayerChunk chunk = this.playerChunkMap.getUpdatingChunk(MCUtil.getCoordinateKey(pos));
                return chunk != null && chunk.isTickingReady();
            }
            // Paper end - rewrite ticklistserver

        """);
        source.insert("after ChunkProviderServer/<init>(WorldServer, File, DataFixer, DefinedStructureManager, Executor, ChunkGenerator<?>, int, WorldLoadListener, Supplier<WorldPersistentData>)", """

            // CraftBukkit start - properly implement isChunkLoaded
            public boolean isChunkLoaded(int chunkX, int chunkZ) {
                PlayerChunk chunk = this.playerChunkMap.getUpdatingChunk(ChunkCoordIntPair.pair(chunkX, chunkZ));
                if (chunk == null) {
                    return false;
                }
                return chunk.getFullChunk() != null;
            }
            // CraftBukkit end
        """);
        source.insert("before ChunkProviderServer/getChunkAt(int, int, ChunkStatus, boolean)", """
            // Paper start - "real" get chunk if loaded
            // Note: Partially copied from the getChunkAt method below
            @Nullable
            public Chunk getChunkAtIfCachedImmediately(int x, int z) {
                long k = ChunkCoordIntPair.pair(x, z);

                // Note: Bypass cache since we need to check ticket level, and to make this MT-Safe

                PlayerChunk playerChunk = this.getChunk(k);
                if (playerChunk == null) {
                    return null;
                }

                return playerChunk.getFullChunkIfCached();
            }

            @Nullable
            public Chunk getChunkAtIfLoadedImmediately(int x, int z) {
                long k = ChunkCoordIntPair.pair(x, z);

                if (Thread.currentThread() == this.serverThread) {
                    return this.getChunkAtIfLoadedMainThread(x, z);
                }

                Chunk ret = null;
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

            @Nullable
            public IChunkAccess getChunkAtImmediately(int x, int z) {
                long k = ChunkCoordIntPair.pair(x, z);

                // Note: Bypass cache to make this MT-Safe

                PlayerChunk playerChunk = this.getChunk(k);
                if (playerChunk == null) {
                    return null;
                }

                return playerChunk.getAvailableChunkNow();

            }

            private long asyncLoadSeqCounter;

            public CompletableFuture<Either<IChunkAccess, PlayerChunk.Failure>> getChunkAtAsynchronously(int x, int z, boolean gen, boolean isUrgent) {
                if (Thread.currentThread() != this.serverThread) {
                    CompletableFuture<Either<IChunkAccess, PlayerChunk.Failure>> future = new CompletableFuture<Either<IChunkAccess, PlayerChunk.Failure>>();
                    this.serverThreadQueue.execute(() -> {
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

                if (!com.destroystokyo.paper.PaperConfig.asyncChunks) {
                    world.getWorld().loadChunk(x, z, gen);
                    Chunk chunk = getChunkAtIfLoadedMainThread(x, z);
                    return CompletableFuture.completedFuture(chunk != null ? Either.left(chunk) : PlayerChunk.UNLOADED_CHUNK_ACCESS);
                }

                long k = ChunkCoordIntPair.pair(x, z);
                ChunkCoordIntPair chunkPos = new ChunkCoordIntPair(x, z);

                IChunkAccess ichunkaccess;

                // try cache
                for (int l = 0; l < 4; ++l) {
                    if (k == this.cachePos[l] && ChunkStatus.FULL == this.cacheStatus[l]) {
                        ichunkaccess = this.cacheChunk[l];
                        if (ichunkaccess != null) { // CraftBukkit - the chunk can become accessible in the meantime TODO for non-null chunks it might also make sense to check that the chunk's state hasn't changed in the meantime

                            // move to first in cache

                            for (int i1 = 3; i1 > 0; --i1) {
                                this.cachePos[i1] = this.cachePos[i1 - 1];
                                this.cacheStatus[i1] = this.cacheStatus[i1 - 1];
                                this.cacheChunk[i1] = this.cacheChunk[i1 - 1];
                            }

                            this.cachePos[0] = k;
                            this.cacheStatus[0] = ChunkStatus.FULL;
                            this.cacheChunk[0] = ichunkaccess;

                            return CompletableFuture.completedFuture(Either.left(ichunkaccess));
                        }
                    }
                }

                if (gen) {
                    return this.bringToFullStatusAsync(x, z, chunkPos, isUrgent);
                }

                IChunkAccess current = this.getChunkAtImmediately(x, z); // we want to bypass ticket restrictions
                if (current != null) {
                    if (!(current instanceof ProtoChunkExtension) && !(current instanceof net.minecraft.server.Chunk)) {
                        return CompletableFuture.completedFuture(PlayerChunk.UNLOADED_CHUNK_ACCESS);
                    }
                    // we know the chunk is at full status here (either in read-only mode or the real thing)
                    return this.bringToFullStatusAsync(x, z, chunkPos, isUrgent);
                }

                ChunkStatus status = world.getChunkProvider().playerChunkMap.getStatusOnDiskNoLoad(x, z);

                if (status != null && status != ChunkStatus.FULL) {
                    // does not exist on disk
                    return CompletableFuture.completedFuture(PlayerChunk.UNLOADED_CHUNK_ACCESS);
                }

                if (status == ChunkStatus.FULL) {
                    return this.bringToFullStatusAsync(x, z, chunkPos, isUrgent);
                }

                // status is null here

                // here we don't know what status it is and we're not supposed to generate
                // so we asynchronously load empty status
                return this.bringToStatusAsync(x, z, chunkPos, ChunkStatus.EMPTY, isUrgent).thenCompose((either) -> {
                    IChunkAccess chunk = either.left().orElse(null);
                    if (!(chunk instanceof ProtoChunkExtension) && !(chunk instanceof Chunk)) {
                        // the chunk on disk was not a full status chunk
                        return CompletableFuture.completedFuture(PlayerChunk.UNLOADED_CHUNK_ACCESS);
                    }
                    ; // bring to full status if required
                    return this.bringToFullStatusAsync(x, z, chunkPos, isUrgent);
                });
            }

            private CompletableFuture<Either<IChunkAccess, PlayerChunk.Failure>> bringToFullStatusAsync(int x, int z, ChunkCoordIntPair chunkPos, boolean isUrgent) {
                return this.bringToStatusAsync(x, z, chunkPos, ChunkStatus.FULL, isUrgent);
            }

            private CompletableFuture<Either<IChunkAccess, PlayerChunk.Failure>> bringToStatusAsync(int x, int z, ChunkCoordIntPair chunkPos, ChunkStatus status, boolean isUrgent) {
                CompletableFuture<Either<IChunkAccess, PlayerChunk.Failure>> future = this.getChunkFutureMainThread(x, z, status, true, isUrgent);
                Long identifier = Long.valueOf(this.asyncLoadSeqCounter++);
                int ticketLevel = MCUtil.getTicketLevelFor(status);
                this.addTicketAtLevel(TicketType.ASYNC_LOAD, chunkPos, ticketLevel, identifier);

                return future.thenComposeAsync((Either<IChunkAccess, PlayerChunk.Failure> either) -> {
                    // either left -> success
                    // either right -> failure

                    this.removeTicketAtLevel(TicketType.ASYNC_LOAD, chunkPos, ticketLevel, identifier);
                    this.addTicketAtLevel(TicketType.UNKNOWN, chunkPos, ticketLevel, chunkPos); // allow unloading

                    Optional<PlayerChunk.Failure> failure = either.right();

                    if (failure.isPresent()) {
                        // failure
                        throw new IllegalStateException("Chunk failed to load: " + failure.get().toString());
                    }

                    return CompletableFuture.completedFuture(either);
                }, this.serverThreadQueue);
            }

            public <T> void addTicketAtLevel(TicketType<T> ticketType, ChunkCoordIntPair chunkPos, int ticketLevel, T identifier) {
                this.chunkMapDistance.addTicketAtLevel(ticketType, chunkPos, ticketLevel, identifier);
            }

            public <T> void removeTicketAtLevel(TicketType<T> ticketType, ChunkCoordIntPair chunkPos, int ticketLevel, T identifier) {
                this.chunkMapDistance.removeTicketAtLevel(ticketType, chunkPos, ticketLevel, identifier);
            }

            public boolean markUrgent(ChunkCoordIntPair coords) {
                return this.chunkMapDistance.markUrgent(coords);
            }

            public boolean markHighPriority(ChunkCoordIntPair coords, int priority) {
                return this.chunkMapDistance.markHighPriority(coords, priority);
            }

            public void markAreaHighPriority(ChunkCoordIntPair center, int priority, int radius) {
                this.chunkMapDistance.markAreaHighPriority(center, priority, radius);
            }

            public void clearAreaPriorityTickets(ChunkCoordIntPair center, int radius) {
                this.chunkMapDistance.clearAreaPriorityTickets(center, radius);
            }

            public void clearPriorityTickets(ChunkCoordIntPair coords) {
                this.chunkMapDistance.clearPriorityTickets(coords);
            }
            // Paper end

        """);
        source.insert("after ChunkProviderServer/getChunkAt(int, int, ChunkStatus, boolean)/i", """
                final int x = i; final int z = j; // Paper - conflict on variable change
        """);
        source.insert("before ChunkProviderServer/getChunkAt(int, int, ChunkStatus, boolean)/gameprofilerfiller", """
                    // Paper start - optimise for loaded chunks
                    Chunk ifLoaded = this.getChunkAtIfLoadedMainThread(i, j);
                    if (ifLoaded != null) {
                        return ifLoaded;
                    }
                    // Paper end
        """);
        source.replace("ChunkProviderServer/getChunkAt(int, int, ChunkStatus, boolean)/conditional_or", """
                            if (ichunkaccess != null) { // CraftBukkit - the chunk can become accessible in the meantime TODO for non-null chunks it might also make sense to check that the chunk's state hasn't changed in the meantime
        """);
        source.replace("ChunkProviderServer/getChunkAt(int, int, ChunkStatus, boolean)/completablefuture", """
                    CompletableFuture<Either<IChunkAccess, PlayerChunk.Failure>> completablefuture = this.getChunkFutureMainThread(i, j, chunkstatus, flag, true); // Paper
        """);
        source.insert("before ChunkProviderServer/getChunkAt(int, int, ChunkStatus, boolean)/call awaitTasks", """
                    if (!completablefuture.isDone()) { // Paper
                        // Paper start - async chunk io/loading
                        ChunkCoordIntPair pair = new ChunkCoordIntPair(x, z);
                        this.chunkMapDistance.markUrgent(pair);
                        this.world.asyncChunkTaskManager.raisePriority(x, z, com.destroystokyo.paper.io.PrioritizedTaskQueue.HIGHEST_PRIORITY);
                        com.destroystokyo.paper.io.chunk.ChunkTaskManager.pushChunkWait(this.world, x, z);
                        // Paper end
                        com.destroystokyo.paper.io.SyncLoadFinder.logSyncLoad(this.world, x, z); // Paper - sync load info
                        this.world.timings.syncChunkLoad.startTiming(); // Paper
        """);
        source.insert("before ChunkProviderServer/getChunkAt(int, int, ChunkStatus, boolean)/call map", """
                        com.destroystokyo.paper.io.chunk.ChunkTaskManager.popChunkWait(); // Paper - async chunk debug
                        this.world.timings.syncChunkLoad.stopTiming(); // Paper
                        this.chunkMapDistance.clearPriorityTickets(pair); // Paper
                        this.chunkMapDistance.clearUrgent(pair); // Paper
                    } // Paper
        """);
        source.replace("before ChunkProviderServer/a(int, int)/call c", "after ChunkProviderServer/a(int, int)/if [3/6]", """
                    return this.getChunkAtIfLoadedMainThread(i, j); // Paper - optimise for loaded chunks
        """);
        source.insert("head ChunkProviderServer/getChunkFutureMainThread(int, int, ChunkStatus, boolean)", """
                // Paper start - add isUrgent - old sig left in place for dirty nms plugins
                return getChunkFutureMainThread(i, j, chunkstatus, flag, false);
            }
            private CompletableFuture<Either<IChunkAccess, PlayerChunk.Failure>> getChunkFutureMainThread(int i, int j, ChunkStatus chunkstatus, boolean flag, boolean isUrgent) {
                // Paper end
        """);
        source.replace("ChunkProviderServer/getChunkFutureMainThread(int, int, ChunkStatus, boolean)/use flag", """
                // CraftBukkit start - don't add new ticket for currently unloading chunk
                boolean currentlyUnloading = false;
                if (playerchunk != null) {
                    PlayerChunk.State oldChunkState = PlayerChunk.getChunkState(playerchunk.oldTicketLevel);
                    PlayerChunk.State currentChunkState = PlayerChunk.getChunkState(playerchunk.getTicketLevel());
                    currentlyUnloading = (oldChunkState.isAtLeast(PlayerChunk.State.BORDER) && !currentChunkState.isAtLeast(PlayerChunk.State.BORDER));
                }
                if (flag && !currentlyUnloading) {
                    // CraftBukkit end
        """);
        source.insert("after ChunkProviderServer/getChunkFutureMainThread(int, int, ChunkStatus, boolean)/access UNKNOWN", """
                    if (isUrgent) this.chunkMapDistance.markUrgent(chunkcoordintpair); // Paper
        """);
        source.insert("after ChunkProviderServer/getChunkFutureMainThread(int, int, ChunkStatus, boolean)/call enter", """
                        chunkMapDistance.delayDistanceManagerTick = false; // Paper - ensure this is never false
        """);
        source.replace("after ChunkProviderServer/getChunkFutureMainThread(int, int, ChunkStatus, boolean)/if [1/3]", "tail ChunkProviderServer/getChunkFutureMainThread(int, int, ChunkStatus, boolean)", """
                // Paper start
                CompletableFuture<Either<IChunkAccess, PlayerChunk.Failure>> future = this.a(playerchunk, l) ? PlayerChunk.UNLOADED_CHUNK_ACCESS_FUTURE : playerchunk.a(chunkstatus, this.playerChunkMap);
                if (isUrgent) {
                    future.thenAccept(either -> this.chunkMapDistance.clearUrgent(chunkcoordintpair));
                }
                return future;
                // Paper end
        """);
        source.replace("head ChunkProviderServer/a(PlayerChunk, int)", "tail ChunkProviderServer/a(PlayerChunk, int)", """
                return playerchunk == null || playerchunk.oldTicketLevel > i; // CraftBukkit using oldTicketLevel for isLoaded checks
        """);
        source.replace("before ChunkProviderServer/tickDistanceManager()", "head ChunkProviderServer/tickDistanceManager()", """
            public boolean tickDistanceManager() { // Paper - public
                if (chunkMapDistance.delayDistanceManagerTick) return false; // Paper
        """);
        source.replace("before ChunkProviderServer/a(Entity)", "tail ChunkProviderServer/a(Entity)", """
            public final boolean isInEntityTickingChunk(Entity entity) { return this.a(entity); } // Paper - OBFHELPER
            @Override public boolean a(Entity entity) {
                // Paper start - optimize is ticking ready type functions
                // entity ticking
                PlayerChunk playerChunk = this.getChunk(MCUtil.getCoordinateKey(entity));
                return playerChunk != null && playerChunk.isEntityTickingReady();
                // Paper end - optimize is ticking ready type functions
        """);
        source.replace("before ChunkProviderServer/a(ChunkCoordIntPair)", "tail ChunkProviderServer/a(ChunkCoordIntPair)", """
            public final boolean isEntityTickingChunk(ChunkCoordIntPair chunkcoordintpair) { return this.a(chunkcoordintpair); } // Paper - OBFHELPER
            @Override public boolean a(ChunkCoordIntPair chunkcoordintpair) {
                // Paper start - optimize is ticking ready type functions
                // is entity ticking ready
                PlayerChunk playerChunk = this.getChunk(MCUtil.getCoordinateKey(chunkcoordintpair));
                return playerChunk != null && playerChunk.isEntityTickingReady();
                // Paper end - optimize is ticking ready type functions
        """);
        source.replace("before ChunkProviderServer/a(BlockPosition)/i", "tail ChunkProviderServer/a(BlockPosition)", """
                // Paper start - optimize is ticking ready type functions
                // is ticking ready
                PlayerChunk playerChunk = this.getChunk(MCUtil.getCoordinateKey(blockposition));
                return playerChunk != null && playerChunk.isTickingReady();
                // Paper end - optimize is ticking ready type functions
        """);
        source.replace("head ChunkProviderServer/b(Entity)", "tail ChunkProviderServer/b(Entity)", """
                // Paper start - optimize is ticking ready type functions
                // is full chunk ready
                PlayerChunk playerChunk = this.getChunk(MCUtil.getCoordinateKey(entity));
                return playerChunk != null && playerChunk.isFullChunkReady();
                // Paper end - optimize is ticking ready type functions
        """);
        source.insert("before ChunkProviderServer/save(boolean)/call save", """
                try (co.aikar.timings.Timing timed = world.timings.chunkSaveData.startTiming()) { // Paper - Timings
        """);
        source.insert("tail ChunkProviderServer/save(boolean)", """
                } // Paper - Timings
        """);
        source.insert("after ChunkProviderServer/save(boolean)", """

            // Paper start - duplicate save, but call incremental
            public void saveIncrementally() {
                this.tickDistanceManager();
                try (co.aikar.timings.Timing timed = world.timings.chunkSaveData.startTiming()) { // Paper - Timings
                    this.playerChunkMap.saveIncrementally();
                } // Paper - Timings
            }
            // Paper end
        """);
        source.replace("head ChunkProviderServer/close()/block", "after ChunkProviderServer/close()/call save", """
                // CraftBukkit start
                close(true);
            }

            public void close(boolean save) throws IOException {
                if (save) {
                    this.save(true);
                }
                // CraftBukkit end
        """);
        source.replace("before ChunkProviderServer/tick(BooleanSupplier)", "head ChunkProviderServer/tick(BooleanSupplier)", """
            // CraftBukkit start - modelled on below
            public void purgeUnload() {
        """);
        source.insert("after ChunkProviderServer/tick(BooleanSupplier)/call tickDistanceManager", """
                this.world.getMethodProfiler().exitEnter("unload");
                this.playerChunkMap.unloadChunks(() -> true);
                this.world.getMethodProfiler().exit();
                this.clearCache();
            }
            // CraftBukkit end

            public void tick(BooleanSupplier booleansupplier) {
                this.world.getMethodProfiler().enter("purge");
                this.world.timings.doChunkMap.startTiming(); // Spigot
                this.chunkMapDistance.purgeTickets();
                this.world.getMinecraftServer().midTickLoadChunks(); // Paper
                this.tickDistanceManager();
                this.world.timings.doChunkMap.stopTiming(); // Spigot
        """);
        source.insert("before ChunkProviderServer/tick(BooleanSupplier)/call tickChunks", """
                this.world.timings.chunks.startTiming(); // Paper - timings
        """);
        source.insert("after ChunkProviderServer/tick(BooleanSupplier)/call tickChunks", """
                this.world.timings.chunks.stopTiming(); // Paper - timings
                this.world.timings.doChunkUnload.startTiming(); // Spigot
        """);
        source.insert("before ChunkProviderServer/tick(BooleanSupplier)/call exit", """
                this.world.getMinecraftServer().midTickLoadChunks(); // Paper
                this.world.timings.doChunkUnload.stopTiming(); // Spigot
        """);
        source.replace("after ChunkProviderServer/tickChunks()/flag", "after ChunkProviderServer/tickChunks()/flag1", """
                boolean flag1 = this.world.getGameRules().getBoolean(GameRules.DO_MOB_SPAWNING) && !world.getPlayers().isEmpty(); // CraftBukkit
        """);
        source.insert("after ChunkProviderServer/tickChunks()/use flag", """
                    // Paper start - optimize isOutisdeRange
                    PlayerChunkMap playerChunkMap = this.playerChunkMap;
                    for (EntityPlayer player : this.world.players) {
                        if (!player.affectsSpawning || player.isSpectator()) {
                            playerChunkMap.playerMobSpawnMap.remove(player);
                            continue;
                        }

                        int viewDistance = this.playerChunkMap.getEffectiveViewDistance();

                        // copied and modified from isOutisdeRange
                        int chunkRange = world.spigotConfig.mobSpawnRange;
                        chunkRange = (chunkRange > viewDistance) ? (byte)viewDistance : chunkRange;
                        chunkRange = (chunkRange > ChunkMapDistance.MOB_SPAWN_RANGE) ? ChunkMapDistance.MOB_SPAWN_RANGE : chunkRange;

                        com.destroystokyo.paper.event.entity.PlayerNaturallySpawnCreaturesEvent event = new com.destroystokyo.paper.event.entity.PlayerNaturallySpawnCreaturesEvent(player.getBukkitEntity(), (byte)chunkRange);
                        event.callEvent();
                        if (event.isCancelled() || event.getSpawnRadius() < 0 || playerChunkMap.playerChunkTickRangeMap.getLastViewDistance(player) == -1) {
                            playerChunkMap.playerMobSpawnMap.remove(player);
                            continue;
                        }

                        int range = Math.min(event.getSpawnRadius(), 32); // limit to max view distance
                        int chunkX = net.minecraft.server.MCUtil.getChunkCoordinate(player.locX());
                        int chunkZ = net.minecraft.server.MCUtil.getChunkCoordinate(player.locZ());

                        playerChunkMap.playerMobSpawnMap.addOrUpdate(player, chunkX, chunkZ, range);
                        player.lastEntitySpawnRadiusSquared = (double)((range << 4) * (range << 4)); // used in isOutsideRange
                    }
                    // Paper end - optimize isOutisdeRange
        """);
        source.replace("ChunkProviderServer/tickChunks()/flag2", """
                    // CraftBukkit start - Other mob type spawn tick rate
                    boolean spawnAnimalThisTick = world.ticksPerAnimalSpawns != 0L && worlddata.getTime() % world.ticksPerAnimalSpawns == 0L;
                    boolean spawnMonsterThisTick = world.ticksPerMonsterSpawns != 0L && worlddata.getTime() % world.ticksPerMonsterSpawns == 0L;
                    boolean spawnWaterThisTick = world.ticksPerWaterSpawns != 0L && worlddata.getTime() % world.ticksPerWaterSpawns == 0L;
                    boolean spawnAmbientThisTick = world.ticksPerAmbientSpawns != 0L && worlddata.getTime() % world.ticksPerAmbientSpawns == 0L;
                    boolean flag2 = spawnAnimalThisTick;
                    // CraftBukkit end
        """);
        source.insert("before ChunkProviderServer/tickChunks()/l", """
                    this.world.timings.countNaturalMobs.startTiming(); // Paper - timings
        """);
        source.replace("ChunkProviderServer/tickChunks()/call l", """
                    // Paper start - per player mob spawning
                    int[] worldMobCount;
                    if (this.playerChunkMap.playerMobDistanceMap != null) {
                        // update distance map
                        this.world.timings.playerMobDistanceMapUpdate.startTiming();
                        this.playerChunkMap.playerMobDistanceMap.update(this.world.players, this.playerChunkMap.viewDistance);
                        this.world.timings.playerMobDistanceMapUpdate.stopTiming();
                        // re-set mob counts
                        for (EntityPlayer player : this.world.players) {
                            Arrays.fill(player.mobCounts, 0);
                        }
                        worldMobCount = this.world.countMobs(true);
                    } else {
                        worldMobCount = this.world.countMobs(false);
                    }
                    // Paper end
        """);
        source.insert("before ChunkProviderServer/tickChunks()/call exit [1/5]", """
                    this.world.timings.countNaturalMobs.stopTiming(); // Paper - timings
        """);
        source.replace("ChunkProviderServer/tickChunks()/call f", """
                    // Paper - replaced by above
                    final int[] chunksTicked = {0}; this.playerChunkMap.forEachVisibleChunk((playerchunk) -> { // Paper - safe iterator incase chunk loads, also no wrapping
        """);
        source.insert("before ChunkProviderServer/tickChunks()/call a [1/3]", """
                            this.world.timings.broadcastChunkUpdates.startTiming(); // Paper - timings
        """);
        source.insert("after ChunkProviderServer/tickChunks()/call a [1/3]", """
                            this.world.timings.broadcastChunkUpdates.stopTiming(); // Paper - timings
        """);
        source.replace("before ChunkProviderServer/tickChunks()/call isOutsideOfRange", "before ChunkProviderServer/tickChunks()/plus", """
                            if (!this.playerChunkMap.isOutsideOfRange(playerchunk, chunkcoordintpair, false)) { // Paper - optimise isOutsideOfRange
                                // Paper end
        """);
        source.replace("after ChunkProviderServer/tickChunks()/plus", "after ChunkProviderServer/tickChunks()/call getPos", """
                                if (flag1 && (this.allowMonsters || this.allowAnimals) && this.world.getWorldBorder().isInBounds(chunk.getPos()) && !this.playerChunkMap.isOutsideOfRange(playerchunk, chunkcoordintpair, true)) { // Spigot // Paper - optimise isOutsideOfRange
        """);
        source.insert("before ChunkProviderServer/tickChunks()/aenumcreaturetype1", """
                                    this.world.timings.mobSpawn.startTiming(); // Spigot
        """);
        source.insert("before ChunkProviderServer/tickChunks()/call c", """
                                        // CraftBukkit start - Use per-world spawn limits
                                        boolean spawnThisTick = true;
                                        int limit = enumcreaturetype.b();
                                        switch (enumcreaturetype) {
                                            case MONSTER:
                                                spawnThisTick = spawnMonsterThisTick;
                                                limit = world.getWorld().getMonsterSpawnLimit();
                                                break;
                                            case CREATURE:
                                                spawnThisTick = spawnAnimalThisTick;
                                                limit = world.getWorld().getAnimalSpawnLimit();
                                                break;
                                            case WATER_CREATURE:
                                                spawnThisTick = spawnWaterThisTick;
                                                limit = world.getWorld().getWaterAnimalSpawnLimit();
                                                break;
                                            case AMBIENT:
                                                spawnThisTick = spawnAmbientThisTick;
                                                limit = world.getWorld().getAmbientSpawnLimit();
                                                break;
                                        }

                                        if (!spawnThisTick || limit == 0) {
                                            continue;
                                        }
                                        // CraftBukkit end

        """);
        source.replace("ChunkProviderServer/tickChunks()/k1", """
                                            int k1 = limit * l / ChunkProviderServer.b; // CraftBukkit - use per-world limits
        """);
        source.replace("before ChunkProviderServer/tickChunks()/less_than_equal", "after ChunkProviderServer/tickChunks()/use blockposition", """
                                            // Paper start - only allow spawns upto the limit per chunk and update count afterwards
                                            int currEntityCount = worldMobCount[enumcreaturetype.ordinal()];
                                            int difference = k1 - currEntityCount;

                                            if (this.world.paperConfig.perPlayerMobSpawns) {
                                                int minDiff = Integer.MAX_VALUE;
                                                for (EntityPlayer entityplayer : this.playerChunkMap.playerMobDistanceMap.getPlayersInRange(chunk.getPos())) {
                                                    minDiff = Math.min(limit - this.playerChunkMap.getMobCountNear(entityplayer, enumcreaturetype), minDiff);
                                                }
                                                difference = (minDiff == Integer.MAX_VALUE) ? 0 : minDiff;
                                            }

                                            if (difference > 0) {
                                                int spawnCount = SpawnerCreature.spawnMobs(enumcreaturetype, this.world, chunk, blockposition, difference,
                                                    this.world.paperConfig.perPlayerMobSpawns ? this.playerChunkMap::updatePlayerMobTypeMap : null);
                                                worldMobCount[enumcreaturetype.ordinal()] += spawnCount;
                                                // Paper end
        """);
        source.insert("before ChunkProviderServer/tickChunks()/call exit [3/5]", """
                                    this.world.timings.mobSpawn.stopTiming(); // Spigot
        """);
        source.insert("before ChunkProviderServer/tickChunks()/use k", """
                                this.world.timings.chunkTicks.startTiming(); // Spigot // Paper
        """);
        source.insert("after ChunkProviderServer/tickChunks()/use k", """
                                this.world.timings.chunkTicks.stopTiming(); // Spigot // Paper
                                if (chunksTicked[0]++ % 10 == 0) this.world.getMinecraftServer().midTickLoadChunks(); // Paper
        """);
        source.insert("before ChunkProviderServer/tickChunks()/call doMobSpawning", """
                        try (co.aikar.timings.Timing ignored = this.world.timings.miscMobSpawning.startTiming()) { // Paper - timings
        """);
        source.insert("after ChunkProviderServer/tickChunks()/call doMobSpawning", """
                        } // Paper - timings
        """);
        source.insert("before ChunkProviderServer/a/executeNext()", """
                // Paper start
                private long lastMidTickChunkTask = 0;
                public boolean pollChunkLoadTasks() {
                    if (com.destroystokyo.paper.io.chunk.ChunkTaskManager.pollChunkWaitQueue() || ChunkProviderServer.this.world.asyncChunkTaskManager.pollNextChunkTask()) {
                        try {
                            ChunkProviderServer.this.tickDistanceManager();
                        } finally {
                            // from below: process pending Chunk loadCallback() and unloadCallback() after each run task
                            playerChunkMap.callbackExecutor.run();
                        }
                        return true;
                    }
                    return false;
                }
                public void midTickLoadChunks() {
                    MinecraftServer server = ChunkProviderServer.this.world.getMinecraftServer();
                    // always try to load chunks, restrain generation/other updates only. don't count these towards tick count
                    //noinspection StatementWithEmptyBody
                    while (pollChunkLoadTasks()) {}

                    if (System.nanoTime() - lastMidTickChunkTask < 200000) {
                        return;
                    }

                    for (;server.midTickChunksTasksRan < com.destroystokyo.paper.PaperConfig.midTickChunkTasks && server.canSleepForTick();) {
                        if (this.executeNext()) {
                            server.midTickChunksTasksRan++;
                            lastMidTickChunkTask = System.nanoTime();
                        } else {
                            break;
                        }
                    }
                }
                // Paper end

        """);
        source.insert("before ChunkProviderServer/a/executeNext()/if", """
                // CraftBukkit start - process pending Chunk loadCallback() and unloadCallback() after each run task
                try {
                    boolean execChunkTask = com.destroystokyo.paper.io.chunk.ChunkTaskManager.pollChunkWaitQueue() || ChunkProviderServer.this.world.asyncChunkTaskManager.pollNextChunkTask(); // Paper
        """);
        source.replace("before ChunkProviderServer/a/executeNext()/call queueUpdate", "after ChunkProviderServer/a/executeNext()/call executeNext", """
                        //ChunkProviderServer.this.lightEngine.queueUpdate(); // Paper - not needed
                        return super.executeNext() || execChunkTask; // Paper
        """);
        source.insert("tail ChunkProviderServer/a/executeNext()", """
                } finally {
                    playerChunkMap.chunkLoadConversionCallbackExecutor.run(); // Paper - Add chunk load conversion callback executor to prevent deadlock due to recursion in the chunk task queue sorter
                    playerChunkMap.callbackExecutor.run();
                }
                // CraftBukkit end
        """);
    }
}
