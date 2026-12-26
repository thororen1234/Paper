package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DistanceManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before DistanceManager/LOGGER", """
            // Paper start - rewrite chunk system
            public io.papermc.paper.chunk.system.scheduling.ChunkHolderManager getChunkHolderManager() {
                return this.chunkMap.level.chunkTaskScheduler.chunkHolderManager;
            }
            // Paper end - rewrite chunk system

        """);
        source.replace("before DistanceManager/tickets", "after DistanceManager/simulationDistance", """
            // Paper - rewrite chunk system
            public static final int MOB_SPAWN_RANGE = 8; //private final DistanceManager.FixedPlayerDistanceChunkTracker naturalSpawnChunkCounter = new DistanceManager.FixedPlayerDistanceChunkTracker(8); // Paper - optimise chunk tick iteration
            // Paper - rewrite chunk system
            private final ChunkMap chunkMap; // Paper
        """);
        source.replace("before DistanceManager/<init>(Executor, Executor)", "tail DistanceManager/<init>(Executor, Executor)", """
            protected DistanceManager(Executor workerExecutor, Executor mainThreadExecutor, ChunkMap chunkMap) {
                // Paper - rewrite chunk system
                this.chunkMap = chunkMap; // Paper
        """);
        source.replace("head DistanceManager/purgeStaleTickets()", "tail DistanceManager/purgeStaleTickets()", """
                this.getChunkHolderManager().tick(); // Paper - rewrite chunk system
        """);
        //? if < 1.20.6 {
        /*source.replace("after DistanceManager/purgeStaleTickets()", "before DistanceManager/getTicketLevelAt(SortedArraySet<Ticket<?>>)", "");
        *///?}
        source.replace("head DistanceManager/runAllUpdates(ChunkMap)", "tail DistanceManager/runAllUpdates(ChunkMap)", """
                return this.getChunkHolderManager().processTicketUpdates(); // Paper - rewrite chunk system
        """);
        source.replace("head DistanceManager/addTicket(long, Ticket<?>)", "tail DistanceManager/addTicket(long, Ticket<?>)", """
                org.spigotmc.AsyncCatcher.catchOp("ChunkMapDistance::addTicket"); // Paper
                return this.getChunkHolderManager().addTicketAtLevel((TicketType)ticket.getType(), i, ticket.getTicketLevel(), ticket.key); // Paper - rewrite chunk system
        """);
        source.replace("head DistanceManager/removeTicket(long, Ticket<?>)", "tail DistanceManager/removeTicket(long, Ticket<?>)", """
                org.spigotmc.AsyncCatcher.catchOp("ChunkMapDistance::removeTicket"); // Paper
                return this.getChunkHolderManager().removeTicketAtLevel((TicketType)ticket.getType(), i, ticket.getTicketLevel(), ticket.key); // Paper - rewrite chunk system
        """);
        source.replace("head DistanceManager/addTicket(TicketType<T>, ChunkPos, int, T)", "tail DistanceManager/addTicket(TicketType<T>, ChunkPos, int, T)", """
                this.getChunkHolderManager().addTicketAtLevel(type, pos, level, argument); // Paper - rewrite chunk system
        """);
        source.replace("head DistanceManager/removeTicket(TicketType<T>, ChunkPos, int, T)", "tail DistanceManager/removeTicket(TicketType<T>, ChunkPos, int, T)", """
                this.getChunkHolderManager().removeTicketAtLevel(type, pos, level, argument); // Paper - rewrite chunk system
        """);
        source.replace("head DistanceManager/addRegionTicketAtDistance(TicketType<T>, ChunkPos, int, T)", "tail DistanceManager/addRegionTicketAtDistance(TicketType<T>, ChunkPos, int, T)", """
                return this.getChunkHolderManager().addTicketAtLevel(tickettype, chunkcoordintpair, ChunkLevel.byStatus(FullChunkStatus.FULL) - i, t0); // Paper - rewrite chunk system
        """);
        source.replace("head DistanceManager/removeRegionTicketAtDistance(TicketType<T>, ChunkPos, int, T)", "tail DistanceManager/removeRegionTicketAtDistance(TicketType<T>, ChunkPos, int, T)", """
                return this.getChunkHolderManager().removeTicketAtLevel(tickettype, chunkcoordintpair, ChunkLevel.byStatus(FullChunkStatus.FULL) - i, t0); // Paper - rewrite chunk system
        """);
        source.replace("DistanceManager/getTickets(long)", """
            // Paper - rewrite chunk system
        """);
        source.replace("head DistanceManager/updateChunkForced(ChunkPos, boolean)", "before DistanceManager/updateChunkForced(ChunkPos, boolean)/i", """
                Ticket<ChunkPos> ticket = new Ticket<>(TicketType.FORCED, ChunkMap.FORCED_TICKET_LEVEL, pos, 0L); // Paper - rewrite chunk system
        """);
        source.replace("after DistanceManager/updateChunkForced(ChunkPos, boolean)/call addTicket [1/2]", "tail DistanceManager/updateChunkForced(ChunkPos, boolean)/block [2/3]", """
                    //this.tickingTicketsTracker.addTicket(i, ticket); // Paper - no longer used
        """);
        source.replace("after DistanceManager/updateChunkForced(ChunkPos, boolean)/call removeTicket [1/2]", "tail DistanceManager/updateChunkForced(ChunkPos, boolean)/block [3/3]", """
                    //this.tickingTicketsTracker.removeTicket(i, ticket); // Paper - no longer used
        """);
        source.replace("before DistanceManager/addPlayer(SectionPos, ServerPlayer)/j", "tail DistanceManager/addPlayer(SectionPos, ServerPlayer)", """
                // Paper - no longer used
                //this.naturalSpawnChunkCounter.update(i, 0, true); // Paper - optimise chunk tick iteration
                //this.playerTicketManager.update(i, 0, true); // Paper - no longer used
                //this.tickingTicketsTracker.addTicket(TicketType.PLAYER, chunkcoordintpair, this.getPlayerTicketLevel(), chunkcoordintpair); // Paper - no longer used
        """);
        source.replace("before DistanceManager/removePlayer(SectionPos, ServerPlayer)/use player", "after DistanceManager/removePlayer(SectionPos, ServerPlayer)/call isEmpty", """
                if (objectset != null) objectset.remove(player); // Paper - some state corruption happens here, don't crash, clean up gracefully
                if (objectset == null || objectset.isEmpty()) { // Paper
        """);
        source.replace("before DistanceManager/removePlayer(SectionPos, ServerPlayer)/access naturalSpawnChunkCounter", "after DistanceManager/removePlayer(SectionPos, ServerPlayer)/call removeTicket", """
                    //this.naturalSpawnChunkCounter.update(i, Integer.MAX_VALUE, false); // Paper - optimise chunk tick iteration
                    //this.playerTicketManager.update(i, Integer.MAX_VALUE, false); // Paper - no longer used
                    //this.tickingTicketsTracker.removeTicket(TicketType.PLAYER, chunkcoordintpair, this.getPlayerTicketLevel(), chunkcoordintpair); // Paper - no longer used
        """);
        source.replace("DistanceManager/getPlayerTicketLevel()", """
            // Paper - rewrite chunk system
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
        source.replace("head DistanceManager/getTicketDebugString(long)", "tail DistanceManager/getTicketDebugString(long)", """
                return this.getChunkHolderManager().getTicketDebugString(pos); // Paper - rewrite chunk system
        """);
        source.replace("head DistanceManager/updatePlayerTickets(int)", "tail DistanceManager/updatePlayerTickets(int)", """
                this.chunkMap.setServerViewDistance(viewDistance); // Paper - route to player chunk manager
        """);
        source.insert("before DistanceManager/updateSimulationDistance(int)", """
            // Paper start
            public int getSimulationDistance() {
                return this.chunkMap.level.playerChunkLoader.getAPITickDistance();
            }
            // Paper end

        """);
        source.replace("head DistanceManager/updateSimulationDistance(int)", "tail DistanceManager/updateSimulationDistance(int)", """
                this.chunkMap.level.playerChunkLoader.setTickDistance(simulationDistance); // Paper - route to player chunk manager
        """);
        source.replace("head DistanceManager/getNaturalSpawnChunkCount()", "tail DistanceManager/getNaturalSpawnChunkCount()", """
                return this.chunkMap.playerMobSpawnMap.size(); // Paper - optimise chunk tick iteration
        """);
        source.replace("head DistanceManager/hasPlayersNearby(long)", "tail DistanceManager/hasPlayersNearby(long)", """
                return this.chunkMap.playerMobSpawnMap.getObjectsInRange(chunkPos) != null; // Paper - optimise chunk tick iteration
        """);
        source.replace("head DistanceManager/getDebugStatus()", "tail DistanceManager/getDebugStatus()", """
                return "No DistanceManager stats available"; // Paper - rewrite chunk system
        """);
        source.replace(
            //? if >= 1.20.6 {
            "before DistanceManager/dumpTickets(String)", "after DistanceManager/tickingTracker()",
            //?} else {
            /*"before DistanceManager/dumpTickets(String)", "after DistanceManager/dumpTickets(String)/new File",
            *///?}
            """
            // Paper - rewrite chunk system
        """);
        //? if < 1.20.6 {
        /*source.replace("before DistanceManager/dumpTickets(String)/try [2/3]", "after DistanceManager/tickingTracker()", """
            // Paper - replace player chunk loader
        """);
        *///?}
        source.replace("head DistanceManager/removeTicketsOnClosing()", "tail DistanceManager/removeTicketsOnClosing()", """
                // Paper - rewrite chunk system - this stupid hack ain't needed anymore
        """);
        source.replace("head DistanceManager/hasTickets()", "tail DistanceManager/hasTickets()", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head DistanceManager/removeAllTicketsFor(TicketType<T>, int, T)", "tail DistanceManager/removeAllTicketsFor(TicketType<T>, int, T)", """
                this.getChunkHolderManager().removeAllTicketsFor(ticketType, ticketLevel, ticketIdentifier); // Paper - rewrite chunk system
        """);
        source.insert("before DistanceManager/ChunkTicketTracker", """
            /* Paper - rewrite chunk system
        """);
        source.insert("after DistanceManager/ChunkTicketTracker", """
            */ // Paper - rewrite chunk system
        """);
        source.insert("before DistanceManager/PlayerTicketTracker", """
            /* Paper - rewrite chunk system
        """);
        source.insert("tail DistanceManager", """
            */ // Paper - rewrite chunk system
        """);
    }
}
