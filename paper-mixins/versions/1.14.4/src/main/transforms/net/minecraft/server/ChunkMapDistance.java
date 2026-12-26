package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkMapDistance implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ChunkMapDistance/tickets", "before ChunkMapDistance/e", """
            public final Long2ObjectOpenHashMap<ObjectSortedSet<Ticket<?>>> tickets = new Long2ObjectOpenHashMap(); // CraftBukkit - private -> public
        """);
        source.replace("after ChunkMapDistance/g", "before ChunkMapDistance/i", """
            private final java.util.Queue<PlayerChunk> pendingChunkUpdates = new java.util.LinkedList<>(); // PAIL pendingChunkUpdates // Paper - use a queue
        """);
        source.replace("ChunkMapDistance/purgeTickets()/ticket", """
                    if ((entry.getValue()).removeIf((ticket) -> { // Craftbukkit - decompile error
        """);
        source.insert("before ChunkMapDistance/a(PlayerChunkMap)/if [2/5]", """
                // Paper start
        """);
        source.replace("before ChunkMapDistance/a(PlayerChunkMap)/call forEach", "before ChunkMapDistance/a(PlayerChunkMap)/return [1/3]", """
                    while(!this.pendingChunkUpdates.isEmpty()) {
                        this.pendingChunkUpdates.remove().a(playerchunkmap);
                    }
                    // Paper end
        """);
        source.replace("before ChunkMapDistance/a(PlayerChunkMap)/type_cast", "after ChunkMapDistance/a(PlayerChunkMap)/access k", """
                                        this.k.a(ChunkTaskQueueSorter.a(() -> { // Craftbukkit - decompile error
        """);
        source.replace("before ChunkMapDistance/addTicket(long, Ticket<?>)", "head ChunkMapDistance/addTicket(long, Ticket<?>)", """
            private boolean addTicket(long i, Ticket<?> ticket) { // CraftBukkit - void -> boolean
        """);
        source.insert("before ChunkMapDistance/addTicket(long, Ticket<?>)/call add", """
                boolean ret = false; // CraftBukkit
        """);
        source.replace("after ChunkMapDistance/addTicket(long, Ticket<?>)/call add", "after ChunkMapDistance/addTicket(long, Ticket<?>)/empty_statement", """
                    ret = true; // CraftBukkit
        """);
        source.insert("tail ChunkMapDistance/addTicket(long, Ticket<?>)", """
                return ret; // CraftBukkit
        """);
        source.replace("before ChunkMapDistance/removeTicket(long, Ticket<?>)", "head ChunkMapDistance/removeTicket(long, Ticket<?>)", """
            private boolean removeTicket(long i, Ticket<?> ticket) { // CraftBukkit - void -> boolean
        """);
        source.insert("before ChunkMapDistance/removeTicket(long, Ticket<?>)/use ticket", """
                boolean removed = false; // CraftBukkit
        """);
        source.replace("ChunkMapDistance/removeTicket(long, Ticket<?>)/empty_statement", """
                    removed = true; // CraftBukkit
        """);
        source.insert("tail ChunkMapDistance/removeTicket(long, Ticket<?>)", """
                return removed; // CraftBukkit
        """);
        source.replace("head ChunkMapDistance/a(TicketType<T>, ChunkCoordIntPair, int, T)", "tail ChunkMapDistance/a(TicketType<T>, ChunkCoordIntPair, int, T)", """
                // CraftBukkit start
                this.addTicketAtLevel(tickettype, chunkcoordintpair, i, t0);
            }

            public <T> boolean addTicketAtLevel(TicketType<T> ticketType, ChunkCoordIntPair chunkcoordintpair, int level, T identifier) {
                return this.addTicket(chunkcoordintpair.pair(), new Ticket<>(ticketType, level, identifier, this.currentTick));
                // CraftBukkit end
        """);
        source.replace("head ChunkMapDistance/b(TicketType<T>, ChunkCoordIntPair, int, T)", "after ChunkMapDistance/b(TicketType<T>, ChunkCoordIntPair, int, T)/ticket", """
                // CraftBukkit start
                this.removeTicketAtLevel(tickettype, chunkcoordintpair, i, t0);
            }
        """);
        source.replace("before ChunkMapDistance/b(TicketType<T>, ChunkCoordIntPair, int, T)/call pair", "tail ChunkMapDistance/b(TicketType<T>, ChunkCoordIntPair, int, T)", """
            public <T> boolean removeTicketAtLevel(TicketType<T> ticketType, ChunkCoordIntPair chunkcoordintpair, int level, T identifier) {
                Ticket<T> ticket = new Ticket<>(ticketType, level, identifier, this.currentTick);

                return this.removeTicket(chunkcoordintpair.pair(), ticket);
                // CraftBukkit end
        """);
        source.insert("after ChunkMapDistance/c()", """

            // CraftBukkit start
            public <T> void removeAllTicketsFor(TicketType<T> ticketType, int ticketLevel, T ticketIdentifier) {
                Ticket<T> target = new Ticket<>(ticketType, ticketLevel, ticketIdentifier, this.currentTick);

                for (java.util.Iterator<ObjectSortedSet<Ticket<?>>> iterator = this.tickets.values().iterator(); iterator.hasNext();) {
                    ObjectSortedSet<Ticket<?>> tickets = iterator.next();
                    tickets.remove(target);

                    if (tickets.isEmpty()) {
                        iterator.remove();
                    }
                }
            }
            // CraftBukkit end
        """);
        source.replace("ChunkMapDistance/c/a(long, int, boolean, boolean)/access j", """
                            ChunkMapDistance.this.j.a(ChunkTaskQueueSorter.a(() -> { // Craftbukkit - decompile error
        """);
        source.replace("head ChunkMapDistance/c/a(long, int, boolean, boolean)/block [7/12]", "head ChunkMapDistance/c/a(long, int, boolean, boolean)/block [8/12]", """
                                        ChunkMapDistance.this.k.a(ChunkTaskQueueSorter.a(() -> { // Craftbukkit - decompile error
        """);
        source.replace("after ChunkMapDistance/c/a(long, int, boolean, boolean)/block [3/12]", "head ChunkMapDistance/c/a(long, int, boolean, boolean)/block [11/12]", """
                            ChunkMapDistance.this.k.a(ChunkTaskQueueSorter.a(() -> { // Craftbukkit - decompile error
        """);
    }
}
