package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkRegionLoader implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access Maps", """
        import co.aikar.timings.Timings;
        """);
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
            // Paper start - Chunk queue improvements
            private static class QueuedChunk {
                public ChunkCoordIntPair coords;
                public Supplier<NBTTagCompound> compoundSupplier;
                public Runnable onSave;

                public QueuedChunk(Runnable run) {
                    this.coords = null;
                    this.compoundSupplier = null;
                    this.onSave = run;
                }

                public QueuedChunk(ChunkCoordIntPair coords, Supplier<NBTTagCompound> compoundSupplier) {
                    this.coords = coords;
                    this.compoundSupplier = compoundSupplier;
                }
            }
            final private ConcurrentLinkedQueue<QueuedChunk> queue = new ConcurrentLinkedQueue<>();
            // Paper end

        """);
        source.replace("after ChunkRegionLoader/a", "after ChunkRegionLoader/b", """
            private final it.unimi.dsi.fastutil.longs.Long2ObjectMap<Supplier<NBTTagCompound>> saveMap = it.unimi.dsi.fastutil.longs.Long2ObjectMaps.synchronize(new it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap<>()); // Paper
        """);
        source.replace("after ChunkRegionLoader/e", "after ChunkRegionLoader/f", """
            // private boolean f; // CraftBukkit
            public final LongSet blacklist = new LongOpenHashSet();
            private static final double SAVE_QUEUE_TARGET_SIZE = 625; // Spigot
            // Paper start - support saving to an alternate directory
            private final File templateWorld;
            private final File actualWorld;
            private final boolean useAltWorld;

            private void copyIfNeeded(int x, int z) {
                if (!useAltWorld) {
                    return;
                }
                synchronized (RegionFileCache.class) {
                    if (RegionFileCache.hasRegionFile(this.actualWorld, x, z)) {
                        return;
                    }
                    File actual = RegionFileCache.getRegionFileName(this.actualWorld, x, z);
                    File template = RegionFileCache.getRegionFileName(this.templateWorld, x, z);
                    if (!actual.exists() && template.exists()) {
                        try {
                            //a.info("Copying" + template + " to " + actual);
                            java.nio.file.Files.copy(template.toPath(), actual.toPath(), java.nio.file.StandardCopyOption.COPY_ATTRIBUTES);
                        } catch (IOException e1) {
                            LogManager.getLogger().error("Error copying " + template + " to " + actual, e1);
                            MinecraftServer.getServer().safeShutdown();
                            com.destroystokyo.paper.util.SneakyThrow.sneaky(e1);
                        }
                    }
                }
            }
            // Paper end
        """);
        source.insert("head ChunkRegionLoader/<init>(File, DataFixer)", """
                // Paper start
                this.actualWorld = file;
                if (com.destroystokyo.paper.PaperConfig.useVersionedWorld) {
                    this.useAltWorld = true;
                    String name = file.getName();
                    File container = file.getParentFile().getParentFile();
                    if (name.equals("DIM-1") || name.equals("DIM1")) {
                        container = container.getParentFile();
                    }
                    this.templateWorld = new File(container, name);
                    File region = new File(file, "region");
                    if (!region.exists()) {
                        region.mkdirs();
                    }
                } else {
                    this.useAltWorld = false;
                    this.templateWorld = file;
                }
                // Paper end
        """);
        source.replace("after ChunkRegionLoader/a(GeneratorAccess, int, int)/i", "tail ChunkRegionLoader/a(GeneratorAccess, int, int)", """
                return this.a(generatoraccess.o().getDimensionManager(), generatoraccess.h(), i, j, generatoraccess); // CraftBukkit
            }

            // CraftBukkit start
            private boolean check(ChunkProviderServer cps, int x, int z) throws IOException {
                if (cps != null) {
                    //com.google.common.base.Preconditions.checkState(org.bukkit.Bukkit.isPrimaryThread(), "primary thread"); // Paper - this is safe
                    if (cps.isLoaded(x, z)) {
                        return true;
                    }
                }

                if (this.chunkExists(x, z)) {
                    NBTTagCompound nbt = RegionFileCache.read(this.c, x, z);
                    if (nbt != null) {
                        NBTTagCompound level = nbt.getCompound("Level");
                        if (level.getBoolean("TerrainPopulated")) {
                            return true;
                        }

                        ChunkStatus status = ChunkStatus.a(level.getString("Status"));
                        if (status != null && status.a(ChunkStatus.DECORATED)) {
                            return true;
                        }
                    }
                }

                return false;
            }

            public boolean chunkExists(int x, int z) {
                // Paper start
                if (this.saveMap.containsKey(ChunkCoordIntPair.asLong(x, z))) {
                    return true;
                }
                copyIfNeeded(x, z);
                return RegionFileCache.chunkExists(this.actualWorld, x, z);
                // Paper end
        """);
        source.replace("head ChunkRegionLoader/a(DimensionManager, PersistentCollection, int, int)", "after ChunkRegionLoader/a(DimensionManager, PersistentCollection, int, int)/call get", """
            private NBTTagCompound a(DimensionManager dimensionmanager, @Nullable PersistentCollection persistentcollection, int i, int j, @Nullable GeneratorAccess generatoraccess) throws IOException {
                // CraftBukkit start
                if (blacklist.contains(ChunkCoordIntPair.a(i, j))) {
                    return null;
                }
                // CraftBukkit end
                copyIfNeeded(i, j); // Paper

                NBTTagCompound nbttagcompound = SupplierUtils.getIfExists(this.saveMap.get(ChunkCoordIntPair.asLong(i, j))); // Spigot // Paper
        """);
        source.replace("ChunkRegionLoader/a(DimensionManager, PersistentCollection, int, int)/call read", """
                    NBTTagCompound nbttagcompound1 = RegionFileCache.read(this.c, i, j);
        """);
        source.replace("ChunkRegionLoader/a(DimensionManager, PersistentCollection, int, int)/equal_to", """
                    if (nbttagcompound1 == null) {
        """);
        source.replace("before ChunkRegionLoader/a(DimensionManager, PersistentCollection, int, int)/nbttagcompound1", "before ChunkRegionLoader/a(DimensionManager, PersistentCollection, int, int)/k", "");
        source.insert("after ChunkRegionLoader/a(DimensionManager, PersistentCollection, int, int)/k", """
                        // CraftBukkit start
                        if (k < 1466) {
                            NBTTagCompound level = nbttagcompound1.getCompound("Level");
                            if (level.getBoolean("TerrainPopulated") && !level.getBoolean("LightPopulated")) {
                                ChunkProviderServer cps = (generatoraccess == null) ? null : ((WorldServer) generatoraccess).getChunkProvider();
                                if (check(cps, i - 1, j) && check(cps, i - 1, j - 1) && check(cps, i, j - 1)) {
                                    level.setBoolean("LightPopulated", true);
                                }
                            }
                        }
                        // CraftBukkit end
        """);
        source.replace("after ChunkRegionLoader/a(DimensionManager, PersistentCollection, int, int)/call setInt", "tail ChunkRegionLoader/a(DimensionManager, PersistentCollection, int, int)/block [8/8]", """
                            this.a(new ChunkCoordIntPair(i, j), new SupplierUtils.ValueSupplier<>(nbttagcompound1)); // Spigot
        """);
        source.insert("before ChunkRegionLoader/a(DimensionManager, PersistentCollection)", """
            private final Object legacyStructureLock = new Object(); // Paper
            public void getPersistentStructureLegacy(DimensionManager dimensionmanager, @Nullable PersistentCollection persistentcollection) { this.a(dimensionmanager, persistentcollection); } // Paper
        """);
        source.insert("before ChunkRegionLoader/a(DimensionManager, PersistentCollection)/call a", """
                synchronized (legacyStructureLock){ if (this.e == null) { // Paper
        """);
        source.replace("after ChunkRegionLoader/a(DimensionManager, PersistentCollection)/call a", "after ChunkRegionLoader/a(DimensionManager, PersistentCollection)/if", """
                } } } // Paper
        """);
        source.insert("before ChunkRegionLoader/a(GeneratorAccess, int, int, Consumer<Chunk>)", """
            // Paper start
            private long queuedSaves = 0;
            private final java.util.concurrent.atomic.AtomicLong processedSaves = new java.util.concurrent.atomic.AtomicLong(0L);
            public int getQueueSize() { return queue.size(); }
            public long getQueuedSaves() { return queuedSaves; }
            public long getProcessedSaves() { return processedSaves.longValue(); }
            // Paper end

            // CraftBukkit start - Add async variant, provide compatibility
        """);
        source.insert("after ChunkRegionLoader/a(GeneratorAccess, int, int, Consumer<Chunk>)/i", """
                generatoraccess.getMinecraftWorld().timings.syncChunkLoadDataTimer.startTiming(); // Spigot
                Object[] data = loadChunk(generatoraccess, i, j, consumer);
                generatoraccess.getMinecraftWorld().timings.syncChunkLoadDataTimer.stopTiming(); // Spigot
                if (data != null) {
                    Chunk chunk = (Chunk) data[0];
                    NBTTagCompound nbttagcompound = (NBTTagCompound) data[1];
                    consumer.accept(chunk);
                    this.loadEntities(nbttagcompound.getCompound("Level"), chunk);
                    return chunk;
                }

                return null;
            }

            public Object[] loadChunk(GeneratorAccess generatoraccess, int i, int j, Consumer<Chunk> consumer) throws IOException {
                // CraftBukkit end
        """);
        source.insert("before ChunkRegionLoader/a(GeneratorAccess, int, int, Consumer<Chunk>)/chunk", """
                    /*
        """);
        source.insert("tail ChunkRegionLoader/a(GeneratorAccess, int, int, Consumer<Chunk>)/block [3/4]", """
                    */

                    return this.a(generatoraccess, i, j, nbttagcompound);
        """);
        source.insert("before ChunkRegionLoader/a(GeneratorAccess, int, int, NBTTagCompound)", """
            // Paper start
            private static final int CURRENT_DATA_VERSION = 1631;
            private static final boolean JUST_CORRUPT_IT = Boolean.getBoolean("Paper.ignoreWorldDataVersion");
            // Paper end

        """);
        source.replace("head ChunkRegionLoader/a(GeneratorAccess, int, int, NBTTagCompound)", "after ChunkRegionLoader/a(GeneratorAccess, int, int, NBTTagCompound)/i", """
            protected Object[] a(GeneratorAccess generatoraccess, int i, int j, NBTTagCompound nbttagcompound) { // CraftBukkit - return Chunk -> Object[]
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
        source.insert("before ChunkRegionLoader/a(GeneratorAccess, int, int, NBTTagCompound)/assignment", """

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
        source.replace("before ChunkRegionLoader/a(GeneratorAccess, int, int, NBTTagCompound)/return [3/4]", "tail ChunkRegionLoader/a(GeneratorAccess, int, int, NBTTagCompound)/block [6/8]", """
                            // CraftBukkit start
                            Object[] data = new Object[2];
                            data[0] = chunk;
                            data[1] = nbttagcompound;
                            return data;
                            // CraftBukkit end
        """);
        source.replace("after ChunkRegionLoader/b(GeneratorAccess, int, int, NBTTagCompound)/equal_to", "after ChunkRegionLoader/b(GeneratorAccess, int, int, NBTTagCompound)/new ProtoChunkExtension", """
                        return new ProtoChunkExtension((IChunkAccess) this.a(generatoraccess, i, j, nbttagcompound)[0]); // CraftBukkit - fix up access
        """);
        source.insert("before ChunkRegionLoader/saveChunk(World, IChunkAccess)", """
            // Spigot start
        """);
        source.insert("head ChunkRegionLoader/saveChunk(World, IChunkAccess)", """
                saveChunk(world, ichunkaccess, false); // Ideally we shouldn't use this, but easier than decompile errors
            }

            public void saveChunk(World world, IChunkAccess ichunkaccess, boolean unloaded) throws IOException, ExceptionWorldConflict {
                if (ichunkaccess.i().d() == ChunkStatus.Type.PROTOCHUNK) { return; } // Paper - don't save proto chunks
                // Spigot end
        """);
        source.insert("before ChunkRegionLoader/saveChunk(World, IChunkAccess)/call d", """
                    // Spigot start
                    Supplier<NBTTagCompound> completion;
                    final long worldTime = world.getTime();
                    final boolean worldHasSkyLight = world.worldProvider.g();
        """);
        source.replace("after ChunkRegionLoader/saveChunk(World, IChunkAccess)/call d", "after ChunkRegionLoader/saveChunk(World, IChunkAccess)/call saveBody", """
                        final Chunk chunk = (Chunk) ichunkaccess;
                        saveEntities(nbttagcompound1, chunk, world);
                        completion = new Supplier<NBTTagCompound>() {
                            public NBTTagCompound get() {
                                saveBody(chunk, world, nbttagcompound1, worldTime, worldHasSkyLight);
                                return nbttagcompound;
                            }
                        };
        """);
        source.insert("before ChunkRegionLoader/saveChunk(World, IChunkAccess)/nbttagcompound2", """
                        /* // Paper start - we will never invoke this in an unsafe way
        """);
        source.replace("after ChunkRegionLoader/saveChunk(World, IChunkAccess)/return", "after ChunkRegionLoader/saveChunk(World, IChunkAccess)/if [2/2]", """
                        }*/ // Paper end
        """);
        source.replace("ChunkRegionLoader/saveChunk(World, IChunkAccess)/use ProtoChunk", """
                        completion = new Supplier<NBTTagCompound>() {
                            public NBTTagCompound get() {
                                a((ProtoChunk) ichunkaccess, world, nbttagcompound1, worldTime, worldHasSkyLight);
                                return nbttagcompound;
                            }
                        };
        """);
        source.replace("before ChunkRegionLoader/saveChunk(World, IChunkAccess)/call a [4/4]", "before ChunkRegionLoader/saveChunk(World, IChunkAccess)/catch", """
                    this.a(chunkcoordintpair, SupplierUtils.createUnivaluedSupplier(completion, unloaded)); // Paper - Remove save queue target size
                    // Spigot end
        """);
        source.replace("before ChunkRegionLoader/a(ChunkCoordIntPair, NBTTagCompound)", "before ChunkRegionLoader/a(ChunkCoordIntPair, NBTTagCompound)/call a", """
            protected void a(ChunkCoordIntPair chunkcoordintpair, Supplier<NBTTagCompound> nbttagcompound) { // Spigot
                this.saveMap.put(chunkcoordintpair.asLong(), nbttagcompound); // Paper
                queue.add(new QueuedChunk(chunkcoordintpair, nbttagcompound)); // Paper - Chunk queue improvements
                queuedSaves++; // Paper
        """);
        source.replace("head ChunkRegionLoader/a()", "after ChunkRegionLoader/a()/iterator", """
                // CraftBukkit start
                return this.processSaveQueueEntry(false);
            }
        """);
        source.replace("before ChunkRegionLoader/a()/call hasNext", "before ChunkRegionLoader/a()/call info", """
            private boolean processSaveQueueEntry(boolean logCompletion) {
                // Paper start - Chunk queue improvements
                QueuedChunk chunk = queue.poll();
                if (chunk == null) {
                // Paper - end
                    if (logCompletion) { // CraftBukkit
        """);
        source.replace("before ChunkRegionLoader/a()/entry", "after ChunkRegionLoader/a()/call getValue", """
                    // Paper start
                    if (chunk.onSave != null) {
                        chunk.onSave.run();
                        return true;
                    }
                    // Paper end
                    ChunkCoordIntPair chunkcoordintpair = chunk.coords; // Paper - Chunk queue improvements
                    Supplier<NBTTagCompound> nbttagcompound = chunk.compoundSupplier; // Spigot // Paper
                    processedSaves.incrementAndGet(); // Paper
        """);
        source.replace("ChunkRegionLoader/a()/call write", """
                            // CraftBukkit start
                            RegionFileCache.write(this.c, chunkcoordintpair.x, chunkcoordintpair.z, SupplierUtils.getIfExists(nbttagcompound)); // Spigot
        """);
        source.insert("before ChunkRegionLoader/a()/use DataOutput", """
                            // Paper start remove from map only if this was the latest version of the chunk
                            synchronized (this.saveMap) {
                                long k = chunkcoordintpair.asLong();
                                // This will not equal if a newer version is still pending - wait until newest is saved to remove
                                if (this.saveMap.get(k) == chunk.compoundSupplier) {
                                    this.saveMap.remove(k);
                                }
                            }
                            // Paper end
                            /*
        """);
        source.insert("after ChunkRegionLoader/a()/call close", """
                            */
                            // CraftBukkit end
        """);
        source.replace("head ChunkRegionLoader/b()/block [2/5]", "after ChunkRegionLoader/b()/assignment [1/2]", """
                    // this.f = true; // CraftBukkit
        """);
        source.replace("before ChunkRegionLoader/b()/if", "after ChunkRegionLoader/b()/call a", """
                        if (this.processSaveQueueEntry(true)) { // CraftBukkit
        """);
        source.insert("after ChunkRegionLoader/b()/if", """
                        break; // CraftBukkit - Fix infinite loop when saving chunks
        """);
        source.replace("head ChunkRegionLoader/b()/block [5/5]", "tail ChunkRegionLoader/b()/block [5/5]", """
                    // this.f = false; // CraftBukkit
        """);
        source.replace("before ChunkRegionLoader/a(ProtoChunk, World, NBTTagCompound)", "head ChunkRegionLoader/a(ProtoChunk, World, NBTTagCompound)", """
            private void a(ProtoChunk protochunk, World world, NBTTagCompound nbttagcompound, long worldTime, boolean worldHasSkyLight) { // Spigot
        """);
        source.replace("before ChunkRegionLoader/a(ProtoChunk, World, NBTTagCompound)/call getTime", "before ChunkRegionLoader/a(ProtoChunk, World, NBTTagCompound)/call m", """
                nbttagcompound.setLong("LastUpdate", worldTime); // Spigot
        """);
        source.replace("ChunkRegionLoader/a(ProtoChunk, World, NBTTagCompound)/nbttaglist", """
                NBTTagList nbttaglist = this.a(world, achunksection, worldHasSkyLight); // Spigot
        """);
        source.replace("after ChunkRegionLoader/a(ProtoChunk, World, NBTTagCompound)/k", "after ChunkRegionLoader/a(ProtoChunk, World, NBTTagCompound)/use Object", """
                        aint[k] = IRegistry.BIOME.a(abiomebase[k]); // CraftBukkit - decompile error
        """);
        source.replace("before ChunkRegionLoader/saveBody(Chunk, World, NBTTagCompound)", "head ChunkRegionLoader/saveBody(Chunk, World, NBTTagCompound)", """
            private void saveBody(Chunk chunk, World world, NBTTagCompound nbttagcompound, long worldTime, boolean worldHasSkyLight) { // Spigot
        """);
        source.replace("before ChunkRegionLoader/saveBody(Chunk, World, NBTTagCompound)/call getTime", "before ChunkRegionLoader/saveBody(Chunk, World, NBTTagCompound)/call m", """
                nbttagcompound.setLong("LastUpdate", worldTime); // Spigot
        """);
        source.replace("ChunkRegionLoader/saveBody(Chunk, World, NBTTagCompound)/nbttaglist", """
                NBTTagList nbttaglist = this.a(world, achunksection, worldHasSkyLight); // Spigot
        """);
        source.replace("after ChunkRegionLoader/saveBody(Chunk, World, NBTTagCompound)/i", "after ChunkRegionLoader/saveBody(Chunk, World, NBTTagCompound)/use Object", """
                    aint[i] = IRegistry.BIOME.a(abiomebase[i]); // CraftBukkit - decompile error
        """);
        source.insert("after ChunkRegionLoader/saveBody(Chunk, World, NBTTagCompound)/call setIntArray", """

                // Spigot start - End this method here and split off entity saving to another method
            }

            private void saveEntities(NBTTagCompound nbttagcompound, Chunk chunk, World world) {
                // Spigot end
        """);
        source.insert("before ChunkRegionLoader/saveBody(Chunk, World, NBTTagCompound)/j", """
                java.util.List<Entity> toUpdate = new java.util.ArrayList<>(); // Paper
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
        source.insert("after ChunkRegionLoader/saveBody(Chunk, World, NBTTagCompound)/block [4/16]", """
                // Paper start - move entities to the correct chunk
                for (Entity entity : toUpdate) {
                    world.entityJoinedWorld(entity, false);
                }
                // Paper end
        """);
        source.insert("after ChunkRegionLoader/loadEntities(NBTTagCompound, Chunk)/world", """
                world.timings.chunkLoadLevelTimer.startTiming(); // Spigot
        """);
        source.insert("after ChunkRegionLoader/loadEntities(NBTTagCompound, Chunk)/if [4/4]", """
                world.timings.chunkLoadLevelTimer.stopTiming(); // Spigot
        """);
        source.replace("ChunkRegionLoader/b(GeneratorAccess, NBTTagCompound)/protochunk", """
                ProtoChunk protochunk = new ProtoChunk(i, j, chunkconverter, generatoraccess); // Paper - Anti-Xray
        """);
        source.replace("before ChunkRegionLoader/a(World, ChunkSection[])", "head ChunkRegionLoader/a(World, ChunkSection[])", """
            private NBTTagList a(World world, ChunkSection[] achunksection, boolean worldHasSkyLight) { // Spigot
        """);
        source.replace("ChunkRegionLoader/a(World, ChunkSection[])/flag", """
                boolean flag = worldHasSkyLight; // Spigot
        """);
        source.replace("after ChunkRegionLoader/a(IWorldReader, NBTTagList)/b0", "after ChunkRegionLoader/a(IWorldReader, NBTTagList)/left_shift", """
                    ChunkSection chunksection = new ChunkSection(b0 << 4, flag1, null, iworldreader, false); // Paper - Anti-Xray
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
        source.replace("ChunkRegionLoader/a(NBTTagCompound, World, double, double, double, boolean)/null_literal", """
                    return flag && !world.addEntity(entity, spawnReason) ? null : entity;
        """);
        source.insert("head ChunkRegionLoader/a(NBTTagCompound, World, boolean)", """
            // CraftBukkit start
        """);
        source.insert("after ChunkRegionLoader/a(NBTTagCompound, World, boolean)/flag", """
                return spawnEntity(nbttagcompound, world, flag, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.DEFAULT);
            }

            public static Entity spawnEntity(NBTTagCompound nbttagcompound, World world, boolean flag, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason spawnReason) {
                // CraftBukkit end
        """);
        source.replace("after ChunkRegionLoader/a(NBTTagCompound, World, boolean)/entity", "after ChunkRegionLoader/a(NBTTagCompound, World, boolean)/null_literal", """
                    return flag && !world.addEntity(entity, spawnReason) ? null : entity; // CraftBukkit
        """);
        source.insert("before ChunkRegionLoader/a(Entity, GeneratorAccess)", """
            // CraftBukkit start
        """);
        source.replace("head ChunkRegionLoader/a(Entity, GeneratorAccess)", "before ChunkRegionLoader/a(Entity, GeneratorAccess)/call bP", """
                a(entity, generatoraccess, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.DEFAULT);
            }

            public static void a(Entity entity, GeneratorAccess generatoraccess, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason reason) {
                if (!entity.valid && generatoraccess.addEntity(entity, reason) && entity.isVehicle()) { // Paper
                    // CraftBukkit end
        """);
        source.replace("ChunkRegionLoader/a(Entity, GeneratorAccess)/call a", """
                        a(entity1, generatoraccess, reason); // Paper
        """);
        source.replace("ChunkRegionLoader/a(ChunkCoordIntPair, DimensionManager, PersistentCollection)/access x", """
                    this.a(dimensionmanager, persistentcollection, chunkcoordintpair.x, chunkcoordintpair.z, null); // CraftBukkit
        """);
    }
}
