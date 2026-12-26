package io.papermc.paper.transforms.net.minecraft.world.level.chunk.storage;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SectionStorage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before SectionStorage", "head SectionStorage", """
        public class SectionStorage<R> extends RegionFileStorage implements AutoCloseable { // Paper - nuke IOWorker
        """);
        source.replace("SectionStorage/worker", """
            // Paper - remove mojang I/O thread
        """);
        source.replace("after SectionStorage/type", "after SectionStorage/registryAccess", """
            public final RegistryAccess registryAccess; // Paper - rewrite chunk system
        """);
        source.insert(
            //? if >= 1.20.4 {
            "head SectionStorage/<init>(Path, Function<Runnable, Codec<R>>, Function<Runnable, R>, DataFixer, DataFixTypes, boolean, RegistryAccess, LevelHeightAccessor)/block",
            //?} else {
            /*"head SectionStorage/<init>(Path, Function<Runnable, Codec<R>>, Function<Runnable, R>, DataFixer, DataFixTypes, boolean, RegistryAccess, LevelHeightAccessor)",
            *///?}
            """
                super(path, dsync); // Paper - remove mojang I/O thread
        """);
        source.replace("before SectionStorage/<init>(Path, Function<Runnable, Codec<R>>, Function<Runnable, R>, DataFixer, DataFixTypes, boolean, RegistryAccess, LevelHeightAccessor)/new IOWorker", "tail SectionStorage/<init>(Path, Function<Runnable, Codec<R>>, Function<Runnable, R>, DataFixer, DataFixTypes, boolean, RegistryAccess, LevelHeightAccessor)", """
                // Paper - remove mojang I/O thread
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
        source.insert("head SectionStorage/readColumn(ChunkPos, DynamicOps<T>, T)", """
                if (true) throw new IllegalStateException("Only chunk system can load in state, offending class:" + this.getClass().getName()); // Paper - rewrite chunk system
        """);
        source.replace("after SectionStorage/readColumn(ChunkPos, DynamicOps<T>, T)/bl", "after SectionStorage/readColumn(ChunkPos, DynamicOps<T>, T)/dynamic2", """
                    // Paper start - route to new converter system
                    Dynamic<T> dynamic2;
                    if (this.type == net.minecraft.util.datafix.DataFixTypes.POI_CHUNK) {
                        dynamic2 = new Dynamic<>(dynamic.getOps(), (T)ca.spottedleaf.dataconverter.minecraft.MCDataConverter.convertTag(ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry.POI_CHUNK, (CompoundTag)dynamic.getValue(), j, k));
                    } else {
                        dynamic2 = this.type.update(this.fixerUpper, dynamic, j, k);
                    }
                    // Paper end - route to new converter system
        """);
        source.replace(
            //? if >= 1.20.4 {
            "SectionStorage/writeColumn(ChunkPos)/type_cast",
            //?} else {
            /*"after SectionStorage/writeColumn(ChunkPos)/instance_of", "after SectionStorage/writeColumn(ChunkPos)/call store",
            *///?}
            """
                    try { this.write(pos, (CompoundTag)tag); } catch (IOException ioexception) { SectionStorage.LOGGER.error("Error writing data to disk", ioexception); } // Paper - nuke IOWorker
        """);
        source.replace("head SectionStorage/getVersion(Dynamic<?>)", "tail SectionStorage/getVersion(Dynamic<?>)", """
                return dynamic.get("DataVersion").asInt(1945); // Paper - diff on change, constant used in ChunkLoadTask
        """);
        source.replace("head SectionStorage/close()/block", "tail SectionStorage/close()", """
                //this.worker.close(); // Paper - nuke I/O worker - don't call the worker
                super.close(); // Paper - nuke I/O worker - call super.close method which is responsible for closing used files.
        """);
        source.insert("tail SectionStorage", """

            // Paper - rewrite chunk system
        """);
    }
}
