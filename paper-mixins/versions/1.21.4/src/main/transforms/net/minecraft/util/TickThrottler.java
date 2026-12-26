package io.papermc.paper.transforms.net.minecraft.util;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TickThrottler implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("TickThrottler/count", """
            private final java.util.concurrent.atomic.AtomicInteger count = new java.util.concurrent.atomic.AtomicInteger(); // CraftBukkit - multithreaded field
        """);
        source.replace("head TickThrottler/increment()", "tail TickThrottler/increment()", """
                this.count.addAndGet(this.incrementStep); // CraftBukkit - use thread-safe field access instead
        """);
        source.insert("head TickThrottler/tick()", """
                // CraftBukkit start
                for (int val; (val = this.count.get()) > 0 && !this.count.compareAndSet(val, val - 1); ) ;
                /* Use thread-safe field access instead
        """);
        source.insert("tail TickThrottler/tick()", """
                */
                // CraftBukkit end
        """);
        source.replace("head TickThrottler/isUnderThreshold()", "tail TickThrottler/isUnderThreshold()", """
                // CraftBukkit start - use thread-safe field access instead
                return this.count.get() < this.threshold;
            }

            public boolean isIncrementAndUnderThreshold() {
                return this.isIncrementAndUnderThreshold(this.incrementStep, this.threshold);
            }

            public boolean isIncrementAndUnderThreshold(int incrementStep, int threshold) {
                return this.count.addAndGet(incrementStep) < threshold;
                // CraftBukkit end
        """);
    }
}
