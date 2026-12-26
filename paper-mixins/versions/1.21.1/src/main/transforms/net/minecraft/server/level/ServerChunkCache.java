package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerChunkCache implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ServerChunkCache", "head ServerChunkCache", """
        public class ServerChunkCache extends ChunkSource implements ca.spottedleaf.moonrise.patches.chunk_system.world.ChunkSystemServerChunkCache { // Paper - rewrite chunk system
        """);
        source.insert("before ServerChunkCache/CHUNK_STATUSES", """
            public static final org.slf4j.Logger LOGGER = com.mojang.logging.LogUtils.getLogger(); // Paper
        """);
        source.insert("after ServerChunkCache/lastSpawnState", """
            // Paper start
            private final ca.spottedleaf.concurrentutil.map.ConcurrentLong2ReferenceChainedHashTable<net.minecraft.world.level.chunk.LevelChunk> fullChunks = new ca.spottedleaf.concurrentutil.map.ConcurrentLong2ReferenceChainedHashTable<>();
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

            private ChunkAccess syncLoad(final int chunkX, final int chunkZ, final ChunkStatus toStatus) {
                final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkTaskScheduler chunkTaskScheduler = ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getChunkTaskScheduler();
                final CompletableFuture<ChunkAccess> completable = new CompletableFuture<>();
                chunkTaskScheduler.scheduleChunkLoad(
                    chunkX, chunkZ, toStatus, true, ca.spottedleaf.concurrentutil.executor.standard.PrioritisedExecutor.Priority.BLOCKING,
                    completable::complete
                );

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

                return load ? this.syncLoad(chunkX, chunkZ, toStatus) : null;
            }
            // Paper end - rewrite chunk system
            private ServerChunkCache.ChunkAndHolder[] iterationCopy; // Paper - chunk tick iteration optimisations
        """);
        source.replace("after ServerChunkCache/isChunkLoaded(int, int)", "before ServerChunkCache/getLightEngine()", """
            // CraftBukkit end
            // Paper start
            // Paper - rewrite chunk system

            @Nullable
            public ChunkAccess getChunkAtImmediately(int x, int z) {
                ChunkHolder holder = this.chunkMap.getVisibleChunkIfPresent(ChunkPos.asLong(x, z));
                if (holder == null) {
                    return null;
                }

                return holder.getLatestChunk();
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
                return this.fullChunks.get(ChunkPos.asLong(x, z));
            }
            // Paper end

        """);
        source.replace("after ServerChunkCache/getChunk(int, int, ChunkStatus, boolean)/x", "after ServerChunkCache/getChunk(int, int, ChunkStatus, boolean)/call getProfiler", """
                // Paper start - rewrite chunk system
                if (leastStatus == ChunkStatus.FULL) {
                    final LevelChunk ret = this.fullChunks.get(ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkKey(x, z));
        """);
        source.replace("before ServerChunkCache/getChunk(int, int, ChunkStatus, boolean)/string_literal [1/3]", "after ServerChunkCache/getChunk(int, int, ChunkStatus, boolean)/if [2/4]", """
                    if (ret != null) {
                        return ret;
        """);
        source.replace("before ServerChunkCache/getChunk(int, int, ChunkStatus, boolean)/string_literal [2/3]", "after ServerChunkCache/getChunk(int, int, ChunkStatus, boolean)/chunkproviderserver_b", """
                    return create ? this.getChunkFallback(x, z, leastStatus, create) : null;
                }
        """);
        source.replace("before ServerChunkCache/getChunk(int, int, ChunkStatus, boolean)/call requireNonNull", "tail ServerChunkCache/getChunk(int, int, ChunkStatus, boolean)", """
                return this.getChunkFallback(x, z, leastStatus, create);
                // Paper end - rewrite chunk system
        """);
        source.replace("after ServerChunkCache/getChunkNow(int, int)/chunkX", "tail ServerChunkCache/getChunkNow(int, int)", """
                return this.fullChunks.get(ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkKey(chunkX, chunkZ)); // Paper - rewrite chunk system
        """);
        source.replace("head ServerChunkCache/getChunkFutureMainThread(int, int, ChunkStatus, boolean)", "after ServerChunkCache/getChunkFutureMainThread(int, int, ChunkStatus, boolean)/playerchunk", """
                // Paper start - rewrite chunk system
                ca.spottedleaf.moonrise.common.util.TickThread.ensureTickThread(this.level, chunkX, chunkZ, "Scheduling chunk load off-main");
        """);
        source.replace("after ServerChunkCache/getChunkFutureMainThread(int, int, ChunkStatus, boolean)/playerchunk", "after ServerChunkCache/getChunkFutureMainThread(int, int, ChunkStatus, boolean)/call getProfiler", """

                final int minLevel = ChunkLevel.byStatus(leastStatus);
                final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder chunkHolder = ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(chunkX, chunkZ);
        """);
        source.replace("before ServerChunkCache/getChunkFutureMainThread(int, int, ChunkStatus, boolean)/call push", "after ServerChunkCache/getChunkFutureMainThread(int, int, ChunkStatus, boolean)/if [3/4]", """
                final boolean needsFullScheduling = leastStatus == ChunkStatus.FULL && (chunkHolder == null || !chunkHolder.getChunkStatus().isOrAfter(FullChunkStatus.FULL));

                if ((chunkHolder == null || chunkHolder.getTicketLevel() > minLevel || needsFullScheduling) && !create) {
                    return ChunkHolder.UNLOADED_CHUNK_FUTURE;
        """);
        source.replace("before ServerChunkCache/getChunkFutureMainThread(int, int, ChunkStatus, boolean)/return", "after ServerChunkCache/getChunkFutureMainThread(int, int, ChunkStatus, boolean)", """
                final ChunkAccess ifPresent = chunkHolder == null ? null : chunkHolder.getChunkIfPresent(leastStatus);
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
        """);
        source.replace("before ServerChunkCache/chunkAbsent(ChunkHolder, int)", "tail ServerChunkCache/chunkAbsent(ChunkHolder, int)", """
                    ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getChunkTaskScheduler().scheduleChunkLoad(
                        chunkX, chunkZ, leastStatus, true,
                        ca.spottedleaf.concurrentutil.executor.standard.PrioritisedExecutor.Priority.HIGHER,
                        complete
                    );

                    return ret;
                } else {
                    // can return now
                    return CompletableFuture.completedFuture(ChunkResult.of(ifPresent));
                }
                // Paper end - rewrite chunk system
        """);
        source.replace("after ServerChunkCache/hasChunk(int, int)/x", "tail ServerChunkCache/hasChunk(int, int)", """
                return this.getChunkNow(x, z) != null; // Paper - rewrite chunk system
        """);
        source.replace("before ServerChunkCache/getChunkForLighting(int, int)/k", "tail ServerChunkCache/getChunkForLighting(int, int)", """
                // Paper start - rewrite chunk system
                final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder newChunkHolder = ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(chunkX, chunkZ);
                if (newChunkHolder == null) {
                    return null;
                }
                return newChunkHolder.getChunkIfPresentUnchecked(ChunkStatus.INITIALIZE_LIGHT.getParent());
                // Paper end - rewrite chunk system
        """);
        source.replace("before ServerChunkCache/runDistanceManagerUpdates()", "tail ServerChunkCache/runDistanceManagerUpdates()", """
            public boolean runDistanceManagerUpdates() { // Paper - public
                return ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getChunkTaskScheduler().chunkHolderManager.processTicketUpdates(); // Paper - rewrite chunk system
        """);
        source.insert("before ServerChunkCache/isPositionTicking(long)", """
            // Paper start
            public boolean isPositionTicking(Entity entity) {
                return this.isPositionTicking(ChunkPos.asLong(net.minecraft.util.Mth.floor(entity.getX()) >> 4, net.minecraft.util.Mth.floor(entity.getZ()) >> 4));
            }
            // Paper end

        """);
        source.replace("head ServerChunkCache/isPositionTicking(long)", "tail ServerChunkCache/isPositionTicking(long)", """
                // Paper start - rewrite chunk system
                final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder newChunkHolder = ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(pos);
                return newChunkHolder != null && newChunkHolder.isTickingReady();
                // Paper end - rewrite chunk system
        """);
        source.replace("head ServerChunkCache/save(boolean)", "before ServerChunkCache/save(boolean)/call saveAllChunks", """
                // Paper - rewrite chunk system
                try (co.aikar.timings.Timing timed = level.timings.chunkSaveData.startTiming()) { // Paper - Timings
        """);
        source.insert("tail ServerChunkCache/save(boolean)", """
                } // Paper - Timings
        """);
        source.replace("head ServerChunkCache/close(boolean)", "after ServerChunkCache/close(boolean)/call save", """
                ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getChunkTaskScheduler().chunkHolderManager.close(save, true); // Paper - rewrite chunk system
                // Paper start - Write SavedData IO async
                try {
                    this.dataStorage.close();
                } catch (final IOException e) {
                    LOGGER.error("Failed to close persistent world data", e);
        """);
        source.replace("after ServerChunkCache/close(boolean)/if", "tail ServerChunkCache/close(boolean)", """
                // Paper end - Write SavedData IO async
        """);
        source.insert("head ServerChunkCache/purgeUnload()", """
                if (true) return; // Paper - rewrite chunk system
        """);
        source.insert("before ServerChunkCache/tick(BooleanSupplier, boolean)/call tickChunks", """
                    this.level.timings.chunks.startTiming(); // Paper - timings
                    ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getPlayerChunkLoader().tick(); // Paper - rewrite chunk system
        """);
        source.replace("after ServerChunkCache/tick(BooleanSupplier, boolean)/call tickChunks", "before ServerChunkCache/tick(BooleanSupplier, boolean)/call tick [1/2]", """
                    this.level.timings.chunks.stopTiming(); // Paper - timings
        """);
        source.replace("after ServerChunkCache/tick(BooleanSupplier, boolean)/call tick [1/2]", "tail ServerChunkCache/tick(BooleanSupplier, boolean)/block [3/3]", "");
        source.insert("head ServerChunkCache/tickChunks()", """
                long chunksTicked = 0; // Paper - rewrite chunk system
        """);
        source.replace("before ServerChunkCache/tickChunks()/list", "after ServerChunkCache/tickChunks()/iterator", """
                    // Paper start - chunk tick iteration optimisations
                    List<ServerChunkCache.ChunkAndHolder> list;
                    {
                        final ca.spottedleaf.moonrise.common.list.ReferenceList<net.minecraft.server.level.ServerChunkCache.ChunkAndHolder> tickingChunks =
                            ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel) this.level).moonrise$getTickingChunks();
        """);
        source.replace("before ServerChunkCache/tickChunks()/block [3/11]", "after ServerChunkCache/tickChunks()/chunk", """
                        final ServerChunkCache.ChunkAndHolder[] raw = tickingChunks.getRawDataUnchecked();
                        final int size = tickingChunks.size();
        """);
        source.replace("before ServerChunkCache/tickChunks()/null_literal", "after ServerChunkCache/tickChunks()/call add", """
                        if (this.iterationCopy == null || this.iterationCopy.length < size) {
                            this.iterationCopy = new ServerChunkCache.ChunkAndHolder[raw.length];
        """);
        source.insert("after ServerChunkCache/tickChunks()/if [2/7]", """
                        System.arraycopy(raw, 0, this.iterationCopy, 0, size);

                        list = it.unimi.dsi.fastutil.objects.ObjectArrayList.wrap(
                            this.iterationCopy, size
                        );
        """);
        source.insert("after ServerChunkCache/tickChunks()/block [3/11]", """
                    // Paper end - chunk tick iteration optimisations
                    Iterator iterator = null; // Paper - chunk tick iteration optimisations
                    if (this.level.getServer().tickRateManager().runsNormally()) this.level.timings.chunkTicks.startTiming(); // Paper

                    // Paper - chunk tick iteration optimisations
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
                        if (!this.level.paperConfig().entities.spawning.perPlayerMobSpawns) Util.shuffle(list, this.level.random); // Paper - per player mob spawns - do not need this when per-player is enabled
                        // Paper start - PlayerNaturallySpawnCreaturesEvent
                        int chunkRange = level.spigotConfig.mobSpawnRange;
                        chunkRange = (chunkRange > level.spigotConfig.viewDistance) ? (byte) level.spigotConfig.viewDistance : chunkRange;
                        chunkRange = Math.min(chunkRange, 8);
                        for (ServerPlayer entityPlayer : this.level.players()) {
                            entityPlayer.playerNaturallySpawnedEvent = new com.destroystokyo.paper.event.entity.PlayerNaturallySpawnCreaturesEvent(entityPlayer.getBukkitEntity(), (byte) chunkRange);
                            entityPlayer.playerNaturallySpawnedEvent.callEvent();
                        }
                        // Paper end - PlayerNaturallySpawnCreaturesEvent
        """);
        source.replace("before ServerChunkCache/tickChunks()/call isNaturalSpawningAllowed", "before ServerChunkCache/tickChunks()/call incrementInhabitedTime", """
                            if (true && this.chunkMap.anyPlayerCloseEnoughForSpawning(chunkcoordintpair)) { // Paper - rewrite chunk system
        """);
        source.replace("before ServerChunkCache/tickChunks()/call toLong", "before ServerChunkCache/tickChunks()/call tickChunk", """
                                if (true) { // Paper - rewrite chunk system
        """);
        source.replace("after ServerChunkCache/tickChunks()/call tickChunk", "after ServerChunkCache/tickChunks()/call stopTiming", """
                                    // Paper start - rewrite chunk system
                                    if ((++chunksTicked & 7L) == 0L) {
                                        ((ca.spottedleaf.moonrise.patches.chunk_system.server.ChunkSystemMinecraftServer)this.level.getServer()).moonrise$executeMidTickTasks();
                                    }
                                    // Paper end - rewrite chunk system
        """);
        source.insert("after ServerChunkCache/tickChunks()/block [6/11]", """
                        this.level.timings.chunkTicks.stopTiming(); // Paper
        """);
        source.insert("before ServerChunkCache/tickChunks()/call tickCustomSpawners", """
                            try (co.aikar.timings.Timing ignored = this.level.timings.miscMobSpawning.startTiming()) { // Paper - timings
        """);
        source.insert("after ServerChunkCache/tickChunks()/call tickCustomSpawners", """
                            } // Paper - timings
        """);
        source.replace("ServerChunkCache/tickChunks()/call forEach", """
                    // Paper start - chunk tick iteration optimisations
                    this.level.timings.broadcastChunkUpdates.startTiming(); // Paper - timing
                    {
                        final it.unimi.dsi.fastutil.objects.ObjectArrayList<net.minecraft.server.level.ServerChunkCache.ChunkAndHolder> chunks = (it.unimi.dsi.fastutil.objects.ObjectArrayList<net.minecraft.server.level.ServerChunkCache.ChunkAndHolder>)list;
                        final ServerChunkCache.ChunkAndHolder[] raw = chunks.elements();
                        final int size = chunks.size();

                        Objects.checkFromToIndex(0, size, raw.length);
                        for (int idx = 0; idx < size; ++idx) {
                            final ServerChunkCache.ChunkAndHolder holder = raw[idx];
                            raw[idx] = null;

                            holder.holder().broadcastChanges(holder.chunk());
                        }
                    }
                    this.level.timings.broadcastChunkUpdates.stopTiming(); // Paper - timing
                    // Paper end - chunk tick iteration optimisations
        """);
        source.replace("head ServerChunkCache/getFullChunk(long, Consumer<LevelChunk>)", "after ServerChunkCache/getFullChunk(long, Consumer<LevelChunk>)/type_cast", """
                // Paper start - rewrite chunk system
                final LevelChunk fullChunk = this.getChunkNow(ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkX(pos), ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkZ(pos));
                if (fullChunk != null) {
                    chunkConsumer.accept(fullChunk);
        """);
        source.insert("after ServerChunkCache/getFullChunk(long, Consumer<LevelChunk>)/if", """
                // Paper end - rewrite chunk system
        """);
        source.insert("before ServerChunkCache/setSimulationDistance(int)", """
            // Paper start - rewrite chunk system
            public void setSendViewDistance(int viewDistance) {
                ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getPlayerChunkLoader().setSendDistance(viewDistance);
            }
            // Paper end - rewrite chunk system

        """);
        source.replace("before ServerChunkCache/MainThreadExecutor/pollTask()/try", "after ServerChunkCache/MainThreadExecutor/pollTask()/parenthesized", """
                    // Paper start - rewrite chunk system
                    final ServerChunkCache serverChunkCache = ServerChunkCache.this;
                    if (serverChunkCache.runDistanceManagerUpdates()) {
        """);
        source.replace("before ServerChunkCache/MainThreadExecutor/pollTask()/call tryScheduleUpdate", "after ServerChunkCache/MainThreadExecutor/pollTask()/call pollTask", """
                        return super.pollTask() | ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)serverChunkCache.level).moonrise$getChunkTaskScheduler().executeMainThreadTask();
        """);
        source.replace("after ServerChunkCache/MainThreadExecutor/pollTask()/if", "after ServerChunkCache/MainThreadExecutor/pollTask()/try", """
                    // Paper end - rewrite chunk system
        """);
        source.replace("before ServerChunkCache/ChunkAndHolder", "head ServerChunkCache/ChunkAndHolder", """
            public static record ChunkAndHolder(LevelChunk chunk, ChunkHolder holder) { // Paper - rewrite chunk system - public
        """);
    }
}
