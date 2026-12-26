package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SystemUtils implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before SystemUtils/a(IBlockState<T>, Object)", "tail SystemUtils/a(IBlockState<T>, Object)", """
            public static <T extends Comparable<T>> String a(IBlockState<T> iblockstate, T object) { // Paper - decompile fix
                return iblockstate.a(object); // Paper - decompile fix
        """);
        source.replace("head SystemUtils/getMonotonicNanos()", "tail SystemUtils/getMonotonicNanos()", """
                return System.nanoTime(); // Paper
        """);
        source.replace("head SystemUtils/k()", "after SystemUtils/k()/object", """
                // Paper start - use simpler thread pool that allows 1 thread
                int i = Math.min(8, Math.max(Runtime.getRuntime().availableProcessors() - 2, 1));
                i = Integer.getInteger("Paper.WorkerThreadCount", i);
                ExecutorService object;
        """);
        source.replace("before SystemUtils/k()/forkjoinpool", "head SystemUtils/k()/anonymous", """
                    object = new java.util.concurrent.ThreadPoolExecutor(i, i,0L, TimeUnit.MILLISECONDS, new java.util.concurrent.LinkedBlockingQueue<Runnable>(), ServerWorkerThread::new);
                }
                /*
        """);
        source.replace("after SystemUtils/k()/boolean_literal", "after SystemUtils/k()/if [1/3]", """
                }*/ // Paper end
        """);
        source.insert("before SystemUtils/f()", """
            public static void shutdownServerThreadPool() { f(); } // Paper - OBFHELPER
        """);
        source.replace("before SystemUtils/b(Iterable<T>, T)/object", "after SystemUtils/b(Iterable<T>, T)/object1", """
                T object; // Paper - decompile fix
                T object1; // Paper - decompile fix
        """);
        source.replace("head SystemUtils/i()", "tail SystemUtils/i()", """
                return (Strategy<K>) SystemUtils.IdentityHashingStrategy.INSTANCE; // Paper - decompile fix
        """);
        source.replace("before SystemUtils/b(List<? extends CompletableFuture<? extends V>>)/call add", "before SystemUtils/b(List<? extends CompletableFuture<? extends V>>)/object", """
                    list1.add(null); // Paper - decompile fix
        """);
    }
}
