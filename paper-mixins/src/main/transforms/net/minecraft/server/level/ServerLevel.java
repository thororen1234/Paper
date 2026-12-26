package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerLevel implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ServerLevel/use Level", """
        public class ServerLevel extends Level implements WorldGenLevel, ServerEntityGetter, ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel, ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemLevelReader, ca.spottedleaf.moonrise.patches.chunk_tick_iteration.ChunkTickServerLevel { // Paper - rewrite chunk system // Paper - chunk tick iteration
        """);
        source.replace("ServerLevel/serverLevelData", "    public final io.papermc.paper.world.saveddata.PaperLevelOverrides serverLevelData; // Paper - type\n");
        source.replace("ServerLevel/entityManager", "    // Paper - rewrite chunk system\n");
        if (source.version().equals("26.3")) {
            source.insert("before ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, ServerLevelData, ResourceKey<Level>, LevelStem, boolean, long, List<CustomSpawner>, boolean)", """
                // CraftBukkit start
                private final ResourceKey<LevelStem> typeKey;
                public final String bukkitName;
                public final UUID uuid;
                public final net.minecraft.server.level.progress.LevelLoadListener levelLoadListener;
                private final net.minecraft.world.level.gamerules.GameRules gameRules;
                private final WeatherData weatherData;
                public final net.minecraft.world.level.timers.TimerQueue<net.minecraft.server.MinecraftServer> scheduledEvents;
                public final WorldGenSettings worldGenSettings;
                private @Nullable ServerClockManager clockManager;
                public boolean hasPhysicsEvent = true; // Paper - BlockPhysicsEvent
                public boolean hasEntityMoveEvent; // Paper - Add EntityMoveEvent
                private static final org.bukkit.craftbukkit.persistence.CraftPersistentDataTypeRegistry DATA_TYPE_REGISTRY = new org.bukkit.craftbukkit.persistence.CraftPersistentDataTypeRegistry();
                public final org.bukkit.craftbukkit.persistence.CraftPersistentDataContainer persistentDataContainer = new org.bukkit.craftbukkit.persistence.CraftPersistentDataContainer(DATA_TYPE_REGISTRY);
                private final alternate.current.wire.WireHandler wireHandler = new alternate.current.wire.WireHandler(this); // Paper - optimize redstone (Alternate Current)

                @Override
                public @Nullable LevelChunk getChunkIfLoaded(int x, int z) {
                    return this.chunkSource.getChunkAtIfLoadedImmediately(x, z); // Paper - Use getChunkAtIfLoadedImmediately
                }

                @Override
                public ResourceKey<LevelStem> getTypeKey() {
                    return this.typeKey;
                }

                // Paper start
                public final boolean areChunksLoadedForMove(AABB box) {
                    // copied code from collision methods, so that we can guarantee that they won't load chunks (we don't override
                    // CollisionGetter methods for VoxelShapes)
                    // be more strict too, add a block (dumb plugins in move events?)
                    int minBlockX = Mth.floor(box.minX - 1.0E-7) - 3;
                    int maxBlockX = Mth.floor(box.maxX + 1.0E-7) + 3;

                    int minBlockZ = Mth.floor(box.minZ - 1.0E-7) - 3;
                    int maxBlockZ = Mth.floor(box.maxZ + 1.0E-7) + 3;

                    int minChunkX = minBlockX >> 4;
                    int maxChunkX = maxBlockX >> 4;

                    int minChunkZ = minBlockZ >> 4;
                    int maxChunkZ = maxBlockZ >> 4;

                    ServerChunkCache chunkProvider = this.getChunkSource();

                    for (int cx = minChunkX; cx <= maxChunkX; ++cx) {
                        for (int cz = minChunkZ; cz <= maxChunkZ; ++cz) {
                            if (chunkProvider.getChunkAtIfLoadedImmediately(cx, cz) == null) {
                                return false;
                            }
                        }
                    }

                    return true;
                }

                public final void loadChunksForMoveAsync(AABB box, ca.spottedleaf.concurrentutil.util.Priority priority,
                                                         java.util.function.Consumer<List<net.minecraft.world.level.chunk.ChunkAccess>> onLoad) {
                    // Paper - rewrite chunk system
                    int minBlockX = Mth.floor(box.minX - 1.0E-7) - 3;
                    int minBlockZ = Mth.floor(box.minZ - 1.0E-7) - 3;

                    int maxBlockX = Mth.floor(box.maxX + 1.0E-7) + 3;
                    int maxBlockZ = Mth.floor(box.maxZ + 1.0E-7) + 3;

                    int minChunkX = minBlockX >> 4;
                    int minChunkZ = minBlockZ >> 4;

                    int maxChunkX = maxBlockX >> 4;
                    int maxChunkZ = maxBlockZ >> 4;

                    this.loadChunks(minChunkX, minChunkZ, maxChunkX, maxChunkZ, priority, onLoad);
                }

                public final void loadChunks(int minChunkX, int minChunkZ, int maxChunkX, int maxChunkZ,
                                             ca.spottedleaf.concurrentutil.util.Priority priority,
                                             java.util.function.Consumer<List<net.minecraft.world.level.chunk.ChunkAccess>> onLoad) {
                    this.moonrise$loadChunksAsync(minChunkX, maxChunkX, minChunkZ, maxChunkZ, priority, onLoad); // Paper - rewrite chunk system
                }
                // Paper end

                // Paper start - optimise getPlayerByUUID
                @Nullable
                @Override
                public Player getPlayerByUUID(java.util.UUID uuid) {
                    final Player player = this.getServer().getPlayerList().getPlayer(uuid);
                    return player != null && player.level() == this ? player : null;
                }
                // Paper end - optimise getPlayerByUUID
                // Paper start - rewrite chunk system
                private final ca.spottedleaf.moonrise.patches.chunk_system.player.RegionizedPlayerChunkLoader.ViewDistanceHolder viewDistanceHolder = new ca.spottedleaf.moonrise.patches.chunk_system.player.RegionizedPlayerChunkLoader.ViewDistanceHolder();
                private final ca.spottedleaf.moonrise.patches.chunk_system.player.RegionizedPlayerChunkLoader chunkLoader = new ca.spottedleaf.moonrise.patches.chunk_system.player.RegionizedPlayerChunkLoader((ServerLevel)(Object)this);
                private final ca.spottedleaf.moonrise.patches.chunk_system.io.datacontroller.EntityDataController entityDataController;
                private final ca.spottedleaf.moonrise.patches.chunk_system.io.datacontroller.PoiDataController poiDataController;
                private final ca.spottedleaf.moonrise.patches.chunk_system.io.datacontroller.ChunkDataController chunkDataController;
                private final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkTaskScheduler chunkTaskScheduler;
                private long lastMidTickFailure;
                private long tickedBlocksOrFluids;
                private final ca.spottedleaf.moonrise.common.misc.NearbyPlayers nearbyPlayers = new ca.spottedleaf.moonrise.common.misc.NearbyPlayers((ServerLevel)(Object)this);
                private static final LevelChunk[] EMPTY_LEVEL_CHUNKS = new LevelChunk[0];
                private final ca.spottedleaf.moonrise.common.list.ReferenceList<LevelChunk> loadedChunks = new ca.spottedleaf.moonrise.common.list.ReferenceList<>(EMPTY_LEVEL_CHUNKS);
                private final ca.spottedleaf.moonrise.common.list.ReferenceList<LevelChunk> tickingChunks = new ca.spottedleaf.moonrise.common.list.ReferenceList<>(EMPTY_LEVEL_CHUNKS);
                private final ca.spottedleaf.moonrise.common.list.ReferenceList<LevelChunk> entityTickingChunks = new ca.spottedleaf.moonrise.common.list.ReferenceList<>(EMPTY_LEVEL_CHUNKS);

                @Override
                public final LevelChunk moonrise$getFullChunkIfLoaded(final int chunkX, final int chunkZ) {
                    return this.chunkSource.getChunkNow(chunkX, chunkZ);
                }

                @Override
                public final ChunkAccess moonrise$getAnyChunkIfLoaded(final int chunkX, final int chunkZ) {
                    final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder newChunkHolder = this.moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkKey(chunkX, chunkZ));
                    if (newChunkHolder == null) {
                        return null;
                    }
                    final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder.ChunkCompletion lastCompletion = newChunkHolder.getLastChunkCompletion();
                    return lastCompletion == null ? null : lastCompletion.chunk();
                }

                @Override
                public final ChunkAccess moonrise$getSpecificChunkIfLoaded(final int chunkX, final int chunkZ, final net.minecraft.world.level.chunk.status.ChunkStatus leastStatus) {
                    final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder newChunkHolder = this.moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(chunkX, chunkZ);
                    if (newChunkHolder == null) {
                        return null;
                    }
                    return newChunkHolder.getChunkIfPresentUnchecked(leastStatus);
                }

                @Override
                public final void moonrise$midTickTasks() {
                    ((ca.spottedleaf.moonrise.patches.chunk_system.server.ChunkSystemMinecraftServer)this.server).moonrise$executeMidTickTasks();
                }

                @Override
                public final ChunkAccess moonrise$syncLoadNonFull(final int chunkX, final int chunkZ, final net.minecraft.world.level.chunk.status.ChunkStatus status) {
                    return this.moonrise$getChunkTaskScheduler().syncLoadNonFull(chunkX, chunkZ, status);
                }

                @Override
                public final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkTaskScheduler moonrise$getChunkTaskScheduler() {
                    return this.chunkTaskScheduler;
                }

                @Override
                public final ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO.RegionDataController  moonrise$getChunkDataController() {
                    return this.chunkDataController;
                }

                @Override
                public final ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO.RegionDataController moonrise$getPoiChunkDataController() {
                    return this.poiDataController;
                }

                @Override
                public final ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO.RegionDataController moonrise$getEntityChunkDataController() {
                    return this.entityDataController;
                }

                @Override
                public final int moonrise$getRegionChunkShift() {
                    return io.papermc.paper.threadedregions.TickRegions.getRegionChunkShift();
                }

                @Override
                public final ca.spottedleaf.moonrise.patches.chunk_system.player.RegionizedPlayerChunkLoader moonrise$getPlayerChunkLoader() {
                    return this.chunkLoader;
                }

                @Override
                public final void moonrise$loadChunksAsync(final BlockPos pos, final int radiusBlocks,
                                                           final ca.spottedleaf.concurrentutil.util.Priority priority,
                                                           final java.util.function.Consumer<java.util.List<net.minecraft.world.level.chunk.ChunkAccess>> onLoad) {
                    this.moonrise$loadChunksAsync(
                        (pos.getX() - radiusBlocks) >> 4,
                        (pos.getX() + radiusBlocks) >> 4,
                        (pos.getZ() - radiusBlocks) >> 4,
                        (pos.getZ() + radiusBlocks) >> 4,
                        priority, onLoad
                    );
                }

                @Override
                public final void moonrise$loadChunksAsync(final BlockPos pos, final int radiusBlocks,
                                                           final net.minecraft.world.level.chunk.status.ChunkStatus chunkStatus, final ca.spottedleaf.concurrentutil.util.Priority priority,
                                                           final java.util.function.Consumer<java.util.List<net.minecraft.world.level.chunk.ChunkAccess>> onLoad) {
                    this.moonrise$loadChunksAsync(
                        (pos.getX() - radiusBlocks) >> 4,
                        (pos.getX() + radiusBlocks) >> 4,
                        (pos.getZ() - radiusBlocks) >> 4,
                        (pos.getZ() + radiusBlocks) >> 4,
                        chunkStatus, priority, onLoad
                    );
                }

                @Override
                public final void moonrise$loadChunksAsync(final int minChunkX, final int maxChunkX, final int minChunkZ, final int maxChunkZ,
                                                           final ca.spottedleaf.concurrentutil.util.Priority priority,
                                                           final java.util.function.Consumer<java.util.List<net.minecraft.world.level.chunk.ChunkAccess>> onLoad) {
                    this.moonrise$loadChunksAsync(minChunkX, maxChunkX, minChunkZ, maxChunkZ, net.minecraft.world.level.chunk.status.ChunkStatus.FULL, priority, onLoad);
                }

                @Override
                public final void moonrise$loadChunksAsync(final int minChunkX, final int maxChunkX, final int minChunkZ, final int maxChunkZ,
                                                           final net.minecraft.world.level.chunk.status.ChunkStatus chunkStatus, final ca.spottedleaf.concurrentutil.util.Priority priority,
                                                           final java.util.function.Consumer<java.util.List<net.minecraft.world.level.chunk.ChunkAccess>> onLoad) {
                    this.moonrise$loadChunksAsync(minChunkX, maxChunkX, minChunkZ, maxChunkZ, chunkStatus, priority, onLoad, null);
                }

                @Override
                public final void moonrise$loadChunksAsync(final int minChunkX, final int maxChunkX, final int minChunkZ, final int maxChunkZ,
                                                           final net.minecraft.world.level.chunk.status.ChunkStatus chunkStatus, final ca.spottedleaf.concurrentutil.util.Priority priority,
                                                           final java.util.function.Consumer<java.util.List<net.minecraft.world.level.chunk.ChunkAccess>> onLoad, final java.util.function.Consumer<net.minecraft.world.level.chunk.ChunkAccess> onEachLoad) {
                    final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkTaskScheduler chunkTaskScheduler = this.moonrise$getChunkTaskScheduler();
                    final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkHolderManager chunkHolderManager = chunkTaskScheduler.chunkHolderManager;

                    final int requiredChunks = (maxChunkX - minChunkX + 1) * (maxChunkZ - minChunkZ + 1);
                    final java.util.concurrent.atomic.AtomicInteger loadedChunks = new java.util.concurrent.atomic.AtomicInteger();
                    final Long holderIdentifier = ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkTaskScheduler.getNextChunkLoadId();
                    final int ticketLevel = ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkTaskScheduler.getTicketLevel(chunkStatus);

                    final List<ChunkAccess> ret = new ArrayList<>(requiredChunks);

                    final java.util.function.Consumer<net.minecraft.world.level.chunk.ChunkAccess> consumer = (final ChunkAccess chunk) -> {
                        if (chunk != null) {
                            synchronized (ret) {
                                ret.add(chunk);
                            }
                            chunkHolderManager.addTicketAtLevel(ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkTaskScheduler.CHUNK_LOAD, chunk.getPos(), ticketLevel, holderIdentifier);
                        }
                        if (onEachLoad != null) {
                            onEachLoad.accept(chunk);
                        }
                        if (loadedChunks.incrementAndGet() == requiredChunks) {
                            try {
                                if (onLoad != null) {
                                    onLoad.accept(java.util.Collections.unmodifiableList(ret));
                                }
                            } finally {
                                for (int i = 0, len = ret.size(); i < len; ++i) {
                                    final ChunkPos chunkPos = ret.get(i).getPos();

                                    chunkHolderManager.removeTicketAtLevel(ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkTaskScheduler.CHUNK_LOAD, chunkPos, ticketLevel, holderIdentifier);
                                }
                            }
                        }
                    };

                    for (int cx = minChunkX; cx <= maxChunkX; ++cx) {
                        for (int cz = minChunkZ; cz <= maxChunkZ; ++cz) {
                            ca.spottedleaf.moonrise.common.PlatformHooks.get().scheduleChunkLoad(
                                this, cx, cz, chunkStatus, true, priority, consumer
                            );
                        }
                    }
                }

                @Override
                public final ca.spottedleaf.moonrise.patches.chunk_system.player.RegionizedPlayerChunkLoader.ViewDistanceHolder moonrise$getViewDistanceHolder() {
                    return this.viewDistanceHolder;
                }

                @Override
                public final long moonrise$getLastMidTickFailure() {
                    return this.lastMidTickFailure;
                }

                @Override
                public final void moonrise$setLastMidTickFailure(final long time) {
                    this.lastMidTickFailure = time;
                }

                @Override
                public final ca.spottedleaf.moonrise.common.misc.NearbyPlayers moonrise$getNearbyPlayers() {
                    return this.nearbyPlayers;
                }

                @Override
                public final ca.spottedleaf.moonrise.common.list.ReferenceList<LevelChunk> moonrise$getLoadedChunks() {
                    return this.loadedChunks;
                }

                @Override
                public final ca.spottedleaf.moonrise.common.list.ReferenceList<LevelChunk> moonrise$getTickingChunks() {
                    return this.tickingChunks;
                }

                @Override
                public final ca.spottedleaf.moonrise.common.list.ReferenceList<LevelChunk> moonrise$getEntityTickingChunks() {
                    return this.entityTickingChunks;
                }

                @Override
                public final boolean moonrise$areChunksLoaded(final int fromX, final int fromZ, final int toX, final int toZ) {
                    final ServerChunkCache chunkSource = this.chunkSource;

                    for (int currZ = fromZ; currZ <= toZ; ++currZ) {
                        for (int currX = fromX; currX <= toX; ++currX) {
                            if (!chunkSource.hasChunk(currX, currZ)) {
                                return false;
                            }
                        }
                    }

                    return true;
                }

               @Override
               public final void moonrise$issueEmergencySave() {
                   this.moonrise$getChunkTaskScheduler().chunkHolderManager.saveAllChunks(
                       true, true, true, true
                   );
               }
                // Paper end - rewrite chunk system
                // Paper start - chunk tick iteration
                private final ca.spottedleaf.moonrise.common.list.ReferenceList<LevelChunk> playerTickingChunks = new ca.spottedleaf.moonrise.common.list.ReferenceList<>(EMPTY_LEVEL_CHUNKS);
                private final it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap playerTickingRequests = new it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap();

                @Override
                public final ca.spottedleaf.moonrise.common.list.ReferenceList<LevelChunk> moonrise$getPlayerTickingChunks() {
                    return this.playerTickingChunks;
                }

                @Override
                public final void moonrise$markChunkForPlayerTicking(final LevelChunk chunk) {
                    final ChunkPos pos = chunk.getPos();
                    if (!this.playerTickingRequests.containsKey(ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkKey(pos))) {
                        return;
                    }

                    this.playerTickingChunks.add(chunk);
                }

                @Override
                public final void moonrise$removeChunkForPlayerTicking(final LevelChunk chunk) {
                    this.playerTickingChunks.remove(chunk);
                }

                @Override
                public final void moonrise$addPlayerTickingRequest(final int chunkX, final int chunkZ) {
                    ca.spottedleaf.moonrise.common.util.TickThread.ensureTickThread((ServerLevel)(Object)this, chunkX, chunkZ, "Cannot add ticking request async");

                    final long chunkKey = ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkKey(chunkX, chunkZ);

                    if (this.playerTickingRequests.addTo(chunkKey, 1) != 0) {
                        // already added
                        return;
                    }

                    final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder chunkHolder = ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)(ServerLevel)(Object)this).moonrise$getChunkTaskScheduler()
                        .chunkHolderManager.getChunkHolder(chunkKey);

                    if (chunkHolder == null || !chunkHolder.isEntityTickingReady()) {
                        return;
                    }

                    this.playerTickingChunks.add((LevelChunk)chunkHolder.getCurrentChunk());
                }

                @Override
                public final void moonrise$removePlayerTickingRequest(final int chunkX, final int chunkZ) {
                    ca.spottedleaf.moonrise.common.util.TickThread.ensureTickThread((ServerLevel)(Object)this, chunkX, chunkZ, "Cannot remove ticking request async");

                    final long chunkKey = ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkKey(chunkX, chunkZ);
                    final int val = this.playerTickingRequests.addTo(chunkKey, -1);

                    if (val <= 0) {
                        throw new IllegalStateException("Negative counter");
                    }

                    if (val != 1) {
                        // still has at least one request
                        return;
                    }

                    this.playerTickingRequests.remove(chunkKey);

                    final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder chunkHolder = ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)(ServerLevel)(Object)this).moonrise$getChunkTaskScheduler()
                        .chunkHolderManager.getChunkHolder(chunkKey);

                    if (chunkHolder == null || !chunkHolder.isEntityTickingReady()) {
                        return;
                    }

                    this.playerTickingChunks.remove((LevelChunk)chunkHolder.getCurrentChunk());
                }
                // Paper end - chunk tick iteration

            """);
            source.replace("ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, ServerLevelData, ResourceKey<Level>, LevelStem, boolean, long, List<CustomSpawner>, boolean)/levelData", """
                    final WorldGenSettings worldGenSettings, // CraftBukkit
            """);
            source.insert("after ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, ServerLevelData, ResourceKey<Level>, LevelStem, boolean, long, List<CustomSpawner>, boolean)/tickTime", """
                    // Paper start - add parameters
                    , ResourceKey<LevelStem> typeKey,
                    org.bukkit.World.Environment env,
                    org.bukkit.generator.ChunkGenerator gen,
                    org.bukkit.generator.BiomeProvider biomeProvider,
                    SavedDataStorage savedDataStorage,
                    io.papermc.paper.world.PaperWorldLoader.LoadedWorldData loadedWorldData
                    // Paper end - add parameters
            """);
            source.replace("ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, ServerLevelData, ResourceKey<Level>, LevelStem, boolean, long, List<CustomSpawner>, boolean)/call type", """
                    // CraftBukkit start
                    final io.papermc.paper.world.saveddata.PaperLevelOverrides levelData = loadedWorldData.levelOverrides();
                    savedDataStorage.set(io.papermc.paper.world.saveddata.PaperLevelOverrides.TYPE, levelData);
                    savedDataStorage.set(io.papermc.paper.world.saveddata.PaperWorldMetadata.TYPE, new io.papermc.paper.world.saveddata.PaperWorldMetadata(loadedWorldData.uuid()));
                    savedDataStorage.set(io.papermc.paper.world.saveddata.PaperWorldPDC.TYPE, loadedWorldData.pdc() == null ? io.papermc.paper.world.saveddata.PaperWorldPDC.TYPE.constructor().get() : loadedWorldData.pdc());
                    final GameRules gameRules = new GameRules(server.getWorldData().enabledFeatures(), savedDataStorage.computeIfAbsent(net.minecraft.world.level.gamerules.GameRuleMap.TYPE));
                    this.gameRules = gameRules;
                    super(levelData, dimension, server.registryAccess(), levelStem.type(), false, isDebug, biomeZoomSeed, server.getMaxChainedNeighborUpdates(), loadedWorldData.bukkitName(), gen, biomeProvider, env, spigotConfig -> server.paperConfigurations.createWorldConfig(io.papermc.paper.configuration.PaperConfigurations.createWorldContextMap(server.storageSource.getDimensionPath(dimension), dimension.identifier(), spigotConfig, server.registryAccess(), gameRules)), executor); // Paper - create paper world configs // Paper - Anti-Xray - Pass executor
                    this.weatherData = savedDataStorage.computeIfAbsent(WeatherData.TYPE);
                    this.weatherData.setLevel(this);
                    this.typeKey = typeKey;
                    this.bukkitName = loadedWorldData.bukkitName();
                    this.uuid = loadedWorldData.uuid();
                    this.levelLoadListener = new net.minecraft.server.level.progress.LoggingLevelLoadListener(false, this);
                    this.worldGenSettings = worldGenSettings;
                    this.scheduledEvents = savedDataStorage.computeIfAbsent(net.minecraft.world.level.timers.TimerQueue.TYPE);
                    // CraftBukkit end
            """);
            source.insert("before ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, ServerLevelData, ResourceKey<Level>, LevelStem, boolean, long, List<CustomSpawner>, boolean)/call forceSynchronousWrites", """
                    // CraftBukkit start
                    // Paper start - per-world time
                    if (!io.papermc.paper.configuration.GlobalConfiguration.get().time.affectsAllWorlds) {
                        this.clockManager = savedDataStorage.computeIfAbsent(net.minecraft.world.clock.ServerClockManager.TYPE); // Paper - per-world time
                        this.clockManager.init(server, this); // Paper - per-world time
                    }
                    // Paper end - per-world time
                    if (loadedWorldData.pdc() != null) {
                        this.persistentDataContainer.putAll(loadedWorldData.pdc().persistentData().toTagCompound());
                    }

                    if (biomeProvider != null) {
                        net.minecraft.world.level.biome.BiomeSource biomeSource = new org.bukkit.craftbukkit.generator.CustomWorldChunkManager(this.getWorld(), biomeProvider, generator.getBiomeSource()); // Paper - add vanillaBiomeProvider
                        if (generator instanceof net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator noiseBased) {
                            generator = new net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator(biomeSource, noiseBased.generatorSettings());
                        } else if (generator instanceof net.minecraft.world.level.levelgen.FlatLevelSource flatLevel) {
                            generator = new net.minecraft.world.level.levelgen.FlatLevelSource(flatLevel.settings(), biomeSource);
                        }
                    }

                    if (gen != null) {
                        generator = new org.bukkit.craftbukkit.generator.CustomChunkGenerator(this, generator, gen);
                    }
                    // CraftBukkit end
            """);
            source.replace("before ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, ServerLevelData, ResourceKey<Level>, LevelStem, boolean, long, List<CustomSpawner>, boolean)/entityStorage", "after ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, ServerLevelData, ResourceKey<Level>, LevelStem, boolean, long, List<CustomSpawner>, boolean)/new ServerLevel.EntityCallbacks", """
                    // Paper - rewrite chunk system
            """);
            source.replace("before ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, ServerLevelData, ResourceKey<Level>, LevelStem, boolean, long, List<CustomSpawner>, boolean)/call getViewDistance", "after ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, ServerLevelData, ResourceKey<Level>, LevelStem, boolean, long, List<CustomSpawner>, boolean)/call getSimulationDistance", """
                        this.spigotConfig.viewDistance, // Spigot
                        this.spigotConfig.simulationDistance, // Spigot
            """);
            source.replace("ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, ServerLevelData, ResourceKey<Level>, LevelStem, boolean, long, List<CustomSpawner>, boolean)/member_reference", """
                        null // Paper - rewrite chunk system
                        , savedDataStorage // Paper - initialize SavedDataStorage earlier
            """);
            source.replace("ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, ServerLevelData, ResourceKey<Level>, LevelStem, boolean, long, List<CustomSpawner>, boolean)/call prepareWeather", """
                        this.prepareWeather(this.weatherData); // Paper - per-level WeatherData
            """);
            source.replace("ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, ServerLevelData, ResourceKey<Level>, LevelStem, boolean, long, List<CustomSpawner>, boolean)/call getWorldGenSettings", "");
            source.insert("before ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, ServerLevelData, ResourceKey<Level>, LevelStem, boolean, long, List<CustomSpawner>, boolean)/call chunkScanner", """
                        getTypeKey(), // Paper - pass level stem
            """);
            source.replace("ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, ServerLevelData, ResourceKey<Level>, LevelStem, boolean, long, List<CustomSpawner>, boolean)/new ServerWaypointManager", """
                    this.waypointManager = new ServerWaypointManager(this); // Paper - optimize ServerWaypointManager with locator bar disabled
            """);
            source.insert("after ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, ServerLevelData, ResourceKey<Level>, LevelStem, boolean, long, List<CustomSpawner>, boolean)/call updateSkyBrightness", """
                    // Paper start - rewrite chunk system
                    this.moonrise$setEntityLookup(new ca.spottedleaf.moonrise.patches.chunk_system.level.entity.server.ServerEntityLookup((ServerLevel)(Object)this, ((ServerLevel)(Object)this).new EntityCallbacks()));
                    this.chunkTaskScheduler = new ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkTaskScheduler((ServerLevel)(Object)this);
                    this.entityDataController = new ca.spottedleaf.moonrise.patches.chunk_system.io.datacontroller.EntityDataController(
                        new ca.spottedleaf.moonrise.patches.chunk_system.io.datacontroller.EntityDataController.EntityRegionFileStorage(
                            new RegionStorageInfo(levelStorage.getLevelId(), dimension, "entities"),
                            levelStorage.getDimensionPath(dimension).resolve("entities"),
                            server.forceSynchronousWrites()
                        ),
                        this.chunkTaskScheduler
                    );
                    this.poiDataController = new ca.spottedleaf.moonrise.patches.chunk_system.io.datacontroller.PoiDataController((ServerLevel)(Object)this, this.chunkTaskScheduler);
                    this.chunkDataController = new ca.spottedleaf.moonrise.patches.chunk_system.io.datacontroller.ChunkDataController((ServerLevel)(Object)this, this.chunkTaskScheduler);
                    // Paper end - rewrite chunk system
                    this.getCraftServer().addWorld(this.getWorld()); // CraftBukkit
            """);
            source.insert("before ServerLevel/getNextEntityId()", """
                // Paper start
                @Override
                public boolean hasChunk(int chunkX, int chunkZ) {
                    return this.getChunkSource().getChunkAtIfLoadedImmediately(chunkX, chunkZ) != null;
                }
                // Paper end

            """);
        } else {
            source.insert("before ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, ServerLevelData, ResourceKey<Level>, LevelStem, List<CustomSpawner>, boolean)", """
                // CraftBukkit start
                private final ResourceKey<LevelStem> typeKey;
                public final String bukkitName;
                public final UUID uuid;
                public final net.minecraft.server.level.progress.LevelLoadListener levelLoadListener;
                private final net.minecraft.world.level.gamerules.GameRules gameRules;
                private final WeatherData weatherData;
                public final net.minecraft.world.level.timers.TimerQueue<net.minecraft.server.MinecraftServer> scheduledEvents;
                public final WorldGenSettings worldGenSettings;
                private @Nullable ServerClockManager clockManager;
                public boolean hasPhysicsEvent = true; // Paper - BlockPhysicsEvent
                public boolean hasEntityMoveEvent; // Paper - Add EntityMoveEvent
                private static final org.bukkit.craftbukkit.persistence.CraftPersistentDataTypeRegistry DATA_TYPE_REGISTRY = new org.bukkit.craftbukkit.persistence.CraftPersistentDataTypeRegistry();
                public final org.bukkit.craftbukkit.persistence.CraftPersistentDataContainer persistentDataContainer = new org.bukkit.craftbukkit.persistence.CraftPersistentDataContainer(DATA_TYPE_REGISTRY);
                private final alternate.current.wire.WireHandler wireHandler = new alternate.current.wire.WireHandler(this); // Paper - optimize redstone (Alternate Current)

                @Override
                public @Nullable LevelChunk getChunkIfLoaded(int x, int z) {
                    return this.chunkSource.getChunkAtIfLoadedImmediately(x, z); // Paper - Use getChunkAtIfLoadedImmediately
                }

                @Override
                public ResourceKey<LevelStem> getTypeKey() {
                    return this.typeKey;
                }

                // Paper start
                public final boolean areChunksLoadedForMove(AABB box) {
                    // copied code from collision methods, so that we can guarantee that they won't load chunks (we don't override
                    // CollisionGetter methods for VoxelShapes)
                    // be more strict too, add a block (dumb plugins in move events?)
                    int minBlockX = Mth.floor(box.minX - 1.0E-7) - 3;
                    int maxBlockX = Mth.floor(box.maxX + 1.0E-7) + 3;

                    int minBlockZ = Mth.floor(box.minZ - 1.0E-7) - 3;
                    int maxBlockZ = Mth.floor(box.maxZ + 1.0E-7) + 3;

                    int minChunkX = minBlockX >> 4;
                    int maxChunkX = maxBlockX >> 4;

                    int minChunkZ = minBlockZ >> 4;
                    int maxChunkZ = maxBlockZ >> 4;

                    ServerChunkCache chunkProvider = this.getChunkSource();

                    for (int cx = minChunkX; cx <= maxChunkX; ++cx) {
                        for (int cz = minChunkZ; cz <= maxChunkZ; ++cz) {
                            if (chunkProvider.getChunkAtIfLoadedImmediately(cx, cz) == null) {
                                return false;
                            }
                        }
                    }

                    return true;
                }

                public final void loadChunksForMoveAsync(AABB box, ca.spottedleaf.concurrentutil.util.Priority priority,
                                                         java.util.function.Consumer<List<net.minecraft.world.level.chunk.ChunkAccess>> onLoad) {
                    // Paper - rewrite chunk system
                    int minBlockX = Mth.floor(box.minX - 1.0E-7) - 3;
                    int minBlockZ = Mth.floor(box.minZ - 1.0E-7) - 3;

                    int maxBlockX = Mth.floor(box.maxX + 1.0E-7) + 3;
                    int maxBlockZ = Mth.floor(box.maxZ + 1.0E-7) + 3;

                    int minChunkX = minBlockX >> 4;
                    int minChunkZ = minBlockZ >> 4;

                    int maxChunkX = maxBlockX >> 4;
                    int maxChunkZ = maxBlockZ >> 4;

                    this.loadChunks(minChunkX, minChunkZ, maxChunkX, maxChunkZ, priority, onLoad);
                }

                public final void loadChunks(int minChunkX, int minChunkZ, int maxChunkX, int maxChunkZ,
                                             ca.spottedleaf.concurrentutil.util.Priority priority,
                                             java.util.function.Consumer<List<net.minecraft.world.level.chunk.ChunkAccess>> onLoad) {
                    this.moonrise$loadChunksAsync(minChunkX, maxChunkX, minChunkZ, maxChunkZ, priority, onLoad); // Paper - rewrite chunk system
                }
                // Paper end

                // Paper start - optimise getPlayerByUUID
                @Nullable
                @Override
                public Player getPlayerByUUID(java.util.UUID uuid) {
                    final Player player = this.getServer().getPlayerList().getPlayer(uuid);
                    return player != null && player.level() == this ? player : null;
                }
                // Paper end - optimise getPlayerByUUID
                // Paper start - rewrite chunk system
                private final ca.spottedleaf.moonrise.patches.chunk_system.player.RegionizedPlayerChunkLoader.ViewDistanceHolder viewDistanceHolder = new ca.spottedleaf.moonrise.patches.chunk_system.player.RegionizedPlayerChunkLoader.ViewDistanceHolder();
                private final ca.spottedleaf.moonrise.patches.chunk_system.player.RegionizedPlayerChunkLoader chunkLoader = new ca.spottedleaf.moonrise.patches.chunk_system.player.RegionizedPlayerChunkLoader((ServerLevel)(Object)this);
                private final ca.spottedleaf.moonrise.patches.chunk_system.io.datacontroller.EntityDataController entityDataController;
                private final ca.spottedleaf.moonrise.patches.chunk_system.io.datacontroller.PoiDataController poiDataController;
                private final ca.spottedleaf.moonrise.patches.chunk_system.io.datacontroller.ChunkDataController chunkDataController;
                private final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkTaskScheduler chunkTaskScheduler;
                private long lastMidTickFailure;
                private long tickedBlocksOrFluids;
                private final ca.spottedleaf.moonrise.common.misc.NearbyPlayers nearbyPlayers = new ca.spottedleaf.moonrise.common.misc.NearbyPlayers((ServerLevel)(Object)this);
                private static final LevelChunk[] EMPTY_LEVEL_CHUNKS = new LevelChunk[0];
                private final ca.spottedleaf.moonrise.common.list.ReferenceList<LevelChunk> loadedChunks = new ca.spottedleaf.moonrise.common.list.ReferenceList<>(EMPTY_LEVEL_CHUNKS);
                private final ca.spottedleaf.moonrise.common.list.ReferenceList<LevelChunk> tickingChunks = new ca.spottedleaf.moonrise.common.list.ReferenceList<>(EMPTY_LEVEL_CHUNKS);
                private final ca.spottedleaf.moonrise.common.list.ReferenceList<LevelChunk> entityTickingChunks = new ca.spottedleaf.moonrise.common.list.ReferenceList<>(EMPTY_LEVEL_CHUNKS);

                @Override
                public final LevelChunk moonrise$getFullChunkIfLoaded(final int chunkX, final int chunkZ) {
                    return this.chunkSource.getChunkNow(chunkX, chunkZ);
                }

                @Override
                public final ChunkAccess moonrise$getAnyChunkIfLoaded(final int chunkX, final int chunkZ) {
                    final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder newChunkHolder = this.moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkKey(chunkX, chunkZ));
                    if (newChunkHolder == null) {
                        return null;
                    }
                    final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder.ChunkCompletion lastCompletion = newChunkHolder.getLastChunkCompletion();
                    return lastCompletion == null ? null : lastCompletion.chunk();
                }

                @Override
                public final ChunkAccess moonrise$getSpecificChunkIfLoaded(final int chunkX, final int chunkZ, final net.minecraft.world.level.chunk.status.ChunkStatus leastStatus) {
                    final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder newChunkHolder = this.moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(chunkX, chunkZ);
                    if (newChunkHolder == null) {
                        return null;
                    }
                    return newChunkHolder.getChunkIfPresentUnchecked(leastStatus);
                }

                @Override
                public final void moonrise$midTickTasks() {
                    ((ca.spottedleaf.moonrise.patches.chunk_system.server.ChunkSystemMinecraftServer)this.server).moonrise$executeMidTickTasks();
                }

                @Override
                public final ChunkAccess moonrise$syncLoadNonFull(final int chunkX, final int chunkZ, final net.minecraft.world.level.chunk.status.ChunkStatus status) {
                    return this.moonrise$getChunkTaskScheduler().syncLoadNonFull(chunkX, chunkZ, status);
                }

                @Override
                public final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkTaskScheduler moonrise$getChunkTaskScheduler() {
                    return this.chunkTaskScheduler;
                }

                @Override
                public final ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO.RegionDataController  moonrise$getChunkDataController() {
                    return this.chunkDataController;
                }

                @Override
                public final ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO.RegionDataController moonrise$getPoiChunkDataController() {
                    return this.poiDataController;
                }

                @Override
                public final ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO.RegionDataController moonrise$getEntityChunkDataController() {
                    return this.entityDataController;
                }

                @Override
                public final int moonrise$getRegionChunkShift() {
                    return io.papermc.paper.threadedregions.TickRegions.getRegionChunkShift();
                }

                @Override
                public final ca.spottedleaf.moonrise.patches.chunk_system.player.RegionizedPlayerChunkLoader moonrise$getPlayerChunkLoader() {
                    return this.chunkLoader;
                }

                @Override
                public final void moonrise$loadChunksAsync(final BlockPos pos, final int radiusBlocks,
                                                           final ca.spottedleaf.concurrentutil.util.Priority priority,
                                                           final java.util.function.Consumer<java.util.List<net.minecraft.world.level.chunk.ChunkAccess>> onLoad) {
                    this.moonrise$loadChunksAsync(
                        (pos.getX() - radiusBlocks) >> 4,
                        (pos.getX() + radiusBlocks) >> 4,
                        (pos.getZ() - radiusBlocks) >> 4,
                        (pos.getZ() + radiusBlocks) >> 4,
                        priority, onLoad
                    );
                }

                @Override
                public final void moonrise$loadChunksAsync(final BlockPos pos, final int radiusBlocks,
                                                           final net.minecraft.world.level.chunk.status.ChunkStatus chunkStatus, final ca.spottedleaf.concurrentutil.util.Priority priority,
                                                           final java.util.function.Consumer<java.util.List<net.minecraft.world.level.chunk.ChunkAccess>> onLoad) {
                    this.moonrise$loadChunksAsync(
                        (pos.getX() - radiusBlocks) >> 4,
                        (pos.getX() + radiusBlocks) >> 4,
                        (pos.getZ() - radiusBlocks) >> 4,
                        (pos.getZ() + radiusBlocks) >> 4,
                        chunkStatus, priority, onLoad
                    );
                }

                @Override
                public final void moonrise$loadChunksAsync(final int minChunkX, final int maxChunkX, final int minChunkZ, final int maxChunkZ,
                                                           final ca.spottedleaf.concurrentutil.util.Priority priority,
                                                           final java.util.function.Consumer<java.util.List<net.minecraft.world.level.chunk.ChunkAccess>> onLoad) {
                    this.moonrise$loadChunksAsync(minChunkX, maxChunkX, minChunkZ, maxChunkZ, net.minecraft.world.level.chunk.status.ChunkStatus.FULL, priority, onLoad);
                }

                @Override
                public final void moonrise$loadChunksAsync(final int minChunkX, final int maxChunkX, final int minChunkZ, final int maxChunkZ,
                                                           final net.minecraft.world.level.chunk.status.ChunkStatus chunkStatus, final ca.spottedleaf.concurrentutil.util.Priority priority,
                                                           final java.util.function.Consumer<java.util.List<net.minecraft.world.level.chunk.ChunkAccess>> onLoad) {
                    this.moonrise$loadChunksAsync(minChunkX, maxChunkX, minChunkZ, maxChunkZ, chunkStatus, priority, onLoad, null);
                }

                @Override
                public final void moonrise$loadChunksAsync(final int minChunkX, final int maxChunkX, final int minChunkZ, final int maxChunkZ,
                                                           final net.minecraft.world.level.chunk.status.ChunkStatus chunkStatus, final ca.spottedleaf.concurrentutil.util.Priority priority,
                                                           final java.util.function.Consumer<java.util.List<net.minecraft.world.level.chunk.ChunkAccess>> onLoad, final java.util.function.Consumer<net.minecraft.world.level.chunk.ChunkAccess> onEachLoad) {
                    final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkTaskScheduler chunkTaskScheduler = this.moonrise$getChunkTaskScheduler();
                    final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkHolderManager chunkHolderManager = chunkTaskScheduler.chunkHolderManager;

                    final int requiredChunks = (maxChunkX - minChunkX + 1) * (maxChunkZ - minChunkZ + 1);
                    final java.util.concurrent.atomic.AtomicInteger loadedChunks = new java.util.concurrent.atomic.AtomicInteger();
                    final Long holderIdentifier = ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkTaskScheduler.getNextChunkLoadId();
                    final int ticketLevel = ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkTaskScheduler.getTicketLevel(chunkStatus);

                    final List<ChunkAccess> ret = new ArrayList<>(requiredChunks);

                    final java.util.function.Consumer<net.minecraft.world.level.chunk.ChunkAccess> consumer = (final ChunkAccess chunk) -> {
                        if (chunk != null) {
                            synchronized (ret) {
                                ret.add(chunk);
                            }
                            chunkHolderManager.addTicketAtLevel(ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkTaskScheduler.CHUNK_LOAD, chunk.getPos(), ticketLevel, holderIdentifier);
                        }
                        if (onEachLoad != null) {
                            onEachLoad.accept(chunk);
                        }
                        if (loadedChunks.incrementAndGet() == requiredChunks) {
                            try {
                                if (onLoad != null) {
                                    onLoad.accept(java.util.Collections.unmodifiableList(ret));
                                }
                            } finally {
                                for (int i = 0, len = ret.size(); i < len; ++i) {
                                    final ChunkPos chunkPos = ret.get(i).getPos();

                                    chunkHolderManager.removeTicketAtLevel(ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkTaskScheduler.CHUNK_LOAD, chunkPos, ticketLevel, holderIdentifier);
                                }
                            }
                        }
                    };

                    for (int cx = minChunkX; cx <= maxChunkX; ++cx) {
                        for (int cz = minChunkZ; cz <= maxChunkZ; ++cz) {
                            ca.spottedleaf.moonrise.common.PlatformHooks.get().scheduleChunkLoad(
                                this, cx, cz, chunkStatus, true, priority, consumer
                            );
                        }
                    }
                }

                @Override
                public final ca.spottedleaf.moonrise.patches.chunk_system.player.RegionizedPlayerChunkLoader.ViewDistanceHolder moonrise$getViewDistanceHolder() {
                    return this.viewDistanceHolder;
                }

                @Override
                public final long moonrise$getLastMidTickFailure() {
                    return this.lastMidTickFailure;
                }

                @Override
                public final void moonrise$setLastMidTickFailure(final long time) {
                    this.lastMidTickFailure = time;
                }

                @Override
                public final ca.spottedleaf.moonrise.common.misc.NearbyPlayers moonrise$getNearbyPlayers() {
                    return this.nearbyPlayers;
                }

                @Override
                public final ca.spottedleaf.moonrise.common.list.ReferenceList<LevelChunk> moonrise$getLoadedChunks() {
                    return this.loadedChunks;
                }

                @Override
                public final ca.spottedleaf.moonrise.common.list.ReferenceList<LevelChunk> moonrise$getTickingChunks() {
                    return this.tickingChunks;
                }

                @Override
                public final ca.spottedleaf.moonrise.common.list.ReferenceList<LevelChunk> moonrise$getEntityTickingChunks() {
                    return this.entityTickingChunks;
                }

                @Override
                public final boolean moonrise$areChunksLoaded(final int fromX, final int fromZ, final int toX, final int toZ) {
                    final ServerChunkCache chunkSource = this.chunkSource;

                    for (int currZ = fromZ; currZ <= toZ; ++currZ) {
                        for (int currX = fromX; currX <= toX; ++currX) {
                            if (!chunkSource.hasChunk(currX, currZ)) {
                                return false;
                            }
                        }
                    }

                    return true;
                }

               @Override
               public final void moonrise$issueEmergencySave() {
                   this.moonrise$getChunkTaskScheduler().chunkHolderManager.saveAllChunks(
                       true, true, true, true
                   );
               }
                // Paper end - rewrite chunk system
                // Paper start - chunk tick iteration
                private final ca.spottedleaf.moonrise.common.list.ReferenceList<LevelChunk> playerTickingChunks = new ca.spottedleaf.moonrise.common.list.ReferenceList<>(EMPTY_LEVEL_CHUNKS);
                private final it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap playerTickingRequests = new it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap();

                @Override
                public final ca.spottedleaf.moonrise.common.list.ReferenceList<LevelChunk> moonrise$getPlayerTickingChunks() {
                    return this.playerTickingChunks;
                }

                @Override
                public final void moonrise$markChunkForPlayerTicking(final LevelChunk chunk) {
                    final ChunkPos pos = chunk.getPos();
                    if (!this.playerTickingRequests.containsKey(ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkKey(pos))) {
                        return;
                    }

                    this.playerTickingChunks.add(chunk);
                }

                @Override
                public final void moonrise$removeChunkForPlayerTicking(final LevelChunk chunk) {
                    this.playerTickingChunks.remove(chunk);
                }

                @Override
                public final void moonrise$addPlayerTickingRequest(final int chunkX, final int chunkZ) {
                    ca.spottedleaf.moonrise.common.util.TickThread.ensureTickThread((ServerLevel)(Object)this, chunkX, chunkZ, "Cannot add ticking request async");

                    final long chunkKey = ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkKey(chunkX, chunkZ);

                    if (this.playerTickingRequests.addTo(chunkKey, 1) != 0) {
                        // already added
                        return;
                    }

                    final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder chunkHolder = ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)(ServerLevel)(Object)this).moonrise$getChunkTaskScheduler()
                        .chunkHolderManager.getChunkHolder(chunkKey);

                    if (chunkHolder == null || !chunkHolder.isEntityTickingReady()) {
                        return;
                    }

                    this.playerTickingChunks.add((LevelChunk)chunkHolder.getCurrentChunk());
                }

                @Override
                public final void moonrise$removePlayerTickingRequest(final int chunkX, final int chunkZ) {
                    ca.spottedleaf.moonrise.common.util.TickThread.ensureTickThread((ServerLevel)(Object)this, chunkX, chunkZ, "Cannot remove ticking request async");

                    final long chunkKey = ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkKey(chunkX, chunkZ);
                    final int val = this.playerTickingRequests.addTo(chunkKey, -1);

                    if (val <= 0) {
                        throw new IllegalStateException("Negative counter");
                    }

                    if (val != 1) {
                        // still has at least one request
                        return;
                    }

                    this.playerTickingRequests.remove(chunkKey);

                    final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder chunkHolder = ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)(ServerLevel)(Object)this).moonrise$getChunkTaskScheduler()
                        .chunkHolderManager.getChunkHolder(chunkKey);

                    if (chunkHolder == null || !chunkHolder.isEntityTickingReady()) {
                        return;
                    }

                    this.playerTickingChunks.remove((LevelChunk)chunkHolder.getCurrentChunk());
                }
                // Paper end - chunk tick iteration

            """);
            source.replace("ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, ServerLevelData, ResourceKey<Level>, LevelStem, List<CustomSpawner>, boolean)/levelData", """
                    final WorldGenSettings worldGenSettings, // CraftBukkit
            """);
            source.insert("after ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, ServerLevelData, ResourceKey<Level>, LevelStem, List<CustomSpawner>, boolean)/tickTime", """
                    // Paper start - add parameters
                    , ResourceKey<LevelStem> typeKey,
                    org.bukkit.World.Environment env,
                    org.bukkit.generator.ChunkGenerator gen,
                    org.bukkit.generator.BiomeProvider biomeProvider,
                    SavedDataStorage savedDataStorage,
                    io.papermc.paper.world.PaperWorldLoader.LoadedWorldData loadedWorldData
                    // Paper end - add parameters
            """);
            source.replace("ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, ServerLevelData, ResourceKey<Level>, LevelStem, List<CustomSpawner>, boolean)/call type", """
                    // CraftBukkit start
                    final io.papermc.paper.world.saveddata.PaperLevelOverrides levelData = loadedWorldData.levelOverrides();
                    savedDataStorage.set(io.papermc.paper.world.saveddata.PaperLevelOverrides.TYPE, levelData);
                    savedDataStorage.set(io.papermc.paper.world.saveddata.PaperWorldMetadata.TYPE, new io.papermc.paper.world.saveddata.PaperWorldMetadata(loadedWorldData.uuid()));
                    savedDataStorage.set(io.papermc.paper.world.saveddata.PaperWorldPDC.TYPE, loadedWorldData.pdc() == null ? io.papermc.paper.world.saveddata.PaperWorldPDC.TYPE.constructor().get() : loadedWorldData.pdc());
                    final GameRules gameRules = new GameRules(server.getWorldData().enabledFeatures(), savedDataStorage.computeIfAbsent(net.minecraft.world.level.gamerules.GameRuleMap.TYPE));
                    this.gameRules = gameRules;
                    super(levelData, dimension, server.registryAccess(), levelStem.type(), false, server.getMaxChainedNeighborUpdates(), loadedWorldData.bukkitName(), gen, biomeProvider, env, () -> server.paperConfigurations.createWorldConfig(io.papermc.paper.configuration.PaperConfigurations.createWorldContextMap(server, dimension, gameRules)), executor); // Paper - create paper world configs // Paper - Anti-Xray - Pass executor
                    this.weatherData = savedDataStorage.computeIfAbsent(WeatherData.TYPE);
                    this.weatherData.setLevel(this);
                    this.typeKey = typeKey;
                    this.bukkitName = loadedWorldData.bukkitName();
                    this.uuid = loadedWorldData.uuid();
                    this.levelLoadListener = new net.minecraft.server.level.progress.LoggingLevelLoadListener(false, this);
                    this.worldGenSettings = worldGenSettings;
                    this.scheduledEvents = savedDataStorage.computeIfAbsent(net.minecraft.world.level.timers.TimerQueue.TYPE);
                    // CraftBukkit end
            """);
            source.insert("before ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, ServerLevelData, ResourceKey<Level>, LevelStem, List<CustomSpawner>, boolean)/call forceSynchronousWrites", """
                    // CraftBukkit start
                    // Paper start - per-world time
                    if (!io.papermc.paper.configuration.GlobalConfiguration.get().time.affectsAllWorlds) {
                        this.clockManager = savedDataStorage.computeIfAbsent(net.minecraft.world.clock.ServerClockManager.TYPE); // Paper - per-world time
                        this.clockManager.init(server, this); // Paper - per-world time
                    }
                    // Paper end - per-world time
                    if (loadedWorldData.pdc() != null) {
                        this.persistentDataContainer.putAll(loadedWorldData.pdc().persistentData().toTagCompound());
                    }

                    if (biomeProvider != null) {
                        net.minecraft.world.level.biome.BiomeSource biomeSource = new org.bukkit.craftbukkit.generator.CustomWorldChunkManager(this.getWorld(), biomeProvider, generator.getBiomeSource()); // Paper - add vanillaBiomeProvider
                        if (generator instanceof net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator noiseBased) {
                            generator = new net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator(biomeSource, noiseBased.generatorSettings());
                        } else if (generator instanceof net.minecraft.world.level.levelgen.FlatLevelSource flatLevel) {
                            generator = new net.minecraft.world.level.levelgen.FlatLevelSource(flatLevel.settings(), biomeSource);
                        }
                    }

                    if (gen != null) {
                        generator = new org.bukkit.craftbukkit.generator.CustomChunkGenerator(this, generator, gen);
                    }
                    // CraftBukkit end
            """);
            source.replace("before ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, ServerLevelData, ResourceKey<Level>, LevelStem, List<CustomSpawner>, boolean)/entityStorage", "after ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, ServerLevelData, ResourceKey<Level>, LevelStem, List<CustomSpawner>, boolean)/new ServerLevel.EntityCallbacks", """
                    // Paper - rewrite chunk system
            """);
            source.replace("before ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, ServerLevelData, ResourceKey<Level>, LevelStem, List<CustomSpawner>, boolean)/call getViewDistance", "after ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, ServerLevelData, ResourceKey<Level>, LevelStem, List<CustomSpawner>, boolean)/call getSimulationDistance", """
                        this.paperConfig().chunks.viewDistance.or(server.getPlayerList().getViewDistance()), // Paper - per world view distance
                        this.paperConfig().chunks.simulationDistance.or(server.getPlayerList().getSimulationDistance()), // Paper - per world simulation distance
            """);
            source.replace("ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, ServerLevelData, ResourceKey<Level>, LevelStem, List<CustomSpawner>, boolean)/member_reference", """
                        null // Paper - rewrite chunk system
                        , savedDataStorage // Paper - initialize SavedDataStorage earlier
            """);
            source.replace("ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, ServerLevelData, ResourceKey<Level>, LevelStem, List<CustomSpawner>, boolean)/call prepareWeather", """
                        this.prepareWeather(this.weatherData); // Paper - per-level WeatherData
            """);
            source.replace("ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, ServerLevelData, ResourceKey<Level>, LevelStem, List<CustomSpawner>, boolean)/call getWorldGenSettings", "");
            source.replace("ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, ServerLevelData, ResourceKey<Level>, LevelStem, List<CustomSpawner>, boolean)/call chunkScanner", """
                        getTypeKey(), // Paper - pass level stem
                        this.chunkSource.chunkScanner() instanceof ca.spottedleaf.moonrise.patches.chunk_system.storage.ChunkMapChunkScanAccess chunkMapScanAccess ? chunkMapScanAccess.withPriority(ca.spottedleaf.concurrentutil.util.Priority.BLOCKING) : this.chunkSource.chunkScanner(), // Paper - rewrite chunk system - StructureCheck joins on its scans from the main thread, so schedule them at blocking priority
            """);
            source.replace("ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, ServerLevelData, ResourceKey<Level>, LevelStem, List<CustomSpawner>, boolean)/new ServerWaypointManager", """
                    this.waypointManager = new ServerWaypointManager(this); // Paper - optimize ServerWaypointManager with locator bar disabled
            """);
            source.insert("after ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, ServerLevelData, ResourceKey<Level>, LevelStem, List<CustomSpawner>, boolean)/call updateSkyBrightness", """
                    // Paper start - rewrite chunk system
                    this.moonrise$setEntityLookup(new ca.spottedleaf.moonrise.patches.chunk_system.level.entity.server.ServerEntityLookup((ServerLevel)(Object)this, ((ServerLevel)(Object)this).new EntityCallbacks()));
                    this.chunkTaskScheduler = new ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkTaskScheduler((ServerLevel)(Object)this);
                    this.entityDataController = new ca.spottedleaf.moonrise.patches.chunk_system.io.datacontroller.EntityDataController(
                        new ca.spottedleaf.moonrise.patches.chunk_system.io.datacontroller.EntityDataController.EntityRegionFileStorage(
                            new RegionStorageInfo(levelStorage.getLevelId(), dimension, "entities"),
                            levelStorage.getDimensionPath(dimension).resolve("entities"),
                            server.forceSynchronousWrites()
                        ),
                        this.chunkTaskScheduler
                    );
                    this.poiDataController = new ca.spottedleaf.moonrise.patches.chunk_system.io.datacontroller.PoiDataController((ServerLevel)(Object)this, this.chunkTaskScheduler);
                    this.chunkDataController = new ca.spottedleaf.moonrise.patches.chunk_system.io.datacontroller.ChunkDataController((ServerLevel)(Object)this, this.chunkTaskScheduler);
                    // Paper end - rewrite chunk system
                    this.getCraftServer().addWorld(this.getWorld()); // CraftBukkit
                }

                // Paper start
                @Override
                public boolean hasChunk(int chunkX, int chunkZ) {
                    return this.getChunkSource().getChunkAtIfLoadedImmediately(chunkX, chunkZ) != null;
            """);
            source.insert("after ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, ServerLevelData, ResourceKey<Level>, LevelStem, List<CustomSpawner>, boolean)", """
                // Paper end
            """);
        }
        source.replace("ServerLevel/clockManager()/call clockManager", """
                return io.papermc.paper.configuration.GlobalConfiguration.get().time.affectsAllWorlds ? this.server.clockManager() : this.clockManager; // Paper - per-world time
        """);
        source.insert("before ServerLevel/tick(BooleanSupplier)/call isPresent", """
                    org.bukkit.event.world.ClockTimeSkipEvent event = null; // Paper - per-world time
        """);
        source.replace("ServerLevel/tick(BooleanSupplier)/call clockManager", """
                        // Paper start - per-world time
                        ServerClockManager.TimerMove timerMove = this.clockManager().resolveTimerMove(defaultClock.get(), ClockTimeMarkers.WAKE_UP_FROM_SLEEP);
                        if (timerMove != null) {
                            event = org.bukkit.craftbukkit.event.CraftEventFactory.createTimeSkipEvent(
                                this,
                                defaultClock.get(),
                                org.bukkit.event.world.ClockTimeSkipEvent.SkipReason.NIGHT_SKIP,
                                timerMove.targetTime() - timerMove.currentTime()
                            );

                            if (event.callEvent()) {
                                this.clockManager().setTotalTicks(defaultClock.get(), timerMove.currentTime() + event.getSkipAmount());
                            }
                        }
                        // Paper end - per-world time
        """);
        source.replace("ServerLevel/tick(BooleanSupplier)/call wakeUpAllPlayers", """
                    if (event == null || !event.isCancelled()) this.wakeUpAllPlayers(); // Paper - per-world time - only wake up players if time skip event is not cancelled
        """);
        if (source.version().equals("26.3")) {
            source.replace("ServerLevel/tick(BooleanSupplier)/access blockTicks", """
                        this.blockTicks.tick(tick, paperConfig().environment.maxBlockTicks, this::tickBlock); // Paper - configurable max block ticks
            """);
            source.replace("ServerLevel/tick(BooleanSupplier)/access fluidTicks", """
                        this.fluidTicks.tick(tick, paperConfig().environment.maxFluidTicks, this::tickFluid); // Paper - configurable max fluid ticks
            """);
        } else {
            source.replace("ServerLevel/tick(BooleanSupplier)/access blockTicks", """
                        this.blockTicks.tick(gameTime, paperConfig().environment.maxBlockTicks, this::tickBlock); // Paper - configurable max block ticks
            """);
            source.replace("ServerLevel/tick(BooleanSupplier)/access fluidTicks", """
                        this.fluidTicks.tick(gameTime, paperConfig().environment.maxFluidTicks, this::tickFluid); // Paper - configurable max fluid ticks
            """);
        }
        source.replace("ServerLevel/tick(BooleanSupplier)/call hasActiveTickets", """
                boolean isActive = !paperConfig().unsupportedSettings.disableWorldTickingWhenEmpty || this.chunkSource.hasActiveTickets(); // CraftBukkit - this prevents entity cleanup, other issues on servers with no players // Paper - restore this
        """);
        source.insert("before ServerLevel/tick(BooleanSupplier)/call forEach", """
                    io.papermc.paper.entity.activation.ActivationRange.activateEntities(this); // Paper - EAR
        """);
        source.replace("ServerLevel/tick(BooleanSupplier)/conditional_or", "                                if (true) { // Paper - rewrite chunk system\n");
        source.insert("after ServerLevel/tick(BooleanSupplier)/call forEach", """
                    if (this.paperConfig().unsupportedSettings.ticking.blockEntities) { // Paper - option to disable ticking
        """);
        if (source.version().equals("26.3")) {
            source.insert("after ServerLevel/tick(BooleanSupplier)/call pop [7/9]", """
                        } // Paper - option to disable ticking
                        this.spigotConfig.currentPrimedTnt = 0; // Spigot
            """);
        } else {
            source.insert("after ServerLevel/tick(BooleanSupplier)/call pop [7/9]", """
                        } // Paper - option to disable ticking
                        this.currentPrimedTnt = 0; // Paper - max TNT per tick
            """);
        }
        source.replace("ServerLevel/tick(BooleanSupplier)/access entityManager", "        // Paper - rewrite chunk system\n");
        source.replace("ServerLevel/shouldTickBlocksAt(long)/call getDistanceManager", """
                // Paper start - rewrite chunk system
                final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder holder = this.moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(chunkPos);
                return holder != null && holder.isTickingReady();
                // Paper end - rewrite chunk system
        """);
        source.replace("ServerLevel/tickTime()/call tick", "            this.scheduledEvents.tick(this.server, time); // Paper - per-level scheduledEvents\n");
        source.insert("before ServerLevel/tickChunk(LevelChunk, int)", """
            // Paper start - optimise random ticking
            private final ca.spottedleaf.moonrise.common.util.SimpleThreadUnsafeRandom simpleRandom = new ca.spottedleaf.moonrise.common.util.SimpleThreadUnsafeRandom(net.minecraft.world.level.levelgen.RandomSupport.generateUniqueSeed());

            private void optimiseRandomTick(final LevelChunk chunk, final int tickSpeed) {
                final LevelChunkSection[] sections = chunk.getSections();
                final int minSection = ca.spottedleaf.moonrise.common.util.WorldUtil.getMinSection((ServerLevel)(Object)this);
                final ca.spottedleaf.moonrise.common.util.SimpleThreadUnsafeRandom simpleRandom = this.simpleRandom;
                final boolean doubleTickFluids = !ca.spottedleaf.moonrise.common.PlatformHooks.get().configFixMC224294();

                final ChunkPos cpos = chunk.getPos();
                final int offsetX = cpos.x() << 4;
                final int offsetZ = cpos.z() << 4;

                for (int sectionIndex = 0, sectionsLen = sections.length; sectionIndex < sectionsLen; sectionIndex++) {
                    final int offsetY = (sectionIndex + minSection) << 4;
                    final LevelChunkSection section = sections[sectionIndex];
                    final net.minecraft.world.level.chunk.PalettedContainer<net.minecraft.world.level.block.state.BlockState> states = section.getStates();
                    if (!section.isRandomlyTickingBlocks()) {
                        continue;
                    }

                    final ca.spottedleaf.moonrise.common.list.ShortList tickList = ((ca.spottedleaf.moonrise.patches.block_counting.BlockCountingChunkSection)section).moonrise$getTickingBlockList();

                    for (int i = 0; i < tickSpeed; ++i) {
                        final int tickingBlocks = tickList.size();
                        final int index = simpleRandom.nextInt() & ((16 * 16 * 16) - 1);

                        if (index >= tickingBlocks) {
                            // most of the time we fall here
                            continue;
                        }

                        final int location = (int)tickList.getRaw(index) & 0xFFFF;
                        final BlockState state = states.get(location);

                        // do not use a mutable pos, as some random tick implementations store the input without calling immutable()!
                        final BlockPos pos = new BlockPos((location & 15) | offsetX, ((location >>> (4 + 4)) & 15) | offsetY, ((location >>> 4) & 15) | offsetZ);

                        state.randomTick((ServerLevel)(Object)this, pos, simpleRandom);
                        if (doubleTickFluids) {
                            final FluidState fluidState = state.getFluidState();
                            if (fluidState.isRandomlyTicking()) {
                                fluidState.randomTick((ServerLevel)(Object)this, pos, simpleRandom);
                            }
                        }
                    }
                }

                return;
            }
            // Paper end - optimise random ticking

        """);
        source.insert("before ServerLevel/tickChunk(LevelChunk, int)/call getPos", """
                final ca.spottedleaf.moonrise.common.util.SimpleThreadUnsafeRandom simpleRandom = this.simpleRandom; // Paper - optimise random ticking
        """);
        source.insert("before ServerLevel/tickChunk(LevelChunk, int)/i [1/2]", """
                if (!this.paperConfig().environment.disableIceAndSnow) { // Paper - Option to disable ice and snow
        """);
        source.replace("ServerLevel/tickChunk(LevelChunk, int)/call nextInt", "            if (simpleRandom.nextInt(48) == 0) { // Paper - optimise random ticking\n");
        source.insert("after ServerLevel/tickChunk(LevelChunk, int)/for_loop [1/3]", "        } // Paper - Option to disable ice and snow\n");
        source.replace("before ServerLevel/tickChunk(LevelChunk, int)/call getSections", "after ServerLevel/tickChunk(LevelChunk, int)/for_loop [2/3]", """
                    this.optimiseRandomTick(chunk, tickSpeed); // Paper - optimise random ticking
        """);
        if (source.version().equals("26.3")) {
            source.replace("ServerLevel/tickThunder(LevelChunk)/call nextInt", """
                    if (!this.paperConfig().environment.disableThunder && raining && this.isThundering() && this.spigotConfig.thunderChance > 0 && this.random.nextInt(this.spigotConfig.thunderChance) == 0) { // Spigot // Paper - Option to disable thunder
            """);
        } else {
            source.replace("ServerLevel/tickThunder(LevelChunk)/call nextInt", """
                    if (!this.paperConfig().environment.disableThunder && raining && this.isThundering() && this.paperConfig().environment.thunderChance > 0 && this.random.nextInt(this.paperConfig().environment.thunderChance) == 0) { // Spigot // Paper - Option to disable thunder
            """);
        }
        source.replace("ServerLevel/tickThunder(LevelChunk)/call nextDouble", """
                            && this.random.nextDouble() < difficulty.getEffectiveDifficulty() * this.paperConfig().entities.spawning.skeletonHorseThunderSpawnChance.or(0.01) // Paper - Configurable spawn chances for skeleton horses
        """);
        source.replace("ServerLevel/tickThunder(LevelChunk)/call addFreshEntity [1/2]", """
                                this.addFreshEntity(horse, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.LIGHTNING); // CraftBukkit
        """);
        source.replace("ServerLevel/tickThunder(LevelChunk)/call addFreshEntity [2/2]", """
                            this.strikeLightning(bolt, org.bukkit.event.weather.LightningStrikeEvent.Cause.WEATHER); // CraftBukkit
        """);
        source.replace("ServerLevel/tickPrecipitation(BlockPos)/access ICE", """
                    org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockFormEvent(this, belowPos, Blocks.ICE.defaultBlockState(), Block.UPDATE_ALL, null); // CraftBukkit
        """);
        source.replace("ServerLevel/tickPrecipitation(BlockPos)/call setBlockAndUpdate [2/3]", """
                                org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockFormEvent(this, topPos, newState, Block.UPDATE_ALL, null); // CraftBukkit
        """);
        source.replace("ServerLevel/tickPrecipitation(BlockPos)/call setBlockAndUpdate [3/3]", """
                            org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockFormEvent(this, topPos, Blocks.SNOW.defaultBlockState(), Block.UPDATE_ALL, null); // CraftBukkit
        """);
        source.insert("before ServerLevel/findLightningTargetAround(BlockPos)/call getHeightmapPos", """
                // Paper start - Add methods to find targets for lightning strikes
                return this.findLightningTargetAround(pos, false);
            }

            @org.jetbrains.annotations.Contract("_, false -> !null")
            public @Nullable BlockPos findLightningTargetAround(final BlockPos pos, boolean returnNullWhenNoTarget) {
                // Paper end - Add methods to find targets for lightning strikes
        """);
        source.replace("ServerLevel/findLightningTargetAround(BlockPos)/call isAlive", """
                List<LivingEntity> entities = this.getEntitiesOfClass(LivingEntity.class, search, input -> input.isAlive() && this.canSeeSky(input.blockPosition()) && !input.isSpectator()); // Paper - Fix lightning being able to hit spectators (MC-262422)
        """);
        source.insert("before ServerLevel/findLightningTargetAround(BlockPos)/call getY", """
                if (returnNullWhenNoTarget) return null; // Paper - Add methods to find targets for lightning strikes
        """);
        source.replace("before ServerLevel/advanceWeatherCycle()/call setThundering", "after ServerLevel/advanceWeatherCycle()/call setRaining", """
                        weatherData.setThundering(thundering, org.bukkit.event.weather.ThunderChangeEvent.Cause.NATURAL); // Paper - Add cause to Weather/ThunderChangeEvents
                        weatherData.setRaining(raining, org.bukkit.event.weather.WeatherChangeEvent.Cause.NATURAL); // Paper - Add cause to Weather/ThunderChangeEvents
        """);
        source.insert("before ServerLevel/advanceWeatherCycle()/not_equal_to [1/3]", "        /* CraftBukkit start\n");
        source.insert("tail ServerLevel/advanceWeatherCycle()", """
                */
                for (ServerPlayer player : this.players) {
                    if (player.level() == this) {
                        player.tickWeather();
                    }
                }

                if (wasRaining != this.isRaining()) {
                    // Only send weather packets to those affected
                    for (ServerPlayer player : this.players) {
                        if (player.level() == this) {
                            player.setPlayerWeather((!wasRaining ? org.bukkit.WeatherType.DOWNFALL : org.bukkit.WeatherType.CLEAR), false);
                        }
                    }
                }
                for (ServerPlayer player : this.players) {
                    if (player.level() == this) {
                        player.updateWeather(this.oRainLevel, this.rainLevel, this.oThunderLevel, this.thunderLevel);
                    }
                }
                // CraftBukkit end
        """);
        source.replace("before ServerLevel/resetWeatherCycle()/call setRainTime", "after ServerLevel/resetWeatherCycle()/call setThundering", """
                // CraftBukkit start
                weatherData.setRaining(false, org.bukkit.event.weather.WeatherChangeEvent.Cause.SLEEP); // Paper - Add cause to Weather/ThunderChangeEvents
                // If we stop due to everyone sleeping we should reset the weather duration to some other random value.
                // Not that everyone ever manages to get the whole server to sleep at the same time....
                if (!weatherData.isRaining()) {
                    weatherData.setRainTime(0);
                }
                // CraftBukkit end
                weatherData.setThundering(false, org.bukkit.event.weather.ThunderChangeEvent.Cause.SLEEP); // Paper - Add cause to Weather/ThunderChangeEvents
                // CraftBukkit start
                // If we stop due to everyone sleeping we should reset the weather duration to some other random value.
                // Not that everyone ever manages to get the whole server to sleep at the same time....
                if (!weatherData.isThundering()) {
                    weatherData.setThunderTime(0);
                }
                // CraftBukkit end
        """);
        source.insert("after ServerLevel/tickFluid(BlockPos, Fluid)/if", """
                // Paper start - rewrite chunk system
                if ((++this.tickedBlocksOrFluids & 7L) != 0L) {
                    ((ca.spottedleaf.moonrise.patches.chunk_system.server.ChunkSystemMinecraftServer)this.server).moonrise$executeMidTickTasks();
                }
                // Paper end - rewrite chunk system

        """);
        source.insert("after ServerLevel/tickBlock(BlockPos, Block)/if", """
                // Paper start - rewrite chunk system
                if ((++this.tickedBlocksOrFluids & 7L) != 0L) {
                    ((ca.spottedleaf.moonrise.patches.chunk_system.server.ChunkSystemMinecraftServer)this.server).moonrise$executeMidTickTasks();
                }
                // Paper end - rewrite chunk system

            }

            // Paper start - log detailed entity tick information
            // TODO replace with varhandle
            static final java.util.concurrent.atomic.AtomicReference<Entity> currentlyTickingEntity = new java.util.concurrent.atomic.AtomicReference<>();

            public static List<Entity> getCurrentlyTickingEntities() {
                Entity ticking = currentlyTickingEntity.get();
                List<Entity> ret = java.util.Arrays.asList(ticking == null ? new Entity[0] : new Entity[] { ticking });

                return ret;
        """);
        source.insert("after ServerLevel/tickBlock(BlockPos, Block)", "    // Paper end - log detailed entity tick information\n");
        source.insert("before ServerLevel/tickNonPassenger(Entity)/call get", """
                // Paper start - log detailed entity tick information
                ca.spottedleaf.moonrise.common.util.TickThread.ensureTickThread("Cannot tick an entity off-main");
                try {
                    if (currentlyTickingEntity.get() == null) {
                        currentlyTickingEntity.lazySet(entity);
                    }
                    // Paper end - log detailed entity tick information
        """);
        source.insert("before ServerLevel/tickNonPassenger(Entity)/call tick", """
                final boolean isActive = io.papermc.paper.entity.activation.ActivationRange.checkIfActive(entity); // Paper - EAR 2
                if (isActive) { // Paper - EAR 2
        """);
        source.insert("before ServerLevel/tickNonPassenger(Entity)/call pop", """
                entity.postTick(); // CraftBukkit
                } else {entity.inactiveTick();} // Paper - EAR 2
        """);
        if (source.version().equals("26.3")) {
            source.replace("ServerLevel/tickNonPassenger(Entity)/call tickPassenger", """
                        this.tickPassenger(entity, passenger, isActive); // Paper - EAR 2
                    }
                    // Paper start - log detailed entity tick information
                    } finally {
                        if (currentlyTickingEntity.get() == entity) {
                            currentlyTickingEntity.lazySet(null);
                        }
            """);
            source.insert("after ServerLevel/tickNonPassenger(Entity)/enhanced_for_loop", "        // Paper end - log detailed entity tick information\n");
        } else {
            source.replace("ServerLevel/tickNonPassenger(Entity)/call tickPassenger", "            this.tickPassenger(entity, passenger, isActive); // Paper - EAR 2\n");
            source.insert("after ServerLevel/tickNonPassenger(Entity)/enhanced_for_loop", """
                    // Paper start - log detailed entity tick information
                    } finally {
                        if (currentlyTickingEntity.get() == entity) {
                            currentlyTickingEntity.lazySet(null);
                        }
                    }
                    // Paper end - log detailed entity tick information
            """);
        }
        source.replace("ServerLevel/tickPassenger(Entity, Entity)/entity", """
            private void tickPassenger(final Entity vehicle, final Entity entity, final boolean isActive) { // Paper - EAR 2
        """);
        source.insert("before ServerLevel/tickPassenger(Entity, Entity)/call rideTick", """
                    // Paper start - EAR 2
                    if (isActive) {
        """);
        source.insert("before ServerLevel/tickPassenger(Entity, Entity)/call pop", """
                    entity.postTick(); // CraftBukkit
                    } else {
                        entity.setDeltaMovement(Vec3.ZERO);
                        entity.inactiveTick();
                        // copied from inside of if (isPassenger()) of passengerTick, but that ifPassenger is unnecessary
                        vehicle.positionRider(entity);
                    }
                    // Paper end - EAR 2
        """);
        source.replace("ServerLevel/tickPassenger(Entity, Entity)/call tickPassenger", """
                        this.tickPassenger(entity, passenger, isActive); // Paper - EAR 2
        """);
        source.insert("after ServerLevel/mayInteract(Entity, BlockPos)", """
            // Paper start - Incremental chunk and player saving
            public void saveIncrementally(final boolean doFull) {
                if (doFull) {
                    org.bukkit.Bukkit.getPluginManager().callEvent(new org.bukkit.event.world.WorldSaveEvent(this.getWorld()));
                    this.saveLevelData(false);
                }
                // chunk autosave is already called by the ChunkSystem during unload processing (ChunkMap#processUnloads)
            }
            // Paper end - Incremental chunk and player saving
        """);
        source.insert("before ServerLevel/save(ProgressListener, boolean, boolean)/call getChunkSource", """
                // Paper start - add close param
                this.save(progressListener, flush, noSave, false);
            }
            public void save(final @Nullable ProgressListener progressListener, final boolean flush, final boolean noSave, final boolean close) {
                // Paper end - add close param
        """);
        source.insert("after ServerLevel/save(ProgressListener, boolean, boolean)/logical_complement", """
                    new org.bukkit.event.world.WorldSaveEvent(this.getWorld()).callEvent(); // CraftBukkit
        """);
        source.replace("before ServerLevel/save(ProgressListener, boolean, boolean)/call save", "after ServerLevel/save(ProgressListener, boolean, boolean)/call autoSave", """
                    if (!close) { chunkSource.save(flush); } // Paper - add close param
                    // Paper - rewrite chunk system
                }
                // Paper start - add close param
                if (close) {
                    try {
                        chunkSource.close(!noSave);
                    } catch (IOException never) {
                        throw new RuntimeException(never);
        """);
        source.insert("tail ServerLevel/save(ProgressListener, boolean, boolean)", "        // Paper end - add close param\n");
        source.insert("before ServerLevel/saveLevelData(boolean)/use sync", """
                savedDataStorage.computeIfAbsent(io.papermc.paper.world.saveddata.PaperWorldPDC.TYPE).setFrom(this.persistentDataContainer); // Paper
        """);
        source.replace("ServerLevel/addFreshEntity(Entity)/call addEntity", """
                // CraftBukkit start
                return this.addFreshEntity(entity, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.DEFAULT);
            }

            @Override
            public boolean addFreshEntity(final Entity entity, final org.bukkit.event.entity.CreatureSpawnEvent.@Nullable SpawnReason reason) {
                return this.addEntity(entity, reason);
                // CraftBukkit end
        """);
        source.replace("ServerLevel/addWithUUID(Entity)/call addEntity", """
                // CraftBukkit start
                return this.addWithUUID(entity, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.DEFAULT);
            }

            public boolean addWithUUID(final Entity entity, final org.bukkit.event.entity.CreatureSpawnEvent.@Nullable SpawnReason reason) {
                return this.addEntity(entity, reason);
                // CraftBukkit end
        """);
        source.insert("before ServerLevel/addDuringTeleport(Entity)/player", """
                // CraftBukkit start
                // SPIGOT-6415: Don't call spawn event for entities which travel trough worlds,
                // since it is only an implementation detail, that a new entity is created when
                // they are traveling between worlds.
                this.addDuringTeleport(entity, null);
            }

            public void addDuringTeleport(final Entity entity, final org.bukkit.event.entity.CreatureSpawnEvent.@Nullable SpawnReason reason) {
                // CraftBukkit end
        """);
        source.replace("ServerLevel/addDuringTeleport(Entity)/call addEntity", "            this.addEntity(entity, reason); // CraftBukkit\n");
        source.replace("ServerLevel/addPlayer(ServerPlayer)/call addNewEntity", """
                this.moonrise$getEntityLookup().addNewEntity(player); // Paper - rewrite chunk system
        """);
        source.replace("ServerLevel/addEntity(Entity)/entity", """
            // CraftBukkit start
            private boolean addEntity(final Entity entity, final org.bukkit.event.entity.CreatureSpawnEvent.@Nullable SpawnReason spawnReason) {
                org.spigotmc.AsyncCatcher.catchOp("entity add"); // Spigot
                entity.generation = false; // Paper - Don't fire sync event during generation; Reset flag if it was added during a ServerLevel generation process
                // Paper start - extra debug info
                if (entity.valid) {
                    MinecraftServer.LOGGER.error("Attempted Double World add on {}", entity, new Throwable());
                    return true;
                }
                // Paper end - extra debug info
                if (entity.spawnReason == null) entity.spawnReason = spawnReason; // Paper - Entity#getEntitySpawnReason
        """);
        source.replace("ServerLevel/addEntity(Entity)/call warn", """
                    // LOGGER.warn("Tried to add entity {} but it was marked as removed already", entity.typeHolder().getRegisteredName()); // CraftBukkit - remove warning
        """);
        source.replace("ServerLevel/addEntity(Entity)/call addNewEntity", """
                    if (entity instanceof net.minecraft.world.entity.item.ItemEntity item && item.getItem().isEmpty()) return false; // Paper - Prevent empty items from being added
                    // Paper start - capture all item additions to the world
                    if (captureDrops != null && entity instanceof net.minecraft.world.entity.item.ItemEntity item) {
                        captureDrops.add(item);
                        return true;
                    }
                    // Paper end - capture all item additions to the world
                    // SPIGOT-6415: Don't call spawn event when reason is null. For example when an entity teleports to a new world.
                    if (spawnReason != null && !org.bukkit.craftbukkit.event.CraftEventFactory.doEntityAddEventCalling(this, entity, spawnReason)) {
                        return false;
                    }
                    // CraftBukkit end

                    return this.moonrise$getEntityLookup().addNewEntity(entity); // Paper - rewrite chunk system
        """);
        source.replace("ServerLevel/tryAddFreshEntityWithPassengers(Entity)/call map", """
                // CraftBukkit start
                return this.tryAddFreshEntityWithPassengers(entity, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.DEFAULT);
            }

            public boolean tryAddFreshEntityWithPassengers(final Entity entity, final org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason reason) {
                // CraftBukkit end
                if (entity.getSelfAndPassengers().map(Entity::getUUID).anyMatch(this.moonrise$getEntityLookup()::hasEntity)) { // Paper - rewrite chunk system
        """);
        source.replace("ServerLevel/tryAddFreshEntityWithPassengers(Entity)/call addFreshEntityWithPassengers", """
                this.addFreshEntityWithPassengers(entity, reason); // CraftBukkit
        """);
        if (source.version().equals("26.3")) {
            source.insert("before ServerLevel/unload(LevelChunk)/call clearAllBlockEntities", """
                    // Spigot start
                    for (net.minecraft.world.level.block.entity.BlockEntity blockEntity : levelChunk.getBlockEntities().values()) {
                        if (blockEntity instanceof net.minecraft.world.Container) {
                            // Paper start - this area looks like it can load chunks, change the behavior
                            // chests for example can apply physics to the world
                            // so instead we just change the active container and call the event
                            for (org.bukkit.entity.HumanEntity human : Lists.newArrayList(((net.minecraft.world.Container) blockEntity).getViewers())) {
                                ((org.bukkit.craftbukkit.entity.CraftHumanEntity) human).getHandle().closeUnloadedInventory(org.bukkit.event.inventory.InventoryCloseEvent.Reason.UNLOADED); // Paper - Inventory close reason
                            }
                            // Paper end - this area looks like it can load chunks, change the behavior
                        }
                    }
                    // Spigot end
            """);
            source.replace("ServerLevel/removePlayerImmediately(ServerPlayer, Entity.RemovalReason)/call remove", """
                    player.remove(reason, null); // CraftBukkit - add Bukkit remove cause
                }

                // CraftBukkit start
                public boolean strikeLightning(Entity entitylightning) {
                    return this.strikeLightning(entitylightning, org.bukkit.event.weather.LightningStrikeEvent.Cause.UNKNOWN);
                }

                public boolean strikeLightning(Entity entitylightning, org.bukkit.event.weather.LightningStrikeEvent.Cause cause) {
                    org.bukkit.event.weather.LightningStrikeEvent lightning = org.bukkit.craftbukkit.event.CraftEventFactory.callLightningStrikeEvent((org.bukkit.entity.LightningStrike) entitylightning.getBukkitEntity(), cause);

                    if (lightning.isCancelled()) {
                        return false;
                    }

                    return this.addFreshEntity(entitylightning);
            """);
            source.insert("after ServerLevel/removePlayerImmediately(ServerPlayer, Entity.RemovalReason)", "    // CraftBukkit end\n");
            source.insert("before ServerLevel/destroyBlockProgress(int, BlockPos, int)/call getPlayers", """
                    // CraftBukkit start
                    Player breakerPlayer = null;
                    Entity entity = this.getEntity(id);
                    if (entity instanceof Player) breakerPlayer = (Player) entity;
                    // CraftBukkit end

                    // Paper start - Add BlockBreakProgressUpdateEvent
                    // If a plugin is using this method to send destroy packets for a client-side only entity id, no block progress occurred on the server.
                    // Hence, do not call the event.
                    if (entity != null) {
                        float progressFloat = Mth.clamp(progress, 0, 10) / 10.0f;
                        org.bukkit.craftbukkit.block.CraftBlock bukkitBlock = org.bukkit.craftbukkit.block.CraftBlock.at(this, blockPos);
                        new io.papermc.paper.event.block.BlockBreakProgressUpdateEvent(bukkitBlock, progressFloat, entity.getBukkitEntity())
                            .callEvent();
                    }
                    // Paper end - Add BlockBreakProgressUpdateEvent
            """);
        } else {
            source.insert("before ServerLevel/unload(LevelChunk)/call clearAllBlockEntities", """
                    // Spigot start
                    for (net.minecraft.world.level.block.entity.BlockEntity blockEntity : levelChunk.getBlockEntities().values()) {
                        if (blockEntity instanceof net.minecraft.world.Container) {
                            // Paper start - this area looks like it can load chunks, change the behavior
                            // chests for example can apply physics to the world
                            // so instead we just change the active container and call the event
                            for (org.bukkit.entity.HumanEntity human : com.google.common.collect.Lists.newArrayList(((net.minecraft.world.Container) blockEntity).getViewers())) {
                                ((org.bukkit.craftbukkit.entity.CraftHumanEntity) human).getHandle().closeUnloadedInventory(org.bukkit.event.inventory.InventoryCloseEvent.Reason.UNLOADED); // Paper - Inventory close reason
                            }
                            // Paper end - this area looks like it can load chunks, change the behavior
                        }
                    }
                    // Spigot end
            """);
            source.replace("ServerLevel/removePlayerImmediately(ServerPlayer, Entity.RemovalReason)/call remove", """
                    player.remove(reason, null); // CraftBukkit - add Bukkit remove cause
            """);
            source.insert("before ServerLevel/destroyBlockProgress(int, BlockPos, int)", """
                // CraftBukkit start
                public boolean strikeLightning(Entity entitylightning) {
                    return this.strikeLightning(entitylightning, org.bukkit.event.weather.LightningStrikeEvent.Cause.UNKNOWN);
                }

                public boolean strikeLightning(Entity entitylightning, org.bukkit.event.weather.LightningStrikeEvent.Cause cause) {
                    org.bukkit.event.weather.LightningStrikeEvent lightning = org.bukkit.craftbukkit.event.CraftEventFactory.callLightningStrikeEvent((org.bukkit.entity.LightningStrike) entitylightning.getBukkitEntity(), cause);

                    if (lightning.isCancelled()) {
                        return false;
                    }

                    return this.addFreshEntity(entitylightning);
                }
                // CraftBukkit end

            """);
            source.insert("before ServerLevel/destroyBlockProgress(int, BlockPos, int)/call getPlayers", """
                    // CraftBukkit start
                    Player breakerPlayer = null;
                    Entity entity = this.getEntity(id);
                    if (entity instanceof Player) breakerPlayer = (Player) entity;
                    // CraftBukkit end

                    // Paper start - Add BlockBreakProgressUpdateEvent
                    // If a plugin is using this method to send destroy packets for a client-side only entity id, no block progress occurred on the server.
                    // Hence, do not call the event.
                    if (entity != null) {
                        float progressFloat = Math.clamp(progress, 0, 10) / 10.0f;
                        org.bukkit.craftbukkit.block.CraftBlock bukkitBlock = org.bukkit.craftbukkit.block.CraftBlock.at(this, blockPos);
                        new io.papermc.paper.event.block.BlockBreakProgressUpdateEvent(bukkitBlock, progressFloat, entity.getBukkitEntity())
                            .callEvent();
                    }
                    // Paper end - Add BlockBreakProgressUpdateEvent
            """);
        }
        source.insert("before ServerLevel/destroyBlockProgress(int, BlockPos, int)/call send", """
                            // CraftBukkit start
                            if (breakerPlayer != null && !player.getBukkitEntity().canSee(breakerPlayer.getBukkitEntity())) {
                                continue;
                            }
                            // CraftBukkit end
        """);
        source.replace("ServerLevel/levelEvent(Entity, int, BlockPos, int)/double_literal", """
                        64.0, // Paper - diff on change (the 64.0 distance is used as defaults for sound ranges in spigot config for ender dragon, end portal and wither)
        """);
        source.insert("before ServerLevel/gameEvent(Holder<GameEvent>, Vec3, GameEvent.Context)/call post", """
                // Paper start - Prevent GameEvents being fired from unloaded chunks
                if (this.getChunkIfLoadedImmediately((Mth.floor(position.x) >> 4), (Mth.floor(position.z) >> 4)) == null) {
                    return;
                }
                // Paper end - Prevent GameEvents being fired from unloaded chunks
        """);
        source.insert("before ServerLevel/sendBlockUpdated(BlockPos, BlockState, BlockState, int)/oldShape", """
                if (this.paperConfig().misc.updatePathfindingOnBlockUpdate) { // Paper - option to disable pathfinding updates
        """);
        source.insert("before ServerLevel/sendBlockUpdated(BlockPos, BlockState, BlockState, int)/navigatingMob", """
                    try { // Paper - catch CME see below why
        """);
        source.insert("after ServerLevel/sendBlockUpdated(BlockPos, BlockState, BlockState, int)/enhanced_for_loop [1/2]", """
                    // Paper start - catch CME see below why
                    } catch (final java.util.ConcurrentModificationException concurrentModificationException) {
                        // This can happen because the pathfinder update below may trigger a chunk load, which in turn may cause more navigators to register
                        // In this case we just run the update again across all the iterators as the chunk will then be loaded
                        // As this is a relative edge case it is much faster than copying navigators (on either read or write)
                        this.sendBlockUpdated(pos, old, current, updateFlags);
                        return;
                    }
                    // Paper end - catch CME see below why
        """);
        source.insert("tail ServerLevel/sendBlockUpdated(BlockPos, BlockState, BlockState, int)", "        } // Paper - option to disable pathfinding updates\n");
        source.insert("before ServerLevel/updateNeighborsAt(BlockPos, Block)/call updateNeighborsAt", """
                // CraftBukkit start
                if (this.populating) {
                    return;
                }
                // CraftBukkit end
                if (captureBlockStates) { return; } // Paper - Cancel all physics during placement
        """);
        source.insert("before ServerLevel/updateNeighborsAt(BlockPos, Block, Orientation)/call updateNeighborsAtExceptFromFacing", """
                if (captureBlockStates) { return; } // Paper - Cancel all physics during placement
        """);
        source.insert("before ServerLevel/explode(Entity, DamageSource, ExplosionDamageCalculator, double, double, double, float, boolean, Level.ExplosionInteraction, ParticleOptions, ParticleOptions, WeightedList<ExplosionParticleInfo>, Holder<SoundEvent>)/blockInteraction", """
                // CraftBukkit start
                this.explode0(source, damageSource, damageCalculator, x, y, z, r, fire, interactionType, smallExplosionParticles, largeExplosionParticles, blockParticles, explosionSound);
            }

            public ServerExplosion explode0(
                final @Nullable Entity source,
                final @Nullable DamageSource damageSource,
                final @Nullable ExplosionDamageCalculator damageCalculator,
                final double x,
                final double y,
                final double z,
                final float r,
                final boolean fire,
                final Level.ExplosionInteraction interactionType,
                final ParticleOptions smallExplosionParticles,
                final ParticleOptions largeExplosionParticles,
                final WeightedList<ExplosionParticleInfo> blockParticles,
                final Holder<SoundEvent> explosionSound
            ) {
                return this.explode0(source, damageSource, damageCalculator, x, y, z, r, fire, interactionType, smallExplosionParticles, largeExplosionParticles, blockParticles, explosionSound, null);
            }
            public ServerExplosion explode0(
                final @Nullable Entity source,
                final @Nullable DamageSource damageSource,
                final @Nullable ExplosionDamageCalculator damageCalculator,
                final double x,
                final double y,
                final double z,
                final float r,
                final boolean fire,
                final Level.ExplosionInteraction interactionType,
                final ParticleOptions smallExplosionParticles,
                final ParticleOptions largeExplosionParticles,
                final WeightedList<ExplosionParticleInfo> blockParticles,
                final Holder<SoundEvent> explosionSound,
                java.util.function.@Nullable Consumer<ServerExplosion> configurator
            ) {
                // CraftBukkit end
        """);
        source.insert("after ServerLevel/explode(Entity, DamageSource, ExplosionDamageCalculator, double, double, double, float, boolean, Level.ExplosionInteraction, ParticleOptions, ParticleOptions, WeightedList<ExplosionParticleInfo>, Holder<SoundEvent>)/use TRIGGER", """
                    case STANDARD -> Explosion.BlockInteraction.DESTROY; // CraftBukkit - handle custom explosion type
        """);
        source.insert("before ServerLevel/explode(Entity, DamageSource, ExplosionDamageCalculator, double, double, double, float, boolean, Level.ExplosionInteraction, ParticleOptions, ParticleOptions, WeightedList<ExplosionParticleInfo>, Holder<SoundEvent>)/call explode", """
                if (configurator != null) configurator.accept(explosion); // Paper - Allow explosions to damage source
        """);
        source.insert("before ServerLevel/explode(Entity, DamageSource, ExplosionDamageCalculator, double, double, double, float, boolean, Level.ExplosionInteraction, ParticleOptions, ParticleOptions, WeightedList<ExplosionParticleInfo>, Holder<SoundEvent>)/call isSmall", """
                // CraftBukkit start
                if (explosion.wasCanceled) {
                    return explosion;
                }
                // CraftBukkit end
        """);
        source.insert("after ServerLevel/explode(Entity, DamageSource, ExplosionDamageCalculator, double, double, double, float, boolean, Level.ExplosionInteraction, ParticleOptions, ParticleOptions, WeightedList<ExplosionParticleInfo>, Holder<SoundEvent>)/enhanced_for_loop", """

                return explosion; // CraftBukkit
        """);
        source.replace("ServerLevel/sendParticles(T, double, double, double, int, double, double, double, double)/call sendParticles", """
                // Paper start - visibility API
                return this.sendParticlesSource(null, particle, x, y, z, count, xDist, yDist, zDist, speed);
            }

            public <T extends ParticleOptions> int sendParticlesSource(
                final @Nullable Entity sender,
                final T particle,
                final double x,
                final double y,
                final double z,
                final int count,
                final double xDist,
                final double yDist,
                final double zDist,
                final double speed
            ) {
                return this.sendParticlesSource(sender, particle, false, false, x, y, z, count, xDist, yDist, zDist, speed, ClientboundLevelParticlesPacket.RandomizationType.DEFAULT);
                // Paper end - visibility API
        """);
        source.replace("ServerLevel/sendParticles(T, double, double, double, int, double, double, double, double, ClientboundLevelParticlesPacket.RandomizationType)/call sendParticles", """
                // Paper start - visibility API
                return this.sendParticlesSource(null, particle, x, y, z, count, xDist, yDist, zDist, speed, randomizationType);
            }

            public <T extends ParticleOptions> int sendParticlesSource(
                final @Nullable Entity sender,
                final T particle,
                final double x,
                final double y,
                final double z,
                final int count,
                final double xDist,
                final double yDist,
                final double zDist,
                final double speed,
                final ClientboundLevelParticlesPacket.RandomizationType randomizationType
            ) {
                return this.sendParticlesSource(sender, particle, false, false, x, y, z, count, xDist, yDist, zDist, speed, randomizationType);
                // Paper end - visibility API
        """);
        source.replace("before ServerLevel/sendParticles(T, double, double, double, int, double, double, double, double, double, double)/call sendParticles", "after ServerLevel/sendParticles(T, double, double, double, int, double, double, double, double, double, double)/use x", """
                // Paper start - visibility API
                return this.sendParticlesSource(null, particle, x, y, z, count, xDist, yDist, zDist, xSpeed, ySpeed, zSpeed);
            }

            public <T extends ParticleOptions> int sendParticlesSource(
                final @Nullable Entity sender,
                final T particle,
                final double x,
                final double y,
                final double z,
                final int count,
                final double xDist,
                final double yDist,
                final double zDist,
                final double xSpeed,
                final double ySpeed,
                final double zSpeed
            ) {
                return this.sendParticlesSource(
                    sender, particle, false, false, x, y, z, count, xDist, yDist, zDist, xSpeed, ySpeed, zSpeed, ClientboundLevelParticlesPacket.RandomizationType.DEFAULT
        """);
        source.insert("after ServerLevel/sendParticles(T, double, double, double, int, double, double, double, double, double, double)/call sendParticles", """
                // Paper end - visibility API
        """);
        source.replace("ServerLevel/sendParticles(T, double, double, double, int, double, double, double, double, double, double, ClientboundLevelParticlesPacket.RandomizationType)/call sendParticles", """
                // Paper start - visibility API
                return this.sendParticlesSource(null, particle, x, y, z, count, xDist, yDist, zDist, xSpeed, ySpeed, zSpeed, randomizationType);
            }

            public <T extends ParticleOptions> int sendParticlesSource(
                final @Nullable Entity sender,
                final T particle,
                final double x,
                final double y,
                final double z,
                final int count,
                final double xDist,
                final double yDist,
                final double zDist,
                final double xSpeed,
                final double ySpeed,
                final double zSpeed,
                final ClientboundLevelParticlesPacket.RandomizationType randomizationType
            ) {
                return this.sendParticlesSource(sender, particle, false, false, x, y, z, count, xDist, yDist, zDist, xSpeed, ySpeed, zSpeed, randomizationType);
                // Paper end - visibility API
        """);
        source.replace("ServerLevel/sendParticles(T, boolean, boolean, double, double, double, int, double, double, double, double)/use this", """
                // Paper start - visibility API
                return this.sendParticlesSource(null, particle, overrideLimiter, alwaysShow, x, y, z, count, xDist, yDist, zDist, speed);
            }

            public <T extends ParticleOptions> int sendParticlesSource(
                final @Nullable Entity sender,
                final T particle,
                final boolean overrideLimiter,
                final boolean alwaysShow,
                final double x,
                final double y,
                final double z,
                final int count,
                final double xDist,
                final double yDist,
                final double zDist,
                final double speed
            ) {
                return this.sendParticlesSource(
                    sender,
                    // Paper end - visibility API
        """);
        source.replace("ServerLevel/sendParticles(T, boolean, boolean, double, double, double, int, double, double, double, double, ClientboundLevelParticlesPacket.RandomizationType)/call sendParticles", """
                // Paper start - visibility API
                return this.sendParticlesSource(null, particle, overrideLimiter, alwaysShow, x, y, z, count, xDist, yDist, zDist, speed, randomizationType);
            }

            public <T extends ParticleOptions> int sendParticlesSource(
                final @Nullable Entity sender,
                final T particle,
                final boolean overrideLimiter,
                final boolean alwaysShow,
                final double x,
                final double y,
                final double z,
                final int count,
                final double xDist,
                final double yDist,
                final double zDist,
                final double speed,
                final ClientboundLevelParticlesPacket.RandomizationType randomizationType
            ) {
                return this.sendParticlesSource(sender, particle, overrideLimiter, alwaysShow, x, y, z, count, xDist, yDist, zDist, speed, speed, speed, randomizationType);
                // Paper end - visibility API
        """);
        source.insert("before ServerLevel/sendParticles(T, boolean, boolean, double, double, double, int, double, double, double, double, double, double, ClientboundLevelParticlesPacket.RandomizationType)/packet", """
                // Paper start - visibility API
                return this.sendParticlesSource(null, particle, overrideLimiter, alwaysShow, x, y, z, count, xDist, yDist, zDist, xSpeed, ySpeed, zSpeed, randomizationType);
            }

            public <T extends ParticleOptions> int sendParticlesSource(
                final @Nullable Entity sender,
                final T particle,
                final boolean overrideLimiter,
                final boolean alwaysShow,
                final double x,
                final double y,
                final double z,
                final int count,
                final double xDist,
                final double yDist,
                final double zDist,
                final double xSpeed,
                final double ySpeed,
                final double zSpeed,
                final ClientboundLevelParticlesPacket.RandomizationType randomizationType
            ) {
                return this.sendParticlesSource(this.players, sender, particle, overrideLimiter, alwaysShow, x, y, z, count, xDist, yDist, zDist, xSpeed, ySpeed, zSpeed, randomizationType);
            }

            public <T extends ParticleOptions> int sendParticlesSource(
                final List<ServerPlayer> receivers,
                final @Nullable Entity sender,
                final T particle,
                final boolean overrideLimiter,
                final boolean alwaysShow,
                final double x,
                final double y,
                final double z,
                final int count,
                final double xDist,
                final double yDist,
                final double zDist,
                final double speed,
                final ClientboundLevelParticlesPacket.RandomizationType randomizationType
            ) {
                return this.sendParticlesSource(receivers, sender, particle, overrideLimiter, alwaysShow, x, y, z, count, xDist, yDist, zDist, speed, speed, speed, randomizationType);
            }

            public <T extends ParticleOptions> int sendParticlesSource(
                final List<ServerPlayer> receivers,
                final @Nullable Entity sender,
                final T particle,
                final boolean overrideLimiter,
                final boolean alwaysShow,
                final double x,
                final double y,
                final double z,
                final int count,
                final double xDist,
                final double yDist,
                final double zDist,
                final double xSpeed,
                final double ySpeed,
                final double zSpeed,
                final ClientboundLevelParticlesPacket.RandomizationType randomizationType
            ) {
                // Paper end - visibility API
        """);
        source.replace("before ServerLevel/sendParticles(T, boolean, boolean, double, double, double, int, double, double, double, double, double, double, ClientboundLevelParticlesPacket.RandomizationType)/call size", "after ServerLevel/sendParticles(T, boolean, boolean, double, double, double, int, double, double, double, double, double, double, ClientboundLevelParticlesPacket.RandomizationType)/call get", """
                for (int i = 0; i < receivers.size(); i++) { // Paper - particle API
                    ServerPlayer player = receivers.get(i); // Paper - particle API
                    if (sender != null && !player.getBukkitEntity().canSee(sender.getBukkitEntity())) continue; // CraftBukkit
        """);
        source.replace("ServerLevel/getMapData(MapId)/call get", "        return this.getServer().mapDataCache.get(id); // Paper - Unload unused map data\n");
        source.replace("ServerLevel/setMapData(MapId, MapItemSavedData)/call set", """
                this.getServer().mapDataCache.set(id, data); // Paper - Unload unused map data
        """);
        if (source.version().equals("26.3")) {
            source.replace("ServerLevel/setRespawnData(LevelData.RespawnData)/call getServer", """
                    // Paper start
                    if (!this.serverLevelData.getRespawnData().positionEquals(respawnData)) {
                        org.bukkit.Location previousLocation = this.getWorld().getSpawnLocation();
                        this.serverLevelData.setSpawn(respawnData);
                        this.server.getPlayerList().broadcastAll(new net.minecraft.network.protocol.game.ClientboundSetDefaultSpawnPositionPacket(respawnData), this.dimension());
                        this.server.updateEffectiveRespawnData();
                        new org.bukkit.event.world.SpawnChangeEvent(this.getWorld(), previousLocation).callEvent();
                    }
                    final net.minecraft.world.level.storage.PrimaryLevelData overworldData = (net.minecraft.world.level.storage.PrimaryLevelData) this.server.getWorldData();
                    if (overworldData.respawnDimension != this.dimension()) {
                        overworldData.respawnDimension = this.dimension();
                        this.server.updateEffectiveRespawnData();
                    }
                    // Paper end
            """);
        } else {
            source.replace("ServerLevel/setRespawnData(LevelData.RespawnData)/call getServer", """
                    // Paper start
                    if (!this.serverLevelData.getRespawnData().positionEquals(respawnData)) {
                        org.bukkit.Location previousLocation = this.getWorld().getSpawnLocation();
                        this.serverLevelData.setSpawn(respawnData);
                        this.server.getPlayerList().broadcastAll(new net.minecraft.network.protocol.game.ClientboundSetDefaultSpawnPositionPacket(respawnData), this.dimension());
                        this.server.updateEffectiveRespawnData();
                        this.server.invalidateConsoleCommandData(); // Paper - Console command view
                        new org.bukkit.event.world.SpawnChangeEvent(this.getWorld(), previousLocation).callEvent();
                    }
                    final net.minecraft.world.level.storage.PrimaryLevelData overworldData = (net.minecraft.world.level.storage.PrimaryLevelData) this.server.getWorldData();
                    if (overworldData.respawnDimension != this.dimension()) {
                        overworldData.respawnDimension = this.dimension();
                        this.server.updateEffectiveRespawnData();
                        this.server.invalidateConsoleCommandData(); // Paper - Console command view
                    }
                    // Paper end
            """);
        }
        source.insert("before ServerLevel/updatePOIOnBlockStateChange(BlockPos, BlockState, BlockState)/call add", """
                        // Paper start - Remove stale POIs
                        if (oldType.isEmpty() && this.getPoiManager().exists(immutable, _ -> true)) {
                            this.getPoiManager().remove(immutable);
                        }
                        // Paper end - Remove stale POIs
        """);
        source.replace("ServerLevel/saveDebugReport(Path)/call gatherStats", """
                    output.write(String.format(Locale.ROOT, "entities: %s\\n", this.moonrise$getEntityLookup().getDebugInfo())); // Paper - rewrite chunk system
        """);
        source.replace("ServerLevel/saveDebugReport(Path)/call dumpChunks", "            //chunkMap.dumpChunks(output); // Paper - rewrite chunk system\n");
        source.replace("ServerLevel/saveDebugReport(Path)/call dumpSections", """
                    //this.entityManager.dumpSections(output); // Paper - rewrite chunk system
        """);
        source.replace("ServerLevel/isFlat()/call isFlatWorld", """
                return this.worldGenSettings.dimensions().get(this.getTypeKey()).map(levelStem -> levelStem.generator() instanceof net.minecraft.world.level.levelgen.FlatLevelSource).orElse(false); // Paper
        """);
        source.replace("ServerLevel/getSeed()/call seed", "        return this.worldGenSettings.options().seed(); // CraftBukkit\n");
        source.replace("ServerLevel/getWeatherData()/call getWeatherData", "        return this.weatherData; // Paper - per-level WeatherData\n");
        source.replace("before ServerLevel/getWatchdogStats()/call gatherStats", "after ServerLevel/getWatchdogStats()/call getAll", """
                    this.moonrise$getEntityLookup().getDebugInfo(), // Paper - rewrite chunk system
                    getTypeCount(this.moonrise$getEntityLookup().getAll(), e -> e.typeHolder().getRegisteredName()), // Paper - rewrite chunk system
        """);
        source.replace("ServerLevel/getEntities()/call getEntityGetter", """
                org.spigotmc.AsyncCatcher.catchOp("Chunk getEntities call"); // Spigot
                return this.moonrise$getEntityLookup(); // Paper - rewrite chunk system
        """);
        source.replace("ServerLevel/addLegacyChunkEntities(Stream<Entity>)/call addLegacyChunkEntities", """
                // Paper start - add chunkpos param
                this.addLegacyChunkEntities(loaded, null);
            }
            public void addLegacyChunkEntities(final Stream<Entity> loaded, ChunkPos chunkPos) {
                // Paper end - add chunkpos param
                this.moonrise$getEntityLookup().addLegacyChunkEntities(loaded.toList(), chunkPos); // Paper - rewrite chunk system
        """);
        source.replace("ServerLevel/addWorldGenChunkEntities(Stream<Entity>)/call addWorldGenChunkEntities", """
                // Paper start - add chunkpos param
                this.addWorldGenChunkEntities(loaded, null);
            }
            public void addWorldGenChunkEntities(final Stream<Entity> loaded, ChunkPos chunkPos) {
                // Paper end - add chunkpos param
                this.moonrise$getEntityLookup().addWorldGenChunkEntities(loaded.toList(), chunkPos); // Paper - rewrite chunk system
        """);
        source.replace("before ServerLevel/waitForEntities(ChunkPos, int)/call managedBlock", "after ServerLevel/waitForEntities(ChunkPos, int)/call processPendingLoads", """
                this.chunkSource.mainThreadProcessor.managedBlock(() -> { // Paper - rewrite chunk system
                    //this.entityManager.processPendingLoads(); // Paper - rewrite chunk system
        """);
        source.replace("ServerLevel/close()/use this", "        //this.entityManager.close(); // Paper - rewrite chunk system\n");
        source.replace("ServerLevel/gatherChunkSourceStats()/call gatherStats", """
                return "Chunks[S] W: " + this.chunkSource.gatherStats() + " E: " + this.moonrise$getEntityLookup().getDebugInfo(); // Paper - rewrite chunk system
        """);
        if (source.version().equals("26.4.1")) {
            source.replace("ServerLevel/getEntityManager()/use this", "        throw new UnsupportedOperationException(); // Paper - rewrite chunk system\n");
        }
        source.replace("ServerLevel/areEntitiesLoaded(long)/call areEntitiesLoaded", """
                return this.moonrise$getAnyChunkIfLoaded(ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkX(chunkKey), ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkZ(chunkKey)) != null; // Paper - rewrite chunk system
        """);
        source.replace("ServerLevel/isPositionTickingWithEntitiesLoaded(long)/call areEntitiesLoaded", """
                // Paper start - rewrite chunk system
                final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder chunkHolder = this.moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(key);
                // isTicking implies the chunk is loaded, and the chunk is loaded now implies the entities are loaded
                return chunkHolder != null && chunkHolder.isTickingReady();
                // Paper end - rewrite chunk system
        """);
        source.replace("ServerLevel/isPositionEntityTicking(BlockPos)/call pack", """
                // Paper start - rewrite chunk system
                final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder chunkHolder = this.moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkKey(pos));
                return chunkHolder != null && chunkHolder.isEntityTickingReady();
                // Paper end - rewrite chunk system
        """);
        source.replace("ServerLevel/areEntitiesActuallyLoadedAndTicking(ChunkPos)/call pack", """
                // Paper start - rewrite chunk system
                final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder chunkHolder = this.moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkKey(pos));
                return chunkHolder != null && chunkHolder.isEntityTickingReady();
                // Paper end - rewrite chunk system
        """);
        source.replace("ServerLevel/canSpawnEntitiesInChunk(ChunkPos)/call isWithinBounds", """
                // Paper start - rewrite chunk system
                final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder chunkHolder = this.moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkKey(pos));
                return chunkHolder != null && chunkHolder.isEntityTickingReady() && this.getWorldBorder().isWithinBounds(pos);
                // Paper end - rewrite chunk system
        """);
        if (source.version().equals("26.3")) {
            source.replace("ServerLevel/getGameRules()/call getGameRules", "        return this.gameRules; // Paper - per-level GameRules\n");
            source.insert("before ServerLevel/fillReportDetails(CrashReport)", """
                // Paper start - respect global sound events gamerule
                public List<net.minecraft.server.level.ServerPlayer> getPlayersForGlobalSoundGamerule() {
                    return this.getGameRules().get(GameRules.GLOBAL_SOUND_EVENTS) ? this.getServer().getPlayerList().getPlayers() : this.players();
                }

                public double getGlobalSoundRangeSquared(java.util.function.Function<org.spigotmc.SpigotWorldConfig, Integer> rangeFunction) {
                    final double range = rangeFunction.apply(this.spigotConfig);
                    return range <= 0 ? 64.0 * 64.0 : range * range; // 64 is taken from default in ServerLevel#levelEvent
                }
                // Paper end - respect global sound events gamerule
                // Paper start - notify observers even if grow failed
                @Deprecated
                public void checkCapturedTreeStateForObserverNotify(final BlockPos pos, final org.bukkit.craftbukkit.block.CraftBlockState craftBlockState) {
                    // notify observers if the block state is the same and the Y level equals the original y level (for mega trees)
                    // blocks at the same Y level with the same state can be assumed to be saplings which trigger observers regardless of if the
                    // tree grew or not
                    if (craftBlockState.getPosition().getY() == pos.getY() && this.getBlockState(craftBlockState.getPosition()) == craftBlockState.getHandle()) {
                        this.notifyAndUpdatePhysics(craftBlockState.getPosition(), null, craftBlockState.getHandle(), craftBlockState.getHandle(), craftBlockState.getHandle(), craftBlockState.getFlags(), 512);
                    }
                }
                // Paper end - notify observers even if grow failed

            """);
        } else {
            source.replace("ServerLevel/getGameRules()/call getGameRules", """
                    return this.gameRules; // Paper - per-level GameRules
                }

                // Paper start - respect global sound events gamerule
                public List<net.minecraft.server.level.ServerPlayer> getPlayersForGlobalSoundGamerule() {
                    return this.getGameRules().get(GameRules.GLOBAL_SOUND_EVENTS) ? this.getServer().getPlayerList().getPlayers() : this.players();
                }

                public double getGlobalSoundRangeSquared(java.util.function.Function<io.papermc.paper.configuration.WorldConfiguration, Integer> rangeFunction) {
                    final double range = rangeFunction.apply(this.paperConfig());
                    return range <= 0 ? 64.0 * 64.0 : range * range; // 64 is taken from default in ServerLevel#levelEvent
                }
                // Paper end - respect global sound events gamerule
                // Paper start - notify observers even if grow failed
                @Deprecated
                public void checkCapturedTreeStateForObserverNotify(final BlockPos pos, final org.bukkit.craftbukkit.block.CraftBlockState craftBlockState) {
                    // notify observers if the block state is the same and the Y level equals the original y level (for mega trees)
                    // blocks at the same Y level with the same state can be assumed to be saplings which trigger observers regardless of if the
                    // tree grew or not
                    if (craftBlockState.getPosition().getY() == pos.getY() && this.getBlockState(craftBlockState.getPosition()) == craftBlockState.getHandle()) {
                        this.notifyAndUpdatePhysics(craftBlockState.getPosition(), null, craftBlockState.getHandle(), craftBlockState.getHandle(), craftBlockState.getHandle(), craftBlockState.getFlags(), 512);
                    }
            """);
            source.insert("after ServerLevel/getGameRules()", "    // Paper end - notify observers even if grow failed\n");
        }
        source.replace("ServerLevel/fillReportDetails(CrashReport)/call count", """
                category.setDetail("Loaded entity count", () -> String.valueOf(this.moonrise$getEntityLookup().getEntityCount())); // Paper - rewrite chunk system
        """);
        source.insert("before ServerLevel/isAllowedToEnterPortal(Level)", """
            // Paper start - optimize redstone (Alternate Current)
            @Override
            public alternate.current.wire.WireHandler getWireHandler() {
                return wireHandler;
            }
            // Paper end - optimize redstone (Alternate Current)

        """);
        source.insert("after ServerLevel/EntityCallbacks/onCreated(Entity)/if", """
                    entity.setOldPosAndRot(); // Paper - update old pos / rot for new entities as it will default to Vec3.ZERO
        """);
        source.insert("before ServerLevel/EntityCallbacks/onTickingStart(Entity)/call add", """
                    if (entity instanceof net.minecraft.world.entity.Marker && !paperConfig().entities.markers.tick) return; // Paper - Configurable marker ticking
        """);
        source.insert("after ServerLevel/EntityCallbacks/onTickingEnd(Entity)/call remove", """
                    // Paper start - Reset pearls when they stop being ticked
                    if (ServerLevel.this.paperConfig().fixes.disableUnloadedChunkEnderpearlExploit && ServerLevel.this.paperConfig().misc.legacyEnderPearlBehavior && entity instanceof net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl pearl) {
                        pearl.setOwner(null);
                    }
                    // Paper end - Reset pearls when they stop being ticked
        """);
        source.replace("ServerLevel/EntityCallbacks/onTrackingStart(Entity)/call addEntity", """
                    org.spigotmc.AsyncCatcher.catchOp("entity register"); // Spigot
                    // ServerLevel.this.getChunkSource().addEntity(entity); // Paper - ignore and warn about illegal addEntity calls instead of crashing server; moved down below valid=true
        """);
        source.replace("ServerLevel/EntityCallbacks/onTrackingStart(Entity)/access isUpdatingNavigations", """
                        if (false && ServerLevel.this.isUpdatingNavigations) { // Paper - Remove unnecessary onTrackingStart during navigation warning
        """);
        source.insert("after ServerLevel/EntityCallbacks/onTrackingStart(Entity)/call updateDynamicGameEventListener", """
                    entity.inWorld = true; // CraftBukkit - Mark entity as in world
                    entity.valid = true; // CraftBukkit
                    ServerLevel.this.getChunkSource().addEntity(entity); // Paper - ignore and warn about illegal addEntity calls instead of crashing server
                    // Paper start - Entity origin API
                    if (entity.origin == null) {
                        entity.origin = entity.position();
                    }
                    // Default to current world if unknown, gross assumption but entities rarely change world
                    if (entity.originWorld == null) {
                        entity.originWorld = ServerLevel.this.getWorld().getUID();
                    }
                    // Paper end - Entity origin API
                    new com.destroystokyo.paper.event.entity.EntityAddToWorldEvent(entity.getBukkitEntity(), ServerLevel.this.getWorld()).callEvent(); // Paper - fire while valid
        """);
        if (source.version().equals("26.3")) {
            source.insert("before ServerLevel/EntityCallbacks/onTrackingEnd(Entity)/call removeEntity", """
                        org.spigotmc.AsyncCatcher.catchOp("entity unregister"); // Spigot
                        // Paper start - Rework map holder tracking - remove the player from the maps they are subscribed to
                        if (entity instanceof Player player) {
                            for (final MapItemSavedData map : new java.util.ArrayList<>(player.subscribedMaps)) {
                                map.removeHolder(player);
                            }
                        }
                        // Paper end - Rework map holder tracking
                        // Spigot start
                        if (entity.getBukkitEntity() instanceof org.bukkit.inventory.InventoryHolder && (!(entity instanceof ServerPlayer) || entity.getRemovalReason() != Entity.RemovalReason.KILLED)) { // SPIGOT-6876: closeInventory clears death message
                            // Paper start - Fix merchant inventory not closing on entity removal
                            if (entity.getBukkitEntity() instanceof org.bukkit.inventory.Merchant merchant && merchant.getTrader() != null) {
                                merchant.getTrader().closeInventory(org.bukkit.event.inventory.InventoryCloseEvent.Reason.UNLOADED);
                            }
                            // Paper end - Fix merchant inventory not closing on entity removal
                            for (org.bukkit.entity.HumanEntity h : Lists.newArrayList(((org.bukkit.inventory.InventoryHolder) entity.getBukkitEntity()).getInventory().getViewers())) {
                                h.closeInventory(org.bukkit.event.inventory.InventoryCloseEvent.Reason.UNLOADED); // Paper - Inventory close reason
                            }
                        }
                        // Spigot end
            """);
        } else {
            source.insert("before ServerLevel/EntityCallbacks/onTrackingEnd(Entity)/call removeEntity", """
                        org.spigotmc.AsyncCatcher.catchOp("entity unregister"); // Spigot
                        // Paper start - Rework map holder tracking - remove the player from the maps they are subscribed to
                        if (entity instanceof Player player) {
                            for (final MapItemSavedData map : new java.util.ArrayList<>(player.subscribedMaps)) {
                                map.removeHolder(player);
                            }
                        }
                        // Paper end - Rework map holder tracking
                        // Spigot start
                        if (entity.getBukkitEntity() instanceof org.bukkit.inventory.InventoryHolder && (!(entity instanceof ServerPlayer) || entity.getRemovalReason() != Entity.RemovalReason.KILLED)) { // SPIGOT-6876: closeInventory clears death message
                            // Paper start - Fix merchant inventory not closing on entity removal
                            if (entity.getBukkitEntity() instanceof org.bukkit.inventory.Merchant merchant && merchant.getTrader() != null) {
                                merchant.getTrader().closeInventory(org.bukkit.event.inventory.InventoryCloseEvent.Reason.UNLOADED);
                            }
                            // Paper end - Fix merchant inventory not closing on entity removal
                            for (org.bukkit.entity.HumanEntity h : com.google.common.collect.Lists.newArrayList(((org.bukkit.inventory.InventoryHolder) entity.getBukkitEntity()).getInventory().getViewers())) {
                                h.closeInventory(org.bukkit.event.inventory.InventoryCloseEvent.Reason.UNLOADED); // Paper - Inventory close reason
                            }
                        }
                        // Spigot end
            """);
        }
        source.replace("ServerLevel/EntityCallbacks/onTrackingEnd(Entity)/access isUpdatingNavigations", """
                        if (false && ServerLevel.this.isUpdatingNavigations) { // Paper - Remove unnecessary onTrackingStart during navigation warning
        """);
        source.insert("after ServerLevel/EntityCallbacks/onTrackingEnd(Entity)/call dropEntity", """
                    // CraftBukkit start
                    entity.valid = false;
                    if (!(entity instanceof ServerPlayer) && entity.getRemovalReason() != net.minecraft.world.entity.Entity.RemovalReason.CHANGED_DIMENSION) {
                        for (ServerPlayer player : ServerLevel.this.server.getPlayerList().getPlayers()) { // Paper - call onEntityRemove for all online players
                            player.getBukkitEntity().onEntityRemove(entity);
                        }
                    }
                    // CraftBukkit end
                    new com.destroystokyo.paper.event.entity.EntityRemoveFromWorldEvent(entity.getBukkitEntity(), ServerLevel.this.getWorld()).callEvent(); // Paper - fire while valid
        """);
        source.insert("after ServerLevel/EntityCallbacks", """

            // Paper start - check global player list where appropriate
            @Override
            @Nullable
            public Player getGlobalPlayerByUUID(java.util.UUID uuid) {
                return this.server.getPlayerList().getPlayer(uuid);
            }
            // Paper end - check global player list where appropriate

            // Paper start - lag compensation
            private long lagCompensationTick = currentLagCompensationTick();

            public long getLagCompensationTick() {
                return this.lagCompensationTick;
            }

            public void updateLagCompensationTick() {
                this.lagCompensationTick = currentLagCompensationTick();
            }

            private static long currentLagCompensationTick() {
                return (System.nanoTime() - MinecraftServer.SERVER_INIT) / (java.util.concurrent.TimeUnit.MILLISECONDS.toNanos(50L));
            }
            // Paper end - lag compensation
        """);
    }
}
