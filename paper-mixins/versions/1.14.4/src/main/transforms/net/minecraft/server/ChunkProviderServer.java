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
        source.replace("after ChunkProviderServer/lightEngine", "before ChunkProviderServer/playerChunkMap", """
            public final ChunkProviderServer.a serverThreadQueue; // Paper private -> public
        """);
        source.insert("before ChunkProviderServer/getChunkAt(int, int, ChunkStatus, boolean)", """
            // Paper start - "real" get chunk if loaded
            // Note: Partially copied from the getChunkAt method below
            @Nullable
            public Chunk getChunkAtIfCachedImmediately(int x, int z) {
                long k = ChunkCoordIntPair.pair(x, z);

                // Note: Bypass cache to make this MT-Safe

                PlayerChunk playerChunk = this.getChunk(k);
                if (playerChunk == null) {
                    return null;
                }

                return playerChunk.getFullChunkIfCached();
            }

            @Nullable
            public Chunk getChunkAtIfLoadedImmediately(int x, int z) {
                long k = ChunkCoordIntPair.pair(x, z);

                // Note: Bypass cache since we need to check ticket level, and to make this MT-Safe

                PlayerChunk playerChunk = this.getChunk(k);
                if (playerChunk == null) {
                    return null;
                }

                return playerChunk.getFullChunk();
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

            public void getChunkAtAsynchronously(int x, int z, boolean gen, java.util.function.Consumer<Chunk> onComplete) {
                if (Thread.currentThread() != this.serverThread) {
                    this.serverThreadQueue.execute(() -> {
                        this.getChunkAtAsynchronously(x, z, gen, onComplete);
                    });
                    return;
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

                            onComplete.accept((Chunk)ichunkaccess);

                            return;
                        }
                    }
                }

                if (gen) {
                    this.bringToFullStatusAsync(x, z, chunkPos, onComplete);
                    return;
                }

                IChunkAccess current = this.getChunkAtImmediately(x, z); // we want to bypass ticket restrictions
                if (current != null) {
                    if (!(current instanceof ProtoChunkExtension) && !(current instanceof net.minecraft.server.Chunk)) {
                        onComplete.accept(null); // the chunk is not gen'd
                        return;
                    }
                    // we know the chunk is at full status here (either in read-only mode or the real thing)
                    this.bringToFullStatusAsync(x, z, chunkPos, onComplete);
                    return;
                }

                ChunkStatus status = world.getChunkProvider().playerChunkMap.getStatusOnDiskNoLoad(x, z);

                if (status != null && status != ChunkStatus.FULL) {
                    // does not exist on disk
                    onComplete.accept(null);
                    return;
                }

                if (status == ChunkStatus.FULL) {
                    this.bringToFullStatusAsync(x, z, chunkPos, onComplete);
                    return;
                }

                // status is null here

                // here we don't know what status it is and we're not supposed to generate
                // so we asynchronously load empty status

                this.bringToStatusAsync(x, z, chunkPos, ChunkStatus.EMPTY, (IChunkAccess chunk) -> {
                    if (!(chunk instanceof ProtoChunkExtension) && !(chunk instanceof net.minecraft.server.Chunk)) {
                        // the chunk on disk was not a full status chunk
                        onComplete.accept(null);
                        return;
                    }
                    this.bringToFullStatusAsync(x, z, chunkPos, onComplete); // bring to full status if required
                });
            }

            private void bringToFullStatusAsync(int x, int z, ChunkCoordIntPair chunkPos, java.util.function.Consumer<Chunk> onComplete) {
                this.bringToStatusAsync(x, z, chunkPos, ChunkStatus.FULL, (java.util.function.Consumer)onComplete);
            }

            private void bringToStatusAsync(int x, int z, ChunkCoordIntPair chunkPos, ChunkStatus status, java.util.function.Consumer<IChunkAccess> onComplete) {
                CompletableFuture<Either<IChunkAccess, PlayerChunk.Failure>> future = this.getChunkFutureMainThread(x, z, status, true);
                Long identifier = Long.valueOf(this.asyncLoadSeqCounter++);
                int ticketLevel = MCUtil.getTicketLevelFor(status);
                this.addTicketAtLevel(TicketType.ASYNC_LOAD, chunkPos, ticketLevel, identifier);

                future.whenCompleteAsync((Either<IChunkAccess, PlayerChunk.Failure> either, Throwable throwable) -> {
                    // either left -> success
                    // either right -> failure

                    if (throwable != null) {
                        throw new RuntimeException(throwable);
                    }

                    this.removeTicketAtLevel(TicketType.ASYNC_LOAD, chunkPos, ticketLevel, identifier);
                    this.addTicketAtLevel(TicketType.UNKNOWN, chunkPos, ticketLevel, chunkPos); // allow unloading

                    Optional<PlayerChunk.Failure> failure = either.right();

                    if (failure.isPresent()) {
                        // failure
                        throw new IllegalStateException("Chunk failed to load: " + failure.get().toString());
                    }

                    onComplete.accept(either.left().get());

                }, this.serverThreadQueue);
            }

            public <T> void addTicketAtLevel(TicketType<T> ticketType, ChunkCoordIntPair chunkPos, int ticketLevel, T identifier) {
                this.chunkMapDistance.addTicketAtLevel(ticketType, chunkPos, ticketLevel, identifier);
            }

            public <T> void removeTicketAtLevel(TicketType<T> ticketType, ChunkCoordIntPair chunkPos, int ticketLevel, T identifier) {
                this.chunkMapDistance.removeTicketAtLevel(ticketType, chunkPos, ticketLevel, identifier);
            }
            // Paper end

        """);
        source.insert("after ChunkProviderServer/getChunkAt(int, int, ChunkStatus, boolean)/i", """
                final int x = i; final int z = j; // Paper - conflict on variable change
        """);
        source.replace("ChunkProviderServer/getChunkAt(int, int, ChunkStatus, boolean)/conditional_or", """
                            if (ichunkaccess != null) { // CraftBukkit - the chunk can become accessible in the meantime TODO for non-null chunks it might also make sense to check that the chunk's state hasn't changed in the meantime
        """);
        source.insert("before ChunkProviderServer/getChunkAt(int, int, ChunkStatus, boolean)/call awaitTasks", """
                    if (!completablefuture.isDone()) { // Paper
                        // Paper start - async chunk io/loading
                        this.world.asyncChunkTaskManager.raisePriority(x, z, com.destroystokyo.paper.io.PrioritizedTaskQueue.HIGHEST_PRIORITY);
                        com.destroystokyo.paper.io.chunk.ChunkTaskManager.pushChunkWait(this.world, x, z);
                        // Paper end
                        com.destroystokyo.paper.io.SyncLoadFinder.logSyncLoad(this.world, x, z); // Paper - sync load info
                        this.world.timings.chunkAwait.startTiming(); // Paper
        """);
        source.insert("before ChunkProviderServer/getChunkAt(int, int, ChunkStatus, boolean)/call map", """
                        com.destroystokyo.paper.io.chunk.ChunkTaskManager.popChunkWait(); // Paper - async chunk debug
                        this.world.timings.chunkAwait.stopTiming(); // Paper
                    } // Paper
        """);
        source.replace("ChunkProviderServer/a(int, int)/either", """
                        Either<IChunkAccess, PlayerChunk.Failure> either = (Either) playerchunk.b(ChunkStatus.FULL).getNow(null); // Craftbukkit - decompile error
        """);
        source.replace("ChunkProviderServer/a(int, int)/call left", """
                            IChunkAccess ichunkaccess1 = (IChunkAccess) either.left().orElse(null); // Craftbukkit - decompile error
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
        source.replace("head ChunkProviderServer/a(PlayerChunk, int)", "tail ChunkProviderServer/a(PlayerChunk, int)", """
                return playerchunk == null || playerchunk.oldTicketLevel > i; // CraftBukkit using oldTicketLevel for isLoaded checks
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
                this.world.timings.doChunkUnload.stopTiming(); // Spigot
        """);
        source.replace("after ChunkProviderServer/tickChunks()/flag", "after ChunkProviderServer/tickChunks()/flag1", """
                boolean flag1 = this.world.getGameRules().getBoolean(GameRules.DO_MOB_SPAWNING) && !world.getPlayers().isEmpty(); // CraftBukkit
        """);
        source.replace("ChunkProviderServer/tickChunks()/flag2", """
                    boolean flag2 = world.ticksPerAnimalSpawns != 0L && worlddata.getTime() % world.ticksPerAnimalSpawns == 0L; // CraftBukkit // PAIL: TODO monster ticks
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
        source.insert("before ChunkProviderServer/tickChunks()/call a [1/3]", """
                            this.world.timings.broadcastChunkUpdates.startTiming(); // Paper - timings
        """);
        source.insert("after ChunkProviderServer/tickChunks()/call a [1/3]", """
                            this.world.timings.broadcastChunkUpdates.stopTiming(); // Paper - timings
        """);
        source.replace("before ChunkProviderServer/tickChunks()/call isOutsideOfRange", "before ChunkProviderServer/tickChunks()/plus", """
                            // Paper start - timings
                            this.world.timings.chunkRangeCheckBig.startTiming();
                            // note: this is just a copy of the expression in the if
                            boolean bigRadiusOutsideRange = !this.playerChunkMap.isOutsideOfRange(chunkcoordintpair);
                            this.world.timings.chunkRangeCheckBig.stopTiming();
                            if (bigRadiusOutsideRange) {
                                // Paper end
        """);
        source.replace("after ChunkProviderServer/tickChunks()/plus", "after ChunkProviderServer/tickChunks()/call getPos", """
                                // Paper start - timings
                                this.world.timings.chunkRangeCheckSmall.startTiming();
                                // note: this is just a copy of the expression in the if
                                boolean smallRadiusOutsideRange = flag1 && (this.allowMonsters || this.allowAnimals) && this.world.getWorldBorder().isInBounds(chunk.getPos()) && !this.playerChunkMap.isOutsideOfRange(chunkcoordintpair, true);
                                this.world.timings.chunkRangeCheckSmall.stopTiming();
                                if (smallRadiusOutsideRange) { // Spigot
                                    // Paper end
        """);
        source.insert("before ChunkProviderServer/tickChunks()/aenumcreaturetype1", """
                                    this.world.timings.mobSpawn.startTiming(); // Spigot
        """);
        source.insert("before ChunkProviderServer/tickChunks()/call c", """
                                        // CraftBukkit start - Use per-world spawn limits
                                        int limit = enumcreaturetype.b();
                                        switch (enumcreaturetype) {
                                            case MONSTER:
                                                limit = world.getWorld().getMonsterSpawnLimit();
                                                break;
                                            case CREATURE:
                                                limit = world.getWorld().getAnimalSpawnLimit();
                                                break;
                                            case WATER_CREATURE:
                                                limit = world.getWorld().getWaterAnimalSpawnLimit();
                                                break;
                                            case AMBIENT:
                                                limit = world.getWorld().getAmbientSpawnLimit();
                                                break;
                                        }

                                        if (limit == 0) {
                                            continue;
                                        }
                                        // CraftBukkit end

        """);
        source.replace("ChunkProviderServer/tickChunks()/k1", """
                                            int k1 = limit * l / ChunkProviderServer.b; // CraftBukkit - use per-world limits
        """);
        source.replace("before ChunkProviderServer/tickChunks()/less_than_equal", "after ChunkProviderServer/tickChunks()/use World", """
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
        """);
        source.insert("before ChunkProviderServer/tickChunks()/call doMobSpawning", """
                        try (co.aikar.timings.Timing ignored = this.world.timings.miscMobSpawning.startTiming()) { // Paper - timings
        """);
        source.insert("after ChunkProviderServer/tickChunks()/call doMobSpawning", """
                        } // Paper - timings
        """);
        source.insert("before ChunkProviderServer/a/executeNext()/if", """
                // CraftBukkit start - process pending Chunk loadCallback() and unloadCallback() after each run task
                try {
                    boolean execChunkTask = com.destroystokyo.paper.io.chunk.ChunkTaskManager.pollChunkWaitQueue() || ChunkProviderServer.this.world.asyncChunkTaskManager.pollNextChunkTask(); // Paper
        """);
        source.replace("after ChunkProviderServer/a/executeNext()/call queueUpdate", "after ChunkProviderServer/a/executeNext()/call executeNext", """
                        return super.executeNext() || execChunkTask; // Paper
        """);
        source.insert("tail ChunkProviderServer/a/executeNext()", """
                } finally {
                    playerChunkMap.callbackExecutor.run();
                }
                // CraftBukkit end
        """);
    }
}
