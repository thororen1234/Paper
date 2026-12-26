package io.papermc.paper.transforms.net.minecraft.world.level.chunk.storage;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RegionFileStorage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("RegionFileStorage/use AutoCloseable", """
        public class RegionFileStorage implements AutoCloseable, ca.spottedleaf.moonrise.patches.chunk_system.io.ChunkSystemRegionFileStorage { // Paper - rewrite chunk system
            private static final org.slf4j.Logger LOGGER = com.mojang.logging.LogUtils.getLogger(); // Paper - rewrite chunk system
        """);
        source.insert("before RegionFileStorage/<init>(RegionStorageInfo, Path, boolean)", """
            // Paper start - rewrite chunk system
            private static final int REGION_SHIFT = 5;
            private static final int MAX_NON_EXISTING_CACHE = 1024 * 4;
            private final it.unimi.dsi.fastutil.longs.LongLinkedOpenHashSet nonExistingRegionFiles = new it.unimi.dsi.fastutil.longs.LongLinkedOpenHashSet();
            private static String getRegionFileName(final int chunkX, final int chunkZ) {
                return "r." + (chunkX >> REGION_SHIFT) + "." + (chunkZ >> REGION_SHIFT) + ".mca";
            }

            private boolean doesRegionFilePossiblyExist(final long position) {
                synchronized (this.nonExistingRegionFiles) {
                    if (this.nonExistingRegionFiles.contains(position)) {
                        this.nonExistingRegionFiles.addAndMoveToFirst(position);
                        return false;
                    }
                    return true;
                }
            }

            private void createRegionFile(final long position) {
                synchronized (this.nonExistingRegionFiles) {
                    this.nonExistingRegionFiles.remove(position);
                }
            }

            private void markNonExisting(final long position) {
                synchronized (this.nonExistingRegionFiles) {
                    if (this.nonExistingRegionFiles.addAndMoveToFirst(position)) {
                        while (this.nonExistingRegionFiles.size() >= MAX_NON_EXISTING_CACHE) {
                            this.nonExistingRegionFiles.removeLastLong();
                        }
                    }
                }
            }

            @Override
            public final boolean moonrise$doesRegionFileNotExistNoIO(final int chunkX, final int chunkZ) {
                return !this.doesRegionFilePossiblyExist(ChunkPos.pack(chunkX >> REGION_SHIFT, chunkZ >> REGION_SHIFT));
            }

            @Override
            public synchronized final RegionFile moonrise$getRegionFileIfLoaded(final int chunkX, final int chunkZ) {
                final Optional<RegionFile> ret = this.regionCache.getAndMoveToFirst(ChunkPos.pack(chunkX >> REGION_SHIFT, chunkZ >> REGION_SHIFT));
                return ret == null || ret.isEmpty() ? null : ret.get();
            }

            @Override
            public synchronized final RegionFile moonrise$getRegionFileIfExists(final int chunkX, final int chunkZ) throws IOException {
                return this.getRegionFile(new ChunkPos(chunkX, chunkZ), false);
            }

            @Override
            public final ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO.RegionDataController.WriteData moonrise$startWrite(
                final int chunkX, final int chunkZ, final CompoundTag compound
            ) throws IOException {
                if (compound == null) {
                    return new ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO.RegionDataController.WriteData(
                        compound, ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO.RegionDataController.WriteData.WriteResult.DELETE,
                        null, null
                    );
                }

                final ChunkPos pos = new ChunkPos(chunkX, chunkZ);
                final RegionFile regionFile = this.getRegionFile(pos, true);

                // note: not required to keep regionfile loaded after this call, as the write param takes a regionfile as input
                // (and, the regionfile parameter is unused for writing until the write call)
                final ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO.RegionDataController.WriteData writeData = ((ca.spottedleaf.moonrise.patches.chunk_system.storage.ChunkSystemRegionFile)regionFile).moonrise$startWrite(compound, pos);

                try { // Paper - implement RegionFileSizeException
                try {
                    NbtIo.write(compound, writeData.output());
                } finally {
                    writeData.output().close();
                }
                // Paper start - implement RegionFileSizeException
                } catch (final RegionFileSizeException ex) {
                    // note: it's OK if close() is called, as close() here will not issue a write to the RegionFile
                    // see startWrite
                    final int maxSize = RegionFile.MAX_CHUNK_SIZE / (1024 * 1024);
                    LOGGER.error("Chunk at (" + chunkX + "," + chunkZ + ") in regionfile '" + regionFile.getPath().toString() + "' exceeds max size of " + maxSize + "MiB, it has been deleted from disk.");
                    return new ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO.RegionDataController.WriteData(
                        compound, ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO.RegionDataController.WriteData.WriteResult.DELETE,
                        null, null
                    );
                }
                // Paper end - implement RegionFileSizeException

                return writeData;
            }

            @Override
            public final void moonrise$finishWrite(
                final int chunkX, final int chunkZ, final ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO.RegionDataController.WriteData writeData
            ) throws IOException {
                final ChunkPos pos = new ChunkPos(chunkX, chunkZ);
                if (writeData.result() == ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO.RegionDataController.WriteData.WriteResult.DELETE) {
                    final RegionFile regionFile = this.moonrise$getRegionFileIfExists(chunkX, chunkZ);
                    if (regionFile != null) {
                        regionFile.clear(pos);
                    } // else: didn't exist

                    return;
                }

                writeData.write().run(this.getRegionFile(pos, true));
            }

            @Override
            public final ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO.RegionDataController.ReadData moonrise$readData(
                final int chunkX, final int chunkZ
            ) throws IOException {
                final RegionFile regionFile = this.moonrise$getRegionFileIfExists(chunkX, chunkZ);

                // retrieve the count after reading under the regionfile lock, so that it matches the header the data was read with
                final int recalculateCount;
                final DataInputStream input;
                if (regionFile == null) {
                    recalculateCount = 0;
                    input = null;
                } else {
                    synchronized (regionFile) {
                        input = regionFile.getChunkDataInputStream(new ChunkPos(chunkX, chunkZ));
                        recalculateCount = ((ca.spottedleaf.moonrise.patches.chunk_system.storage.ChunkSystemRegionFile)regionFile).moonrise$getRecalculateCount();
                    }
                }

                if (input == null) {
                    return new ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO.RegionDataController.ReadData(
                        ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO.RegionDataController.ReadData.ReadResult.NO_DATA, null, null, recalculateCount
                    );
                }

                final ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO.RegionDataController.ReadData ret = new ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO.RegionDataController.ReadData(
                    ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO.RegionDataController.ReadData.ReadResult.HAS_DATA, input, null, recalculateCount
                );

                if (!(input instanceof ca.spottedleaf.moonrise.patches.chunk_system.util.stream.ExternalChunkStreamMarker)) {
                    // internal stream, which is fully read
                    return ret;
                }

                final CompoundTag syncRead = this.moonrise$finishRead(chunkX, chunkZ, ret);

                if (syncRead == null) {
                    // need to try again
                    return this.moonrise$readData(chunkX, chunkZ);
                }

                return new ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO.RegionDataController.ReadData(
                    ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO.RegionDataController.ReadData.ReadResult.SYNC_READ, null, syncRead, recalculateCount
                );
            }

            // if the return value is null, then the caller needs to re-try with a new call to readData()
            @Override
            public final CompoundTag moonrise$finishRead(
                final int chunkX, final int chunkZ, final ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO.RegionDataController.ReadData readData
            ) throws IOException {
                final CompoundTag ret;
                try {
                    ret = ca.spottedleaf.moonrise.patches.nbt_rw.FastNBTParser.nbtIoRead(readData.input()); // Paper - Optimize NBT reading/writing
                } finally {
                    readData.input().close();
                }

                if (!ca.spottedleaf.moonrise.patches.chunk_system.storage.RegionFileRecovery.isChunkStorage(this.info)) {
                    return ret;
                }

                final RegionFile regionFile = this.moonrise$getRegionFileIfExists(chunkX, chunkZ);
                if (regionFile == null || ((ca.spottedleaf.moonrise.patches.chunk_system.storage.ChunkSystemRegionFile)regionFile).moonrise$getRecalculateCount() != readData.recalculateCount()) {
                    // header was recalculated (or the regionfile was removed), so the data may be stale
                    return null;
                }

                final ChunkPos pos = new ChunkPos(chunkX, chunkZ);
                final ChunkPos storedPos = ca.spottedleaf.moonrise.patches.chunk_system.storage.RegionFileRecovery.getChunkCoordinate(ret);
                if (storedPos.equals(pos)) {
                    return ret;
                }

                LOGGER.error("Attempting to read chunk data at {} but got chunk data for {} instead! Attempting regionfile recalculation for regionfile {}", pos, storedPos, regionFile.getPath().toAbsolutePath());
                final Boolean recalc = ((ca.spottedleaf.moonrise.patches.chunk_system.storage.ChunkSystemRegionFile)regionFile).moonrise$tryRecalcHeader(readData.recalculateCount());
                if (recalc == null || recalc.booleanValue()) {
                    // some other thread re-calculated or we re-calculated
                    return null;
                }

                LOGGER.error("Can't recalculate regionfile header for regionfile {}", regionFile.getPath().toAbsolutePath());
                return ret;
            }
            // Paper end - rewrite chunk system

        """);
        source.replace("before RegionFileStorage/regionPath(ChunkPos)", "before RegionFileStorage/getRegionFile(ChunkPos, boolean)", "");
        source.replace("before RegionFileStorage/getRegionFile(ChunkPos, boolean)/call pack", "after RegionFileStorage/getRegionFile(ChunkPos, boolean)/call get", """
                // Paper start - rewrite chunk system
                synchronized (this) {
                    final long key = ChunkPos.pack(pos.x() >> REGION_SHIFT, pos.z() >> REGION_SHIFT);

                    final Optional<RegionFile> cached = this.regionCache.getAndMoveToFirst(key);
                    if (cached != null) {
                        if (cached.isPresent()) {
                            return cached.get();
                        }

                        if (!create) {
                            return null;
                        }
        """);
        source.replace("RegionFileStorage/getRegionFile(ChunkPos, boolean)/logical_complement [1/2]", """
                    if (!create && !this.doesRegionFilePossiblyExist(key)) {
        """);
        source.replace("after RegionFileStorage/getRegionFile(ChunkPos, boolean)/if [3/4]", "after RegionFileStorage/getRegionFile(ChunkPos, boolean)/if [1/4]", "");
        source.replace("before RegionFileStorage/getRegionFile(ChunkPos, boolean)/call regionPath", "before RegionFileStorage/getRegionFile(ChunkPos, boolean)/call createDirectoriesSafe", """
                    final Path regionPath = this.folder.resolve(getRegionFileName(pos.x(), pos.z()));

                    if (!create && !Files.isRegularFile(regionPath)) {
                        // unlike vanilla, do not cache Optional.empty() here: missing regions are tracked in
                        // nonExistingRegionFiles so that a read miss cannot evict a live RegionFile from the cache
                        this.markNonExisting(key);
                        return null;
                    }

                    final int cacheSize = io.papermc.paper.configuration.GlobalConfiguration.get() == null ? 256 : io.papermc.paper.configuration.GlobalConfiguration.get().misc.regionFileCacheSize; // Paper - Sanitise RegionFileCache and make configurable - Config not available during initial FileFixerUpper run

                    if (this.regionCache.size() >= cacheSize) {
                        final Optional<RegionFile> evicted = this.regionCache.removeLast();
                        if (evicted.isPresent()) {
                            evicted.get().close();
                        }
                    }

                    this.createRegionFile(key);

        """);
        source.replace("before RegionFileStorage/getRegionFile(ChunkPos, boolean)/newRegion", "after RegionFileStorage/getRegionFile(ChunkPos, boolean)/use newRegion [2/2]", """

                    final RegionFile ret = new RegionFile(this.info, regionPath, this.folder, this.sync);

                    this.regionCache.putAndMoveToFirst(key, Optional.of(ret));

                    return ret;
        """);
        source.insert("tail RegionFileStorage/getRegionFile(ChunkPos, boolean)", "        // Paper end - rewrite chunk system\n");
        source.replace("before RegionFileStorage/cache(long, Optional<RegionFile>)", "before RegionFileStorage/read(ChunkPos)", "");
        source.insert("before RegionFileStorage/read(ChunkPos)/call getChunkDataInputStream", """
                // Paper start - rewrite chunk system
                final CompoundTag serialisedChunkData;
        """);
        source.replace("RegionFileStorage/read(ChunkPos)/call read", """
                    serialisedChunkData = regionChunkInputStream == null ? null : ca.spottedleaf.moonrise.patches.nbt_rw.FastNBTParser.nbtIoRead(regionChunkInputStream);
        """);
        source.insert("after RegionFileStorage/read(ChunkPos)/try", """

                if (serialisedChunkData == null || !ca.spottedleaf.moonrise.patches.chunk_system.storage.RegionFileRecovery.isChunkStorage(this.info)) {
                    return serialisedChunkData;
                }

                final ChunkPos storedPos = ca.spottedleaf.moonrise.patches.chunk_system.storage.RegionFileRecovery.getChunkCoordinate(serialisedChunkData);
                if (storedPos.equals(pos)) {
                    return serialisedChunkData;
                }

                final RegionFile regionFile = this.getRegionFile(pos, false);
                if (regionFile == null) {
                    return serialisedChunkData;
                }

                LOGGER.error("Attempting to read chunk data at {} but got chunk data for {} instead! Attempting regionfile recalculation for regionfile {}", pos, storedPos, regionFile.getPath().toAbsolutePath());
                if (!((ca.spottedleaf.moonrise.patches.chunk_system.storage.ChunkSystemRegionFile)regionFile).moonrise$recalculateHeader()) {
                    LOGGER.error("Can't recalculate regionfile header for regionfile {}", regionFile.getPath().toAbsolutePath());
                    return serialisedChunkData;
                }

                // re-read directly, as the recalculated header only points to data at the correct position
                try (final DataInputStream input = regionFile.getChunkDataInputStream(pos)) {
                    return input == null ? null : ca.spottedleaf.moonrise.patches.nbt_rw.FastNBTParser.nbtIoRead(input);
                }
                // Paper end - rewrite chunk system
        """);
        source.insert("before RegionFileStorage/write(ChunkPos, CompoundTag)/logical_complement", """
                // Paper start - rewrite chunk system
                // if the RegionFile doesn't exist, no point in deleting from it
                if (value == null && this.moonrise$getRegionFileIfExists(pos.x(), pos.z()) == null) {
                    return;
                }
                // Paper end - rewrite chunk system
        """);
        source.replace("RegionFileStorage/write(ChunkPos, CompoundTag)/call getChunkDataOutputStream", """
                        // Paper - Only write if successful
                        DataOutputStream output = region.getChunkDataOutputStream(pos);
                        try { // Paper - Only write if successful
        """);
        source.insert("after RegionFileStorage/write(ChunkPos, CompoundTag)/call write", """
                            // Paper start - don't write garbage data to disk if writing serialization fails
                            output.close();
                        } catch (final RegionFileSizeException ex) {
                            region.clear(pos);
                            final int maxSize = RegionFile.MAX_CHUNK_SIZE / (1024 * 1024);
                            LOGGER.error("Chunk at ({},{}) in regionfile '{}' exceeds max size of {}MiB, it has been deleted from disk.", pos.x(), pos.z(), region.getPath().toString(), maxSize);
                            // Paper end - don't write garbage data to disk if writing serialization fails
        """);
        source.replace("before RegionFileStorage/close()/exception", "after RegionFileStorage/close()/call isEmpty", """
                // Paper start - rewrite chunk system
                synchronized (this) {
                    final ExceptionCollector<IOException> exceptionCollector = new ExceptionCollector<>();
                    for (final Optional<RegionFile> entry : this.regionCache.values()) {
                        if (entry.isEmpty()) {
                            continue;
                        }
        """);
        source.replace("before RegionFileStorage/close()/e", "after RegionFileStorage/close()/call add", """
                        } catch (final IOException ex) {
                            exceptionCollector.add(ex);
        """);
        source.insert("after RegionFileStorage/close()/if", "            exceptionCollector.throwIfPresent();\n");
        source.replace("after RegionFileStorage/close()/enhanced_for_loop", "after RegionFileStorage/close()/call throwIfPresent", """
                // Paper end - rewrite chunk system
        """);
        source.replace("before RegionFileStorage/flush()/call values", "after RegionFileStorage/flush()/call get", """
                // Paper start - rewrite chunk system
                synchronized (this) {
                    final ExceptionCollector<IOException> exceptionCollector = new ExceptionCollector<>();
                    for (final Optional<RegionFile> entry : this.regionCache.values()) {
                        if (entry.isEmpty()) {
                            continue;
                        }
                        try {
                            entry.get().flush();
                        } catch (final IOException ex) {
                            exceptionCollector.add(ex);
                        }
        """);
        source.insert("after RegionFileStorage/flush()/if", "            exceptionCollector.throwIfPresent();\n");
        source.insert("after RegionFileStorage/flush()/enhanced_for_loop", "        // Paper end - rewrite chunk system\n");
        source.insert("after RegionFileStorage/info()", """

            // Paper start - don't write garbage data to disk if writing serialization fails
            public static final class RegionFileSizeException extends RuntimeException {

                public RegionFileSizeException(final String message) {
                    super(message);
                }
            }
            // Paper end - don't write garbage data to disk if writing serialization fails
        """);
    }
}
