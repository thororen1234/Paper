package io.papermc.paper.transforms.net.minecraft.world.level.chunk.storage;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SimpleRegionStorage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before SimpleRegionStorage", "after SimpleRegionStorage/worker", """
        public class SimpleRegionStorage implements ca.spottedleaf.moonrise.patches.chunk_system.storage.ChunkSystemSimpleRegionStorage, AutoCloseable { // Paper - rewrite chunk system
            private static final org.slf4j.Logger LOGGER = com.mojang.logging.LogUtils.getClassLogger(); // Paper - rewrite chunk system
            private final RegionFileStorage storage; // Paper - rewrite chunk system
        """);
        source.insert("before SimpleRegionStorage/<init>(RegionStorageInfo, Path, DataFixer, boolean, DataFixTypes)", """
            // Paper start - rewrite chunk system
            @Override
            public final RegionFileStorage moonrise$getRegionStorage() {
                return this.storage;
            }
            // Paper end - rewrite chunk system

        """);
        source.replace("SimpleRegionStorage/<init>(RegionStorageInfo, Path, DataFixer, boolean, DataFixTypes)/new IOWorker", """
                this.storage = new IOWorker(info, folder, syncWrites).storage; // Paper - rewrite chunk system
        """);
        source.replace("SimpleRegionStorage/isOldChunkAround(ChunkPos, int)/call isOldChunkAround", "        return true; // Paper - rewrite chunk system\n");
        source.replace("SimpleRegionStorage/read(ChunkPos)/call loadAsync", """
                // Paper start - rewrite chunk system
                try {
                    return CompletableFuture.completedFuture(Optional.ofNullable(this.storage.read(pos)));
                } catch (final Throwable throwable) {
                    return CompletableFuture.failedFuture(throwable);
                }
                // Paper end - rewrite chunk system
        """);
        source.replace("SimpleRegionStorage/write(ChunkPos, Supplier<CompoundTag>)/call store", """
                // Paper start - guard against possible chunk pos desync
                final Supplier<CompoundTag> guardedPosCheck = () -> {
                    final CompoundTag nbt = supplier.get();
                    final boolean chunkStorage = this.dataFixType == net.minecraft.util.datafix.DataFixTypes.CHUNK;
                    if (chunkStorage && nbt != null && !pos.equals(SerializableChunkData.getChunkCoordinate(nbt))) {
                        final String world = (this instanceof net.minecraft.server.level.ChunkMap chunkMap) ? io.papermc.paper.util.MCUtil.getLevelName(chunkMap.level) : null;
                        throw new IllegalArgumentException("Chunk coordinate and serialized data do not have matching coordinates, trying to serialize coordinate " + pos
                            + " but compound says coordinate is " + SerializableChunkData.getChunkCoordinate(nbt) + (world == null ? " for an unknown world" : (" for world: " + world)));
                    }
                    return nbt;
                };
                // Paper start - rewrite chunk system
                try {
                    this.storage.write(pos, guardedPosCheck.get());
                    return CompletableFuture.completedFuture(null);
                } catch (final Throwable throwable) {
                    return CompletableFuture.failedFuture(throwable);
                }
                // Paper end - rewrite chunk system
                // Paper end - guard against possible chunk pos desync
        """);
        if (source.version().equals("26.3")) {
            source.insert("before SimpleRegionStorage/upgradeChunkTag(CompoundTag, int, CompoundTag, int)/call injectDatafixingContext", """
                        // Spigot start - SPIGOT-6806: Quick and dirty way to prevent below zero generation in old chunks, by setting the status to heightmap instead of empty
                        boolean stopBelowZero = false;
                        final boolean chunkStorage = this.dataFixType == net.minecraft.util.datafix.DataFixTypes.CHUNK;
                        if (chunkStorage) {
                            final boolean belowZeroGenerationInExistingChunks = (this instanceof net.minecraft.server.level.ChunkMap chunkMap)
                                ? chunkMap.level.spigotConfig.belowZeroGenerationInExistingChunks
                                : org.spigotmc.SpigotConfig.belowZeroGenerationInExistingChunks;
                            if (version <= 2730 && !belowZeroGenerationInExistingChunks) {
                                stopBelowZero = "full".equals(chunkTag.getCompound("Level").flatMap(level -> level.getString("Status")).orElse(null));
                            }
                        }
                        // Spigot end
            """);
            source.replace("SimpleRegionStorage/upgradeChunkTag(CompoundTag, int, CompoundTag, int)/call update", """
                        chunkTag = ca.spottedleaf.dataconverter.minecraft.MCDataConverter.convertTag(this.getDataConverterType(), this.dataFixType, chunkTag, version, targetVersion); // Paper - rewrite dataconverter system
                        // Spigot start
                        if (stopBelowZero) {
                            chunkTag.putString("Status", net.minecraft.core.registries.BuiltInRegistries.CHUNK_STATUS.getKey(net.minecraft.world.level.chunk.status.ChunkStatus.SPAWN).toString());
                        }
                        // Spigot end
            """);
        } else {
            source.insert("before SimpleRegionStorage/upgradeChunkTag(CompoundTag, int, CompoundTag, int)/call injectDatafixingContext", """
                        // Spigot start - SPIGOT-6806: Quick and dirty way to prevent below zero generation in old chunks, by setting the status to heightmap instead of empty
                        boolean stopBelowZero = false;
                        final boolean chunkStorage = this.dataFixType == net.minecraft.util.datafix.DataFixTypes.CHUNK;
                        if (chunkStorage) {
                            if (version <= 2730 && !io.papermc.paper.configuration.PaperConfigurationsInitializer.earlyGlobalConfig().misc.belowZeroGenerationInExistingChunks) { // also runs in the startup world upgrade, before the full config load
                                stopBelowZero = "full".equals(chunkTag.getCompound("Level").flatMap(level -> level.getString("Status")).orElse(null));
                            }
                        }
                        // Spigot end
            """);
            source.replace("SimpleRegionStorage/upgradeChunkTag(CompoundTag, int, CompoundTag, int)/call update", """
                        chunkTag = ca.spottedleaf.dataconverter.minecraft.MCDataConverter.convertTag(this.getDataConverterType(), this.dataFixType, chunkTag, version, targetVersion); // Paper - rewrite dataconverter system
                        // Paper start - way to prevent below zero generation in old chunks
                        if (stopBelowZero && chunkTag.getCompound("retrogen").map(retroGen -> retroGen.getBooleanOr("has_below_zero_retrogen", false)).orElse(false)) {
                            // Same as what MoveNoiseBiomesFix creates for a full chunk without below zero retrogen
                            final net.minecraft.core.Registry<net.minecraft.world.level.chunk.status.ChunkStatus> statuses = net.minecraft.core.registries.BuiltInRegistries.CHUNK_STATUS;
                            final net.minecraft.nbt.ListTag statusesToRerun = new net.minecraft.nbt.ListTag();
                            statusesToRerun.add(net.minecraft.nbt.StringTag.valueOf(statuses.getKey(net.minecraft.world.level.chunk.status.ChunkStatus.BIOMES).toString()));
                            final CompoundTag retroGen = new CompoundTag();
                            retroGen.putString("target_status", statuses.getKey(net.minecraft.world.level.chunk.status.ChunkStatus.FULL).toString());
                            retroGen.put("statuses_to_rerun", statusesToRerun);
                            chunkTag.put("retrogen", retroGen);
                            chunkTag.putString(SerializableChunkData.STATUS_TAG, statuses.getKey(net.minecraft.world.level.chunk.status.ChunkStatus.NOISE_BIOMES).toString());
                        }
                        // Paper end - way to prevent below zero generation in old chunks
            """);
        }
        source.insert("before SimpleRegionStorage/upgradeChunkTag(CompoundTag, int)", """
            // Paper start - rewrite data conversion system
            private ca.spottedleaf.dataconverter.minecraft.datatypes.MCDataType getDataConverterType() {
                if (this.dataFixType == DataFixTypes.CHUNK) {
                    return ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry.CHUNK;
                } else if (this.dataFixType == DataFixTypes.ENTITY_CHUNK) {
                    return ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry.ENTITY_CHUNK;
                } else if (this.dataFixType == DataFixTypes.POI_CHUNK) {
                    return ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry.POI_CHUNK;
                } else {
                    throw new UnsupportedOperationException("For " + this.dataFixType.name());
                }
            }
            // Paper end - rewrite data conversion system

        """);
        source.replace("SimpleRegionStorage/synchronize(boolean)/call synchronize", """
                // Paper start - rewrite chunk system
                try {
                    this.storage.flush();
                    return CompletableFuture.completedFuture(null);
                } catch (final IOException ex) {
                    LOGGER.error("Failed to flush chunk storage", ex);
                    return CompletableFuture.failedFuture(ex);
                }
                // Paper end - rewrite chunk system
        """);
        source.replace("SimpleRegionStorage/close()/call close", "        this.storage.close(); // Paper - rewrite chunk system\n");
        source.replace("SimpleRegionStorage/chunkScanner()/use this", """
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
        source.replace("SimpleRegionStorage/storageInfo()/call storageInfo", "        return this.storage.info(); // Paper - rewrite chunk system\n");
    }
}
