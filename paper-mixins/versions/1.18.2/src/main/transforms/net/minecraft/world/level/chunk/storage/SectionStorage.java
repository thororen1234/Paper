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
        source.insert("head SectionStorage/<init>(Path, Function<Runnable, Codec<R>>, Function<Runnable, R>, DataFixer, DataFixTypes, boolean, LevelHeightAccessor)", """
                super(path, dsync);
        """);
        source.replace("before SectionStorage/<init>(Path, Function<Runnable, Codec<R>>, Function<Runnable, R>, DataFixer, DataFixTypes, boolean, LevelHeightAccessor)/new IOWorker", "tail SectionStorage/<init>(Path, Function<Runnable, Codec<R>>, Function<Runnable, R>, DataFixer, DataFixTypes, boolean, LevelHeightAccessor)", """
                // Paper - remove mojang I/O thread
        """);
        source.insert("after SectionStorage/<init>(Path, Function<Runnable, Codec<R>>, Function<Runnable, R>, DataFixer, DataFixTypes, boolean, LevelHeightAccessor)", """

            // Paper start - actually unload POI data
            public void unloadData(long coordinate) {
                ChunkPos chunkPos = new ChunkPos(coordinate);
                this.flush(chunkPos);

                Long2ObjectMap<Optional<R>> data = this.storage;
                int before = data.size();

                for (int section = this.levelHeightAccessor.getMinSection(); section < this.levelHeightAccessor.getMaxSection(); ++section) {
                    data.remove(SectionPos.asLong(chunkPos.x, section, chunkPos.z));
                }

                if (before != data.size()) {
                    this.onUnload(coordinate);
                }
            }

            protected void onUnload(long coordinate) {}

            public boolean isEmpty(long coordinate) {
                Long2ObjectMap<Optional<R>> data = this.storage;
                int x = net.minecraft.server.MCUtil.getCoordinateX(coordinate);
                int z = net.minecraft.server.MCUtil.getCoordinateZ(coordinate);
                for (int section = this.levelHeightAccessor.getMinSection(); section < this.levelHeightAccessor.getMaxSection(); ++section) {
                    Optional<R> optional = data.get(SectionPos.asLong(x, section, z));
                    if (optional != null && optional.orElse(null) != null) {
                        return false;
                    }
                }

                return true;
            }
            // Paper end - actually unload POI data
        """);
        source.replace("head SectionStorage/get(long)", "after SectionStorage/get(long)/pos", """
            public Optional<R> get(long pos) { // Paper - public
        """);
        source.replace("before SectionStorage/getOrLoad(long)", "head SectionStorage/getOrLoad(long)", """
            public Optional<R> getOrLoad(long pos) { // Paper - public
        """);
        source.replace("head SectionStorage/readColumn(ChunkPos)", "tail SectionStorage/readColumn(ChunkPos)", """
                // Paper start - expose function to load in data
               this.loadInData(chunkPos, this.tryRead(chunkPos));
            }
            public void loadInData(ChunkPos chunkPos, CompoundTag compound) {
                this.readColumn(chunkPos, NbtOps.INSTANCE, compound);
                // Paper end - expose function to load in data
        """);
        source.replace("before SectionStorage/tryRead(ChunkPos)/call load", "before SectionStorage/tryRead(ChunkPos)/var3", """
                    return this.read(pos); // Paper - nuke IOWorker
        """);
        source.replace("after SectionStorage/readColumn(ChunkPos, DynamicOps<T>, T)/bl", "after SectionStorage/readColumn(ChunkPos, DynamicOps<T>, T)/dynamic2", """
                    // Paper start - route to new converter system
                    Dynamic<T> dynamic2;
                    if (this.type.getType() == net.minecraft.util.datafix.fixes.References.POI_CHUNK) {
                        dynamic2 = new Dynamic<>(dynamic.getOps(), (T)ca.spottedleaf.dataconverter.minecraft.MCDataConverter.convertTag(ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry.POI_CHUNK, (CompoundTag)dynamic.getValue(), j, k));
                    } else {
                        dynamic2 = this.fixerUpper.update(this.type.getType(), dynamic, j, k);
                    }
                    // Paper end - route to new converter system
        """);
        source.insert("after SectionStorage/readColumn(ChunkPos, DynamicOps<T>, T)/if [1/2]", """
                if (this instanceof net.minecraft.world.entity.ai.village.poi.PoiManager) { ((net.minecraft.world.entity.ai.village.poi.PoiManager)this).queueUnload(pos.longKey, net.minecraft.server.MinecraftServer.currentTickLong + 1); } // Paper - unload POI data
        """);
        source.replace("after SectionStorage/writeColumn(ChunkPos)/instance_of", "after SectionStorage/writeColumn(ChunkPos)/call store", """
                    try { this.write(chunkPos, (CompoundTag)tag); } catch (IOException ioexception) { SectionStorage.LOGGER.error("Error writing data to disk", ioexception); } // Paper - nuke IOWorker
        """);
        source.insert("before SectionStorage/writeColumn(ChunkPos, DynamicOps<T>)", """
            // Paper start - internal get data function, copied from above
            private CompoundTag getDataInternal(ChunkPos chunkcoordintpair) {
                Dynamic<Tag> dynamic = this.writeColumn(chunkcoordintpair, NbtOps.INSTANCE);
                Tag nbtbase = (Tag) dynamic.getValue();

                if (nbtbase instanceof CompoundTag) {
                    return (CompoundTag)nbtbase;
                } else {
                    SectionStorage.LOGGER.error("Expected compound tag, got {}", nbtbase);
                }
                return null;
            }
            // Paper end
        """);
        source.replace("head SectionStorage/close()/block", "tail SectionStorage/close()", """
                //this.worker.close(); // Paper - nuke I/O worker
        """);
        source.insert("tail SectionStorage", """

            // Paper start - get data function
            public CompoundTag getData(ChunkPos chunkcoordintpair) {
                // Note: Copied from above
                // This is checking if the data needs to be written, then it builds it later in getDataInternal(ChunkCoordIntPair)
                if (!this.dirty.isEmpty()) {
                    for (int i = this.levelHeightAccessor.getMinSection(); i < this.levelHeightAccessor.getMaxSection(); ++i) {
                        long j = SectionPos.of(chunkcoordintpair, i).asLong();

                        if (this.dirty.contains(j)) {
                            return this.getDataInternal(chunkcoordintpair);
                        }
                    }
                }
                return null;
            }
            // Paper end
        """);
    }
}
