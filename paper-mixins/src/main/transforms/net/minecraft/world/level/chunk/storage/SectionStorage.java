package io.papermc.paper.transforms.net.minecraft.world.level.chunk.storage;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SectionStorage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("SectionStorage/type_parameter", """
        public class SectionStorage<R, P> implements AutoCloseable, ca.spottedleaf.moonrise.patches.chunk_system.level.storage.ChunkSystemSectionStorage { // Paper - rewrite chunk system
        """);
        source.replace("SectionStorage/simpleRegionStorage", "    // Paper - rewrite chunk system\n");
        source.replace("SectionStorage/levelHeightAccessor", "    public final LevelHeightAccessor levelHeightAccessor; // Paper - public\n");
        if (source.version().equals("26.3")) {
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
            source.replace("SectionStorage/<init>(SimpleRegionStorage, Codec<P>, Function<R, P>, BiFunction<P, Runnable, R>, Function<Runnable, R>, RegistryAccess, ChunkIOErrorReporter, LevelHeightAccessor)/use simpleRegionStorage", """
                    // Paper - rewrite chunk system
            """);
            source.insert("after SectionStorage/<init>(SimpleRegionStorage, Codec<P>, Function<R, P>, BiFunction<P, Runnable, R>, Function<Runnable, R>, RegistryAccess, ChunkIOErrorReporter, LevelHeightAccessor)/use levelHeightAccessor", """
                    this.regionStorage = ((ca.spottedleaf.moonrise.patches.chunk_system.storage.ChunkSystemSimpleRegionStorage)simpleRegionStorage).moonrise$getRegionStorage(); // Paper - rewrite chunk system
            """);
        } else {
            source.insert("before SectionStorage/<init>(SimpleRegionStorage, Codec<P>, Function<R, P>, BiFunction<P, Runnable, R>, Function<Runnable, R>, HolderGetter.Provider, ChunkIOErrorReporter, LevelHeightAccessor)", """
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
            source.replace("SectionStorage/<init>(SimpleRegionStorage, Codec<P>, Function<R, P>, BiFunction<P, Runnable, R>, Function<Runnable, R>, HolderGetter.Provider, ChunkIOErrorReporter, LevelHeightAccessor)/use simpleRegionStorage", """
                    // Paper - rewrite chunk system
            """);
            source.insert("after SectionStorage/<init>(SimpleRegionStorage, Codec<P>, Function<R, P>, BiFunction<P, Runnable, R>, Function<Runnable, R>, HolderGetter.Provider, ChunkIOErrorReporter, LevelHeightAccessor)/use levelHeightAccessor", """
                    this.regionStorage = ((ca.spottedleaf.moonrise.patches.chunk_system.storage.ChunkSystemSimpleRegionStorage)simpleRegionStorage).moonrise$getRegionStorage(); // Paper - rewrite chunk system
            """);
        }
        source.replace("SectionStorage/get(long)/annotation", "    public @Nullable Optional<R> get(final long sectionPos) { // Paper - public\n");
        source.replace("SectionStorage/getOrLoad(long)/sectionPos", "    public Optional<R> getOrLoad(final long sectionPos) { // Paper - public\n");
        source.replace("before SectionStorage/tryRead(ChunkPos)/call createSerializationContext", "after SectionStorage/tryRead(ChunkPos)/call exceptionally", """
                throw new IllegalStateException("Only chunk system can write state, offending class:" + this.getClass().getName()); // Paper - rewrite chunk system
        """);
        source.replace("SectionStorage/unpackChunk(ChunkPos, SectionStorage.@Nullable PackedChunk<P>)/if [1/2]", """
                throw new IllegalStateException("Only chunk system can load in state, offending class:" + this.getClass().getName()); // Paper - rewrite chunk system
        """);
        source.replace("before SectionStorage/writeChunk(ChunkPos)/call createSerializationContext", "after SectionStorage/writeChunk(ChunkPos)/if", """
                throw new IllegalStateException("Only chunk system can write state, offending class:" + this.getClass().getName()); // Paper - rewrite chunk system
        """);
        source.replace("SectionStorage/setDirty(long)/sectionPos", "    public void setDirty(final long sectionPos) { // Paper - public\n");
        source.replace("SectionStorage/close()/call close", "        this.moonrise$close(); // Paper - rewrite chunk system\n");
    }
}
