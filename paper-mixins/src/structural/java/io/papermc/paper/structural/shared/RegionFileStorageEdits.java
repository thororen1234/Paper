package io.papermc.paper.structural.shared;

import io.papermc.paper.structural.Source;

public final class RegionFileStorageEdits {

    private RegionFileStorageEdits() {
    }

    public static void logOversizedChunks(final Source source) {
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
    }
}
