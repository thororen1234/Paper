package io.papermc.paper.transforms.net.minecraft.world.level.chunk.storage;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RegionFileCache implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """
        import net.minecraft.nbt.NBTBase;
        """);
        source.insert("before access util", """
        import net.minecraft.nbt.NBTTagList;
        import net.minecraft.server.MinecraftServer;
        """);
        source.replace("before RegionFileCache", "head RegionFileCache", """
        public class RegionFileCache implements AutoCloseable { // Paper - no final
        """);
        source.replace("before RegionFileCache/getFile(ChunkCoordIntPair)", "head RegionFileCache/getFile(ChunkCoordIntPair)", """

            // Paper start
            public static ChunkCoordIntPair getRegionFileCoordinates(File file) {
                String fileName = file.getName();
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

                    return new ChunkCoordIntPair(x << 5, z << 5);
                } catch (NumberFormatException ex) {
                    return null;
                }
            }

            public synchronized RegionFile getRegionFileIfLoaded(ChunkCoordIntPair chunkcoordintpair) { // Paper - synchronize for async io
                return this.cache.getAndMoveToFirst(ChunkCoordIntPair.pair(chunkcoordintpair.getRegionX(), chunkcoordintpair.getRegionZ()));
            }

            // Paper end
            public synchronized RegionFile getFile(ChunkCoordIntPair chunkcoordintpair, boolean existingOnly) throws IOException { // CraftBukkit // Paper - private >  public, synchronize
                // Paper start - add lock parameter
                return this.getFile(chunkcoordintpair, existingOnly, false);
            }
            public synchronized RegionFile getFile(ChunkCoordIntPair chunkcoordintpair, boolean existingOnly, boolean lock) throws IOException {
                // Paper end
        """);
        source.insert("after RegionFileCache/getFile(ChunkCoordIntPair)/not_equal_to", """
                    // Paper start
                    if (lock) {
                        // must be in this synchronized block
                        regionfile.fileLock.lock();
                    }
                    // Paper end
        """);
        source.replace("RegionFileCache/getFile(ChunkCoordIntPair)/call size", """
                    if (this.cache.size() >= com.destroystokyo.paper.PaperConfig.regionFileCacheSize) { // Paper - configurable
        """);
        source.insert("after RegionFileCache/getFile(ChunkCoordIntPair)/file", """
                    if (existingOnly && !file.exists()) return null; // CraftBukkit
        """);
        source.insert("after RegionFileCache/getFile(ChunkCoordIntPair)/call putAndMoveToFirst", """
                    // Paper start
                    if (lock) {
                        // must be in this synchronized block
                        regionfile1.fileLock.lock();
                    }
                    // Paper end
        """);
        source.insert("before RegionFileCache/read(ChunkCoordIntPair)", """
            // Paper start
            private static void printOversizedLog(String msg, File file, int x, int z) {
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


            private static NBTTagCompound readOversizedChunk(RegionFile regionfile, ChunkCoordIntPair chunkCoordinate) throws IOException {
                synchronized (regionfile) {
                    try (DataInputStream datainputstream = regionfile.getReadStream(chunkCoordinate)) {
                        NBTTagCompound oversizedData = regionfile.getOversizedData(chunkCoordinate.x, chunkCoordinate.z);
                        NBTTagCompound chunk = NBTCompressedStreamTools.readNBT((DataInput) datainputstream);
                        if (oversizedData == null) {
                            return chunk;
                        }
                        NBTTagCompound oversizedLevel = oversizedData.getCompound("Level");
                        NBTTagCompound level = chunk.getCompound("Level");

                        mergeChunkList(level, oversizedLevel, "Entities");
                        mergeChunkList(level, oversizedLevel, "TileEntities");

                        chunk.set("Level", level);

                        return chunk;
                    } catch (Throwable throwable) {
                        throwable.printStackTrace();
                        throw throwable;
                    }
                }
            }

            private static void mergeChunkList(NBTTagCompound level, NBTTagCompound oversizedLevel, String key) {
                NBTTagList levelList = level.getList(key, 10);
                NBTTagList oversizedList = oversizedLevel.getList(key, 10);

                if (!oversizedList.isEmpty()) {
                    levelList.addAll(oversizedList);
                    level.set(key, levelList);
                }
            }

            private static int getNBTSize(NBTBase nbtBase) {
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
        source.replace("after RegionFileCache/read(ChunkCoordIntPair)/modifiers", "after RegionFileCache/read(ChunkCoordIntPair)/regionfile", """
                // CraftBukkit start - SPIGOT-5680: There's no good reason to preemptively create files on read, save that for writing
                RegionFile regionfile = this.getFile(chunkcoordintpair, true, true); // Paper
                if (regionfile == null) {
                    return null;
                }
                // CraftBukkit end
                try { // Paper
        """);
        source.insert("before RegionFileCache/read(ChunkCoordIntPair)/throwable", """
                // Paper start
                if (regionfile.isOversized(chunkcoordintpair.x, chunkcoordintpair.z)) {
                    printOversizedLog("Loading Oversized Chunk!", regionfile.file, chunkcoordintpair.x, chunkcoordintpair.z);
                    return readOversizedChunk(regionfile, chunkcoordintpair);
                }
                // Paper end
        """);
        source.insert("tail RegionFileCache/read(ChunkCoordIntPair)", """
                } finally { // Paper start
                    regionfile.fileLock.unlock();
                } // Paper end
        """);
        source.replace("head RegionFileCache/write(ChunkCoordIntPair, NBTTagCompound)", "before RegionFileCache/write(ChunkCoordIntPair, NBTTagCompound)/call c", """
                RegionFile regionfile = this.getFile(chunkcoordintpair, false, true); // CraftBukkit // Paper
                try { // Paper
                int attempts = 0; Exception laste = null; while (attempts++ < 5) { try { // Paper
        """);
        source.insert("after RegionFileCache/write(ChunkCoordIntPair, NBTTagCompound)/call a", """
                    regionfile.setStatus(chunkcoordintpair.x, chunkcoordintpair.z, ChunkRegionLoader.getStatus(nbttagcompound)); // Paper - cache status on disk
                    regionfile.setOversized(chunkcoordintpair.x, chunkcoordintpair.z, false); // Paper - We don't do this anymore, mojang stores differently, but clear old meta flag if it exists to get rid of our own meta file once last oversized is gone
        """);
        source.insert("tail RegionFileCache/write(ChunkCoordIntPair, NBTTagCompound)", """
                    // Paper start
                    return;
                } catch (Exception ex)  {
                    laste = ex;
                }
                }

                if (laste != null) {
                    com.destroystokyo.paper.exception.ServerInternalException.reportInternalException(laste);
                    MinecraftServer.LOGGER.error("Failed to save chunk", laste);
                }
                // Paper end
                } finally { // Paper start
                    regionfile.fileLock.unlock();
                } // Paper end
        """);
        source.replace("before RegionFileCache/close()", "head RegionFileCache/close()", """
            public synchronized void close() throws IOException { // Paper -> synchronized
        """);
        source.insert("tail RegionFileCache", """

            // CraftBukkit start
            public synchronized boolean chunkExists(ChunkCoordIntPair pos) throws IOException { // Paper - synchronize
                RegionFile regionfile = getFile(pos, true);

                return regionfile != null ? regionfile.chunkExists(pos) : false;
            }
            // CraftBukkit end
        """);
    }
}
