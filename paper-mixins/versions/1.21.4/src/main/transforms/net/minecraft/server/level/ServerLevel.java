package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerLevel implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ServerLevel", "after ServerLevel/use Level", """
        public class ServerLevel extends Level implements ServerEntityGetter, WorldGenLevel, ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel, ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemLevelReader, ca.spottedleaf.moonrise.patches.chunk_tick_iteration.ChunkTickServerLevel { // Paper - rewrite chunk system // Paper - chunk tick iteration
        """);
        source.replace("ServerLevel/serverLevelData", """
            public final net.minecraft.world.level.storage.PrimaryLevelData serverLevelData; // CraftBukkit - type
        """);
        source.replace("ServerLevel/use Entity", """
            // Paper - rewrite chunk system
        """);
        source.insert("before ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, ServerLevelData, ResourceKey<Level>, LevelStem, ChunkProgressListener, boolean, long, List<CustomSpawner>, boolean, RandomSequences)", """
            // CraftBukkit start
            public final LevelStorageSource.LevelStorageAccess levelStorageAccess;
            public final UUID uuid;
            public boolean hasPhysicsEvent = true; // Paper - BlockPhysicsEvent
            public boolean hasEntityMoveEvent; // Paper - Add EntityMoveEvent
            private final alternate.current.wire.WireHandler wireHandler = new alternate.current.wire.WireHandler(this); // Paper - optimize redstone (Alternate Current)

            public LevelChunk getChunkIfLoaded(int x, int z) {
                return this.chunkSource.getChunkAtIfLoadedImmediately(x, z); // Paper - Use getChunkIfLoadedImmediately
            }

            @Override
            public ResourceKey<LevelStem> getTypeKey() {
                return this.levelStorageAccess.dimensionType;
            }

            // Paper start
            public final boolean areChunksLoadedForMove(AABB axisalignedbb) {
                // copied code from collision methods, so that we can guarantee that they wont load chunks (we don't override
                // ICollisionAccess methods for VoxelShapes)
                // be more strict too, add a block (dumb plugins in move events?)
                int minBlockX = Mth.floor(axisalignedbb.minX - 1.0E-7D) - 3;
                int maxBlockX = Mth.floor(axisalignedbb.maxX + 1.0E-7D) + 3;

                int minBlockZ = Mth.floor(axisalignedbb.minZ - 1.0E-7D) - 3;
                int maxBlockZ = Mth.floor(axisalignedbb.maxZ + 1.0E-7D) + 3;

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

            public final void loadChunksForMoveAsync(AABB axisalignedbb, ca.spottedleaf.concurrentutil.util.Priority priority,
                                                     java.util.function.Consumer<List<net.minecraft.world.level.chunk.ChunkAccess>> onLoad) {
                // Paper - rewrite chunk system
                int minBlockX = Mth.floor(axisalignedbb.minX - 1.0E-7D) - 3;
                int minBlockZ = Mth.floor(axisalignedbb.minZ - 1.0E-7D) - 3;

                int maxBlockX = Mth.floor(axisalignedbb.maxX + 1.0E-7D) + 3;
                int maxBlockZ = Mth.floor(axisalignedbb.maxZ + 1.0E-7D) + 3;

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
            public Player getPlayerByUUID(UUID uuid) {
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
            private static final ServerChunkCache.ChunkAndHolder[] EMPTY_CHUNK_AND_HOLDERS = new ServerChunkCache.ChunkAndHolder[0];
            private final ca.spottedleaf.moonrise.common.list.ReferenceList<net.minecraft.server.level.ServerChunkCache.ChunkAndHolder> loadedChunks = new ca.spottedleaf.moonrise.common.list.ReferenceList<>(EMPTY_CHUNK_AND_HOLDERS);
            private final ca.spottedleaf.moonrise.common.list.ReferenceList<net.minecraft.server.level.ServerChunkCache.ChunkAndHolder> tickingChunks = new ca.spottedleaf.moonrise.common.list.ReferenceList<>(EMPTY_CHUNK_AND_HOLDERS);
            private final ca.spottedleaf.moonrise.common.list.ReferenceList<net.minecraft.server.level.ServerChunkCache.ChunkAndHolder> entityTickingChunks = new ca.spottedleaf.moonrise.common.list.ReferenceList<>(EMPTY_CHUNK_AND_HOLDERS);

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
                    if (loadedChunks.incrementAndGet() == requiredChunks) {
                        try {
                            onLoad.accept(java.util.Collections.unmodifiableList(ret));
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
                            this, cx, cz, net.minecraft.world.level.chunk.status.ChunkStatus.FULL, true, priority, consumer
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
            public final ca.spottedleaf.moonrise.common.list.ReferenceList<net.minecraft.server.level.ServerChunkCache.ChunkAndHolder> moonrise$getLoadedChunks() {
                return this.loadedChunks;
            }

            @Override
            public final ca.spottedleaf.moonrise.common.list.ReferenceList<net.minecraft.server.level.ServerChunkCache.ChunkAndHolder> moonrise$getTickingChunks() {
                return this.tickingChunks;
            }

            @Override
            public final ca.spottedleaf.moonrise.common.list.ReferenceList<net.minecraft.server.level.ServerChunkCache.ChunkAndHolder> moonrise$getEntityTickingChunks() {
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
            // Paper end - rewrite chunk system
            // Paper start - chunk tick iteration
            private static final ServerChunkCache.ChunkAndHolder[] EMPTY_PLAYER_CHUNK_HOLDERS = new ServerChunkCache.ChunkAndHolder[0];
            private final ca.spottedleaf.moonrise.common.list.ReferenceList<net.minecraft.server.level.ServerChunkCache.ChunkAndHolder> playerTickingChunks = new ca.spottedleaf.moonrise.common.list.ReferenceList<>(EMPTY_PLAYER_CHUNK_HOLDERS);
            private final it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap playerTickingRequests = new it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap();

            @Override
            public final ca.spottedleaf.moonrise.common.list.ReferenceList<net.minecraft.server.level.ServerChunkCache.ChunkAndHolder> moonrise$getPlayerTickingChunks() {
                return this.playerTickingChunks;
            }

            @Override
            public final void moonrise$markChunkForPlayerTicking(final LevelChunk chunk) {
                final ChunkPos pos = chunk.getPos();
                if (!this.playerTickingRequests.containsKey(ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkKey(pos))) {
                    return;
                }

                this.playerTickingChunks.add(((ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkSystemLevelChunk)chunk).moonrise$getChunkAndHolder());
            }

            @Override
            public final void moonrise$removeChunkForPlayerTicking(final LevelChunk chunk) {
                this.playerTickingChunks.remove(((ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkSystemLevelChunk)chunk).moonrise$getChunkAndHolder());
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

                if (chunkHolder == null || !chunkHolder.isTickingReady()) {
                    return;
                }

                this.playerTickingChunks.add(
                    ((ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkSystemLevelChunk)(LevelChunk)chunkHolder.getCurrentChunk()).moonrise$getChunkAndHolder()
                );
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

                final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder chunkHolder = ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)(ServerLevel)(Object)this).moonrise$getChunkTaskScheduler()
                    .chunkHolderManager.getChunkHolder(chunkKey);

                if (chunkHolder == null || !chunkHolder.isTickingReady()) {
                    return;
                }

                this.playerTickingChunks.remove(
                    ((ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkSystemLevelChunk)(LevelChunk)chunkHolder.getCurrentChunk()).moonrise$getChunkAndHolder()
                );
            }
            // Paper end - chunk tick iteration

        """);
        source.replace("ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, ServerLevelData, ResourceKey<Level>, LevelStem, ChunkProgressListener, boolean, long, List<CustomSpawner>, boolean, RandomSequences)/serverLevelData", """
                net.minecraft.world.level.storage.PrimaryLevelData serverLevelData, // CraftBukkit
        """);
        source.replace("ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, ServerLevelData, ResourceKey<Level>, LevelStem, ChunkProgressListener, boolean, long, List<CustomSpawner>, boolean, RandomSequences)/annotation", """
                @Nullable RandomSequences randomSequences,
                org.bukkit.World.Environment env, // CraftBukkit
                org.bukkit.generator.ChunkGenerator gen, // CraftBukkit
                org.bukkit.generator.BiomeProvider biomeProvider // CraftBukkit
        """);
        source.replace("ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, ServerLevelData, ResourceKey<Level>, LevelStem, ChunkProgressListener, boolean, long, List<CustomSpawner>, boolean, RandomSequences)/call type", """
                // CraftBukkit start
                super(serverLevelData, dimension, server.registryAccess(), levelStem.type(), false, isDebug, biomeZoomSeed, server.getMaxChainedNeighborUpdates(), gen, biomeProvider, env, spigotConfig -> server.paperConfigurations.createWorldConfig(io.papermc.paper.configuration.PaperConfigurations.createWorldContextMap(levelStorageAccess.levelDirectory.path(), serverLevelData.getLevelName(), dimension.location(), spigotConfig, server.registryAccess(), serverLevelData.getGameRules())), dispatcher); // Paper - create paper world configs; Async-Anti-Xray: Pass executor
                this.pvpMode = server.isPvpAllowed();
                this.levelStorageAccess = levelStorageAccess;
                this.uuid = org.bukkit.craftbukkit.util.WorldUUID.getUUID(levelStorageAccess.levelDirectory.path().toFile());
                // CraftBukkit end
        """);
        source.insert("before ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, ServerLevelData, ResourceKey<Level>, LevelStem, ChunkProgressListener, boolean, long, List<CustomSpawner>, boolean, RandomSequences)/flag", """
                // CraftBukkit start
                this.serverLevelData.setWorld(this);

                if (biomeProvider != null) {
                    net.minecraft.world.level.biome.BiomeSource worldChunkManager = new org.bukkit.craftbukkit.generator.CustomWorldChunkManager(this.getWorld(), biomeProvider, this.server.registryAccess().lookupOrThrow(Registries.BIOME), chunkGenerator.getBiomeSource()); // Paper - add vanillaBiomeProvider
                    if (chunkGenerator instanceof net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator cga) {
                        chunkGenerator = new net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator(worldChunkManager, cga.settings);
                    } else if (chunkGenerator instanceof net.minecraft.world.level.levelgen.FlatLevelSource cpf) {
                        chunkGenerator = new net.minecraft.world.level.levelgen.FlatLevelSource(cpf.settings(), worldChunkManager);
                    }
                }

                if (gen != null) {
                    chunkGenerator = new org.bukkit.craftbukkit.generator.CustomChunkGenerator(this, chunkGenerator, gen);
                }
                // CraftBukkit end
        """);
        source.replace("before ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, ServerLevelData, ResourceKey<Level>, LevelStem, ChunkProgressListener, boolean, long, List<CustomSpawner>, boolean, RandomSequences)/new EntityStorage", "after ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, ServerLevelData, ResourceKey<Level>, LevelStem, ChunkProgressListener, boolean, long, List<CustomSpawner>, boolean, RandomSequences)/access class", """
                // Paper - rewrite chunk system
        """);
        source.replace("before ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, ServerLevelData, ResourceKey<Level>, LevelStem, ChunkProgressListener, boolean, long, List<CustomSpawner>, boolean, RandomSequences)/call getViewDistance", "after ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, ServerLevelData, ResourceKey<Level>, LevelStem, ChunkProgressListener, boolean, long, List<CustomSpawner>, boolean, RandomSequences)/call getSimulationDistance", """
                    this.spigotConfig.viewDistance, // Spigot
                    this.spigotConfig.simulationDistance, // Spigot
        """);
        source.replace("ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, ServerLevelData, ResourceKey<Level>, LevelStem, ChunkProgressListener, boolean, long, List<CustomSpawner>, boolean, RandomSequences)/member_reference", """
                    null, // Paper - rewrite chunk system
        """);
        source.replace("ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, ServerLevelData, ResourceKey<Level>, LevelStem, ChunkProgressListener, boolean, long, List<CustomSpawner>, boolean, RandomSequences)/use dimension [4/4]", """
                    getTypeKey(), // Paper - Fix missing CB diff
        """);
        source.replace("ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, ServerLevelData, ResourceKey<Level>, LevelStem, ChunkProgressListener, boolean, long, List<CustomSpawner>, boolean, RandomSequences)/call is", """
                if (this.dimension() == Level.END && this.dimensionTypeRegistration().is(BuiltinDimensionTypes.END) || env == org.bukkit.World.Environment.THE_END) { // CraftBukkit - Allow to create EnderDragonBattle in default and custom END
        """);
        source.insert("tail ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, ServerLevelData, ResourceKey<Level>, LevelStem, ChunkProgressListener, boolean, long, List<CustomSpawner>, boolean, RandomSequences)", """
                // Paper start - rewrite chunk system
                this.moonrise$setEntityLookup(new ca.spottedleaf.moonrise.patches.chunk_system.level.entity.server.ServerEntityLookup((ServerLevel)(Object)this, ((ServerLevel)(Object)this).new EntityCallbacks()));
                this.chunkTaskScheduler = new ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkTaskScheduler((ServerLevel)(Object)this);
                this.entityDataController = new ca.spottedleaf.moonrise.patches.chunk_system.io.datacontroller.EntityDataController(
                    new ca.spottedleaf.moonrise.patches.chunk_system.io.datacontroller.EntityDataController.EntityRegionFileStorage(
                        new RegionStorageInfo(levelStorageAccess.getLevelId(), dimension, "entities"),
                        levelStorageAccess.getDimensionPath(dimension).resolve("entities"),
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
        source.insert("after ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, ServerLevelData, ResourceKey<Level>, LevelStem, ChunkProgressListener, boolean, long, List<CustomSpawner>, boolean, RandomSequences)", """
            // Paper end
        """);
        source.replace("before ServerLevel/setWeatherParameters(int, int, boolean, boolean)/use isRaining", "tail ServerLevel/setWeatherParameters(int, int, boolean, boolean)", """
                this.serverLevelData.setRaining(isRaining, org.bukkit.event.weather.WeatherChangeEvent.Cause.COMMAND); // Paper - Add cause to Weather/ThunderChangeEvents
                this.serverLevelData.setThundering(isThundering, org.bukkit.event.weather.ThunderChangeEvent.Cause.COMMAND); // Paper - Add cause to Weather/ThunderChangeEvents
        """);
        source.insert("before ServerLevel/tick(BooleanSupplier)/access RULE_DAYLIGHT", """
                    // Paper start - create time skip event - move up calculations
                    final long newDayTime = this.levelData.getDayTime() + 24000L;
                    org.bukkit.event.world.TimeSkipEvent event = new org.bukkit.event.world.TimeSkipEvent(
                        this.getWorld(),
                        org.bukkit.event.world.TimeSkipEvent.SkipReason.NIGHT_SKIP,
                        (newDayTime - newDayTime % 24000L) - this.getDayTime()
                    );
                    // Paper end - create time skip event - move up calculations
        """);
        source.replace("before ServerLevel/tick(BooleanSupplier)/plus", "after ServerLevel/tick(BooleanSupplier)/minus", """
                        // Paper start - call time skip event if gamerule is enabled
                        // long l = this.levelData.getDayTime() + 24000L; // Paper - diff on change to above - newDayTime
                        // this.setDayTime(l - l % 24000L); // Paper - diff on change to above - event param
                        if (event.callEvent()) {
                            this.setDayTime(this.getDayTime() + event.getSkipAmount());
                        }
                        // Paper end - call time skip event if gamerule is enabled
        """);
        source.replace("ServerLevel/tick(BooleanSupplier)/call wakeUpAllPlayers", """
                    if (!event.isCancelled()) this.wakeUpAllPlayers(); // Paper - only wake up players if time skip event is not cancelled
        """);
        source.replace("ServerLevel/tick(BooleanSupplier)/access blockTicks", """
                    this.blockTicks.tick(l, paperConfig().environment.maxBlockTicks, this::tickBlock); // Paper - configurable max block ticks
        """);
        source.replace("ServerLevel/tick(BooleanSupplier)/access fluidTicks", """
                    this.fluidTicks.tick(l, paperConfig().environment.maxFluidTicks, this::tickFluid); // Paper - configurable max fluid ticks
        """);
        source.replace("ServerLevel/tick(BooleanSupplier)/flag", """
                boolean flag = !paperConfig().unsupportedSettings.disableWorldTickingWhenEmpty || !this.players.isEmpty() || !this.getForcedChunks().isEmpty(); // CraftBukkit - this prevents entity cleanup, other issues on servers with no players // Paper - restore this
        """);
        source.insert("before ServerLevel/tick(BooleanSupplier)/call forEach", """
                    io.papermc.paper.entity.activation.ActivationRange.activateEntities(this); // Paper - EAR
        """);
        source.replace("before ServerLevel/tick(BooleanSupplier)/instance_of", "after ServerLevel/tick(BooleanSupplier)/call toLong", """
                                        if (true) { // Paper - rewrite chunk system
        """);
        source.replace("ServerLevel/tick(BooleanSupplier)/access entityManager", """
                // Paper - rewrite chunk system
        """);
        source.replace("head ServerLevel/shouldTickBlocksAt(long)/block", "tail ServerLevel/shouldTickBlocksAt(long)", """
                // Paper start - rewrite chunk system
                final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder holder = this.moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(chunkPos);
                return holder != null && holder.isTickingReady();
                // Paper end - rewrite chunk system
        """);
        source.insert("before ServerLevel/tickChunk(LevelChunk, int)", """
            // Paper start - optimise random ticking
            private final ca.spottedleaf.moonrise.common.util.SimpleThreadUnsafeRandom simpleRandom = new ca.spottedleaf.moonrise.common.util.SimpleThreadUnsafeRandom(net.minecraft.world.level.levelgen.RandomSupport.generateUniqueSeed());

            private void optimiseRandomTick(final LevelChunk chunk, final int tickSpeed) {
                final LevelChunkSection[] sections = chunk.getSections();
                final int minSection = ca.spottedleaf.moonrise.common.util.WorldUtil.getMinSection((ServerLevel)(Object)this);
                final ca.spottedleaf.moonrise.common.util.SimpleThreadUnsafeRandom simpleRandom = this.simpleRandom;
                final boolean doubleTickFluids = !ca.spottedleaf.moonrise.common.PlatformHooks.get().configFixMC224294();

                final ChunkPos cpos = chunk.getPos();
                final int offsetX = cpos.x << 4;
                final int offsetZ = cpos.z << 4;

                for (int sectionIndex = 0, sectionsLen = sections.length; sectionIndex < sectionsLen; sectionIndex++) {
                    final int offsetY = (sectionIndex + minSection) << 4;
                    final LevelChunkSection section = sections[sectionIndex];
                    final net.minecraft.world.level.chunk.PalettedContainer<net.minecraft.world.level.block.state.BlockState> states = section.states;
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
        source.insert("head ServerLevel/tickChunk(LevelChunk, int)", """
                final ca.spottedleaf.moonrise.common.util.SimpleThreadUnsafeRandom simpleRandom = this.simpleRandom; // Paper - optimise random ticking
        """);
        source.replace("ServerLevel/tickChunk(LevelChunk, int)/use isRaining", """
                if (!this.paperConfig().environment.disableThunder && isRaining && this.isThundering() && this.spigotConfig.thunderChance > 0 && simpleRandom.nextInt(this.spigotConfig.thunderChance) == 0) { // Spigot // Paper - Option to disable thunder // Paper - optimise random ticking
        """);
        source.replace("ServerLevel/tickChunk(LevelChunk, int)/multiply", """
                            && this.random.nextDouble() < currentDifficultyAt.getEffectiveDifficulty() * this.paperConfig().entities.spawning.skeletonHorseThunderSpawnChance.or(0.01) // Paper - Configurable spawn chances for skeleton horses
        """);
        source.replace("after ServerLevel/tickChunk(LevelChunk, int)/call setPos", "tail ServerLevel/tickChunk(LevelChunk, int)/block [5/14]", """
                                this.addFreshEntity(skeletonHorse, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.LIGHTNING); // CraftBukkit
        """);
        source.replace("after ServerLevel/tickChunk(LevelChunk, int)/call setVisualOnly", "tail ServerLevel/tickChunk(LevelChunk, int)/block [6/14]", """
                            this.strikeLightning(lightningBolt, org.bukkit.event.weather.LightningStrikeEvent.Cause.WEATHER); // CraftBukkit
        """);
        source.insert("before ServerLevel/tickChunk(LevelChunk, int)/i", """
                if (!this.paperConfig().environment.disableIceAndSnow) { // Paper - Option to disable ice and snow
        """);
        source.replace("after ServerLevel/tickChunk(LevelChunk, int)/i", "before ServerLevel/tickChunk(LevelChunk, int)/call tickPrecipitation", """
                    if (simpleRandom.nextInt(48) == 0) {  // Paper - optimise random ticking
        """);
        source.insert("after ServerLevel/tickChunk(LevelChunk, int)/block [7/14]", """
                } // Paper - Option to disable ice and snow
        """);
        source.replace("before ServerLevel/tickChunk(LevelChunk, int)/sections", "tail ServerLevel/tickChunk(LevelChunk, int)/block [9/14]", """
                    this.optimiseRandomTick(chunk, randomTickSpeed); // Paper - optimise random ticking
        """);
        source.replace("ServerLevel/tickPrecipitation(BlockPos)/access ICE", """
                    org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockFormEvent(this, blockPos1, Blocks.ICE.defaultBlockState(), null); // CraftBukkit
        """);
        source.replace("after ServerLevel/tickPrecipitation(BlockPos)/use Block", "tail ServerLevel/tickPrecipitation(BlockPos)/block [6/8]", """
                                org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockFormEvent(this, heightmapPos, blockState1, null); // CraftBukkit
        """);
        source.replace("head ServerLevel/tickPrecipitation(BlockPos)/block [7/8]", "tail ServerLevel/tickPrecipitation(BlockPos)/block [7/8]", """
                            org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockFormEvent(this, heightmapPos, Blocks.SNOW.defaultBlockState(), null); // CraftBukkit
        """);
        source.insert("head ServerLevel/findLightningTargetAround(BlockPos)", """
                // Paper start - Add methods to find targets for lightning strikes
                return this.findLightningTargetAround(pos, false);
            }
            public BlockPos findLightningTargetAround(BlockPos pos, boolean returnNullWhenNoTarget) {
                // Paper end - Add methods to find targets for lightning strikes
        """);
        source.replace("ServerLevel/findLightningTargetAround(BlockPos)/entity", """
                        LivingEntity.class, aabb, entity -> entity != null && entity.isAlive() && this.canSeeSky(entity.blockPosition()) && !entity.isSpectator() // Paper - Fix lightning being able to hit spectators (MC-262422)
        """);
        source.insert("before ServerLevel/findLightningTargetAround(BlockPos)/minus", """
                        if (returnNullWhenNoTarget) return null; // Paper - Add methods to find targets for lightning strikes
        """);
        source.replace("before ServerLevel/advanceWeatherCycle()/call setThundering", "after ServerLevel/advanceWeatherCycle()/call setRaining", """
                        this.serverLevelData.setThundering(isThundering, org.bukkit.event.weather.ThunderChangeEvent.Cause.NATURAL); // Paper - Add cause to Weather/ThunderChangeEvents
                        this.serverLevelData.setRaining(isRaining1, org.bukkit.event.weather.WeatherChangeEvent.Cause.NATURAL); // Paper - Add cause to Weather/ThunderChangeEvents
        """);
        source.insert("before ServerLevel/advanceWeatherCycle()/if [12/15]", """
                /* CraftBukkit start
        """);
        source.insert("tail ServerLevel/advanceWeatherCycle()", """
                */
                for (ServerPlayer player : this.players) {
                    if (player.level() == this) {
                        player.tickWeather();
                    }
                }

                if (isRaining != this.isRaining()) {
                    // Only send weather packets to those affected
                    for (ServerPlayer player : this.players) {
                        if (player.level() == this) {
                            player.setPlayerWeather((!isRaining ? org.bukkit.WeatherType.DOWNFALL : org.bukkit.WeatherType.CLEAR), false);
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
        source.replace("head ServerLevel/resetWeatherCycle()/block", "tail ServerLevel/resetWeatherCycle()", """
                // CraftBukkit start
                this.serverLevelData.setRaining(false, org.bukkit.event.weather.WeatherChangeEvent.Cause.SLEEP); // Paper - Add cause to Weather/ThunderChangeEvents
                // If we stop due to everyone sleeping we should reset the weather duration to some other random value.
                // Not that everyone ever manages to get the whole server to sleep at the same time....
                if (!this.serverLevelData.isRaining()) {
                    this.serverLevelData.setRainTime(0);
                }
                // CraftBukkit end
                this.serverLevelData.setThundering(false, org.bukkit.event.weather.ThunderChangeEvent.Cause.SLEEP); // Paper - Add cause to Weather/ThunderChangeEvents
                // CraftBukkit start
                // If we stop due to everyone sleeping we should reset the weather duration to some other random value.
                // Not that everyone ever manages to get the whole server to sleep at the same time....
                if (!this.serverLevelData.isThundering()) {
                    this.serverLevelData.setThunderTime(0);
                }
                // CraftBukkit end
        """);
        source.insert("tail ServerLevel/tickFluid(BlockPos, Fluid)", """
                // Paper start - rewrite chunk system
                if ((++this.tickedBlocksOrFluids & 7L) != 0L) {
                    ((ca.spottedleaf.moonrise.patches.chunk_system.server.ChunkSystemMinecraftServer)this.server).moonrise$executeMidTickTasks();
                }
                // Paper end - rewrite chunk system

        """);
        source.insert("tail ServerLevel/tickBlock(BlockPos, Block)", """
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
        source.insert("after ServerLevel/tickBlock(BlockPos, Block)", """
            // Paper end - log detailed entity tick information
        """);
        source.insert("head ServerLevel/tickNonPassenger(Entity)", """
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
        source.replace("ServerLevel/tickNonPassenger(Entity)/use this", """
                    this.tickPassenger(entity, entity1, isActive); // Paper - EAR 2
                }
                // Paper start - log detailed entity tick information
                } finally {
                    if (currentlyTickingEntity.get() == entity) {
                        currentlyTickingEntity.lazySet(null);
                    }
        """);
        source.insert("tail ServerLevel/tickNonPassenger(Entity)", """
                // Paper end - log detailed entity tick information
        """);
        source.replace("before ServerLevel/tickPassenger(Entity, Entity)", "after ServerLevel/tickPassenger(Entity, Entity)/modifiers", """
            private void tickPassenger(Entity ridingEntity, Entity passengerEntity, final boolean isActive) { // Paper - EAR 2
        """);
        source.insert("before ServerLevel/tickPassenger(Entity, Entity)/call rideTick", """
                    // Paper start - EAR 2
                    if (isActive) {
        """);
        source.insert("before ServerLevel/tickPassenger(Entity, Entity)/call pop", """
                    passengerEntity.postTick(); // CraftBukkit
                    } else {
                        passengerEntity.setDeltaMovement(Vec3.ZERO);
                        passengerEntity.inactiveTick();
                        // copied from inside of if (isPassenger()) of passengerTick, but that ifPassenger is unnecessary
                        ridingEntity.positionRider(passengerEntity);
                    }
                    // Paper end - EAR 2
        """);
        source.replace("ServerLevel/tickPassenger(Entity, Entity)/use entity", """
                        this.tickPassenger(passengerEntity, entity, isActive); // Paper - EAR 2
        """);
        source.insert("before ServerLevel/save(ProgressListener, boolean, boolean)", """
            // Paper start - Incremental chunk and player saving
            public void saveIncrementally(boolean doFull) {
                if (doFull) {
                    org.bukkit.Bukkit.getPluginManager().callEvent(new org.bukkit.event.world.WorldSaveEvent(this.getWorld()));
                }

                if (doFull) {
                    this.saveLevelData(true);
                }
                // chunk autosave is already called by the ChunkSystem during unload processing (ChunkMap#processUnloads)
                // Copied from save()
                // CraftBukkit start - moved from MinecraftServer.saveChunks
                if (doFull) { // Paper
                    ServerLevel serverLevel1 = this;
                    this.serverLevelData.setWorldBorder(serverLevel1.getWorldBorder().createSettings());
                    this.serverLevelData.setCustomBossEvents(this.server.getCustomBossEvents().save(this.registryAccess()));
                    this.levelStorageAccess.saveDataTag(this.server.registryAccess(), this.serverLevelData, this.server.getPlayerList().getSingleplayerData());
                }
                // CraftBukkit end
            }
            // Paper end - Incremental chunk and player saving

        """);
        source.insert("head ServerLevel/save(ProgressListener, boolean, boolean)", """
                // Paper start - add close param
                this.save(progress, flush, skipSave, false);
            }
            public void save(@Nullable ProgressListener progress, boolean flush, boolean skipSave, boolean close) {
                // Paper end - add close param
        """);
        source.insert("after ServerLevel/save(ProgressListener, boolean, boolean)/use skipSave", """
                    org.bukkit.Bukkit.getPluginManager().callEvent(new org.bukkit.event.world.WorldSaveEvent(this.getWorld())); // CraftBukkit
        """);
        source.replace("before ServerLevel/save(ProgressListener, boolean, boolean)/call save", "after ServerLevel/save(ProgressListener, boolean, boolean)/call autoSave", """
                    if (!close) { chunkSource.save(flush); } // Paper - add close param
                    // Paper - rewrite chunk system
                }
                // Paper start - add close param
                if (close) {
                    try {
                        chunkSource.close(!skipSave);
                    } catch (IOException never) {
                        throw new RuntimeException(never);
        """);
        source.insert("tail ServerLevel/save(ProgressListener, boolean, boolean)", """
                // Paper end - add close param

                // CraftBukkit start - moved from MinecraftServer.saveChunks
                ServerLevel worldserver1 = this;

                this.serverLevelData.setWorldBorder(worldserver1.getWorldBorder().createSettings());
                this.serverLevelData.setCustomBossEvents(this.server.getCustomBossEvents().save(this.registryAccess()));
                this.levelStorageAccess.saveDataTag(this.server.registryAccess(), this.serverLevelData, this.server.getPlayerList().getSingleplayerData());
                // CraftBukkit end
        """);
        source.replace("ServerLevel/saveLevelData(boolean)/access server", """
                    this.serverLevelData.setEndDragonFightData(this.dragonFight.saveData()); // CraftBukkit
        """);
        source.replace("head ServerLevel/addFreshEntity(Entity)/block", "tail ServerLevel/addFreshEntity(Entity)", """
                // CraftBukkit start
                return this.addFreshEntity(entity, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.DEFAULT);
            }

            @Override
            public boolean addFreshEntity(Entity entity, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason reason) {
                return this.addEntity(entity, reason);
                // CraftBukkit end
        """);
        source.replace("head ServerLevel/addWithUUID(Entity)", "tail ServerLevel/addWithUUID(Entity)", """
                // CraftBukkit start
                return this.addWithUUID(entity, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.DEFAULT);
            }

            public boolean addWithUUID(Entity entity, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason reason) {
                return this.addEntity(entity, reason);
                // CraftBukkit end
        """);
        source.insert("head ServerLevel/addDuringTeleport(Entity)", """
                // CraftBukkit start
                // SPIGOT-6415: Don't call spawn event for entities which travel trough worlds,
                // since it is only an implementation detail, that a new entity is created when
                // they are traveling between worlds.
                this.addDuringTeleport(entity, null);
            }

            public void addDuringTeleport(Entity entity, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason reason) {
                // CraftBukkit end
        """);
        source.replace("ServerLevel/addDuringTeleport(Entity)/call addEntity", """
                    this.addEntity(entity, reason); // CraftBukkit
        """);
        source.replace("before ServerLevel/addPlayer(ServerPlayer)/call addNewEntity", "tail ServerLevel/addPlayer(ServerPlayer)", """
                this.moonrise$getEntityLookup().addNewEntity(player); // Paper - rewrite chunk system
        """);
        source.replace("before ServerLevel/addEntity(Entity)", "after ServerLevel/addEntity(Entity)/entity", """
            // CraftBukkit start
            private boolean addEntity(Entity entity, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason spawnReason) {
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
                    // LOGGER.warn("Tried to add entity {} but it was marked as removed already", EntityType.getKey(entity.getType())); // CraftBukkit - remove warning
        """);
        source.replace("ServerLevel/addEntity(Entity)/use this", """
                    if (entity instanceof net.minecraft.world.entity.item.ItemEntity itemEntity && itemEntity.getItem().isEmpty()) return false; // Paper - Prevent empty items from being added
                    // Paper start - capture all item additions to the world
                    if (captureDrops != null && entity instanceof net.minecraft.world.entity.item.ItemEntity) {
                        captureDrops.add((net.minecraft.world.entity.item.ItemEntity) entity);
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
        source.replace("head ServerLevel/tryAddFreshEntityWithPassengers(Entity)", "after ServerLevel/tryAddFreshEntityWithPassengers(Entity)/call map", """
                // CraftBukkit start
                return this.tryAddFreshEntityWithPassengers(entity, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.DEFAULT);
            }

            public boolean tryAddFreshEntityWithPassengers(Entity entity, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason reason) {
                // CraftBukkit end
                if (entity.getSelfAndPassengers().map(Entity::getUUID).anyMatch(this.moonrise$getEntityLookup()::hasEntity)) { // Paper - rewrite chunk system
        """);
        source.replace("ServerLevel/tryAddFreshEntityWithPassengers(Entity)/expression_statement", """
                    this.addFreshEntityWithPassengers(entity, reason); // CraftBukkit
        """);
        source.insert("head ServerLevel/unload(LevelChunk)", """
                // Spigot start
                for (net.minecraft.world.level.block.entity.BlockEntity blockEntity : chunk.getBlockEntities().values()) {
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
        source.replace("head ServerLevel/removePlayerImmediately(ServerPlayer, Entity.RemovalReason)", "tail ServerLevel/removePlayerImmediately(ServerPlayer, Entity.RemovalReason)", """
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
        source.insert("after ServerLevel/removePlayerImmediately(ServerPlayer, Entity.RemovalReason)", """
            // CraftBukkit end
        """);
        source.insert("before ServerLevel/destroyBlockProgress(int, BlockPos, int)/serverPlayer", """
                // CraftBukkit start
                Player breakerPlayer = null;
                Entity entity = this.getEntity(breakerId);
                if (entity instanceof Player) breakerPlayer = (Player) entity;
                // CraftBukkit end

                // Paper start - Add BlockBreakProgressUpdateEvent
                // If a plugin is using this method to send destroy packets for a client-side only entity id, no block progress occurred on the server.
                // Hence, do not call the event.
                if (entity != null) {
                    float progressFloat = Mth.clamp(progress, 0, 10) / 10.0f;
                    org.bukkit.craftbukkit.block.CraftBlock bukkitBlock = org.bukkit.craftbukkit.block.CraftBlock.at(this, pos);
                    new io.papermc.paper.event.block.BlockBreakProgressUpdateEvent(bukkitBlock, progressFloat, entity.getBukkitEntity())
                        .callEvent();
                }
                // Paper end - Add BlockBreakProgressUpdateEvent
        """);
        source.insert("before ServerLevel/destroyBlockProgress(int, BlockPos, int)/plus", """
                        // CraftBukkit start
                        if (breakerPlayer != null && !serverPlayer.getBukkitEntity().canSee(breakerPlayer.getBukkitEntity())) {
                            continue;
                        }
                        // CraftBukkit end
        """);
        source.replace("before ServerLevel/levelEvent(Player, int, BlockPos, int)/use pos", "tail ServerLevel/levelEvent(Player, int, BlockPos, int)", """
                    .broadcast(player, pos.getX(), pos.getY(), pos.getZ(), 64.0, this.dimension(), new ClientboundLevelEventPacket(type, pos, data, false)); // Paper - diff on change (the 64.0 distance is used as defaults for sound ranges in spigot config for ender dragon, end portal and wither)
        """);
        source.insert("head ServerLevel/gameEvent(Holder<GameEvent>, Vec3, GameEvent.Context)/block", """
                // Paper start - Prevent GameEvents being fired from unloaded chunks
                if (this.getChunkIfLoadedImmediately((Mth.floor(pos.x) >> 4), (Mth.floor(pos.z) >> 4)) == null) {
                    return;
                }
                // Paper end - Prevent GameEvents being fired from unloaded chunks
        """);
        source.insert("before ServerLevel/sendBlockUpdated(BlockPos, BlockState, BlockState, int)/use oldState", """
                if (this.paperConfig().misc.updatePathfindingOnBlockUpdate) { // Paper - option to disable pathfinding updates
        """);
        source.insert("before ServerLevel/sendBlockUpdated(BlockPos, BlockState, BlockState, int)/mob", """
                    try { // Paper - catch CME see below why
        """);
        source.insert("after ServerLevel/sendBlockUpdated(BlockPos, BlockState, BlockState, int)/block [4/8]", """
                    // Paper start - catch CME see below why
                    } catch (final java.util.ConcurrentModificationException concurrentModificationException) {
                        // This can happen because the pathfinder update below may trigger a chunk load, which in turn may cause more navigators to register
                        // In this case we just run the update again across all the iterators as the chunk will then be loaded
                        // As this is a relative edge case it is much faster than copying navigators (on either read or write)
                        this.sendBlockUpdated(pos, oldState, newState, flags);
                        return;
                    }
                    // Paper end - catch CME see below why
        """);
        source.insert("tail ServerLevel/sendBlockUpdated(BlockPos, BlockState, BlockState, int)", """
                } // Paper - option to disable pathfinding updates
        """);
        source.insert("head ServerLevel/updateNeighborsAt(BlockPos, Block)/block", """
                if (captureBlockStates) { return; } // Paper - Cancel all physics during placement
        """);
        source.insert("head ServerLevel/updateNeighborsAt(BlockPos, Block, Orientation)/block", """
                if (captureBlockStates) { return; } // Paper - Cancel all physics during placement
        """);
        source.insert("before ServerLevel/explode(Entity, DamageSource, ExplosionDamageCalculator, double, double, double, float, boolean, Level.ExplosionInteraction, ParticleOptions, ParticleOptions, Holder<SoundEvent>)/blockInteraction", """
                // CraftBukkit start
                this.explode0(source, damageSource, damageCalculator, x, y, z, radius, fire, explosionInteraction, smallExplosionParticles, largeExplosionParticles, explosionSound);
            }

            public ServerExplosion explode0(
                @Nullable Entity source,
                @Nullable DamageSource damageSource,
                @Nullable ExplosionDamageCalculator damageCalculator,
                double x,
                double y,
                double z,
                float radius,
                boolean fire,
                Level.ExplosionInteraction explosionInteraction,
                ParticleOptions smallExplosionParticles,
                ParticleOptions largeExplosionParticles,
                Holder<SoundEvent> explosionSound
            ) {
                return this.explode0(source, damageSource, damageCalculator, x, y, z, radius, fire, explosionInteraction, smallExplosionParticles, largeExplosionParticles, explosionSound, null);
            }
            public ServerExplosion explode0(
                @Nullable Entity source,
                @Nullable DamageSource damageSource,
                @Nullable ExplosionDamageCalculator damageCalculator,
                double x,
                double y,
                double z,
                float radius,
                boolean fire,
                Level.ExplosionInteraction explosionInteraction,
                ParticleOptions smallExplosionParticles,
                ParticleOptions largeExplosionParticles,
                Holder<SoundEvent> explosionSound,
                @Nullable java.util.function.Consumer<ServerExplosion> configurator
            ) {
                // CraftBukkit end
        """);
        source.insert("after ServerLevel/explode(Entity, DamageSource, ExplosionDamageCalculator, double, double, double, float, boolean, Level.ExplosionInteraction, ParticleOptions, ParticleOptions, Holder<SoundEvent>)/use TRIGGER", """
                    case STANDARD -> Explosion.BlockInteraction.DESTROY; // CraftBukkit - handle custom explosion type
        """);
        source.insert("before ServerLevel/explode(Entity, DamageSource, ExplosionDamageCalculator, double, double, double, float, boolean, Level.ExplosionInteraction, ParticleOptions, ParticleOptions, Holder<SoundEvent>)/call explode", """
                if (configurator != null) configurator.accept(serverExplosion);// Paper - Allow explosions to damage source
        """);
        source.insert("before ServerLevel/explode(Entity, DamageSource, ExplosionDamageCalculator, double, double, double, float, boolean, Level.ExplosionInteraction, ParticleOptions, ParticleOptions, Holder<SoundEvent>)/call isSmall", """
                // CraftBukkit start
                if (serverExplosion.wasCanceled) {
                    return serverExplosion;
                }
                // CraftBukkit end
        """);
        source.insert("tail ServerLevel/explode(Entity, DamageSource, ExplosionDamageCalculator, double, double, double, float, boolean, Level.ExplosionInteraction, ParticleOptions, ParticleOptions, Holder<SoundEvent>)", """

                return serverExplosion; // CraftBukkit
        """);
        source.replace("head ServerLevel/sendParticles(T, double, double, double, int, double, double, double, double)/block", "tail ServerLevel/sendParticles(T, double, double, double, int, double, double, double, double)", """
                return this.sendParticlesSource(null, type, false, false, posX, posY, posZ, particleCount, xOffset, yOffset, zOffset, speed); // CraftBukkit - visibility api support
        """);
        source.insert("before ServerLevel/sendParticles(T, boolean, boolean, double, double, double, int, double, double, double, double)/clientboundLevelParticlesPacket", """
            // CraftBukkit start - visibility api support
                return this.sendParticlesSource(null, type, overrideLimiter, alwaysShow, posX, posY, posZ, particleCount, xOffset, yOffset, zOffset, speed);
            }
            public <T extends ParticleOptions> int sendParticlesSource(
                @javax.annotation.Nullable ServerPlayer sender,
                T type,
                boolean overrideLimiter,
                boolean alwaysShow,
                double posX,
                double posY,
                double posZ,
                int particleCount,
                double xOffset,
                double yOffset,
                double zOffset,
                double speed
            ) {
                return sendParticlesSource(this.players, sender, type, overrideLimiter, alwaysShow, posX, posY, posZ, particleCount, xOffset, yOffset, zOffset, speed);
            }
            public <T extends ParticleOptions> int sendParticlesSource(
                List<ServerPlayer> receivers,
                @javax.annotation.Nullable ServerPlayer sender,
                T type,
                boolean overrideLimiter,
                boolean alwaysShow,
                double posX,
                double posY,
                double posZ,
                int particleCount,
                double xOffset,
                double yOffset,
                double zOffset,
                double speed
            ) {
            // CraftBukkit end - visibility api support
        """);
        source.replace("before ServerLevel/sendParticles(T, boolean, boolean, double, double, double, int, double, double, double, double)/i1", "after ServerLevel/sendParticles(T, boolean, boolean, double, double, double, int, double, double, double, double)/call get", """
                for (int i1 = 0; i1 < receivers.size(); i1++) { // Paper - particle API
                    ServerPlayer serverPlayer = receivers.get(i1); // Paper - particle API
                    if (sender != null && !serverPlayer.getBukkitEntity().canSee(sender.getBukkitEntity())) continue; // CraftBukkit
        """);
        source.replace("ServerLevel/findNearestMapStructure(TagKey<Structure>, BlockPos, int, boolean)/access server", """
                if (!this.serverLevelData.worldGenOptions().generateStructures()) { // CraftBukkit
        """);
        source.replace("head ServerLevel/getMapData(MapId)/block", "tail ServerLevel/getMapData(MapId)", """
                // Paper start - Call missing map initialize event and set id
                final DimensionDataStorage storage = this.getServer().overworld().getDataStorage();

                final Optional<net.minecraft.world.level.saveddata.SavedData> cacheEntry = storage.cache.get(mapId.key());
                if (cacheEntry == null) { // Cache did not contain, try to load and may init
                    final MapItemSavedData mapData = storage.get(MapItemSavedData.factory(), mapId.key()); // get populates the cache
                    if (mapData != null) { // map was read, init it and return
                        mapData.id = mapId;
                        new org.bukkit.event.server.MapInitializeEvent(mapData.mapView).callEvent();
                        return mapData;
                    }

                    return null; // Map does not exist, reading failed.
                }

                // Cache entry exists, update it with the id ref and return.
                if (cacheEntry.orElse(null) instanceof final MapItemSavedData mapItemSavedData) {
                    mapItemSavedData.id = mapId;
                    return mapItemSavedData;
                }

                return null;
                // Paper end - Call missing map initialize event and set id
        """);
        source.insert("head ServerLevel/setMapData(MapId, MapItemSavedData)/block", """
                // CraftBukkit start
                mapData.id = mapId;
                org.bukkit.event.server.MapInitializeEvent event = new org.bukkit.event.server.MapInitializeEvent(mapData.mapView);
                event.callEvent();
                // CraftBukkit end
        """);
        source.insert("before ServerLevel/setDefaultSpawnPos(BlockPos, float)/call setSpawn", """
                    org.bukkit.Location prevSpawnLoc = this.getWorld().getSpawnLocation(); // Paper - Call SpawnChangeEvent
        """);
        source.insert("before ServerLevel/setDefaultSpawnPos(BlockPos, float)/call getServer", """
                    new org.bukkit.event.world.SpawnChangeEvent(this.getWorld(), prevSpawnLoc).callEvent(); // Paper - Call SpawnChangeEvent
        """);
        source.replace("ServerLevel/setDefaultSpawnPos(BlockPos, float)/call removeRegionTicket", """
                    // Paper start - allow disabling gamerule limits
                    for (ChunkPos chunkPos : io.papermc.paper.util.MCUtil.getSpiralOutChunks(spawnPos, this.lastSpawnChunkRadius - 2)) {
                        this.getChunkSource().removeTicketAtLevel(TicketType.START, chunkPos, net.minecraft.server.level.ChunkLevel.ENTITY_TICKING_LEVEL, Unit.INSTANCE);
                    }
                    // Paper end - allow disabling gamerule limits
        """);
        source.replace("ServerLevel/setDefaultSpawnPos(BlockPos, float)/call addRegionTicket", """
                    // Paper start - allow disabling gamerule limits
                    for (ChunkPos chunkPos : io.papermc.paper.util.MCUtil.getSpiralOutChunks(pos, i - 2)) {
                        this.getChunkSource().addTicketAtLevel(TicketType.START, chunkPos, net.minecraft.server.level.ChunkLevel.ENTITY_TICKING_LEVEL, Unit.INSTANCE);
                    }
                    // Paper end - allow disabling gamerule limits
        """);
        source.insert("before ServerLevel/onBlockStateChange(BlockPos, BlockState, BlockState)/call add", """
                        // Paper start - Remove stale POIs
                        if (optional.isEmpty() && this.getPoiManager().exists(blockPos, ignored -> true)) {
                            this.getPoiManager().remove(blockPos);
                        }
                        // Paper end - Remove stale POIs
        """);
        source.replace("ServerLevel/saveDebugReport(Path)/call gatherStats", """
                    bufferedWriter.write(String.format(Locale.ROOT, "entities: %s\\n", this.moonrise$getEntityLookup().getDebugInfo()));  // Paper - rewrite chunk system
        """);
        source.replace("ServerLevel/saveDebugReport(Path)/call dumpChunks", """
                    //chunkMap.dumpChunks(bufferedWriter2); // Paper - rewrite chunk system
        """);
        source.replace("ServerLevel/saveDebugReport(Path)/call dumpSections", """
                    //this.entityManager.dumpSections(bufferedWriter3); // Paper - rewrite chunk system
        """);
        source.insert("before ServerLevel/blockUpdated(BlockPos, Block)/use pos", """
                    // CraftBukkit start
                    if (this.populating) {
                        return;
                    }
                    // CraftBukkit end
        """);
        source.replace("head ServerLevel/isFlat()", "tail ServerLevel/isFlat()", """
                return this.serverLevelData.isFlatWorld(); // CraftBukkit
        """);
        source.replace("head ServerLevel/getSeed()/block", "tail ServerLevel/getSeed()", """
                return this.serverLevelData.worldGenOptions().seed(); // CraftBukkit
        """);
        source.replace("before ServerLevel/getWatchdogStats()/call gatherStats", "after ServerLevel/getWatchdogStats()/entity", """
                    this.moonrise$getEntityLookup().getDebugInfo(), // Paper - rewrite chunk system
                    getTypeCount(this.moonrise$getEntityLookup().getAll(), entity -> BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString()), // Paper - rewrite chunk system
        """);
        source.replace("head ServerLevel/getEntities()/block", "tail ServerLevel/getEntities()", """
                org.spigotmc.AsyncCatcher.catchOp("Chunk getEntities call"); // Spigot
                return this.moonrise$getEntityLookup(); // Paper - rewrite chunk system
        """);
        source.replace("head ServerLevel/addLegacyChunkEntities(Stream<Entity>)", "tail ServerLevel/addLegacyChunkEntities(Stream<Entity>)", """
                // Paper start - add chunkpos param
                this.addLegacyChunkEntities(entities, null);
            }
            public void addLegacyChunkEntities(Stream<Entity> entities, ChunkPos chunkPos) {
                // Paper end - add chunkpos param
                this.moonrise$getEntityLookup().addLegacyChunkEntities(entities.toList(), chunkPos); // Paper - rewrite chunk system
        """);
        source.replace("head ServerLevel/addWorldGenChunkEntities(Stream<Entity>)", "tail ServerLevel/addWorldGenChunkEntities(Stream<Entity>)", """
                // Paper start - add chunkpos param
                this.addWorldGenChunkEntities(entities, null);
            }
            public void addWorldGenChunkEntities(Stream<Entity> entities, ChunkPos chunkPos) {
                // Paper end - add chunkpos param
                this.moonrise$getEntityLookup().addWorldGenChunkEntities(entities.toList(), chunkPos); // Paper - rewrite chunk system
        """);
        source.replace("before ServerLevel/close()/use this", "tail ServerLevel/close()", """
                // Paper - rewrite chunk system
        """);
        source.replace("head ServerLevel/gatherChunkSourceStats()/block", "tail ServerLevel/gatherChunkSourceStats()", """
                return "Chunks[S] W: " + this.chunkSource.gatherStats() + " E: " + this.moonrise$getEntityLookup().getDebugInfo(); // Paper - rewrite chunk system
        """);
        source.replace("head ServerLevel/areEntitiesLoaded(long)", "tail ServerLevel/areEntitiesLoaded(long)", """
                return this.moonrise$getAnyChunkIfLoaded(ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkX(chunkPos), ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkZ(chunkPos)) != null; // Paper - rewrite chunk system
        """);
        source.replace("head ServerLevel/isPositionTickingWithEntitiesLoaded(long)", "tail ServerLevel/isPositionTickingWithEntitiesLoaded(long)", """
                // Paper start - rewrite chunk system
                final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder chunkHolder = this.moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(chunkPos);
                // isTicking implies the chunk is loaded, and the chunk is loaded now implies the entities are loaded
                return chunkHolder != null && chunkHolder.isTickingReady();
                // Paper end - rewrite chunk system
        """);
        source.replace("head ServerLevel/isPositionEntityTicking(BlockPos)", "tail ServerLevel/isPositionEntityTicking(BlockPos)", """
                // Paper start - rewrite chunk system
                final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder chunkHolder = this.moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkKey(pos));
                return chunkHolder != null && chunkHolder.isEntityTickingReady();
                // Paper end - rewrite chunk system
        """);
        source.replace("head ServerLevel/isNaturalSpawningAllowed(BlockPos)", "tail ServerLevel/isNaturalSpawningAllowed(BlockPos)", """
                // Paper start - rewrite chunk system
                final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder chunkHolder = this.moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkKey(pos));
                return chunkHolder != null && chunkHolder.isEntityTickingReady();
                // Paper end - rewrite chunk system
        """);
        source.replace("head ServerLevel/isNaturalSpawningAllowed(ChunkPos)", "tail ServerLevel/isNaturalSpawningAllowed(ChunkPos)", """
                // Paper start - rewrite chunk system
                final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder chunkHolder = this.moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkKey(chunkPos));
                return chunkHolder != null && chunkHolder.isEntityTickingReady();
                // Paper end - rewrite chunk system
        """);
        source.insert("before ServerLevel/fillReportDetails(CrashReport)", """
            // Paper start - respect global sound events gamerule
            public List<net.minecraft.server.level.ServerPlayer> getPlayersForGlobalSoundGamerule() {
                return this.getGameRules().getBoolean(GameRules.RULE_GLOBAL_SOUND_EVENTS) ? ((ServerLevel) this).getServer().getPlayerList().players : ((ServerLevel) this).players();
            }

            public double getGlobalSoundRangeSquared(java.util.function.Function<org.spigotmc.SpigotWorldConfig, Integer> rangeFunction) {
                final double range = rangeFunction.apply(this.spigotConfig);
                return range <= 0 ? 64.0 * 64.0 : range * range; // 64 is taken from default in ServerLevel#levelEvent
            }
            // Paper end - respect global sound events gamerule
            // Paper start - notify observers even if grow failed
            public void checkCapturedTreeStateForObserverNotify(final BlockPos pos, final org.bukkit.craftbukkit.block.CraftBlockState craftBlockState) {
                // notify observers if the block state is the same and the Y level equals the original y level (for mega trees)
                // blocks at the same Y level with the same state can be assumed to be saplings which trigger observers regardless of if the
                // tree grew or not
                if (craftBlockState.getPosition().getY() == pos.getY() && this.getBlockState(craftBlockState.getPosition()) == craftBlockState.getHandle()) {
                    this.notifyAndUpdatePhysics(craftBlockState.getPosition(), null, craftBlockState.getHandle(), craftBlockState.getHandle(), craftBlockState.getHandle(), craftBlockState.getFlag(), 512);
                }
            }
            // Paper end - notify observers even if grow failed

        """);
        source.replace("ServerLevel/fillReportDetails(CrashReport)/use this", """
                crashReportCategory.setDetail("Loaded entity count", () -> String.valueOf(this.moonrise$getEntityLookup().getEntityCount())); // Paper - rewrite chunk system
        """);
        source.insert("before ServerLevel/EntityCallbacks", """
            // Paper start - optimize redstone (Alternate Current)
            @Override
            public alternate.current.wire.WireHandler getWireHandler() {
                return wireHandler;
            }
            // Paper end - optimize redstone (Alternate Current)

        """);
        source.insert("head ServerLevel/EntityCallbacks/onTickingStart(Entity)/block", """
                    if (entity instanceof net.minecraft.world.entity.Marker && !paperConfig().entities.markers.tick) return; // Paper - Configurable marker ticking
        """);
        source.insert("tail ServerLevel/EntityCallbacks/onTickingEnd(Entity)", """
                    // Paper start - Reset pearls when they stop being ticked
                    if (ServerLevel.this.paperConfig().fixes.disableUnloadedChunkEnderpearlExploit && ServerLevel.this.paperConfig().misc.legacyEnderPearlBehavior && entity instanceof net.minecraft.world.entity.projectile.ThrownEnderpearl pearl) {
                        pearl.cachedOwner = null;
                        pearl.ownerUUID = null;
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
        source.insert("tail ServerLevel/EntityCallbacks/onTrackingStart(Entity)", """
                    entity.inWorld = true; // CraftBukkit - Mark entity as in world
                    entity.valid = true; // CraftBukkit
                    ServerLevel.this.getChunkSource().addEntity(entity); // Paper - ignore and warn about illegal addEntity calls instead of crashing server
                    // Paper start - Entity origin API
                    if (entity.getOriginVector() == null) {
                        entity.setOrigin(entity.getBukkitEntity().getLocation());
                    }
                    // Default to current world if unknown, gross assumption but entities rarely change world
                    if (entity.getOriginWorld() == null) {
                        entity.setOrigin(entity.getOriginVector().toLocation(getWorld()));
                    }
                    // Paper end - Entity origin API
                    new com.destroystokyo.paper.event.entity.EntityAddToWorldEvent(entity.getBukkitEntity(), ServerLevel.this.getWorld()).callEvent(); // Paper - fire while valid
        """);
        source.insert("before ServerLevel/EntityCallbacks/onTrackingEnd(Entity)/call removeEntity", """
                    org.spigotmc.AsyncCatcher.catchOp("entity unregister"); // Spigot
                    // Spigot start // TODO I don't think this is needed anymore
                    if (entity instanceof Player player) {
                        for (final ServerLevel level : ServerLevel.this.getServer().getAllLevels()) {
                            for (final Optional<net.minecraft.world.level.saveddata.SavedData> savedData : level.getDataStorage().cache.values()) {
                                if (savedData.isEmpty() || !(savedData.get() instanceof MapItemSavedData map)) {
                                    continue;
                                }

                                map.carriedByPlayers.remove(player);
                                if (map.carriedBy.removeIf(holdingPlayer -> holdingPlayer.player == player)) {
                                    map.decorations.remove(player.getName().getString());
                                }
                            }
                        }
                    }
                    // Spigot end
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
        source.replace("ServerLevel/EntityCallbacks/onTrackingEnd(Entity)/access isUpdatingNavigations", """
                        if (false && ServerLevel.this.isUpdatingNavigations) { // Paper - Remove unnecessary onTrackingStart during navigation warning
        """);
        source.insert("tail ServerLevel/EntityCallbacks/onTrackingEnd(Entity)", """
                    // CraftBukkit start
                    entity.valid = false;
                    if (!(entity instanceof ServerPlayer)) {
                        for (ServerPlayer player : ServerLevel.this.server.getPlayerList().players) { // Paper - call onEntityRemove for all online players
                            player.getBukkitEntity().onEntityRemove(entity);
                        }
                    }
                    // CraftBukkit end
                    new com.destroystokyo.paper.event.entity.EntityRemoveFromWorldEvent(entity.getBukkitEntity(), ServerLevel.this.getWorld()).callEvent(); // Paper - fire while valid
        """);
        source.insert("tail ServerLevel", """

            // Paper start - check global player list where appropriate
            @Override
            @Nullable
            public Player getGlobalPlayerByUUID(UUID uuid) {
                return this.server.getPlayerList().getPlayer(uuid);
            }
            // Paper end - check global player list where appropriate

            // Paper start - lag compensation
            private long lagCompensationTick = MinecraftServer.SERVER_INIT;

            public long getLagCompensationTick() {
                return this.lagCompensationTick;
            }

            public void updateLagCompensationTick() {
                this.lagCompensationTick = (System.nanoTime() - MinecraftServer.SERVER_INIT) / (java.util.concurrent.TimeUnit.MILLISECONDS.toNanos(50L));
            }
            // Paper end - lag compensation
        """);
    }
}
