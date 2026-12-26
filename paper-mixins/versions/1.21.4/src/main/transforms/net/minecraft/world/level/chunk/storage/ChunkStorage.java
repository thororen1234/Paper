package io.papermc.paper.transforms.net.minecraft.world.level.chunk.storage;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkStorage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ChunkStorage", "after ChunkStorage/use AutoCloseable", """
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
        source.replace("before ChunkStorage/<init>(RegionStorageInfo, Path, DataFixer, boolean)/use info", "tail ChunkStorage/<init>(RegionStorageInfo, Path, DataFixer, boolean)", """
                this.storage = new IOWorker(info, folder, sync).storage; // Paper - rewrite chunk system
        """);
        source.replace("head ChunkStorage/isOldChunkAround(ChunkPos, int)", "tail ChunkStorage/isOldChunkAround(ChunkPos, int)", """
                return true; // Paper - rewrite chunk system
            }

            // CraftBukkit start
            private boolean check(net.minecraft.server.level.ServerChunkCache cps, int x, int z) {
                if (true) return true; // Paper - Perf: this isn't even needed anymore, light is purged updating to 1.14+, why are we holding up the conversion process reading chunk data off disk - return true, we need to set light populated to true so the converter recognizes the chunk as being "full"
                ChunkPos pos = new ChunkPos(x, z);
                if (cps != null) {
                    com.google.common.base.Preconditions.checkState(org.bukkit.Bukkit.isPrimaryThread(), "primary thread");
                    if (cps.hasChunk(x, z)) {
                        return true;
                    }
                }

                CompoundTag nbt;
                try {
                    nbt = this.read(pos).get().orElse(null);
                } catch (InterruptedException | java.util.concurrent.ExecutionException ex) {
                    throw new RuntimeException(ex);
                }
                if (nbt != null) {
                    CompoundTag level = nbt.getCompound("Level");
                    if (level.getBoolean("TerrainPopulated")) {
                        return true;
                    }

                    net.minecraft.world.level.chunk.status.ChunkStatus status = net.minecraft.world.level.chunk.status.ChunkStatus.byName(level.getString("Status"));
                    if (status != null && status.isOrAfter(net.minecraft.world.level.chunk.status.ChunkStatus.FEATURES)) {
                        return true;
                    }
                }

                return false;
        """);
        source.replace("head ChunkStorage/upgradeChunkTag(ResourceKey<Level>, Supplier<DimensionDataStorage>, CompoundTag, Optional<ResourceKey<MapCodec<? extends ChunkGenerator>>>)", "after ChunkStorage/upgradeChunkTag(ResourceKey<Level>, Supplier<DimensionDataStorage>, CompoundTag, Optional<ResourceKey<MapCodec<? extends ChunkGenerator>>>)/levelKey", """
                ResourceKey<net.minecraft.world.level.dimension.LevelStem> levelKey,
        """);
        source.replace("ChunkStorage/upgradeChunkTag(ResourceKey<Level>, Supplier<DimensionDataStorage>, CompoundTag, Optional<ResourceKey<MapCodec<? extends ChunkGenerator>>>)/use MapCodec", """
                Optional<ResourceKey<MapCodec<? extends ChunkGenerator>>> chunkGeneratorKey,
                ChunkPos pos,
                @Nullable net.minecraft.world.level.LevelAccessor generatoraccess
                // CraftBukkit end
        """);
        source.insert("before ChunkStorage/upgradeChunkTag(ResourceKey<Level>, Supplier<DimensionDataStorage>, CompoundTag, Optional<ResourceKey<MapCodec<? extends ChunkGenerator>>>)/less_than", """
                        // CraftBukkit start
                        if (false && version < 1466) { // Paper - no longer needed, data converter system / DFU handles it now
                            CompoundTag level = chunkData.getCompound("Level");
                            if (level.getBoolean("TerrainPopulated") && !level.getBoolean("LightPopulated")) {
                                net.minecraft.server.level.ServerChunkCache cps = (generatoraccess == null) ? null : ((net.minecraft.server.level.ServerLevel) generatoraccess).getChunkSource();
                                if (this.check(cps, pos.x - 1, pos.z) && this.check(cps, pos.x - 1, pos.z - 1) && this.check(cps, pos.x, pos.z - 1)) {
                                    level.putBoolean("LightPopulated", true);
                                }
                            }
                        }
                        // CraftBukkit end
        """);
        source.replace("ChunkStorage/upgradeChunkTag(ResourceKey<Level>, Supplier<DimensionDataStorage>, CompoundTag, Optional<ResourceKey<MapCodec<? extends ChunkGenerator>>>)/call update", """
                            chunkData = ca.spottedleaf.dataconverter.minecraft.MCDataConverter.convertTag(ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry.CHUNK, chunkData, version, 1493); // Paper - replace chunk converter
        """);
        source.insert("before ChunkStorage/upgradeChunkTag(ResourceKey<Level>, Supplier<DimensionDataStorage>, CompoundTag, Optional<ResourceKey<MapCodec<? extends ChunkGenerator>>>)/call updateFromLegacy", """
                                synchronized (legacyStructureHandler) { // Paper - rewrite chunk system
        """);
        source.insert("after ChunkStorage/upgradeChunkTag(ResourceKey<Level>, Supplier<DimensionDataStorage>, CompoundTag, Optional<ResourceKey<MapCodec<? extends ChunkGenerator>>>)/call updateFromLegacy", """
                                }
        """);
        source.insert("before ChunkStorage/upgradeChunkTag(ResourceKey<Level>, Supplier<DimensionDataStorage>, CompoundTag, Optional<ResourceKey<MapCodec<? extends ChunkGenerator>>>)/use chunkGeneratorKey", """
                        // Spigot start - SPIGOT-6806: Quick and dirty way to prevent below zero generation in old chunks, by setting the status to heightmap instead of empty
                        boolean stopBelowZero = false;
                        boolean belowZeroGenerationInExistingChunks = (generatoraccess != null) ? ((net.minecraft.server.level.ServerLevel) generatoraccess).spigotConfig.belowZeroGenerationInExistingChunks : org.spigotmc.SpigotConfig.belowZeroGenerationInExistingChunks;

                        if (version <= 2730 && !belowZeroGenerationInExistingChunks) {
                            stopBelowZero = "full".equals(chunkData.getCompound("Level").getString("Status"));
                        }
                        // Spigot end

        """);
        source.replace("ChunkStorage/upgradeChunkTag(ResourceKey<Level>, Supplier<DimensionDataStorage>, CompoundTag, Optional<ResourceKey<MapCodec<? extends ChunkGenerator>>>)/call max", """
                        chunkData = ca.spottedleaf.dataconverter.minecraft.MCDataConverter.convertTag(ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry.CHUNK, chunkData, Math.max(1493, version), SharedConstants.getCurrentVersion().getDataVersion().getVersion()); // Paper - replace chunk converter
                        // Spigot start
                        if (stopBelowZero) {
                            chunkData.putString("Status", net.minecraft.core.registries.BuiltInRegistries.CHUNK_STATUS.getKey(net.minecraft.world.level.chunk.status.ChunkStatus.SPAWN).toString());
                        }
                        // Spigot end
        """);
        source.replace("before ChunkStorage/getLegacyStructureHandler(ResourceKey<Level>, Supplier<DimensionDataStorage>)", "after ChunkStorage/getLegacyStructureHandler(ResourceKey<Level>, Supplier<DimensionDataStorage>)/level", """
            private LegacyStructureDataHandler getLegacyStructureHandler(ResourceKey<net.minecraft.world.level.dimension.LevelStem> level, Supplier<DimensionDataStorage> storage) { // CraftBukkit
        """);
        source.replace("head ChunkStorage/injectDatafixingContext(CompoundTag, ResourceKey<Level>, Optional<ResourceKey<MapCodec<? extends ChunkGenerator>>>)", "after ChunkStorage/injectDatafixingContext(CompoundTag, ResourceKey<Level>, Optional<ResourceKey<MapCodec<? extends ChunkGenerator>>>)/levelKey", """
                CompoundTag chunkData, ResourceKey<net.minecraft.world.level.dimension.LevelStem> levelKey, Optional<ResourceKey<MapCodec<? extends ChunkGenerator>>> chunkGeneratorKey // CraftBukkit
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
        source.insert("head ChunkStorage/write(ChunkPos, Supplier<CompoundTag>)", """
                // Paper start - guard against possible chunk pos desync
                final Supplier<CompoundTag> guardedPosCheck = () -> {
                    CompoundTag nbt = tagSupplier.get();
                    if (nbt != null && !pos.equals(SerializableChunkData.getChunkCoordinate(nbt))) {
                        final String world = (ChunkStorage.this instanceof net.minecraft.server.level.ChunkMap) ? ((net.minecraft.server.level.ChunkMap) ChunkStorage.this).level.getWorld().getName() : null;
                        throw new IllegalArgumentException("Chunk coordinate and serialized data do not have matching coordinates, trying to serialize coordinate " + pos
                            + " but compound says coordinate is " + SerializableChunkData.getChunkCoordinate(nbt) + (world == null ? " for an unknown world" : (" for world: " + world)));
                    }
                    return nbt;
                };
                // Paper end - guard against possible chunk pos desync
        """);
        source.replace("before ChunkStorage/write(ChunkPos, Supplier<CompoundTag>)/return", "tail ChunkStorage/write(ChunkPos, Supplier<CompoundTag>)", """
                // Paper start - rewrite chunk system
                try {
                    this.storage.write(pos, guardedPosCheck.get());
                    return CompletableFuture.completedFuture(null);
                } catch (final Throwable throwable) {
                    return CompletableFuture.failedFuture(throwable);
                }
                // Paper end - rewrite chunk system
        """);
        source.insert("before ChunkStorage/handleLegacyStructureIndex(ChunkPos)/call toLong", """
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
        source.replace("head ChunkStorage/close()/block", "tail ChunkStorage/close()", """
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
