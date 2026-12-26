package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NextTickListEntry implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before NextTickListEntry/d", "after NextTickListEntry/f", """
            private static final java.util.concurrent.atomic.AtomicLong COUNTER = new java.util.concurrent.atomic.AtomicLong(); // Paper - async chunk loading
            private final T e; public final T getData() { return this.e; } // Paper - OBFHELPER
            public final BlockPosition a; public final BlockPosition getPosition() { return this.a; } // Paper - OBFHELPER
            public final long b; public final long getTargetTick() { return this.b; } // Paper - OBFHELPER
            public final TickListPriority c; public final TickListPriority getPriority() { return this.c; } // Paper - OBFHELPER
            private final long f; public final long getId() { return this.f; } // Paper - OBFHELPER
            private final int hash; // Paper
            public int tickState; // Paper
        """);
        source.replace("head NextTickListEntry/<init>(BlockPosition, T, long, TickListPriority)", "after NextTickListEntry/<init>(BlockPosition, T, long, TickListPriority)/type_cast", """
                this.f = (long) (NextTickListEntry.COUNTER.getAndIncrement()); // Paper - async chunk loading
        """);
        source.insert("tail NextTickListEntry/<init>(BlockPosition, T, long, TickListPriority)", """
                this.hash = this.computeHash(); // Paper
        """);
        source.insert("before NextTickListEntry/hashCode()", """
            // Paper start - optimize hashcode
            @Override
        """);
        source.insert("head NextTickListEntry/hashCode()", """
                return this.hash;
            }
            public final int computeHash() {
                // Paper end - optimize hashcode
        """);
        source.replace("before NextTickListEntry/a()", "tail NextTickListEntry/a()", """
            // Paper start - let's not use more functional code for no reason.
            public static <T> Comparator<Object> comparator() { return NextTickListEntry.a(); } // Paper - OBFHELPER
            public static <T> Comparator<Object> a() {
                return (Comparator)(Comparator<NextTickListEntry>)(NextTickListEntry nextticklistentry, NextTickListEntry nextticklistentry1) -> {
                    int i = Long.compare(nextticklistentry.getTargetTick(), nextticklistentry1.getTargetTick());

                    if (i != 0) {
                        return i;
                    } else {
                        i = nextticklistentry.getPriority().compareTo(nextticklistentry1.getPriority());
                        return i != 0 ? i : Long.compare(nextticklistentry.getId(), nextticklistentry1.getId());
                    }
                };
        """);
        source.insert("after NextTickListEntry/a()", """
            // Paper end - let's not use more functional code for no reason.
        """);
    }
}
