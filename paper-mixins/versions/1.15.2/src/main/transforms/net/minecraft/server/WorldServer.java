package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldServer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access Lists", """
        import co.aikar.timings.TimingHistory; // Paper
        import co.aikar.timings.Timings; // Paper

        import com.destroystokyo.paper.PaperWorldConfig; // Paper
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
        import org.bukkit.event.world.TimeSkipEvent;
        // CraftBukkit end

        """);
        source.replace("WorldServer/players", """
            public final List<EntityPlayer> players = Lists.newArrayList(); // Paper - private -> public
        """);
        source.insert("before WorldServer/server", """
            // Paper start
            List<java.lang.Runnable> afterEntityTickingTasks = Lists.newArrayList();
            public void doIfNotEntityTicking(java.lang.Runnable run) {
                if (tickingEntities) {
                    afterEntityTickingTasks.add(run);
                } else {
                    run.run();
                }
            }
            // Paper end
            public final PlayerChunkMap chunkMap; // Paper
        """);
        source.replace("before WorldServer/<init>(MinecraftServer, Executor, WorldNBTStorage, WorldData, DimensionManager, GameProfilerFiller, WorldLoadListener)", "after WorldServer/<init>(MinecraftServer, Executor, WorldNBTStorage, WorldData, DimensionManager, GameProfilerFiller, WorldLoadListener)/call f", """
            // CraftBukkit start
            private int tickPosition;
            boolean hasPhysicsEvent = true; // Paper
            private static Throwable getAddToWorldStackTrace(Entity entity) {
                return new Throwable(entity + " Added to world at " + new java.util.Date());
            }

            // Paper start - optimise getPlayerByUUID
            @Nullable
            @Override
            public EntityHuman getPlayerByUUID(UUID uuid) {
                Entity player = this.entitiesByUUID.get(uuid);
                return (player instanceof EntityHuman) ? (EntityHuman)player : null;
            }
            // Paper end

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
                            file = WorldServer.this.getChunkProvider().playerChunkMap.getVillagePlace().getFile(new ChunkCoordIntPair(chunkX, chunkZ), false);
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
                            file = WorldServer.this.getChunkProvider().playerChunkMap.getFile(new ChunkCoordIntPair(chunkX, chunkZ), false);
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

            // Paper start - rewrite ticklistserver
            void onChunkSetTicking(int chunkX, int chunkZ) {
                if (com.destroystokyo.paper.PaperConfig.useOptimizedTickList) {
                    ((com.destroystokyo.paper.server.ticklist.PaperTickList) this.nextTickListBlock).onChunkSetTicking(chunkX, chunkZ);
                    ((com.destroystokyo.paper.server.ticklist.PaperTickList) this.nextTickListFluid).onChunkSetTicking(chunkX, chunkZ);
                }
            }
            // Paper end - rewrite ticklistserver

            // Add env and gen to constructor
            public WorldServer(MinecraftServer minecraftserver, Executor executor, WorldNBTStorage worldnbtstorage, WorldData worlddata, DimensionManager dimensionmanager, GameProfilerFiller gameprofilerfiller, WorldLoadListener worldloadlistener, org.bukkit.World.Environment env, org.bukkit.generator.ChunkGenerator gen) {
                super(worlddata, dimensionmanager, executor, (world, worldprovider) -> { // Paper - pass executor down
                    // CraftBukkit start
                    ChunkGenerator<?> chunkGenerator;

                    if (gen != null) {
                        chunkGenerator = new org.bukkit.craftbukkit.generator.CustomChunkGenerator(world, gen);
                    } else {
                        chunkGenerator = worldprovider.getChunkGenerator();
                    }

                    return new ChunkProviderServer((WorldServer) world, worldnbtstorage.getDirectory(), worldnbtstorage.getDataFixer(), worldnbtstorage.f(), executor, chunkGenerator, world.spigotConfig.viewDistance, worldloadlistener, () -> { // Spigot
        """);
        source.replace("before WorldServer/<init>(MinecraftServer, Executor, WorldNBTStorage, WorldData, DimensionManager, GameProfilerFiller, WorldLoadListener)/boolean_literal", "before WorldServer/<init>(MinecraftServer, Executor, WorldNBTStorage, WorldData, DimensionManager, GameProfilerFiller, WorldLoadListener)/call newHashSet", """
                    // CraftBukkit end
                }, gameprofilerfiller, false, gen, env);
                this.pvpMode = minecraftserver.getPVP();
                worlddata.world = this;
                if (chunkProvider == null) { chunkMap = null; new Throwable("World created without a ChunkProvider!").printStackTrace(); } // Paper - figure out if something weird happened here
                else chunkMap = ((ChunkProviderServer) chunkProvider).playerChunkMap;
                // CraftBukkit end
                if (com.destroystokyo.paper.PaperConfig.useOptimizedTickList) {
                    this.nextTickListBlock = new com.destroystokyo.paper.server.ticklist.PaperTickList<>(this, (block) -> { // Paper - optimise TickListServer
                        return block == null || block.getBlockData().isAir();
                    }, IRegistry.BLOCK::getKey, IRegistry.BLOCK::get, this::b, "Blocks"); // Paper - Timings
                    this.nextTickListFluid = new com.destroystokyo.paper.server.ticklist.PaperTickList<>(this, (fluidtype) -> { // Paper - optimise TickListServer
                        return fluidtype == null || fluidtype == FluidTypes.EMPTY;
                    }, IRegistry.FLUID::getKey, IRegistry.FLUID::get, this::a, "Fluids"); // Paper - Timings
                } else {
                    this.nextTickListBlock = new TickListServer<>(this, (block) -> { // Paper - optimise TickListServer
                        return block == null || block.getBlockData().isAir();
                    }, IRegistry.BLOCK::getKey, IRegistry.BLOCK::get, this::b, "Blocks"); // Paper - Timings
                    this.nextTickListFluid = new TickListServer<>(this, (fluidtype) -> { // Paper - optimise TickListServer
                        return fluidtype == null || fluidtype == FluidTypes.EMPTY;
                    }, IRegistry.FLUID::getKey, IRegistry.FLUID::get, this::a, "Fluids"); // Paper - Timings
                }

        """);
        source.replace("before WorldServer/<init>(MinecraftServer, Executor, WorldNBTStorage, WorldData, DimensionManager, GameProfilerFiller, WorldLoadListener)/new MobSpawnerTrader", "tail WorldServer/<init>(MinecraftServer, Executor, WorldNBTStorage, WorldData, DimensionManager, GameProfilerFiller, WorldLoadListener)", """
                this.mobSpawnerTrader = this.worldProvider.getDimensionManager().getType() == DimensionManager.OVERWORLD ? new MobSpawnerTrader(this) : null; // CraftBukkit - getType()
                this.getServer().addWorld(this.getWorld()); // CraftBukkit

                this.asyncChunkTaskManager = new com.destroystokyo.paper.io.chunk.ChunkTaskManager(this); // Paper
        """);
        source.insert("before WorldServer/a(int, int, int)", """
            // CraftBukkit start
        """);
        source.replace("head WorldServer/a(int, int, int)", "after WorldServer/a(int, int, int)/i", """
            protected TileEntity getTileEntity(BlockPosition pos, boolean validate) {
                TileEntity result = super.getTileEntity(pos, validate);
                if (!validate || Thread.currentThread() != this.serverThread) {
                    // SPIGOT-5378: avoid deadlock, this can be called in loading logic (i.e lighting) but getType() will block on chunk load
                    return result;
                }
                Block type = getType(pos).getBlock();

                if (result != null && type != Blocks.AIR) {
                    if (!result.getTileType().isValidBlock(type)) {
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


            public BiomeBase getBiomeBySeed(int i, int j, int k) { return a(i, j, k); } // Paper - OBFHELPER
            @Override public BiomeBase a(int i, int j, int k) {
        """);
        source.insert("before WorldServer/doTick(BooleanSupplier)/if [12/31]", """
                /* CraftBukkit start
        """);
        source.insert("after WorldServer/doTick(BooleanSupplier)/if [14/31]", """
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
        source.replace("after WorldServer/doTick(BooleanSupplier)/call noneMatch", "before WorldServer/doTick(BooleanSupplier)/access DO_DAYLIGHT_CYCLE", """
                    // CraftBukkit start
                    long l = this.worldData.getDayTime() + 24000L;
                    TimeSkipEvent event = new TimeSkipEvent(this.getWorld(), TimeSkipEvent.SkipReason.NIGHT_SKIP, (l - l % 24000L) - this.getDayTime());
        """);
        source.replace("WorldServer/doTick(BooleanSupplier)/l", """
                        getServer().getPluginManager().callEvent(event);
                        if (!event.isCancelled()) {
                            this.setDayTime(this.getDayTime() + event.getSkipAmount());
                        }
        """);
        source.replace("WorldServer/doTick(BooleanSupplier)/remainder", "");
        source.replace("WorldServer/doTick(BooleanSupplier)/call wakeupPlayers", """
                    if (!event.isCancelled()) {
                        this.everyoneSleeping = false;
                        this.wakeupPlayers();
                    }
                    // CraftBukkit end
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
        source.insert("after WorldServer/doTick(BooleanSupplier)/if [20/31]", """
                timings.scheduledBlocks.stopTiming(); // Spigot
        """);
        source.insert("before WorldServer/doTick(BooleanSupplier)/call exitEnter [4/7]", """
                this.getMinecraftServer().midTickLoadChunks(); // Paper
        """);
        source.insert("before WorldServer/doTick(BooleanSupplier)/access persistentRaid", """
                this.timings.raids.startTiming(); // Paper - timings
        """);
        source.insert("after WorldServer/doTick(BooleanSupplier)/if [21/31]", """
                this.timings.raids.stopTiming(); // Paper - timings
        """);
        source.insert("before WorldServer/doTick(BooleanSupplier)/call ad", """
                timings.doSounds.startTiming(); // Spigot
        """);
        source.insert("after WorldServer/doTick(BooleanSupplier)/call ad", """
                timings.doSounds.stopTiming(); // Spigot
                this.getMinecraftServer().midTickLoadChunks(); // Paper
        """);
        source.replace("WorldServer/doTick(BooleanSupplier)/flag3", """
                boolean flag3 = true || !this.players.isEmpty() || !this.getForceLoadedChunks().isEmpty(); // CraftBukkit - this prevents entity cleanup, other issues on servers with no players
        """);
        source.insert("before WorldServer/doTick(BooleanSupplier)/call j", """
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
        source.insert("after WorldServer/doTick(BooleanSupplier)/if [26/31]", """
                        // CraftBukkit end */
        """);
        source.insert("after WorldServer/doTick(BooleanSupplier)/block [35/43]", """
                    timings.entityTick.stopTiming(); // Spigot
        """);
        source.insert("after WorldServer/doTick(BooleanSupplier)/assignment [26/27]", """
                    // Paper start
                    for (java.lang.Runnable run : this.afterEntityTickingTasks) {
                        try {
                            run.run();
                        } catch (Exception e) {
                            LOGGER.error("Error in After Entity Ticking Task", e);
                        }
                    }
                    this.afterEntityTickingTasks.clear();
                    // Paper end
                    this.getMinecraftServer().midTickLoadChunks(); // Paper
        """);
        source.insert("before WorldServer/doTick(BooleanSupplier)/call poll", """
                    try (co.aikar.timings.Timing ignored = this.timings.newEntities.startTiming()) { // Paper - timings
        """);
        source.insert("after WorldServer/doTick(BooleanSupplier)/call poll", """
                        if (!entity.isQueuedForRegister) continue; // Paper - ignore cancelled registers
        """);
        source.insert("after WorldServer/doTick(BooleanSupplier)/block [43/43]", """
                    } // Paper - timings
        """);
        source.insert("before WorldServer/doTick(BooleanSupplier)/call tickBlockEntities", """
                    timings.tickEntities.stopTiming(); // Spigot
                    this.getMinecraftServer().midTickLoadChunks(); // Paper
        """);
        source.replace("head WorldServer/wakeupPlayers()", "after WorldServer/wakeupPlayers()/type_cast", """
                (this.players.stream().filter(EntityLiving::isSleeping).collect(Collectors.toList())).forEach((entityplayer) -> { // CraftBukkit - decompile error
        """);
        source.replace("before WorldServer/a(Chunk, int)", "head WorldServer/a(Chunk, int)", """
            // Paper start - optimise random block ticking
            private final BlockPosition.MutableBlockPosition chunkTickMutablePosition = new BlockPosition.MutableBlockPosition();
            private final com.destroystokyo.paper.util.math.ThreadUnsafeRandom randomTickRandom = new com.destroystokyo.paper.util.math.ThreadUnsafeRandom();
            // Paper end

            public void a(Chunk chunk, int i) { final int randomTickSpeed = i; // Paper
        """);
        source.replace("WorldServer/a(Chunk, int)/blockposition", """
                final BlockPosition.MutableBlockPosition blockposition = this.chunkTickMutablePosition; // Paper - use mutable to reduce allocation rate, final to force compile fail on change
        """);
        source.replace("before WorldServer/a(Chunk, int)/call U", "before WorldServer/a(Chunk, int)/call isRainingAt", """
                if (!this.paperConfig.disableThunder && flag && this.U() && this.randomTickRandom.nextInt(100000) == 0) { // Paper - Disable thunder // Paper - optimise random ticking
                    blockposition.setValues(this.a(this.getRandomBlockPosition(j, 0, k, 15, blockposition))); // Paper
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
        source.replace("before WorldServer/a(Chunk, int)/if [4/11]", "after WorldServer/a(Chunk, int)/call down", """
                if (!this.paperConfig.disableIceAndSnow && this.randomTickRandom.nextInt(16) == 0) { // Paper - Disable ice and snow // Paper - optimise random ticking
                    // Paper start - optimise chunk ticking
                    this.getRandomBlockPosition(j, 0, k, 15, blockposition);
                    int normalY = chunk.getHighestBlockY(HeightMap.Type.MOTION_BLOCKING, blockposition.getX() & 15, blockposition.getZ() & 15);
                    int downY = normalY - 1;
                    blockposition.setY(normalY);
                    // Paper end
        """);
        source.replace("before WorldServer/a(Chunk, int)/use IWorldReader", "after WorldServer/a(Chunk, int)/access ICE", """
                    // Paper start - optimise chunk ticking
                    blockposition.setY(downY);
                    if (biomebase.a((IWorldReader) this, blockposition)) {
                        org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockFormEvent(this, blockposition, Blocks.ICE.getBlockData(), null); // CraftBukkit
                        // Paper end
        """);
        source.insert("before WorldServer/a(Chunk, int)/if [6/11]", """
                    blockposition.setY(normalY); // Paper
        """);
        source.replace("WorldServer/a(Chunk, int)/access SNOW", """
                        org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockFormEvent(this, blockposition, Blocks.SNOW.getBlockData(), null); // CraftBukkit
        """);
        source.replace("before WorldServer/a(Chunk, int)/access RAIN", "after WorldServer/a(Chunk, int)/call c", """
                    // Paper start - optimise chunk ticking
                    blockposition.setY(downY);
                    if (flag && this.getBiome(blockposition).d() == BiomeBase.Precipitation.RAIN) {
                        chunk.getType(blockposition).getBlock().c((World) this, blockposition);
                        // Paper end
        """);
        source.replace("before WorldServer/a(Chunk, int)/string_literal [3/4]", "before WorldServer/a(Chunk, int)/greater_than", """
                // Paper start - optimise random block ticking
                gameprofilerfiller.exit();
        """);
        source.replace("before WorldServer/a(Chunk, int)/array_type", "after WorldServer/a(Chunk, int)/l", """
                    gameprofilerfiller.enter("randomTick");
                    timings.chunkTicksBlocks.startTiming(); // Paper
        """);
        source.replace("before WorldServer/a(Chunk, int)/i1", "after WorldServer/a(Chunk, int)/chunksection", """
                    ChunkSection[] sections = chunk.getSections();
        """);
        source.replace("before WorldServer/a(Chunk, int)/not_equal_to", "after WorldServer/a(Chunk, int)/j1", """
                    for (int sectionIndex = 0; sectionIndex < 16; ++sectionIndex) {
                        ChunkSection section = sections[sectionIndex];
                        if (section == null || section.tickingList.size() == 0) {
                            continue;
                        }
        """);
        source.replace("before WorldServer/a(Chunk, int)/k1", "after WorldServer/a(Chunk, int)/blockposition2", """
                        int yPos = sectionIndex << 4;
        """);
        source.replace("before WorldServer/a(Chunk, int)/call enter [2/2]", "after WorldServer/a(Chunk, int)/minus", """
                        for (int a = 0; a < randomTickSpeed; ++a) {
                            int tickingBlocks = section.tickingList.size();
                            int index = this.randomTickRandom.nextInt(16 * 16 * 16);
                            if (index >= tickingBlocks) {
                                continue;
                            }
        """);
        source.replace("before WorldServer/a(Chunk, int)/call q", "after WorldServer/a(Chunk, int)/if [10/11]", """
                            long raw = section.tickingList.getRaw(index);
                            int location = com.destroystokyo.paper.util.maplist.IBlockDataList.getLocationFromRaw(raw);
                            int randomX = location & 15;
                            int randomY = ((location >>> (4 + 4)) & 255) | yPos;
                            int randomZ = (location >>> 4) & 15;
        """);
        source.replace("WorldServer/a(Chunk, int)/fluid", """
                            BlockPosition blockposition2 = blockposition.setValues(j + randomX, randomY, k + randomZ);
                            IBlockData iblockdata = com.destroystokyo.paper.util.maplist.IBlockDataList.getBlockDataFromRaw(raw);
        """);
        source.replace("before WorldServer/a(Chunk, int)/call h", "after WorldServer/a(Chunk, int)/if [11/11]", """
                            iblockdata.getBlock().randomTick = true; // Paper - fix MC-113809
                            iblockdata.b(this, blockposition2, this.randomTickRandom);
                            iblockdata.getBlock().randomTick = false; // Paper - fix MC-113809
        """);
        source.replace("before WorldServer/a(Chunk, int)/call exit [1/2]", "tail WorldServer/a(Chunk, int)/block [11/14]", """
                            // We drop the fluid tick since LAVA is ALREADY TICKED by the above method.
                            // TODO CHECK ON UPDATE
        """);
        source.insert("tail WorldServer/a(Chunk, int)/block [9/14]", """
                    gameprofilerfiller.exit();
                    timings.chunkTicksBlocks.stopTiming(); // Paper
                    getChunkProvider().getLightEngine().queueUpdate(); // Paper
                    // Paper end
        """);
        source.replace("after WorldServer/a(Chunk, int)/if [8/11]", "tail WorldServer/a(Chunk, int)", "");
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
        source.insert("before WorldServer/entityJoinedWorld(Entity)/call f", """
                    ++TimingHistory.entityTicks; // Paper - timings
                    // Spigot start
                    if (!org.spigotmc.ActivationRange.checkIfActive(entity)) {
                        entity.ticksLived++;
                        entity.inactiveTick();
                        return;
                    }
                    // Spigot end

                    TimingHistory.activatedEntityTicks++; // Paper - timings
                    entity.tickTimer.startTiming(); // Spigot
                    try { // Paper - timings
        """);
        source.insert("after WorldServer/entityJoinedWorld(Entity)/call tick", """
                        entity.postTick(); // CraftBukkit
        """);
        source.insert("after WorldServer/entityJoinedWorld(Entity)/if [3/3]", """
                    } finally { // Paper - timings
                    entity.tickTimer.stopTiming(); // Spigot
                    } // Paper - timings
        """);
        source.replace("after WorldServer/chunkCheck(Entity)/i", "after WorldServer/chunkCheck(Entity)/j", """
                int j =  Math.min(15, Math.max(0, MathHelper.floor(entity.locY() / 16.0D))); // Paper - stay consistent with chunk add/remove behavior;
        """);
        source.replace("after WorldServer/chunkCheck(Entity)/not_equal_to", "tail WorldServer/chunkCheck(Entity)/block [3/5]", """
                    // Paper start - remove entity if its in a chunk more correctly.
                    Chunk currentChunk = entity.getCurrentChunk();
                    if (currentChunk != null) {
                        currentChunk.removeEntity(entity);
        """);
        source.insert("after WorldServer/chunkCheck(Entity)/if [2/3]", """
                    // Paper end
        """);
        source.replace("WorldServer/chunkCheck(Entity)/call cc", """
                    if (!entity.valid && !entity.cc() && !this.isChunkLoaded(i, k)) { // Paper - always load chunks to register valid entities location
        """);
        source.insert("before WorldServer/a(WorldSettings)/worldchunkmanager", """
        //            Paper start - moved down
        //            WorldChunkManager worldchunkmanager = this.getChunkProvider().getChunkGenerator().getWorldChunkManager();
        //            List<BiomeBase> list = worldchunkmanager.a();
        //            Random random = new Random(this.getSeed());
        //            BlockPosition blockposition = worldchunkmanager.a(0, this.getSeaLevel(), 0, 256, list, random);
        //            ChunkCoordIntPair chunkcoordintpair = blockposition == null ? new ChunkCoordIntPair(0, 0) : new ChunkCoordIntPair(blockposition);
        //            Paper end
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
        source.replace("after WorldServer/a(WorldSettings)/chunkcoordintpair", "before WorldServer/a(WorldSettings)/if [3/8]", """
                    // Paper end
        """);
        source.replace("head WorldServer/g()", "after WorldServer/g()/type_cast", """
                WorldGenFeatureConfigured<?, ?> worldgenfeatureconfigured = WorldGenerator.BONUS_CHEST.b(WorldGenFeatureConfiguration.e); // CraftBukkit - decompile error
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
                        this.saveData();
                    }

                    timings.worldSaveChunks.startTiming(); // Paper
                    if (!this.isSavingDisabled()) chunkproviderserver.saveIncrementally();
                    timings.worldSaveChunks.stopTiming(); // Paper


                    // CraftBukkit start - moved from MinecraftServer.saveChunks
                    // PAIL - rename
                    if (doFull) {
                        WorldServer worldserver1 = this;
                        WorldData worlddata = worldserver1.getWorldData();

                        worldserver1.getWorldBorder().save(worlddata);
                        worlddata.setCustomBossEvents(this.server.getBossBattleCustomData().save());
                        worldserver1.getDataManager().saveWorldData(worlddata, this.server.getPlayerList().save());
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
                WorldServer worldserver1 = this;
                WorldData worlddata = worldserver1.getWorldData();

                worldserver1.getWorldBorder().save(worlddata);
                worlddata.setCustomBossEvents(this.server.getBossBattleCustomData().save());
                worldserver1.getDataManager().saveWorldData(worlddata, this.server.getPlayerList().save());
                // CraftBukkit end
        """);
        source.insert("before WorldServer/m_()", """
            protected void saveData() throws ExceptionWorldConflict { this.m_(); } // Paper - OBFHELPER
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
                    IChunkAccess ichunkaccess = this.getChunkAt(MathHelper.floor(entity.locX() / 16.0D), MathHelper.floor(entity.locZ() / 16.0D), ChunkStatus.FULL, true); // Paper - always load chunks for entity adds
        """);
        source.replace("WorldServer/isUUIDTaken(Entity)/call warn", """
                    // Paper start
                    if (entity1.dead) {
                        unregisterEntity(entity1); // remove the existing entity
                        return false;
                    }
                    // Paper end
                    WorldServer.LOGGER.error("Keeping entity {} that already exists with UUID {}", entity1, entity.getUniqueID().toString()); // CraftBukkit // paper
                    WorldServer.LOGGER.error("Deleting duplicate entity {}", entity); // CraftBukkit // paper

                    // Paper start
                    if (DEBUG_ENTITIES && entity.world.paperConfig.duplicateUUIDMode != PaperWorldConfig.DuplicateUUIDMode.NOTHING) {
                        if (entity1.addedToWorldStack != null) {
                            entity1.addedToWorldStack.printStackTrace();
                        }

                        getAddToWorldStackTrace(entity).printStackTrace();
                    }
                    // Paper end
        """);
        source.insert("head WorldServer/unloadChunk(Chunk)", """
                // Spigot Start
                for (TileEntity tileentity : chunk.getTileEntities().values()) {
                    if (tileentity instanceof IInventory) {
                        for (org.bukkit.entity.HumanEntity h : Lists.newArrayList(((IInventory) tileentity).getViewers())) {
                            h.closeInventory(org.bukkit.event.inventory.InventoryCloseEvent.Reason.UNLOADED); // Paper
                        }
                    }
                }
                // Spigot End
        """);
        source.replace("after WorldServer/unloadChunk(Chunk)/call addAll", "before WorldServer/unloadChunk(Chunk)/i", """
                List[] aentityslice = chunk.getEntitySlices(); // Spigot
        """);
        source.insert("before WorldServer/unloadChunk(Chunk)/j", """
                java.util.List<Entity> toMoveChunks = new java.util.ArrayList<>(); // Paper
        """);
        source.replace("after WorldServer/unloadChunk(Chunk)/j", "before WorldServer/unloadChunk(Chunk)/iterator", """
                    List<Entity> entityslice = aentityslice[j]; // Spigot
        """);
        source.insert("before WorldServer/unloadChunk(Chunk)/call getId", """
                            // Paper start - move out entities that shouldn't be in this chunk before it unloads
                            if (!entity.dead && (int) Math.floor(entity.locX()) >> 4 != chunk.getPos().x || (int) Math.floor(entity.locZ()) >> 4 != chunk.getPos().z) {
                                toMoveChunks.add(entity);
                                continue;
                            }
                            // Paper end

        """);
        source.insert("after WorldServer/unloadChunk(Chunk)/call unregisterEntity", """

                            if (entity.dead) iterator.remove(); // Paper - don't save dead entities during unload
        """);
        source.insert("after WorldServer/unloadChunk(Chunk)/for_loop", """
                // Paper start - move out entities that shouldn't be in this chunk before it unloads
                for (Entity entity : toMoveChunks) {
                    this.chunkCheck(entity);
                }
                // Paper end
        """);
        source.insert("head WorldServer/unregisterEntity(Entity)", """
                org.spigotmc.AsyncCatcher.catchOp("entity unregister"); // Spigot
                // Paper start - fix entity registration issues
                if (entity instanceof EntityComplexPart) {
                    // Usually this is a no-op for complex parts, and ID's should be removed, but go ahead and remove it anyways
                    // Dragon parts are handled special in register. they don't receive a valid = true or register by UUID etc.
                    this.entitiesById.remove(entity.getId(), entity);
                    return;
                }
                if (!entity.valid) {
                    // Someone called remove before we ever got added, cancel the add.
                    entity.isQueuedForRegister = false;
                    return;
                }
                // Paper end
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
                // Spigot Start
                if (entity.getBukkitEntity() instanceof org.bukkit.inventory.InventoryHolder) {
                    for (org.bukkit.entity.HumanEntity h : Lists.newArrayList(((org.bukkit.inventory.InventoryHolder) entity.getBukkitEntity()).getInventory().getViewers())) {
                        h.closeInventory(org.bukkit.event.inventory.InventoryCloseEvent.Reason.UNLOADED); // Paper
                    }
                }
                // Spigot End
        """);
        source.insert("after WorldServer/unregisterEntity(Entity)/call a", """
                // CraftBukkit start - SPIGOT-5278
                if (entity instanceof EntityDrowned) {
                    this.navigators.remove(((EntityDrowned) entity).navigationWater);
                    this.navigators.remove(((EntityDrowned) entity).navigationLand);
                } else
                // CraftBukkit end
        """);
        source.replace("after WorldServer/unregisterEntity(Entity)/if [3/3]", "tail WorldServer/unregisterEntity(Entity)", """
                new com.destroystokyo.paper.event.entity.EntityRemoveFromWorldEvent(entity.getBukkitEntity()).callEvent(); // Paper - fire while valid
                entity.valid = false; // CraftBukkit
        """);
        source.insert("head WorldServer/registerEntity(Entity)", """
                org.spigotmc.AsyncCatcher.catchOp("entity register"); // Spigot
                // Paper start - don't double enqueue entity registration
                //noinspection ObjectEquality
                if (this.entitiesById.get(entity.getId()) == entity) {
                    LOGGER.error(entity + " was already registered!");
                    new Throwable().printStackTrace();
                    return;
                }
                // Paper end
        """);
        source.replace("WorldServer/registerEntity(Entity)/access entitiesToAdd", """
                    if (!entity.isQueuedForRegister) { // Paper
                        this.entitiesToAdd.add(entity);
                        entity.isQueuedForRegister = true; // Paper
                    }
        """);
        source.insert("head WorldServer/registerEntity(Entity)/block [3/6]", """
                    entity.isQueuedForRegister = false; // Paper
        """);
        source.replace("before WorldServer/registerEntity(Entity)/call getUniqueID", "after WorldServer/registerEntity(Entity)/call addEntity", """
                    if (DEBUG_ENTITIES) {
                        entity.addedToWorldStack = getAddToWorldStackTrace(entity);
                    }

                    Entity old = this.entitiesByUUID.put(entity.getUniqueID(), entity);
                    if (old != null && old.getId() != entity.getId() && old.valid) {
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

                    // this.getChunkProvider().addEntity(entity); // Paper - moved down below valid=true
                    // CraftBukkit start - SPIGOT-5278
                    if (entity instanceof EntityDrowned) {
                        this.navigators.add(((EntityDrowned) entity).navigationWater);
                        this.navigators.add(((EntityDrowned) entity).navigationLand);
                    } else
                    // CraftBukkit end
        """);
        source.insert("after WorldServer/registerEntity(Entity)/if [3/3]", """
                    entity.valid = true; // CraftBukkit
                    this.getChunkProvider().addEntity(entity); // Paper - from above to be below valid=true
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
        source.replace("head WorldServer/removeEntityFromChunk(Entity)", "after WorldServer/removeEntityFromChunk(Entity)/ichunkaccess", """
                Chunk ichunkaccess = entity.getCurrentChunk(); // Paper - getChunkAt(x,z,full,false) is broken by CraftBukkit as it won't return an unloading chunk. Use our current chunk reference as this points to what chunk they need to be removed from anyways
        """);
        source.replace("before WorldServer/removeEntityFromChunk(Entity)/if", "before WorldServer/removeEntityFromChunk(Entity)/call b", """
                if (ichunkaccess != null) { // Paper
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
                this.server.getPlayerList().sendPacketNearby((EntityHuman) null, entitylightning.locX(), entitylightning.locY(), entitylightning.locZ(), paperConfig.maxLightningFlashDistance, this, new PacketPlayOutSpawnEntityWeather(entitylightning)); // Paper - use world instead of dimension, limit lightning strike effect distance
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
        source.replace("WorldServer/ad()/call b", """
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
                PacketPlayOutWorldParticles packetplayoutworldparticles = new PacketPlayOutWorldParticles(t0, force, d0, d1, d2, (float) d3, (float) d4, (float) d5, (float) d6, i);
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

                MCUtil.getSpiralOutChunks(spawn, radiusInBlocks >> 4).forEach(pair -> {
                    getChunkProvider().getChunkAtAsynchronously(pair.x, pair.z, true, false).exceptionally((ex) -> {
                        ex.printStackTrace();
                        return null;
                    });
                });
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
