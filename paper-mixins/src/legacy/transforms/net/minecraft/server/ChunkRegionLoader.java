package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkRegionLoader implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """
        import java.util.concurrent.ConcurrentLinkedQueue; // Paper
        """);
        source.insert("before ChunkRegionLoader/a", """
            private ConcurrentLinkedQueue<QueuedChunk> queue = new ConcurrentLinkedQueue<>(); // Paper - Chunk queue improvements
            private final Object lock = new Object(); // Paper - Chunk queue improvements
        """);
        source.replace("after ChunkRegionLoader/b", "after ChunkRegionLoader/c", """
            //private final Set<ChunkCoordIntPair> c = Collections.newSetFromMap(new ConcurrentHashMap()); // Paper - Chunk queue improvements
        """);
        source.insert("before ChunkRegionLoader/a(World, int, int)",
        //? if >= 1.11.2 {
            """
            // Paper start
            private long queuedSaves = 0;
            private final java.util.concurrent.atomic.AtomicLong processedSaves = new java.util.concurrent.atomic.AtomicLong(0L);
            public int getQueueSize() { return queue.size(); }
            public long getQueuedSaves() { return queuedSaves; }
            public long getProcessedSaves() { return processedSaves.longValue(); }
            // Paper end

            // CraftBukkit start - Add async variant, provide compatibility
        """);
        //?} else {
        /*    """
            // CraftBukkit start
            // Paper start
            private long queuedSaves = 0;
            private final java.util.concurrent.atomic.AtomicLong processedSaves = new java.util.concurrent.atomic.AtomicLong(0L);
            public int getQueueSize() { return queue.size(); }
            public long getQueuedSaves() { return queuedSaves; }
            public long getProcessedSaves() { return processedSaves.longValue(); }
            // Paper end
            public boolean chunkExists(World world, int i, int j) {
                ChunkCoordIntPair chunkcoordintpair = new ChunkCoordIntPair(i, j);

                //if (this.c.contains(chunkcoordintpair)) { // Paper - Chunk queue improvements
                    if (this.b.containsKey(chunkcoordintpair)) {
                        return true;
                    }
                //} // Paper - Chunk queue improvements

                // Paper start - Don't create region files when checking that they exist
                final RegionFile region = RegionFileCache.a(this.d, i, j, false);
                return region != null && region.chunkExists(i & 31, j & 31);
                // Paper end
            }
            // CraftBukkit end

            // CraftBukkit start - Add async variant, provide compatibility
        """);
        *///?}
        source.insert("after ChunkRegionLoader/a(World, int, int)/i", """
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
        //? if >= 1.11.2 {
        source.replace("ChunkRegionLoader/a(World, int, int)/call d", """
                    // CraftBukkit start
                    nbttagcompound = RegionFileCache.d(this.d, i, j);
        """);
        //?} else {
        /*source.replace("ChunkRegionLoader/a(World, int, int)/call c", """
                    // CraftBukkit start
                    nbttagcompound = RegionFileCache.c(this.d, i, j);
        """);
        *///?}
        source.replace("before ChunkRegionLoader/a(World, int, int)/if [2/2]", "head ChunkRegionLoader/a(World, int, int)/block [3/3]", """
                    if (nbttagcompound == null) {
        """);
        source.replace("ChunkRegionLoader/a(World, int, int)/assignment", """
                    nbttagcompound = this.e.a((DataConverterType) DataConverterTypes.CHUNK, nbttagcompound);
                    // CraftBukkit end
        """);
        //? if >= 1.11.2 {
        source.replace("before ChunkRegionLoader/a(int, int)", "head ChunkRegionLoader/a(int, int)", """
            public boolean a(int i, int j) { // PAIL chunkExists (also in IChunkLoader)
        """);
        source.replace("head ChunkRegionLoader/a(World, int, int, NBTTagCompound)", "after ChunkRegionLoader/a(World, int, int, NBTTagCompound)/i",
        //?} else {
        /*source.replace("before ChunkRegionLoader/a(World, int, int, NBTTagCompound)", "head ChunkRegionLoader/a(World, int, int, NBTTagCompound)",
        *///?}
            """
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
        source.replace("head ChunkRegionLoader/a(ChunkCoordIntPair, NBTTagCompound)", "before ChunkRegionLoader/a(ChunkCoordIntPair, NBTTagCompound)/call put", """
                synchronized (lock) {  // Paper - Chunk queue improvements
        """);
        source.insert("after ChunkRegionLoader/a(ChunkCoordIntPair, NBTTagCompound)/if", """
                queuedSaves++; // Paper
                queue.add(new QueuedChunk(chunkcoordintpair, nbttagcompound)); // Paper - Chunk queue improvements
        """);
        source.replace("head ChunkRegionLoader/c()", "after ChunkRegionLoader/c()/call isEmpty", """
                // Paper start - Chunk queue improvements
                QueuedChunk chunk = queue.poll();
                if (chunk == null) {
                    // Paper - end
        """);
        source.replace("ChunkRegionLoader/c()/call next", """
                    ChunkCoordIntPair chunkcoordintpair = chunk.coords; // Paper - Chunk queue improvements
                    processedSaves.incrementAndGet(); // Paper
        """);
        source.replace("before ChunkRegionLoader/c()/call add", "after ChunkRegionLoader/c()/nbttagcompound", """
                        //this.c.add(chunkcoordintpair);
                        NBTTagCompound nbttagcompound = chunk.compound; // Paper - Chunk queue improvements
        """);
        source.insert("after ChunkRegionLoader/c()/not_equal_to", """
                            int attempts = 0; Exception laste = null; while (attempts++ < 5) { // Paper
        """);
        source.insert("after ChunkRegionLoader/c()/call b", """
                                laste = null; break; // Paper
        """);
        source.replace("after ChunkRegionLoader/c()/exception", "after ChunkRegionLoader/c()/call error", """
                                //ChunkRegionLoader.a.error("Failed to save chunk", exception); // Paper
                                laste = exception; // Paper
        """);
        source.insert("after ChunkRegionLoader/c()/catch", """
                            try {Thread.sleep(10);} catch (InterruptedException e) {e.printStackTrace();} } // Paper
                            if (laste != null) { com.destroystokyo.paper.exception.ServerInternalException.reportInternalException(laste); MinecraftServer.LOGGER.error("Failed to save chunk", laste); } // Paper
        """);
        source.insert("after ChunkRegionLoader/c()/if [3/3]", """
                        synchronized (lock) { if (this.b.get(chunkcoordintpair) == nbttagcompound) { this.b.remove(chunkcoordintpair); } }// Paper - This will not equal if a newer version is still pending
        """);
        source.replace("head ChunkRegionLoader/c()/block [9/9]", "tail ChunkRegionLoader/c()/block [9/9]", """
                        //this.c.remove(chunkcoordintpair); // Paper
        """);
        //? if >= 1.11.2 {
        source.replace("head ChunkRegionLoader/b(ChunkCoordIntPair, NBTTagCompound)", "after ChunkRegionLoader/b(ChunkCoordIntPair, NBTTagCompound)/call e", """
                // CraftBukkit start
                RegionFileCache.e(this.d, chunkcoordintpair.x, chunkcoordintpair.z, nbttagcompound);
        """);
        //?} else {
        /*source.replace("head ChunkRegionLoader/b(ChunkCoordIntPair, NBTTagCompound)", "after ChunkRegionLoader/b(ChunkCoordIntPair, NBTTagCompound)/call d", """
                // CraftBukkit start
                RegionFileCache.d(this.d, chunkcoordintpair.x, chunkcoordintpair.z, nbttagcompound);
        """);
        *///?}
        source.insert("before ChunkRegionLoader/b(ChunkCoordIntPair, NBTTagCompound)/call a", """
                /*
        """);
        source.insert("tail ChunkRegionLoader/b(ChunkCoordIntPair, NBTTagCompound)", """
                */
                // CraftBukkit end
        """);
        source.insert("after ChunkRegionLoader/b()/if", """
                        break; // CraftBukkit - Fix infinite loop when saving chunks
        """);
        source.insert("before ChunkRegionLoader/a(World, NBTTagCompound)/nbttaglist1", """
                // CraftBukkit start - End this method here and split off entity loading to another method
                return chunk;
            }

            public void loadEntities(Chunk chunk, NBTTagCompound nbttagcompound, World world) {
                // CraftBukkit end
                world.timings.syncChunkLoadNBTTimer.startTiming(); // Spigot
        """);
        //? if >= 1.11.2 {
        source.replace("after ChunkRegionLoader/a(World, NBTTagCompound)/block [5/12]", "before ChunkRegionLoader/a(World, NBTTagCompound)/nbttaglist2", "");
        source.insert("after ChunkRegionLoader/a(World, NBTTagCompound)/if [4/5]",
        //?} else {
        /*source.replace("after ChunkRegionLoader/a(World, NBTTagCompound)/if [3/8]", "before ChunkRegionLoader/a(World, NBTTagCompound)/nbttaglist2", "");
        source.insert("after ChunkRegionLoader/a(World, NBTTagCompound)/if [6/8]",
        *///?}
            """
                world.timings.syncChunkLoadNBTTimer.stopTiming(); // Spigot
        """);
        source.replace("before ChunkRegionLoader/a(World, NBTTagCompound)/return", "tail ChunkRegionLoader/a(World, NBTTagCompound)", """
                // return chunk; // CraftBukkit
        """);
        source.insert("head ChunkRegionLoader/a(NBTTagCompound, World, double, double, double, boolean)", """
            // CraftBukkit start
        """);
        source.insert("after ChunkRegionLoader/a(NBTTagCompound, World, double, double, double, boolean)/d0", """
                return spawnEntity(nbttagcompound, world, d0, d1, d2, flag, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.DEFAULT);
            }

            public static Entity spawnEntity(NBTTagCompound nbttagcompound, World world, double d0, double d1, double d2, boolean flag, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason spawnReason) {
                // CraftBukkit end
        """);
        source.replace("ChunkRegionLoader/a(NBTTagCompound, World, double, double, double, boolean)/call addEntity", """
                    if (flag && !world.addEntity(entity, spawnReason)) { // CraftBukkit
        """);
        source.insert("before ChunkRegionLoader/a(Entity, World)", """
            // CraftBukkit start
        """);
        source.replace("head ChunkRegionLoader/a(Entity, World)", "before ChunkRegionLoader/a(Entity, World)/call bx", """
                a(entity, world, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.DEFAULT);
            }

            public static void a(Entity entity, World world, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason reason) {
                if (!entity.valid && world.addEntity(entity, reason) && entity.isVehicle()) { // Paper
                    // CraftBukkit end
        """);
        source.insert("tail ChunkRegionLoader", """

            // Paper start - Chunk queue improvements
            private static class QueuedChunk {
                public ChunkCoordIntPair coords;
                public NBTTagCompound compound;

                public QueuedChunk(ChunkCoordIntPair coords, NBTTagCompound compound) {
                    this.coords = coords;
                    this.compound = compound;
                }
            }
            // Paper end
        """);
    }
}
