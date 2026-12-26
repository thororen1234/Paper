package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Ticket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after Ticket/createdTick", """
            public long delayUnloadBy; // Paper
            public int priority; // Paper - Chunk priority
        """);
        source.insert("tail Ticket/<init>(TicketType<T>, int, T)", """
                this.delayUnloadBy = type.timeout; // Paper
        """);
        source.replace("after Ticket/compareTo(Ticket<?>)/j", "after Ticket/compareTo(Ticket<?>)/call getComparator", """
                    return j != 0 ? j : this.type.getComparator().compare(this.key, (T)ticket.key); // Paper - decompile fix
        """);
        source.replace("head Ticket/timedOut(long)", "after Ticket/timedOut(long)/l", """
                long l = delayUnloadBy; // Paper
        """);
    }
}
