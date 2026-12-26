package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Ticket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.21.3 {
            "before Ticket", "after Ticket/use Ticket",
            //?} else {
            /*"before Ticket", "head Ticket",
            *///?}
            """
        public final class Ticket<T> implements Comparable<Ticket<?>>, ca.spottedleaf.moonrise.patches.chunk_system.ticket.ChunkSystemTicket<T> { // Paper - rewrite chunk system
        """);
        source.replace(
            //? if >= 1.21.3 {
            "Ticket/createdTick",
            //?} else {
            /*"after Ticket/key", "after Ticket/createdTick",
            *///?}
            """
            // Paper start - rewrite chunk system
            private long removeDelay;
        """);
        source.replace(
            //? if >= 1.21.3 {
            "before Ticket/<init>(TicketType<T>, int, T)", "after Ticket/<init>(TicketType<T>, int, T)/type",
            //?} else {
            /*"before Ticket/<init>(TicketType<T>, int, T)", "head Ticket/<init>(TicketType<T>, int, T)",
            *///?}
            """
            @Override
            public final long moonrise$getRemoveDelay() {
                return this.removeDelay;
            }

            @Override
            public final void moonrise$setRemoveDelay(final long removeDelay) {
                this.removeDelay = removeDelay;
            }
            // Paper end - rewerite chunk system

            public Ticket(TicketType<T> type, int level, T argument) { // Paper - public
        """);
        source.replace("head Ticket/toString()/block", "tail Ticket/toString()", """
                return "Ticket[" + this.type + " " + this.ticketLevel + " (" + this.key + ")] to die in " + this.removeDelay; // Paper - rewrite chunk system
        """);
        source.replace("head Ticket/setCreatedTick(long)", "tail Ticket/setCreatedTick(long)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head Ticket/timedOut(long)", "tail Ticket/timedOut(long)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
    }
}
