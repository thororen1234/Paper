package io.papermc.paper.transforms.net.minecraft.world.level.chunk.storage;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkStorage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ChunkStorage/worker", """
            // Paper - nuke IO worker
        """);
        source.replace("after ChunkStorage/annotation", "after ChunkStorage/legacyStructureHandler", """
            // Paper start - async chunk loading
            private volatile LegacyStructureDataHandler legacyStructureHandler;
            private final Object persistentDataLock = new Object(); // Paper
            public final RegionFileStorage regionFileCache;
            // Paper end - async chunk loading
        """);
        source.replace("before ChunkStorage/<init>(Path, DataFixer, boolean)/new IOWorker", "tail ChunkStorage/<init>(Path, DataFixer, boolean)", """
                // Paper start - async chunk io
                // remove IO worker
                this.regionFileCache = new RegionFileStorage(directory, dsync, true); // Paper - nuke IOWorker // Paper
                // Paper end - async chunk io
        """);
        source.insert("head ChunkStorage/check(ServerChunkCache, int, int)", """
                if (true) return true; // Paper - this isn't even needed anymore, light is purged updating to 1.14+, why are we holding up the conversion process reading chunk data off disk - return true, we need to set light populated to true so the converter recognizes the chunk as being "full"
        """);
        source.replace("before ChunkStorage/check(ServerChunkCache, int, int)/call checkState", "after ChunkStorage/check(ServerChunkCache, int, int)/call hasChunk", """
                    //com.google.common.base.Preconditions.checkState(org.bukkit.Bukkit.isPrimaryThread(), "primary thread"); // Paper - this function is now MT-Safe
                    if (cps.getChunkAtIfCachedImmediately(x, z) != null) { // Paper - isLoaded is a ticket level check, not a chunk loaded check!
        """);
        source.replace("ChunkStorage/check(ServerChunkCache, int, int)/nbt", """
                // Paper start - prioritize
                CompoundTag nbt = cps == null ? read(pos) :
                    com.destroystokyo.paper.io.PaperFileIOThread.Holder.INSTANCE.loadChunkData((ServerLevel)cps.getLevel(), x, z,
                        com.destroystokyo.paper.io.PrioritizedTaskQueue.HIGHER_PRIORITY, false, true).chunkData;
                // Paper end
        """);
        source.insert("before ChunkStorage/upgradeChunkTag(ResourceKey<LevelStem>, Supplier<DimensionDataStorage>, CompoundTag, Optional<ResourceKey<Codec<? extends ChunkGenerator>>>, ChunkPos, LevelAccessor)/i", """
                nbttagcompound = nbttagcompound.copy(); // Paper - defensive copy, another thread might modify this
        """);
        source.replace("before ChunkStorage/upgradeChunkTag(ResourceKey<LevelStem>, Supplier<DimensionDataStorage>, CompoundTag, Optional<ResourceKey<Codec<? extends ChunkGenerator>>>, ChunkPos, LevelAccessor)/if [1/9]", "before ChunkStorage/upgradeChunkTag(ResourceKey<LevelStem>, Supplier<DimensionDataStorage>, CompoundTag, Optional<ResourceKey<Codec<? extends ChunkGenerator>>>, ChunkPos, LevelAccessor)/level", """
                if (false && i < 1466) { // Paper - no longer needed, data converter system handles it now
        """);
        source.replace("head ChunkStorage/upgradeChunkTag(ResourceKey<LevelStem>, Supplier<DimensionDataStorage>, CompoundTag, Optional<ResourceKey<Codec<? extends ChunkGenerator>>>, ChunkPos, LevelAccessor)/block [5/10]", "before ChunkStorage/upgradeChunkTag(ResourceKey<LevelStem>, Supplier<DimensionDataStorage>, CompoundTag, Optional<ResourceKey<Codec<? extends ChunkGenerator>>>, ChunkPos, LevelAccessor)/if [5/9]", """
                    ca.spottedleaf.dataconverter.minecraft.MCDataConverter.convertTag(ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry.CHUNK, nbttagcompound, i, 1493); // Paper - replace chunk converter
        """);
        source.insert("before ChunkStorage/upgradeChunkTag(ResourceKey<LevelStem>, Supplier<DimensionDataStorage>, CompoundTag, Optional<ResourceKey<Codec<? extends ChunkGenerator>>>, ChunkPos, LevelAccessor)/if [6/9]", """
                        synchronized (this.persistentDataLock) { // Paper - Async chunk loading
        """);
        source.insert("after ChunkStorage/upgradeChunkTag(ResourceKey<LevelStem>, Supplier<DimensionDataStorage>, CompoundTag, Optional<ResourceKey<Codec<? extends ChunkGenerator>>>, ChunkPos, LevelAccessor)/call updateFromLegacy", """
                        } // Paper - Async chunk loading
        """);
        source.replace("ChunkStorage/upgradeChunkTag(ResourceKey<LevelStem>, Supplier<DimensionDataStorage>, CompoundTag, Optional<ResourceKey<Codec<? extends ChunkGenerator>>>, ChunkPos, LevelAccessor)/call max", """
                nbttagcompound = ca.spottedleaf.dataconverter.minecraft.MCDataConverter.convertTag(ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry.CHUNK, nbttagcompound, Math.max(1493, i), SharedConstants.getCurrentVersion().getWorldVersion()); // Paper - replace chunk converter
        """);
        source.replace("head ChunkStorage/read(ChunkPos)/block", "tail ChunkStorage/read(ChunkPos)", """
                return this.regionFileCache.read(chunkPos); // Paper - async chunk io
        """);
        source.replace("before ChunkStorage/write(ChunkPos, CompoundTag)", "before ChunkStorage/write(ChunkPos, CompoundTag)/if", """
            // Paper start - async chunk io
            public void write(ChunkPos chunkPos, CompoundTag nbt) throws IOException {
                // Paper start
                if (!chunkPos.equals(ChunkSerializer.getChunkCoordinate(nbt))) {
                    String world = (this instanceof net.minecraft.server.level.ChunkMap) ? ((net.minecraft.server.level.ChunkMap)this).level.getWorld().getName() : null;
                    throw new IllegalArgumentException("Chunk coordinate and serialized data do not have matching coordinates, trying to serialize coordinate " + chunkPos.toString()
                        + " but compound says coordinate is " + ChunkSerializer.getChunkCoordinate(nbt).toString() + (world == null ? " for an unknown world" : (" for world: " + world)));
                }
                // Paper end
                this.regionFileCache.write(chunkPos, nbt);
                // Paper end - Async chunk loading
        """);
        source.insert("after ChunkStorage/write(ChunkPos, CompoundTag)/not_equal_to", """
                    synchronized (this.persistentDataLock) { // Paper - Async chunk loading
        """);
        source.insert("after ChunkStorage/write(ChunkPos, CompoundTag)/call toLong", """
                    } // Paper - Async chunk loading
        """);
        source.replace("head ChunkStorage/flushWorker()", "tail ChunkStorage/flushWorker()", """
                com.destroystokyo.paper.io.PaperFileIOThread.Holder.INSTANCE.flush(); // Paper - nuke IO worker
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
