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
            //private final TickingTracker tickingTicketsTracker = new TickingTracker(); // Paper - no longer used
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
        source.insert("after DistanceManager/simulationDistance", """
            private final ChunkMap chunkMap; // Paper
        """);
        source.replace("before DistanceManager/<init>(Executor, Executor)", "head DistanceManager/<init>(Executor, Executor)", """
            protected DistanceManager(Executor workerExecutor, Executor mainThreadExecutor, ChunkMap chunkMap) {
        """);
        source.insert("tail DistanceManager/<init>(Executor, Executor)", """
                this.chunkMap = chunkMap; // Paper
        """);
        source.insert("after DistanceManager/<init>(Executor, Executor)", """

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
        source.insert("after DistanceManager/purgeStaleTickets()/objectiterator", """
                // Paper start - use optimised removeIf
                long[] currChunk = new long[1];
                long ticketCounter = DistanceManager.this.ticketTickCounter;
                java.util.function.Predicate<Ticket<?>> removeIf = (ticket) -> {
                    final boolean ret = ticket.timedOut(ticketCounter);
                    if (ret) {
                        //this.tickingTicketsTracker.removeTicket(currChunk[0], ticket); // Paper - no longer used
                    }
                    return ret;
                };
                // Paper end - use optimised removeIf
        """);
        source.replace("after DistanceManager/purgeStaleTickets()/entry", "after DistanceManager/purgeStaleTickets()/flag", """
                    // Paper start - use optimised removeIf
                    Iterator<Ticket<?>> iterator = null;
                    currChunk[0] = entry.getLongKey();
                    boolean flag = entry.getValue().removeIf(removeIf);
        """);
        source.replace("before DistanceManager/purgeStaleTickets()/block [3/6]", "before DistanceManager/purgeStaleTickets()/ticket", """
                    while (false && iterator.hasNext()) {
                        // Paper end - use optimised removeIf
        """);
        source.replace("after DistanceManager/purgeStaleTickets()/assignment", "after DistanceManager/purgeStaleTickets()/call removeTicket", """
                            //this.tickingTicketsTracker.removeTicket(entry.getLongKey(), ticket); // Paper - no longer used
        """);
        source.replace("DistanceManager/purgeStaleTickets()/call update", """
                        this.updateTicketLevel(entry.getLongKey(), getTicketLevelAt(entry.getValue())); // Paper - replace ticket level propagator
        """);
        source.insert("head DistanceManager/getTicketLevelAt(SortedArraySet<Ticket<?>>)", """
                org.spigotmc.AsyncCatcher.catchOp("ChunkMapDistance::getTicketLevelAt"); // Paper
        """);
        source.insert("before DistanceManager/runAllUpdates(ChunkMap)", """
            protected long ticketLevelUpdateCount; // Paper - replace ticket level propagator
        """);
        source.replace("head DistanceManager/runAllUpdates(ChunkMap)", "after DistanceManager/runAllUpdates(ChunkMap)/flag", """
                //this.f.a(); // Paper - no longer used
                //this.tickingTicketsTracker.runAllUpdates(); // Paper - no longer used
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
                            chunk.updateFutures(chunkStorage, this.mainThreadExecutor);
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

                            pendingUpdate.updateFutures(chunkStorage, this.mainThreadExecutor);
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
        source.replace("after DistanceManager/addRegionTicketAtDistance(TicketType<T>, ChunkPos, int, T)/added", "before DistanceManager/addRegionTicketAtDistance(TicketType<T>, ChunkPos, int, T)/return", """
                //this.tickingTicketsTracker.addTicket(j, ticket); // Paper - no longer used
        """);
        source.replace("after DistanceManager/removeRegionTicketAtDistance(TicketType<T>, ChunkPos, int, T)/removed", "before DistanceManager/removeRegionTicketAtDistance(TicketType<T>, ChunkPos, int, T)/return", """
                //this.tickingTicketsTracker.removeTicket(j, ticket); // Paper - no longer used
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

            private boolean addPriorityTicket(ChunkPos coords, TicketType<ChunkPos> ticketType, int priority) {
                org.spigotmc.AsyncCatcher.catchOp("ChunkMapDistance::addPriorityTicket");
                long pair = coords.toLong();
                ChunkHolder chunk = chunkMap.getUpdatingChunkIfPresent(pair);
                if ((chunk != null && chunk.isFullChunkReady())) {
                    return false;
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
        source.replace("after DistanceManager/updateChunkForced(ChunkPos, boolean)/call addTicket [1/2]", "tail DistanceManager/updateChunkForced(ChunkPos, boolean)/block [2/3]", """
                    //this.tickingTicketsTracker.addTicket(i, ticket); // Paper - no longer used
        """);
        source.replace("after DistanceManager/updateChunkForced(ChunkPos, boolean)/call removeTicket [1/2]", "tail DistanceManager/updateChunkForced(ChunkPos, boolean)/block [3/3]", """
                    //this.tickingTicketsTracker.removeTicket(i, ticket); // Paper - no longer used
        """);
        source.replace("after DistanceManager/addPlayer(SectionPos, ServerPlayer)/call add", "tail DistanceManager/addPlayer(SectionPos, ServerPlayer)", """
                //this.f.update(i, 0, true); // Paper - no longer used
                //this.playerTicketManager.update(i, 0, true); // Paper - no longer used
                //this.tickingTicketsTracker.addTicket(TicketType.PLAYER, chunkcoordintpair, this.getPlayerTicketLevel(), chunkcoordintpair); // Paper - no longer used
        """);
        source.replace("before DistanceManager/removePlayer(SectionPos, ServerPlayer)/use player", "after DistanceManager/removePlayer(SectionPos, ServerPlayer)/call isEmpty", """
                if (objectset != null) objectset.remove(player); // Paper - some state corruption happens here, don't crash, clean up gracefully.
                if (objectset == null || objectset.isEmpty()) { // Paper
        """);
        source.replace("before DistanceManager/removePlayer(SectionPos, ServerPlayer)/access naturalSpawnChunkCounter", "after DistanceManager/removePlayer(SectionPos, ServerPlayer)/call removeTicket", """
                    //this.f.update(i, Integer.MAX_VALUE, false); // Paper - no longer used
                    //this.playerTicketManager.update(i, Integer.MAX_VALUE, false); // Paper - no longer used
                    //this.tickingTicketsTracker.removeTicket(TicketType.PLAYER, chunkcoordintpair, this.getPlayerTicketLevel(), chunkcoordintpair); // Paper - no longer used
        """);
        source.replace("head DistanceManager/inEntityTickingRange(long)", "tail DistanceManager/inEntityTickingRange(long)", """
                // Paper start - replace player chunk loader system
                ChunkHolder holder = this.chunkMap.getVisibleChunkIfPresent(chunkPos);
                return holder != null && holder.isEntityTickingReady();
                // Paper end - replace player chunk loader system
        """);
        source.replace("head DistanceManager/inBlockTickingRange(long)", "tail DistanceManager/inBlockTickingRange(long)", """
                // Paper start - replace player chunk loader system
                ChunkHolder holder = this.chunkMap.getVisibleChunkIfPresent(chunkPos);
                return holder != null && holder.isTickingReady();
                // Paper end - replace player chunk loader system
        """);
        source.replace("head DistanceManager/updatePlayerTickets(int)", "tail DistanceManager/updatePlayerTickets(int)", """
                this.chunkMap.playerChunkManager.setTargetNoTickViewDistance(viewDistance); // Paper - route to player chunk manager
        """);
        source.replace("head DistanceManager/updateSimulationDistance(int)", "tail DistanceManager/updateSimulationDistance(int)", """
                this.chunkMap.playerChunkManager.setTargetTickViewDistance(simulationDistance); // Paper - route to player chunk manager
        """);
        source.insert("before DistanceManager/getNaturalSpawnChunkCount()", """
            // Paper start
            public int getSimulationDistance() {
                return this.chunkMap.playerChunkManager.getTargetTickViewDistance(); // Paper - route to player chunk manager
            }
            // Paper end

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
                return this.chunkMap.playerChunkTickRangeMap.getObjectsInRange(chunkPos) != null;
                // Paper end - use distance map to implement
        """);
        source.replace("DistanceManager/tickingTracker()", """
            // Paper - replace player chunk loader
        """);
        source.replace("head DistanceManager/removeTicketsOnClosing()", "after DistanceManager/removeTicketsOnClosing()/call of", """
                ImmutableSet<TicketType<?>> immutableset = ImmutableSet.of(TicketType.UNKNOWN, TicketType.POST_TELEPORT, TicketType.LIGHT, TicketType.FUTURE_AWAIT, TicketType.ASYNC_LOAD, TicketType.REQUIRED_LOAD, TicketType.CHUNK_RELIGHT, ca.spottedleaf.starlight.common.light.StarLightInterface.CHUNK_WORK_TICKET); // Paper - add additional tickets to preserve
        """);
        source.replace("after DistanceManager/removeTicketsOnClosing()/assignment", "after DistanceManager/removeTicketsOnClosing()/call removeTicket", """
                            // this.tickingTicketsTracker.removeTicket(entry.getLongKey(), ticket); // Paper - no longer used
        """);
        source.replace("DistanceManager/removeTicketsOnClosing()/call update", """
                        this.updateTicketLevel(entry.getLongKey(), getTicketLevelAt(entry.getValue())); // Paper - replace ticket level propagator
                        // this.ticketTracker.update(entry.getLongKey(), DistanceManager.getTicketLevelAt((SortedArraySet) entry.getValue()), false); // Paper - no longer used
        """);
        source.replace("DistanceManager/removeAllTicketsFor(TicketType<T>, int, T)/call update", """
                        this.updateTicketLevel(entry.getLongKey(), getTicketLevelAt(tickets)); // Paper - replace ticket level propagator
        """);
        source.insert("before DistanceManager/ChunkTicketTracker", """
            /* Paper - replace old loader system
        """);
        source.replace("DistanceManager/ChunkTicketTracker/setLevel(long, int)/call add", """
                            DistanceManager.this.pendingChunkUpdates.add(playerchunk);
        """);
        source.insert("tail DistanceManager", """
             */ // Paper - replace old loader system
        """);
    }
}
