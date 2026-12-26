package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Ticket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after Ticket/b", "after Ticket/d", """
            public final T identifier; public final T getObjectReason() { return this.identifier; } // Paper - OBFHELPER
            private final long d; public final long getCreationTick() { return this.d; } // Paper - OBFHELPER
        """);
        source.replace("Ticket/compareTo(Ticket<?>)/call a", """
                    return j != 0 ? j : this.a.a().compare(this.identifier, (T)ticket.identifier); // Paper - decompile fix
        """);
        source.insert("before Ticket/b()", """
            public final int getTicketLevel() { return this.b(); } // Paper - OBFHELPER
        """);
    }
}
