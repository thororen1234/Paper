package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DistanceManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before DistanceManager", """
        import it.unimi.dsi.fastutil.longs.Long2IntLinkedOpenHashMap; // Paper
        """);
        source.replace("after DistanceManager/tickets", "after DistanceManager/call newHashSet", """
            //private final DistanceManager.ChunkTicketTracker ticketTracker = new DistanceManager.ChunkTicketTracker(); // Paper - replace ticket level propagator
            public static final int MOB_SPAWN_RANGE = 8; // private final ChunkMapDistance.b f = new ChunkMapDistance.b(8); // Paper - no longer used
            //private final DistanceManager.PlayerTicketTracker playerTicketManager = new DistanceManager.PlayerTicketTracker(33); // Paper - no longer used
            // Paper start use a queue, but still keep unique requirement
            public final java.util.Queue<ChunkHolder> pendingChunkUpdates = new java.util.ArrayDeque<ChunkHolder>() {
                @Override
                public boolean add(ChunkHolder o) {
                    if (o.isUpdateQueued) return true;
                    o.isUpdateQueued = true;
                    return super.add(o);
                }
            };
            // Paper end
        """);
        source.insert("after DistanceManager/ticketTickCounter", """

            ChunkMap chunkMap; // Paper
        """);
        source.insert("before DistanceManager/purgeStaleTickets()", """
            // Paper start - replace ticket level propagator
            protected final Long2IntLinkedOpenHashMap ticketLevelUpdates = new Long2IntLinkedOpenHashMap() {
                @Override
                protected void rehash(int newN) {
                    // no downsizing allowed
                    if (newN < this.n) {
                        return;
                    }
                    super.rehash(newN);
                }
            };
            protected final io.papermc.paper.util.misc.Delayed8WayDistancePropagator2D ticketLevelPropagator = new io.papermc.paper.util.misc.Delayed8WayDistancePropagator2D(
                    (long coordinate, byte oldLevel, byte newLevel) -> {
                        DistanceManager.this.ticketLevelUpdates.putAndMoveToLast(coordinate, convertBetweenTicketLevels(newLevel));
                    }
            );
            // function for converting between ticket levels and propagator levels and vice versa
            // the problem is the ticket level propagator will propagate from a set source down to zero, whereas mojang expects
            // levels to propagate from a set value up to a maximum value. so we need to convert the levels we put into the propagator
            // and the levels we get out of the propagator

            // this maps so that GOLDEN_TICKET + 1 will be 0 in the propagator, GOLDEN_TICKET will be 1, and so on
            // we need GOLDEN_TICKET+1 as 0 because anything >= GOLDEN_TICKET+1 should be unloaded
            public static int convertBetweenTicketLevels(final int level) {
                return ChunkMap.MAX_CHUNK_DISTANCE - level + 1;
            }

            protected final int getPropagatedTicketLevel(final long coordinate) {
                return convertBetweenTicketLevels(this.ticketLevelPropagator.getLevel(coordinate));
            }

            protected final void updateTicketLevel(final long coordinate, final int ticketLevel) {
                if (ticketLevel > ChunkMap.MAX_CHUNK_DISTANCE) {
                    this.ticketLevelPropagator.removeSource(coordinate);
                } else {
                    this.ticketLevelPropagator.setSource(coordinate, convertBetweenTicketLevels(ticketLevel));
                }
            }
            // Paper end - replace ticket level propagator

        """);
        source.replace("DistanceManager/purgeStaleTickets()/call update", """
                        this.updateTicketLevel(entry.getLongKey(), getTicketLevelAt(entry.getValue())); // Paper - replace ticket level propagator
        """);
        source.insert("head DistanceManager/getTicketLevelAt(SortedArraySet<Ticket<?>>)", """
                org.spigotmc.AsyncCatcher.catchOp("ChunkMapDistance::getLowestTicketLevel"); // Paper
        """);
        source.insert("before DistanceManager/runAllUpdates(ChunkMap)", """
            protected long ticketLevelUpdateCount; // Paper - replace ticket level propagator
        """);
        source.replace("head DistanceManager/runAllUpdates(ChunkMap)", "after DistanceManager/runAllUpdates(ChunkMap)/flag", """
                //this.f.a(); // Paper - no longer used
                org.spigotmc.AsyncCatcher.catchOp("DistanceManagerTick"); // Paper
                //this.playerTicketManager.runAllUpdates(); // Paper - no longer used
                boolean flag = this.ticketLevelPropagator.propagateUpdates(); // Paper - replace ticket level propagator
        """);
        source.replace("before DistanceManager/runAllUpdates(ChunkMap)/if [2/6]", "after DistanceManager/runAllUpdates(ChunkMap)/postfix_decrement", """
                // Paper start - replace level propagator
                ticket_update_loop:
                while (!this.ticketLevelUpdates.isEmpty()) {
                    flag = true;
        """);
        source.replace("DistanceManager/runAllUpdates(ChunkMap)/call updateFutures", """
                    boolean oldPolling = this.pollingPendingChunkUpdates;
                    this.pollingPendingChunkUpdates = true;
                    try {
                        for (java.util.Iterator<Long2IntMap.Entry> iterator = this.ticketLevelUpdates.long2IntEntrySet().fastIterator(); iterator.hasNext();) {
                            Long2IntMap.Entry entry = iterator.next();
                            long key = entry.getLongKey();
                            int newLevel = entry.getIntValue();
                            ChunkHolder chunk = this.getChunk(key);
        """);
        source.replace("after DistanceManager/runAllUpdates(ChunkMap)/call updateFutures", "tail DistanceManager/runAllUpdates(ChunkMap)/block [5/14]", """

                            if (chunk == null && newLevel > ChunkMap.MAX_CHUNK_DISTANCE) {
                                // not loaded and it shouldn't be loaded!
                                continue;
                            }

                            int currentLevel = chunk == null ? ChunkMap.MAX_CHUNK_DISTANCE + 1 : chunk.getTicketLevel();

                            if (currentLevel == newLevel) {
                                // nothing to do
                                continue;
                            }

                            this.updateChunkScheduling(key, newLevel, chunk, currentLevel);
        """);
        source.replace("after DistanceManager/runAllUpdates(ChunkMap)/if [3/6]", "before DistanceManager/runAllUpdates(ChunkMap)/return [1/3]", """

        """);
        source.replace("before DistanceManager/runAllUpdates(ChunkMap)/return [1/3]", "after DistanceManager/runAllUpdates(ChunkMap)/longiterator", """
                        long recursiveCheck = ++this.ticketLevelUpdateCount;
                        while (!this.ticketLevelUpdates.isEmpty()) {
                            long key = this.ticketLevelUpdates.firstLongKey();
                            int newLevel = this.ticketLevelUpdates.removeFirstInt();
                            ChunkHolder chunk = this.getChunk(key);
        """);
        source.replace("before DistanceManager/runAllUpdates(ChunkMap)/while_loop", "after DistanceManager/runAllUpdates(ChunkMap)/j", """
                            if (chunk == null) {
                                if (newLevel <= ChunkMap.MAX_CHUNK_DISTANCE) {
                                    throw new IllegalStateException("Expected chunk holder to be created");
                                }
                                // not loaded and it shouldn't be loaded!
                                continue;
                            }
        """);
        source.replace("before DistanceManager/runAllUpdates(ChunkMap)/ticket", "after DistanceManager/runAllUpdates(ChunkMap)/call getUpdatingChunkIfPresent", """
                            int currentLevel = chunk.oldTicketLevel;
        """);
        source.replace("before DistanceManager/runAllUpdates(ChunkMap)/null_literal", "after DistanceManager/runAllUpdates(ChunkMap)/if [6/6]", """
                            if (currentLevel == newLevel) {
                                // nothing to do
                                continue;
                            }
        """);
        source.replace("before DistanceManager/runAllUpdates(ChunkMap)/completablefuture", "after DistanceManager/runAllUpdates(ChunkMap)/call thenAccept", """
                            chunk.updateFutures(playerchunkmap, this.mainThreadExecutor);
                            if (recursiveCheck != this.ticketLevelUpdateCount) {
                                // back to the start, we must create player chunks and update the ticket level fields before
                                // processing the actual level updates
                                continue ticket_update_loop;
        """);
        source.replace("DistanceManager/runAllUpdates(ChunkMap)/call clear", """
                        for (;;) {
                            if (recursiveCheck != this.ticketLevelUpdateCount) {
                                continue ticket_update_loop;
                            }
                            ChunkHolder pendingUpdate = this.pendingChunkUpdates.poll();
                            if (pendingUpdate == null) {
                                break;
                            }

                            pendingUpdate.updateFutures(playerchunkmap, this.mainThreadExecutor);
                        }
                    } finally {
                        this.pollingPendingChunkUpdates = oldPolling;
        """);
        source.insert("after DistanceManager/runAllUpdates(ChunkMap)/if [4/6]", """
                }
        """);
        source.replace("before DistanceManager/runAllUpdates(ChunkMap)/return [3/3]", "tail DistanceManager/runAllUpdates(ChunkMap)", """
                return flag;
                // Paper end - replace level propagator
        """);
        source.insert("after DistanceManager/runAllUpdates(ChunkMap)", """
            boolean pollingPendingChunkUpdates = false; // Paper - Chunk priority
        """);
        source.insert("head DistanceManager/addTicket(long, Ticket<?>)", """
                org.spigotmc.AsyncCatcher.catchOp("ChunkMapDistance::addTicket"); // Paper
        """);
        source.replace("after DistanceManager/addTicket(long, Ticket<?>)/less_than", "after DistanceManager/addTicket(long, Ticket<?>)/call update", """
                    this.updateTicketLevel(i, ticket.getTicketLevel()); // Paper - replace ticket level propagator
        """);
        source.insert("head DistanceManager/removeTicket(long, Ticket<?>)", """
                org.spigotmc.AsyncCatcher.catchOp("ChunkMapDistance::removeTicket"); // Paper
        """);
        source.insert("after DistanceManager/removeTicket(long, Ticket<?>)/arraysetsorted", """
                int oldLevel = getTicketLevelAt(arraysetsorted); // Paper
        """);
        source.insert("after DistanceManager/removeTicket(long, Ticket<?>)/assignment", """
                    // Paper start - delay chunk unloads for player tickets
                    long delayChunkUnloadsBy = chunkMap.level.paperConfig.delayChunkUnloadsBy;
                    if (ticket.getType() == TicketType.PLAYER && delayChunkUnloadsBy > 0) {
                        boolean hasPlayer = false;
                        for (Ticket<?> ticket1 : arraysetsorted) {
                            if (ticket1.getType() == TicketType.PLAYER) {
                                hasPlayer = true;
                                break;
                            }
                        }
                        ChunkHolder playerChunk = chunkMap.getUpdatingChunkIfPresent(i);
                        if (!hasPlayer && playerChunk != null && playerChunk.isFullChunkReady()) {
                            Ticket<Long> delayUnload = new Ticket<Long>(TicketType.DELAY_UNLOAD, 33, i);
                            delayUnload.delayUnloadBy = delayChunkUnloadsBy;
                            delayUnload.setCreatedTick(this.ticketTickCounter);
                            arraysetsorted.remove(delayUnload);
                            // refresh ticket
                            arraysetsorted.add(delayUnload);
                        }
                    }
                    // Paper end
        """);
        source.replace("before DistanceManager/removeTicket(long, Ticket<?>)/call update", "before DistanceManager/removeTicket(long, Ticket<?>)/return", """
                // Paper start - Chunk priority
                int newLevel = getTicketLevelAt(arraysetsorted);
                if (newLevel > oldLevel) {
                    this.updateTicketLevel(i, newLevel); // Paper // Paper - replace ticket level propagator
                }
                // Paper end
        """);
        source.insert("before DistanceManager/updateChunkForced(ChunkPos, boolean)", """
            // Paper start - Chunk priority
            public static final int PRIORITY_TICKET_LEVEL = ChunkMap.MAX_CHUNK_DISTANCE;
            public static final int URGENT_PRIORITY = 29;
            public boolean delayDistanceManagerTick = false;
            public boolean markUrgent(ChunkPos coords) {
                return addPriorityTicket(coords, TicketType.URGENT, URGENT_PRIORITY);
            }
            public boolean markHighPriority(ChunkPos coords, int priority) {
                priority = Math.min(URGENT_PRIORITY - 1, Math.max(1, priority));
                return addPriorityTicket(coords, TicketType.PRIORITY, priority);
            }

            public void markAreaHighPriority(ChunkPos center, int priority, int radius) {
                delayDistanceManagerTick = true;
                priority = Math.min(URGENT_PRIORITY - 1, Math.max(1, priority));
                int finalPriority = priority;
                net.minecraft.server.MCUtil.getSpiralOutChunks(center.getWorldPosition(), radius).forEach(coords -> {
                    addPriorityTicket(coords, TicketType.PRIORITY, finalPriority);
                });
                delayDistanceManagerTick = false;
                chunkMap.level.getChunkSource().runDistanceManagerUpdates();
            }

            public void clearAreaPriorityTickets(ChunkPos center, int radius) {
                delayDistanceManagerTick = true;
                net.minecraft.server.MCUtil.getSpiralOutChunks(center.getWorldPosition(), radius).forEach(coords -> {
                    this.removeTicket(coords.toLong(), new Ticket<ChunkPos>(TicketType.PRIORITY, PRIORITY_TICKET_LEVEL, coords));
                });
                delayDistanceManagerTick = false;
                chunkMap.level.getChunkSource().runDistanceManagerUpdates();
            }

            private boolean hasPlayerTicket(ChunkPos coords, int level) {
                SortedArraySet<Ticket<?>> tickets = this.tickets.get(coords.toLong());
                if (tickets == null || tickets.isEmpty()) {
                    return false;
                }
                for (Ticket<?> ticket : tickets) {
                    if (ticket.getType() == TicketType.PLAYER && ticket.getTicketLevel() == level) {
                        return true;
                    }
                }

                return false;
            }

            private boolean addPriorityTicket(ChunkPos coords, TicketType<ChunkPos> ticketType, int priority) {
                org.spigotmc.AsyncCatcher.catchOp("ChunkMapDistance::addPriorityTicket");
                long pair = coords.toLong();
                ChunkHolder chunk = chunkMap.getUpdatingChunkIfPresent(pair);
                boolean needsTicket = false; // Paper - replace old loader system

                if (needsTicket) {
                    Ticket<?> ticket = new Ticket<>(TicketType.PLAYER, 33, coords);
                    this.ticketsToRelease.add(pair);
                    addTicket(pair, ticket);
                }
                if ((chunk != null && chunk.isFullChunkReady())) {
                    if (needsTicket) {
                        chunkMap.level.getChunkSource().runDistanceManagerUpdates();
                    }
                    return needsTicket;
                }

                boolean success;
                if (!(success = updatePriorityTicket(coords, ticketType, priority))) {
                    Ticket<ChunkPos> ticket = new Ticket<ChunkPos>(ticketType, PRIORITY_TICKET_LEVEL, coords);
                    ticket.priority = priority;
                    success = this.addTicket(pair, ticket);
                } else {
                    if (chunk == null) {
                        chunk = chunkMap.getUpdatingChunkIfPresent(pair);
                    }
                    chunkMap.queueHolderUpdate(chunk);
                }

                //chunkMap.world.getWorld().spawnParticle(priority <= 15 ? org.bukkit.Particle.EXPLOSION_HUGE : org.bukkit.Particle.EXPLOSION_NORMAL, chunkMap.world.getWorld().getPlayers(), null, coords.x << 4, 70, coords.z << 4, 2, 0, 0, 0, 1, null, true);

                chunkMap.level.getChunkSource().runDistanceManagerUpdates();

                return success;
            }

            private boolean updatePriorityTicket(ChunkPos coords, TicketType<ChunkPos> type, int priority) {
                SortedArraySet<Ticket<?>> tickets = this.tickets.get(coords.toLong());
                if (tickets == null) {
                    return false;
                }
                for (Ticket<?> ticket : tickets) {
                    if (ticket.getType() == type) {
                        // We only support increasing, not decreasing, too complicated
                        ticket.setCreatedTick(this.ticketTickCounter);
                        ticket.priority = Math.max(ticket.priority, priority);
                        return true;
                    }
                }

                return false;
            }

            public int getChunkPriority(ChunkPos coords) {
                org.spigotmc.AsyncCatcher.catchOp("ChunkMapDistance::getChunkPriority");
                SortedArraySet<Ticket<?>> tickets = this.tickets.get(coords.toLong());
                if (tickets == null) {
                    return 0;
                }
                for (Ticket<?> ticket : tickets) {
                    if (ticket.getType() == TicketType.URGENT) {
                        return URGENT_PRIORITY;
                    }
                }
                for (Ticket<?> ticket : tickets) {
                    if (ticket.getType() == TicketType.PRIORITY && ticket.priority > 0) {
                        return ticket.priority;
                    }
                }
                return 0;
            }

            public void clearPriorityTickets(ChunkPos coords) {
                org.spigotmc.AsyncCatcher.catchOp("ChunkMapDistance::clearPriority");
                this.removeTicket(coords.toLong(), new Ticket<ChunkPos>(TicketType.PRIORITY, PRIORITY_TICKET_LEVEL, coords));
            }

            public void clearUrgent(ChunkPos coords) {
                org.spigotmc.AsyncCatcher.catchOp("ChunkMapDistance::clearUrgent");
                this.removeTicket(coords.toLong(), new Ticket<ChunkPos>(TicketType.URGENT, PRIORITY_TICKET_LEVEL, coords));
            }
            // Paper end

        """);
        source.replace("after DistanceManager/addPlayer(SectionPos, ServerPlayer)/call add", "tail DistanceManager/addPlayer(SectionPos, ServerPlayer)", """
                //this.f.update(i, 0, true); // Paper - no longer used
                //this.playerTicketManager.update(i, 0, true); // Paper - no longer used
        """);
        source.replace("before DistanceManager/removePlayer(SectionPos, ServerPlayer)/use player", "after DistanceManager/removePlayer(SectionPos, ServerPlayer)/call isEmpty", """
                if (objectset != null) objectset.remove(player); // Paper - some state corruption happens here, don't crash, clean up gracefully.
                if (objectset == null || objectset.isEmpty()) { // Paper
        """);
        source.replace("before DistanceManager/removePlayer(SectionPos, ServerPlayer)/access naturalSpawnChunkCounter", "after DistanceManager/removePlayer(SectionPos, ServerPlayer)/access playerTicketManager", """
                    //this.f.update(i, Integer.MAX_VALUE, false); // Paper - no longer used
                    //this.playerTicketManager.update(i, Integer.MAX_VALUE, false); // Paper - no longer used
        """);
        source.replace("before DistanceManager/updatePlayerTickets(int)", "tail DistanceManager/updatePlayerTickets(int)", """
            protected void setNoTickViewDistance(int i) { // Paper - force abi breakage on usage change
                throw new UnsupportedOperationException("use world api"); // Paper - no longer relevant
        """);
        source.replace("head DistanceManager/getNaturalSpawnChunkCount()", "tail DistanceManager/getNaturalSpawnChunkCount()", """
                // Paper start - use distance map to implement
                // note: this is the spawn chunk count
                return this.chunkMap.playerChunkTickRangeMap.size();
                // Paper end - use distance map to implement
        """);
        source.replace("head DistanceManager/hasPlayersNearby(long)", "tail DistanceManager/hasPlayersNearby(long)", """
                // Paper start - use distance map to implement
                // note: this is the is spawn chunk method
                return this.chunkMap.playerChunkTickRangeMap.getObjectsInRange(i) != null;
                // Paper end - use distance map to implement
        """);
        source.replace("DistanceManager/removeAllTicketsFor(TicketType<T>, int, T)/call update", """
                        this.updateTicketLevel(entry.getLongKey(), getTicketLevelAt(tickets)); // Paper - replace ticket level propagator
        """);
        source.replace("DistanceManager/ChunkTicketTracker/setLevel(long, int)/call add", """
                            DistanceManager.this.pendingChunkUpdates.add(playerchunk);
        """);
        source.insert("before DistanceManager/FixedPlayerDistanceChunkTracker", """
            /* Paper - replace old loader system
        """);
        source.insert("after DistanceManager/PlayerTicketTracker/updateViewDistance(int)/call iterator", """
                    // Paper start - set the view distance before scheduling chunk loads/unloads
                    int lastViewDistance = this.viewDistance;
                    this.viewDistance = watchDistance;
                    // Paper end
        """);
        source.replace("DistanceManager/PlayerTicketTracker/updateViewDistance(int)/minus", """
                        this.onLevelChange(j, b0, b0 <= lastViewDistance - 2, this.haveTicketFor(b0)); // Paper
        """);
        source.replace("before DistanceManager/PlayerTicketTracker/updateViewDistance(int)/assignment", "tail DistanceManager/PlayerTicketTracker/updateViewDistance(int)", """
                    // this.viewDistance = watchDistance; // Paper - view distance is now set further up
        """);
        source.replace("DistanceManager/PlayerTicketTracker/onLevelChange(long, int, boolean, boolean)/ticket", """
                        ChunkPos coords = new ChunkPos(pos); // Paper - reuse variable
                        Ticket<?> ticket = new Ticket<>(TicketType.PLAYER, 33, coords); // Paper - no-tick view distance
        """);
        source.insert("before DistanceManager/PlayerTicketTracker/onLevelChange(long, int, boolean, boolean)/call message", """
                            scheduleChunkLoad(pos, net.minecraft.server.MinecraftServer.currentTick, distance, (priority) -> { // Paper - smarter ticket delay based on frustum and distance
                            // Paper start - recheck its still valid if not cancel
                            if (!isChunkInRange(pos)) {
                                DistanceManager.this.ticketThrottlerReleaser.tell(ChunkTaskPriorityQueueSorter.release(() -> {
                                    DistanceManager.this.mainThreadExecutor.execute(() -> {
                                        DistanceManager.this.removeTicket(pos, ticket);
                                        DistanceManager.this.clearPriorityTickets(coords);
                                    });
                                }, pos, false));
                                return;
                            }
                            // abort early if we got a ticket already
                            if (hasPlayerTicket(coords, 33)) return;
                            // skip player ticket throttle for near chunks
                            if (priority <= 3) {
                                DistanceManager.this.addTicket(pos, ticket);
                                DistanceManager.this.ticketsToRelease.add(pos);
                                return;
                            }
                            // Paper end
        """);
        source.replace("DistanceManager/PlayerTicketTracker/onLevelChange(long, int, boolean, boolean)/call getLevel", """
                                    if (isChunkInRange(pos)) { if (!hasPlayerTicket(coords, 33)) { // Paper - high priority might of already added it
        """);
        source.replace("after DistanceManager/PlayerTicketTracker/onLevelChange(long, int, boolean, boolean)/call add", "head DistanceManager/PlayerTicketTracker/onLevelChange(long, int, boolean, boolean)/block [7/12]", """
                                    }} else { // Paper
        """);
        source.replace("DistanceManager/PlayerTicketTracker/onLevelChange(long, int, boolean, boolean)/return", """
                                return Math.min(ChunkMap.MAX_CHUNK_DISTANCE, priority); // Paper - Chunk priority
        """);
        source.insert("after DistanceManager/PlayerTicketTracker/onLevelChange(long, int, boolean, boolean)/call message", """
                            }); // Paper
        """);
        source.insert("after DistanceManager/PlayerTicketTracker/onLevelChange(long, int, boolean, boolean)/call removeTicket", """
                                    DistanceManager.this.clearPriorityTickets(coords); // Paper - Chunk priority
        """);
        source.insert("tail DistanceManager/PlayerTicketTracker", """

                // Paper start - smart scheduling of player tickets
                private boolean isChunkInRange(long i) {
                    return this.haveTicketFor(this.getLevel(i));
                }
                public void scheduleChunkLoad(long i, long startTick, int initialDistance, java.util.function.Consumer<Integer> task) {
                    long elapsed = net.minecraft.server.MinecraftServer.currentTick - startTick;
                    ChunkPos chunkPos = new ChunkPos(i);
                    ChunkHolder updatingChunk = chunkMap.getUpdatingChunkIfPresent(i);
                    if ((updatingChunk != null && updatingChunk.isFullChunkReady()) || !isChunkInRange(i) || getChunkPriority(chunkPos) > 0) { // Copied from above
                        // no longer needed
                        task.accept(1);
                        return;
                    }

                    int desireDelay = 0;
                    double minDist = Double.MAX_VALUE;
                    com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<ServerPlayer> players = chunkMap.playerViewDistanceNoTickMap.getObjectsInRange(i);
                    if (elapsed == 0 && initialDistance <= 4) {
                        // Aim for no delay on initial 6 chunk radius tickets save on performance of the below code to only > 6
                        minDist = initialDistance;
                    } else if (players != null) {
                        Object[] backingSet = players.getBackingSet();

                        net.minecraft.core.BlockPos blockPos = chunkPos.getWorldPosition();

                        boolean isFront = false;
                        net.minecraft.core.BlockPos.MutableBlockPos pos = new net.minecraft.core.BlockPos.MutableBlockPos();
                        for (int index = 0, len = backingSet.length; index < len; ++index) {
                            if (!(backingSet[index] instanceof ServerPlayer)) {
                                continue;
                            }
                            ServerPlayer player = (ServerPlayer) backingSet[index];

                            ChunkPos pointInFront = player.getChunkInFront(5);
                            pos.set(pointInFront.x << 4, 0, pointInFront.z << 4);
                            double frontDist = net.minecraft.server.MCUtil.distanceSq(pos, blockPos);

                            pos.set(player.getX(), 0, player.getZ());
                            double center = net.minecraft.server.MCUtil.distanceSq(pos, blockPos);

                            double dist = Math.min(frontDist, center);
                            if (!isFront) {
                                ChunkPos pointInBack = player.getChunkInFront(-7);
                                pos.set(pointInBack.x << 4, 0, pointInBack.z << 4);
                                double backDist = net.minecraft.server.MCUtil.distanceSq(pos, blockPos);
                                if (frontDist < backDist) {
                                    isFront = true;
                                }
                            }
                            if (dist < minDist) {
                                minDist = dist;
                            }
                        }
                        if (minDist == Double.MAX_VALUE) {
                            minDist = 15;
                        } else {
                            minDist = Math.sqrt(minDist) / 16;
                        }
                        if (minDist > 4) {
                            int desiredTimeDelayMax = isFront ?
                                (minDist < 10 ? 7 : 15) : // Front
                                (minDist < 10 ? 15 : 45); // Back
                            desireDelay += (desiredTimeDelayMax * 20) * (minDist / 32);
                        }
                    } else {
                        minDist = initialDistance;
                        desireDelay = 1;
                    }
                    long delay = desireDelay - elapsed;
                    if (delay <= 0 && minDist > 4 && minDist < Double.MAX_VALUE) {
                        boolean hasAnyNeighbor = false;
                        for (int x = -1; x <= 1; x++) {
                            for (int z = -1; z <= 1; z++) {
                                if (x == 0 && z == 0) continue;
                                long pair = ChunkPos.asLong(chunkPos.x + x, chunkPos.z + z);
                                ChunkHolder neighbor = chunkMap.getUpdatingChunkIfPresent(pair);
                                ChunkStatus current = neighbor != null ? neighbor.getChunkHolderStatus() : null;
                                if (current != null && current.isOrAfter(ChunkStatus.LIGHT)) {
                                    hasAnyNeighbor = true;
                                }
                            }
                        }
                        if (!hasAnyNeighbor) {
                            delay += 20;
                        }
                    }
                    if (delay <= 0) {
                        task.accept((int) minDist);
                    } else {
                        int taskDelay = (int) Math.min(delay, minDist >= 10 ? 40 : (minDist < 6 ? 5 : 20));
                        net.minecraft.server.MCUtil.scheduleTask(taskDelay, () -> scheduleChunkLoad(i, startTick, initialDistance, task), "Player Ticket Delayer");
                    }
                }
                // Paper end
        """);
        source.insert("tail DistanceManager", """
             */ // Paper - replace old loader system
        """);
    }
}
