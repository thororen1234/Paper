package io.papermc.paper.transforms.net.minecraft.world.level.chunk.storage;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SectionStorage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before SectionStorage", "head SectionStorage", """
        public abstract class SectionStorage<R> implements AutoCloseable, ca.spottedleaf.moonrise.patches.chunk_system.level.storage.ChunkSystemSectionStorage { // Paper - rewrite chunk system
        """);
        source.replace("after SectionStorage/SECTIONS_TAG", "before SectionStorage/storage", """
            // Paper - rewrite chunk system
        """);
        source.insert("after SectionStorage/levelHeightAccessor", """

            // Paper start - rewrite chunk system
            private final RegionFileStorage regionStorage;

            @Override
            public final RegionFileStorage moonrise$getRegionStorage() {
                return this.regionStorage;
            }
            // Paper end - rewrite chunk system
        """);
        source.replace("head SectionStorage/<init>(SimpleRegionStorage, Function<Runnable, Codec<R>>, Function<Runnable, R>, RegistryAccess, ChunkIOErrorReporter, LevelHeightAccessor)/block", "before SectionStorage/<init>(SimpleRegionStorage, Function<Runnable, Codec<R>>, Function<Runnable, R>, RegistryAccess, ChunkIOErrorReporter, LevelHeightAccessor)/access codec", """
                // Paper - rewrite chunk system
        """);
        source.insert("tail SectionStorage/<init>(SimpleRegionStorage, Function<Runnable, Codec<R>>, Function<Runnable, R>, RegistryAccess, ChunkIOErrorReporter, LevelHeightAccessor)", """
                this.regionStorage = storageAccess.worker.storage; // Paper - rewrite chunk system
        """);
        source.replace("head SectionStorage/get(long)", "after SectionStorage/get(long)/pos", """
            public Optional<R> get(long pos) { // Paper - public
        """);
        source.replace("before SectionStorage/getOrLoad(long)", "head SectionStorage/getOrLoad(long)", """
            public Optional<R> getOrLoad(long pos) { // Paper - public
        """);
        source.replace("head SectionStorage/tryRead(ChunkPos)", "tail SectionStorage/tryRead(ChunkPos)", """
                // Paper start - rewrite chunk system
                try {
                    return CompletableFuture.completedFuture(Optional.ofNullable(this.moonrise$read(pos.x, pos.z)));
                } catch (final Throwable thr) {
                    return CompletableFuture.failedFuture(thr);
                }
                // Paper end - rewrite chunk system
        """);
        source.replace("head SectionStorage/readColumn(ChunkPos, RegistryOps<Tag>, CompoundTag)", "tail SectionStorage/readColumn(ChunkPos, RegistryOps<Tag>, CompoundTag)", """
                throw new IllegalStateException("Only chunk system can load in state, offending class:" + this.getClass().getName()); // Paper - rewrite chunk system
        """);
        source.replace("before SectionStorage/writeColumn(ChunkPos)/type_cast", "after SectionStorage/writeColumn(ChunkPos)/lambda_expression", """
                    // Paper start - rewrite chunk system
                    try {
                        this.moonrise$write(pos.x, pos.z, (net.minecraft.nbt.CompoundTag)tag);
                    } catch (final IOException ex) {
                        LOGGER.error("Error writing poi chunk data to disk for chunk " + pos, ex);
                    }
                    // Paper end - rewrite chunk system
        """);
        source.replace("before SectionStorage/setDirty(long)", "head SectionStorage/setDirty(long)", """
            public void setDirty(long pos) { // Paper - public
        """);
        source.replace("head SectionStorage/close()/block", "tail SectionStorage/close()", """
                this.moonrise$close(); // Paper - rewrite chunk system
        """);
    }
}
