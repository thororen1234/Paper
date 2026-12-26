package io.papermc.paper.transforms.net.minecraft.world.level.chunk.storage;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SectionStorage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access io", """
        import java.nio.file.Path;
        """);
        source.replace("before SectionStorage", "head SectionStorage", """
        public class SectionStorage<R> extends RegionFileStorage implements AutoCloseable { // Paper - nuke IOWorker
        """);
        source.replace("after SectionStorage/SECTIONS_TAG", "before SectionStorage/storage", """
            // Paper - remove mojang I/O thread
        """);
        source.replace("after SectionStorage/factory", "after SectionStorage/registryAccess", """
            public final RegistryAccess registryAccess; // Paper - rewrite chunk system - public
        """);
        source.insert("head SectionStorage/<init>(SimpleRegionStorage, Function<Runnable, Codec<R>>, Function<Runnable, R>, RegistryAccess, LevelHeightAccessor)", """
                // Paper start
                RegionStorageInfo regionStorageInfo,
                Path path,
                boolean dsync,
                // Paper end
        """);
        source.replace("head SectionStorage/<init>(SimpleRegionStorage, Function<Runnable, Codec<R>>, Function<Runnable, R>, RegistryAccess, LevelHeightAccessor)/block", "before SectionStorage/<init>(SimpleRegionStorage, Function<Runnable, Codec<R>>, Function<Runnable, R>, RegistryAccess, LevelHeightAccessor)/access codec", """
                super(regionStorageInfo, path, dsync); // Paper - remove mojang I/O thread
        """);
        source.replace("head SectionStorage/get(long)", "after SectionStorage/get(long)/pos", """
            public Optional<R> get(long pos) { // Paper - public
        """);
        source.replace("before SectionStorage/getOrLoad(long)", "head SectionStorage/getOrLoad(long)", """
            public Optional<R> getOrLoad(long pos) { // Paper - public
        """);
        source.replace("head SectionStorage/readColumn(ChunkPos)", "tail SectionStorage/readColumn(ChunkPos)", """
                throw new IllegalStateException("Only chunk system can load in state, offending class:" + this.getClass().getName()); // Paper - rewrite chunk system
        """);
        source.replace("head SectionStorage/tryRead(ChunkPos)", "tail SectionStorage/tryRead(ChunkPos)", """
                // Paper start - rewrite chunk system
                try {
                    return CompletableFuture.completedFuture(Optional.ofNullable(this.read(pos)));
                } catch (Throwable thr) {
                    return CompletableFuture.failedFuture(thr);
                }
                // Paper end - rewrite chunk system
        """);
        source.insert("head SectionStorage/readColumn(ChunkPos, RegistryOps<Tag>, CompoundTag)", """
                if (true) throw new IllegalStateException("Only chunk system can load in state, offending class:" + this.getClass().getName()); // Paper - rewrite chunk system
        """);
        source.replace("after SectionStorage/readColumn(ChunkPos, RegistryOps<Tag>, CompoundTag)/bl", "after SectionStorage/readColumn(ChunkPos, RegistryOps<Tag>, CompoundTag)/dynamic2", """
                    Dynamic<Tag> dynamic2 = null; // Paper - rewrite chunk system
        """);
        source.replace("SectionStorage/writeColumn(ChunkPos)/type_cast", """
                    try { this.write(pos, (CompoundTag)tag); } catch (IOException ex) { SectionStorage.LOGGER.error("Error writing poi chunk data to disk for chunk " + pos, ex); } // Paper - nuke IOWorker
        """);
        source.replace("head SectionStorage/getVersion(Dynamic<?>)", "tail SectionStorage/getVersion(Dynamic<?>)", """
                return dynamic.get("DataVersion").asInt(1945); // Paper - diff on change, constant used in ChunkLoadTask
        """);
        source.replace("head SectionStorage/close()/block", "tail SectionStorage/close()", """
                super.close(); // Paper - nuke I/O worker - don't call the worker
        """);
    }
}
