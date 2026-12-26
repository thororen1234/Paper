package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SystemUtils implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before SystemUtils/a(IBlockState<T>, Object)", "tail SystemUtils/a(IBlockState<T>, Object)", """
            public static <T extends Comparable<T>> String a(IBlockState<T> iblockstate, T object) {
                return iblockstate.a(object); // Paper - decompile fix
        """);
        source.replace("head SystemUtils/getMonotonicNanos()", "tail SystemUtils/getMonotonicNanos()", """
                return System.nanoTime(); // Paper
        """);
        source.replace("after SystemUtils/a(FutureTask<V>, Logger)/executionexception", "before SystemUtils/a(FutureTask<V>, Logger)/interruptedexception", """
                    logger.fatal("Error executing task", executionexception.getCause() != null ? executionexception.getCause() : executionexception); // Paper
        """);
        source.replace("before SystemUtils/b(Iterable<T>, T)/object", "after SystemUtils/b(Iterable<T>, T)/object1", """
                T object; // Paper - decompile fix
                T object1; // Paper - decompile fix
        """);
        source.replace("head SystemUtils/g()", "tail SystemUtils/g()", """
                return (Strategy<K>) IdentityHashingStrategy.INSTANCE; // Paper - decompile fix
        """);
    }
}
