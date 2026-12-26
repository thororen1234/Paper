package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TickNextTickData implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head TickNextTickData", "before TickNextTickData/type", """
            private static final java.util.concurrent.atomic.AtomicLong COUNTER = new java.util.concurrent.atomic.AtomicLong(); // Paper - async chunk loading
        """);
        source.replace("TickNextTickData/c", """
            private final long c; @Deprecated public final long getId() { return this.c; } // Paper - OBFHELPER
            private final int hash; // Paper
            public int tickState; // Paper
        """);
        source.replace("head TickNextTickData/<init>(BlockPos, T, long, TickPriority)", "after TickNextTickData/<init>(BlockPos, T, long, TickPriority)/type_cast", """
                this.c =  (TickNextTickData.COUNTER.getAndIncrement()); // Paper - async chunk loading
        """);
        source.insert("tail TickNextTickData/<init>(BlockPos, T, long, TickPriority)", """
                this.hash = this.computeHash(); // Paper
        """);
        source.insert("head TickNextTickData/hashCode()/block", """
                // Paper start - optimize hashcode
                return this.hash;
            }
            public final int computeHash() {
                // Paper end - optimize hashcode
        """);
        source.replace("head TickNextTickData/createTimeComparator()", "tail TickNextTickData/createTimeComparator()", """
                // Paper start - let's not use more functional code for no reason.
                return (Comparator) (Comparator<TickNextTickData>) (TickNextTickData nextticklistentry, TickNextTickData nextticklistentry1) -> {
                    int i = Long.compare(nextticklistentry.triggerTick, nextticklistentry1.triggerTick);

                    if (i != 0) {
                        return i;
                    } else {
                        i = nextticklistentry.priority.compareTo(nextticklistentry1.priority);
                        return i != 0 ? i : Long.compare(nextticklistentry.getId(), nextticklistentry1.getId());
                    }
                };
                // Paper end - let's not use more functional code for no reason.
        """);
    }
}
