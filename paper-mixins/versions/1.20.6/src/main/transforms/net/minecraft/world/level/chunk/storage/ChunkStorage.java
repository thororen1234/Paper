package io.papermc.paper.transforms.net.minecraft.world.level.chunk.storage;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkStorage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ChunkStorage/worker", """
            // Paper start - rewrite chunk system; async chunk IO
            private final Object persistentDataLock = new Object();
            public final RegionFileStorage regionFileCache;
            // Paper end - rewrite chunk system
        """);
        source.replace("before ChunkStorage/<init>(RegionStorageInfo, Path, DataFixer, boolean)/new IOWorker", "tail ChunkStorage/<init>(RegionStorageInfo, Path, DataFixer, boolean)", """
                this.regionFileCache = new RegionFileStorage(storageKey, directory, dsync, true); // Paper - rewrite chunk system; async chunk IO & Attempt to recalculate regionfile header if it is corrupt
        """);
        source.replace("head ChunkStorage/isOldChunkAround(ChunkPos, int)", "tail ChunkStorage/isOldChunkAround(ChunkPos, int)", """
                return true; // Paper - rewrite chunk system
        """);
        source.insert("head ChunkStorage/check(ServerChunkCache, int, int)", """
                if (true) return true; // Paper - Perf: this isn't even needed anymore, light is purged updating to 1.14+, why are we holding up the conversion process reading chunk data off disk - return true, we need to set light populated to true so the converter recognizes the chunk as being "full"
        """);
        source.replace("before ChunkStorage/check(ServerChunkCache, int, int)/call checkState", "after ChunkStorage/check(ServerChunkCache, int, int)/call hasChunk", """
                    // Paper start - rewrite chunk system; async chunk IO
                    if (cps.getChunkAtIfCachedImmediately(x, z) != null) { // isLoaded is a ticket level check, not a chunk loaded check!
                        // Paper end - rewrite chunk system
        """);
        source.insert("before ChunkStorage/upgradeChunkTag(ResourceKey<LevelStem>, Supplier<DimensionDataStorage>, CompoundTag, Optional<ResourceKey<MapCodec<? extends ChunkGenerator>>>, ChunkPos, LevelAccessor)/i", """
                nbttagcompound = nbttagcompound.copy(); // Paper - defensive copy, another thread might modify this
        """);
        source.replace("before ChunkStorage/upgradeChunkTag(ResourceKey<LevelStem>, Supplier<DimensionDataStorage>, CompoundTag, Optional<ResourceKey<MapCodec<? extends ChunkGenerator>>>, ChunkPos, LevelAccessor)/if [1/8]", "before ChunkStorage/upgradeChunkTag(ResourceKey<LevelStem>, Supplier<DimensionDataStorage>, CompoundTag, Optional<ResourceKey<MapCodec<? extends ChunkGenerator>>>, ChunkPos, LevelAccessor)/level", """
                    if (false && i < 1466) { // Paper - no longer needed, data converter system / DFU handles it now
        """);
        source.replace("ChunkStorage/upgradeChunkTag(ResourceKey<LevelStem>, Supplier<DimensionDataStorage>, CompoundTag, Optional<ResourceKey<MapCodec<? extends ChunkGenerator>>>, ChunkPos, LevelAccessor)/call update", """
                        ca.spottedleaf.dataconverter.minecraft.MCDataConverter.convertTag(ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry.CHUNK, nbttagcompound, i, 1493); // Paper - replace chunk converter
        """);
        source.insert("before ChunkStorage/upgradeChunkTag(ResourceKey<LevelStem>, Supplier<DimensionDataStorage>, CompoundTag, Optional<ResourceKey<MapCodec<? extends ChunkGenerator>>>, ChunkPos, LevelAccessor)/persistentstructurelegacy", """
                            synchronized (this.persistentDataLock) { // Paper - Async chunk loading
        """);
        source.insert("after ChunkStorage/upgradeChunkTag(ResourceKey<LevelStem>, Supplier<DimensionDataStorage>, CompoundTag, Optional<ResourceKey<MapCodec<? extends ChunkGenerator>>>, ChunkPos, LevelAccessor)/call updateFromLegacy", """
                            } // Paper - Async chunk loading
        """);
        source.replace("ChunkStorage/upgradeChunkTag(ResourceKey<LevelStem>, Supplier<DimensionDataStorage>, CompoundTag, Optional<ResourceKey<MapCodec<? extends ChunkGenerator>>>, ChunkPos, LevelAccessor)/call max", """
                    nbttagcompound = ca.spottedleaf.dataconverter.minecraft.MCDataConverter.convertTag(ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry.CHUNK, nbttagcompound, Math.max(1493, i), SharedConstants.getCurrentVersion().getDataVersion().getVersion()); // Paper - replace chunk converter
        """);
        source.replace("before ChunkStorage/getLegacyStructureHandler(ResourceKey<LevelStem>, Supplier<DimensionDataStorage>)/synchronized", "head ChunkStorage/getLegacyStructureHandler(ResourceKey<LevelStem>, Supplier<DimensionDataStorage>)/block [3/4]", """
                    synchronized (this.persistentDataLock) { // Paper - async chunk loading
        """);
        source.replace("head ChunkStorage/read(ChunkPos)", "tail ChunkStorage/read(ChunkPos)", """
                // Paper start - async chunk io
                try {
                    return CompletableFuture.completedFuture(Optional.ofNullable(this.readSync(chunkPos)));
                } catch (Throwable thr) {
                    return CompletableFuture.failedFuture(thr);
                }
        """);
        source.insert("after ChunkStorage/read(ChunkPos)", """
            @Nullable
            public CompoundTag readSync(ChunkPos chunkPos) throws IOException {
                return this.regionFileCache.read(chunkPos);
            }
            // Paper end - async chunk io
        """);
        source.replace("before ChunkStorage/write(ChunkPos, CompoundTag)", "head ChunkStorage/write(ChunkPos, CompoundTag)", """
            public CompletableFuture<Void> write(ChunkPos chunkPos, CompoundTag nbt) throws IOException { // Paper - rewrite chunk system; async chunk io
                // Paper start - guard against serializing mismatching coordinates
                if (nbt != null && !chunkPos.equals(ChunkSerializer.getChunkCoordinate(nbt))) {
                    final String world = (this instanceof net.minecraft.server.level.ChunkMap) ? ((net.minecraft.server.level.ChunkMap) this).level.getWorld().getName() : null;
                    throw new IllegalArgumentException("Chunk coordinate and serialized data do not have matching coordinates, trying to serialize coordinate " + chunkPos
                        + " but compound says coordinate is " + ChunkSerializer.getChunkCoordinate(nbt) + (world == null ? " for an unknown world" : (" for world: " + world)));
                }
                // Paper end - guard against serializing mismatching coordinates
                this.regionFileCache.write(chunkPos, nbt); // Paper - rewrite chunk system; async chunk io, move above legacy structure index
        """);
        source.replace("before ChunkStorage/write(ChunkPos, CompoundTag)/return", "tail ChunkStorage/write(ChunkPos, CompoundTag)", """
                // Paper - rewrite chunk system; async chunk io, move above legacy structure index
                return null;
        """);
        source.insert("after ChunkStorage/handleLegacyStructureIndex(ChunkPos)/not_equal_to", """
                    synchronized (this.persistentDataLock) { // Paper - rewrite chunk system; async chunk io
        """);
        source.insert("after ChunkStorage/handleLegacyStructureIndex(ChunkPos)/call toLong", """
                    } // Paper - rewrite chunk system; async chunk io
        """);
        source.replace("head ChunkStorage/flushWorker()", "tail ChunkStorage/flushWorker()", """
                io.papermc.paper.chunk.system.io.RegionFileIOThread.flush(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkStorage/close()", "tail ChunkStorage/close()", """
                this.regionFileCache.close(); // Paper - nuke IO worker
        """);
        source.replace("head ChunkStorage/chunkScanner()", "tail ChunkStorage/chunkScanner()", """
                // Paper start - nuke IO worker
                return ((chunkPos, streamTagVisitor) -> {
                    try {
                        this.regionFileCache.scanChunk(chunkPos, streamTagVisitor);
                        return java.util.concurrent.CompletableFuture.completedFuture(null);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                });
                // Paper end
        """);
    }
}
