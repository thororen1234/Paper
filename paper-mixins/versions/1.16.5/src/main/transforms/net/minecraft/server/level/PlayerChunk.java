package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PlayerChunk implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use com", """
        import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap; // Paper
        """);
        source.insert("before access MathHelper", """
        import net.minecraft.server.MCUtil;
        """);
        source.insert("before PlayerChunk", """
        // CraftBukkit start
        import net.minecraft.server.MinecraftServer;
        // CraftBukkit end

        """);
        source.insert("after PlayerChunk/call values", """
            boolean isUpdateQueued = false; // Paper
        """);
        source.replace("after PlayerChunk/statusFutures", "before PlayerChunk/chunkSave", """
            private volatile CompletableFuture<Either<Chunk, PlayerChunk.Failure>> fullChunkFuture; private int fullChunkCreateCount; private volatile boolean isFullChunkReady; // Paper - cache chunk ticking stage
            private volatile CompletableFuture<Either<Chunk, PlayerChunk.Failure>> tickingFuture; private volatile boolean isTickingReady; // Paper - cache chunk ticking stage
            private volatile CompletableFuture<Either<Chunk, PlayerChunk.Failure>> entityTickingFuture; private volatile boolean isEntityTickingReady; // Paper - cache chunk ticking stage
        """);
        source.replace("before PlayerChunk/n", "before PlayerChunk/p", """
            volatile int n; public final int getCurrentPriority() { return n; } // Paper - OBFHELPER - make volatile since this is concurrently accessed
            public final ChunkCoordIntPair location; // Paper - private -> public
        """);
        source.insert("before PlayerChunk/<init>(ChunkCoordIntPair, int, LightEngine, PlayerChunk.c, PlayerChunk.d)", """
            private final PlayerChunkMap chunkMap; // Paper
            public WorldServer getWorld() { return chunkMap.world; } // Paper

            long lastAutoSaveTime; // Paper - incremental autosave
            long inactiveTimeStart; // Paper - incremental autosave

            // Paper start - optimise isOutsideOfRange
            // cached here to avoid a map lookup
            com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<EntityPlayer> playersInMobSpawnRange;
            com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<EntityPlayer> playersInChunkTickRange;

            void updateRanges() {
                long key = net.minecraft.server.MCUtil.getCoordinateKey(this.location);
                this.playersInMobSpawnRange = this.chunkMap.playerMobSpawnMap.getObjectsInRange(key);
                this.playersInChunkTickRange = this.chunkMap.playerChunkTickRangeMap.getObjectsInRange(key);
            }
            // Paper end - optimise isOutsideOfRange
            // Paper start - optimize chunk status progression without jumping through thread pool
            public boolean canAdvanceStatus() {
                ChunkStatus status = getChunkHolderStatus();
                IChunkAccess chunk = getAvailableChunkNow();
                return chunk != null && (status == null || chunk.getChunkStatus().isAtLeastStatus(getNextStatus(status)));
            }
            // Paper end

            // Paper start - no-tick view distance
            public final Chunk getSendingChunk() {
                // it's important that we use getChunkAtIfLoadedImmediately to mirror the chunk sending logic used
                // in Chunk's neighbour callback
                Chunk ret = this.chunkMap.world.getChunkProvider().getChunkAtIfLoadedImmediately(this.location.x, this.location.z);
                if (ret != null && ret.areNeighboursLoaded(1)) {
                    return ret;
                }
                return null;
            }
            // Paper end - no-tick view distance
            // Paper start - Chunk gen/load priority system
            volatile int neighborPriority = -1;
            volatile int priorityBoost = 0;
            public final java.util.concurrent.ConcurrentHashMap<PlayerChunk, ChunkStatus> neighbors = new java.util.concurrent.ConcurrentHashMap<>();
            public final Long2ObjectOpenHashMap<Integer> neighborPriorities = new Long2ObjectOpenHashMap<>();

            private int getDemandedPriority() {
                int priority = neighborPriority; // if we have a neighbor priority, use it
                int myPriority = getMyPriority();

                if (priority == -1 || (ticketLevel <= 33 && priority > myPriority)) {
                    priority = myPriority;
                }

                return Math.max(1, Math.min(Math.max(ticketLevel, PlayerChunkMap.GOLDEN_TICKET), priority));
            }

            private int getMyPriority() {
                if (priorityBoost == ChunkMapDistance.URGENT_PRIORITY) {
                    return 2; // Urgent - ticket level isn't always 31 so 33-30 = 3, but allow 1 more tasks to go below this for dependents
                }
                return ticketLevel - priorityBoost;
            }

            private int getNeighborsPriority() {
                return (neighborPriorities.isEmpty() ? getMyPriority() : getDemandedPriority()) + 1;
            }

            public void onNeighborRequest(PlayerChunk neighbor, ChunkStatus status) {
                neighbor.setNeighborPriority(this, getNeighborsPriority());
                this.neighbors.compute(neighbor, (playerChunk, currentWantedStatus) -> {
                    if (currentWantedStatus == null || !currentWantedStatus.isAtLeastStatus(status)) {
                        //System.out.println(this + " request " + neighbor + " at " + status + " currently " + currentWantedStatus);
                        return status;
                    } else {
                        //System.out.println(this + " requested " + neighbor + " at " + status + " but thats lower than other wanted status " + currentWantedStatus);
                        return currentWantedStatus;
                    }
                });

            }

            public void onNeighborDone(PlayerChunk neighbor, ChunkStatus chunkstatus, IChunkAccess chunk) {
                this.neighbors.compute(neighbor, (playerChunk, wantedStatus) -> {
                    if (wantedStatus != null && chunkstatus.isAtLeastStatus(wantedStatus)) {
                        //System.out.println(this + " neighbor done at " + neighbor + " for status " + chunkstatus + " wanted " + wantedStatus);
                        neighbor.removeNeighborPriority(this);
                        return null;
                    } else {
                        //System.out.println(this + " neighbor finished our previous request at " + neighbor + " for status " + chunkstatus + " but we now want instead " + wantedStatus);
                        return wantedStatus;
                    }
                });
            }

            private void removeNeighborPriority(PlayerChunk requester) {
                synchronized (neighborPriorities) {
                    neighborPriorities.remove(requester.location.pair());
                    recalcNeighborPriority();
                }
                checkPriority();
            }


            private void setNeighborPriority(PlayerChunk requester, int priority) {
                synchronized (neighborPriorities) {
                    neighborPriorities.put(requester.location.pair(), Integer.valueOf(priority));
                    recalcNeighborPriority();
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
                if (getCurrentPriority() != getDemandedPriority()) this.chunkMap.queueHolderUpdate(this);
            }

            public final double getDistance(EntityPlayer player) {
                return getDistance(player.locX(), player.locZ());
            }
            public final double getDistance(double blockX, double blockZ) {
                int cx = MCUtil.fastFloor(blockX) >> 4;
                int cz = MCUtil.fastFloor(blockZ) >> 4;
                final double x = location.x - cx;
                final double z = location.z - cz;
                return (x * x) + (z * z);
            }

            public final double getDistanceFrom(BlockPosition pos) {
                return getDistance(pos.getX(), pos.getZ());
            }

            @Override
            public String toString() {
                return "PlayerChunk{" +
                    "location=" + location +
                    ", ticketLevel=" + ticketLevel + "/" + getChunkStatus(this.ticketLevel) +
                    ", chunkHolderStatus=" + getChunkHolderStatus() +
                    ", neighborPriority=" + getNeighborsPriority() +
                    ", priority=(" + ticketLevel + " - " + priorityBoost +" vs N " + neighborPriority + ") = " + getDemandedPriority() + " A " + getCurrentPriority() +
                    '}';
            }
            // Paper end

        """);
        source.replace("PlayerChunk/<init>(ChunkCoordIntPair, int, LightEngine, PlayerChunk.c, PlayerChunk.d)/type_cast", """
                this.chunkSave = CompletableFuture.completedFuture(null); // CraftBukkit - decompile error
        """);
        source.insert("tail PlayerChunk/<init>(ChunkCoordIntPair, int, LightEngine, PlayerChunk.c, PlayerChunk.d)", """
                this.chunkMap = (PlayerChunkMap)playerchunk_d; // Paper
                this.updateRanges(); // Paper - optimise isOutsideOfRange
        """);
        source.insert("after PlayerChunk/<init>(ChunkCoordIntPair, int, LightEngine, PlayerChunk.c, PlayerChunk.d)", """

            // Paper start
            @Nullable
            public final Chunk getEntityTickingChunk() {
                CompletableFuture<Either<Chunk, PlayerChunk.Failure>> completablefuture = this.entityTickingFuture;
                Either<Chunk, PlayerChunk.Failure> either = completablefuture.getNow(null);

                return either == null ? null : either.left().orElse(null);
            }

            @Nullable
            public final Chunk getTickingChunk() {
                CompletableFuture<Either<Chunk, PlayerChunk.Failure>> completablefuture = this.tickingFuture;
                Either<Chunk, PlayerChunk.Failure> either = completablefuture.getNow(null);

                return either == null ? null : either.left().orElse(null);
            }

            @Nullable
            public final Chunk getFullReadyChunk() {
                CompletableFuture<Either<Chunk, PlayerChunk.Failure>> completablefuture = this.fullChunkFuture;
                Either<Chunk, PlayerChunk.Failure> either = completablefuture.getNow(null);

                return either == null ? null : either.left().orElse(null);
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

            // CraftBukkit start
            public final Chunk getFullChunk() { // Paper - final for inline
                if (!getChunkState(this.oldTicketLevel).isAtLeast(PlayerChunk.State.BORDER)) return null; // note: using oldTicketLevel for isLoaded checks
                return this.getFullChunkUnchecked();
            }

            public Chunk getFullChunkUnchecked() {
                CompletableFuture<Either<IChunkAccess, PlayerChunk.Failure>> statusFuture = this.getStatusFutureUnchecked(ChunkStatus.FULL);
                Either<IChunkAccess, PlayerChunk.Failure> either = (Either<IChunkAccess, PlayerChunk.Failure>) statusFuture.getNow(null);
                return (either == null) ? null : (Chunk) either.left().orElse(null);
            }
            // CraftBukkit end
            // Paper start - "real" get full chunk immediately
            public final Chunk getFullChunkIfCached() {
                // Note: Copied from above without ticket level check
                CompletableFuture<Either<IChunkAccess, PlayerChunk.Failure>> statusFuture = this.getStatusFutureUnchecked(ChunkStatus.FULL);
                Either<IChunkAccess, PlayerChunk.Failure> either = (Either<IChunkAccess, PlayerChunk.Failure>) statusFuture.getNow(null);
                return either == null ? null : (Chunk) either.left().orElse(null);
            }

            public IChunkAccess getAvailableChunkNow() {
                // TODO can we just getStatusFuture(EMPTY)?
                for (ChunkStatus curr = ChunkStatus.FULL, next = curr.getPreviousStatus(); curr != next; curr = next, next = next.getPreviousStatus()) {
                    CompletableFuture<Either<IChunkAccess, PlayerChunk.Failure>> future = this.getStatusFutureUnchecked(curr);
                    Either<IChunkAccess, PlayerChunk.Failure> either = future.getNow(null);
                    if (either == null || !either.left().isPresent()) {
                        continue;
                    }
                    return either.left().get();
                }
                return null;
            }

            public ChunkStatus getChunkHolderStatus() {
                for (ChunkStatus curr = ChunkStatus.FULL, next = curr.getPreviousStatus(); curr != next; curr = next, next = next.getPreviousStatus()) {
                    CompletableFuture<Either<IChunkAccess, PlayerChunk.Failure>> future = this.getStatusFutureUnchecked(curr);
                    Either<IChunkAccess, PlayerChunk.Failure> either = future.getNow(null);
                    if (either == null || !either.left().isPresent()) {
                        continue;
                    }
                    return curr;
                }
                return null;
            }
            public static ChunkStatus getNextStatus(ChunkStatus status) {
                if (status == ChunkStatus.FULL) {
                    return status;
                }
                return CHUNK_STATUSES.get(status.getStatusIndex() + 1);
            }
            public CompletableFuture<Either<IChunkAccess, PlayerChunk.Failure>> getStatusFutureUncheckedMain(ChunkStatus chunkstatus) {
                return ensureMain(getStatusFutureUnchecked(chunkstatus));
            }
            public <T> CompletableFuture<T> ensureMain(CompletableFuture<T> future) {
                return future.thenApplyAsync(r -> r, chunkMap.mainInvokingExecutor);
            }
            // Paper end
        """);
        source.replace("before PlayerChunk/a()", "head PlayerChunk/a()", """
            public final CompletableFuture<Either<Chunk, PlayerChunk.Failure>> getTickingFuture() { return this.a(); } // Paper - OBFHELPER
            public final CompletableFuture<Either<Chunk, PlayerChunk.Failure>> a() { // Paper - final for inline
        """);
        source.replace("before PlayerChunk/b()", "head PlayerChunk/b()", """
            public final CompletableFuture<Either<Chunk, PlayerChunk.Failure>> getEntityTickingFuture() { return this.b(); } // Paper - OBFHELPER
            public final CompletableFuture<Either<Chunk, PlayerChunk.Failure>> b() { // Paper - final for inline
        """);
        source.replace("before PlayerChunk/c()", "head PlayerChunk/c()", """
            public final CompletableFuture<Either<Chunk, PlayerChunk.Failure>> getFullChunkFuture() { return this.c(); } // Paper - OBFHELPER
            public final CompletableFuture<Either<Chunk, PlayerChunk.Failure>> c() { // Paper - final for inline
        """);
        source.replace("head PlayerChunk/getChunk()", "head PlayerChunk/getChunk()/block", """
            public final Chunk getChunk() { // Paper - final for inline
        """);
        source.replace("after PlayerChunk/getChunk()/call a", "after PlayerChunk/getChunk()/either", """
                Either<Chunk, PlayerChunk.Failure> either = (Either) completablefuture.getNow(null); // CraftBukkit - decompile error
        """);
        source.replace("before PlayerChunk/getChunk()/return", "tail PlayerChunk/getChunk()", """
                return either == null ? null : (Chunk) either.left().orElse(null); // CraftBukkit - decompile error
        """);
        source.replace("before PlayerChunk/getChunkSave()", "head PlayerChunk/getChunkSave()", """
            public final CompletableFuture<IChunkAccess> getChunkSave() { // Paper - final for inline
        """);
        source.replace("head PlayerChunk/a(BlockPosition)", "after PlayerChunk/a(BlockPosition)/chunk", """
                if (!blockposition.isValidLocation()) return; // Paper - SPIGOT-6086 for all invalid locations; avoid acquiring locks
                Chunk chunk = this.getSendingChunk(); // Paper - no-tick view distance
        """);
        source.insert("before PlayerChunk/a(BlockPosition)/equal_to", """
                    if (b0 < 0 || b0 >= this.dirtyBlocks.length) return; // CraftBukkit - SPIGOT-6086, SPIGOT-6296
        """);
        source.replace("head PlayerChunk/a(EnumSkyBlock, int)", "after PlayerChunk/a(EnumSkyBlock, int)/chunk", """
                Chunk chunk = this.getSendingChunk(); // Paper - no-tick view distance
        """);
        source.insert("after PlayerChunk/a(Chunk)/call getY", """
                                if (chunksection == null) chunksection = new ChunkSection(sectionposition.getY(), chunk, world, true); // Paper - make a new chunk section if none was found
        """);
        source.insert("before PlayerChunk/a(Packet<?>, boolean)", """
            public void sendPacketToTrackedPlayers(Packet<?> packet, boolean flag) { a(packet, flag); } // Paper - OBFHELPER
        """);
        source.replace("head PlayerChunk/a(Packet<?>, boolean)", "tail PlayerChunk/a(Packet<?>, boolean)", """
                // Paper start - per player view distance
                // there can be potential desync with player's last mapped section and the view distance map, so use the
                // view distance map here.
                com.destroystokyo.paper.util.misc.PlayerAreaMap viewDistanceMap = this.chunkMap.playerViewDistanceBroadcastMap;
                com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<EntityPlayer> players = viewDistanceMap.getObjectsInRange(this.location);
                if (players == null) {
                    return;
                }

                if (flag) { // flag -> border only
                    Object[] backingSet = players.getBackingSet();
                    for (int i = 0, len = backingSet.length; i < len; ++i) {
                        Object temp = backingSet[i];
                        if (!(temp instanceof EntityPlayer)) {
                            continue;
                        }
                        EntityPlayer player = (EntityPlayer)temp;

                        int viewDistance = viewDistanceMap.getLastViewDistance(player);
                        long lastPosition = viewDistanceMap.getLastCoordinate(player);

                        int distX = Math.abs(MCUtil.getCoordinateX(lastPosition) - this.location.x);
                        int distZ = Math.abs(MCUtil.getCoordinateZ(lastPosition) - this.location.z);

                        if (Math.max(distX, distZ) == viewDistance) {
                            player.playerConnection.sendPacket(packet);
                        }
                    }
                } else {
                    Object[] backingSet = players.getBackingSet();
                    for (int i = 0, len = backingSet.length; i < len; ++i) {
                        Object temp = backingSet[i];
                        if (!(temp instanceof EntityPlayer)) {
                            continue;
                        }
                        EntityPlayer player = (EntityPlayer)temp;
                        player.playerConnection.sendPacket(packet);
                    }
                }

                return;
                // Paper end - per player view distance
        """);
        source.replace("PlayerChunk/a(ChunkStatus, PlayerChunkMap)/either", """
                    Either<IChunkAccess, PlayerChunk.Failure> either = (Either) completablefuture.getNow(null); // CraftBukkit - decompile error
        """);
        source.replace("before PlayerChunk/i()", "head PlayerChunk/i()", """
            public final ChunkCoordIntPair i() { // Paper - final for inline
        """);
        source.replace("before PlayerChunk/getTicketLevel()", "head PlayerChunk/getTicketLevel()", """
            public final int getTicketLevel() { // Paper - final for inline
        """);
        source.insert("before PlayerChunk/d(int)", """
            private void setPriority(int i) { d(i); } // Paper - OBFHELPER
        """);
        source.replace("after PlayerChunk/a(PlayerChunkMap)/flag", "after PlayerChunk/a(PlayerChunkMap)/flag1", """
                boolean flag1 = this.ticketLevel <= PlayerChunkMap.GOLDEN_TICKET; // Paper - diff on change: (flag1 = new ticket level is in loadable range)
        """);
        source.insert("after PlayerChunk/a(PlayerChunkMap)/playerchunk_state1", """
                // CraftBukkit start
                // ChunkUnloadEvent: Called before the chunk is unloaded: isChunkLoaded is still true and chunk can still be modified by plugins.
                if (playerchunk_state.isAtLeast(PlayerChunk.State.BORDER) && !playerchunk_state1.isAtLeast(PlayerChunk.State.BORDER)) {
                    this.getStatusFutureUncheckedMain(ChunkStatus.FULL).thenAccept((either) -> { // Paper - ensure main
                        Chunk chunk = (Chunk)either.left().orElse(null);
                        if (chunk != null) {
                            playerchunkmap.callbackExecutor.execute(() -> {
                                // Minecraft will apply the chunks tick lists to the world once the chunk got loaded, and then store the tick
                                // lists again inside the chunk once the chunk becomes inaccessible and set the chunk's needsSaving flag.
                                // These actions may however happen deferred, so we manually set the needsSaving flag already here.
                                chunk.setNeedsSaving(true);
                                chunk.unloadCallback();
                            });
                        }
                    }).exceptionally((throwable) -> {
                        // ensure exceptions are printed, by default this is not the case
                        MinecraftServer.LOGGER.fatal("Failed to schedule unload callback for chunk " + PlayerChunk.this.location, throwable);
                        return null;
                    });

                    // Run callback right away if the future was already done
                    playerchunkmap.callbackExecutor.run();
                }
                // CraftBukkit end
        """);
        source.insert("after PlayerChunk/a(PlayerChunkMap)/either", """

                    // Paper start
                    if (!flag1) {
                        playerchunkmap.world.asyncChunkTaskManager.cancelChunkLoad(this.location.x, this.location.z);
                    }
                    // Paper end
        """);
        source.insert("before PlayerChunk/a(PlayerChunkMap)/or_assignment", """
                boolean prevHasBeenLoaded = this.hasBeenLoaded; // Paper
        """);
        source.insert("after PlayerChunk/a(PlayerChunkMap)/or_assignment", """
                // Paper start - incremental autosave
                if (this.hasBeenLoaded & !prevHasBeenLoaded) {
                    long timeSinceAutoSave = this.inactiveTimeStart - this.lastAutoSaveTime;
                    if (timeSinceAutoSave < 0) {
                        // safest bet is to assume autosave is needed here
                        timeSinceAutoSave = this.chunkMap.world.paperConfig.autoSavePeriod;
                    }
                    this.lastAutoSaveTime = this.chunkMap.world.getTime() - timeSinceAutoSave;
                    this.chunkMap.autoSaveQueue.add(this);
                }
                // Paper end
        """);
        source.replace("head PlayerChunk/a(PlayerChunkMap)/block [6/13]", "after PlayerChunk/a(PlayerChunkMap)/call b [1/2]", """
                    // Paper start - cache ticking ready status
                    int expectCreateCount = ++this.fullChunkCreateCount;
                    this.fullChunkFuture = playerchunkmap.b(this); ensureMain(this.fullChunkFuture).thenAccept((either) -> { // Paper - ensure main
                        if (either.left().isPresent() && PlayerChunk.this.fullChunkCreateCount == expectCreateCount) {
                            // note: Here is a very good place to add callbacks to logic waiting on this.
                            Chunk fullChunk = either.left().get();
                            PlayerChunk.this.isFullChunkReady = true;
                            fullChunk.playerChunk = PlayerChunk.this;
                            this.chunkMap.chunkDistanceManager.clearPriorityTickets(location);


                        }
                    });
                    // Paper end
        """);
        source.replace("PlayerChunk/a(PlayerChunkMap)/either1", """
                    ++this.fullChunkCreateCount; // Paper - cache ticking ready status
                    this.isFullChunkReady = false; // Paper - cache ticking ready status
                    this.a(((CompletableFuture<Either<Chunk, PlayerChunk.Failure>>) completablefuture).thenApply((either1) -> { // CraftBukkit - decompile error
        """);
        source.replace("head PlayerChunk/a(PlayerChunkMap)/block [9/13]", "after PlayerChunk/a(PlayerChunkMap)/call a [3/6]", """
                    // Paper start - cache ticking ready status
                    this.tickingFuture = playerchunkmap.a(this); ensureMain(this.tickingFuture).thenAccept((either) -> { // Paper - ensure main
                        if (either.left().isPresent()) {
                            // note: Here is a very good place to add callbacks to logic waiting on this.
                            Chunk tickingChunk = either.left().get();
                            PlayerChunk.this.isTickingReady = true;


                            // Paper start - rewrite ticklistserver
                            PlayerChunk.this.chunkMap.world.onChunkSetTicking(PlayerChunk.this.location.x, PlayerChunk.this.location.z);
                            // Paper end - rewrite ticklistserver

                        }
                    });
                    // Paper end
        """);
        source.replace("head PlayerChunk/a(PlayerChunkMap)/block [10/13]", "before PlayerChunk/a(PlayerChunkMap)/assignment [6/9]", """
                    this.tickingFuture.complete(PlayerChunk.UNLOADED_CHUNK); this.isTickingReady = false; // Paper - cache chunk ticking stage
        """);
        source.replace("PlayerChunk/a(PlayerChunkMap)/call b [2/2]", """
                    // Paper start - cache ticking ready status
                    this.entityTickingFuture = playerchunkmap.b(this.location); ensureMain(this.entityTickingFuture).thenAccept((either) -> { // Paper ensureMain
                        if (either.left().isPresent()) {
                            // note: Here is a very good place to add callbacks to logic waiting on this.
                            Chunk entityTickingChunk = either.left().get();
                            PlayerChunk.this.isEntityTickingReady = true;




                        }
                    });
                    // Paper end
        """);
        source.replace("head PlayerChunk/a(PlayerChunkMap)/block [13/13]", "before PlayerChunk/a(PlayerChunkMap)/assignment [8/9]", """
                    this.entityTickingFuture.complete(PlayerChunk.UNLOADED_CHUNK); this.isEntityTickingReady = false; // Paper - cache chunk ticking stage
        """);
        source.replace("PlayerChunk/a(PlayerChunkMap)/access u", """
                // Paper start - raise IO/load priority if priority changes, use our preferred priority
                priorityBoost = chunkMap.chunkDistanceManager.getChunkPriority(location);
                int priority = getDemandedPriority();
                if (getCurrentPriority() > priority) {
                    int ioPriority = com.destroystokyo.paper.io.PrioritizedTaskQueue.NORMAL_PRIORITY;
                    if (priority <= 10) {
                        ioPriority = com.destroystokyo.paper.io.PrioritizedTaskQueue.HIGHEST_PRIORITY;
                    } else if (priority <= 20) {
                        ioPriority = com.destroystokyo.paper.io.PrioritizedTaskQueue.HIGH_PRIORITY;
                    }
                    chunkMap.world.asyncChunkTaskManager.raisePriority(location.x, location.z, ioPriority);
                    chunkMap.world.getChunkProvider().getLightEngine().queue.changePriority(location.pair(), getCurrentPriority(), priority);
                }
                if (getCurrentPriority() != priority) {
                    this.u.a(this.location, this::getCurrentPriority, priority, this::setPriority); // use preferred priority
                    int neighborsPriority = getNeighborsPriority();
                    this.neighbors.forEach((neighbor, neighborDesired) -> neighbor.setNeighborPriority(this, neighborsPriority));
                }
                // Paper end
        """);
        source.insert("tail PlayerChunk/a(PlayerChunkMap)", """
                // CraftBukkit start
                // ChunkLoadEvent: Called after the chunk is loaded: isChunkLoaded returns true and chunk is ready to be modified by plugins.
                if (!playerchunk_state.isAtLeast(PlayerChunk.State.BORDER) && playerchunk_state1.isAtLeast(PlayerChunk.State.BORDER)) {
                    this.getStatusFutureUncheckedMain(ChunkStatus.FULL).thenAccept((either) -> { // Paper - ensure main
                        Chunk chunk = (Chunk)either.left().orElse(null);
                        if (chunk != null) {
                            playerchunkmap.callbackExecutor.execute(() -> {
                                chunk.loadCallback();
                            });
                        }
                    }).exceptionally((throwable) -> {
                        // ensure exceptions are printed, by default this is not the case
                        MinecraftServer.LOGGER.fatal("Failed to schedule load callback for chunk " + PlayerChunk.this.location, throwable);
                        return null;
                    });

                    // Run callback right away if the future was already done
                    playerchunkmap.callbackExecutor.run();
                }
                // CraftBukkit end
        """);
        source.insert("head PlayerChunk/m()", """
                boolean prev = this.hasBeenLoaded; // Paper
        """);
        source.insert("tail PlayerChunk/m()", """
                // Paper start - incremental autosave
                if (prev != this.hasBeenLoaded) {
                    if (this.hasBeenLoaded) {
                        long timeSinceAutoSave = this.inactiveTimeStart - this.lastAutoSaveTime;
                        if (timeSinceAutoSave < 0) {
                            // safest bet is to assume autosave is needed here
                            timeSinceAutoSave = this.chunkMap.world.paperConfig.autoSavePeriod;
                        }
                        this.lastAutoSaveTime = this.chunkMap.world.getTime() - timeSinceAutoSave;
                        this.chunkMap.autoSaveQueue.add(this);
                    } else {
                        this.inactiveTimeStart = this.chunkMap.world.getTime();
                        this.chunkMap.autoSaveQueue.remove(this);
                    }
                }
                // Paper end
        """);
        source.insert("after PlayerChunk/m()", """

            // Paper start - incremental autosave
            public boolean setHasBeenLoaded() {
                this.hasBeenLoaded = getChunkState(this.ticketLevel).isAtLeast(PlayerChunk.State.BORDER);
                return this.hasBeenLoaded;
            }
            // Paper end
        """);
        source.insert("tail PlayerChunk/c/a(ChunkCoordIntPair, IntSupplier, int, IntConsumer)", """
                default void changePriority(ChunkCoordIntPair chunkcoordintpair, IntSupplier intsupplier, int i, IntConsumer intconsumer) { a(chunkcoordintpair, intsupplier, i, intconsumer); } // Paper - OBFHELPER
        """);
    }
}
