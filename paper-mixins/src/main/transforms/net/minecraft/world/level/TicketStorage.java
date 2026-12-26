package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TicketStorage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("TicketStorage/use SavedData", """
        public class TicketStorage extends SavedData implements ca.spottedleaf.moonrise.patches.chunk_system.ticket.ChunkSystemTicketStorage { // Paper - rewrite chunk system
        """);
        source.replace("TicketStorage/tickets", "    // Paper - rewrite chunk system\n");
        source.replace("TicketStorage/new LongOpenHashSet", "    // Paper - rewrite chunk system\n");
        source.insert("before TicketStorage/<init>(Long2ObjectOpenHashMap<List<Ticket>>, Long2ObjectOpenHashMap<List<Ticket>>)", """
            // Paper start - rewrite chunk system
            private ChunkMap chunkMap;

            @Override
            public final ChunkMap moonrise$getChunkMap() {
                return this.chunkMap;
            }

            @Override
            public final void moonrise$setChunkMap(final ChunkMap chunkMap) {
                this.chunkMap = chunkMap;
            }
            // Paper end - rewrite chunk system

        """);
        source.replace("TicketStorage/<init>(Long2ObjectOpenHashMap<List<Ticket>>, Long2ObjectOpenHashMap<List<Ticket>>)/use tickets", """
                // Paper - rewrite chunk system
        """);
        source.replace("TicketStorage/<init>(Long2ObjectOpenHashMap<List<Ticket>>, Long2ObjectOpenHashMap<List<Ticket>>)/call updateForcedChunks", """
                // Paper - rewrite chunk system
        """);
        source.insert("before TicketStorage/forEachTicket(BiConsumer<ChunkPos, Ticket>)", """
            // Paper start - rewrite chunk system
            private void redirectRegularTickets(final BiConsumer<ChunkPos, Ticket> consumer, final Long2ObjectOpenHashMap<List<Ticket>> ticketsParam) {
                if (ticketsParam != null) {
                    throw new IllegalStateException("Bad injection point");
                }

                final Long2ObjectOpenHashMap<java.util.Collection<net.minecraft.server.level.Ticket>> tickets = ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.chunkMap.level)
                    .moonrise$getChunkTaskScheduler().chunkHolderManager.getTicketsCopy();

                for (final Iterator<it.unimi.dsi.fastutil.longs.Long2ObjectMap.Entry<java.util.Collection<net.minecraft.server.level.Ticket>>> iterator = tickets.long2ObjectEntrySet().fastIterator(); iterator.hasNext();) {
                    final it.unimi.dsi.fastutil.longs.Long2ObjectMap.Entry<java.util.Collection<net.minecraft.server.level.Ticket>> entry = iterator.next();

                    final long pos = entry.getLongKey();
                    final java.util.Collection<net.minecraft.server.level.Ticket> chunkTickets = entry.getValue();

                    final ChunkPos chunkPos = ChunkPos.unpack(pos);

                    for (final Ticket ticket : chunkTickets) {
                        consumer.accept(chunkPos, ticket);
                    }
                }
            }
            // Paper end - rewrite chunk system

        """);
        source.replace("TicketStorage/forEachTicket(BiConsumer<ChunkPos, Ticket>)/access tickets", """
                this.redirectRegularTickets(output, null); // Paper - rewrite chunk system
        """);
        source.replace("TicketStorage/setLoadingChunkUpdatedListener(TicketStorage.@Nullable ChunkUpdated)/use this", "        // Paper - rewrite chunk system\n");
        source.replace("TicketStorage/setSimulationChunkUpdatedListener(TicketStorage.@Nullable ChunkUpdated)/use this", "        // Paper - rewrite chunk system\n");
        source.replace("TicketStorage/hasTickets()/call isEmpty", """
                return ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.chunkMap.level).moonrise$getChunkTaskScheduler().chunkHolderManager.hasTickets(); // Paper - rewrite chunk system
        """);
        source.replace("before TicketStorage/shouldKeepDimensionActive()/call values", "tail TicketStorage/shouldKeepDimensionActive()", """
                // Paper start - rewrite chunk system
                final ca.spottedleaf.concurrentutil.map.concurrent.longs.ConcurrentChainedLong2LongHashTable ticketCounters = ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.chunkMap.level).moonrise$getChunkTaskScheduler().chunkHolderManager
                    .getTicketCounters(ca.spottedleaf.moonrise.patches.chunk_system.ticket.ChunkSystemTicketType.COUNTER_TYPE_KEEP_DIMENSION_ACTIVE);
                return ticketCounters != null && !ticketCounters.isEmpty();
                // Paper end - rewrite chunk system
        """);
        source.replace("TicketStorage/getTickets(long)/call of", """
                // Paper start - rewrite chunk system
                return ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.chunkMap.level).moonrise$getChunkTaskScheduler().chunkHolderManager
                    .getTicketsAt(ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkX(key), ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkZ(key));
                // Paper end - rewrite chunk system
        """);
        source.replace("TicketStorage/getOrCreateTickets(long)/call computeIfAbsent", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("before TicketStorage/addTicket(long, Ticket)/call getOrCreateTickets", "after TicketStorage/addTicket(long, Ticket)/if [5/5]", """
                // Paper start - rewrite chunk system
                final boolean ret = ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.chunkMap.level).moonrise$getChunkTaskScheduler().chunkHolderManager
                    .addTicketAtLevel(ticket.getType(), key, ticket.getTicketLevel(), ((ca.spottedleaf.moonrise.patches.chunk_system.ticket.ChunkSystemTicket<?>)ticket).moonrise$getIdentifier());
        """);
        source.replace("TicketStorage/addTicket(long, Ticket)/return [2/2]", """

                return ret;
                // Paper end - rewrite chunk system
        """);
        source.replace("TicketStorage/isTicketSameTypeAndLevel(Ticket, Ticket)/call getType", """
                return t.getType() == ticket.getType() && t.getTicketLevel() == ticket.getTicketLevel() && java.util.Objects.equals(t.getIdentifier(), ticket.getIdentifier()); // Paper - add identifier
        """);
        source.replace("before TicketStorage/removeTicket(long, Ticket)/call get", "after TicketStorage/removeTicket(long, Ticket)/if [4/8]", """
                // Paper start - rewrite chunk system
                final boolean ret = ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.chunkMap.level).moonrise$getChunkTaskScheduler().chunkHolderManager
                    .removeTicketAtLevel(ticket.getType(), key, ticket.getTicketLevel(), ((ca.spottedleaf.moonrise.patches.chunk_system.ticket.ChunkSystemTicket<?>)ticket).moonrise$getIdentifier());
        """);
        source.replace("before TicketStorage/removeTicket(long, Ticket)/call isEmpty", "after TicketStorage/removeTicket(long, Ticket)/call remove [2/2]", """
                if (ret) {
                    this.setDirty();
        """);
        source.replace("before TicketStorage/removeTicket(long, Ticket)/call doesSimulate", "tail TicketStorage/removeTicket(long, Ticket)", """
                return ret;
                // Paper end - rewrite chunk system
        """);
        source.replace("TicketStorage/updateForcedChunks()/call equals", "        throw new UnsupportedOperationException(); // Paper - rewrite chunk system\n");
        source.replace("TicketStorage/purgeStaleTickets(ChunkMap)/call removeTicketIf", """
                ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)chunkMap.level).moonrise$getChunkTaskScheduler().chunkHolderManager.tick(); // Paper - rewrite chunk system
        """);
        source.replace("TicketStorage/deactivateTicketsOnClosing()/call getType", "        // Paper - rewrite chunk system\n");
        source.replace("before TicketStorage/removeTicketIf(TicketStorage.TicketPredicate, Long2ObjectOpenHashMap<List<Ticket>>)/call fastIterator", "tail TicketStorage/removeTicketIf(TicketStorage.TicketPredicate, Long2ObjectOpenHashMap<List<Ticket>>)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("before TicketStorage/replaceTicketLevelOfType(int, TicketType)/affectedTickets", "tail TicketStorage/replaceTicketLevelOfType(int, TicketType)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("before TicketStorage/getForceLoadedChunks()/use this", "after TicketStorage/getAllChunksWithTicketThat(Predicate<Ticket>)/chunks", """
                // Paper start - rewrite chunk system
                final ca.spottedleaf.concurrentutil.map.concurrent.longs.ConcurrentChainedLong2LongHashTable forced = ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.chunkMap.level).moonrise$getChunkTaskScheduler()
                    .chunkHolderManager.getTicketCounters(ca.spottedleaf.moonrise.patches.chunk_system.ticket.ChunkSystemTicketType.COUNTER_TYPE_FORCED);
        """);
        source.replace("before TicketStorage/getAllChunksWithTicketThat(Predicate<Ticket>)/call fastIterable", "after TicketStorage/getAllChunksWithTicketThat(Predicate<Ticket>)/enhanced_for_loop [2/2]", """
                if (forced == null) {
                    return new it.unimi.dsi.fastutil.longs.LongLinkedOpenHashSet();
        """);
        source.replace("TicketStorage/getAllChunksWithTicketThat(Predicate<Ticket>)/return", """
               // note: important to presize correctly using size/loadfactor to avoid awful write performance
               //       think: iteration over our map has the same hash strategy, and if ret is not sized
               //       correctly then every (ret.table.length) may collide. During resize, open hashed tables
               //       (like LongLinkedOpenHashSet) must reinsert - leading to O(n^2) to copy IF we do not initially
               //       size correctly
               final it.unimi.dsi.fastutil.longs.LongLinkedOpenHashSet ret = new it.unimi.dsi.fastutil.longs.LongLinkedOpenHashSet(forced.size(), forced.getLoadFactor());
               for (final java.util.PrimitiveIterator.OfLong iterator = forced.keyIterator(); iterator.hasNext();) {
                   ret.add(iterator.nextLong());
               }
               return ret;
                // Paper end - rewrite chunk system
            }

            private LongSet getAllChunksWithTicketThat(final Predicate<Ticket> ticketCheck) {
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.insert("after TicketStorage/TicketPredicate", """

            // Paper start
            public boolean addPluginRegionTicket(final ChunkPos pos, final org.bukkit.plugin.Plugin value) {
                // Keep inline with force loading
                return addTicket(pos.pack(), new Ticket(TicketType.PLUGIN_TICKET, ChunkMap.FORCED_TICKET_LEVEL, value));
            }

            public boolean removePluginRegionTicket(final ChunkPos pos, final org.bukkit.plugin.Plugin value) {
                // Keep inline with force loading
                return removeTicket(pos.pack(), new Ticket(TicketType.PLUGIN_TICKET, ChunkMap.FORCED_TICKET_LEVEL, value));
            }

            public void removeAllPluginRegionTickets(TicketType ticketType, int ticketLevel, org.bukkit.plugin.Plugin ticketIdentifier) {
                this.chunkMap.level.moonrise$getChunkTaskScheduler().chunkHolderManager.removeAllTicketsFor(ticketType, ticketLevel, ticketIdentifier); // Paper - rewrite chunk system
            }
            // Paper end
        """);
    }
}
