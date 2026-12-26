package io.papermc.paper.transforms.net.minecraft.world.level.chunk.storage;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkStorage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.21.3 {
            "before ChunkStorage", "after ChunkStorage/use AutoCloseable",
            //?} else {
            /*"before ChunkStorage", "head ChunkStorage",
            *///?}
            """
        public class ChunkStorage implements AutoCloseable, ca.spottedleaf.moonrise.patches.chunk_system.storage.ChunkSystemChunkStorage { // Paper - rewrite chunk system
        """);
        source.replace("ChunkStorage/worker", """
            // Paper - rewrite chunk system
        """);
        source.insert("before ChunkStorage/<init>(RegionStorageInfo, Path, DataFixer, boolean)", """
            // Paper start - rewrite chunk system
            private static final org.slf4j.Logger LOGGER = com.mojang.logging.LogUtils.getLogger();
            private final RegionFileStorage storage;

            @Override
            public final RegionFileStorage moonrise$getRegionStorage() {
                return this.storage;
            }
            // Paper end - rewrite chunk system

        """);
        source.replace(
            //? if >= 1.21.3 {
            "before ChunkStorage/<init>(RegionStorageInfo, Path, DataFixer, boolean)/use dsync", "tail ChunkStorage/<init>(RegionStorageInfo, Path, DataFixer, boolean)",
            //?} else {
            /*"before ChunkStorage/<init>(RegionStorageInfo, Path, DataFixer, boolean)/new IOWorker", "tail ChunkStorage/<init>(RegionStorageInfo, Path, DataFixer, boolean)",
            *///?}
            """
                this.storage = new IOWorker(storageKey, directory, dsync).storage; // Paper - rewrite chunk system
        """);
        source.replace("head ChunkStorage/isOldChunkAround(ChunkPos, int)", "tail ChunkStorage/isOldChunkAround(ChunkPos, int)", """
                return true; // Paper - rewrite chunk system
        """);
        source.insert("head ChunkStorage/check(ServerChunkCache, int, int)", """
                if (true) return true; // Paper - Perf: this isn't even needed anymore, light is purged updating to 1.14+, why are we holding up the conversion process reading chunk data off disk - return true, we need to set light populated to true so the converter recognizes the chunk as being "full"
        """);
        source.replace("before ChunkStorage/upgradeChunkTag(ResourceKey<LevelStem>, Supplier<DimensionDataStorage>, CompoundTag, Optional<ResourceKey<MapCodec<? extends ChunkGenerator>>>, ChunkPos, LevelAccessor)/if [2/8]", "before ChunkStorage/upgradeChunkTag(ResourceKey<LevelStem>, Supplier<DimensionDataStorage>, CompoundTag, Optional<ResourceKey<MapCodec<? extends ChunkGenerator>>>, ChunkPos, LevelAccessor)/level", """
                        if (false && i < 1466) { // Paper - no longer needed, data converter system / DFU handles it now
        """);
        source.replace("ChunkStorage/upgradeChunkTag(ResourceKey<LevelStem>, Supplier<DimensionDataStorage>, CompoundTag, Optional<ResourceKey<MapCodec<? extends ChunkGenerator>>>, ChunkPos, LevelAccessor)/call update", """
                            nbttagcompound = ca.spottedleaf.dataconverter.minecraft.MCDataConverter.convertTag(ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry.CHUNK, nbttagcompound, i, 1493); // Paper - replace chunk converter
        """);
        source.insert("before ChunkStorage/upgradeChunkTag(ResourceKey<LevelStem>, Supplier<DimensionDataStorage>, CompoundTag, Optional<ResourceKey<MapCodec<? extends ChunkGenerator>>>, ChunkPos, LevelAccessor)/call updateFromLegacy", """
                                synchronized (persistentstructurelegacy) { // Paper - rewrite chunk system
        """);
        source.insert("after ChunkStorage/upgradeChunkTag(ResourceKey<LevelStem>, Supplier<DimensionDataStorage>, CompoundTag, Optional<ResourceKey<MapCodec<? extends ChunkGenerator>>>, ChunkPos, LevelAccessor)/call updateFromLegacy", """
                                } // Paper - rewrite chunk system
        """);
        source.replace("ChunkStorage/upgradeChunkTag(ResourceKey<LevelStem>, Supplier<DimensionDataStorage>, CompoundTag, Optional<ResourceKey<MapCodec<? extends ChunkGenerator>>>, ChunkPos, LevelAccessor)/call max", """
                        nbttagcompound = ca.spottedleaf.dataconverter.minecraft.MCDataConverter.convertTag(ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry.CHUNK, nbttagcompound, Math.max(1493, i), SharedConstants.getCurrentVersion().getDataVersion().getVersion()); // Paper - replace chunk converter
        """);
        source.replace("head ChunkStorage/read(ChunkPos)", "tail ChunkStorage/read(ChunkPos)", """
                // Paper start - rewrite chunk system
                try {
                    return CompletableFuture.completedFuture(Optional.ofNullable(this.storage.read(chunkPos)));
                } catch (final Throwable throwable) {
                    return CompletableFuture.failedFuture(throwable);
                }
                // Paper end - rewrite chunk system
        """);
        //? if >= 1.21.3 {
        source.insert("head ChunkStorage/write(ChunkPos, Supplier<CompoundTag>)", """
                // Paper start - guard against possible chunk pos desync
                final Supplier<CompoundTag> guardedPosCheck = () -> {
                    CompoundTag nbt = nbtSupplier.get();
                    if (nbt != null && !chunkPos.equals(SerializableChunkData.getChunkCoordinate(nbt))) {
                        final String world = (ChunkStorage.this instanceof net.minecraft.server.level.ChunkMap) ? ((net.minecraft.server.level.ChunkMap) ChunkStorage.this).level.getWorld().getName() : null;
                        throw new IllegalArgumentException("Chunk coordinate and serialized data do not have matching coordinates, trying to serialize coordinate " + chunkPos
                            + " but compound says coordinate is " + SerializableChunkData.getChunkCoordinate(nbt) + (world == null ? " for an unknown world" : (" for world: " + world)));
                    }
                    return nbt;
                };
                // Paper end - guard against possible chunk pos desync
        """);
        source.replace("before ChunkStorage/write(ChunkPos, Supplier<CompoundTag>)/return", "tail ChunkStorage/write(ChunkPos, Supplier<CompoundTag>)", """
                // Paper start - rewrite chunk system
                try {
                    this.storage.write(chunkPos, guardedPosCheck.get());
                    return CompletableFuture.completedFuture(null);
                } catch (final Throwable throwable) {
                    return CompletableFuture.failedFuture(throwable);
                }
                // Paper end - rewrite chunk system
        """);
        source.insert("before ChunkStorage/handleLegacyStructureIndex(ChunkPos)/call toLong",
        //?} else {
        /*source.insert("head ChunkStorage/write(ChunkPos, CompoundTag)", """
                // Paper start - guard against serializing mismatching coordinates
                if (nbt != null && !chunkPos.equals(ChunkSerializer.getChunkCoordinate(nbt))) {
                    final String world = (this instanceof net.minecraft.server.level.ChunkMap) ? ((net.minecraft.server.level.ChunkMap) this).level.getWorld().getName() : null;
                    throw new IllegalArgumentException("Chunk coordinate and serialized data do not have matching coordinates, trying to serialize coordinate " + chunkPos
                        + " but compound says coordinate is " + ChunkSerializer.getChunkCoordinate(nbt) + (world == null ? " for an unknown world" : (" for world: " + world)));
                }
                // Paper end - guard against serializing mismatching coordinates
        """);
        source.replace("before ChunkStorage/write(ChunkPos, CompoundTag)/return", "tail ChunkStorage/write(ChunkPos, CompoundTag)", """
                // Paper start - rewrite chunk system
                try {
                    this.storage.write(chunkPos, nbt);
                    return CompletableFuture.completedFuture(null);
                } catch (final Throwable throwable) {
                    return CompletableFuture.failedFuture(throwable);
                }
                // Paper end - rewrite chunk system
        """);
        source.insert("after ChunkStorage/handleLegacyStructureIndex(ChunkPos)/not_equal_to",
        *///?}
            """
                    synchronized (this.legacyStructureHandler) { // Paper - rewrite chunk system
        """);
        source.insert("after ChunkStorage/handleLegacyStructureIndex(ChunkPos)/call toLong", """
                    } // Paper - rewrite chunk system
        """);
        source.replace("head ChunkStorage/flushWorker()", "tail ChunkStorage/flushWorker()", """
                // Paper start - rewrite chunk system
                try {
                    this.storage.flush();
                } catch (final IOException ex) {
                    LOGGER.error("Failed to flush chunk storage", ex);
                }
                // Paper end - rewrite chunk system
        """);
        source.replace("head ChunkStorage/close()", "tail ChunkStorage/close()", """
                this.storage.close(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkStorage/chunkScanner()", "tail ChunkStorage/chunkScanner()", """
                // Paper start - rewrite chunk system
                // TODO ChunkMap implementation?
                return (chunkPos, streamTagVisitor) -> {
                    try {
                        this.storage.scanChunk(chunkPos, streamTagVisitor);
                        return java.util.concurrent.CompletableFuture.completedFuture(null);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                };
                // Paper end - rewrite chunk system
        """);
        source.replace("before ChunkStorage/storageInfo()", "tail ChunkStorage/storageInfo()", """
            public RegionStorageInfo storageInfo() { // Paper - public
                return this.storage.info(); // Paper - rewrite chunk system
        """);
    }
}
