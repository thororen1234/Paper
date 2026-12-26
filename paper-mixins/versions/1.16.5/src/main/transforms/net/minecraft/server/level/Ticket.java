package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Ticket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after Ticket/b", "after Ticket/d", """
            public final T identifier; public final T getObjectReason() { return this.identifier; } // Paper - OBFHELPER
            private long d; public final long getCreationTick() { return this.d; } // Paper - OBFHELPER
            public int priority = 0; // Paper
            public long delayUnloadBy; // Paper
        """);
        source.insert("tail Ticket/<init>(TicketType<T>, int, T)", """
                this.delayUnloadBy = tickettype.loadPeriod; // Paper
        """);
        source.replace("Ticket/compareTo(Ticket<?>)/call a", """
                    return j != 0 ? j : this.a.a().compare(this.identifier, (T)ticket.identifier); // Paper - decompile fix
        """);
        source.insert("before Ticket/b()", """
            public final int getTicketLevel() { return this.b(); } // Paper - OBFHELPER
        """);
        source.insert("before Ticket/a(long)", """
            public final void setCurrentTick(long i) { this.a(i); } // Paper - OBFHELPER
        """);
        source.replace("head Ticket/b(long)", "after Ticket/b(long)/j", """
                long j = delayUnloadBy; // Paper
        """);
    }
}
