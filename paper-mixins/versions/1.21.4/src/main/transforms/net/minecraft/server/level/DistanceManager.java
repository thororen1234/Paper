package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DistanceManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before DistanceManager", "head DistanceManager", """
        public abstract class DistanceManager implements ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkSystemDistanceManager, ca.spottedleaf.moonrise.patches.chunk_tick_iteration.ChunkTickDistanceManager { // Paper - rewrite chunk system // Paper - chunk tick iteration optimisation
        """);
        source.replace("before DistanceManager/tickets", "after DistanceManager/use Executor", """
            // Paper - rewrite chunk system
            // Paper - chunk tick iteration optimisation
            // Paper - rewrite chunk system
        """);
        source.replace("DistanceManager/simulationDistance", """
            // Paper - rewrite chunk system
        """);
        source.replace("before DistanceManager/<init>(Executor, Executor)/int_literal", "tail DistanceManager/<init>(Executor, Executor)", """
                // Paper - rewrite chunk system
        """);
        source.replace("before DistanceManager/purgeStaleTickets()", "after DistanceManager/purgeStaleTickets()/block [3/6]", """
            // Paper start - rewrite chunk system
            @Override
            public final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkHolderManager moonrise$getChunkHolderManager() {
                return ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.moonrise$getChunkMap().level).moonrise$getChunkTaskScheduler().chunkHolderManager;
            }
            // Paper end - rewrite chunk system
            // Paper start - chunk tick iteration optimisation
            private final ca.spottedleaf.moonrise.common.misc.PositionCountingAreaMap<ServerPlayer> spawnChunkTracker = new ca.spottedleaf.moonrise.common.misc.PositionCountingAreaMap<>();
        """);
        source.replace("DistanceManager/purgeStaleTickets()/if [2/3]", """
            @Override
            public final void moonrise$addPlayer(final ServerPlayer player, final SectionPos pos) {
                this.spawnChunkTracker.add(player, pos.x(), pos.z(), ca.spottedleaf.moonrise.patches.chunk_tick_iteration.ChunkTickConstants.PLAYER_SPAWN_TRACK_RANGE);
            }
        """);
        source.replace("before DistanceManager/purgeStaleTickets()/call isEmpty", "after DistanceManager/purgeStaleTickets()/if [3/3]", """
            @Override
            public final void moonrise$removePlayer(final ServerPlayer player, final SectionPos pos) {
                this.spawnChunkTracker.remove(player);
            }

            @Override
            public final void moonrise$updatePlayer(final ServerPlayer player,
                                                    final SectionPos oldPos, final SectionPos newPos,
                                                    final boolean oldIgnore, final boolean newIgnore) {
                if (newIgnore) {
                    this.spawnChunkTracker.remove(player);
                } else {
                    this.spawnChunkTracker.addOrUpdate(player, newPos.x(), newPos.z(), ca.spottedleaf.moonrise.patches.chunk_tick_iteration.ChunkTickConstants.PLAYER_SPAWN_TRACK_RANGE);
        """);
        source.insert("after DistanceManager/purgeStaleTickets()", """
            // Paper end - chunk tick iteration optimisation

            protected void purgeStaleTickets() {
                this.moonrise$getChunkHolderManager().tick(); // Paper - rewrite chunk system
            }
        """);
        source.replace("head DistanceManager/runAllUpdates(ChunkMap)", "tail DistanceManager/runAllUpdates(ChunkMap)", """
                return this.moonrise$getChunkHolderManager().processTicketUpdates(); // Paper - rewrite chunk system
        """);
        source.replace("head DistanceManager/addTicket(long, Ticket<?>)", "tail DistanceManager/addTicket(long, Ticket<?>)", """
                this.moonrise$getChunkHolderManager().addTicketAtLevel((TicketType)ticket.getType(), chunkPos, ticket.getTicketLevel(), ticket.key); // Paper - rewrite chunk system
        """);
        source.replace("head DistanceManager/removeTicket(long, Ticket<?>)", "tail DistanceManager/removeTicket(long, Ticket<?>)", """
                this.moonrise$getChunkHolderManager().removeTicketAtLevel((TicketType)ticket.getType(), chunkPos, ticket.getTicketLevel(), ticket.key); // Paper - rewrite chunk system
        """);
        source.replace("head DistanceManager/addRegionTicket(TicketType<T>, ChunkPos, int, T)", "tail DistanceManager/addRegionTicket(TicketType<T>, ChunkPos, int, T)", """
                this.moonrise$getChunkHolderManager().addTicketAtLevel(type, pos, ChunkLevel.byStatus(FullChunkStatus.FULL) - distance, value); // Paper - rewrite chunk system
        """);
        source.replace("head DistanceManager/removeRegionTicket(TicketType<T>, ChunkPos, int, T)", "tail DistanceManager/removeRegionTicket(TicketType<T>, ChunkPos, int, T)", """
                this.moonrise$getChunkHolderManager().removeTicketAtLevel(type, pos, ChunkLevel.byStatus(FullChunkStatus.FULL) - distance, value); // Paper - rewrite chunk system
            }

            // Paper start
            public boolean addPluginRegionTicket(final ChunkPos pos, final org.bukkit.plugin.Plugin value) {
                return this.moonrise$getChunkHolderManager().addTicketAtLevel(TicketType.PLUGIN_TICKET, pos, ChunkLevel.byStatus(FullChunkStatus.FULL) - 2, value); // Paper - rewrite chunk system
        """);
        source.insert("before DistanceManager/getTickets(long)", """
            public boolean removePluginRegionTicket(final ChunkPos pos, final org.bukkit.plugin.Plugin value) {
                return this.moonrise$getChunkHolderManager().removeTicketAtLevel(TicketType.PLUGIN_TICKET, pos, ChunkLevel.byStatus(FullChunkStatus.FULL) - 2, value); // Paper - rewrite chunk system
            }
            // Paper end

        """);
        source.replace("head DistanceManager/getTickets(long)", "tail DistanceManager/getTickets(long)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head DistanceManager/updateChunkForced(ChunkPos, boolean)", "after DistanceManager/updateChunkForced(ChunkPos, boolean)/call toLong", """
                // Paper start - rewrite chunk system
        """);
        source.replace("after DistanceManager/updateChunkForced(ChunkPos, boolean)/use add", "tail DistanceManager/updateChunkForced(ChunkPos, boolean)/block [2/3]", """
                    this.moonrise$getChunkHolderManager().addTicketAtLevel(TicketType.FORCED, pos, ChunkMap.FORCED_TICKET_LEVEL, pos);
        """);
        source.replace("head DistanceManager/updateChunkForced(ChunkPos, boolean)/block [3/3]", "tail DistanceManager/updateChunkForced(ChunkPos, boolean)/block [3/3]", """
                    this.moonrise$getChunkHolderManager().removeTicketAtLevel(TicketType.FORCED, pos, ChunkMap.FORCED_TICKET_LEVEL, pos);
        """);
        source.insert("tail DistanceManager/updateChunkForced(ChunkPos, boolean)", """
                // Paper end - rewrite chunk system
        """);
        source.replace("before DistanceManager/addPlayer(SectionPos, ServerPlayer)/access naturalSpawnChunkCounter", "tail DistanceManager/addPlayer(SectionPos, ServerPlayer)", """
                // Paper - chunk tick iteration optimisation
                // Paper - rewrite chunk system
        """);
        source.replace("before DistanceManager/removePlayer(SectionPos, ServerPlayer)/use player", "after DistanceManager/removePlayer(SectionPos, ServerPlayer)/call isEmpty", """
                // Paper start - some state corruption happens here, don't crash, clean up gracefully
                if (set != null) set.remove(player);
                if (set == null || set.isEmpty()) {
                // Paper end - some state corruption happens here, don't crash, clean up gracefully
        """);
        source.replace("before DistanceManager/removePlayer(SectionPos, ServerPlayer)/access naturalSpawnChunkCounter", "after DistanceManager/removePlayer(SectionPos, ServerPlayer)/access PLAYER", """
                    // Paper - chunk tick iteration optimisation
                    // Paper - rewrite chunk system
        """);
        source.replace("head DistanceManager/getPlayerTicketLevel()", "tail DistanceManager/getPlayerTicketLevel()", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head DistanceManager/inEntityTickingRange(long)", "tail DistanceManager/inEntityTickingRange(long)", """
                // Paper start - rewrite chunk system
                final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder chunkHolder = this.moonrise$getChunkHolderManager().getChunkHolder(chunkPos);
                return chunkHolder != null && chunkHolder.isEntityTickingReady();
                // Paper end - rewrite chunk system
        """);
        source.replace("head DistanceManager/inBlockTickingRange(long)", "tail DistanceManager/inBlockTickingRange(long)", """
                // Paper start - rewrite chunk system
                final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder chunkHolder = this.moonrise$getChunkHolderManager().getChunkHolder(chunkPos);
                return chunkHolder != null && chunkHolder.isTickingReady();
                // Paper end - rewrite chunk system
        """);
        source.replace("head DistanceManager/getTicketDebugString(long)", "tail DistanceManager/getTicketDebugString(long)", """
                return this.moonrise$getChunkHolderManager().getTicketDebugString(chunkPos); // Paper - rewrite chunk system
        """);
        source.replace("head DistanceManager/updatePlayerTickets(int)", "tail DistanceManager/updatePlayerTickets(int)", """
                this.moonrise$getChunkMap().setServerViewDistance(viewDistance); // Paper - rewrite chunk system
        """);
        source.replace("head DistanceManager/updateSimulationDistance(int)", "tail DistanceManager/updateSimulationDistance(int)", """
                // Paper start - rewrite chunk system
                // note: vanilla does not clamp to 0, but we do simply because we need a min of 0
                final int clamped = net.minecraft.util.Mth.clamp(simulationDistance, 0, ca.spottedleaf.moonrise.common.util.MoonriseConstants.MAX_VIEW_DISTANCE);

                ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.moonrise$getChunkMap().level).moonrise$getPlayerChunkLoader().setTickDistance(clamped);
                // Paper end - rewrite chunk system
        """);
        source.replace("head DistanceManager/getNaturalSpawnChunkCount()", "tail DistanceManager/getNaturalSpawnChunkCount()", """
                return this.spawnChunkTracker.getTotalPositions(); // Paper - chunk tick iteration optimisation
        """);
        source.replace("head DistanceManager/hasPlayersNearby(long)", "tail DistanceManager/hasPlayersNearby(long)", """
                return this.spawnChunkTracker.hasObjectsNear(ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkX(chunkPos), ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkZ(chunkPos)); // Paper - chunk tick iteration optimisation
        """);
        source.replace("head DistanceManager/getSpawnCandidateChunks()", "tail DistanceManager/getSpawnCandidateChunks()", """
                return this.spawnChunkTracker.getPositions().iterator(); // Paper - chunk tick iteration optimisation
        """);
        source.replace("head DistanceManager/getDebugStatus()", "tail DistanceManager/getDebugStatus()", """
                return "No DistanceManager stats available"; // Paper - rewrite chunk system
        """);
        source.replace("head DistanceManager/dumpTickets(String)", "tail DistanceManager/dumpTickets(String)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head DistanceManager/tickingTracker()/block", "tail DistanceManager/tickingTracker()", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head DistanceManager/getTickingChunks()", "tail DistanceManager/getTickingChunks()", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head DistanceManager/removeTicketsOnClosing()", "tail DistanceManager/removeTicketsOnClosing()", """
                // Paper - rewrite chunk system
        """);
        source.replace("head DistanceManager/hasTickets()", "tail DistanceManager/hasTickets()", """
                throw new UnsupportedOperationException();  // Paper - rewrite chunk system
        """);
        source.insert("before DistanceManager/ChunkTicketTracker", """
            // CraftBukkit start
            public <T> void removeAllTicketsFor(TicketType<T> ticketType, int ticketLevel, T ticketIdentifier) {
                this.moonrise$getChunkHolderManager().removeAllTicketsFor(ticketType, ticketLevel, ticketIdentifier); // Paper - rewrite chunk system
            }
            // CraftBukkit end

        /*  // Paper - rewrite chunk system
        """);
        source.replace("tail DistanceManager/ChunkTicketTracker", "after DistanceManager/ChunkTicketTracker", """
            }*/  // Paper - rewrite chunk system
        """);
        source.insert("before DistanceManager/PlayerTicketTracker", """
        /*  // Paper - rewrite chunk system
        """);
        source.replace("tail DistanceManager/PlayerTicketTracker", "tail DistanceManager", """
            }*/  // Paper - rewrite chunk system
        """);
    }
}
