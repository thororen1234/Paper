package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SchedulerBatch implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after SchedulerBatch/d", """
            private final java.util.concurrent.locks.ReentrantLock lock = new java.util.concurrent.locks.ReentrantLock(true); // Paper
        """);
        source.insert("before SchedulerBatch/b()", """
            public void startBatch() { b(); } // Paper - OBFHELPER
        """);
        source.replace("head SchedulerBatch/b()", "before SchedulerBatch/b()/throw", """
                lock.lock(); // Paper
                if (false && this.c) { // Paper
        """);
        source.insert("before SchedulerBatch/a(K)", """
            public CompletableFuture<R> add(K k0) { return a(k0); } // Paper - OBFHELPER
        """);
        source.insert("before SchedulerBatch/c()", """
            public CompletableFuture<R> executeBatch() { return c(); } // Paper - OBFHELPER
        """);
        source.replace("head SchedulerBatch/c()", "before SchedulerBatch/c()/throw", """
                // Paper start
                if (!lock.isHeldByCurrentThread()) {
                    throw new IllegalStateException("Current thread does not hold the write lock");
                }
                try {// Paper end
                if (false && !this.c) { // Paper
        """);
        source.insert("tail SchedulerBatch/c()", """
                } finally { lock.unlock(); } // Paper
        """);
    }
}
