package io.papermc.paper.transforms.net.minecraft.world.level.chunk.storage;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RegionFileStorage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access NbtIo", """
        import net.minecraft.nbt.ListTag;
        """);
        source.insert("before access util", """
        import net.minecraft.nbt.Tag;
        """);
        source.replace("before RegionFileStorage/<init>(Path, boolean)", "head RegionFileStorage/<init>(Path, boolean)", """
            private final boolean isChunkData; // Paper

            protected RegionFileStorage(Path directory, boolean dsync) { // Paper - protected constructor
                // Paper start - add isChunkData param
                this(directory, dsync, false);
            }
            RegionFileStorage(Path directory, boolean dsync, boolean isChunkData) {
                this.isChunkData = isChunkData;
                // Paper end - add isChunkData param
        """);
        source.replace("before RegionFileStorage/getRegionFile(ChunkPos, boolean)", "head RegionFileStorage/getRegionFile(ChunkPos, boolean)", """
            // Paper start
            public static @Nullable ChunkPos getRegionFileCoordinates(Path file) {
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
                    if (this.regionCache.size() >= io.papermc.paper.configuration.GlobalConfiguration.get().misc.regionFileCacheSize) { // Paper - configurable
        """);
        source.replace("after RegionFileStorage/getRegionFile(ChunkPos, boolean)/j", "after RegionFileStorage/getRegionFile(ChunkPos, boolean)/plus", """
                    Path path1 = path.resolve("r." + j + "." + chunkcoordintpair.getRegionZ() + ".mca"); // Paper - diff on change
        """);
        source.replace("after RegionFileStorage/getRegionFile(ChunkPos, boolean)/call exists", "after RegionFileStorage/getRegionFile(ChunkPos, boolean)/regionfile1", """
                    RegionFile regionfile1 = new RegionFile(path1, this.folder, this.sync, this.isChunkData); // Paper - allow for chunk regionfiles to regen header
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

            private static final int DEFAULT_SIZE_THRESHOLD = 1024 * 8;
            private static final int OVERZEALOUS_TOTAL_THRESHOLD = 1024 * 64;
            private static final int OVERZEALOUS_THRESHOLD = 1024;
            private static int SIZE_THRESHOLD = DEFAULT_SIZE_THRESHOLD;
            private static void resetFilterThresholds() {
                SIZE_THRESHOLD = Math.max(1024 * 4, Integer.getInteger("Paper.FilterThreshhold", DEFAULT_SIZE_THRESHOLD));
            }
            static {
                resetFilterThresholds();
            }

            static boolean isOverzealous() {
                return SIZE_THRESHOLD == OVERZEALOUS_THRESHOLD;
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
                ListTag levelList = level.getList(key, 10);
                ListTag oversizedList = oversizedLevel.getList(oversizedKey, 10);

                if (!oversizedList.isEmpty()) {
                    levelList.addAll(oversizedList);
                    level.put(key, levelList);
                }
            }

            private static int getNBTSize(Tag nbtBase) {
                DataOutputStream test = new DataOutputStream(new org.apache.commons.io.output.NullOutputStream());
                try {
                    nbtBase.write(test);
                    return test.size();
                } catch (IOException e) {
                    e.printStackTrace();
                    return 0;
                }
            }

            // Paper End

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
                    printOversizedLog("Loading Oversized Chunk!", regionfile.regionFile, pos.x, pos.z);
                    return readOversizedChunk(regionfile, pos);
                }
                // Paper end
        """);
        source.insert("before RegionFileStorage/read(ChunkPos)/break", """
                            // Paper start - recover from corrupt regionfile header
                            if (this.isChunkData) {
                                ChunkPos chunkPos = ChunkSerializer.getChunkCoordinate(nbttagcompound);
                                if (!chunkPos.equals(pos)) {
                                    net.minecraft.server.MinecraftServer.LOGGER.error("Attempting to read chunk data at " + pos + " but got chunk data for " + chunkPos + " instead! Attempting regionfile recalculation for regionfile " + regionfile.regionFile.toAbsolutePath());
                                    if (regionfile.recalculateHeader()) {
                                        regionfile.fileLock.lock(); // otherwise we will unlock twice and only lock once.
                                        return this.read(pos, regionfile);
                                    }
                                    net.minecraft.server.MinecraftServer.LOGGER.error("Can't recalculate regionfile header, regenerating chunk " + pos + " for " + regionfile.regionFile.toAbsolutePath());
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
                RegionFile regionfile = this.getRegionFile(pos, nbt == null, true); // CraftBukkit // Paper // Paper start - rewrite chunk system
                if (nbt == null && regionfile == null) {
                    return;
                }
                // Paper end - rewrite chunk system
                try { // Paper
                int attempts = 0; Exception laste = null; while (attempts++ < 5) { try { // Paper
        """);
        source.insert("after RegionFileStorage/write(ChunkPos, CompoundTag)/type_cast", """
                        regionfile.setStatus(pos.x, pos.z, ChunkSerializer.getStatus(nbt)); // Paper - cache status on disk
                        regionfile.setOversized(pos.x, pos.z, false); // Paper - We don't do this anymore, mojang stores differently, but clear old meta flag if it exists to get rid of our own meta file once last oversized is gone
                        dataoutputstream.close(); // Paper - only write if successful
                    // Paper start - don't write garbage data to disk if writing serialization fails
                    } catch (RegionFileSizeException e) {
                        attempts = 5; // Don't retry
                        regionfile.clear(pos);
                        throw e;
                        // Paper end - don't write garbage data to disk if writing serialization fails
        """);
        source.replace("head RegionFileStorage/write(ChunkPos, CompoundTag)/block [7/9]", "before RegionFileStorage/write(ChunkPos, CompoundTag)/throwable1", """
                                //dataoutputstream.close(); // Paper - don't write garbage data to disk if writing serialization fails
        """);
        source.replace("after RegionFileStorage/write(ChunkPos, CompoundTag)/try [1/2]", "after RegionFileStorage/write(ChunkPos, CompoundTag)/if [3/3]", """
                    // Paper - move into try block to only write if successfully serialized
                }
                // Paper start
                return;
                } catch (Exception ex)  {
                    laste = ex;
                }
        """);
        source.insert("tail RegionFileStorage/write(ChunkPos, CompoundTag)", """
                if (laste != null) {
                    com.destroystokyo.paper.exception.ServerInternalException.reportInternalException(laste);
                    net.minecraft.server.MinecraftServer.LOGGER.error("Failed to save chunk " + pos, laste);
                }
                // Paper end
                } finally { // Paper start
                    regionfile.fileLock.unlock();
                } // Paper end
        """);
        source.replace("before RegionFileStorage/close()", "head RegionFileStorage/close()", """
            public synchronized void close() throws IOException { // Paper -> synchronized
        """);
        source.replace("before RegionFileStorage/flush()", "head RegionFileStorage/flush()", """
            public synchronized void flush() throws IOException { // Paper - synchronize
        """);
        source.insert("tail RegionFileStorage", """

            // Paper start
            public static final class RegionFileSizeException extends RuntimeException {

                public RegionFileSizeException(String message) {
                    super(message);
                }
            }
            // Paper end
        """);
    }
}
