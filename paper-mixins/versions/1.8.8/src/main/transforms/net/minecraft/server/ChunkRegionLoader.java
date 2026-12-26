package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkRegionLoader implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ChunkRegionLoader/a(World, int, int)", """
            // CraftBukkit start
            public boolean chunkExists(World world, int i, int j) {
                ChunkCoordIntPair chunkcoordintpair = new ChunkCoordIntPair(i, j);

                if (this.c.contains(chunkcoordintpair)) {
                    if (this.b.containsKey(chunkcoordintpair)) {
                        return true;
                    }
                }

                final RegionFile region = RegionFileCache.a(this.d, i, j, false); // PaperSpigot
                return region != null && region.chunkExists(i & 31, j & 31); // PaperSpigot
            }
            // CraftBukkit end

            // CraftBukkit start - Add async variant, provide compatibility
        """);
        source.insert("head ChunkRegionLoader/a(World, int, int)", """
                world.timings.syncChunkLoadDataTimer.startTiming(); // Spigot
                Object[] data = loadChunk(world, i, j);
                world.timings.syncChunkLoadDataTimer.stopTiming(); // Spigot
                if (data != null) {
                    Chunk chunk = (Chunk) data[0];
                    NBTTagCompound nbttagcompound = (NBTTagCompound) data[1];
                    loadEntities(chunk, nbttagcompound.getCompound("Level"), world);
                    return chunk;
                }

                return null;
            }

            public Object[] loadChunk(World world, int i, int j) throws IOException {
                // CraftBukkit end
        """);
        source.replace("before ChunkRegionLoader/a(World, int, int, NBTTagCompound)", "head ChunkRegionLoader/a(World, int, int, NBTTagCompound)", """
            protected Object[] a(World world, int i, int j, NBTTagCompound nbttagcompound) { // CraftBukkit - return Chunk -> Object[]
        """);
        source.insert("before ChunkRegionLoader/a(World, int, int, NBTTagCompound)/assignment", """

                            // CraftBukkit start - Have to move tile entities since we don't load them at this stage
                            NBTTagList tileEntities = nbttagcompound.getCompound("Level").getList("TileEntities", 10);
                            if (tileEntities != null) {
                                for (int te = 0; te < tileEntities.size(); te++) {
                                    NBTTagCompound tileEntity = (NBTTagCompound) tileEntities.get(te);
                                    int x = tileEntity.getInt("x") - chunk.locX * 16;
                                    int z = tileEntity.getInt("z") - chunk.locZ * 16;
                                    tileEntity.setInt("x", i * 16 + x);
                                    tileEntity.setInt("z", j * 16 + z);
                                }
                            }
                            // CraftBukkit end
        """);
        source.replace("before ChunkRegionLoader/a(World, int, int, NBTTagCompound)/return [3/3]", "tail ChunkRegionLoader/a(World, int, int, NBTTagCompound)/block [5/6]", """
                        // CraftBukkit start
                        Object[] data = new Object[2];
                        data[0] = chunk;
                        data[1] = nbttagcompound;
                        return data;
                        // CraftBukkit end
        """);
        source.replace("ChunkRegionLoader/a(World, NBTTagCompound)/or", """
                        // CraftBukkit start - fix broken blocks
                        // achar[l] = (char) (l1 << 12 | (abyte[l] & 255) << 4 | nibblearray.a(i1, j1, k1));

                        int ex =  l1;
                        int id = (abyte[l] & 255);
                        int data = nibblearray.a(i1, j1, k1);
                        int packed = ex << 12 | id << 4 | data;
                        if (Block.d.a(packed) == null) {
                            Block block = Block.getById(ex << 8 | id);
                            if (block != null) {
                                try {
                                    data = block.toLegacyData(block.fromLegacyData(data));
                                } catch (Exception ignored) {
                                    data = block.toLegacyData(block.getBlockData());
                                }
                                packed = ex << 12 | id << 4 | data;
                            }
                        }
                        achar[l] = (char) packed;
                        // CraftBukkit end
        """);
        source.insert("before ChunkRegionLoader/a(World, NBTTagCompound)/nbttaglist1", """
                // CraftBukkit start - End this method here and split off entity loading to another method
                return chunk;
            }

            public void loadEntities(Chunk chunk, NBTTagCompound nbttagcompound, World world) {
                // CraftBukkit end
                world.timings.syncChunkLoadEntitiesTimer.startTiming(); // Spigot
        """);
        source.replace("after ChunkRegionLoader/a(World, NBTTagCompound)/if [3/10]", "before ChunkRegionLoader/a(World, NBTTagCompound)/nbttaglist2", """
                world.timings.syncChunkLoadEntitiesTimer.stopTiming(); // Spigot
                world.timings.syncChunkLoadTileEntitiesTimer.startTiming(); // Spigot
        """);
        source.insert("after ChunkRegionLoader/a(World, NBTTagCompound)/if [6/10]", """
                world.timings.syncChunkLoadTileEntitiesTimer.stopTiming(); // Spigot
                world.timings.syncChunkLoadTileTicksTimer.startTiming(); // Spigot
        """);
        source.insert("after ChunkRegionLoader/a(World, NBTTagCompound)/if [8/10]", """
                world.timings.syncChunkLoadTileTicksTimer.stopTiming(); // Spigot
        """);
        source.replace("before ChunkRegionLoader/a(World, NBTTagCompound)/return", "tail ChunkRegionLoader/a(World, NBTTagCompound)", """
                // return chunk; // CraftBukkit
        """);
    }
}
