package io.papermc.paper.transforms.net.minecraft.world.level.chunk.storage;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SectionStorage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before SectionStorage", "after SectionStorage/type_parameter", """
        public class SectionStorage<R, P> implements AutoCloseable, ca.spottedleaf.moonrise.patches.chunk_system.level.storage.ChunkSystemSectionStorage { // Paper - rewrite chunk system
        """);
        source.replace("SectionStorage/simpleRegionStorage", """
            // Paper - rewrite chunk system
        """);
        source.insert("before SectionStorage/<init>(SimpleRegionStorage, Codec<P>, Function<R, P>, BiFunction<P, Runnable, R>, Function<Runnable, R>, RegistryAccess, ChunkIOErrorReporter, LevelHeightAccessor)", """
            // Paper start - rewrite chunk system
            private final RegionFileStorage regionStorage;

            @Override
            public final RegionFileStorage moonrise$getRegionStorage() {
                return this.regionStorage;
            }

            @Override
            public void moonrise$close() throws IOException {}
            // Paper end - rewrite chunk system

        """);
        source.replace("head SectionStorage/<init>(SimpleRegionStorage, Codec<P>, Function<R, P>, BiFunction<P, Runnable, R>, Function<Runnable, R>, RegistryAccess, ChunkIOErrorReporter, LevelHeightAccessor)/block", "after SectionStorage/<init>(SimpleRegionStorage, Codec<P>, Function<R, P>, BiFunction<P, Runnable, R>, Function<Runnable, R>, RegistryAccess, ChunkIOErrorReporter, LevelHeightAccessor)/use simpleRegionStorage", """
                // Paper - rewrite chunk system
        """);
        source.insert("tail SectionStorage/<init>(SimpleRegionStorage, Codec<P>, Function<R, P>, BiFunction<P, Runnable, R>, Function<Runnable, R>, RegistryAccess, ChunkIOErrorReporter, LevelHeightAccessor)", """
                this.regionStorage = simpleRegionStorage.worker.storage; // Paper - rewrite chunk system
        """);
        source.replace("head SectionStorage/get(long)", "after SectionStorage/get(long)/use R", """
            public Optional<R> get(long sectionKey) { // Paper - public
        """);
        source.replace("before SectionStorage/getOrLoad(long)", "after SectionStorage/getOrLoad(long)/modifiers", """
            public Optional<R> getOrLoad(long sectionKey) { // Paper - public
        """);
        source.replace("head SectionStorage/tryRead(ChunkPos)", "tail SectionStorage/tryRead(ChunkPos)", """
                throw new IllegalStateException("Only chunk system can write state, offending class:" + this.getClass().getName()); // Paper - rewrite chunk system
        """);
        source.replace("head SectionStorage/unpackChunk(ChunkPos, SectionStorage.PackedChunk<P>)", "tail SectionStorage/unpackChunk(ChunkPos, SectionStorage.PackedChunk<P>)", """
                throw new IllegalStateException("Only chunk system can load in state, offending class:" + this.getClass().getName()); // Paper - rewrite chunk system
        """);
        source.replace("head SectionStorage/writeChunk(ChunkPos)", "tail SectionStorage/writeChunk(ChunkPos)", """
                throw new IllegalStateException("Only chunk system can write state, offending class:" + this.getClass().getName()); // Paper - rewrite chunk system
        """);
        source.replace("before SectionStorage/setDirty(long)", "after SectionStorage/setDirty(long)/modifiers", """
            public void setDirty(long sectionPos) { // Paper - public
        """);
        source.replace("head SectionStorage/close()/block", "tail SectionStorage/close()", """
                this.moonrise$close(); // Paper - rewrite chunk system
        """);
    }
}
