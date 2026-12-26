package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerLevel implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("access SpigotTimings", "");
        source.replace("before ServerLevel", "after ServerLevel/use Level", """
        public class ServerLevel extends Level implements ServerEntityGetter, WorldGenLevel, ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel, ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemLevelReader, ca.spottedleaf.moonrise.patches.chunk_tick_iteration.ChunkTickServerLevel {  // Paper - rewrite chunk system // Paper - chunk tick iteration
        """);
        source.replace("ServerLevel/use Entity", """
            // Paper - rewrite chunk system
        """);
        source.insert("after ServerLevel/uuid", """
            public boolean hasPhysicsEvent = true; // Paper - BlockPhysicsEvent
            public boolean hasEntityMoveEvent; // Paper - Add EntityMoveEvent
            private final alternate.current.wire.WireHandler wireHandler = new alternate.current.wire.WireHandler(this); // Paper - optimize redstone (Alternate Current)
        """);
        source.replace("head ServerLevel/getChunkIfLoaded(int, int)", "tail ServerLevel/getChunkIfLoaded(int, int)", """
                return this.chunkSource.getChunkAtIfLoadedImmediately(x, z); // Paper - Use getChunkIfLoadedImmediately
        """);
        source.replace("after ServerLevel/getTypeKey()", "before ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, PrimaryLevelData, ResourceKey<Level>, LevelStem, ChunkProgressListener, boolean, long, List<CustomSpawner>, boolean, RandomSequences, org.bukkit.World.Environment, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider)", """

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
                        chunkTaskScheduler.scheduleChunkLoad(cx, cz, chunkStatus, true, priority, consumer);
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
            // Paper start - lag compensation
            private long lagCompensationTick = net.minecraft.server.MinecraftServer.SERVER_INIT;

            public long getLagCompensationTick() {
                return this.lagCompensationTick;
            }

            public void updateLagCompensationTick() {
                this.lagCompensationTick = (System.nanoTime() - net.minecraft.server.MinecraftServer.SERVER_INIT) / (java.util.concurrent.TimeUnit.MILLISECONDS.toNanos(50L));
            }
            // Paper end - lag compensation

            // Add env and gen to constructor, IWorldDataServer -> WorldDataServer
        """);
        source.replace("head ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, PrimaryLevelData, ResourceKey<Level>, LevelStem, ChunkProgressListener, boolean, long, List<CustomSpawner>, boolean, RandomSequences, org.bukkit.World.Environment, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider)", "after ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, PrimaryLevelData, ResourceKey<Level>, LevelStem, ChunkProgressListener, boolean, long, List<CustomSpawner>, boolean, RandomSequences, org.bukkit.World.Environment, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider)/use i", """
                super(iworlddataserver, resourcekey, minecraftserver.registryAccess(), worlddimension.type(), false, flag, i, minecraftserver.getMaxChainedNeighborUpdates(), gen, biomeProvider, env, spigotConfig -> minecraftserver.paperConfigurations.createWorldConfig(io.papermc.paper.configuration.PaperConfigurations.createWorldContextMap(convertable_conversionsession.levelDirectory.path(), iworlddataserver.getLevelName(), resourcekey.location(), spigotConfig, minecraftserver.registryAccess(), iworlddataserver.getGameRules())), executor); // Paper - create paper world configs; Async-Anti-Xray: Pass executor
        """);
        source.replace("ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, PrimaryLevelData, ResourceKey<Level>, LevelStem, ChunkProgressListener, boolean, long, List<CustomSpawner>, boolean, RandomSequences, org.bukkit.World.Environment, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider)/access BIOME", """
                    BiomeSource worldChunkManager = new CustomWorldChunkManager(this.getWorld(), biomeProvider, this.server.registryAccess().lookupOrThrow(Registries.BIOME), chunkgenerator.getBiomeSource()); // Paper - add vanillaBiomeProvider
        """);
        source.replace("ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, PrimaryLevelData, ResourceKey<Level>, LevelStem, ChunkProgressListener, boolean, long, List<CustomSpawner>, boolean, RandomSequences, org.bukkit.World.Environment, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider)/access class", """
                // Paper - rewrite chunk system
        """);
        source.replace("ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, PrimaryLevelData, ResourceKey<Level>, LevelStem, ChunkProgressListener, boolean, long, List<CustomSpawner>, boolean, RandomSequences, org.bukkit.World.Environment, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider)/persistententitysectionmanager", """
                // Paper - rewrite chunk system
        """);
        source.replace("before ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, PrimaryLevelData, ResourceKey<Level>, LevelStem, ChunkProgressListener, boolean, long, List<CustomSpawner>, boolean, RandomSequences, org.bukkit.World.Environment, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider)/call requireNonNull", "after ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, PrimaryLevelData, ResourceKey<Level>, LevelStem, ChunkProgressListener, boolean, long, List<CustomSpawner>, boolean, RandomSequences, org.bukkit.World.Environment, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider)/use j", """
                this.chunkSource = new ServerChunkCache(this, convertable_conversionsession, datafixer, structuretemplatemanager, executor, chunkgenerator, j, k, flag2, worldloadlistener, null, () -> { // Paper - rewrite chunk system
        """);
        source.replace("ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, PrimaryLevelData, ResourceKey<Level>, LevelStem, ChunkProgressListener, boolean, long, List<CustomSpawner>, boolean, RandomSequences, org.bukkit.World.Environment, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider)/call randomState", """
                this.structureCheck = new StructureCheck(this.chunkSource.chunkScanner(), this.registryAccess(), minecraftserver.getStructureManager(), this.getTypeKey(), chunkgenerator, this.chunkSource.randomState(), this, chunkgenerator.getBiomeSource(), l, datafixer); // Paper - Fix missing CB diff
        """);
        source.insert("before ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, PrimaryLevelData, ResourceKey<Level>, LevelStem, ChunkProgressListener, boolean, long, List<CustomSpawner>, boolean, RandomSequences, org.bukkit.World.Environment, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider)/call addWorld", """
                // Paper start - rewrite chunk system
                this.moonrise$setEntityLookup(new ca.spottedleaf.moonrise.patches.chunk_system.level.entity.server.ServerEntityLookup((ServerLevel)(Object)this, ((ServerLevel)(Object)this).new EntityCallbacks()));
                this.chunkTaskScheduler = new ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkTaskScheduler((ServerLevel)(Object)this);
                this.entityDataController = new ca.spottedleaf.moonrise.patches.chunk_system.io.datacontroller.EntityDataController(
                    new ca.spottedleaf.moonrise.patches.chunk_system.io.datacontroller.EntityDataController.EntityRegionFileStorage(
                        new RegionStorageInfo(convertable_conversionsession.getLevelId(), resourcekey, "entities"),
                        convertable_conversionsession.getDimensionPath(resourcekey).resolve("entities"),
                        minecraftserver.forceSynchronousWrites()
                    ),
                    this.chunkTaskScheduler
                );
                this.poiDataController = new ca.spottedleaf.moonrise.patches.chunk_system.io.datacontroller.PoiDataController((ServerLevel)(Object)this, this.chunkTaskScheduler);
                this.chunkDataController = new ca.spottedleaf.moonrise.patches.chunk_system.io.datacontroller.ChunkDataController((ServerLevel)(Object)this, this.chunkTaskScheduler);
                // Paper end - rewrite chunk system
        """);
        source.replace("after ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, PrimaryLevelData, ResourceKey<Level>, LevelStem, ChunkProgressListener, boolean, long, List<CustomSpawner>, boolean, RandomSequences, org.bukkit.World.Environment, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider)", "before ServerLevel/setDragonFight(EndDragonFight)", """

            // Paper start
            @Override
            public boolean hasChunk(int chunkX, int chunkZ) {
                return this.getChunkSource().getChunkAtIfLoadedImmediately(chunkX, chunkZ) != null;
            }
            // Paper end

            /** @deprecated */
        """);
        source.replace("before ServerLevel/setWeatherParameters(int, int, boolean, boolean)/use raining", "tail ServerLevel/setWeatherParameters(int, int, boolean, boolean)", """
                this.serverLevelData.setRaining(raining, org.bukkit.event.weather.WeatherChangeEvent.Cause.COMMAND); // Paper - Add cause to Weather/ThunderChangeEvents
                this.serverLevelData.setThundering(thundering, org.bukkit.event.weather.ThunderChangeEvent.Cause.COMMAND); // Paper - Add cause to Weather/ThunderChangeEvents
        """);
        source.replace("before ServerLevel/tick(BooleanSupplier)/use this [17/43]", "before ServerLevel/tick(BooleanSupplier)/call isDebug", "");
        source.replace("ServerLevel/tick(BooleanSupplier)/access blockTicks", """
                    this.blockTicks.tick(j, paperConfig().environment.maxBlockTicks, this::tickBlock); // Paper - configurable max block ticks
        """);
        source.replace("ServerLevel/tick(BooleanSupplier)/access fluidTicks", """
                    this.fluidTicks.tick(j, paperConfig().environment.maxFluidTicks, this::tickFluid); // Paper - configurable max fluid ticks
        """);
        source.replace("ServerLevel/tick(BooleanSupplier)/use this [22/43]", "");
        source.replace("head ServerLevel/tick(BooleanSupplier)/block [11/20]", "before ServerLevel/tick(BooleanSupplier)/call runBlockEvents", "");
        source.replace("after ServerLevel/tick(BooleanSupplier)/call runBlockEvents", "tail ServerLevel/tick(BooleanSupplier)/block [11/20]", "");
        source.replace("ServerLevel/tick(BooleanSupplier)/flag1", """
                boolean flag1 = !paperConfig().unsupportedSettings.disableWorldTickingWhenEmpty || !this.players.isEmpty() || !this.getForcedChunks().isEmpty(); // CraftBukkit - this prevents entity cleanup, other issues on servers with no players // Paper - restore this
        """);
        source.replace("ServerLevel/tick(BooleanSupplier)/use this [32/43]", "");
        source.replace("after ServerLevel/tick(BooleanSupplier)/use org", "before ServerLevel/tick(BooleanSupplier)/entity", "");
        source.replace("ServerLevel/tick(BooleanSupplier)/call toLong", """
                                if (true) { // Paper - rewrite chunk system
        """);
        source.replace("after ServerLevel/tick(BooleanSupplier)/call forEach", "after ServerLevel/tick(BooleanSupplier)/use this [41/43]", "");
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
        source.replace("ServerLevel/tickChunk(LevelChunk, int)/use flag", """
                if (!this.paperConfig().environment.disableThunder && flag && this.isThundering() && this.spigotConfig.thunderChance > 0 && simpleRandom.nextInt(this.spigotConfig.thunderChance) == 0) { // Spigot // Paper - Option to disable thunder // Paper - optimise random ticking
        """);
        source.replace("ServerLevel/tickChunk(LevelChunk, int)/flag1", """
                        boolean flag1 = this.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING) && this.random.nextDouble() < (double) difficultydamagescaler.getEffectiveDifficulty() * this.paperConfig().entities.spawning.skeletonHorseThunderSpawnChance.or(0.01D) && !this.getBlockState(blockposition.below()).is(Blocks.LIGHTNING_ROD); // Paper - Configurable spawn chances for skeleton horses
        """);
        source.insert("before ServerLevel/tickChunk(LevelChunk, int)/l", """
                if (!this.paperConfig().environment.disableIceAndSnow) { // Paper - Option to disable ice and snow
        """);
        source.replace("after ServerLevel/tickChunk(LevelChunk, int)/l", "before ServerLevel/tickChunk(LevelChunk, int)/call tickPrecipitation", """
                    if (simpleRandom.nextInt(48) == 0) { // Paper - optimise random ticking
        """);
        source.insert("after ServerLevel/tickChunk(LevelChunk, int)/block [7/14]", """
                } // Paper - Option to disable ice and snow
        """);
        source.replace("before ServerLevel/tickChunk(LevelChunk, int)/array_type", "tail ServerLevel/tickChunk(LevelChunk, int)/block [9/14]", """
                    this.optimiseRandomTick(chunk, randomTickSpeed); // Paper - optimise random ticking
        """);
        source.insert("head ServerLevel/findLightningTargetAround(BlockPos)", """
                // Paper start - Add methods to find targets for lightning strikes
                return this.findLightningTargetAround(pos, false);
            }
            public BlockPos findLightningTargetAround(BlockPos pos, boolean returnNullWhenNoTarget) {
                // Paper end - Add methods to find targets for lightning strikes
        """);
        source.replace("ServerLevel/findLightningTargetAround(BlockPos)/call isAlive", """
                        return entityliving != null && entityliving.isAlive() && this.canSeeSky(entityliving.blockPosition()) && !entityliving.isSpectator(); // Paper - Fix lightning being able to hit spectators (MC-262422)
        """);
        source.insert("before ServerLevel/findLightningTargetAround(BlockPos)/minus", """
                        if (returnNullWhenNoTarget) return null; // Paper - Add methods to find targets for lightning strikes
        """);
        source.replace("before ServerLevel/advanceWeatherCycle()/call setThundering", "after ServerLevel/advanceWeatherCycle()/call setRaining", """
                        this.serverLevelData.setThundering(flag1, org.bukkit.event.weather.ThunderChangeEvent.Cause.NATURAL); // Paper - Add cause to Weather/ThunderChangeEvents
                        this.serverLevelData.setRaining(flag2, org.bukkit.event.weather.WeatherChangeEvent.Cause.NATURAL); // Paper - Add cause to Weather/ThunderChangeEvents
        """);
        source.replace("ServerLevel/resetWeatherCycle()/call setRaining", """
                this.serverLevelData.setRaining(false, org.bukkit.event.weather.WeatherChangeEvent.Cause.SLEEP); // Paper - Add cause to Weather/ThunderChangeEvents
        """);
        source.replace("ServerLevel/resetWeatherCycle()/call setThundering", """
                this.serverLevelData.setThundering(false, org.bukkit.event.weather.ThunderChangeEvent.Cause.SLEEP); // Paper - Add cause to Weather/ThunderChangeEvents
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
        """);
        source.insert("tail ServerLevel/tickBlock(BlockPos, Block)", """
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
        source.replace("before ServerLevel/tickNonPassenger(Entity)/if", "after ServerLevel/tickNonPassenger(Entity)/use org", """
                /*if (!org.spigotmc.ActivationRange.checkIfActive(entity)) { // Paper - comment out EAR 2
        """);
        source.replace("tail ServerLevel/tickNonPassenger(Entity)/block [2/4]", "after ServerLevel/tickNonPassenger(Entity)/if", """
                }*/ // Paper - comment out EAR 2
        """);
        source.replace("ServerLevel/tickNonPassenger(Entity)/call startTiming", "");
        source.insert("before ServerLevel/tickNonPassenger(Entity)/call tick", """
                final boolean isActive = org.spigotmc.ActivationRange.checkIfActive(entity); // Paper - EAR 2
                if (isActive) { // Paper - EAR 2
        """);
        source.insert("before ServerLevel/tickNonPassenger(Entity)/call pop", """
                } else { entity.inactiveTick(); } // Paper - EAR 2
        """);
        source.replace("ServerLevel/tickNonPassenger(Entity)/use this", """
                    this.tickPassenger(entity, entity1, isActive); // Paper - EAR 2
        """);
        source.replace("ServerLevel/tickNonPassenger(Entity)/call stopTiming", "");
        source.insert("tail ServerLevel/tickNonPassenger(Entity)", """
                // Paper start - log detailed entity tick information
                } finally {
                    if (currentlyTickingEntity.get() == entity) {
                        currentlyTickingEntity.lazySet(null);
                    }
                }
                // Paper end - log detailed entity tick information
        """);
        source.replace("before ServerLevel/tickPassenger(Entity, Entity)", "after ServerLevel/tickPassenger(Entity, Entity)/vehicle", """
            private void tickPassenger(Entity vehicle, Entity passenger, boolean isActive) { // Paper - EAR 2
        """);
        source.insert("before ServerLevel/tickPassenger(Entity, Entity)/call rideTick", """
                        // Paper start - EAR 2
                        if (isActive) {
        """);
        source.insert("before ServerLevel/tickPassenger(Entity, Entity)/call pop", """
                        } else {
                        passenger.setDeltaMovement(Vec3.ZERO);
                        passenger.inactiveTick();
                        // copied from inside of if (isPassenger()) of passengerTick, but that ifPassenger is unnecessary
                        vehicle.positionRider(passenger);
                        }
                        // Paper end - EAR 2
        """);
        source.replace("ServerLevel/tickPassenger(Entity, Entity)/use entity2", """
                            this.tickPassenger(passenger, entity2, isActive); // Paper - EAR 2
        """);
        source.insert("before ServerLevel/save(ProgressListener, boolean, boolean)", """
            // Paper start - Incremental chunk and player saving
            public void saveIncrementally(boolean doFull) {
                ServerChunkCache chunkproviderserver = this.getChunkSource();

                if (doFull) {
                    org.bukkit.Bukkit.getPluginManager().callEvent(new org.bukkit.event.world.WorldSaveEvent(getWorld()));
                }

                if (doFull) {
                    this.saveLevelData(true);
                }
                // chunk autosave is already called by the ChunkSystem during unload processing (ChunkMap#processUnloads)
                // Copied from save()
                // CraftBukkit start - moved from MinecraftServer.saveChunks
                if (doFull) { // Paper
                    ServerLevel worldserver1 = this;
                    this.serverLevelData.setWorldBorder(worldserver1.getWorldBorder().createSettings());
                    this.serverLevelData.setCustomBossEvents(this.server.getCustomBossEvents().save(this.registryAccess()));
                    this.convertable.saveDataTag(this.server.registryAccess(), this.serverLevelData, this.server.getPlayerList().getSingleplayerData());
                }
                // CraftBukkit end
            }
            // Paper end - Incremental chunk and player saving

        """);
        source.insert("head ServerLevel/save(ProgressListener, boolean, boolean)", """
                // Paper start - add close param
                this.save(progressListener, flush, savingDisabled, false);
            }
            public void save(@Nullable ProgressListener progressListener, boolean flush, boolean savingDisabled, boolean close) {
                // Paper end - add close param
        """);
        source.replace("before ServerLevel/save(ProgressListener, boolean, boolean)/use chunkproviderserver", "after ServerLevel/save(ProgressListener, boolean, boolean)/if [4/4]", """
                    if (!close) { chunkproviderserver.save(flush); } // Paper - add close param
                    // Paper - rewrite chunk system
        """);
        source.insert("after ServerLevel/save(ProgressListener, boolean, boolean)/if [1/4]", """
                // Paper start - add close param
                if (close) {
                    try {
                        chunkproviderserver.close(!savingDisabled);
                    } catch (IOException never) {
                        throw new RuntimeException(never);
                    }
                }
                // Paper end - add close param
        """);
        source.replace("before ServerLevel/addPlayer(ServerPlayer)/call addNewEntity", "tail ServerLevel/addPlayer(ServerPlayer)", """
                this.moonrise$getEntityLookup().addNewEntity(player); // Paper - rewrite chunk system
        """);
        source.insert("before ServerLevel/addEntity(Entity, CreatureSpawnEvent.SpawnReason)/call isRemoved", """
                entity.generation = false; // Paper - Don't fire sync event during generation; Reset flag if it was added during a ServerLevel generation process
                // Paper start - extra debug info
                if (entity.valid) {
                    MinecraftServer.LOGGER.error("Attempted Double World add on {}", entity, new Throwable());
                    return true;
                }
                // Paper end - extra debug info
                if (entity.spawnReason == null) entity.spawnReason = spawnReason; // Paper - Entity#getEntitySpawnReason
        """);
        source.insert("head ServerLevel/addEntity(Entity, CreatureSpawnEvent.SpawnReason)/block [3/4]", """
                    if (entity instanceof net.minecraft.world.entity.item.ItemEntity itemEntity && itemEntity.getItem().isEmpty()) return false; // Paper - Prevent empty items from being added
                    // Paper start - capture all item additions to the world
                    if (captureDrops != null && entity instanceof net.minecraft.world.entity.item.ItemEntity) {
                        captureDrops.add((net.minecraft.world.entity.item.ItemEntity) entity);
                        return true;
                    }
                    // Paper end - capture all item additions to the world
        """);
        source.replace("ServerLevel/addEntity(Entity, CreatureSpawnEvent.SpawnReason)/call addNewEntity", """
                    return this.moonrise$getEntityLookup().addNewEntity(entity); // Paper - rewrite chunk system
        """);
        source.replace("before ServerLevel/tryAddFreshEntityWithPassengers(Entity, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason)/stream", "after ServerLevel/tryAddFreshEntityWithPassengers(Entity, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason)/use stream", """
                if (entity.getSelfAndPassengers().map(Entity::getUUID).anyMatch(this.moonrise$getEntityLookup()::hasEntity)) { // Paper - rewrite chunk system
        """);
        source.insert("before ServerLevel/unload(LevelChunk)/h", """
                        // Paper start - this area looks like it can load chunks, change the behavior
                        // chests for example can apply physics to the world
                        // so instead we just change the active container and call the event
        """);
        source.replace("ServerLevel/unload(LevelChunk)/use h", """
                            ((org.bukkit.craftbukkit.entity.CraftHumanEntity) h).getHandle().closeUnloadedInventory(org.bukkit.event.inventory.InventoryCloseEvent.Reason.UNLOADED); // Paper - Inventory close reason
        """);
        source.insert("tail ServerLevel/unload(LevelChunk)/block [3/4]", """
                        // Paper end - this area looks like it can load chunks, change the behavior
        """);
        source.insert("before ServerLevel/destroyBlockProgress(int, BlockPos, int)/while_loop", """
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
        source.replace("head ServerLevel/levelEvent(Player, int, BlockPos, int)/block", "tail ServerLevel/levelEvent(Player, int, BlockPos, int)", """
                this.server.getPlayerList().broadcast(player, (double) pos.getX(), (double) pos.getY(), (double) pos.getZ(), 64.0D, this.dimension(), new ClientboundLevelEventPacket(eventId, pos, data, false)); // Paper - diff on change (the 64.0 distance is used as defaults for sound ranges in spigot config for ender dragon, end portal and wither)
        """);
        source.insert("head ServerLevel/gameEvent(Holder<GameEvent>, Vec3, GameEvent.Context)/block", """
                // Paper start - Prevent GameEvents being fired from unloaded chunks
                if (this.getChunkIfLoadedImmediately((Mth.floor(emitterPos.x) >> 4), (Mth.floor(emitterPos.z) >> 4)) == null) {
                    return;
                }
                // Paper end - Prevent GameEvents being fired from unloaded chunks
        """);
        source.insert("before ServerLevel/sendBlockUpdated(BlockPos, BlockState, BlockState, int)/voxelshape", """
                if (this.paperConfig().misc.updatePathfindingOnBlockUpdate) { // Paper - option to disable pathfinding updates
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
        source.insert("head ServerLevel/explode0(Entity, DamageSource, ExplosionDamageCalculator, double, double, double, float, boolean, Level.ExplosionInteraction, ParticleOptions, ParticleOptions, Holder<SoundEvent>)", """
            // Paper start - Allow explosions to damage source
                return this.explode0(entity, damagesource, explosiondamagecalculator, d0, d1, d2, f, flag, world_a, particleparam, particleparam1, holder, null);
            }
            public ServerExplosion explode0(@Nullable Entity entity, @Nullable DamageSource damagesource, @Nullable ExplosionDamageCalculator explosiondamagecalculator, double d0, double d1, double d2, float f, boolean flag, Level.ExplosionInteraction world_a, ParticleOptions particleparam, ParticleOptions particleparam1, Holder<SoundEvent> holder, java.util.function.Consumer<ServerExplosion> configurator) {
            // Paper end - Allow explosions to damage source
        """);
        source.insert("after ServerLevel/explode0(Entity, DamageSource, ExplosionDamageCalculator, double, double, double, float, boolean, Level.ExplosionInteraction, ParticleOptions, ParticleOptions, Holder<SoundEvent>)/use f", """
                if (configurator != null) configurator.accept(serverexplosion);// Paper - Allow explosions to damage source
        """);
        source.insert("head ServerLevel/sendParticles(ServerPlayer, T, double, double, double, int, double, double, double, double, boolean)", """
                // Paper start - Particle API
                return sendParticles(players, sender, t0, d0, d1, d2, i, d3, d4, d5, d6, force);
            }
            public <T extends ParticleOptions> int sendParticles(List<ServerPlayer> receivers, @Nullable ServerPlayer sender, T t0, double d0, double d1, double d2, int i, double d3, double d4, double d5, double d6, boolean force) {
                // Paper end - Particle API
        """);
        source.replace("before ServerLevel/sendParticles(ServerPlayer, T, double, double, double, int, double, double, double, double, boolean)/k", "after ServerLevel/sendParticles(ServerPlayer, T, double, double, double, int, double, double, double, double, boolean)/call get", """
                for (Player entityhuman : receivers) { // Paper - Particle API
                    ServerPlayer entityplayer = (ServerPlayer) entityhuman; // Paper - Particle API
        """);
        source.replace("after ServerLevel/getMapData(MapId)/id", "after ServerLevel/getMapData(MapId)/access id", """
                // Paper start - Call missing map initialize event and set id
                final DimensionDataStorage storage = this.getServer().overworld().getDataStorage();

                final Optional<net.minecraft.world.level.saveddata.SavedData> cacheEntry = storage.cache.get(id.key());
                if (cacheEntry == null) { // Cache did not contain, try to load and may init
                    final MapItemSavedData worldmap = storage.get(MapItemSavedData.factory(), id.key()); // get populates the cache
                    if (worldmap != null) { // map was read, init it and return
                        worldmap.id = id;
                        new MapInitializeEvent(worldmap.mapView).callEvent();
                        return worldmap;
                    }

                    return null; // Map does not exist, reading failed.
        """);
        source.replace("before ServerLevel/getMapData(MapId)/return", "tail ServerLevel/getMapData(MapId)", """

                // Cache entry exists, update it with the id ref and return.
                if (cacheEntry.orElse(null) instanceof final MapItemSavedData mapItemSavedData) {
                    mapItemSavedData.id = id;
                    return mapItemSavedData;
                }

                return null;
                // Paper end - Call missing map initialize event and set id
        """);
        source.insert("before ServerLevel/setDefaultSpawnPos(BlockPos, float)/call setSpawn", """
                    org.bukkit.Location prevSpawnLoc = this.getWorld().getSpawnLocation(); // Paper - Call SpawnChangeEvent
        """);
        source.insert("before ServerLevel/setDefaultSpawnPos(BlockPos, float)/call getServer", """
                    new org.bukkit.event.world.SpawnChangeEvent(this.getWorld(), prevSpawnLoc).callEvent(); // Paper - Call SpawnChangeEvent
        """);
        source.replace("ServerLevel/setDefaultSpawnPos(BlockPos, float)/call removeRegionTicket", """
                    // Paper start - allow disabling gamerule limits
                    for (ChunkPos chunkPos : io.papermc.paper.util.MCUtil.getSpiralOutChunks(blockposition1, this.lastSpawnChunkRadius - 2)) {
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
                            if (optional.isEmpty() && this.getPoiManager().exists(blockposition1, poiType -> true)) {
                                this.getPoiManager().remove(blockposition1);
                            }
                            // Paper end - Remove stale POIs
        """);
        source.replace("ServerLevel/saveDebugReport(Path)/call gatherStats", """
                    bufferedwriter.write(String.format(Locale.ROOT, "entities: %s\\n", this.moonrise$getEntityLookup().getDebugInfo())); // Paper - rewrite chunk system
        """);
        source.replace("ServerLevel/saveDebugReport(Path)/call dumpChunks", """
                    //playerchunkmap.dumpChunks(bufferedwriter2); // Paper - rewrite chunk system
        """);
        source.replace("ServerLevel/saveDebugReport(Path)/call dumpSections", """
                    //this.entityManager.dumpSections(bufferedwriter3); // Paper - rewrite chunk system
        """);
        source.replace("ServerLevel/getWatchdogStats()/entity", """
                return String.format(Locale.ROOT, "players: %s, entities: %s [%s], block_entities: %d [%s], block_ticks: %d, fluid_ticks: %d, chunk_source: %s", this.players.size(), this.moonrise$getEntityLookup().getDebugInfo(), ServerLevel.getTypeCount(this.moonrise$getEntityLookup().getAll(), (entity) -> { // Paper - rewrite chunk system
        """);
        source.replace("before ServerLevel/getEntities()/return", "tail ServerLevel/getEntities()", """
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
        source.replace("before ServerLevel/gatherChunkSourceStats()/plus", "tail ServerLevel/gatherChunkSourceStats()", """
                return "Chunks[S] W: " + s + " E: " + this.moonrise$getEntityLookup().getDebugInfo(); // Paper - rewrite chunk system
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
                final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder chunkHolder = this.moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(ca.spottedleaf.moonrise.common.util.CoordinateUtils.getChunkKey(pos));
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
                    return String.valueOf(this.moonrise$getEntityLookup().getEntityCount()); // Paper - rewrite chunk system
        """);
        source.insert("before ServerLevel/EntityCallbacks", """
            // Paper start - optimize redstone (Alternate Current)
            @Override
            public alternate.current.wire.WireHandler getWireHandler() {
                return wireHandler;
            }
            // Paper end - optimize redstone (Alternate Current)

        """);
        source.insert("head ServerLevel/EntityCallbacks/onTickingStart(Entity)", """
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
                    // ServerLevel.this.getChunkSource().addEntity(entity); // Paper - ignore and warn about illegal addEntity calls instead of crashing server; moved down below valid=true
        """);
        source.replace("ServerLevel/EntityCallbacks/onTrackingStart(Entity)/access isUpdatingNavigations", """
                        if (false && ServerLevel.this.isUpdatingNavigations) { // Paper - Remove unnecessary onTrackingStart during navigation warning
        """);
        source.insert("tail ServerLevel/EntityCallbacks/onTrackingStart(Entity)", """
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
        source.insert("head ServerLevel/EntityCallbacks/onTrackingEnd(Entity)/block [7/16]", """
                                            map.decorations.remove(entity.getName().getString()); // Paper
        """);
        source.insert("before ServerLevel/EntityCallbacks/onTrackingEnd(Entity)/h", """
                        // Paper start - Fix merchant inventory not closing on entity removal
                        if (entity.getBukkitEntity() instanceof org.bukkit.inventory.Merchant merchant && merchant.getTrader() != null) {
                            merchant.getTrader().closeInventory(org.bukkit.event.inventory.InventoryCloseEvent.Reason.UNLOADED);
                        }
                        // Paper end - Fix merchant inventory not closing on entity removal
        """);
        source.replace("ServerLevel/EntityCallbacks/onTrackingEnd(Entity)/use h", """
                            h.closeInventory(org.bukkit.event.inventory.InventoryCloseEvent.Reason.UNLOADED); // Paper - Inventory close reason
        """);
        source.replace("ServerLevel/EntityCallbacks/onTrackingEnd(Entity)/access isUpdatingNavigations", """
                        if (false && ServerLevel.this.isUpdatingNavigations) { // Paper - Remove unnecessary onTrackingStart during navigation warning
        """);
        source.replace("ServerLevel/EntityCallbacks/onTrackingEnd(Entity)/player", """
                        for (ServerPlayer player : ServerLevel.this.server.getPlayerList().players) { // Paper - call onEntityRemove for all online players
        """);
        source.insert("tail ServerLevel/EntityCallbacks/onTrackingEnd(Entity)", """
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
        """);
    }
}
