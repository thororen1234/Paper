package io.papermc.paper.transforms.net.minecraft.world.level.saveddata;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SavedData implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before SavedData/save(File, HolderLookup.Provider)", """
            // Paper start - Write SavedData IO async - joining is evil, but we assume the old blocking behavior here just for safety
            @io.papermc.paper.annotation.DoNotUse
        """);
        source.insert("head SavedData/save(File, HolderLookup.Provider)", """
                save(file, registryLookup, null).join();
            }

            public java.util.concurrent.CompletableFuture<Void> save(File file, HolderLookup.Provider registryLookup, @org.jetbrains.annotations.Nullable java.util.concurrent.ExecutorService ioExecutor) {
                // Paper end - Write SavedData IO async
        """);
        source.insert("before SavedData/save(File, HolderLookup.Provider)/try", """
                    Runnable writeRunnable = () -> { // Paper - Write SavedData IO async
        """);
        source.insert("after SavedData/save(File, HolderLookup.Provider)/try", """
                    }; // Paper - Write SavedData IO async
        """);
        source.insert("after SavedData/save(File, HolderLookup.Provider)/call setDirty", """
                    // Paper start - Write SavedData IO async
                    if (ioExecutor == null) {
                        return java.util.concurrent.CompletableFuture.runAsync(writeRunnable); // No executor, just use common pool
                    }
                    return java.util.concurrent.CompletableFuture.runAsync(writeRunnable, ioExecutor);
        """);
        source.insert("tail SavedData/save(File, HolderLookup.Provider)", """
                return java.util.concurrent.CompletableFuture.completedFuture(null);
                // Paper end - Write SavedData IO async
        """);
    }
}
