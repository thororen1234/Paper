package io.papermc.paper.transforms.net.minecraft;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Util implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Util/use makeExecutor", """
            private static final TracingExecutor BACKGROUND_EXECUTOR = makeExecutor("Main", -1); // Paper - Perf: add priority
        """);
        source.insert("before Util/DOWNLOAD_POOL", """
            public static final TracingExecutor DIMENSION_DATA_IO_POOL = makeExtraIoExecutor("Dimension-Data-IO-Worker-"); // Paper - Separate dimension data IO pool
        """);
        source.insert("before Util/use Locale", """
            // Paper start - don't submit BLOCKING PROFILE LOOKUPS to the world gen thread
            public static final ExecutorService PROFILE_EXECUTOR = Executors.newFixedThreadPool(2, new java.util.concurrent.ThreadFactory() {

                private final AtomicInteger count = new AtomicInteger();

                @Override
                public Thread newThread(Runnable run) {
                    Thread ret = new Thread(run);
                    ret.setName("Profile Lookup Executor #" + this.count.getAndIncrement());
                    ret.setUncaughtExceptionHandler((Thread thread, Throwable throwable) -> {
                        LOGGER.error("Uncaught exception in thread " + thread.getName(), throwable);
                    });
                    return ret;
                }
            });
            // Paper end - don't submit BLOCKING PROFILE LOOKUPS to the world gen thread
        """);
        source.insert("before Util/block", """
            public static final double COLLISION_EPSILON = 1.0E-7; // Paper - Check distance in entity interactions
        """);
        source.replace("head Util/getNanos()", "tail Util/getNanos()", """
                return System.nanoTime(); // Paper
        """);
        source.replace("before Util/makeExecutor(String)", "after Util/makeExecutor(String)/i", """
            private static TracingExecutor makeExecutor(String s, final int priorityModifier) { // Paper - Perf: add priority
                // Paper start - Perf: use simpler thread pool that allows 1 thread and reduce worldgen thread worker count for low core count CPUs
                int cpus = Runtime.getRuntime().availableProcessors() / 2;
                int i;
                if (cpus <= 4) {
                    i = cpus <= 2 ? 1 : 2;
                } else if (cpus <= 8) {
                    // [5, 8]
                    i = Math.max(3, cpus - 2);
                } else {
                    i = cpus * 2 / 3;
                }
                i = Math.min(8, i);
                i = Integer.getInteger("Paper.WorkerThreadCount", i);

        """);
        source.replace("before Util/makeExecutor(String)/atomicInteger", "after Util/makeExecutor(String)/plus", """
                    executorService = Executors.newFixedThreadPool(i, target -> new io.papermc.paper.util.ServerWorkerThread(target, s, priorityModifier));
                }
                /*      final String string2 = "Worker-" + name + "-" + atomicInteger.getAndIncrement();
        """);
        source.replace("after Util/makeExecutor(String)/use Util", "after Util/makeExecutor(String)/if", """
                }*/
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
        source.replace("Util/makeEnumMap(Class<K>, Function<K, V>)/enum_", """
                for (K enum_ : enumClass.getEnumConstants()) { // Paper - decompile error
        """);
        source.replace("head Util/OS/openUri(URI)", "tail Util/OS/openUri(URI)", """
                    throw new IllegalStateException("This method is not useful on dedicated servers."); // Paper - Fix warnings on build by removing client-only code
        """);
    }
}
