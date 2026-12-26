package io.papermc.paper.transforms.net.minecraft.util;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Util implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Util/call makeExecutor", """
            private static final TracingExecutor BACKGROUND_EXECUTOR = makeExecutor("Main", -1); // Paper - Perf: add priority
        """);
        source.replace("Util/DOWNLOAD_POOL", """
            public static final TracingExecutor DIMENSION_DATA_IO_POOL = makeExtraIoExecutor("Dimension-Data-IO-Worker-"); // Paper - Separate dimension data IO pool
            // Paper start - Limit download pool size
            private static final TracingExecutor DOWNLOAD_POOL = new TracingExecutor(Executors.newFixedThreadPool(4, new java.util.concurrent.ThreadFactory() {
                private final AtomicInteger count = new AtomicInteger();

                @Override
                public Thread newThread(Runnable run) {
                    Thread ret = new Thread(run);
                    ret.setDaemon(true);
                    ret.setName("Download-" + this.count.getAndIncrement());
                    ret.setUncaughtExceptionHandler((Thread thread, Throwable throwable) -> {
                        LOGGER.error("Uncaught exception in thread " + thread.getName(), throwable);
                    });
                    return ret;
                }
            }));
            // Paper end - Limit download pool size
        """);
        if (source.version().equals("26.3")) {
            source.insert("after Util/msg", "    public static final double COLLISION_EPSILON = 1.0E-7; // Paper - Check distance in entity interactions\n");
        } else {
            source.insert("after Util/call make", "    public static final double COLLISION_EPSILON = 1.0E-7; // Paper - Check distance in entity interactions\n");
        }
        source.replace("Util/getNanos()/call getAsLong", "        return System.nanoTime(); // Paper\n");
        source.replace("Util/makeExecutor(String)/name", """
            private static TracingExecutor makeExecutor(final String name, final int priorityModifier) { // Paper - Perf: add priority
        """);
        source.replace("Util/makeExecutor(String)/executor", """
                // Paper start - Perf: use simpler thread pool that allows 1 thread and reduce worldgen thread worker count for low core count CPUs
                final ExecutorService executor;
        """);
        source.insert("before Util/makeExecutor(String)/call setName", """
                        thread.setPriority(Thread.NORM_PRIORITY + priorityModifier); // Paper - Deprioritize over main
        """);
        source.replace("Util/makeExecutor(String)/member_reference", """
                    }, Util::onThreadException, true, 0, Integer.MAX_VALUE, 1, null, 365, TimeUnit.DAYS); // Paper - do not expire threads
        """);
        source.replace("Util/maxAllowedExecutorThreads()/call clamp", """
                // Paper start - Perf: use simpler thread pool that allows 1 thread and reduce worldgen thread worker count for low core count CPUs
                final int cpus = ca.spottedleaf.concurrentutil.numa.OSNuma.getNativeInstance().getTotalCores()  / 2;
                int maxExecutorThreads;
                if (cpus <= 4) {
                    maxExecutorThreads = cpus <= 2 ? 1 : 2;
                } else if (cpus <= 8) {
                    // [5, 8]
                    maxExecutorThreads = Math.max(3, cpus - 2);
                } else {
                    maxExecutorThreads = cpus * 2 / 3;
                }
                maxExecutorThreads = Math.min(8, maxExecutorThreads);
                return Integer.getInteger("Paper.WorkerThreadCount", maxExecutorThreads);
                // Paper end - Perf: use simpler thread pool that allows 1 thread and reduce worldgen thread worker count for low core count CPUs
        """);
        source.insert("before Util/throwAsRuntime(Throwable)", """
            // Paper start - Separate dimension data IO pool
            private static TracingExecutor makeExtraIoExecutor(String namePrefix) {
                AtomicInteger atomicInteger = new AtomicInteger(1);
                return new TracingExecutor(Executors.newFixedThreadPool(4, runnable -> {
                    Thread thread = new Thread(runnable);
                    String string2 = namePrefix + atomicInteger.getAndIncrement();
                    TracyClient.setThreadName(string2, namePrefix.hashCode());
                    thread.setName(string2);
                    thread.setDaemon(false);
                    thread.setUncaughtExceptionHandler(Util::onThreadException);
                    return thread;
                }));
            }
            // Paper end - Separate dimension data IO pool

        """);
    }
}
