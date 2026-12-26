package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkHolder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ChunkHolder/fullChunkFuture", "after ChunkHolder/chunkToSave", """
            private volatile CompletableFuture<Either<LevelChunk, ChunkHolder.ChunkLoadingFailure>> fullChunkFuture; private int fullChunkCreateCount; private volatile boolean isFullChunkReady; // Paper - cache chunk ticking stage
            private volatile CompletableFuture<Either<LevelChunk, ChunkHolder.ChunkLoadingFailure>> tickingChunkFuture; private volatile boolean isTickingReady; // Paper - cache chunk ticking stage
            private volatile CompletableFuture<Either<LevelChunk, ChunkHolder.ChunkLoadingFailure>> entityTickingChunkFuture; private volatile boolean isEntityTickingReady; // Paper - cache chunk ticking stage
            public CompletableFuture<ChunkAccess> chunkToSave;  // Paper - public
        """);
        source.replace("after ChunkHolder/ticketLevel", "before ChunkHolder/pos", """
            public volatile int queueLevel; // Paper - private->public, make volatile since this is concurrently accessed
        """);
        source.insert("after ChunkHolder/pendingFullStateConfirmation", """

            public ServerLevel getWorld() { return chunkMap.level; } // Paper
            boolean isUpdateQueued = false; // Paper
            private final ChunkMap chunkMap; // Paper
            // Paper start - no-tick view distance
            public final LevelChunk getSendingChunk() {
                // it's important that we use getChunkAtIfLoadedImmediately to mirror the chunk sending logic used
                // in Chunk's neighbour callback
                LevelChunk ret = this.chunkMap.level.getChunkSource().getChunkAtIfLoadedImmediately(this.pos.x, this.pos.z);
                if (ret != null && ret.areNeighboursLoaded(1)) {
                    return ret;
                }
                return null;
            }
            // Paper end - no-tick view distance

            // Paper start - optimise anyPlayerCloseEnoughForSpawning
            // cached here to avoid a map lookup
            com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<ServerPlayer> playersInMobSpawnRange;
            com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<ServerPlayer> playersInChunkTickRange;

            void onChunkAdd() {
                long key = net.minecraft.server.MCUtil.getCoordinateKey(this.pos);
                this.playersInMobSpawnRange = this.chunkMap.playerMobSpawnMap.getObjectsInRange(key);
                this.playersInChunkTickRange = this.chunkMap.playerChunkTickRangeMap.getObjectsInRange(key);
                // Paper start - optimise chunk tick iteration
                if (this.needsBroadcastChanges()) {
                    this.chunkMap.needsChangeBroadcasting.add(this);
                }
                // Paper end - optimise chunk tick iteration
                // Paper start - optimise checkDespawn
                LevelChunk chunk = this.getFullChunkNowUnchecked();
                if (chunk != null) {
                    chunk.updateGeneralAreaCache();
                }
                // Paper end - optimise checkDespawn
            }

            void onChunkRemove() {
                this.playersInMobSpawnRange = null;
                this.playersInChunkTickRange = null;
                // Paper start - optimise chunk tick iteration
                if (this.needsBroadcastChanges()) {
                    this.chunkMap.needsChangeBroadcasting.remove(this);
                }
                // Paper end - optimise chunk tick iteration
                // Paper start - optimise checkDespawn
                LevelChunk chunk = this.getFullChunkNowUnchecked();
                if (chunk != null) {
                    chunk.removeGeneralAreaCache();
                }
                // Paper end - optimise checkDespawn
            }
            // Paper end - optimise anyPlayerCloseEnoughForSpawning
            long lastAutoSaveTime; // Paper - incremental autosave
            long inactiveTimeStart; // Paper - incremental autosave
            // Paper start - optimize chunk status progression without jumping through thread pool
            public boolean canAdvanceStatus() {
                ChunkStatus status = getChunkHolderStatus();
                ChunkAccess chunk = getAvailableChunkNow();
                return chunk != null && (status == null || chunk.getStatus().isOrAfter(getNextStatus(status)));
            }
            // Paper end
        """);
        source.insert("tail ChunkHolder/<init>(ChunkPos, int, LevelHeightAccessor, LevelLightEngine, ChunkHolder.LevelChangeListener, ChunkHolder.PlayerProvider)", """
                this.chunkMap = (ChunkMap)playersWatchingChunkProvider; // Paper
                this.onChunkAdd(); // Paper - optimise anyPlayerCloseEnoughForSpawning
        """);
        source.replace("after ChunkHolder/<init>(ChunkPos, int, LevelHeightAccessor, LevelLightEngine, ChunkHolder.LevelChangeListener, ChunkHolder.PlayerProvider)", "before ChunkHolder/getFullChunkNow()", """

            // Paper start
            public @Nullable ChunkAccess getAvailableChunkNow() {
                // TODO can we just getStatusFuture(EMPTY)?
                for (ChunkStatus curr = ChunkStatus.FULL, next = curr.getParent(); curr != next; curr = next, next = next.getParent()) {
                    CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>> future = this.getFutureIfPresentUnchecked(curr);
                    Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure> either = future.getNow(null);
                    if (either == null || either.left().isEmpty()) {
                        continue;
                    }
                    return either.left().get();
                }
                return null;
            }
            // Paper end
            // CraftBukkit start
        """);
        source.replace("before ChunkHolder/getTickingChunkFuture()", "head ChunkHolder/getTickingChunkFuture()", """
            public final CompletableFuture<Either<LevelChunk, ChunkHolder.ChunkLoadingFailure>> getTickingChunkFuture() { // Paper - final for inline
        """);
        source.replace("before ChunkHolder/getEntityTickingChunkFuture()", "head ChunkHolder/getEntityTickingChunkFuture()", """
            public final CompletableFuture<Either<LevelChunk, ChunkHolder.ChunkLoadingFailure>> getEntityTickingChunkFuture() { // Paper - final for inline
        """);
        source.replace("before ChunkHolder/getFullChunkFuture()", "head ChunkHolder/getFullChunkFuture()", """
            public final CompletableFuture<Either<LevelChunk, ChunkHolder.ChunkLoadingFailure>> getFullChunkFuture() { // Paper - final for inline
        """);
        source.replace("head ChunkHolder/getTickingChunk()", "head ChunkHolder/getTickingChunk()/block", """
            public final LevelChunk getTickingChunk() { // Paper - final for inline
        """);
        source.replace("head ChunkHolder/getFullChunk()", "head ChunkHolder/getFullChunk()/block", """
            public final LevelChunk getFullChunk() { // Paper - final for inline
        """);
        source.insert("before ChunkHolder/getLastAvailable()", """
            // Paper start
            public ChunkStatus getChunkHolderStatus() {
                for (ChunkStatus curr = ChunkStatus.FULL, next = curr.getParent(); curr != next; curr = next, next = next.getParent()) {
                    CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>> future = this.getFutureIfPresentUnchecked(curr);
                    Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure> either = future.getNow(null);
                    if (either == null || !either.left().isPresent()) {
                        continue;
                    }
                    return curr;
                }

                return null;
            }
            // Paper end

        """);
        source.replace("before ChunkHolder/getChunkToSave()", "head ChunkHolder/getChunkToSave()", """
            public final CompletableFuture<ChunkAccess> getChunkToSave() { // Paper - final for inline
        """);
        source.replace("head ChunkHolder/blockChanged(BlockPos)", "after ChunkHolder/blockChanged(BlockPos)/chunk", """
                if (!pos.isInsideBuildHeightAndWorldBoundsHorizontal(levelHeightAccessor)) return; // Paper - SPIGOT-6086 for all invalid locations; avoid acquiring locks
                LevelChunk chunk = this.getSendingChunk(); // Paper - no-tick view distance
        """);
        source.replace("after ChunkHolder/blockChanged(BlockPos)/equal_to", "after ChunkHolder/blockChanged(BlockPos)/boolean_literal", """
                        this.hasChangedSections = true; this.addToBroadcastMap(); // Paper - optimise chunk tick iteration
        """);
        source.replace("head ChunkHolder/sectionLightChanged(LightLayer, int)", "after ChunkHolder/sectionLightChanged(LightLayer, int)/chunk", """
                ChunkAccess chunk = this.getAvailableChunkNow(); // Paper - no-tick view distance
        """);
        source.replace("ChunkHolder/sectionLightChanged(LightLayer, int)/chunk1", """
                    LevelChunk chunk1 = this.getSendingChunk(); // Paper - no-tick view distance
        """);
        source.insert("before ChunkHolder/sectionLightChanged(LightLayer, int)/l", """
                            this.addToBroadcastMap(); // Paper - optimise chunk tick iteration
        """);
        source.insert("before ChunkHolder/broadcastChanges(LevelChunk)", """
            // Paper start - optimise chunk tick iteration
            public final boolean needsBroadcastChanges() {
                return this.hasChangedSections || !this.skyChangedLightSectionFilter.isEmpty() || !this.blockChangedLightSectionFilter.isEmpty();
            }

            private void addToBroadcastMap() {
                org.spigotmc.AsyncCatcher.catchOp("ChunkHolder update");
                this.chunkMap.needsChangeBroadcasting.add(this);
            }
            // Paper end - optimise chunk tick iteration

        """);
        source.replace("head ChunkHolder/broadcastChanges(LevelChunk)", "before ChunkHolder/broadcastChanges(LevelChunk)/world", """
                if (this.needsBroadcastChanges()) { // Paper - moved into above, other logic needs to call
        """);
        source.replace("head ChunkHolder/broadcast(Packet<?>, boolean)", "tail ChunkHolder/broadcast(Packet<?>, boolean)", """
                // Paper start - per player view distance
                // there can be potential desync with player's last mapped section and the view distance map, so use the
                // view distance map here.
                com.destroystokyo.paper.util.misc.PlayerAreaMap viewDistanceMap = this.chunkMap.playerChunkManager.broadcastMap; // Paper - replace old player chunk manager
                com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<ServerPlayer> players = viewDistanceMap.getObjectsInRange(this.pos);
                if (players == null) {
                    return;
                }

                Object[] backingSet = players.getBackingSet();
                for (int i = 0, len = backingSet.length; i < len; ++i) {
                    Object temp = backingSet[i];
                    if (!(temp instanceof ServerPlayer)) {
                        continue;
                    }
                    ServerPlayer player = (ServerPlayer)temp;
                    if (!this.chunkMap.playerChunkManager.isChunkSent(player, this.pos.x, this.pos.z, onlyOnWatchDistanceEdge)) {
                        continue;
                    }
                    player.connection.send(packet);
                }
                // Paper end - per player view distance
        """);
        source.replace("before ChunkHolder/getPos()", "head ChunkHolder/getPos()", """
            public final ChunkPos getPos() { // Paper - final for inline
        """);
        source.replace("before ChunkHolder/getTicketLevel()", "head ChunkHolder/getTicketLevel()", """
            public final int getTicketLevel() { // Paper - final for inline
        """);
        source.insert("before ChunkHolder/scheduleFullChunkPromotion(ChunkMap, CompletableFuture<Either<LevelChunk, ChunkHolder.ChunkLoadingFailure>>, Executor, ChunkHolder.FullChunkStatus)/call onFullChunkStatusChange", """
                    // Paper start - do not allow ticket level changes
                    boolean unloadingBefore = this.chunkMap.unloadingPlayerChunk;
                    this.chunkMap.unloadingPlayerChunk = true;
                    try {
                    // Paper end  - do not allow ticket level changes
        """);
        source.insert("after ChunkHolder/scheduleFullChunkPromotion(ChunkMap, CompletableFuture<Either<LevelChunk, ChunkHolder.ChunkLoadingFailure>>, Executor, ChunkHolder.FullChunkStatus)/call onFullChunkStatusChange", """
                    } finally { this.chunkMap.unloadingPlayerChunk = unloadingBefore; } // Paper - do not allow ticket level changes
        """);
        source.insert("before ChunkHolder/demoteFullChunk(ChunkMap, ChunkHolder.FullChunkStatus)", """
            // Paper start
            private boolean loadCallbackScheduled = false;
            private boolean unloadCallbackScheduled = false;
            // Paper end

        """);
        source.insert("after ChunkHolder/demoteFullChunk(ChunkMap, ChunkHolder.FullChunkStatus)/call cancel", """
                // Paper start - do not allow ticket level changes
                boolean unloadingBefore = this.chunkMap.unloadingPlayerChunk;
                this.chunkMap.unloadingPlayerChunk = true;
                try { // Paper end  - do not allow ticket level changes
        """);
        source.insert("tail ChunkHolder/demoteFullChunk(ChunkMap, ChunkHolder.FullChunkStatus)", """
                } finally { this.chunkMap.unloadingPlayerChunk = unloadingBefore; } // Paper - do not allow ticket level changes
        """);
        source.insert("before ChunkHolder/updateFutures(ChunkMap, Executor)", """
            protected long updateCount; // Paper - correctly handle recursion
        """);
        source.insert("head ChunkHolder/updateFutures(ChunkMap, Executor)", """
                io.papermc.paper.util.TickThread.ensureTickThread("Async ticket level update"); // Paper
                long updateCount = ++this.updateCount; // Paper - correctly handle recursion
        """);
        source.replace("after ChunkHolder/updateFutures(ChunkMap, Executor)/flag", "after ChunkHolder/updateFutures(ChunkMap, Executor)/flag1", """
                boolean flag1 = this.ticketLevel <= ChunkMap.MAX_CHUNK_DISTANCE; // Paper - diff on change: (flag1 = new ticket level is in loadable range)
        """);
        source.insert("head ChunkHolder/updateFutures(ChunkMap, Executor)/block [3/22]", """
                        io.papermc.paper.util.TickThread.ensureTickThread("Async full status chunk future completion"); // Paper
        """);
        source.replace("before ChunkHolder/updateFutures(ChunkMap, Executor)/if [2/14]", "head ChunkHolder/updateFutures(ChunkMap, Executor)/block [4/22]", """
                        if (chunk != null && chunk.wasLoadCallbackInvoked() && ChunkHolder.this.ticketLevel > 33) { // Paper - only invoke unload if load was called
                            // Paper  start - only schedule once, now the future is no longer completed as RIGHT if unloaded...
                            if (ChunkHolder.this.unloadCallbackScheduled) {
                                return;
                            }
                            ChunkHolder.this.unloadCallbackScheduled = true;
                            // Paper  end - only schedule once, now the future is no longer completed as RIGHT if unloaded...
        """);
        source.insert("head ChunkHolder/updateFutures(ChunkMap, Executor)/block [5/22]", """
                                // Paper  start - only schedule once, now the future is no longer completed as RIGHT if unloaded...
                                ChunkHolder.this.unloadCallbackScheduled = false;
                                if (ChunkHolder.this.ticketLevel <= 33) {
                                    return;
                                }
                                // Paper  end - only schedule once, now the future is no longer completed as RIGHT if unloaded...
        """);
        source.insert("tail ChunkHolder/updateFutures(ChunkMap, Executor)/block [2/22]", """
                    // Paper start - correctly handle recursion
                    if (this.updateCount != updateCount) {
                        // something else updated ticket level for us.
                        return;
                    }
                    // Paper end - correctly handle recursion
        """);
        source.insert("before ChunkHolder/updateFutures(ChunkMap, Executor)/or_assignment", """
                boolean prevHasBeenLoaded = this.wasAccessibleSinceLastSave; // Paper
        """);
        source.insert("after ChunkHolder/updateFutures(ChunkMap, Executor)/or_assignment", """
                // Paper start - incremental autosave
                if (this.wasAccessibleSinceLastSave & !prevHasBeenLoaded) {
                    long timeSinceAutoSave = this.inactiveTimeStart - this.lastAutoSaveTime;
                    if (timeSinceAutoSave < 0) {
                        // safest bet is to assume autosave is needed here
                        timeSinceAutoSave = this.chunkMap.level.paperConfig.autoSavePeriod;
                    }
                    this.lastAutoSaveTime = this.chunkMap.level.getGameTime() - timeSinceAutoSave;
                    this.chunkMap.autoSaveQueue.add(this);
                }
                // Paper end
        """);
        source.insert("before ChunkHolder/updateFutures(ChunkMap, Executor)/call prepareAccessibleChunk", """
                    int expectCreateCount = ++this.fullChunkCreateCount; // Paper
        """);
        source.insert("before ChunkHolder/updateFutures(ChunkMap, Executor)/string_literal [2/5]", """
                    // Paper start - cache ticking ready status
                    this.fullChunkFuture.thenAccept(either -> {
                        io.papermc.paper.util.TickThread.ensureTickThread("Async full chunk future completion"); // Paper
                        final Optional<LevelChunk> left = either.left();
                        if (left.isPresent() && ChunkHolder.this.fullChunkCreateCount == expectCreateCount) {
                            // note: Here is a very good place to add callbacks to logic waiting on this.
                            LevelChunk fullChunk = either.left().get();
                            ChunkHolder.this.isFullChunkReady = true;
                            fullChunk.playerChunk = ChunkHolder.this;
                            this.chunkMap.distanceManager.clearPriorityTickets(pos);
                        }
                    });
        """);
        source.insert("tail ChunkHolder/updateFutures(ChunkMap, Executor)/block [11/22]", """
                    ++this.fullChunkCreateCount; // Paper - cache ticking ready status
                    this.isFullChunkReady = false; // Paper - cache ticking ready status
        """);
        source.insert("before ChunkHolder/updateFutures(ChunkMap, Executor)/string_literal [3/5]", """
                    // Paper start - cache ticking ready status
                    this.tickingChunkFuture.thenAccept(either -> {
                        io.papermc.paper.util.TickThread.ensureTickThread("Async full chunk future completion"); // Paper
                        either.ifLeft(chunk -> {
                            // note: Here is a very good place to add callbacks to logic waiting on this.
                            ChunkHolder.this.isTickingReady = true;
                            // Paper start - ticking chunk set
                            ChunkHolder.this.chunkMap.level.getChunkSource().tickingChunks.add(chunk);
                            // Paper end - ticking chunk set
                        });
                    });
                    // Paper end
        """);
        source.replace("head ChunkHolder/updateFutures(ChunkMap, Executor)/block [13/22]", "before ChunkHolder/updateFutures(ChunkMap, Executor)/assignment [4/7]", """
                    this.tickingChunkFuture.complete(ChunkHolder.UNLOADED_LEVEL_CHUNK); this.isTickingReady = false; // Paper - cache chunk ticking stage
        """);
        source.insert("tail ChunkHolder/updateFutures(ChunkMap, Executor)/block [13/22]", """
                    // Paper start - ticking chunk set
                    LevelChunk chunkIfCached = this.getFullChunkNowUnchecked();
                    if (chunkIfCached != null) {
                        this.chunkMap.level.getChunkSource().tickingChunks.remove(chunkIfCached);
                    }
                    // Paper end - ticking chunk set
        """);
        source.insert("before ChunkHolder/updateFutures(ChunkMap, Executor)/string_literal [4/5]", """
                    // Paper start - cache ticking ready status
                    this.entityTickingChunkFuture.thenAccept(either -> {
                        io.papermc.paper.util.TickThread.ensureTickThread("Async full chunk future completion"); // Paper
                        either.ifLeft(chunk -> {
                            ChunkHolder.this.isEntityTickingReady = true;
                            // Paper start - entity ticking chunk set
                            ChunkHolder.this.chunkMap.level.getChunkSource().entityTickingChunks.add(chunk);
                            // Paper end - entity ticking chunk set
                        });
                    });
                    // Paper end
        """);
        source.replace("head ChunkHolder/updateFutures(ChunkMap, Executor)/block [16/22]", "before ChunkHolder/updateFutures(ChunkMap, Executor)/assignment [6/7]", """
                    this.entityTickingChunkFuture.complete(ChunkHolder.UNLOADED_LEVEL_CHUNK); this.isEntityTickingReady = false; // Paper - cache chunk ticking stage
        """);
        source.insert("tail ChunkHolder/updateFutures(ChunkMap, Executor)/block [16/22]", """
                    // Paper start - entity ticking chunk set
                    LevelChunk chunkIfCached = this.getFullChunkNowUnchecked();
                    if (chunkIfCached != null) {
                        this.chunkMap.level.getChunkSource().entityTickingChunks.remove(chunkIfCached);
                    }
                    // Paper end - entity ticking chunk set
        """);
        source.replace("ChunkHolder/updateFutures(ChunkMap, Executor)/member_reference", """
                //this.onLevelChange.onLevelChange(this.pos, this::getQueueLevel, this.ticketLevel, this::setQueueLevel);
                // Paper start - raise IO/load priority if priority changes, use our preferred priority
                priorityBoost = chunkMap.distanceManager.getChunkPriority(pos);
                int currRequestedPriority = this.requestedPriority;
                int priority = getDemandedPriority();
                int newRequestedPriority = this.requestedPriority = priority;
                if (this.queueLevel > priority) {
                    int ioPriority = com.destroystokyo.paper.io.PrioritizedTaskQueue.NORMAL_PRIORITY;
                    if (priority <= 10) {
                        ioPriority = com.destroystokyo.paper.io.PrioritizedTaskQueue.HIGHEST_PRIORITY;
                    } else if (priority <= 20) {
                        ioPriority = com.destroystokyo.paper.io.PrioritizedTaskQueue.HIGH_PRIORITY;
                    }
                    chunkMap.level.asyncChunkTaskManager.raisePriority(pos.x, pos.z, ioPriority);
                    chunkMap.level.getChunkSource().getLightEngine().queue.changePriority(pos.toLong(), this.queueLevel, priority); // Paper // Restore this in chunk priority later?
                }
                if (currRequestedPriority != newRequestedPriority) {
                    this.onLevelChange.onLevelChange(this.pos, () -> this.queueLevel, priority, p -> this.queueLevel = p); // use preferred priority
                    int neighborsPriority = getNeighborsPriority();
                    this.neighbors.forEach((neighbor, neighborDesired) -> neighbor.setNeighborPriority(this, neighborsPriority));
                }
                // Paper end
        """);
        source.insert("head ChunkHolder/updateFutures(ChunkMap, Executor)/block [19/22]", """
                        io.papermc.paper.util.TickThread.ensureTickThread("Async full status chunk future completion"); // Paper
        """);
        source.replace("before ChunkHolder/updateFutures(ChunkMap, Executor)/if [14/14]", "head ChunkHolder/updateFutures(ChunkMap, Executor)/block [20/22]", """
                        if (chunk != null && ChunkHolder.this.oldTicketLevel <= 33 && !chunk.wasLoadCallbackInvoked()) { // Paper - ensure ticket level is set to loaded before calling, as now this can complete with ticket level > 33
                            // Paper  start - only schedule once, now the future is no longer completed as RIGHT if unloaded...
                            if (ChunkHolder.this.loadCallbackScheduled) {
                                return;
                            }
                            ChunkHolder.this.loadCallbackScheduled = true;
                            // Paper  end - only schedule once, now the future is no longer completed as RIGHT if unloaded...
        """);
        source.replace("ChunkHolder/updateFutures(ChunkMap, Executor)/call loadCallback", """
                                ChunkHolder.this.loadCallbackScheduled = false; // Paper  - only schedule once, now the future is no longer completed as RIGHT if unloaded...
                                if (ChunkHolder.this.oldTicketLevel <= 33) chunk.loadCallback(); // Paper "
        """);
        source.insert("head ChunkHolder/refreshAccessibility()", """
                boolean prev = this.wasAccessibleSinceLastSave; // Paper
        """);
        source.insert("tail ChunkHolder/refreshAccessibility()", """
                // Paper start - incremental autosave
                if (prev != this.wasAccessibleSinceLastSave) {
                    if (this.wasAccessibleSinceLastSave) {
                        long timeSinceAutoSave = this.inactiveTimeStart - this.lastAutoSaveTime;
                        if (timeSinceAutoSave < 0) {
                            // safest bet is to assume autosave is needed here
                            timeSinceAutoSave = this.chunkMap.level.paperConfig.autoSavePeriod;
                        }
                        this.lastAutoSaveTime = this.chunkMap.level.getGameTime() - timeSinceAutoSave;
                        this.chunkMap.autoSaveQueue.add(this);
                    } else {
                        this.inactiveTimeStart = this.chunkMap.level.getGameTime();
                        this.chunkMap.autoSaveQueue.remove(this);
                    }
                }
                // Paper end
        """);
        source.insert("after ChunkHolder/refreshAccessibility()", """

            // Paper start - incremental autosave
            public boolean setHasBeenLoaded() {
                this.wasAccessibleSinceLastSave = getFullChunkStatus(this.ticketLevel).isOrAfter(ChunkHolder.FullChunkStatus.BORDER);
                return this.wasAccessibleSinceLastSave;
            }
            // Paper end
        """);
        source.insert("tail ChunkHolder", """

            // Paper start - Chunk gen/load priority system
            volatile int neighborPriority = -1;
            volatile int priorityBoost = 0;
            public final java.util.concurrent.ConcurrentHashMap<ChunkHolder, ChunkStatus> neighbors = new java.util.concurrent.ConcurrentHashMap<>();
            public final it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap<Integer> neighborPriorities = new it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap<>();
            int requestedPriority = ChunkMap.MAX_CHUNK_DISTANCE + 1; // this priority is possible pending, but is used to ensure needless updates are not queued

            private int getDemandedPriority() {
                int priority = neighborPriority; // if we have a neighbor priority, use it
                int myPriority = getMyPriority();

                if (priority == -1 || (ticketLevel <= 33 && priority > myPriority)) {
                    priority = myPriority;
                }

                return Math.max(1, Math.min(Math.max(ticketLevel, ChunkMap.MAX_CHUNK_DISTANCE), priority));
            }

            private int getMyPriority() {
                if (priorityBoost == DistanceManager.URGENT_PRIORITY) {
                    return 2; // Urgent - ticket level isn't always 31 so 33-30 = 3, but allow 1 more tasks to go below this for dependents
                }
                return ticketLevel - priorityBoost;
            }

            private int getNeighborsPriority() {
                return (neighborPriorities.isEmpty() ? getMyPriority() : getDemandedPriority()) + 1;
            }

            public void onNeighborRequest(ChunkHolder neighbor, ChunkStatus status) {
                neighbor.setNeighborPriority(this, getNeighborsPriority());
                this.neighbors.compute(neighbor, (playerChunk, currentWantedStatus) -> {
                    if (currentWantedStatus == null || !currentWantedStatus.isOrAfter(status)) {
                        //System.out.println(this + " request " + neighbor + " at " + status + " currently " + currentWantedStatus);
                        return status;
                    } else {
                        //System.out.println(this + " requested " + neighbor + " at " + status + " but thats lower than other wanted status " + currentWantedStatus);
                        return currentWantedStatus;
                    }
                });

            }

            public void onNeighborDone(ChunkHolder neighbor, ChunkStatus chunkstatus, ChunkAccess chunk) {
                this.neighbors.compute(neighbor, (playerChunk, wantedStatus) -> {
                    if (wantedStatus != null && chunkstatus.isOrAfter(wantedStatus)) {
                        //System.out.println(this + " neighbor done at " + neighbor + " for status " + chunkstatus + " wanted " + wantedStatus);
                        neighbor.removeNeighborPriority(this);
                        return null;
                    } else {
                        //System.out.println(this + " neighbor finished our previous request at " + neighbor + " for status " + chunkstatus + " but we now want instead " + wantedStatus);
                        return wantedStatus;
                    }
                });
            }

            private void removeNeighborPriority(ChunkHolder requester) {
                synchronized (neighborPriorities) {
                    neighborPriorities.remove(requester.pos.toLong());
                    recalcNeighborPriority();
                }
                checkPriority();
            }


            private void setNeighborPriority(ChunkHolder requester, int priority) {
                synchronized (neighborPriorities) {
                    if (!Integer.valueOf(priority).equals(neighborPriorities.put(requester.pos.toLong(), Integer.valueOf(priority)))) {
                        recalcNeighborPriority();
                    }
                }
                checkPriority();
            }

            private void recalcNeighborPriority() {
                neighborPriority = -1;
                if (!neighborPriorities.isEmpty()) {
                    synchronized (neighborPriorities) {
                        for (Integer neighbor : neighborPriorities.values()) {
                            if (neighbor < neighborPriority || neighborPriority == -1) {
                                neighborPriority = neighbor;
                            }
                        }
                    }
                }
            }
            private void checkPriority() {
                if (this.requestedPriority != getDemandedPriority()) this.chunkMap.queueHolderUpdate(this);
            }

            public final double getDistance(ServerPlayer player) {
                return getDistance(player.getX(), player.getZ());
            }
            public final double getDistance(double blockX, double blockZ) {
                int cx = net.minecraft.server.MCUtil.fastFloor(blockX) >> 4;
                int cz = net.minecraft.server.MCUtil.fastFloor(blockZ) >> 4;
                final double x = pos.x - cx;
                final double z = pos.z - cz;
                return (x * x) + (z * z);
            }

            public final double getDistanceFrom(BlockPos pos) {
                return getDistance(pos.getX(), pos.getZ());
            }

            public static ChunkStatus getNextStatus(ChunkStatus status) {
                if (status == ChunkStatus.FULL) {
                    return status;
                }
                return CHUNK_STATUSES.get(status.getIndex() + 1);
            }
            public CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>> getStatusFutureUncheckedMain(ChunkStatus chunkstatus) {
                return ensureMain(getFutureIfPresentUnchecked(chunkstatus));
            }
            public <T> CompletableFuture<T> ensureMain(CompletableFuture<T> future) {
                return future.thenApplyAsync(r -> r, chunkMap.mainInvokingExecutor);
            }

            @Override
            public String toString() {
                return "PlayerChunk{" +
                    "location=" + pos +
                    ", ticketLevel=" + ticketLevel + "/" + getStatus(this.ticketLevel) +
                    ", chunkHolderStatus=" + getChunkHolderStatus() +
                    ", neighborPriority=" + getNeighborsPriority() +
                    ", priority=(" + ticketLevel + " - " + priorityBoost +" vs N " + neighborPriority + ") = " + getDemandedPriority() + " A " + queueLevel +
                    '}';
            }
            public final boolean isEntityTickingReady() {
                return this.isEntityTickingReady;
            }

            public final boolean isTickingReady() {
                return this.isTickingReady;
            }

            public final boolean isFullChunkReady() {
                return this.isFullChunkReady;
            }
            // Paper end
        """);
    }
}
