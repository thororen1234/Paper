package io.papermc.paper.transforms.net.minecraft;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SystemUtils implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access server", """
        import net.minecraft.server.ServerWorkerThread;
        """);
        source.replace("after SystemUtils/c", "after SystemUtils/e", """
            private static final ExecutorService d = a("Bootstrap", -2); // Paper - add -2 priority
            private static final ExecutorService e = a("Main", -1); // Paper - add -1 priority
        """);
        source.replace("after SystemUtils/a", "after SystemUtils/b", """
            public static final UUID b = new UUID(0L, 0L); public static final UUID getNullUUID() {return b;} // Paper OBFHELPER
        """);
        source.replace("before SystemUtils/a(IBlockState<T>, Object)", "tail SystemUtils/a(IBlockState<T>, Object)", """
            public static <T extends Comparable<T>> String a(IBlockState<T> iblockstate, T object) { // Paper - decompile fix
                return iblockstate.a(object); // Paper - decompile fix
        """);
        source.replace("head SystemUtils/getMonotonicNanos()", "tail SystemUtils/getMonotonicNanos()", """
                return System.nanoTime(); // Paper
        """);
        source.replace("before SystemUtils/a(String)", "after SystemUtils/a(String)/object", """
            private static ExecutorService a(String s, int priorityModifier) { // Paper - add priority
                // Paper start - use simpler thread pool that allows 1 thread
                int i = Math.min(8, Math.max(Runtime.getRuntime().availableProcessors() - 2, 1));
                i = Integer.getInteger("Paper.WorkerThreadCount", i);
                ExecutorService object;
        """);
        source.replace("before SystemUtils/a(String)/forkjoinpool", "head SystemUtils/a(String)/anonymous", """
                    object = new java.util.concurrent.ThreadPoolExecutor(i, i,0L, TimeUnit.MILLISECONDS, new java.util.concurrent.LinkedBlockingQueue<Runnable>(), target -> new ServerWorkerThread(target, s, priorityModifier));
                }
                /*
        """);
        source.insert("after SystemUtils/a(String)/if", """
                }*/ // Paper end
        """);
        source.insert("before SystemUtils/h()", """
            public static void shutdownServerThreadPool() { h(); } // Paper - OBFHELPER
        """);
        source.insert("before SystemUtils/a(Thread, Throwable)", """
            public static void onThreadError(Thread thread, Throwable throwable) { a(thread, throwable); } // Paper - OBFHELPER
        """);
        source.replace("before SystemUtils/b(Iterable<T>, T)/object", "after SystemUtils/b(Iterable<T>, T)/object1", """
                T object; // Paper - decompile fix
                T object1; // Paper - decompile fix
        """);
        source.insert("before SystemUtils/a(T, Consumer<T>)", """
            public static <T> T peek(T t0, Consumer<T> consumer) { return a(t0, consumer); } // Paper - OBFHELPER
        """);
        source.replace("head SystemUtils/k()", "tail SystemUtils/k()", """
                return (Strategy<K>) SystemUtils.IdentityHashingStrategy.INSTANCE; // Paper - decompile fix
        """);
        source.replace("before SystemUtils/b(List<? extends CompletableFuture<? extends V>>)/call add", "before SystemUtils/b(List<? extends CompletableFuture<? extends V>>)/object", """
                    list1.add(null); // Paper - decompile fix
        """);
    }
}
