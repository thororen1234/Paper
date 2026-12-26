package io.papermc.paper.transforms.net.minecraft.world.level.chunk.storage;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RegionFileStorage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after RegionFileStorage/sync", """
            private final boolean isChunkData; // Paper
        """);
        source.replace("before RegionFileStorage/<init>(RegionStorageInfo, Path, boolean)", "head RegionFileStorage/<init>(RegionStorageInfo, Path, boolean)", """
            // Paper start - cache regionfile does not exist state
            static final int MAX_NON_EXISTING_CACHE = 1024 * 64;
            private final it.unimi.dsi.fastutil.longs.LongLinkedOpenHashSet nonExistingRegionFiles = new it.unimi.dsi.fastutil.longs.LongLinkedOpenHashSet();
            private synchronized boolean doesRegionFilePossiblyExist(long position) {
                if (this.nonExistingRegionFiles.contains(position)) {
                    this.nonExistingRegionFiles.addAndMoveToFirst(position);
                    return false;
                }
                return true;
            }

            private synchronized void createRegionFile(long position) {
                this.nonExistingRegionFiles.remove(position);
            }

            private synchronized void markNonExisting(long position) {
                if (this.nonExistingRegionFiles.addAndMoveToFirst(position)) {
                    while (this.nonExistingRegionFiles.size() >= MAX_NON_EXISTING_CACHE) {
                        this.nonExistingRegionFiles.removeLastLong();
                    }
                }
            }

            public synchronized boolean doesRegionFileNotExistNoIO(ChunkPos pos) {
                long key = ChunkPos.asLong(pos.getRegionX(), pos.getRegionZ());
                return !this.doesRegionFilePossiblyExist(key);
            }
            // Paper end - cache regionfile does not exist state

            protected RegionFileStorage(RegionStorageInfo storageKey, Path directory, boolean dsync) { // Paper - protected constructor
                // Paper start - add isChunkData param
                this(storageKey, directory, dsync, false);
            }
            RegionFileStorage(RegionStorageInfo storageKey, Path directory, boolean dsync, boolean isChunkData) {
                this.isChunkData = isChunkData;
                // Paper end - add isChunkData param
        """);
        source.replace("before RegionFileStorage/getRegionFile(ChunkPos, boolean)", "after RegionFileStorage/getRegionFile(ChunkPos, boolean)/i", """
            // Paper start
            @Nullable
            public static ChunkPos getRegionFileCoordinates(Path file) {
                String fileName = file.getFileName().toString();
                if (!fileName.startsWith("r.") || !fileName.endsWith(".mca")) {
                    return null;
                }

                String[] split = fileName.split("\\\\.");

                if (split.length != 4) {
                    return null;
                }

                try {
                    int x = Integer.parseInt(split[1]);
                    int z = Integer.parseInt(split[2]);

                    return new ChunkPos(x << 5, z << 5);
                } catch (NumberFormatException ex) {
                    return null;
                }
            }
            // Paper end

            // Paper start
            public synchronized RegionFile getRegionFileIfLoaded(ChunkPos chunkcoordintpair) {
                return this.regionCache.getAndMoveToFirst(ChunkPos.asLong(chunkcoordintpair.getRegionX(), chunkcoordintpair.getRegionZ()));
            }

            public synchronized boolean chunkExists(ChunkPos pos) throws IOException {
                RegionFile regionfile = getRegionFile(pos, true);

                return regionfile != null ? regionfile.hasChunk(pos) : false;
            }

            public synchronized RegionFile getRegionFile(ChunkPos chunkcoordintpair, boolean existingOnly) throws IOException { // CraftBukkit
                return this.getRegionFile(chunkcoordintpair, existingOnly, false);
            }
            public synchronized RegionFile getRegionFile(ChunkPos chunkcoordintpair, boolean existingOnly, boolean lock) throws IOException {
                // Paper end
                long i = ChunkPos.asLong(chunkcoordintpair.getRegionX(), chunkcoordintpair.getRegionZ()); final long regionPos = i; // Paper - OBFHELPER
        """);
        source.insert("after RegionFileStorage/getRegionFile(ChunkPos, boolean)/not_equal_to", """
                    // Paper start
                    if (lock) {
                        // must be in this synchronized block
                        regionfile.fileLock.lock();
                    }
                    // Paper end
        """);
        source.replace("RegionFileStorage/getRegionFile(ChunkPos, boolean)/call size", """
                    // Paper start - cache regionfile does not exist state
                    if (existingOnly && !this.doesRegionFilePossiblyExist(regionPos)) {
                        return null;
                    }
                    // Paper end - cache regionfile does not exist state
                    if (this.regionCache.size() >= io.papermc.paper.configuration.GlobalConfiguration.get().misc.regionFileCacheSize) { // Paper - Sanitise RegionFileCache and make configurable
        """);
        source.replace("before RegionFileStorage/getRegionFile(ChunkPos, boolean)/call createDirectoriesSafe", "before RegionFileStorage/getRegionFile(ChunkPos, boolean)/path", """
                    // Paper - only create directory if not existing only - moved down
        """);
        source.replace("after RegionFileStorage/getRegionFile(ChunkPos, boolean)/j", "after RegionFileStorage/getRegionFile(ChunkPos, boolean)/regionfile1", """
                    Path path1 = path.resolve("r." + j + "." + chunkcoordintpair.getRegionZ() + ".mca"); // Paper - diff on change
                    if (existingOnly && !java.nio.file.Files.exists(path1)) { // Paper start - cache regionfile does not exist state
                        this.markNonExisting(regionPos);
                        return null; // CraftBukkit
                    } else {
                        this.createRegionFile(regionPos);
                    }
                    // Paper end - cache regionfile does not exist state
                    FileUtil.createDirectoriesSafe(this.folder); // Paper - only create directory if not existing only - moved from above
                    RegionFile regionfile1 = new RegionFile(this.info, path1, this.folder, this.sync, this.isChunkData); // Paper - allow for chunk regionfiles to regen header
        """);
        source.insert("after RegionFileStorage/getRegionFile(ChunkPos, boolean)/call putAndMoveToFirst", """
                    // Paper start
                    if (lock) {
                        // must be in this synchronized block
                        regionfile1.fileLock.lock();
                    }
                    // Paper end
        """);
        source.insert("before RegionFileStorage/read(ChunkPos)", """
            // Paper start
            private static void printOversizedLog(String msg, Path file, int x, int z) {
                org.apache.logging.log4j.LogManager.getLogger().fatal(msg + " (" + file.toString().replaceAll(".+[\\\\\\\\/]", "") + " - " + x + "," + z + ") Go clean it up to remove this message. /minecraft:tp " + (x<<4)+" 128 "+(z<<4) + " - DO NOT REPORT THIS TO PAPER - You may ask for help on Discord, but do not file an issue. These error messages can not be removed.");
            }

            private static CompoundTag readOversizedChunk(RegionFile regionfile, ChunkPos chunkCoordinate) throws IOException {
                synchronized (regionfile) {
                    try (DataInputStream datainputstream = regionfile.getChunkDataInputStream(chunkCoordinate)) {
                        CompoundTag oversizedData = regionfile.getOversizedData(chunkCoordinate.x, chunkCoordinate.z);
                        CompoundTag chunk = NbtIo.read((DataInput) datainputstream);
                        if (oversizedData == null) {
                            return chunk;
                        }
                        CompoundTag oversizedLevel = oversizedData.getCompound("Level");

                        mergeChunkList(chunk.getCompound("Level"), oversizedLevel, "Entities", "Entities");
                        mergeChunkList(chunk.getCompound("Level"), oversizedLevel, "TileEntities", "TileEntities");

                        return chunk;
                    } catch (Throwable throwable) {
                        throwable.printStackTrace();
                        throw throwable;
                    }
                }
            }

            private static void mergeChunkList(CompoundTag level, CompoundTag oversizedLevel, String key, String oversizedKey) {
                net.minecraft.nbt.ListTag levelList = level.getList(key, net.minecraft.nbt.Tag.TAG_COMPOUND);
                net.minecraft.nbt.ListTag oversizedList = oversizedLevel.getList(oversizedKey, net.minecraft.nbt.Tag.TAG_COMPOUND);

                if (!oversizedList.isEmpty()) {
                    levelList.addAll(oversizedList);
                    level.put(key, levelList);
                }
            }
            // Paper end

        """);
        source.replace("before RegionFileStorage/read(ChunkPos)/regionfile", "before RegionFileStorage/read(ChunkPos)/equal_to", """
                RegionFile regionfile = this.getRegionFile(pos, true, true); // Paper
        """);
        source.insert("after RegionFileStorage/read(ChunkPos)/if [1/5]", """
                // Paper start - Add regionfile parameter
                return this.read(pos, regionfile);
            }
            public CompoundTag read(ChunkPos pos, RegionFile regionfile) throws IOException {
                // We add the regionfile parameter to avoid the potential deadlock (on fileLock) if we went back to obtain a regionfile
                // if we decide to re-read
                // Paper end
        """);
        source.insert("before RegionFileStorage/read(ChunkPos)/datainputstream", """
                try { // Paper
        """);
        source.insert("before RegionFileStorage/read(ChunkPos)/nbttagcompound", """
                // Paper start
                if (regionfile.isOversized(pos.x, pos.z)) {
                    printOversizedLog("Loading Oversized Chunk!", regionfile.getPath(), pos.x, pos.z);
                    return readOversizedChunk(regionfile, pos);
                }
                // Paper end
        """);
        source.insert("before RegionFileStorage/read(ChunkPos)/break", """
                            // Paper start - recover from corrupt regionfile header
                            if (this.isChunkData) {
                                ChunkPos chunkPos = ChunkSerializer.getChunkCoordinate(nbttagcompound);
                                if (!chunkPos.equals(pos)) {
                                    net.minecraft.server.MinecraftServer.LOGGER.error("Attempting to read chunk data at " + pos + " but got chunk data for " + chunkPos + " instead! Attempting regionfile recalculation for regionfile " + regionfile.getPath().toAbsolutePath());
                                    if (regionfile.recalculateHeader()) {
                                        regionfile.fileLock.lock(); // otherwise we will unlock twice and only lock once.
                                        return this.read(pos, regionfile);
                                    }
                                    net.minecraft.server.MinecraftServer.LOGGER.error("Can't recalculate regionfile header, regenerating chunk " + pos + " for " + regionfile.getPath().toAbsolutePath());
                                    return null;
                                }
                            }
                            // Paper end - recover from corrupt regionfile header
        """);
        source.insert("tail RegionFileStorage/read(ChunkPos)", """
                } finally { // Paper start
                    regionfile.fileLock.unlock();
                } // Paper end
        """);
        source.replace("head RegionFileStorage/write(ChunkPos, CompoundTag)", "after RegionFileStorage/write(ChunkPos, CompoundTag)/regionfile", """
                // Paper start - rewrite chunk system
                RegionFile regionfile = this.getRegionFile(pos, nbt == null, true); // CraftBukkit
                if (nbt == null && regionfile == null) {
                    return;
                }
                try { // Try finally to unlock the region file
                // Paper end - rewrite chunk system
                // Paper start - Chunk save reattempt
                int attempts = 0;
                Exception lastException = null;
                while (attempts++ < 5) { try {
                // Paper end - Chunk save reattempt
        """);
        source.insert("after RegionFileStorage/write(ChunkPos, CompoundTag)/type_cast", """
                        regionfile.setStatus(pos.x, pos.z, ChunkSerializer.getStatus(nbt)); // Paper - Cache chunk status
                        regionfile.setOversized(pos.x, pos.z, false); // Paper - We don't do this anymore, mojang stores differently, but clear old meta flag if it exists to get rid of our own meta file once last oversized is gone
                        // Paper start - don't write garbage data to disk if writing serialization fails
                        dataoutputstream.close(); // Only write if successful
                    } catch (final RegionFileSizeException e) {
                        attempts = 5; // Don't retry
                        regionfile.clear(pos);
                        throw e;
                        // Paper end - don't write garbage data to disk if writing serialization fails
        """);
        source.replace("head RegionFileStorage/write(ChunkPos, CompoundTag)/block [7/9]", "before RegionFileStorage/write(ChunkPos, CompoundTag)/throwable1", """
                                //dataoutputstream.close(); // Paper - don't write garbage data to disk if writing serialization fails
        """);
        source.replace("after RegionFileStorage/write(ChunkPos, CompoundTag)/try [1/2]", "tail RegionFileStorage/write(ChunkPos, CompoundTag)/block [9/9]", """
                    // Paper - don't write garbage data to disk if writing serialization fails; move into try block to only write if successfully serialized
                }
                // Paper start - Chunk save reattempt
                        return;
                    } catch (Exception ex)  {
                        lastException = ex;
        """);
        source.insert("tail RegionFileStorage/write(ChunkPos, CompoundTag)", """
                if (lastException != null) {
                    com.destroystokyo.paper.exception.ServerInternalException.reportInternalException(lastException);
                    net.minecraft.server.MinecraftServer.LOGGER.error("Failed to save chunk {}", pos, lastException);
                }
                // Paper end - Chunk save reattempt
                // Paper start - rewrite chunk system
                } finally {
                    regionfile.fileLock.unlock();
                }
                // Paper end - rewrite chunk system
        """);
        source.replace("before RegionFileStorage/close()", "head RegionFileStorage/close()", """
            public synchronized void close() throws IOException { // Paper -> synchronized
        """);
        source.replace("before RegionFileStorage/flush()", "head RegionFileStorage/flush()", """
            public synchronized void flush() throws IOException { // Paper - synchronize
        """);
        source.insert("tail RegionFileStorage", """

            // Paper start - don't write garbage data to disk if writing serialization fails
            public static final class RegionFileSizeException extends RuntimeException {

                public RegionFileSizeException(String message) {
                    super(message);
                }
            }
            // Paper end - don't write garbage data to disk if writing serialization fails
        """);
    }
}
