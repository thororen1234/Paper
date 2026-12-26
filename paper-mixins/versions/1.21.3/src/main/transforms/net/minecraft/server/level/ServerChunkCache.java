package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerChunkCache implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ServerChunkCache", "after ServerChunkCache/use ChunkSource", """
        public class ServerChunkCache extends ChunkSource implements ca.spottedleaf.moonrise.patches.chunk_system.world.ChunkSystemServerChunkCache { // Paper - rewrite chunk system
        """);
        source.insert("after ServerChunkCache/lastSpawnState", """
            // Paper start
            private final ca.spottedleaf.concurrentutil.map.ConcurrentLong2ReferenceChainedHashTable<net.minecraft.world.level.chunk.LevelChunk> fullChunks = new ca.spottedleaf.concurrentutil.map.ConcurrentLong2ReferenceChainedHashTable<>();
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

            private ChunkAccess syncLoad(final int chunkX, final int chunkZ, final ChunkStatus toStatus) {
                final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkTaskScheduler chunkTaskScheduler = ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getChunkTaskScheduler();
                final CompletableFuture<ChunkAccess> completable = new CompletableFuture<>();
                chunkTaskScheduler.scheduleChunkLoad(
                    chunkX, chunkZ, toStatus, true, ca.spottedleaf.concurrentutil.util.Priority.BLOCKING,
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
            private boolean isChunkNearPlayer(final ChunkMap chunkMap, final ChunkPos chunkPos, final LevelChunk levelChunk) {
                final ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkData chunkData = ((ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkSystemChunkHolder)((ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkSystemLevelChunk)levelChunk).moonrise$getChunkAndHolder().holder())
                    .moonrise$getRealChunkHolder().holderData;
                final ca.spottedleaf.moonrise.common.misc.NearbyPlayers.TrackedChunk nearbyPlayers = chunkData.nearbyPlayers;
                if (nearbyPlayers == null) {
                    return false;
                }

                final ca.spottedleaf.moonrise.common.list.ReferenceList<ServerPlayer> players = nearbyPlayers.getPlayers(ca.spottedleaf.moonrise.common.misc.NearbyPlayers.NearbyMapType.SPAWN_RANGE);

                if (players == null) {
                    return false;
                }

                final ServerPlayer[] raw = players.getRawDataUnchecked();
                final int len = players.size();

                Objects.checkFromIndexSize(0, len, raw.length);
                for (int i = 0; i < len; ++i) {
                    if (chunkMap.playerIsCloseEnoughForSpawning(raw[i], chunkPos, 16384.0D)) { // Spigot (reducedRange = false)
                        return true;
                    }
                }

                return false;
            }
            // Paper end - chunk tick iteration optimisations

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
        source.replace("before ServerChunkCache/getChunk(int, int, ChunkStatus, boolean)/use Thread", "after ServerChunkCache/getChunk(int, int, ChunkStatus, boolean)/k", """
                // Paper start - rewrite chunk system
                if (leastStatus == ChunkStatus.FULL) {
                    final LevelChunk ret = this.fullChunks.get(ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkKey(x, z));
        """);
        source.replace("before ServerChunkCache/getChunk(int, int, ChunkStatus, boolean)/l", "after ServerChunkCache/getChunk(int, int, ChunkStatus, boolean)/if [2/4]", """
                    if (ret != null) {
                        return ret;
        """);
        source.replace("before ServerChunkCache/getChunk(int, int, ChunkStatus, boolean)/string_literal [2/3]", "after ServerChunkCache/getChunk(int, int, ChunkStatus, boolean)/if [4/4]", """
                    return create ? this.getChunkFallback(x, z, leastStatus, create) : null;
        """);
        source.insert("tail ServerChunkCache/getChunk(int, int, ChunkStatus, boolean)", """

                return this.getChunkFallback(x, z, leastStatus, create);
                // Paper end - rewrite chunk system
        """);
        source.replace("before ServerChunkCache/getChunkNow(int, int)/use Thread", "after ServerChunkCache/getChunkNow(int, int)/playerchunk", """
                // Paper start - rewrite chunk system
                final LevelChunk ret = this.fullChunks.get(ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkKey(chunkX, chunkZ));
                if (!ca.spottedleaf.moonrise.common.PlatformHooks.get().hasCurrentlyLoadingChunk()) {
                    return ret;
                }
        """);
        source.replace("before ServerChunkCache/getChunkNow(int, int)/if [3/5]", "after ServerChunkCache/getChunkNow(int, int)/if [4/5]", """
                if (ret != null || !ca.spottedleaf.moonrise.common.util.TickThread.isTickThread()) {
                    return ret;
                }
        """);
        source.replace("before ServerChunkCache/getChunkNow(int, int)/return [5/5]", "after ServerChunkCache/getChunkNow(int, int)/if [3/5]", """
                final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder holder = ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getChunkTaskScheduler()
                    .chunkHolderManager.getChunkHolder(chunkX, chunkZ);
                if (holder == null) {
                    return ret;
        """);
        source.insert("tail ServerChunkCache/getChunkNow(int, int)", """

                return ca.spottedleaf.moonrise.common.PlatformHooks.get().getCurrentlyLoadingChunk(holder.vanillaChunkHolder);
                // Paper end - rewrite chunk system
        """);
        source.replace("head ServerChunkCache/getChunkFutureMainThread(int, int, ChunkStatus, boolean)", "after ServerChunkCache/getChunkFutureMainThread(int, int, ChunkStatus, boolean)/if [3/4]", """
                // Paper start - rewrite chunk system
                ca.spottedleaf.moonrise.common.util.TickThread.ensureTickThread(this.level, chunkX, chunkZ, "Scheduling chunk load off-main");

                final int minLevel = ChunkLevel.byStatus(leastStatus);
                final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder chunkHolder = ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(chunkX, chunkZ);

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
                        ca.spottedleaf.concurrentutil.util.Priority.HIGHER,
                        complete
                    );

                    return ret;
                } else {
                    // can return now
                    return CompletableFuture.completedFuture(ChunkResult.of(ifPresent));
                }
                // Paper end - rewrite chunk system
        """);
        source.replace("head ServerChunkCache/hasChunk(int, int)/block", "tail ServerChunkCache/hasChunk(int, int)", """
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
        source.replace("head ServerChunkCache/isPositionTicking(long)", "tail ServerChunkCache/isPositionTicking(long)", """
                // Paper start - rewrite chunk system
                final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder newChunkHolder = ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(pos);
                return newChunkHolder != null && newChunkHolder.isTickingReady();
                // Paper end - rewrite chunk system
        """);
        source.replace("head ServerChunkCache/save(boolean)", "after ServerChunkCache/save(boolean)/call runDistanceManagerUpdates", """
                // Paper - rewrite chunk system
        """);
        source.replace("head ServerChunkCache/close(boolean)", "after ServerChunkCache/close(boolean)/if", "");
        source.insert("before ServerChunkCache/close(boolean)/access dataStorage", """
                // Paper - rewrite chunk system
        """);
        source.replace("before ServerChunkCache/close(boolean)/access lightEngine", "tail ServerChunkCache/close(boolean)", """
                ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getChunkTaskScheduler().chunkHolderManager.close(save, true); // Paper - rewrite chunk system
        """);
        source.insert("head ServerChunkCache/purgeUnload()", """
                if (true) return; // Paper - rewrite chunk system
        """);
        source.replace("after ServerChunkCache/tick(BooleanSupplier, boolean)/call push", "before ServerChunkCache/tick(BooleanSupplier, boolean)/conditional_or", "");
        source.replace("after ServerChunkCache/tick(BooleanSupplier, boolean)/call runDistanceManagerUpdates", "after ServerChunkCache/tick(BooleanSupplier, boolean)/use this [5/13]", "");
        source.insert("before ServerChunkCache/tick(BooleanSupplier, boolean)/call tickChunks", """
                    ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getPlayerChunkLoader().tick(); // Paper - rewrite chunk system
        """);
        source.replace("after ServerChunkCache/tick(BooleanSupplier, boolean)/call tickChunks", "after ServerChunkCache/tick(BooleanSupplier, boolean)/use this [7/13]", "");
        source.replace("before ServerChunkCache/tick(BooleanSupplier, boolean)/use this [9/13]", "tail ServerChunkCache/tick(BooleanSupplier, boolean)/block [3/3]", "");
        source.replace("ServerChunkCache/tick(BooleanSupplier, boolean)/use this [10/13]", "");
        source.replace("after ServerChunkCache/tick(BooleanSupplier, boolean)/use shouldKeepTicking", "before ServerChunkCache/tick(BooleanSupplier, boolean)/call pop", "");
        source.replace("ServerChunkCache/tickChunks()/use Util", """
                            // Paper start - chunk tick iteration optimisation
                            this.shuffleRandom.setSeed(this.level.random.nextLong());
                            if (!this.level.paperConfig().entities.spawning.perPlayerMobSpawns) Util.shuffle(list, this.shuffleRandom); // Paper - Optional per player mob spawns; do not need this when per-player is enabled
                            // Paper end - chunk tick iteration optimisation
        """);
        source.replace("ServerChunkCache/broadcastChangedChunks(ProfilerFiller)/chunk", """
                    LevelChunk chunk = playerchunk.getChunkToSend(); // Paper - rewrite chunk system
        """);
        source.replace("head ServerChunkCache/collectTickingChunks(List<LevelChunk>)", "after ServerChunkCache/collectTickingChunks(List<LevelChunk>)/chunk", """
                // Paper start - chunk tick iteration optimisation
                final ca.spottedleaf.moonrise.common.list.ReferenceList<net.minecraft.server.level.ServerChunkCache.ChunkAndHolder> tickingChunks =
                    ((ca.spottedleaf.moonrise.patches.chunk_tick_iteration.ChunkTickServerLevel)this.level).moonrise$getPlayerTickingChunks();
        """);
        source.replace("before ServerChunkCache/collectTickingChunks(List<LevelChunk>)/if", "after ServerChunkCache/collectTickingChunks(List<LevelChunk>)/call add", """
                final ServerChunkCache.ChunkAndHolder[] raw = tickingChunks.getRawDataUnchecked();
                final int size = tickingChunks.size();

                final ChunkMap chunkMap = this.chunkMap;

                for (int i = 0; i < size; ++i) {
                    final ServerChunkCache.ChunkAndHolder chunkAndHolder = raw[i];
                    final LevelChunk levelChunk = chunkAndHolder.chunk();

                    if (!this.isChunkNearPlayer(chunkMap, levelChunk.getPos(), levelChunk)) {
                        continue;
        """);
        source.replace("tail ServerChunkCache/collectTickingChunks(List<LevelChunk>)/block [2/3]", "tail ServerChunkCache/collectTickingChunks(List<LevelChunk>)", """
                    chunks.add(levelChunk);
                }
                // Paper end - chunk tick iteration optimisation
        """);
        source.replace("ServerChunkCache/tickChunks(ProfilerFiller, long, List<LevelChunk>)/use j", """
                // Paper start - Optional per player mob spawns
                final int naturalSpawnChunkCount = j;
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
        """);
        source.insert("before ServerChunkCache/tickChunks(ProfilerFiller, long, List<LevelChunk>)/flag1", """
                    // Paper start - PlayerNaturallySpawnCreaturesEvent
                    for (ServerPlayer entityPlayer : this.level.players()) {
                        int chunkRange = Math.min(level.spigotConfig.mobSpawnRange, entityPlayer.getBukkitEntity().getViewDistance());
                        chunkRange = Math.min(chunkRange, 8);
                        entityPlayer.playerNaturallySpawnedEvent = new com.destroystokyo.paper.event.entity.PlayerNaturallySpawnCreaturesEvent(entityPlayer.getBukkitEntity(), (byte) chunkRange);
                        entityPlayer.playerNaturallySpawnedEvent.callEvent();
                    }
                    // Paper end - PlayerNaturallySpawnCreaturesEvent
        """);
        source.replace("before ServerChunkCache/tickChunks(ProfilerFiller, long, List<LevelChunk>)/call toLong", "after ServerChunkCache/tickChunks(ProfilerFiller, long, List<LevelChunk>)/call startTiming", """
                    if (true) { // Paper - rewrite chunk system
        """);
        source.replace("ServerChunkCache/tickChunks(ProfilerFiller, long, List<LevelChunk>)/call stopTiming", "");
        source.replace("head ServerChunkCache/getFullChunk(long, Consumer<LevelChunk>)", "after ServerChunkCache/getFullChunk(long, Consumer<LevelChunk>)/type_cast", """
                // Paper start - rewrite chunk system
                // note: bypass currentlyLoaded from getChunkNow
                final LevelChunk fullChunk = this.fullChunks.get(pos);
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
        source.replace("before ServerChunkCache/MainThreadExecutor/pollTask()/access lightEngine", "after ServerChunkCache/MainThreadExecutor/pollTask()/use super", """
                        return super.pollTask() | ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)serverChunkCache.level).moonrise$getChunkTaskScheduler().executeMainThreadTask();
        """);
        source.replace("after ServerChunkCache/MainThreadExecutor/pollTask()/if", "after ServerChunkCache/MainThreadExecutor/pollTask()/try", """
                    // Paper end - rewrite chunk system
        """);
        source.replace("before ServerChunkCache/ChunkAndHolder", "after ServerChunkCache/ChunkAndHolder/chunk", """
            public static record ChunkAndHolder(LevelChunk chunk, ChunkHolder holder) { // Paper - rewrite chunk system - public
        """);
    }
}
