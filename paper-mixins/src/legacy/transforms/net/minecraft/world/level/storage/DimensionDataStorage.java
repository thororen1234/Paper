package io.papermc.paper.transforms.net.minecraft.world.level.storage;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DimensionDataStorage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before DimensionDataStorage", "head DimensionDataStorage", """
        public class DimensionDataStorage implements java.io.Closeable { // Paper - Write SavedData IO async
        """);
        source.insert("after DimensionDataStorage/dataFolder", """
            protected final java.util.concurrent.ExecutorService ioExecutor; // Paper - Write SavedData IO async
        """);
        //? if >= 1.20.6 {
        source.insert("tail DimensionDataStorage/<init>(File, DataFixer, HolderLookup.Provider)", """
                this.ioExecutor = java.util.concurrent.Executors.newSingleThreadExecutor(new com.google.common.util.concurrent.ThreadFactoryBuilder().setNameFormat("DimensionDataIO - " + dataFolder.getParent() + " - %d").setDaemon(true).build()); // Paper - Write SavedData IO async
        """);
        //?} else {
        /*source.insert("tail DimensionDataStorage/<init>(File, DataFixer)", """
                String worldFolder = dataFolder.getParent(); // Paper - Write SavedData IO async
                this.ioExecutor = java.util.concurrent.Executors.newSingleThreadExecutor(new com.google.common.util.concurrent.ThreadFactoryBuilder().setNameFormat("DimensionDataIO - " + worldFolder + " - %d").setDaemon(true).build()); // Paper - Write SavedData IO async
        """);
        *///?}
        source.replace("before DimensionDataStorage/save()", "head DimensionDataStorage/save()", """
            // Paper start - Write SavedData IO async
            @Override
            public void close() throws IOException {
                save(false);
                this.ioExecutor.shutdown();
            }
            // Paper end - Write SavedData IO async

            public void save(boolean async) { // Paper - Write SavedData IO async
        """);
        source.replace("DimensionDataStorage/save()/call save",
        //? if >= 1.20.6 {
            """
                        // Paper start - Write SavedData IO async
                        final java.util.concurrent.CompletableFuture<Void> save = state.save(this.getDataFile(id), this.registries, this.ioExecutor);
                        if (!async) {
                            save.join();
                        }
                        // Paper end - Write SavedData IO async
        """);
        //?} else {
        /*    """
                        // Paper start - Write SavedData IO async
                        final java.util.concurrent.CompletableFuture<Void> save = state.save(this.getDataFile(id), ioExecutor);
                        if (!async) {
                            save.join();
                        }
                        // Paper end - Write SavedData IO async
        """);
        *///?}
    }
}
