package io.papermc.paper.transforms.net.minecraft.world.level.chunk.storage;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RegionFileStorage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before RegionFileStorage", "after RegionFileStorage/use AutoCloseable", """
        public class RegionFileStorage implements AutoCloseable, ca.spottedleaf.moonrise.patches.chunk_system.io.ChunkSystemRegionFileStorage { // Paper - rewrite chunk system

            private static final org.slf4j.Logger LOGGER = com.mojang.logging.LogUtils.getLogger(); // Paper
        """);
        source.replace("before RegionFileStorage/<init>(RegionStorageInfo, Path, boolean)", "after RegionFileStorage/<init>(RegionStorageInfo, Path, boolean)/dsync", """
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
                return !this.doesRegionFilePossiblyExist(ChunkPos.asLong(chunkX >> REGION_SHIFT, chunkZ >> REGION_SHIFT));
            }

            @Override
            public synchronized final RegionFile moonrise$getRegionFileIfLoaded(final int chunkX, final int chunkZ) {
                return this.regionCache.getAndMoveToFirst(ChunkPos.asLong(chunkX >> REGION_SHIFT, chunkZ >> REGION_SHIFT));
            }

            @Override
            public synchronized final RegionFile moonrise$getRegionFileIfExists(final int chunkX, final int chunkZ) throws IOException {
                final long key = ChunkPos.asLong(chunkX >> REGION_SHIFT, chunkZ >> REGION_SHIFT);

                RegionFile ret = this.regionCache.getAndMoveToFirst(key);
                if (ret != null) {
                    return ret;
                }

                if (!this.doesRegionFilePossiblyExist(key)) {
                    return null;
                }

                if (this.regionCache.size() >= io.papermc.paper.configuration.GlobalConfiguration.get().misc.regionFileCacheSize) { // Paper
                    this.regionCache.removeLast().close();
                }

                final Path regionPath = this.folder.resolve(getRegionFileName(chunkX, chunkZ));

                if (!java.nio.file.Files.exists(regionPath)) {
                    this.markNonExisting(key);
                    return null;
                }

                this.createRegionFile(key);

                FileUtil.createDirectoriesSafe(this.folder);

                ret = new RegionFile(this.info, regionPath, this.folder, this.sync);

                this.regionCache.putAndMoveToFirst(key, ret);

                return ret;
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
                final RegionFile regionFile = this.getRegionFile(pos);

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

                writeData.write().run(this.getRegionFile(pos));
            }

            @Override
            public final ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO.RegionDataController.ReadData moonrise$readData(
                final int chunkX, final int chunkZ
            ) throws IOException {
                final RegionFile regionFile = this.moonrise$getRegionFileIfExists(chunkX, chunkZ);

                final DataInputStream input = regionFile == null ? null : regionFile.getChunkDataInputStream(new ChunkPos(chunkX, chunkZ));

                if (input == null) {
                    return new ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO.RegionDataController.ReadData(
                        ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO.RegionDataController.ReadData.ReadResult.NO_DATA, null, null
                    );
                }

                final ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO.RegionDataController.ReadData ret = new ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO.RegionDataController.ReadData(
                    ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO.RegionDataController.ReadData.ReadResult.HAS_DATA, input, null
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
                    ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO.RegionDataController.ReadData.ReadResult.SYNC_READ, null, syncRead
                );
            }

            // if the return value is null, then the caller needs to re-try with a new call to readData()
            @Override
            public final CompoundTag moonrise$finishRead(
                final int chunkX, final int chunkZ, final ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO.RegionDataController.ReadData readData
            ) throws IOException {
                try {
                    return NbtIo.read(readData.input());
                } finally {
                    readData.input().close();
                }
            }
            // Paper end - rewrite chunk system
            // Paper start - recalculate region file headers
            private final boolean isChunkData;

            public static boolean isChunkDataFolder(Path path) {
                return path.toFile().getName().equalsIgnoreCase("region");
            }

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

            protected RegionFileStorage(RegionStorageInfo storageKey, Path directory, boolean dsync) { // Paper - protected
        """);
        source.insert("tail RegionFileStorage/<init>(RegionStorageInfo, Path, boolean)", """
                this.isChunkData = isChunkDataFolder(this.folder); // Paper - recalculate region file headers
        """);
        source.replace("before RegionFileStorage/getRegionFile(ChunkPos, boolean)", "after RegionFileStorage/getRegionFile(ChunkPos, boolean)/regionfile", """
            // Paper start - rewrite chunk system
            public RegionFile getRegionFile(ChunkPos chunkcoordintpair) throws IOException {
                return this.getRegionFile(chunkcoordintpair, false);
            }
            // Paper end - rewrite chunk system
        """);
        source.replace("before RegionFileStorage/getRegionFile(ChunkPos, boolean)/not_equal_to", "after RegionFileStorage/getRegionFile(ChunkPos, boolean)/call close", """
            public RegionFile getRegionFile(ChunkPos chunkcoordintpair, boolean existingOnly) throws IOException { // CraftBukkit // Paper - public
                // Paper start - rewrite chunk system
                if (existingOnly) {
                    return this.moonrise$getRegionFileIfExists(chunkcoordintpair.x, chunkcoordintpair.z);
                }
                synchronized (this) {
                    final long key = ChunkPos.asLong(chunkcoordintpair.x >> REGION_SHIFT, chunkcoordintpair.z >> REGION_SHIFT);

                    RegionFile ret = this.regionCache.getAndMoveToFirst(key);
                    if (ret != null) {
                        return ret;
                    }

                    if (this.regionCache.size() >= io.papermc.paper.configuration.GlobalConfiguration.get().misc.regionFileCacheSize) { // Paper
                        this.regionCache.removeLast().close();
        """);
        source.insert("before RegionFileStorage/getRegionFile(ChunkPos, boolean)/use FileUtil", """
                    final Path regionPath = this.folder.resolve(getRegionFileName(chunkcoordintpair.x, chunkcoordintpair.z));

                    this.createRegionFile(key);

        """);
        source.replace("before RegionFileStorage/getRegionFile(ChunkPos, boolean)/path", "after RegionFileStorage/getRegionFile(ChunkPos, boolean)/access info", "");
        source.replace("before RegionFileStorage/getRegionFile(ChunkPos, boolean)/call putAndMoveToFirst", "tail RegionFileStorage/getRegionFile(ChunkPos, boolean)/block [3/4]", """
                    ret = new RegionFile(this.info, regionPath, this.folder, this.sync);

                    this.regionCache.putAndMoveToFirst(key, ret);

                    return ret;
                }
                // Paper end - rewrite chunk system
            }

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
        """);
        source.insert("before RegionFileStorage/read(ChunkPos)", """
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
                                ChunkPos chunkPos = SerializableChunkData.getChunkCoordinate(nbttagcompound);
                                if (!chunkPos.equals(pos)) {
                                    net.minecraft.server.MinecraftServer.LOGGER.error("Attempting to read chunk data at " + pos + " but got chunk data for " + chunkPos + " instead! Attempting regionfile recalculation for regionfile " + regionfile.getPath().toAbsolutePath());
                                    if (regionfile.recalculateHeader()) {
                                        return this.read(pos);
                                    }
                                    net.minecraft.server.MinecraftServer.LOGGER.error("Can't recalculate regionfile header, regenerating chunk " + pos + " for " + regionfile.getPath().toAbsolutePath());
                                    return null;
                                }
                            }
                            // Paper end - recover from corrupt regionfile header
        """);
        source.replace("before RegionFileStorage/write(ChunkPos, CompoundTag)", "after RegionFileStorage/write(ChunkPos, CompoundTag)/use this", """
            public void write(ChunkPos pos, @Nullable CompoundTag nbt) throws IOException { // Paper - rewrite chunk system - public
                RegionFile regionfile = this.getRegionFile(pos, nbt == null); // CraftBukkit // Paper - rewrite chunk system
                // Paper start - rewrite chunk system
                if (regionfile == null) {
                    // if the RegionFile doesn't exist, no point in deleting from it
                    return;
                }
                // Paper end - rewrite chunk system
        """);
        source.insert("before RegionFileStorage/write(ChunkPos, CompoundTag)/throwable", """
                        regionfile.setOversized(pos.x, pos.z, false); // Paper - We don't do this anymore, mojang stores differently, but clear old meta flag if it exists to get rid of our own meta file once last oversized is gone
                        // Paper start - don't write garbage data to disk if writing serialization fails
                        dataoutputstream.close(); // Only write if successful
                    } catch (final RegionFileSizeException ex) {
                        regionfile.clear(pos);
                        final int maxSize = RegionFile.MAX_CHUNK_SIZE / (1024 * 1024);
                        LOGGER.error("Chunk at (" + pos.x + "," + pos.z + ") in regionfile '" + regionfile.getPath().toString() + "' exceeds max size of " + maxSize + "MiB, it has been deleted from disk.");
                        return;
                        // Paper end - don't write garbage data to disk if writing serialization fails
        """);
        source.replace("head RegionFileStorage/write(ChunkPos, CompoundTag)/block [7/9]", "before RegionFileStorage/write(ChunkPos, CompoundTag)/throwable1", """
                                //dataoutputstream.close(); // Paper - don't write garbage data to disk if writing serialization fails
        """);
        source.replace("after RegionFileStorage/write(ChunkPos, CompoundTag)/try [1/2]", "after RegionFileStorage/write(ChunkPos, CompoundTag)/if [3/3]", """
                    // Paper - don't write garbage data to disk if writing serialization fails; move into try block to only write if successfully serialized
        """);
        source.replace("head RegionFileStorage/close()", "after RegionFileStorage/close()/call add", """
                // Paper start - rewrite chunk system
                synchronized (this) {
                    final ExceptionCollector<IOException> exceptionCollector = new ExceptionCollector<>();
                    for (final RegionFile regionFile : this.regionCache.values()) {
                        try {
                            regionFile.close();
                        } catch (final IOException ex) {
                            exceptionCollector.add(ex);
                        }
        """);
        source.replace("after RegionFileStorage/close()/try", "after RegionFileStorage/close()/while_loop", "");
        source.replace("before RegionFileStorage/close()/call throwIfPresent", "tail RegionFileStorage/close()", """
                    exceptionCollector.throwIfPresent();
                }
                // Paper end - rewrite chunk system
        """);
        source.replace("head RegionFileStorage/flush()", "after RegionFileStorage/flush()/call next", """
                // Paper start - rewrite chunk system
                synchronized (this) {
                    final ExceptionCollector<IOException> exceptionCollector = new ExceptionCollector<>();
                    for (final RegionFile regionFile : this.regionCache.values()) {
                        try {
                            regionFile.flush();
                        } catch (final IOException ex) {
                            exceptionCollector.add(ex);
                        }
                    }
        """);
        source.replace("RegionFileStorage/flush()/call flush", """
                    exceptionCollector.throwIfPresent();
        """);
        source.insert("after RegionFileStorage/flush()/while_loop", """
                // Paper end - rewrite chunk system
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
