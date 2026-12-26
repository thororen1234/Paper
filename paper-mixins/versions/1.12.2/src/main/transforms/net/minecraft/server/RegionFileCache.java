package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RegionFileCache implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before use com", """
        import com.destroystokyo.paper.exception.ServerInternalException;
        """);
        source.insert("after access Map", """
        import com.destroystokyo.paper.PaperConfig; // Paper
        import java.util.LinkedHashMap; // Paper
        """);
        source.replace("RegionFileCache/a", """
            public static final Map<File, RegionFile> a = new LinkedHashMap(PaperConfig.regionFileCacheSize, 0.75f, true); // Spigot - private -> public, Paper - HashMap -> LinkedHashMap
        """);
        source.insert("before RegionFileCache/a(File, int, int)", """
            public static synchronized RegionFile getRegionFile(File file, int i, int j) { return a(file, i, j); } // Paper - OBFHELPER
        """);
        source.replace("before RegionFileCache/a(File, int, int)/call size", "after RegionFileCache/a(File, int, int)/call a", """
                    if (RegionFileCache.a.size() >= PaperConfig.regionFileCacheSize) { // Paper
                        trimCache(); // Paper
        """);
        source.insert("before RegionFileCache/a()", """
            // Paper Start
            private static synchronized void trimCache() {
                Iterator<Map.Entry<File, RegionFile>> itr = RegionFileCache.a.entrySet().iterator();
                int count = RegionFileCache.a.size() - PaperConfig.regionFileCacheSize;
                while (count-- >= 0 && itr.hasNext()) {
                    try {
                        itr.next().getValue().c();
                    } catch (IOException ioexception) {
                        ioexception.printStackTrace();
                        ServerInternalException.reportInternalException(ioexception);
                    }
                    itr.remove();
                }
            }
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

            private static void writeRegion(File file, int x, int z, NBTTagCompound nbttagcompound) throws IOException {
                RegionFile regionfile = getRegionFile(file, x, z);

                DataOutputStream out = regionfile.getWriteStream(x & 31, z & 31);
                try {
                    NBTCompressedStreamTools.writeNBT(nbttagcompound, out);
                    out.close();
                    regionfile.setOversized(x, z, false);
                } catch (RegionFile.ChunkTooLargeException ignored) {
                    printOversizedLog("ChunkTooLarge! Someone is trying to duplicate.", file, x, z);
                    // Clone as we are now modifying it, don't want to corrupt the pending save state
                    nbttagcompound = (NBTTagCompound) nbttagcompound.clone();
                    // Filter out TileEntities and Entities
                    NBTTagCompound oversizedData = filterChunkData(nbttagcompound);
                    //noinspection SynchronizationOnLocalVariableOrMethodParameter
                    synchronized (regionfile) {
                        out = regionfile.getWriteStream(x & 31, z & 31);
                        NBTCompressedStreamTools.writeNBT(nbttagcompound, out);
                        try {
                            out.close();
                            // 2048 is below the min allowed, so it means we enter overzealous mode below
                            if (SIZE_THRESHOLD == OVERZEALOUS_THRESHOLD) {
                                resetFilterThresholds();
                            }
                        } catch (RegionFile.ChunkTooLargeException e) {
                            printOversizedLog("ChunkTooLarge even after reduction. Trying in overzealous mode.", file, x, z);
                            // Eek, major fail. We have retry logic, so reduce threshholds and fall back
                            SIZE_THRESHOLD = OVERZEALOUS_THRESHOLD;
                            throw e;
                        }

                        regionfile.writeOversizedData(x, z, oversizedData);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    throw e;
                }

            }

            private static NBTTagCompound filterChunkData(NBTTagCompound chunk) {
                NBTTagCompound oversizedLevel = new NBTTagCompound();
                NBTTagCompound level = chunk.getCompound("Level");
                filterChunkList(level, oversizedLevel, "Entities");
                filterChunkList(level, oversizedLevel, "TileEntities");
                NBTTagCompound oversized = new NBTTagCompound();
                oversized.set("Level", oversizedLevel);
                return oversized;
            }

            private static void filterChunkList(NBTTagCompound level, NBTTagCompound extra, String key) {
                NBTTagList list = level.getList(key, 10);
                NBTTagList newList = extra.getList(key, 10);
                int totalSize = 0;
                for (Iterator<NBTBase> iterator = list.list.iterator(); iterator.hasNext(); ) {
                    NBTBase object = iterator.next();
                    int nbtSize = getNBTSize(object);
                    if (nbtSize > SIZE_THRESHOLD || (SIZE_THRESHOLD == OVERZEALOUS_THRESHOLD && totalSize > OVERZEALOUS_TOTAL_THRESHOLD)) {
                        newList.add(object);
                        iterator.remove();
                    } else  {
                        totalSize += nbtSize;
                    }
                }
                level.set(key, list);
                extra.set(key, newList);
            }


            private static NBTTagCompound readOversizedChunk(RegionFile regionfile, int i, int j) throws IOException {
                synchronized (regionfile) {
                    try (DataInputStream datainputstream = regionfile.getReadStream(i & 31, j & 31)) {
                        NBTTagCompound oversizedData = regionfile.getOversizedData(i, j);
                        NBTTagCompound chunk = NBTCompressedStreamTools.readNBT(datainputstream);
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
                    oversizedList.list.forEach(levelList::add);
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
        source.insert("after RegionFileCache/a()/call printStackTrace", """
                        ServerInternalException.reportInternalException(ioexception); // Paper
        """);
        source.replace("before RegionFileCache/d(File, int, int)", "head RegionFileCache/d(File, int, int)", """
            // CraftBukkit start - call sites hoisted for synchronization
            public static NBTTagCompound d(File file, int i, int j) throws IOException { // Paper - remove synchronization
        """);
        source.insert("after RegionFileCache/d(File, int, int)/regionfile", """
                // Paper start
                if (regionfile.isOversized(i, j)) {
                    printOversizedLog("Loading Oversized Chunk!", file, i, j);
                    return readOversizedChunk(regionfile, i, j);
                }
                // Paper end
        """);
        source.replace("before RegionFileCache/d(File, int, int)/and", "tail RegionFileCache/d(File, int, int)", """
                DataInputStream datainputstream = regionfile.a(i & 31, j & 31);

                if (datainputstream == null) {
                    return null;
                }

                return NBTCompressedStreamTools.a(datainputstream);
        """);
        source.replace("before RegionFileCache/e(File, int, int)", "after RegionFileCache/e(File, int, int)/call a", """
            public static void e(File file, int i, int j, NBTTagCompound nbttagcompound) throws IOException { // Paper - remove synchronization
                writeRegion(file, i, j, nbttagcompound); // Paper - moved to own method
                // Paper start
        //      RegionFile regionfile = a(file, i, j);
        //
        //      DataOutputStream dataoutputstream = regionfile.b(i & 31, j & 31);
        //      NBTCompressedStreamTools.a(nbttagcompound, (java.io.DataOutput) dataoutputstream);
        //      dataoutputstream.close();
                // Paper end
            }
            // CraftBukkit end
        """);
        source.replace("before RegionFileCache/e(File, int, int)/and", "head RegionFileCache/chunkExists(File, int, int)", """
            public static boolean chunkExists(File file, int i, int j) { // Paper - remove synchronization
        """);
    }
}
