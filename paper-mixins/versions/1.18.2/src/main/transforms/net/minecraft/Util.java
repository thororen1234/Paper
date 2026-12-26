package io.papermc.paper.transforms.net.minecraft;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Util implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after access spi", "after access AccessController", "");
        source.replace("after Util/WORKER_COUNT", "before Util/IO_POOL", """
            private static final ExecutorService BOOTSTRAP_EXECUTOR = makeExecutor("Bootstrap", -2); // Paper - add -2 priority
            private static final ExecutorService BACKGROUND_EXECUTOR = makeExecutor("Main", -1); // Paper - add -1 priority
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
        source.insert("before Util/message", """
            public static final double COLLISION_EPSILON = 1.0E-7; // Paper
        """);
        source.replace("head Util/getNanos()", "tail Util/getNanos()", """
                return System.nanoTime(); // Paper
        """);
        source.replace("before Util/makeExecutor(String)", "after Util/makeExecutor(String)/i", """
            private static ExecutorService makeExecutor(String s, int priorityModifier) { // Paper - add priority
                // Paper start - use simpler thread pool that allows 1 thread
                // Paper start - also try to avoid suffocating the system with the worldgen workers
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
                // Paper end - also try to avoid suffocating the system with the worldgen workers
                i = Integer.getInteger("Paper.WorkerThreadCount", i);
        """);
        source.insert("before Util/makeExecutor(String)/if", """

        """);
        source.replace("before Util/makeExecutor(String)/forkJoinPool", "head Util/makeExecutor(String)/anonymous", """
                    executorService = new java.util.concurrent.ThreadPoolExecutor(i, i,0L, TimeUnit.MILLISECONDS, new java.util.concurrent.LinkedBlockingQueue<Runnable>(), target -> new net.minecraft.server.ServerWorkerThread(target, s, priorityModifier));
                }
                /*
        """);
        source.insert("after Util/makeExecutor(String)/if", """
                }*/ // Paper end
        """);
        source.replace("head Util/identityStrategy()", "tail Util/identityStrategy()", """
                return (Hash.Strategy<K>) Util.IdentityStrategy.INSTANCE; // Paper - decompile fix
        """);
        source.replace("head Util/OS/openUrl(URL)", "after Util/OS/openUrl(URL)/try", """
                    throw new IllegalStateException("This method is not useful on dedicated servers."); // Paper
        """);
    }
}
