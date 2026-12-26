package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkRegionLoader implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """
        import java.util.concurrent.ConcurrentLinkedQueue; // Paper
        """);
        source.insert("after access Logger", """
        // Spigot start
        import java.util.function.Supplier;
        import org.spigotmc.SupplierUtils;
        // Spigot end
        """);
        source.insert("before ChunkRegionLoader/a", """
            private ConcurrentLinkedQueue<QueuedChunk> queue = new ConcurrentLinkedQueue<>(); // Paper - Chunk queue improvements
            private final Object lock = new Object(); // Paper - Chunk queue improvements
        """);
        source.replace("after ChunkRegionLoader/a", "after ChunkRegionLoader/c", """
            private final Map<ChunkCoordIntPair, Supplier<NBTTagCompound>> b = Maps.newConcurrentMap(); // Spigot
            // CraftBukkit
            // private final Set<ChunkCoordIntPair> c = Collections.newSetFromMap(Maps.newConcurrentMap());
        """);
        source.replace("after ChunkRegionLoader/e", "after ChunkRegionLoader/f", """
            // private boolean f;
            // CraftBukkit
            private static final double SAVE_QUEUE_TARGET_SIZE = 625; // Spigot
        """);
        source.insert("before ChunkRegionLoader/a(World, int, int)", """
            // Paper start
            private long queuedSaves = 0;
            private final java.util.concurrent.atomic.AtomicLong processedSaves = new java.util.concurrent.atomic.AtomicLong(0L);
            public int getQueueSize() { return queue.size(); }
            public long getQueuedSaves() { return queuedSaves; }
            public long getProcessedSaves() { return processedSaves.longValue(); }
            // Paper end

            // CraftBukkit start - Add async variant, provide compatibility
        """);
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
        source.replace("ChunkRegionLoader/a(World, int, int)/call get", """
                NBTTagCompound nbttagcompound = SupplierUtils.getIfExists(this.b.get(chunkcoordintpair)); // Spigot
        """);
        source.replace("ChunkRegionLoader/a(World, int, int)/call d", """
                    // CraftBukkit start
                    nbttagcompound = RegionFileCache.d(this.d, i, j);
        """);
        source.replace("before ChunkRegionLoader/a(World, int, int)/if [2/2]", "head ChunkRegionLoader/a(World, int, int)/block [3/3]", """
                    if (nbttagcompound == null) {
        """);
        source.replace("ChunkRegionLoader/a(World, int, int)/assignment", """
                    nbttagcompound = this.e.a((DataConverterType) DataConverterTypes.CHUNK, nbttagcompound);
                    // CraftBukkit end
        """);
        source.replace("ChunkRegionLoader/chunkExists(int, int)/call get", """
                Supplier<NBTTagCompound> nbttagcompound = this.b.get(chunkcoordintpair); // Spigot
        """);
        source.insert("before ChunkRegionLoader/a(World, int, int, NBTTagCompound)", """
            // Paper start
            private static final int CURRENT_DATA_VERSION = 1343; // Paper
            private static final boolean JUST_CORRUPT_IT = Boolean.valueOf("Paper.ignoreWorldDataVersion");
            // Paper end

        """);
        source.replace("head ChunkRegionLoader/a(World, int, int, NBTTagCompound)", "after ChunkRegionLoader/a(World, int, int, NBTTagCompound)/i", """
            protected Object[] a(World world, int i, int j, NBTTagCompound nbttagcompound) { // CraftBukkit - return Chunk -> Object[]
                // Paper start - Do NOT attempt to load chunks saved with newer versions
                if (nbttagcompound.hasKeyOfType("DataVersion", 3)) {
                    int dataVersion = nbttagcompound.getInt("DataVersion");
                    if (!JUST_CORRUPT_IT && dataVersion > CURRENT_DATA_VERSION) {
                        new RuntimeException("Server attempted to load chunk saved with newer version of minecraft! " + dataVersion + " > " + CURRENT_DATA_VERSION).printStackTrace();
                        System.exit(1);
                    }
                }
                // Paper end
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
        source.replace("before ChunkRegionLoader/saveChunk(World, Chunk)", "head ChunkRegionLoader/saveChunk(World, Chunk)", """
            public void saveChunk(World world, Chunk chunk, boolean unloaded) throws IOException, ExceptionWorldConflict { // Spigot
        """);
        source.replace("after ChunkRegionLoader/saveChunk(World, Chunk)/call setInt", "after ChunkRegionLoader/saveChunk(World, Chunk)/call a", """

                    // Spigot start
                    final long worldTime = world.getTime();
                    final boolean worldHasSkyLight = world.worldProvider.m();
                    saveEntities(nbttagcompound1, chunk, world);
                    Supplier<NBTTagCompound> completion = new Supplier<NBTTagCompound>() {
                        public NBTTagCompound get() {
                            saveBody(nbttagcompound1, chunk, worldTime, worldHasSkyLight);
                            return nbttagcompound;
                        }
                    };

                    this.a(chunk.k(), SupplierUtils.createUnivaluedSupplier(completion, unloaded && this.b.size() < SAVE_QUEUE_TARGET_SIZE));
                    // Spigot end
        """);
        source.replace("before ChunkRegionLoader/a(ChunkCoordIntPair, NBTTagCompound)", "before ChunkRegionLoader/a(ChunkCoordIntPair, NBTTagCompound)/call put", """
            protected void a(ChunkCoordIntPair chunkcoordintpair, Supplier<NBTTagCompound> nbttagcompound) { // Spigot
                // CraftBukkit
                // if (!this.c.contains(chunkcoordintpair))
                synchronized (lock) {  // Paper - Chunk queue improvements
        """);
        source.insert("after ChunkRegionLoader/a(ChunkCoordIntPair, NBTTagCompound)/if", """
                queuedSaves++; // Paper
                queue.add(new QueuedChunk(chunkcoordintpair, nbttagcompound)); // Paper - Chunk queue improvements
        """);
        source.replace("head ChunkRegionLoader/a()", "before ChunkRegionLoader/a()/call info", """
                // CraftBukkit start
                return this.processSaveQueueEntry(false);
            }

            private synchronized boolean processSaveQueueEntry(boolean logCompletion) {
                // CraftBukkit start
                // Paper start - Chunk queue improvements
                QueuedChunk chunk = queue.poll();
                if (chunk == null) {
                // Paper - end
                    if (logCompletion) {
                        // CraftBukkit end
        """);
        source.replace("ChunkRegionLoader/a()/call next", """
                    ChunkCoordIntPair chunkcoordintpair = chunk.coords; // Paper - Chunk queue improvements
                    processedSaves.incrementAndGet(); // Paper
        """);
        source.replace("before ChunkRegionLoader/a()/call add", "after ChunkRegionLoader/a()/nbttagcompound", """
                        // this.c.add(chunkcoordintpair);
                        NBTTagCompound nbttagcompound = SupplierUtils.getIfExists(chunk.compoundSupplier); // Spigot // Paper
                        // CraftBukkit
        """);
        source.insert("after ChunkRegionLoader/a()/not_equal_to", """
                            int attempts = 0; Exception laste = null; while (attempts++ < 5) { // Paper
        """);
        source.insert("after ChunkRegionLoader/a()/call b", """
                                laste = null; break; // Paper
        """);
        source.replace("after ChunkRegionLoader/a()/exception", "after ChunkRegionLoader/a()/call error", """
                                //ChunkRegionLoader.a.error("Failed to save chunk", exception); // Paper
                                laste = exception; // Paper
        """);
        source.insert("after ChunkRegionLoader/a()/catch", """
                            try {Thread.sleep(10);} catch (InterruptedException e) {e.printStackTrace();} } // Paper
                            if (laste != null) { com.destroystokyo.paper.exception.ServerInternalException.reportInternalException(laste); MinecraftServer.LOGGER.error("Failed to save chunk", laste); } // Paper
        """);
        source.insert("after ChunkRegionLoader/a()/if [3/3]", """
                        synchronized (lock) { if (this.b.get(chunkcoordintpair) == chunk.compoundSupplier) { this.b.remove(chunkcoordintpair); } }// Paper - This will not equal if a newer version is still pending
        """);
        source.replace("head ChunkRegionLoader/a()/block [9/9]", "tail ChunkRegionLoader/a()/block [9/9]", """
                        //this.b.remove(chunkcoordintpair, value); // CraftBukkit // Spigot // Paper
        """);
        source.replace("head ChunkRegionLoader/b(ChunkCoordIntPair, NBTTagCompound)", "after ChunkRegionLoader/b(ChunkCoordIntPair, NBTTagCompound)/call e", """
                // CraftBukkit start
                RegionFileCache.e(this.d, chunkcoordintpair.x, chunkcoordintpair.z, nbttagcompound);
        """);
        source.insert("before ChunkRegionLoader/b(ChunkCoordIntPair, NBTTagCompound)/call a", """
                /*
        """);
        source.insert("tail ChunkRegionLoader/b(ChunkCoordIntPair, NBTTagCompound)", """
                */
                // CraftBukkit end
        """);
        source.replace("head ChunkRegionLoader/c()/block [2/5]", "after ChunkRegionLoader/c()/assignment [1/2]", """
                    // this.f = true; // CraftBukkit
        """);
        source.replace("before ChunkRegionLoader/c()/if", "after ChunkRegionLoader/c()/call a", """
                        if (this.processSaveQueueEntry(true)) { // CraftBukkit
        """);
        source.insert("after ChunkRegionLoader/c()/if", """
                        break; // CraftBukkit - Fix infinite loop when saving chunks
        """);
        source.replace("head ChunkRegionLoader/c()/block [5/5]", "tail ChunkRegionLoader/c()/block [5/5]", """
                    // this.f = false; // CraftBukkit
        """);
        source.replace("before ChunkRegionLoader/saveBody(Chunk, World, NBTTagCompound)", "head ChunkRegionLoader/saveBody(Chunk, World, NBTTagCompound)", """
            private static void saveBody(NBTTagCompound nbttagcompound, Chunk chunk, long worldTime, boolean worldHasSkyLight) { // Spigot
        """);
        source.replace("after ChunkRegionLoader/saveBody(Chunk, World, NBTTagCompound)/access locZ", "before ChunkRegionLoader/saveBody(Chunk, World, NBTTagCompound)/call r", """
                nbttagcompound.setLong("LastUpdate", worldTime); // Spigot
        """);
        source.replace("ChunkRegionLoader/saveBody(Chunk, World, NBTTagCompound)/flag", """
                boolean flag = worldHasSkyLight; // Spigot
        """);
        source.insert("after ChunkRegionLoader/saveBody(Chunk, World, NBTTagCompound)/call getBiomeIndex", """

                // Spigot start - End this method here and split off entity saving to another method
            }

            private static void saveEntities(NBTTagCompound nbttagcompound, Chunk chunk, World world) {
                int i;
                NBTTagCompound nbttagcompound1;
                // Spigot end

        """);
        source.insert("before ChunkRegionLoader/saveBody(Chunk, World, NBTTagCompound)/block [7/12]", """
                List<Entity> toUpdate = new java.util.ArrayList<>(); // Paper
        """);
        source.insert("after ChunkRegionLoader/saveBody(Chunk, World, NBTTagCompound)/entity", """
                        // Paper start
                        if ((int)Math.floor(entity.locX) >> 4 != chunk.locX || (int)Math.floor(entity.locZ) >> 4 != chunk.locZ) {
                            LogManager.getLogger().warn(entity + " is not in this chunk, skipping save. This a bug fix to a vanilla bug. Do not report this to PaperMC please.");
                            toUpdate.add(entity);
                            continue;
                        }
                        if (entity.dead) {
                            continue;
                        }
                        // Paper end
        """);
        source.insert("after ChunkRegionLoader/saveBody(Chunk, World, NBTTagCompound)/block [7/12]", """
                // Paper start - move entities to the correct chunk
                for (Entity entity : toUpdate) {
                    world.entityJoinedWorld(entity, false);
                }
                // Paper end
        """);
        source.replace("after ChunkRegionLoader/a(World, NBTTagCompound)/b0", "before ChunkRegionLoader/a(World, NBTTagCompound)/abyte", """
                    ChunkSection chunksection = new ChunkSection(b0 << 4, flag1, world.chunkPacketBlockController.getPredefinedBlockData(chunk, b0)); // Paper - Anti-Xray - Add predefined block data
        """);
        source.insert("before ChunkRegionLoader/a(World, NBTTagCompound)/nbttaglist1", """
                // CraftBukkit start - End this method here and split off entity loading to another method
                return chunk;
            }

            public void loadEntities(Chunk chunk, NBTTagCompound nbttagcompound, World world) {
                // CraftBukkit end
                world.timings.syncChunkLoadNBTTimer.startTiming(); // Spigot
        """);
        source.replace("after ChunkRegionLoader/a(World, NBTTagCompound)/block [5/12]", "before ChunkRegionLoader/a(World, NBTTagCompound)/nbttaglist2", "");
        source.insert("after ChunkRegionLoader/a(World, NBTTagCompound)/if [4/5]", """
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
        source.replace("head ChunkRegionLoader/a(Entity, World)", "before ChunkRegionLoader/a(Entity, World)/call bF", """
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
                public Supplier<NBTTagCompound> compoundSupplier;

                public QueuedChunk(ChunkCoordIntPair coords, Supplier<NBTTagCompound> compoundSupplier) {
                    this.coords = coords;
                    this.compoundSupplier = compoundSupplier;
                }
            }
            // Paper end
        """);
    }
}
