package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DistanceManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("DistanceManager/modifiers [1/14]", """
        public abstract class DistanceManager implements ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkSystemDistanceManager, ca.spottedleaf.moonrise.patches.chunk_tick_iteration.ChunkTickDistanceManager { // Paper - rewrite chunk system // Paper - chunk tick iteration optimisation
        """);
        source.replace("before DistanceManager/loadingChunkTracker", "after DistanceManager/simulationChunkTracker", "    // Paper - rewrite chunk system\n");
        source.replace("before DistanceManager/naturalSpawnChunkCounter", "after DistanceManager/simulationDistance", """
            // Paper - chunk tick iteration optimisation
            // Paper - rewrite chunk system
        """);
        source.replace("before DistanceManager/<init>(TicketStorage, Executor, Executor)/new LoadingChunkTracker", "after DistanceManager/<init>(TicketStorage, Executor, Executor)/new SimulationChunkTracker", """
                // Paper - rewrite chunk system
        """);
        source.replace("before DistanceManager/<init>(TicketStorage, Executor, Executor)/new ThrottlingChunkTaskDispatcher", "after DistanceManager/<init>(TicketStorage, Executor, Executor)/access mainThreadExecutor", """
                this.ticketStorage.moonrise$setChunkMap(this.moonrise$getChunkMap()); // Paper - rewrite chunk system
        """);
        if (source.version().equals("26.3")) {
            source.replace("before DistanceManager/isChunkToRemove(long)", "after DistanceManager/getChunk(long)", """
                // Paper start - rewrite chunk system
                @Override
                public final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkHolderManager moonrise$getChunkHolderManager() {
                    return ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.moonrise$getChunkMap().level).moonrise$getChunkTaskScheduler().chunkHolderManager;
                }
                // Paper end - rewrite chunk system
                // Paper start - chunk tick iteration optimisation
                private final ca.spottedleaf.moonrise.common.misc.PositionCountingAreaMap<ServerPlayer> spawnChunkTracker = new ca.spottedleaf.moonrise.common.misc.PositionCountingAreaMap<>();
                // Note: Cannot do narrow tracking on Paper due to custom spawn range

                @Override
                public final void moonrise$addPlayer(final ServerPlayer player, final SectionPos pos) {
                    this.spawnChunkTracker.add(player, pos.x(), pos.z(), ca.spottedleaf.moonrise.patches.chunk_tick_iteration.ChunkTickConstants.PLAYER_SPAWN_TRACK_RANGE);
                    // Note: Cannot do narrow tracking on Paper due to custom spawn range
                }
            """);
            source.replace("DistanceManager/updateChunkScheduling(long, int, ChunkHolder, int)", """
                @Override
                public final void moonrise$removePlayer(final ServerPlayer player, final SectionPos pos) {
                    this.spawnChunkTracker.remove(player);
                    // Note: Cannot do narrow tracking on Paper due to custom spawn range
                }
            """);
            source.replace("before DistanceManager/runAllUpdates(ChunkMap)", "after DistanceManager/runAllUpdates(ChunkMap)/call debug", """
                @Override
                public final void moonrise$updatePlayer(final ServerPlayer player,
                                                        final SectionPos oldPos, final SectionPos newPos,
                                                        final boolean oldIgnore, final boolean newIgnore) {
                    if (newIgnore) {
                        this.spawnChunkTracker.remove(player);
                        // Note: Cannot do narrow tracking on Paper due to custom spawn range
                    } else {
                        this.spawnChunkTracker.addOrUpdate(player, newPos.x(), newPos.z(), ca.spottedleaf.moonrise.patches.chunk_tick_iteration.ChunkTickConstants.PLAYER_SPAWN_TRACK_RANGE);
                        // Note: Cannot do narrow tracking on Paper due to custom spawn range
            """);
            source.insert("after DistanceManager/runAllUpdates(ChunkMap)/if [1/5]", "    }\n");
            source.replace("before DistanceManager/runAllUpdates(ChunkMap)/call isEmpty [1/2]", "after DistanceManager/runAllUpdates(ChunkMap)/call iterator", """
                @Override
                public final boolean moonrise$hasAnyNearbyNarrow(final int chunkX, final int chunkZ) {
                    throw new UnsupportedOperationException(); // Note: Cannot do narrow tracking on Paper due to custom spawn range
                }
                // Paper end - chunk tick iteration optimisation
            """);
            source.replace("before DistanceManager/runAllUpdates(ChunkMap)/call hasNext", "after DistanceManager/runAllUpdates(ChunkMap)/if [5/5]", """
                protected abstract boolean isChunkToRemove(final long node);
            """);
            source.replace("before DistanceManager/runAllUpdates(ChunkMap)/call getEntityTickingChunkFuture", "after DistanceManager/runAllUpdates(ChunkMap)/while_loop", """
                protected abstract @Nullable ChunkHolder getChunk(final long node);
            """);
            source.replace("before DistanceManager/runAllUpdates(ChunkMap)/call clear [2/2]", "after DistanceManager/runAllUpdates(ChunkMap)/if [3/5]", """
                protected abstract @Nullable ChunkHolder updateChunkScheduling(final long node, final int level, final @Nullable ChunkHolder chunk, final int oldLevel);
            """);
            source.replace("before DistanceManager/runAllUpdates(ChunkMap)/use updated [2/2]", "tail DistanceManager/runAllUpdates(ChunkMap)", """
                public boolean runAllUpdates(final ChunkMap scheduler) {
                    return this.moonrise$getChunkHolderManager().processTicketUpdates(); // Paper - rewrite chunk system
            """);
        } else {
            source.replace("before DistanceManager/isChunkToRemove(long)", "tail DistanceManager/runAllUpdates(ChunkMap)", """
                // Paper start - rewrite chunk system
                @Override
                public final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkHolderManager moonrise$getChunkHolderManager() {
                    return ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.moonrise$getChunkMap().level).moonrise$getChunkTaskScheduler().chunkHolderManager;
                }
                // Paper end - rewrite chunk system
                // Paper start - chunk tick iteration optimisation
                private final ca.spottedleaf.moonrise.common.misc.PositionCountingAreaMap<ServerPlayer> spawnChunkTracker = new ca.spottedleaf.moonrise.common.misc.PositionCountingAreaMap<>();
                // Note: Cannot do narrow tracking on Paper due to custom spawn range

                @Override
                public final void moonrise$addPlayer(final ServerPlayer player, final SectionPos pos) {
                    this.spawnChunkTracker.add(player, pos.x(), pos.z(), ca.spottedleaf.moonrise.patches.chunk_tick_iteration.ChunkTickConstants.PLAYER_SPAWN_TRACK_RANGE);
                    // Note: Cannot do narrow tracking on Paper due to custom spawn range
            """);
            source.replace("before DistanceManager/updateChunkFutures(ChunkMap)", "after DistanceManager/updateChunkFutures(ChunkMap)/enhanced_for_loop [1/2]", """
                @Override
                public final void moonrise$removePlayer(final ServerPlayer player, final SectionPos pos) {
                    this.spawnChunkTracker.remove(player);
                    // Note: Cannot do narrow tracking on Paper due to custom spawn range
                }
            """);
            source.replace("before DistanceManager/updateChunkFutures(ChunkMap)/chunkHolder", "after DistanceManager/updateChunkFutures(ChunkMap)/call updateFutures", """
                @Override
                public final void moonrise$updatePlayer(final ServerPlayer player,
                                                        final SectionPos oldPos, final SectionPos newPos,
                                                        final boolean oldIgnore, final boolean newIgnore) {
                    if (newIgnore) {
                        this.spawnChunkTracker.remove(player);
                        // Note: Cannot do narrow tracking on Paper due to custom spawn range
                    } else {
                        this.spawnChunkTracker.addOrUpdate(player, newPos.x(), newPos.z(), ca.spottedleaf.moonrise.patches.chunk_tick_iteration.ChunkTickConstants.PLAYER_SPAWN_TRACK_RANGE);
                        // Note: Cannot do narrow tracking on Paper due to custom spawn range
            """);
            source.insert("after DistanceManager/updateChunkFutures(ChunkMap)/enhanced_for_loop [2/2]", "    }\n");
            source.replace("before DistanceManager/updateChunkFutures(ChunkMap)/call clear", "tail DistanceManager/updateChunkFutures(ChunkMap)", """
                @Override
                public final boolean moonrise$hasAnyNearbyNarrow(final int chunkX, final int chunkZ) {
                    throw new UnsupportedOperationException(); // Note: Cannot do narrow tracking on Paper due to custom spawn range
            """);
            source.insert("after DistanceManager/updateChunkFutures(ChunkMap)", "    // Paper end - chunk tick iteration optimisation\n");
            source.replace("before DistanceManager/releaseTickets(ChunkMap)", "after DistanceManager/releaseTickets(ChunkMap)/call iterator", """
                protected abstract boolean isChunkToRemove(final long node);
            """);
            source.replace("before DistanceManager/releaseTickets(ChunkMap)/call hasNext", "after DistanceManager/releaseTickets(ChunkMap)/if [3/3]", """
                protected abstract @Nullable ChunkHolder getChunk(final long node);
            """);
            source.replace("before DistanceManager/releaseTickets(ChunkMap)/call getEntityTickingChunkFuture", "after DistanceManager/releaseTickets(ChunkMap)/while_loop", """
                protected abstract @Nullable ChunkHolder updateChunkScheduling(final long node, final int level, final @Nullable ChunkHolder chunk, final int oldLevel);
            """);
            source.replace("before DistanceManager/releaseTickets(ChunkMap)/call clear", "tail DistanceManager/releaseTickets(ChunkMap)", """
                public boolean runAllUpdates(final ChunkMap scheduler) {
                    return this.moonrise$getChunkHolderManager().processTicketUpdates(); // Paper - rewrite chunk system
            """);
        }
        source.replace("before DistanceManager/addPlayer(SectionPos, ServerPlayer)/access naturalSpawnChunkCounter", "after DistanceManager/addPlayer(SectionPos, ServerPlayer)/call addTicket", """
                // Paper - chunk tick iteration optimisation
                // Paper - rewrite chunk system
        """);
        source.replace("before DistanceManager/removePlayer(SectionPos, ServerPlayer)/use player", "after DistanceManager/removePlayer(SectionPos, ServerPlayer)/call isEmpty", """
                // Paper start - some state corruption happens here, don't crash, clean up gracefully
                if (chunkPlayers != null) chunkPlayers.remove(player);
                if (chunkPlayers == null || chunkPlayers.isEmpty()) {
                // Paper end - some state corruption happens here, don't crash, clean up gracefully
        """);
        source.replace("before DistanceManager/removePlayer(SectionPos, ServerPlayer)/access naturalSpawnChunkCounter", "after DistanceManager/removePlayer(SectionPos, ServerPlayer)/call removeTicket", """
                    // Paper - chunk tick iteration optimisation
                    // Paper - rewrite chunk system
        """);
        source.replace("DistanceManager/getPlayerTicketLevel()/call max", "        throw new UnsupportedOperationException(); // Paper - rewrite chunk system\n");
        source.replace("DistanceManager/inEntityTickingRange(long)/call getLevel", """
                // Paper start - rewrite chunk system
                final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder chunkHolder = this.moonrise$getChunkHolderManager().getChunkHolder(key);
                return chunkHolder != null && chunkHolder.isEntityTickingReady();
                // Paper end - rewrite chunk system
        """);
        source.replace("DistanceManager/inBlockTickingRange(long)/call getLevel", """
                // Paper start - rewrite chunk system
                final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder chunkHolder = this.moonrise$getChunkHolderManager().getChunkHolder(key);
                return chunkHolder != null && chunkHolder.isTickingReady();
                // Paper end - rewrite chunk system
        """);
        source.replace("DistanceManager/getChunkLevel(long, boolean)/call getLevel", """
                // Paper start - rewrite chunk system
                final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder chunkHolder = this.moonrise$getChunkHolderManager().getChunkHolder(key);
                return chunkHolder == null ? ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkHolderManager.MAX_TICKET_LEVEL + 1 : chunkHolder.getTicketLevel();
                // Paper end - rewrite chunk system
        """);
        source.replace("DistanceManager/updatePlayerTickets(int)/call updateViewDistance", """
                this.moonrise$getChunkMap().setServerViewDistance(viewDistance); // Paper - rewrite chunk system
        """);
        if (source.version().equals("26.3")) {
            source.replace("DistanceManager/updateSimulationDistance(int)/if", """
                    // Paper start - rewrite chunk system
                    // note: vanilla does not clamp to 0, but we do simply because we need a min of 0
                    final int clamped = net.minecraft.util.Mth.clamp(newDistance, 0, ca.spottedleaf.moonrise.common.util.MoonriseConstants.MAX_VIEW_DISTANCE);

                    ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.moonrise$getChunkMap().level).moonrise$getPlayerChunkLoader().setTickDistance(clamped);
                    // Paper end - rewrite chunk system
            """);
        } else {
            source.replace("DistanceManager/updateSimulationDistance(int)/if", """
                    // Paper start - rewrite chunk system
                    // note: vanilla does not clamp to 0, but we do simply because we need a min of 0
                    final int clamped = Math.clamp(newDistance, 0, ca.spottedleaf.moonrise.common.util.MoonriseConstants.MAX_VIEW_DISTANCE);

                    ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.moonrise$getChunkMap().level).moonrise$getPlayerChunkLoader().setTickDistance(clamped);
                    // Paper end - rewrite chunk system
            """);
        }
        source.replace("before DistanceManager/getNaturalSpawnChunkCount()/call runAllUpdates", "after DistanceManager/getNaturalSpawnChunkCount()/call size", """
                return this.spawnChunkTracker.getTotalPositions(); // Paper - chunk tick iteration optimisation
        """);
        source.replace("before DistanceManager/hasPlayersNearby(long)/call runAllUpdates", "after DistanceManager/hasPlayersNearby(long)/if", """
                // Note: Cannot do narrow tracking on Paper due to custom spawn range // Paper - chunk tick iteration optimisation
                return this.spawnChunkTracker.hasObjectsNear(ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkX(pos), ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkZ(pos)) ? net.minecraft.util.TriState.DEFAULT : net.minecraft.util.TriState.FALSE; // Paper - chunk tick iteration optimisation
        """);
        source.replace("before DistanceManager/forEachEntityTickingChunk(LongConsumer)/call fastIterable", "after DistanceManager/forEachEntityTickingChunk(LongConsumer)/if", """
                // Paper start - rewrite chunk system
                final ca.spottedleaf.moonrise.common.list.ReferenceList<net.minecraft.world.level.chunk.LevelChunk> chunks = ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.moonrise$getChunkMap().level).moonrise$getEntityTickingChunks();
                final LevelChunk[] raw = chunks.getRawDataUnchecked();
                final int size = chunks.size();

                java.util.Objects.checkFromToIndex(0, size, raw.length);
                for (int i = 0; i < size; ++i) {
                    final LevelChunk chunk = raw[i];

                    consumer.accept(ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkKey(chunk.getPos()));
        """);
        source.insert("after DistanceManager/forEachEntityTickingChunk(LongConsumer)/enhanced_for_loop", "        // Paper end - rewrite chunk system\n");
        source.replace("before DistanceManager/getSpawnCandidateChunks()/call runAllUpdates", "after DistanceManager/getSpawnCandidateChunks()/call keySet", """
                return this.spawnChunkTracker.getPositions().iterator(); // Paper - chunk tick iteration optimisation
        """);
        source.replace("DistanceManager/getDebugStatus()/call getDebugStatus", "        return \"N/A\"; // Paper - rewrite chunk system\n");
        source.insert("before DistanceManager/PlayerTicketTracker", "/*  // Paper - rewrite chunk system\n");
        source.replace("after DistanceManager/PlayerTicketTracker/haveTicketFor(int)", "after DistanceManager/PlayerTicketTracker", """
            }*/  // Paper - rewrite chunk system
        """);
    }
}
