package io.papermc.paper.transforms.net.minecraft;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Util implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before Util/call makeExecutor", "before Util/IO_POOL", """
            private static final ExecutorService BACKGROUND_EXECUTOR = makeExecutor("Main", -1); // Paper - Perf: add priority
        """);
        source.insert("after Util/DOWNLOAD_POOL", """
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
        source.insert("before Util/block",
        //? if >= 1.21.1 {
            """
            public static final double COLLISION_EPSILON = 1.0E-7; // Paper - Check distance in entity interactions
        """);
        //?} else {
        /*    """
            public static final double COLLISION_EPSILON = 1.0E-7; // Paper - Improve boat collision performance
        """);
        *///?}
        source.replace("head Util/getNanos()", "tail Util/getNanos()", """
                return System.nanoTime(); // Paper
        """);
        source.replace("before Util/makeExecutor(String)", "after Util/makeExecutor(String)/i", """
            private static ExecutorService makeExecutor(String s, int priorityModifier) { // Paper - Perf: add priority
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
        source.replace("before Util/makeExecutor(String)/atomicInteger", "head Util/makeExecutor(String)/anonymous", """
                    executorService = new java.util.concurrent.ThreadPoolExecutor(i, i,0L, TimeUnit.MILLISECONDS, new java.util.concurrent.LinkedBlockingQueue<>(), target -> new io.papermc.paper.util.ServerWorkerThread(target, s, priorityModifier));
                }
                /*
        """);
        source.insert("after Util/makeExecutor(String)/if", """
                }*/ // Paper end - Perf: use simpler thread pool
        """);
        source.replace(
            //? if >= 1.21.1 {
            "head Util/OS/openUri(URI)", "tail Util/OS/openUri(URI)",
            //?} else {
            /*"head Util/OS/openUrl(URL)", "tail Util/OS/openUrl(URL)",
            *///?}
            """
                    throw new IllegalStateException("This method is not useful on dedicated servers."); // Paper - Fix warnings on build by removing client-only code
        """);
    }
}
