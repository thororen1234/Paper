package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NextTickListEntry implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("NextTickListEntry/d", """
            private static final java.util.concurrent.atomic.AtomicLong COUNTER = new java.util.concurrent.atomic.AtomicLong(); // Paper - async chunk loading
        """);
        source.replace("head NextTickListEntry/<init>(BlockPosition, T, long, TickListPriority)", "after NextTickListEntry/<init>(BlockPosition, T, long, TickListPriority)/type_cast", """
                this.f = (long) (NextTickListEntry.COUNTER.getAndIncrement()); // Paper - async chunk loading
        """);
    }
}
