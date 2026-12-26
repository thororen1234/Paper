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
        source.replace("head SystemUtils/k()", "after SystemUtils/k()/i", """
                int i = Math.min(6, Math.max(Runtime.getRuntime().availableProcessors() - 2, 2)); // Paper - use more reasonable default - 2 is hard minimum to avoid using unlimited threads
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
