package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerChunkCache implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ServerChunkCache/use ChunkSource", """
        public class ServerChunkCache extends ChunkSource implements ca.spottedleaf.moonrise.patches.chunk_system.world.ChunkSystemServerChunkCache { // Paper - rewrite chunk system
        """);
        source.insert("before ServerChunkCache/CACHE_SIZE", "    public boolean spawnFriendlies = true; // Paper - add back spawnFriendlies field\n");
        source.insert("after ServerChunkCache/lastSpawnState", """
            // Paper start
            public final ca.spottedleaf.concurrentutil.map.concurrent.longs.ConcurrentChainedLong2ReferenceHashTable<net.minecraft.world.level.chunk.LevelChunk> fullChunks = ca.spottedleaf.concurrentutil.map.concurrent.longs.ConcurrentChainedLong2ReferenceHashTable.createWithCapacity(ca.spottedleaf.concurrentutil.map.concurrent.longs.ConcurrentChainedLong2ReferenceHashTable.defaultCapacity(), 0.25f);
            public int getFullChunksCount() {
                return this.fullChunks.size();
            }
            long chunkFutureAwaitCounter;
            // Paper end
            // Paper start - rewrite chunk system

            @Override
            public final void moonrise$setFullChunk(final int chunkX, final int chunkZ, final LevelChunk chunk) {
                final long key = ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkKey(chunkX, chunkZ);
                if (chunk == null) {
                    this.fullChunks.remove(key);
                } else {
                    this.fullChunks.put(key, chunk);
                }
            }

            @Override
            public final LevelChunk moonrise$getFullChunkIfLoaded(final int chunkX, final int chunkZ) {
                return this.fullChunks.get(ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkKey(chunkX, chunkZ));
            }

            @Override
            public void moonrise$chunkHolderUnload(final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder chunkHolder) {
                this.chunkHoldersToBroadcast.remove(chunkHolder.vanillaChunkHolder);
            }

            private ChunkAccess syncLoad(final int chunkX, final int chunkZ, final ChunkStatus toStatus) {
                final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkTaskScheduler chunkTaskScheduler = ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getChunkTaskScheduler();
                final CompletableFuture<ChunkAccess> completable = new CompletableFuture<>();
                chunkTaskScheduler.scheduleChunkLoad(
                    chunkX, chunkZ, toStatus, true, ca.spottedleaf.concurrentutil.util.Priority.BLOCKING,
                    completable::complete
                );

                if (!completable.isDone() && chunkTaskScheduler.hasShutdown()) {
                    throw new IllegalStateException(
                        "Chunk system has shut down, cannot process chunk requests in world '" + ca.spottedleaf.moonrise.common.util.WorldUtil.getWorldName(this.level) + "' at "
                            + "(" + chunkX + "," + chunkZ + ") status: " + toStatus
                    );
                }

                if (ca.spottedleaf.moonrise.common.util.TickThread.isTickThreadFor(this.level, chunkX, chunkZ)) {
                    ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkTaskScheduler.pushChunkWait(this.level, chunkX, chunkZ);
                    this.mainThreadProcessor.managedBlock(completable::isDone);
                    ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkTaskScheduler.popChunkWait();
                }

                final ChunkAccess ret = completable.join();
                if (ret == null) {
                    throw new IllegalStateException("Chunk not loaded when requested");
                }

                return ret;
            }

            private ChunkAccess getChunkFallback(final int chunkX, final int chunkZ, final ChunkStatus toStatus,
                                                 final boolean load) {
                final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkTaskScheduler chunkTaskScheduler = ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getChunkTaskScheduler();
                final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkHolderManager chunkHolderManager = chunkTaskScheduler.chunkHolderManager;

                final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder currentChunk = chunkHolderManager.getChunkHolder(ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkKey(chunkX, chunkZ));

                final ChunkAccess ifPresent = currentChunk == null ? null : currentChunk.getChunkIfPresent(toStatus);

                if (ifPresent != null && (toStatus != ChunkStatus.FULL || currentChunk.isFullChunkReady())) {
                    return ifPresent;
                }

                final ca.spottedleaf.moonrise.common.PlatformHooks platformHooks = ca.spottedleaf.moonrise.common.PlatformHooks.get();

                if (platformHooks.hasCurrentlyLoadingChunk() && currentChunk != null) {
                    final ChunkAccess loading = platformHooks.getCurrentlyLoadingChunk(currentChunk.vanillaChunkHolder);
                    if (loading != null && ca.spottedleaf.moonrise.common.util.TickThread.isTickThread()) {
                        return loading;
                    }
                }

                return load ? this.syncLoad(chunkX, chunkZ, toStatus) : null;
            }
            // Paper end - rewrite chunk system
            // Paper start - chunk tick iteration optimisations
            private final ca.spottedleaf.moonrise.common.util.SimpleThreadUnsafeRandom shuffleRandom = new ca.spottedleaf.moonrise.common.util.SimpleThreadUnsafeRandom(0L);
            private void iterateTickingChunksFaster() {
                final ServerLevel world = this.level;
                final int randomTickSpeed = world.getGameRules().get(GameRules.RANDOM_TICK_SPEED);

                // TODO check on update: impl of forEachBlockTickingChunk will only iterate ENTITY ticking chunks!
                // TODO check on update: consumer just runs tickChunk
                final ca.spottedleaf.moonrise.common.list.ReferenceList<net.minecraft.world.level.chunk.LevelChunk> entityTickingChunks = ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)world).moonrise$getEntityTickingChunks();

                // note: we can use the backing array here because:
                // 1. we do not care about new additions
                // 2. _removes_ are impossible at this stage in the tick
                final LevelChunk[] raw = entityTickingChunks.getRawDataUnchecked();
                final int size = entityTickingChunks.size();

                java.util.Objects.checkFromToIndex(0, size, raw.length);
                for (int i = 0; i < size; ++i) {
                    world.tickChunk(raw[i], randomTickSpeed);

                    // call mid-tick tasks for chunk system
                    if ((i & 7) == 0) {
                        ((ca.spottedleaf.moonrise.patches.chunk_system.server.ChunkSystemMinecraftServer)this.level.getServer()).moonrise$executeMidTickTasks();
                        continue;
                    }
                }
            }
            // Paper end - chunk tick iteration optimisations
        """);
        source.insert("after ServerChunkCache/<init>(ServerLevel, LevelStorageSource.LevelStorageAccess, DataFixer, StructureTemplateManager, Executor, ChunkGenerator, int, int, boolean, ChunkStatusUpdateListener)/chunkStatusListener", """
                , final SavedDataStorage savedDataStorage // Paper - initialize SavedDataStorage earlier
        """);
        source.replace("ServerChunkCache/<init>(ServerLevel, LevelStorageSource.LevelStorageAccess, DataFixer, StructureTemplateManager, Executor, ChunkGenerator, int, int, boolean, ChunkStatusUpdateListener)/call registryAccess", """
                this.savedDataStorage = savedDataStorage; // Paper - initialize SavedDataStorage earlier
        """);
        source.insert("before ServerChunkCache/getLightEngine()", """
            // CraftBukkit start - properly implement isChunkLoaded
            public boolean isChunkLoaded(int chunkX, int chunkZ) {
                ChunkHolder chunk = this.chunkMap.getUpdatingChunkIfPresent(ChunkPos.pack(chunkX, chunkZ));
                if (chunk == null) {
                    return false;
                }
                return chunk.getFullChunkNow() != null;
            }
            // CraftBukkit end
            // Paper start
            // Paper - rewrite chunk system

            @Nullable
            public ChunkAccess getChunkAtImmediately(int x, int z) {
                ChunkHolder holder = this.chunkMap.getVisibleChunkIfPresent(ChunkPos.pack(x, z));
                if (holder == null) {
                    return null;
                }

                return holder.getLatestChunk();
            }

            public void addTicketAtLevel(TicketType ticketType, ChunkPos chunkPos, int ticketLevel) {
                this.ticketStorage.addTicket(new Ticket(ticketType, ticketLevel), chunkPos);
            }

            public void removeTicketAtLevel(TicketType ticketType, ChunkPos chunkPos, int ticketLevel) {
                this.ticketStorage.removeTicket(new Ticket(ticketType, ticketLevel), chunkPos);
            }

            // "real" get chunk if loaded
            // Note: Partially copied from the getChunkAt method below
            @Nullable
            public LevelChunk getChunkAtIfCachedImmediately(int x, int z) {
                long key = ChunkPos.pack(x, z);

                // Note: Bypass cache since we need to check ticket level, and to make this MT-Safe

                ChunkHolder playerChunk = this.getVisibleChunkIfPresent(key);
                if (playerChunk == null) {
                    return null;
                }

                return playerChunk.getFullChunkNowUnchecked();
            }

            @Nullable
            public LevelChunk getChunkAtIfLoadedImmediately(int x, int z) {
                return this.fullChunks.get(ChunkPos.pack(x, z));
            }
            // Paper end

        """);
        source.replace("ServerChunkCache/getChunk(int, int, ChunkStatus, boolean)/if [1/4]", """
                // Paper start - rewrite chunk system
                if (targetStatus == ChunkStatus.FULL) {
                    final LevelChunk ret = this.fullChunks.get(ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkKey(x, z));
        """);
        source.replace("before ServerChunkCache/getChunk(int, int, ChunkStatus, boolean)/call get", "after ServerChunkCache/getChunk(int, int, ChunkStatus, boolean)/if [3/4]", """
                    if (ret != null) {
                        return ret;
        """);
        source.replace("after ServerChunkCache/getChunk(int, int, ChunkStatus, boolean)/if [2/4]", "after ServerChunkCache/getChunk(int, int, ChunkStatus, boolean)/for_loop", "");
        source.replace("before ServerChunkCache/getChunk(int, int, ChunkStatus, boolean)/call incrementCounter [2/2]", "after ServerChunkCache/getChunk(int, int, ChunkStatus, boolean)/call getError", """
                    return loadOrGenerate ? this.getChunkFallback(x, z, targetStatus, loadOrGenerate) : null;
        """);
        source.replace("before ServerChunkCache/getChunk(int, int, ChunkStatus, boolean)/call storeInCache", "tail ServerChunkCache/getChunk(int, int, ChunkStatus, boolean)", """
                return this.getChunkFallback(x, z, targetStatus, loadOrGenerate);
                // Paper end - rewrite chunk system
        """);
        source.replace("before ServerChunkCache/getChunkNow(int, int)/call currentThread", "after ServerChunkCache/getChunkNow(int, int)/return [1/5]", """
                // Paper start - rewrite chunk system
                final LevelChunk ret = this.fullChunks.get(ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkKey(x, z));
                if (!ca.spottedleaf.moonrise.common.PlatformHooks.get().hasCurrentlyLoadingChunk()) {
                    return ret;
        """);
        source.replace("before ServerChunkCache/getChunkNow(int, int)/call get", "after ServerChunkCache/getChunkNow(int, int)/if [2/5]", """
                if (ret != null || !ca.spottedleaf.moonrise.common.util.TickThread.isTickThread()) {
                    return ret;
        """);
        source.replace("before ServerChunkCache/getChunkNow(int, int)/call getVisibleChunkIfPresent", "after ServerChunkCache/getChunkNow(int, int)/return [3/5]", """
                final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder holder = ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getChunkTaskScheduler()
                    .chunkHolderManager.getChunkHolder(x, z);
                if (holder == null) {
                    return ret;
        """);
        source.replace("before ServerChunkCache/getChunkNow(int, int)/call getChunkIfPresent", "tail ServerChunkCache/getChunkNow(int, int)", """
                return ca.spottedleaf.moonrise.common.PlatformHooks.get().getCurrentlyLoadingChunk(holder.vanillaChunkHolder);
                // Paper end - rewrite chunk system
        """);
        source.replace("before ServerChunkCache/getChunkFuture(int, int, ChunkStatus, boolean)", "after ServerChunkCache/getChunkFuture(int, int, ChunkStatus, boolean)/call managedBlock", """
            // Paper start - rewrite chunk system
            public CompletableFuture<ChunkResult<ChunkAccess>> getChunkFuture(final int chunkX, final int chunkZ,
                                                                              final ChunkStatus toStatus,
                                                                              final boolean create) {
                if (ca.spottedleaf.moonrise.common.util.TickThread.isTickThreadFor(this.level, chunkX, chunkZ)) {
                    final CompletableFuture<ChunkResult<ChunkAccess>> ret = this.getChunkFutureInternal(chunkX, chunkZ, toStatus, create, true);
                    this.mainThreadProcessor.managedBlock(ret::isDone);
                    return ret;
        """);
        source.replace("ServerChunkCache/getChunkFuture(int, int, ChunkStatus, boolean)/call thenCompose", """
                    final CompletableFuture<ChunkResult<ChunkAccess>> ret = new CompletableFuture<>();
                    ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getChunkTaskScheduler().scheduleChunkTask(chunkX, chunkZ, () -> {
                        ServerChunkCache.this.getChunkFutureInternal(chunkX, chunkZ, toStatus, create, false).whenComplete((c, t) -> {
                            if (t != null) {
                                ret.completeExceptionally(t);
                            } else {
                                ret.complete(c);
                            }
                        });
                    });
                    return ret;
        """);
        source.insert("after ServerChunkCache/getChunkFuture(int, int, ChunkStatus, boolean)/if", "    }\n");
        source.replace("ServerChunkCache/getChunkFuture(int, int, ChunkStatus, boolean)/return", """
            public CompletableFuture<ChunkResult<ChunkAccess>> getChunkFutureMainThread(final int chunkX, final int chunkZ,
                                                                                        final ChunkStatus toStatus,
                                                                                        final boolean create) {
                return this.getChunkFutureInternal(chunkX, chunkZ, toStatus, create, false);
        """);
        source.replace("before ServerChunkCache/getChunkFutureMainThread(int, int, ChunkStatus, boolean)", "after ServerChunkCache/getChunkFutureMainThread(int, int, ChunkStatus, boolean)/x", """

            private CompletableFuture<ChunkResult<ChunkAccess>> getChunkFutureInternal(
                final int x, final int z, final ChunkStatus targetStatus, final boolean loadOrGenerate, final boolean intendingToBlock
        """);
        source.replace("before ServerChunkCache/getChunkFutureMainThread(int, int, ChunkStatus, boolean)/pos", "after ServerChunkCache/getChunkFutureMainThread(int, int, ChunkStatus, boolean)/if [2/3]", """
                ca.spottedleaf.moonrise.common.util.TickThread.ensureTickThread(this.level, x, z, "Scheduling chunk load off-main");

                final int minLevel = ChunkLevel.byStatus(targetStatus);
                final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder chunkHolder = ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(x, z);

                final boolean needsFullScheduling = targetStatus == ChunkStatus.FULL && (chunkHolder == null || !chunkHolder.getChunkStatus().isOrAfter(FullChunkStatus.FULL));

                if ((chunkHolder == null || chunkHolder.getTicketLevel() > minLevel || needsFullScheduling) && !loadOrGenerate) {
                    return ChunkHolder.UNLOADED_CHUNK_FUTURE;
        """);
        source.replace("ServerChunkCache/getChunkFutureMainThread(int, int, ChunkStatus, boolean)/conditional_expression", """
                final ChunkAccess ifPresent = chunkHolder == null ? null : chunkHolder.getChunkIfPresent(targetStatus);
                if (needsFullScheduling || ifPresent == null) {
                    // schedule
                    final CompletableFuture<ChunkResult<ChunkAccess>> ret = new CompletableFuture<>();
                    final Consumer<ChunkAccess> complete = (ChunkAccess chunk) -> {
                        if (chunk == null) {
                            ret.complete(ChunkHolder.UNLOADED_CHUNK);
                        } else {
                            ret.complete(ChunkResult.of(chunk));
                        }
                    };

                    ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getChunkTaskScheduler().scheduleChunkLoad(
                        x, z, targetStatus, true,
                        intendingToBlock ? ca.spottedleaf.concurrentutil.util.Priority.BLOCKING : ca.spottedleaf.concurrentutil.util.Priority.NORMAL,
                        complete
                    );

                    return ret;
                } else {
                    // can return now
                    return CompletableFuture.completedFuture(ChunkResult.of(ifPresent));
                }
        """);
        source.insert("after ServerChunkCache/getChunkFutureMainThread(int, int, ChunkStatus, boolean)", "    // Paper end - rewrite chunk system\n");
        source.replace("ServerChunkCache/chunkAbsent(ChunkHolder, int)/call getTicketLevel", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("before ServerChunkCache/hasChunk(int, int)/call pack", "after ServerChunkCache/hasChunk(int, int)/call chunkAbsent", """
                return this.getChunkNow(x, z) != null; // Paper - rewrite chunk system
        """);
        source.replace("before ServerChunkCache/getChunkForLighting(int, int)/call pack", "after ServerChunkCache/getChunkForLighting(int, int)/call getParent", """
                // Paper start - rewrite chunk system
                final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder newChunkHolder = ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(x, z);
                if (newChunkHolder == null) {
                    return null;
                }
                return newChunkHolder.getChunkIfPresentUnchecked(ChunkStatus.INITIALIZE_LIGHT.getParent());
                // Paper end - rewrite chunk system
        """);
        source.replace("before ServerChunkCache/runDistanceManagerUpdates()/call runAllUpdates", "tail ServerChunkCache/runDistanceManagerUpdates()", """
                return ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getChunkTaskScheduler().chunkHolderManager.processTicketUpdates(); // Paper - rewrite chunk system
        """);
        source.replace("before ServerChunkCache/isPositionTicking(long)/call shouldTickBlocksAt", "after ServerChunkCache/isPositionTicking(long)/call getNow", """
                // Paper start - rewrite chunk system
                final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder newChunkHolder = ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(chunkKey);
                return newChunkHolder != null && newChunkHolder.isTickingReady();
                // Paper end - rewrite chunk system
        """);
        source.replace("ServerChunkCache/save(boolean)/call runDistanceManagerUpdates", "        // Paper - rewrite chunk system\n");
        source.replace("ServerChunkCache/close()/call save", """
                // CraftBukkit start
                this.close(true);
            }

            public void close(boolean save) throws IOException {
                // Paper - rewrite chunk system
                // CraftBukkit end
        """);
        if (source.version().equals("26.3")) {
            source.replace("before ServerChunkCache/close()/access lightEngine", "after ServerChunkCache/close()/access chunkMap", """
                    ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getChunkTaskScheduler().chunkHolderManager.close(save, true); // Paper - rewrite chunk system
                }

                // CraftBukkit start - modelled on below
                public void purgeUnload() {
                    if (true) return; // Paper - rewrite chunk system
                    ProfilerFiller gameprofilerfiller = Profiler.get();

                    gameprofilerfiller.push("purge");
                    this.ticketStorage.purgeStaleTickets(this.chunkMap);
                    this.runDistanceManagerUpdates();
                    gameprofilerfiller.popPush("unload");
                    this.chunkMap.tick(() -> true);
                    gameprofilerfiller.pop();
                    this.clearCache();
            """);
            source.insert("after ServerChunkCache/close()", "    // CraftBukkit end\n");
            source.replace("ServerChunkCache/tick(BooleanSupplier, boolean)/call runsNormally", """
                    if (this.level.tickRateManager().runsNormally() || !tickChunks || this.level.spigotConfig.unloadFrozenChunks) { // Spigot
            """);
        } else {
            source.replace("before ServerChunkCache/close()/access lightEngine", "after ServerChunkCache/close()/access chunkMap", """
                    ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getChunkTaskScheduler().chunkHolderManager.close(save, true); // Paper - rewrite chunk system
            """);
            source.insert("before ServerChunkCache/tick(BooleanSupplier, boolean)", """
                // CraftBukkit start - modelled on below
                public void purgeUnload() {
                    if (true) return; // Paper - rewrite chunk system
                    ProfilerFiller gameprofilerfiller = Profiler.get();

                    gameprofilerfiller.push("purge");
                    this.ticketStorage.purgeStaleTickets(this.chunkMap);
                    this.runDistanceManagerUpdates();
                    gameprofilerfiller.popPush("unload");
                    this.chunkMap.tick(() -> true);
                    gameprofilerfiller.pop();
                    this.clearCache();
                }
                // CraftBukkit end

            """);
            source.replace("ServerChunkCache/tick(BooleanSupplier, boolean)/call runsNormally", """
                    if (this.level.tickRateManager().runsNormally() || !tickChunks || this.level.paperConfig().chunks.unloadFrozenChunks) { // Spigot
            """);
        }
        source.insert("before ServerChunkCache/tick(BooleanSupplier, boolean)/call tickChunks", """
                    ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getPlayerChunkLoader().tick(); // Paper - rewrite chunk system
        """);
        if (source.version().equals("26.3")) {
            source.replace("ServerChunkCache/tickChunks()/call runsNormally", """
                        if (this.level.tickRateManager().runsNormally() && this.level.paperConfig().unsupportedSettings.ticking.chunks) { // Paper - option to disable ticking
            """);
        } else {
            source.replace("ServerChunkCache/tickChunks()/call runsNormally", """
                    if (this.level.tickRateManager().runsNormally() && this.level.paperConfig().unsupportedSettings.ticking.chunks) { // Paper - option to disable ticking
            """);
        }
        source.replace("ServerChunkCache/broadcastChangedChunks(ProfilerFiller)/call getTickingChunk", """
                    LevelChunk chunk = chunkHolder.getChunkToSend(); // Paper - rewrite chunk system
        """);
        source.replace("ServerChunkCache/tickChunks(ProfilerFiller)/call createState", """
                // Paper start - Optional per player mob spawns
                NaturalSpawner.SpawnState spawnCookie;
                if ((this.spawnFriendlies || this.spawnEnemies) && this.level.paperConfig().entities.spawning.perPlayerMobSpawns) { // don't count mobs when animals and monsters are disabled
                    // re-set mob counts
                    for (ServerPlayer player : this.level.players()) {
                        // Paper start - per player mob spawning backoff
                        for (int j = 0; j < ServerPlayer.MOBCATEGORY_TOTAL_ENUMS; j++) {
                            player.mobCounts[j] = 0;

                            int newBackoff = player.mobBackoffCounts[j] - 1; // TODO make configurable bleed // TODO use nonlinear algorithm?
                            if (newBackoff < 0) {
                                newBackoff = 0;
                            }
                            player.mobBackoffCounts[j] = newBackoff;
                        }
                        // Paper end - per player mob spawning backoff
                    }
                    spawnCookie = NaturalSpawner.createState(chunkCount, this.level, this::getFullChunk, null, true);
                } else {
                    spawnCookie = NaturalSpawner.createState(chunkCount, this.level, this::getFullChunk, !this.level.paperConfig().entities.spawning.perPlayerMobSpawns ? new LocalMobCapCalculator(this.chunkMap) : null, false);
                }
                // Paper end - Optional per player mob spawns
        """);
        source.replace("ServerChunkCache/tickChunks(ProfilerFiller)/doMobSpawning", """
                boolean doMobSpawning = this.level.getGameRules().get(GameRules.SPAWN_MOBS) && !this.level.players().isEmpty(); // CraftBukkit
        """);
        if (source.version().equals("26.3")) {
            source.replace("after ServerChunkCache/tickChunks(ProfilerFiller)/spawningCategories", "after ServerChunkCache/tickChunks(ProfilerFiller)/call getFilteredSpawningCategories", """
                    if (doMobSpawning && (this.spawnEnemies || this.spawnFriendlies)) { // Paper
                        // Paper start - PlayerNaturallySpawnCreaturesEvent
                        for (ServerPlayer player : this.level.players()) {
                            int chunkRange = Math.min(level.spigotConfig.mobSpawnRange, player.getBukkitEntity().getViewDistance());
                            chunkRange = Math.min(chunkRange, 8);
                            player.playerNaturallySpawnedEvent = new com.destroystokyo.paper.event.entity.PlayerNaturallySpawnCreaturesEvent(player.getBukkitEntity(), (byte) chunkRange);
                            player.playerNaturallySpawnedEvent.callEvent();
                        }
                        // Paper end - PlayerNaturallySpawnCreaturesEvent
                        boolean spawnPersistent = this.level.ticksPerSpawnCategory.getLong(org.bukkit.entity.SpawnCategory.ANIMAL) != 0L && this.level.getGameTime() % this.level.ticksPerSpawnCategory.getLong(org.bukkit.entity.SpawnCategory.ANIMAL) == 0L; // CraftBukkit
                        spawningCategories = NaturalSpawner.getFilteredSpawningCategories(spawnCookie, this.spawnFriendlies, this.spawnEnemies, spawnPersistent, this.level); // CraftBukkit
            """);
        } else {
            source.replace("after ServerChunkCache/tickChunks(ProfilerFiller)/spawningCategories", "after ServerChunkCache/tickChunks(ProfilerFiller)/call getFilteredSpawningCategories", """
                    if (doMobSpawning && (this.spawnEnemies || this.spawnFriendlies)) { // Paper
                        // Paper start - PlayerNaturallySpawnCreaturesEvent
                        for (ServerPlayer player : this.level.players()) {
                            int chunkRange = Math.min(level.paperConfig().entities.spawning.mobSpawnRange, player.getBukkitEntity().getViewDistance());
                            chunkRange = Math.min(chunkRange, 8);
                            player.playerNaturallySpawnedEvent = new com.destroystokyo.paper.event.entity.PlayerNaturallySpawnCreaturesEvent(player.getBukkitEntity(), (byte) chunkRange);
                            player.playerNaturallySpawnedEvent.callEvent();
                        }
                        // Paper end - PlayerNaturallySpawnCreaturesEvent
                        boolean spawnPersistent = this.level.ticksPerSpawnCategory.getLong(org.bukkit.entity.SpawnCategory.ANIMAL) != 0L && this.level.getGameTime() % this.level.ticksPerSpawnCategory.getLong(org.bukkit.entity.SpawnCategory.ANIMAL) == 0L; // CraftBukkit
                        spawningCategories = NaturalSpawner.getFilteredSpawningCategories(spawnCookie, this.spawnFriendlies, this.spawnEnemies, spawnPersistent, this.level); // CraftBukkit
            """);
        }
        source.replace("ServerChunkCache/tickChunks(ProfilerFiller)/call shuffle", """
                    // Paper start - chunk tick iteration optimisation
                    this.shuffleRandom.setSeed(this.level.getRandom().nextLong());
                    if (!this.level.paperConfig().entities.spawning.perPlayerMobSpawns) Util.shuffle(spawningChunks, this.level.getRandom()); // Paper - Optional per player mob spawns; do not need this when per-player is enabled
                    // Paper end - chunk tick iteration optimisation
        """);
        source.replace("ServerChunkCache/tickChunks(ProfilerFiller)/call tickChunk", """
                this.iterateTickingChunksFaster(); // Paper - chunk tick iteration optimizations
        """);
        source.replace("ServerChunkCache/tickSpawningChunk(LevelChunk, List<MobCategory>, NaturalSpawner.SpawnState)/call pack", """
                if (true) { // Paper - rewrite chunk system
        """);
        source.replace("ServerChunkCache/tickSpawningChunk(LevelChunk, List<MobCategory>, NaturalSpawner.SpawnState)/call canSpawnEntitiesInChunk", """
                    if (this.level.getWorldBorder().isWithinBounds(chunkPos)) { // Paper - rewrite chunk system
        """);
        source.replace("before ServerChunkCache/getFullChunk(long, Consumer<LevelChunk>)/call getVisibleChunkIfPresent", "after ServerChunkCache/getFullChunk(long, Consumer<LevelChunk>)/call getNow", """
                // Paper start - rewrite chunk system
                // note: bypass currentlyLoaded from getChunkNow
                final LevelChunk fullChunk = this.fullChunks.get(chunkKey);
                if (fullChunk != null) {
                    output.accept(fullChunk);
        """);
        source.insert("after ServerChunkCache/getFullChunk(long, Consumer<LevelChunk>)/if", "        // Paper end - rewrite chunk system\n");
        source.replace("before ServerChunkCache/addTicketAndLoadWithRadius(TicketType, ChunkPos, int)/call doesLoad", "after ServerChunkCache/addTicketAndLoadWithRadius(TicketType, ChunkPos, int)/call getChunkRangeFuture", """
                // Paper start - rewrite chunk system
                return ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getChunkTaskScheduler().chunkHolderManager.addTicketAndLoadWithRadius(
                    type, pos, radius, ChunkStatus.FULL, ca.spottedleaf.concurrentutil.util.Priority.NORMAL
                );
                // Paper end - rewrite chunk system
        """);
        source.insert("before ServerChunkCache/setSimulationDistance(int)", """
            // Paper start - rewrite chunk system
            public void setSendViewDistance(int viewDistance) {
                ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getPlayerChunkLoader().setSendDistance(viewDistance);
            }
            // Paper end - rewrite chunk system

        """);
        source.insert("before ServerChunkCache/setSpawnSettings(boolean)/use this", """
                // CraftBukkit start
                this.setSpawnSettings(spawnEnemies, this.spawnFriendlies);
            }
            public void setSpawnSettings(final boolean spawnEnemies, final boolean spawnFriendlies) {
        """);
        source.insert("after ServerChunkCache/setSpawnSettings(boolean)/use this", """
                this.spawnFriendlies = spawnFriendlies;
                // CraftBukkit end
        """);
        source.replace("before ServerChunkCache/MainThreadExecutor/pollTask()/call tryScheduleUpdate", "after ServerChunkCache/MainThreadExecutor/pollTask()/call pollTask", """
                    // Paper - rewrite chunk system
                    return super.pollTask() | ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)ServerChunkCache.this.level).moonrise$getChunkTaskScheduler().executeMainThreadTask(); // Paper - rewrite chunk system
        """);
    }
}
