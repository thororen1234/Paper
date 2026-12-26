package io.papermc.paper.transforms.net.minecraft.util;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TickThrottler implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("TickThrottler/count", """
            private final java.util.concurrent.atomic.AtomicInteger count = new java.util.concurrent.atomic.AtomicInteger(); // CraftBukkit - multithreaded field
        """);
        source.replace("TickThrottler/increment()/plus", "        this.count.addAndGet(this.incrementStep); // CraftBukkit - use thread-safe field access instead\n");
        source.insert("before TickThrottler/tick()/greater_than", """
                // CraftBukkit start
                for (int val; (val = this.count.get()) > 0 && !this.count.compareAndSet(val, val - 1); ) ;
                /* Use thread-safe field access instead
        """);
        source.insert("after TickThrottler/tick()/if", """
                */
                // CraftBukkit end
        """);
        source.replace("TickThrottler/isUnderThreshold()/less_than", """
                // CraftBukkit start - use thread-safe field access instead
                return this.threshold <= 0 || this.count.get() < this.threshold;
            }

            public boolean isIncrementAndUnderThreshold() {
                return this.isIncrementAndUnderThreshold(this.incrementStep, this.threshold);
            }

            public boolean isIncrementAndUnderThreshold(int incrementStep, int threshold) {
                return threshold <= 0 || this.count.addAndGet(incrementStep) < threshold;
                // CraftBukkit end
        """);
    }
}
