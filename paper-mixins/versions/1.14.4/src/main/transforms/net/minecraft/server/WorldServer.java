package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldServer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access Lists", """
        import co.aikar.timings.TimingHistory;
        import co.aikar.timings.Timings;

        import com.destroystokyo.paper.PaperWorldConfig;
        """);
        source.insert("before WorldServer", """
        // CraftBukkit start
        import java.util.logging.Level;
        import org.bukkit.Bukkit;
        import org.bukkit.WeatherType;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.event.entity.CreatureSpawnEvent;
        import org.bukkit.event.server.MapInitializeEvent;
        import org.bukkit.event.weather.LightningStrikeEvent;
        // CraftBukkit end

        """);
        source.replace("WorldServer/players", """
            public final List<EntityPlayer> players = Lists.newArrayList(); // Paper - private -> public
        """);
        source.replace("before WorldServer/<init>(MinecraftServer, Executor, WorldNBTStorage, WorldData, DimensionManager, GameProfilerFiller, WorldLoadListener)", "head WorldServer/<init>(MinecraftServer, Executor, WorldNBTStorage, WorldData, DimensionManager, GameProfilerFiller, WorldLoadListener)", """
            // CraftBukkit start
            private int tickPosition;
            boolean hasPhysicsEvent = true; // Paper
            private static Throwable getAddToWorldStackTrace(Entity entity) {
                return new Throwable(entity + " Added to world at " + new java.util.Date());
            }

            // Paper start - Asynchronous IO
            public final com.destroystokyo.paper.io.PaperFileIOThread.ChunkDataController poiDataController = new com.destroystokyo.paper.io.PaperFileIOThread.ChunkDataController() {
                @Override
                public void writeData(int x, int z, NBTTagCompound compound) throws java.io.IOException {
                    WorldServer.this.getChunkProvider().playerChunkMap.getVillagePlace().write(new ChunkCoordIntPair(x, z), compound);
                }

                @Override
                public NBTTagCompound readData(int x, int z) throws java.io.IOException {
                    return WorldServer.this.getChunkProvider().playerChunkMap.getVillagePlace().read(new ChunkCoordIntPair(x, z));
                }

                @Override
                public <T> T computeForRegionFile(int chunkX, int chunkZ, java.util.function.Function<RegionFile, T> function) {
                    synchronized (WorldServer.this.getChunkProvider().playerChunkMap.getVillagePlace()) {
                        RegionFile file;

                        try {
                            file = WorldServer.this.getChunkProvider().playerChunkMap.getVillagePlace().getRegionFile(new ChunkCoordIntPair(chunkX, chunkZ), false);
                        } catch (java.io.IOException ex) {
                            throw new RuntimeException(ex);
                        }

                        return function.apply(file);
                    }
                }

                @Override
                public <T> T computeForRegionFileIfLoaded(int chunkX, int chunkZ, java.util.function.Function<RegionFile, T> function) {
                    synchronized (WorldServer.this.getChunkProvider().playerChunkMap.getVillagePlace()) {
                        RegionFile file = WorldServer.this.getChunkProvider().playerChunkMap.getVillagePlace().getRegionFileIfLoaded(new ChunkCoordIntPair(chunkX, chunkZ));
                        return function.apply(file);
                    }
                }
            };

            public final com.destroystokyo.paper.io.PaperFileIOThread.ChunkDataController chunkDataController = new com.destroystokyo.paper.io.PaperFileIOThread.ChunkDataController() {
                @Override
                public void writeData(int x, int z, NBTTagCompound compound) throws java.io.IOException {
                    WorldServer.this.getChunkProvider().playerChunkMap.write(new ChunkCoordIntPair(x, z), compound);
                }

                @Override
                public NBTTagCompound readData(int x, int z) throws java.io.IOException {
                    return WorldServer.this.getChunkProvider().playerChunkMap.read(new ChunkCoordIntPair(x, z));
                }

                @Override
                public <T> T computeForRegionFile(int chunkX, int chunkZ, java.util.function.Function<RegionFile, T> function) {
                    synchronized (WorldServer.this.getChunkProvider().playerChunkMap) {
                        RegionFile file;

                        try {
                            file = WorldServer.this.getChunkProvider().playerChunkMap.getRegionFile(new ChunkCoordIntPair(chunkX, chunkZ), false);
                        } catch (java.io.IOException ex) {
                            throw new RuntimeException(ex);
                        }

                        return function.apply(file);
                    }
                }

                @Override
                public <T> T computeForRegionFileIfLoaded(int chunkX, int chunkZ, java.util.function.Function<RegionFile, T> function) {
                    synchronized (WorldServer.this.getChunkProvider().playerChunkMap) {
                        RegionFile file = WorldServer.this.getChunkProvider().playerChunkMap.getRegionFileIfLoaded(new ChunkCoordIntPair(chunkX, chunkZ));
                        return function.apply(file);
                    }
                }
            };
            public final com.destroystokyo.paper.io.chunk.ChunkTaskManager asyncChunkTaskManager;
            // Paper end
            // Paper start
            @Override
            public boolean isChunkLoaded(int x, int z) {
                return this.getChunkProvider().getChunkAtIfLoadedImmediately(x, z) != null;
            }
            // Paper end

            // Add env and gen to constructor
            public WorldServer(MinecraftServer minecraftserver, Executor executor, WorldNBTStorage worldnbtstorage, WorldData worlddata, DimensionManager dimensionmanager, GameProfilerFiller gameprofilerfiller, WorldLoadListener worldloadlistener, org.bukkit.World.Environment env, org.bukkit.generator.ChunkGenerator gen) {
        """);
        source.replace("after WorldServer/<init>(MinecraftServer, Executor, WorldNBTStorage, WorldData, DimensionManager, GameProfilerFiller, WorldLoadListener)/world", "after WorldServer/<init>(MinecraftServer, Executor, WorldNBTStorage, WorldData, DimensionManager, GameProfilerFiller, WorldLoadListener)/call f", """
                    // CraftBukkit start
                    ChunkGenerator<?> chunkGenerator;

                    if (gen != null) {
                        chunkGenerator = new org.bukkit.craftbukkit.generator.CustomChunkGenerator(world, world.getSeed(), gen);
                    } else {
                        chunkGenerator = worldprovider.getChunkGenerator();
                    }

                    return new ChunkProviderServer((WorldServer) world, worldnbtstorage.getDirectory(), worldnbtstorage.getDataFixer(), worldnbtstorage.f(), executor, chunkGenerator, world.spigotConfig.viewDistance, worldloadlistener, () -> { // Spigot
        """);
        source.replace("before WorldServer/<init>(MinecraftServer, Executor, WorldNBTStorage, WorldData, DimensionManager, GameProfilerFiller, WorldLoadListener)/boolean_literal", "after WorldServer/<init>(MinecraftServer, Executor, WorldNBTStorage, WorldData, DimensionManager, GameProfilerFiller, WorldLoadListener)/call super", """
                    // CraftBukkit end
                }, gameprofilerfiller, false, gen, env);
                this.pvpMode = minecraftserver.getPVP();
                worlddata.world = this;
                // CraftBukkit end
        """);
        source.replace("after WorldServer/<init>(MinecraftServer, Executor, WorldNBTStorage, WorldData, DimensionManager, GameProfilerFiller, WorldLoadListener)/call isAir", "before WorldServer/<init>(MinecraftServer, Executor, WorldNBTStorage, WorldData, DimensionManager, GameProfilerFiller, WorldLoadListener)/fluidtype", """
                }, IRegistry.BLOCK::getKey, IRegistry.BLOCK::get, this::b, "Blocks"); // Paper - Timings
        """);
        source.replace("after WorldServer/<init>(MinecraftServer, Executor, WorldNBTStorage, WorldData, DimensionManager, GameProfilerFiller, WorldLoadListener)/access EMPTY", "before WorldServer/<init>(MinecraftServer, Executor, WorldNBTStorage, WorldData, DimensionManager, GameProfilerFiller, WorldLoadListener)/call newHashSet", """
                }, IRegistry.FLUID::getKey, IRegistry.FLUID::get, this::a, "Fluids"); // Paper - Timings
        """);
        source.replace("before WorldServer/<init>(MinecraftServer, Executor, WorldNBTStorage, WorldData, DimensionManager, GameProfilerFiller, WorldLoadListener)/new MobSpawnerTrader", "tail WorldServer/<init>(MinecraftServer, Executor, WorldNBTStorage, WorldData, DimensionManager, GameProfilerFiller, WorldLoadListener)", """
                this.mobSpawnerTrader = this.worldProvider.getDimensionManager().getType() == DimensionManager.OVERWORLD ? new MobSpawnerTrader(this) : null; // CraftBukkit - getType()
                this.getServer().addWorld(this.getWorld()); // CraftBukkit

                this.asyncChunkTaskManager = new com.destroystokyo.paper.io.chunk.ChunkTaskManager(this); // Paper
        """);
        source.insert("after WorldServer/<init>(MinecraftServer, Executor, WorldNBTStorage, WorldData, DimensionManager, GameProfilerFiller, WorldLoadListener)", """

            // CraftBukkit start
            @Override
            public TileEntity getTileEntity(BlockPosition pos) {
                TileEntity result = super.getTileEntity(pos);
                if (Thread.currentThread() != this.serverThread) {
                    // SPIGOT-5378: avoid deadlock, this can be called in loading logic (i.e lighting) but getType() will block on chunk load
                    return result;
                }
                Block type = getType(pos).getBlock();

                if (result != null && type != Blocks.AIR) {
                    if (!result.q().a(type)) {
                        result = fixTileEntity(pos, type, result);
                    }
                }

                return result;
            }

            private TileEntity fixTileEntity(BlockPosition pos, Block type, TileEntity found) {
                this.getServer().getLogger().log(Level.SEVERE, "Block at {0}, {1}, {2} is {3} but has {4}" + ". "
                        + "Bukkit will attempt to fix this, but there may be additional damage that we cannot recover.", new Object[]{pos.getX(), pos.getY(), pos.getZ(), type, found});

                if (type instanceof ITileEntity) {
                    TileEntity replacement = ((ITileEntity) type).createTile(this);
                    replacement.world = this;
                    this.setTileEntity(pos, replacement);
                    return replacement;
                } else {
                    return found;
                }
            }
            // CraftBukkit end
        """);
        source.insert("before WorldServer/doTick(BooleanSupplier)/if [12/30]", """
                /* CraftBukkit start
        """);
        source.insert("after WorldServer/doTick(BooleanSupplier)/if [14/30]", """
                // */
                for (int idx = 0; idx < this.players.size(); ++idx) {
                    if (((EntityPlayer) this.players.get(idx)).world == this) {
                        ((EntityPlayer) this.players.get(idx)).tickWeather();
                    }
                }

                if (flag != this.isRaining()) {
                    // Only send weather packets to those affected
                    for (int idx = 0; idx < this.players.size(); ++idx) {
                        if (((EntityPlayer) this.players.get(idx)).world == this) {
                            ((EntityPlayer) this.players.get(idx)).setPlayerWeather((!flag ? WeatherType.DOWNFALL : WeatherType.CLEAR), false);
                        }
                    }
                }
                for (int idx = 0; idx < this.players.size(); ++idx) {
                    if (((EntityPlayer) this.players.get(idx)).world == this) {
                        ((EntityPlayer) this.players.get(idx)).updateWeather(this.lastRainLevel, this.rainLevel, this.lastThunderLevel, this.thunderLevel);
                    }
                }
                // CraftBukkit end
        """);
        source.replace("WorldServer/doTick(BooleanSupplier)/return", """
                    return !entityplayer.isSpectator() && !entityplayer.isDeeplySleeping() && !entityplayer.fauxSleeping; // CraftBukkit
        """);
        source.insert("before WorldServer/doTick(BooleanSupplier)/call getChunkProvider", """
                this.timings.chunkProviderTick.startTiming(); // Paper - timings
        """);
        source.insert("after WorldServer/doTick(BooleanSupplier)/call getChunkProvider", """
                this.timings.chunkProviderTick.stopTiming(); // Paper - timings
        """);
        source.insert("before WorldServer/doTick(BooleanSupplier)/call getType", """
                timings.scheduledBlocks.startTiming(); // Spigot
        """);
        source.insert("after WorldServer/doTick(BooleanSupplier)/if [20/30]", """
                timings.scheduledBlocks.stopTiming(); // Spigot
        """);
        source.insert("before WorldServer/doTick(BooleanSupplier)/call getTime", """
                timings.doPortalForcer.startTiming(); // Spigot
        """);
        source.insert("after WorldServer/doTick(BooleanSupplier)/call getTime", """
                timings.doPortalForcer.stopTiming(); // Spigot
        """);
        source.insert("before WorldServer/doTick(BooleanSupplier)/access c", """
                this.timings.raids.startTiming(); // Paper - timings
        """);
        source.insert("after WorldServer/doTick(BooleanSupplier)/if [21/30]", """
                this.timings.raids.stopTiming(); // Paper - timings
        """);
        source.insert("before WorldServer/doTick(BooleanSupplier)/call ae", """
                timings.doSounds.startTiming(); // Spigot
        """);
        source.insert("after WorldServer/doTick(BooleanSupplier)/call ae", """
                timings.doSounds.stopTiming(); // Spigot
        """);
        source.replace("WorldServer/doTick(BooleanSupplier)/flag3", """
                boolean flag3 = true || !this.players.isEmpty() || !this.getForceLoadedChunks().isEmpty(); // CraftBukkit - this prevents entity cleanup, other issues on servers with no players
        """);
        source.insert("before WorldServer/doTick(BooleanSupplier)/call l", """
                    timings.tickEntities.startTiming(); // Spigot
        """);
        source.insert("after WorldServer/doTick(BooleanSupplier)/call get", """
                        // CraftBukkit start - Fixed an NPE
                        if (entity == null) {
                            continue;
                        }
                        // CraftBukkit end
        """);
        source.insert("before WorldServer/doTick(BooleanSupplier)/call hasNext", """
                    org.spigotmc.ActivationRange.activateEntities(this); // Spigot
                    timings.entityTick.startTiming(); // Spigot
                    TimingHistory.entityTicks += this.globalEntityList.size(); // Paper
        """);
        source.insert("before WorldServer/doTick(BooleanSupplier)/call getSpawnAnimals", """
                        /* CraftBukkit start - We prevent spawning in general, so this butchering is not needed
        """);
        source.insert("after WorldServer/doTick(BooleanSupplier)/if [26/30]", """
                        // CraftBukkit end */
        """);
        source.insert("tail WorldServer/doTick(BooleanSupplier)/block [41/43]", """
                            ++TimingHistory.entityTicks; // Paper
        """);
        source.insert("after WorldServer/doTick(BooleanSupplier)/block [36/43]", """
                    timings.entityTick.stopTiming(); // Spigot
        """);
        source.insert("before WorldServer/doTick(BooleanSupplier)/call poll", """
                    try (co.aikar.timings.Timing ignored = this.timings.newEntities.startTiming()) { // Paper - timings
        """);
        source.insert("after WorldServer/doTick(BooleanSupplier)/block [43/43]", """
                    } // Paper - timings
        """);
        source.insert("before WorldServer/doTick(BooleanSupplier)/call tickBlockEntities", """
                    timings.tickEntities.stopTiming(); // Spigot
        """);
        source.replace("WorldServer/a(Chunk, int)/call U", """
                if (!this.paperConfig.disableThunder && flag && this.U() && this.random.nextInt(100000) == 0) { // Paper - Disable thunder
        """);
        source.replace("WorldServer/a(Chunk, int)/flag1", """
                        boolean flag1 = this.getGameRules().getBoolean(GameRules.DO_MOB_SPAWNING) && this.random.nextDouble() < (double) difficultydamagescaler.b() * paperConfig.skeleHorseSpawnChance; // Paper
        """);
        source.replace("WorldServer/a(Chunk, int)/call addEntity", """
                            this.addEntity(entityhorseskeleton, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.LIGHTNING); // CraftBukkit
        """);
        source.replace("WorldServer/a(Chunk, int)/plus", """
                        this.strikeLightning(new EntityLightning(this, (double) blockposition.getX() + 0.5D, (double) blockposition.getY(), (double) blockposition.getZ() + 0.5D, flag1), org.bukkit.event.weather.LightningStrikeEvent.Cause.WEATHER); // CraftBukkit
        """);
        source.replace("before WorldServer/a(Chunk, int)/if [4/11]", "before WorldServer/a(Chunk, int)/call getHighestBlockYAt", """
                if (!this.paperConfig.disableIceAndSnow && this.random.nextInt(16) == 0) { // Paper - Disable ice and snow
        """);
        source.replace("WorldServer/a(Chunk, int)/access ICE", """
                        org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockFormEvent(this, blockposition1, Blocks.ICE.getBlockData(), null); // CraftBukkit
        """);
        source.replace("WorldServer/a(Chunk, int)/access SNOW", """
                        org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockFormEvent(this, blockposition, Blocks.SNOW.getBlockData(), null); // CraftBukkit
        """);
        source.insert("before WorldServer/a(Chunk, int)/greater_than", """
                timings.chunkTicksBlocks.startTiming(); // Paper
        """);
        source.insert("after WorldServer/a(Chunk, int)/call q", """
                                    iblockdata.getBlock().randomTick = true; // Paper - fix MC-113809
        """);
        source.insert("tail WorldServer/a(Chunk, int)/block [13/14]", """
                                    iblockdata.getBlock().randomTick = false; // Paper - fix MC-113809
        """);
        source.replace("after WorldServer/a(Chunk, int)/if [8/11]", "before WorldServer/a(Chunk, int)/call exit [2/2]", """
                timings.chunkTicksBlocks.stopTiming(); // Paper
        """);
        source.replace("before WorldServer/a(BlockPosition)/list", "before WorldServer/a(BlockPosition)/call f", """
                List<EntityLiving> list = this.a(EntityLiving.class, axisalignedbb, (java.util.function.Predicate<EntityLiving>) (entityliving) -> { // CraftBukkit - decompile error
        """);
        source.replace("WorldServer/everyoneSleeping()/call isSpectator", """
                        if (entityplayer.isSpectator() || (entityplayer.fauxSleeping && !entityplayer.isSleeping())) { // CraftBukkit
        """);
        source.replace("head WorldServer/clearWeather()", "before WorldServer/clearWeather()/call setStorm", """
                // CraftBukkit start
        """);
        source.replace("after WorldServer/clearWeather()/call setStorm", "before WorldServer/clearWeather()/call setThundering", """
                // If we stop due to everyone sleeping we should reset the weather duration to some other random value.
                // Not that everyone ever manages to get the whole server to sleep at the same time....
                if (!this.worldData.hasStorm()) {
                    this.worldData.setWeatherDuration(0);
                }
                // CraftBukkit end
        """);
        source.insert("tail WorldServer/clearWeather()", """
                // CraftBukkit start
                // If we stop due to everyone sleeping we should reset the weather duration to some other random value.
                // Not that everyone ever manages to get the whole server to sleep at the same time....
                if (!this.worldData.isThundering()) {
                    this.worldData.setThunderDuration(0);
                }
                // CraftBukkit end
        """);
        source.insert("after WorldServer/entityJoinedWorld(Entity)/instance_of", """
                    // Spigot start
                    if (!org.spigotmc.ActivationRange.checkIfActive(entity)) {
                        entity.ticksLived++;
                        entity.inactiveTick();
                        return;
                    }
                    // Spigot end

                    entity.tickTimer.startTiming(); // Spigot
        """);
        source.insert("after WorldServer/entityJoinedWorld(Entity)/call tick", """
                        entity.postTick(); // CraftBukkit
        """);
        source.insert("after WorldServer/entityJoinedWorld(Entity)/if [3/3]", """
                    entity.tickTimer.stopTiming(); // Spigot
        """);
        source.replace("after WorldServer/chunkCheck(Entity)/i", "after WorldServer/chunkCheck(Entity)/j", """
                int j = Math.min(15, Math.max(0, MathHelper.floor(entity.locY / 16.0D))); // Paper - stay consistent with chunk add/remove behavior
        """);
        source.replace("WorldServer/chunkCheck(Entity)/call bU", """
                    if (!entity.valid && !entity.bU() && !this.isChunkLoaded(i, k)) { // Paper - always load chunks to register valid entities location
        """);
        source.insert("before WorldServer/a(WorldSettings)/worldchunkmanager", """
                    // CraftBukkit start
                    if (this.generator != null) {
                        Random rand = new Random(this.getSeed());
                        org.bukkit.Location spawn = this.generator.getFixedSpawnLocation(((WorldServer) this).getWorld(), rand);

                        if (spawn != null) {
                            if (spawn.getWorld() != ((WorldServer) this).getWorld()) {
                                throw new IllegalStateException("Cannot set spawn point for " + this.worldData.getName() + " to be in another world (" + spawn.getWorld().getName() + ")");
                            } else {
                                this.worldData.setSpawn(new BlockPosition(spawn.getBlockX(), spawn.getBlockY(), spawn.getBlockZ()));
                                return;
                            }
                        }
                    }
                    // CraftBukkit end

                    // Paper start - this is useless if craftbukkit returns early
        """);
        source.insert("after WorldServer/a(WorldSettings)/chunkcoordintpair", """
                    // Paper end
        """);
        source.insert("before WorldServer/save(IProgressUpdate, boolean, boolean)", """
            // Paper start - derived from below
            public void saveIncrementally(boolean doFull) throws ExceptionWorldConflict {
                ChunkProviderServer chunkproviderserver = this.getChunkProvider();

                if (doFull) {
                    org.bukkit.Bukkit.getPluginManager().callEvent(new org.bukkit.event.world.WorldSaveEvent(getWorld()));
                }

                try (co.aikar.timings.Timing ignored = timings.worldSave.startTiming()) {
                    if (doFull) {
                        this.k_();
                    }

                    timings.worldSaveChunks.startTiming(); // Paper
                    if (!this.isSavingDisabled()) chunkproviderserver.saveIncrementally();
                    timings.worldSaveChunks.stopTiming(); // Paper


                    // CraftBukkit start - moved from MinecraftServer.saveChunks
                    // PAIL - rename
                    if (doFull) {
                        WorldServer worldserver1 = this;
                        WorldData worlddata = worldserver1.getWorldData();

                        worldserver1.getWorldBorder().a(worlddata);
                        worlddata.c(this.server.getBossBattleCustomData().c());
                        worldserver1.getDataManager().saveWorldData(worlddata, this.server.getPlayerList().r());
                        // CraftBukkit end
                    }
                }
            }
            // Paper end

        """);
        source.insert("after WorldServer/save(IProgressUpdate, boolean, boolean)/logical_complement", """
                    if (flag) org.bukkit.Bukkit.getPluginManager().callEvent(new org.bukkit.event.world.WorldSaveEvent(getWorld())); // CraftBukkit
                    try (co.aikar.timings.Timing ignored = timings.worldSave.startTiming()) { // Paper
        """);
        source.insert("before WorldServer/save(IProgressUpdate, boolean, boolean)/call save", """
                    timings.worldSaveChunks.startTiming(); // Paper
        """);
        source.insert("after WorldServer/save(IProgressUpdate, boolean, boolean)/call save", """
                    timings.worldSaveChunks.stopTiming(); // Paper
                    } // Paper
        """);
        source.insert("tail WorldServer/save(IProgressUpdate, boolean, boolean)", """

                // CraftBukkit start - moved from MinecraftServer.saveChunks
                // PAIL - rename
                WorldServer worldserver1 = this;
                WorldData worlddata = worldserver1.getWorldData();

                worldserver1.getWorldBorder().a(worlddata);
                worlddata.c(this.server.getBossBattleCustomData().c());
                worldserver1.getDataManager().saveWorldData(worlddata, this.server.getPlayerList().r());
                // CraftBukkit end
        """);
        source.replace("head WorldServer/l()", "before WorldServer/l()/call values", """
                // Paper start
                int[] values = this.countMobs(false);
                EnumCreatureType[] byId = EnumCreatureType.values();
                Object2IntMap<EnumCreatureType> ret = new Object2IntOpenHashMap<>();

                for (int i = 0, len = values.length; i < len; ++i) {
                    ret.put(byId[i], values[i]);
                }

                return ret;
            }
            public int[] countMobs(boolean updatePlayerCounts) {
                int[] ret = new int[EntityPlayer.ENUMCREATURETYPE_TOTAL_ENUMS];
                // Paper end
        """);
        source.replace("after WorldServer/l()/entity", "before WorldServer/l()/instance_of", """
                    if (entity.shouldBeRemoved) continue; // Paper
        """);
        source.replace("WorldServer/l()/call I", """
                        // CraftBukkit - Split out persistent check, don't apply it to special persistent mobs
                        if (entityinsentient.isTypeNotPersistent(0) && entityinsentient.isPersistent()) {
        """);
        source.replace("after WorldServer/l()/call b", "after WorldServer/l()/int_literal", """
                        // Paper start - Only count natural spawns
                        if (!this.paperConfig.countAllMobsForSpawning &&
                            !(entity.spawnReason == CreatureSpawnEvent.SpawnReason.NATURAL ||
                                entity.spawnReason == CreatureSpawnEvent.SpawnReason.CHUNK_GEN)) {
                            continue;
                        }
                        // Paper end
                        // Paper start - rework mob spawning
                        if (updatePlayerCounts) {
                            this.getChunkProvider().playerChunkMap.updatePlayerMobTypeMap(entity);
                        }
                        ++ret[enumcreaturetype.ordinal()];
                        // Paper end
        """);
        source.replace("before WorldServer/l()/return", "tail WorldServer/l()", """
                return ret;
        """);
        source.replace("head WorldServer/addEntity(Entity)/block", "tail WorldServer/addEntity(Entity)", """
                // CraftBukkit start
                return this.addEntity0(entity, CreatureSpawnEvent.SpawnReason.DEFAULT);
            }

            @Override
            public boolean addEntity(Entity entity, CreatureSpawnEvent.SpawnReason reason) {
                return this.addEntity0(entity, reason);
                // CraftBukkit end
        """);
        source.replace("head WorldServer/addEntitySerialized(Entity)", "tail WorldServer/addEntitySerialized(Entity)", """
                // CraftBukkit start
                return this.addEntitySerialized(entity, CreatureSpawnEvent.SpawnReason.DEFAULT);
            }

            public boolean addEntitySerialized(Entity entity, CreatureSpawnEvent.SpawnReason reason) {
                return this.addEntity0(entity, reason);
                // CraftBukkit end
        """);
        source.replace("before WorldServer/addEntity0(Entity)", "head WorldServer/addEntity0(Entity)", """
            // CraftBukkit start
            private boolean addEntity0(Entity entity, CreatureSpawnEvent.SpawnReason spawnReason) {
                org.spigotmc.AsyncCatcher.catchOp("entity add"); // Spigot
                if (entity.spawnReason == null) entity.spawnReason = spawnReason; // Paper
                // Paper start
                if (entity.valid) {
                    MinecraftServer.LOGGER.error("Attempted Double World add on " + entity, new Throwable());

                    if (DEBUG_ENTITIES) {
                        Throwable thr = entity.addedToWorldStack;
                        if (thr == null) {
                            MinecraftServer.LOGGER.error("Double add entity has no add stacktrace");
                        } else {
                            MinecraftServer.LOGGER.error("Double add stacktrace: ", thr);
                        }
                    }
                    return true;
                }
                // Paper end
        """);
        source.replace("WorldServer/addEntity0(Entity)/call warn", """
                    // Paper start
                    if (DEBUG_ENTITIES) {
                        new Throwable("Tried to add entity " + entity + " but it was marked as removed already").printStackTrace(); // CraftBukkit
                        getAddToWorldStackTrace(entity).printStackTrace();
                    }
                    // Paper end
                    // WorldServer.LOGGER.warn("Tried to add entity {} but it was marked as removed already", EntityTypes.getName(entity.getEntityType())); // CraftBukkit
        """);
        source.replace("WorldServer/addEntity0(Entity)/divide", """
                    if (!CraftEventFactory.doEntityAddEventCalling(this, entity, spawnReason)) {
                        return false;
                    }
                    // CraftBukkit end
                    IChunkAccess ichunkaccess = this.getChunkAt(MathHelper.floor(entity.locX / 16.0D), MathHelper.floor(entity.locZ / 16.0D), ChunkStatus.FULL, true); // Paper - always load chunks for entity adds
        """);
        source.replace("WorldServer/isUUIDTaken(Entity)/call warn", """
                    // Paper start
                    if (entity1.dead) {
                        unregisterEntity(entity1); // remove the existing entity
                        return false;
                    }

                    if (DEBUG_ENTITIES && entity.world.paperConfig.duplicateUUIDMode != PaperWorldConfig.DuplicateUUIDMode.NOTHING) {
                        WorldServer.LOGGER.error("Keeping entity {} that already exists with UUID {}", EntityTypes.getName(entity1.getEntityType()), entity.getUniqueID().toString()); // CraftBukkit // paper
                        WorldServer.LOGGER.error("Deleting duplicate entity {}", entity); // CraftBukkit // paper

                        if (entity1.addedToWorldStack != null) {
                            entity1.addedToWorldStack.printStackTrace();
                        }

                        getAddToWorldStackTrace(entity).printStackTrace();
                    }
                    // Paper end
        """);
        source.insert("head WorldServer/unloadChunk(Chunk)", """
                // Spigot Start
                for (TileEntity tileentity : chunk.getTileEntities().values())
                {
                    if ( tileentity instanceof IInventory )
                    {
                        for ( org.bukkit.entity.HumanEntity h : Lists.<org.bukkit.entity.HumanEntity>newArrayList((List<org.bukkit.entity.HumanEntity>) ( (IInventory) tileentity ).getViewers() ) )
                        {
                            if ( h instanceof org.bukkit.craftbukkit.entity.CraftHumanEntity )
                            {
                               ( (org.bukkit.craftbukkit.entity.CraftHumanEntity) h).getHandle().closeInventory(org.bukkit.event.inventory.InventoryCloseEvent.Reason.UNLOADED); // Paper
                            }
                        }
                    }
                }
                // Spigot End
        """);
        source.replace("after WorldServer/unloadChunk(Chunk)/call addAll", "before WorldServer/unloadChunk(Chunk)/i", """
                List[] aentityslice = chunk.getEntitySlices(); // Spigot
        """);
        source.replace("after WorldServer/unloadChunk(Chunk)/j", "before WorldServer/unloadChunk(Chunk)/iterator", """
                    List<Entity> entityslice = aentityslice[j]; // Spigot
        """);
        source.insert("after WorldServer/unloadChunk(Chunk)/entity", """
                        // Spigot Start
                        if ( entity instanceof IInventory )
                        {
                            for ( org.bukkit.entity.HumanEntity h : Lists.<org.bukkit.entity.HumanEntity>newArrayList( (List<org.bukkit.entity.HumanEntity>) ( (IInventory) entity ).getViewers() ) )
                            {
                                if ( h instanceof org.bukkit.craftbukkit.entity.CraftHumanEntity )
                                {
                                   ( (org.bukkit.craftbukkit.entity.CraftHumanEntity) h).getHandle().closeInventory(org.bukkit.event.inventory.InventoryCloseEvent.Reason.UNLOADED); // Paper
                                }
                            }
                        }
                        // Spigot End
        """);
        source.insert("head WorldServer/unregisterEntity(Entity)", """
                org.spigotmc.AsyncCatcher.catchOp("entity unregister"); // Spigot
                // Spigot start
                if ( entity instanceof EntityHuman )
                {
                    this.getMinecraftServer().worldServer.values().stream().map( WorldServer::getWorldPersistentData ).forEach( (worldData) ->
                    {
                        for (Object o : worldData.data.values() )
                        {
                            if ( o instanceof WorldMap )
                            {
                                WorldMap map = (WorldMap) o;
                                map.humans.remove( (EntityHuman) entity );
                                for ( Iterator<WorldMap.WorldMapHumanTracker> iter = (Iterator<WorldMap.WorldMapHumanTracker>) map.i.iterator(); iter.hasNext(); )
                                {
                                    if ( iter.next().trackee == entity )
                                    {
                                        map.decorations.remove(entity.getDisplayName().getString()); // Paper
                                        iter.remove();
                                    }
                                }
                            }
                        }
                    } );
                }
                // Spigot end

        """);
        source.insert("after WorldServer/unregisterEntity(Entity)/call a", """
                // CraftBukkit start - SPIGOT-5278
                if (entity instanceof EntityDrowned) {
                    this.H.remove(((EntityDrowned) entity).b);
                    this.H.remove(((EntityDrowned) entity).c);
                } else
                // CraftBukkit end
        """);
        source.replace("after WorldServer/unregisterEntity(Entity)/if [3/3]", "tail WorldServer/unregisterEntity(Entity)", """
                new com.destroystokyo.paper.event.entity.EntityRemoveFromWorldEvent(entity.getBukkitEntity()).callEvent(); // Paper - fire while valid
                entity.valid = false; // CraftBukkit
        """);
        source.insert("head WorldServer/registerEntity(Entity)", """
                org.spigotmc.AsyncCatcher.catchOp("entity register"); // Spigot
        """);
        source.replace("before WorldServer/registerEntity(Entity)/call getUniqueID", "before WorldServer/registerEntity(Entity)/call addEntity", """
                    if (DEBUG_ENTITIES) {
                        entity.addedToWorldStack = getAddToWorldStackTrace(entity);
                    }

                    Entity old = this.entitiesByUUID.put(entity.getUniqueID(), entity);
                    if (old != null && old.getId() != entity.getId() && old.valid && entity.world.paperConfig.duplicateUUIDMode != com.destroystokyo.paper.PaperWorldConfig.DuplicateUUIDMode.NOTHING) { // Paper
                        Logger logger = LogManager.getLogger();
                        logger.error("Overwrote an existing entity " + old + " with " + entity);
                        if (DEBUG_ENTITIES) {
                            if (old.addedToWorldStack != null) {
                                old.addedToWorldStack.printStackTrace();
                            } else {
                                logger.error("Oddly, the old entity was not added to the world in the normal way. Plugins?");
                            }
                            entity.addedToWorldStack.printStackTrace();
                        }
                    }

        """);
        source.insert("after WorldServer/registerEntity(Entity)/call addEntity", """
                    // CraftBukkit start - SPIGOT-5278
                    if (entity instanceof EntityDrowned) {
                        this.H.add(((EntityDrowned) entity).b);
                        this.H.add(((EntityDrowned) entity).c);
                    } else
                    // CraftBukkit end
        """);
        source.insert("after WorldServer/registerEntity(Entity)/if [3/3]", """
                    entity.valid = true; // CraftBukkit
                    // Paper start - Set origin location when the entity is being added to the world
                    if (entity.origin == null) {
                        entity.origin = entity.getBukkitEntity().getLocation();
                    }
                    // Paper end
                    entity.shouldBeRemoved = false; // Paper - shouldn't be removed after being re-added
                    new com.destroystokyo.paper.event.entity.EntityAddToWorldEvent(entity.getBukkitEntity()).callEvent(); // Paper - fire while valid
        """);
        source.insert("after WorldServer/removeEntity(Entity)/call unregisterEntity", """
                    entity.shouldBeRemoved = true; // Paper
        """);
        source.insert("head WorldServer/strikeLightning(EntityLightning)", """
                // CraftBukkit start
                this.strikeLightning(entitylightning, LightningStrikeEvent.Cause.UNKNOWN);
            }

            public void strikeLightning(EntityLightning entitylightning, LightningStrikeEvent.Cause cause) {
                LightningStrikeEvent lightning = new LightningStrikeEvent(this.getWorld(), (org.bukkit.entity.LightningStrike) entitylightning.getBukkitEntity(), cause);
                this.getServer().getPluginManager().callEvent(lightning);

                if (lightning.isCancelled()) {
                    return;
                }
                // CraftBukkit end
        """);
        source.replace("after WorldServer/strikeLightning(EntityLightning)/call add", "tail WorldServer/strikeLightning(EntityLightning)", """
                this.server.getPlayerList().sendPacketNearby((EntityHuman) null, entitylightning.locX, entitylightning.locY, entitylightning.locZ, paperConfig.maxLightningFlashDistance, this, new PacketPlayOutSpawnEntityWeather(entitylightning)); // Paper - use world instead of dimension, limit lightning strike effect distance
        """);
        source.insert("after WorldServer/a(int, BlockPosition, int)/iterator", """

                // CraftBukkit start
                EntityHuman entityhuman = null;
                Entity entity = this.getEntity(i);
                if (entity instanceof EntityHuman) entityhuman = (EntityHuman) entity;
                // CraftBukkit end
        """);
        source.insert("after WorldServer/a(int, BlockPosition, int)/d2", """

                        // CraftBukkit start
                        if (entityhuman != null && entityhuman instanceof EntityPlayer && !entityplayer.getBukkitEntity().canSee(((EntityPlayer) entityhuman).getBukkitEntity())) {
                            continue;
                        }
                        // CraftBukkit end
        """);
        source.insert("after WorldServer/notify(BlockPosition, IBlockData, IBlockData, int)/call c", """
                    boolean wasTicking = this.tickingEntities; this.tickingEntities = true; // Paper
        """);
        source.insert("tail WorldServer/notify(BlockPosition, IBlockData, IBlockData, int)/block [2/4]", """
                    this.tickingEntities = wasTicking; // Paper
        """);
        source.insert("after WorldServer/createExplosion(Entity, DamageSource, double, double, double, float, boolean, Explosion.Effect)/f", """
                // CraftBukkit start
                Explosion explosion = super.createExplosion(entity, damagesource, d0, d1, d2, f, flag, explosion_effect);

                if (explosion.wasCanceled) {
                    return explosion;
                }

                /* Remove
        """);
        source.insert("before WorldServer/createExplosion(Entity, DamageSource, double, double, double, float, boolean, Explosion.Effect)/equal_to", """
                */
                // CraftBukkit end - TODO: Check if explosions are still properly implemented
        """);
        source.replace("WorldServer/ae()/call b", """
                        this.server.getPlayerList().sendPacketNearby((EntityHuman) null, (double) blockactiondata.a().getX(), (double) blockactiondata.a().getY(), (double) blockactiondata.a().getZ(), 64.0D, this, new PacketPlayOutBlockAction(blockactiondata.a(), blockactiondata.b(), blockactiondata.c(), blockactiondata.d()));
        """);
        source.replace("head WorldServer/a(T, double, double, double, int, double, double, double, double)", "before WorldServer/a(T, double, double, double, int, double, double, double, double)/j", """
                // CraftBukkit - visibility api support
                return sendParticles(null, t0, d0, d1, d2, i, d3, d4, d5, d6, false);
            }

            public <T extends ParticleParam> int sendParticles(EntityPlayer sender, T t0, double d0, double d1, double d2, int i, double d3, double d4, double d5, double d6, boolean force) {
                // Paper start - Particle API Expansion
                return sendParticles(players, sender, t0, d0, d1, d2, i, d3, d4, d5, d6, force);
            }
            public <T extends ParticleParam> int sendParticles(List<EntityPlayer> receivers, EntityPlayer sender, T t0, double d0, double d1, double d2, int i, double d3, double d4, double d5, double d6, boolean force) {
                // Paper end
                PacketPlayOutWorldParticles packetplayoutworldparticles = new PacketPlayOutWorldParticles(t0, force, (float) d0, (float) d1, (float) d2, (float) d3, (float) d4, (float) d5, (float) d6, i);
                // CraftBukkit end
        """);
        source.replace("before WorldServer/a(T, double, double, double, int, double, double, double, double)/k", "after WorldServer/a(T, double, double, double, int, double, double, double, double)/call get", """
                for (EntityHuman entityhuman : receivers) { // Paper - Particle API Expansion
                    EntityPlayer entityplayer = (EntityPlayer) entityhuman; // Paper - Particle API Expansion
                    if (sender != null && !entityplayer.getBukkitEntity().canSee(sender.getBukkitEntity())) continue; // CraftBukkit
        """);
        source.replace("before WorldServer/a(T, double, double, double, int, double, double, double, double)/if", "after WorldServer/a(T, double, double, double, int, double, double, double, double)/call a", """
                    if (this.a(entityplayer, force, d0, d1, d2, packetplayoutworldparticles)) { // CraftBukkit
        """);
        source.replace("WorldServer/a(String)/new WorldMap", """
                    // CraftBukkit start
                    // We only get here when the data file exists, but is not a valid map
                    WorldMap newMap = new WorldMap(s);
                    MapInitializeEvent event = new MapInitializeEvent(newMap.mapView);
                    Bukkit.getServer().getPluginManager().callEvent(event);
                    return newMap;
                    // CraftBukkit end
        """);
        source.insert("before WorldServer/a_(BlockPosition)", """
            // Paper start - helper function for configurable spawn radius
            public void addTicketsForSpawn(int radiusInBlocks, BlockPosition spawn) {
                // In order to respect vanilla behavior, which is ensuring everything but the spawn border can tick, we add tickets
                // with level 31 for the non-border spawn chunks
                ChunkProviderServer chunkproviderserver = this.getChunkProvider();
                int tickRadius = radiusInBlocks - 16;

                // add ticking chunks
                for (int x = -tickRadius; x <= tickRadius; x += 16) {
                    for (int z = -tickRadius; z <= tickRadius; z += 16) {
                        // radius of 2 will have the current chunk be level 31
                        chunkproviderserver.addTicket(TicketType.START, new ChunkCoordIntPair(spawn.add(x, 0, z)), 2, Unit.INSTANCE);
                    }
                }

                // add border chunks

                // add border along x axis (including corner chunks)
                for (int x = -radiusInBlocks; x <= radiusInBlocks; x += 16) {
                    // top
                    chunkproviderserver.addTicket(TicketType.START, new ChunkCoordIntPair(spawn.add(x, 0, radiusInBlocks)), 1, Unit.INSTANCE); // level 32
                    // bottom
                    chunkproviderserver.addTicket(TicketType.START, new ChunkCoordIntPair(spawn.add(x, 0, -radiusInBlocks)), 1, Unit.INSTANCE); // level 32
                }

                // add border along z axis (excluding corner chunks)
                for (int z = -radiusInBlocks + 16; z < radiusInBlocks; z += 16) {
                    // right
                    chunkproviderserver.addTicket(TicketType.START, new ChunkCoordIntPair(spawn.add(radiusInBlocks, 0, z)), 1, Unit.INSTANCE); // level 32
                    // left
                    chunkproviderserver.addTicket(TicketType.START, new ChunkCoordIntPair(spawn.add(-radiusInBlocks, 0, z)), 1, Unit.INSTANCE); // level 32
                }
            }
            public void removeTicketsForSpawn(int radiusInBlocks, BlockPosition spawn) {
                // In order to respect vanilla behavior, which is ensuring everything but the spawn border can tick, we added tickets
                // with level 31 for the non-border spawn chunks
                ChunkProviderServer chunkproviderserver = this.getChunkProvider();
                int tickRadius = radiusInBlocks - 16;

                // remove ticking chunks
                for (int x = -tickRadius; x <= tickRadius; x += 16) {
                    for (int z = -tickRadius; z <= tickRadius; z += 16) {
                        // radius of 2 will have the current chunk be level 31
                        chunkproviderserver.removeTicket(TicketType.START, new ChunkCoordIntPair(spawn.add(x, 0, z)), 2, Unit.INSTANCE);
                    }
                }

                // remove border chunks

                // remove border along x axis (including corner chunks)
                for (int x = -radiusInBlocks; x <= radiusInBlocks; x += 16) {
                    // top
                    chunkproviderserver.removeTicket(TicketType.START, new ChunkCoordIntPair(spawn.add(x, 0, radiusInBlocks)), 1, Unit.INSTANCE); // level 32
                    // bottom
                    chunkproviderserver.removeTicket(TicketType.START, new ChunkCoordIntPair(spawn.add(x, 0, -radiusInBlocks)), 1, Unit.INSTANCE); // level 32
                }

                // remove border along z axis (excluding corner chunks)
                for (int z = -radiusInBlocks + 16; z < radiusInBlocks; z += 16) {
                    // right
                    chunkproviderserver.removeTicket(TicketType.START, new ChunkCoordIntPair(spawn.add(radiusInBlocks, 0, z)), 1, Unit.INSTANCE); // level 32
                    // left
                    chunkproviderserver.removeTicket(TicketType.START, new ChunkCoordIntPair(spawn.add(-radiusInBlocks, 0, z)), 1, Unit.INSTANCE); // level 32
                }
            }
            // Paper end

        """);
        source.replace("head WorldServer/a_(BlockPosition)/block", "after WorldServer/a_(BlockPosition)/call b", """
                // Paper - configurable spawn radius
                BlockPosition prevSpawn = this.getSpawn();
        """);
        source.replace("after WorldServer/a_(BlockPosition)/call a_", "tail WorldServer/a_(BlockPosition)", """
                if (this.keepSpawnInMemory) {
                    // if this keepSpawnInMemory is false a plugin has already removed our tickets, do not re-add
                    this.removeTicketsForSpawn(this.paperConfig.keepLoadedRange, prevSpawn);
                    this.addTicketsForSpawn(this.paperConfig.keepLoadedRange, blockposition);
                }
                // Paper end
        """);
        source.replace("before WorldServer/a(java.nio.file.Path)/access tileEntityList", "before WorldServer/a(java.nio.file.Path)/call getBlockTickList", """
                    bufferedwriter.write(String.format("block_entities: %d\\n", this.tileEntityListTick.size())); // Paper - remove unused list
        """);
        source.replace("after WorldServer/a(Writer)/csvwriter", "after WorldServer/a(Writer)/iterator", """
                Iterator iterator = this.tileEntityListTick.iterator(); // Paper - remove unused list
        """);
    }
}
