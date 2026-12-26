package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Ticket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after Ticket/key", "after Ticket/createdTick", """
            // Paper start - rewrite chunk system
            public final long removalTick;
        """);
        source.replace("before Ticket/<init>(TicketType<T>, int, T)", "head Ticket/<init>(TicketType<T>, int, T)", """
            public Ticket(TicketType<T> type, int level, T argument, long removalTick) {
                this.removalTick = removalTick;
                // Paper end - rewrite chunk system
        """);
        source.replace("after Ticket/compareTo(Ticket<?>)/j", "after Ticket/compareTo(Ticket<?>)/call getComparator", """
                    return j != 0 ? j : this.type.getComparator().compare(this.key, (T)ticket.key); // Paper - decompile fix
        """);
        source.replace("head Ticket/toString()/block", "tail Ticket/toString()", """
                return "Ticket[" + this.type + " " + this.ticketLevel + " (" + this.key + ")] to die on " + this.removalTick; // Paper - rewrite chunk system
        """);
        source.replace("head Ticket/setCreatedTick(long)", "tail Ticket/setCreatedTick(long)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head Ticket/timedOut(long)", "tail Ticket/timedOut(long)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
    }
}
