package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerLevel implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access Lists", """
        import co.aikar.timings.TimingHistory; // Paper
        """);
        source.replace("after access WeatherType", "after access SpigotTimings", "");
        source.replace("before ServerLevel", "head ServerLevel", """
        public class ServerLevel extends Level implements WorldGenLevel, ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel, ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemLevelReader { // Paper - rewrite chunk system
        """);
        source.replace("after ServerLevel/entityTickList", "after ServerLevel/entityManager", """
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

            public final void loadChunksForMoveAsync(AABB axisalignedbb, ca.spottedleaf.concurrentutil.executor.standard.PrioritisedExecutor.Priority priority,
                                                     java.util.function.Consumer<List<net.minecraft.world.level.chunk.ChunkAccess>> onLoad) {
                // Paper - rewrite chunk system
                int minBlockX = Mth.floor(axisalignedbb.minX - 1.0E-7D) - 3;
                int maxBlockX = Mth.floor(axisalignedbb.maxX + 1.0E-7D) + 3;

                int minBlockZ = Mth.floor(axisalignedbb.minZ - 1.0E-7D) - 3;
                int maxBlockZ = Mth.floor(axisalignedbb.maxZ + 1.0E-7D) + 3;

                int minChunkX = minBlockX >> 4;
                int maxChunkX = maxBlockX >> 4;

                int minChunkZ = minBlockZ >> 4;
                int maxChunkZ = maxBlockZ >> 4;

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
            private boolean markedClosing;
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
            public final ca.spottedleaf.moonrise.patches.chunk_system.io.RegionFileIOThread.ChunkDataController moonrise$getChunkDataController() {
                return this.chunkDataController;
            }

            @Override
            public final ca.spottedleaf.moonrise.patches.chunk_system.io.RegionFileIOThread.ChunkDataController moonrise$getPoiChunkDataController() {
                return this.poiDataController;
            }

            @Override
            public final ca.spottedleaf.moonrise.patches.chunk_system.io.RegionFileIOThread.ChunkDataController moonrise$getEntityChunkDataController() {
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
                                                       final ca.spottedleaf.concurrentutil.executor.standard.PrioritisedExecutor.Priority priority,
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
                                                       final net.minecraft.world.level.chunk.status.ChunkStatus chunkStatus, final ca.spottedleaf.concurrentutil.executor.standard.PrioritisedExecutor.Priority priority,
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
                                                       final ca.spottedleaf.concurrentutil.executor.standard.PrioritisedExecutor.Priority priority,
                                                       final java.util.function.Consumer<java.util.List<net.minecraft.world.level.chunk.ChunkAccess>> onLoad) {
                this.moonrise$loadChunksAsync(minChunkX, maxChunkX, minChunkZ, maxChunkZ, net.minecraft.world.level.chunk.status.ChunkStatus.FULL, priority, onLoad);
            }

            @Override
            public final void moonrise$loadChunksAsync(final int minChunkX, final int maxChunkX, final int minChunkZ, final int maxChunkZ,
                                                       final net.minecraft.world.level.chunk.status.ChunkStatus chunkStatus, final ca.spottedleaf.concurrentutil.executor.standard.PrioritisedExecutor.Priority priority,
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
            // Paper end - rewrite chunk system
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
        source.replace("ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, PrimaryLevelData, ResourceKey<Level>, LevelStem, ChunkProgressListener, boolean, long, List<CustomSpawner>, boolean, RandomSequences, org.bukkit.World.Environment, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider)/call type", """
                super(iworlddataserver, resourcekey, minecraftserver.registryAccess(), worlddimension.type(), minecraftserver::getProfiler, false, flag, i, minecraftserver.getMaxChainedNeighborUpdates(), gen, biomeProvider, env, spigotConfig -> minecraftserver.paperConfigurations.createWorldConfig(io.papermc.paper.configuration.PaperConfigurations.createWorldContextMap(convertable_conversionsession.levelDirectory.path(), iworlddataserver.getLevelName(), resourcekey.location(), spigotConfig, minecraftserver.registryAccess(), iworlddataserver.getGameRules())), executor); // Paper - create paper world configs; Async-Anti-Xray: Pass executor
        """);
        source.replace("before ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, PrimaryLevelData, ResourceKey<Level>, LevelStem, ChunkProgressListener, boolean, long, List<CustomSpawner>, boolean, RandomSequences, org.bukkit.World.Environment, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider)/worldChunkManager", "before ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, PrimaryLevelData, ResourceKey<Level>, LevelStem, ChunkProgressListener, boolean, long, List<CustomSpawner>, boolean, RandomSequences, org.bukkit.World.Environment, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider)/cga", """
                    BiomeSource worldChunkManager = new CustomWorldChunkManager(this.getWorld(), biomeProvider, this.server.registryAccess().registryOrThrow(Registries.BIOME), chunkgenerator.getBiomeSource()); // Paper - add vanillaBiomeProvider
        """);
        source.replace("before ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, PrimaryLevelData, ResourceKey<Level>, LevelStem, ChunkProgressListener, boolean, long, List<CustomSpawner>, boolean, RandomSequences, org.bukkit.World.Environment, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider)/new ServerLevel.EntityCallbacks", "before ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, PrimaryLevelData, ResourceKey<Level>, LevelStem, ChunkProgressListener, boolean, long, List<CustomSpawner>, boolean, RandomSequences, org.bukkit.World.Environment, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider)/structuretemplatemanager", """
                // Paper - rewrite chunk system
        """);
        source.replace("after ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, PrimaryLevelData, ResourceKey<Level>, LevelStem, ChunkProgressListener, boolean, long, List<CustomSpawner>, boolean, RandomSequences, org.bukkit.World.Environment, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider)/k", "after ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, PrimaryLevelData, ResourceKey<Level>, LevelStem, ChunkProgressListener, boolean, long, List<CustomSpawner>, boolean, RandomSequences, org.bukkit.World.Environment, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider)/persistententitysectionmanager", """
                // Paper - rewrite chunk system
        """);
        source.replace("before ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, PrimaryLevelData, ResourceKey<Level>, LevelStem, ChunkProgressListener, boolean, long, List<CustomSpawner>, boolean, RandomSequences, org.bukkit.World.Environment, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider)/call requireNonNull", "before ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, PrimaryLevelData, ResourceKey<Level>, LevelStem, ChunkProgressListener, boolean, long, List<CustomSpawner>, boolean, RandomSequences, org.bukkit.World.Environment, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider)/call overworld", """
                this.chunkSource = new ServerChunkCache(this, convertable_conversionsession, datafixer, structuretemplatemanager, executor, chunkgenerator, j, k, flag2, worldloadlistener, null, () -> { // Paper - rewrite chunk system
        """);
        source.replace("ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, PrimaryLevelData, ResourceKey<Level>, LevelStem, ChunkProgressListener, boolean, long, List<CustomSpawner>, boolean, RandomSequences, org.bukkit.World.Environment, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider)/call randomState", """
                this.structureCheck = new StructureCheck(this.chunkSource.chunkScanner(), this.registryAccess(), minecraftserver.getStructureManager(), this.getTypeKey(), chunkgenerator, this.chunkSource.randomState(), this, chunkgenerator.getBiomeSource(), l, datafixer); // Paper - Fix missing CB diff
        """);
        source.insert("before ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, PrimaryLevelData, ResourceKey<Level>, LevelStem, ChunkProgressListener, boolean, long, List<CustomSpawner>, boolean, RandomSequences, org.bukkit.World.Environment, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider)/call addWorld", """
                // Paper start - rewrite chunk system
                this.entityDataController = new ca.spottedleaf.moonrise.patches.chunk_system.io.datacontroller.EntityDataController(
                    new ca.spottedleaf.moonrise.patches.chunk_system.io.datacontroller.EntityDataController.EntityRegionFileStorage(
                        new RegionStorageInfo(convertable_conversionsession.getLevelId(), resourcekey, "entities"),
                        convertable_conversionsession.getDimensionPath(resourcekey).resolve("entities"),
                        minecraftserver.forceSynchronousWrites()
                    )
                );
                this.poiDataController = new ca.spottedleaf.moonrise.patches.chunk_system.io.datacontroller.PoiDataController((ServerLevel)(Object)this);
                this.chunkDataController = new ca.spottedleaf.moonrise.patches.chunk_system.io.datacontroller.ChunkDataController((ServerLevel)(Object)this);
                this.moonrise$setEntityLookup(new ca.spottedleaf.moonrise.patches.chunk_system.level.entity.server.ServerEntityLookup((ServerLevel)(Object)this, ((ServerLevel)(Object)this).new EntityCallbacks()));
                this.chunkTaskScheduler = new ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkTaskScheduler((ServerLevel)(Object)this, ca.spottedleaf.moonrise.common.util.MoonriseCommon.WORKER_POOL);
                // Paper end - rewrite chunk system
        """);
        source.insert("after ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, PrimaryLevelData, ResourceKey<Level>, LevelStem, ChunkProgressListener, boolean, long, List<CustomSpawner>, boolean, RandomSequences, org.bukkit.World.Environment, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider)", """

            // Paper start
            @Override
            public boolean hasChunk(int chunkX, int chunkZ) {
                return this.getChunkSource().getChunkAtIfLoadedImmediately(chunkX, chunkZ) != null;
            }
            // Paper end
        """);
        source.replace("before ServerLevel/setWeatherParameters(int, int, boolean, boolean)/call setRaining", "tail ServerLevel/setWeatherParameters(int, int, boolean, boolean)", """
                this.serverLevelData.setRaining(raining, org.bukkit.event.weather.WeatherChangeEvent.Cause.COMMAND); // Paper - Add cause to Weather/ThunderChangeEvents
                this.serverLevelData.setThundering(thundering, org.bukkit.event.weather.ThunderChangeEvent.Cause.COMMAND); // Paper - Add cause to Weather/ThunderChangeEvents
        """);
        source.replace("after ServerLevel/tick(BooleanSupplier)/call popPush [2/6]", "before ServerLevel/tick(BooleanSupplier)/call isDebug", """
                this.timings.scheduledBlocks.startTiming(); // Paper
        """);
        source.replace("ServerLevel/tick(BooleanSupplier)/access blockTicks", """
                    this.blockTicks.tick(j, paperConfig().environment.maxBlockTicks, this::tickBlock); // Paper - configurable max block ticks
        """);
        source.replace("ServerLevel/tick(BooleanSupplier)/access fluidTicks", """
                    this.fluidTicks.tick(j, paperConfig().environment.maxFluidTicks, this::tickFluid); // Paper - configurable max fluid ticks
        """);
        source.replace("after ServerLevel/tick(BooleanSupplier)/if [8/18]", "after ServerLevel/tick(BooleanSupplier)/call stopTiming [1/4]", """
                this.timings.scheduledBlocks.stopTiming(); // Paper
        """);
        source.insert("before ServerLevel/tick(BooleanSupplier)/access raids", """
                    this.timings.raids.startTiming(); // Paper - timings
        """);
        source.insert("after ServerLevel/tick(BooleanSupplier)/access raids", """
                    this.timings.raids.stopTiming(); // Paper - timings
        """);
        source.insert("before ServerLevel/tick(BooleanSupplier)/call getChunkSource", """
                this.timings.chunkProviderTick.startTiming(); // Paper - timings
        """);
        source.insert("after ServerLevel/tick(BooleanSupplier)/call getChunkSource", """
                this.timings.chunkProviderTick.stopTiming(); // Paper - timings
        """);
        source.replace("ServerLevel/tick(BooleanSupplier)/flag1", """
                boolean flag1 = !paperConfig().unsupportedSettings.disableWorldTickingWhenEmpty || !this.players.isEmpty() || !this.getForcedChunks().isEmpty(); // CraftBukkit - this prevents entity cleanup, other issues on servers with no players // Paper - restore this
        """);
        source.replace("before ServerLevel/tick(BooleanSupplier)/call toLong", "before ServerLevel/tick(BooleanSupplier)/entity1", """
                                if (true || this.chunkSource.chunkMap.getDistanceManager().inEntityTickingRange(entity.chunkPosition().toLong())) { // Paper - rewrite chunk system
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
            private void optimiseRandomTick(final LevelChunk chunk, final int tickSpeed) {
                final LevelChunkSection[] sections = chunk.getSections();
                final int minSection = ca.spottedleaf.moonrise.common.util.WorldUtil.getMinSection((ServerLevel)(Object)this);
                final RandomSource random = this.random;
                final boolean tickFluids = false; // Paper - not configurable - MC-224294

                final ChunkPos cpos = chunk.getPos();
                final int offsetX = cpos.x << 4;
                final int offsetZ = cpos.z << 4;

                for (int sectionIndex = 0, sectionsLen = sections.length; sectionIndex < sectionsLen; sectionIndex++) {
                    final int offsetY = (sectionIndex + minSection) << 4;
                    final LevelChunkSection section = sections[sectionIndex];
                    final net.minecraft.world.level.chunk.PalettedContainer<net.minecraft.world.level.block.state.BlockState> states = section.states;
                    if (section == null || !section.isRandomlyTickingBlocks()) {
                        continue;
                    }

                    final ca.spottedleaf.moonrise.common.list.IBlockDataList tickList = ((ca.spottedleaf.moonrise.patches.block_counting.BlockCountingChunkSection)section).moonrise$getTickingBlockList();
                    if (tickList.size() == 0) {
                        continue;
                    }

                    for (int i = 0; i < tickSpeed; ++i) {
                        final int tickingBlocks = tickList.size();
                        final int index = random.nextInt() & ((16 * 16 * 16) - 1);

                        if (index >= tickingBlocks) {
                            // most of the time we fall here
                            continue;
                        }

                        final long raw = tickList.getRaw(index);
                        final int location = ca.spottedleaf.moonrise.common.list.IBlockDataList.getLocationFromRaw(raw);
                        final int randomX = (location & 15);
                        final int randomY = ((location >>> (4 + 4)) & 255);
                        final int randomZ = ((location >>> 4) & 15);
                        final BlockState state = states.get(randomX | (randomZ << 4) | (randomY << 8));

                        // do not use a mutable pos, as some random tick implementations store the input without calling immutable()!
                        final BlockPos pos = new BlockPos(randomX | offsetX, randomY | offsetY, randomZ | offsetZ);

                        state.randomTick((ServerLevel)(Object)this, pos, random);
                        if (tickFluids) {
                            final FluidState fluidState = state.getFluidState();
                            if (fluidState.isRandomlyTicking()) {
                                fluidState.randomTick((ServerLevel)(Object)this, pos, random);
                            }
                        }
                    }
                }

                return;
            }
            // Paper end - optimise random ticking

        """);
        source.replace("before ServerLevel/tickChunk(LevelChunk, int)/call isThundering", "before ServerLevel/tickChunk(LevelChunk, int)/blockposition", """
                if (!this.paperConfig().environment.disableThunder && flag && this.isThundering() && this.spigotConfig.thunderChance > 0 && this.random.nextInt(this.spigotConfig.thunderChance) == 0) { // Spigot // Paper - Option to disable thunder
        """);
        source.replace("ServerLevel/tickChunk(LevelChunk, int)/flag1", """
                        boolean flag1 = this.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING) && this.random.nextDouble() < (double) difficultydamagescaler.getEffectiveDifficulty() * this.paperConfig().entities.spawning.skeletonHorseThunderSpawnChance.or(0.01D) && !this.getBlockState(blockposition.below()).is(Blocks.LIGHTNING_ROD); // Paper - Configurable spawn chances for skeleton horses
        """);
        source.insert("before ServerLevel/tickChunk(LevelChunk, int)/l", """
                if (!this.paperConfig().environment.disableIceAndSnow) { // Paper - Option to disable ice and snow
        """);
        source.insert("after ServerLevel/tickChunk(LevelChunk, int)/block [7/14]", """
                } // Paper - Option to disable ice and snow
        """);
        source.insert("before ServerLevel/tickChunk(LevelChunk, int)/if [7/10]", """
                timings.chunkTicksBlocks.startTiming(); // Paper
        """);
        source.replace("before ServerLevel/tickChunk(LevelChunk, int)/array_type", "tail ServerLevel/tickChunk(LevelChunk, int)/block [9/14]", """
                    this.optimiseRandomTick(chunk, randomTickSpeed); // Paper - optimise random ticking
        """);
        source.insert("before ServerLevel/tickChunk(LevelChunk, int)/call pop [2/2]", """
                timings.chunkTicksBlocks.stopTiming(); // Paper
        """);
        source.insert("head ServerLevel/findLightningTargetAround(BlockPos)", """
                // Paper start - Add methods to find targets for lightning strikes
                return this.findLightningTargetAround(pos, false);
            }
            public BlockPos findLightningTargetAround(BlockPos pos, boolean returnNullWhenNoTarget) {
                // Paper end - Add methods to find targets for lightning strikes
        """);
        source.replace("after ServerLevel/findLightningTargetAround(BlockPos)/entityliving", "after ServerLevel/findLightningTargetAround(BlockPos)/not_equal_to", """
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
        """);
        source.insert("before ServerLevel/tickNonPassenger(Entity)", """
            // Paper start - log detailed entity tick information
            // TODO replace with varhandle
            static final java.util.concurrent.atomic.AtomicReference<Entity> currentlyTickingEntity = new java.util.concurrent.atomic.AtomicReference<>();

            public static List<Entity> getCurrentlyTickingEntities() {
                Entity ticking = currentlyTickingEntity.get();
                List<Entity> ret = java.util.Arrays.asList(ticking == null ? new Entity[0] : new Entity[] { ticking });

                return ret;
            }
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
                ++TimingHistory.entityTicks; // Paper - timings
        """);
        source.replace("before ServerLevel/tickNonPassenger(Entity)/if", "after ServerLevel/tickNonPassenger(Entity)/logical_complement", """
                co.aikar.timings.Timing timer; // Paper
                /*if (!org.spigotmc.ActivationRange.checkIfActive(entity)) { // Paper - comment out - EAR 2, reimplement below
        """);
        source.insert("after ServerLevel/tickNonPassenger(Entity)/postfix_increment", """
                    timer = entity.getType().inactiveTickTimer.startTiming(); try { // Paper - timings
        """);
        source.insert("after ServerLevel/tickNonPassenger(Entity)/call inactiveTick", """
                    } finally { timer.stopTiming(); } // Paper
        """);
        source.replace("tail ServerLevel/tickNonPassenger(Entity)/block [2/4]", "after ServerLevel/tickNonPassenger(Entity)/if", """
                }*/ // Paper - comment out EAR 2
        """);
        source.replace("ServerLevel/tickNonPassenger(Entity)/call startTiming", """
                // Paper start- timings
                final boolean isActive = org.spigotmc.ActivationRange.checkIfActive(entity);
                timer = isActive ? entity.getType().tickTimer.startTiming() : entity.getType().inactiveTickTimer.startTiming(); // Paper
                try {
                // Paper end - timings
        """);
        source.insert("before ServerLevel/tickNonPassenger(Entity)/call tick", """
                if (isActive) { // Paper - EAR 2
                    TimingHistory.activatedEntityTicks++;
        """);
        source.insert("before ServerLevel/tickNonPassenger(Entity)/call pop", """
                } else { entity.inactiveTick(); } // Paper - EAR 2
        """);
        source.insert("after ServerLevel/tickNonPassenger(Entity)/call pop", """
                } finally { timer.stopTiming(); } // Paper - timings
        """);
        source.replace("after ServerLevel/tickNonPassenger(Entity)/while_loop", "tail ServerLevel/tickNonPassenger(Entity)", """
                // } finally { timer.stopTiming(); } // Paper - timings - move up
                // Paper start - log detailed entity tick information
                } finally {
                    if (currentlyTickingEntity.get() == entity) {
                        currentlyTickingEntity.lazySet(null);
                    }
                }
                // Paper end - log detailed entity tick information
        """);
        source.insert("after ServerLevel/tickPassenger(Entity, Entity)/instance_of", """
                        // Paper - EAR 2
                        final boolean isActive = org.spigotmc.ActivationRange.checkIfActive(passenger);
                        co.aikar.timings.Timing timer = isActive ? passenger.getType().passengerTickTimer.startTiming() : passenger.getType().passengerInactiveTickTimer.startTiming(); // Paper
                        try {
                        // Paper end
        """);
        source.insert("after ServerLevel/tickPassenger(Entity, Entity)/string_literal", """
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
        source.insert("tail ServerLevel/tickPassenger(Entity, Entity)/block [3/6]", """
                    } finally { timer.stopTiming(); }// Paper - EAR2 timings
        """);
        source.insert("before ServerLevel/save(ProgressListener, boolean, boolean)", """
            // Paper start - Incremental chunk and player saving
            public void saveIncrementally(boolean doFull) {
                ServerChunkCache chunkproviderserver = this.getChunkSource();

                if (doFull) {
                    org.bukkit.Bukkit.getPluginManager().callEvent(new org.bukkit.event.world.WorldSaveEvent(getWorld()));
                }

                try (co.aikar.timings.Timing ignored = this.timings.worldSave.startTiming()) {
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
        source.insert("after ServerLevel/save(ProgressListener, boolean, boolean)/call getWorld", """
                    try (co.aikar.timings.Timing ignored = timings.worldSave.startTiming()) { // Paper
        """);
        source.replace("ServerLevel/save(ProgressListener, boolean, boolean)/call saveLevelData", """
                    this.saveLevelData(!close); // Paper - Write SavedData IO async
        """);
        source.replace("before ServerLevel/save(ProgressListener, boolean, boolean)/use chunkproviderserver", "after ServerLevel/save(ProgressListener, boolean, boolean)/if [4/4]", """
                        timings.worldSaveChunks.startTiming(); // Paper
                    if (!close) { chunkproviderserver.save(flush); } // Paper - add close param
                        timings.worldSaveChunks.stopTiming(); // Paper
                    }// Paper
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
        source.replace("before ServerLevel/saveLevelData()", "head ServerLevel/saveLevelData()", """
            private void saveLevelData(boolean async) { // Paper - Write SavedData IO async
        """);
        source.replace("before ServerLevel/saveLevelData()/call save", "tail ServerLevel/saveLevelData()", """
                this.getChunkSource().getDataStorage().save(async); // Paper - Write SavedData IO async
        """);
        source.replace("before ServerLevel/addPlayer(ServerPlayer)/call addNewEntity", "tail ServerLevel/addPlayer(ServerPlayer)", """
                this.moonrise$getEntityLookup().addNewEntity(player); // Paper - rewrite chunk system
        """);
        source.insert("after ServerLevel/addEntity(Entity, CreatureSpawnEvent.SpawnReason)/call catchOp", """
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
        source.replace("before ServerLevel/tryAddFreshEntityWithPassengers(Entity, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason)/stream", "after ServerLevel/tryAddFreshEntityWithPassengers(Entity, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason)/parenthesized", """
                if (entity.getSelfAndPassengers().map(Entity::getUUID).anyMatch(this.moonrise$getEntityLookup()::hasEntity)) { // Paper - rewrite chunk system
        """);
        source.insert("before ServerLevel/unload(LevelChunk)/h", """
                        // Paper start - this area looks like it can load chunks, change the behavior
                        // chests for example can apply physics to the world
                        // so instead we just change the active container and call the event
        """);
        source.replace("after ServerLevel/unload(LevelChunk)/h", "after ServerLevel/unload(LevelChunk)/call closeInventory", """
                            ((org.bukkit.craftbukkit.entity.CraftHumanEntity) h).getHandle().closeUnloadedInventory(org.bukkit.event.inventory.InventoryCloseEvent.Reason.UNLOADED); // Paper - Inventory close reason
        """);
        source.insert("tail ServerLevel/unload(LevelChunk)/block [3/4]", """
                        // Paper end - this area looks like it can load chunks, change the behavior
        """);
        source.replace("after ServerLevel/destroyBlockProgress(int, BlockPos, int)/assignment", "before ServerLevel/destroyBlockProgress(int, BlockPos, int)/while_loop", """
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
        source.replace("after ServerLevel/levelEvent(Player, int, BlockPos, int)/pos", "tail ServerLevel/levelEvent(Player, int, BlockPos, int)", """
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
        source.insert("after ServerLevel/updateNeighborsAt(BlockPos, Block)/pos", """
                if (captureBlockStates) { return; } // Paper - Cancel all physics during placement
        """);
        source.replace("head ServerLevel/explode(Entity, DamageSource, ExplosionDamageCalculator, double, double, double, float, boolean, Level.ExplosionInteraction, ParticleOptions, ParticleOptions, Holder<SoundEvent>)", "after ServerLevel/explode(Entity, DamageSource, ExplosionDamageCalculator, double, double, double, float, boolean, Level.ExplosionInteraction, ParticleOptions, ParticleOptions, Holder<SoundEvent>)/explosion", """
            // Paper start - Allow explosions to damage source
            public Explosion explode(@Nullable Entity entity, @Nullable DamageSource damageSource, @Nullable ExplosionDamageCalculator behavior, double x, double y, double z, float power, boolean createFire, Level.ExplosionInteraction explosionSourceType, ParticleOptions particle, ParticleOptions emitterParticle, Holder<SoundEvent> soundEvent, java.util.function.Consumer<Explosion> configurator) {
                Explosion explosion = this.explode(entity, damageSource, behavior, x, y, z, power, createFire, explosionSourceType, false, particle, emitterParticle, soundEvent, configurator);
            // Paper end - Allow explosions to damage source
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
        source.replace("after ServerLevel/getMapData(MapId)/id", "after ServerLevel/getMapData(MapId)/assignment", """
                // Paper start - Call missing map initialize event and set id
                final DimensionDataStorage storage = this.getServer().overworld().getDataStorage();

                final net.minecraft.world.level.saveddata.SavedData existing = storage.cache.get(id.key());
                if (existing == null && !storage.cache.containsKey(id.key())) {
                    final MapItemSavedData worldmap = (MapItemSavedData) this.getServer().overworld().getDataStorage().get(MapItemSavedData.factory(), id.key());
                    storage.cache.put(id.key(), worldmap);
                    if (worldmap != null) {
                        worldmap.id = id;
                        new MapInitializeEvent(worldmap.mapView).callEvent();
                        return worldmap;
                    }
                } else if (existing instanceof MapItemSavedData mapItemSavedData) {
                    mapItemSavedData.id = id;
        """);
        source.replace("after ServerLevel/getMapData(MapId)/if", "tail ServerLevel/getMapData(MapId)", """

                return existing instanceof MapItemSavedData data ? data : null;
                // Paper end - Call missing map initialize event and set id
        """);
        source.insert("after ServerLevel/setDefaultSpawnPos(BlockPos, float)/call equals", """
                    org.bukkit.Location prevSpawnLoc = this.getWorld().getSpawnLocation(); // Paper - Call SpawnChangeEvent
        """);
        source.insert("after ServerLevel/setDefaultSpawnPos(BlockPos, float)/call setSpawn", """
                    new org.bukkit.event.world.SpawnChangeEvent(this.getWorld(), prevSpawnLoc).callEvent(); // Paper - Call SpawnChangeEvent
        """);
        source.insert("before ServerLevel/onBlockStateChange(BlockPos, BlockState, BlockState)/call add", """
                            // Paper start - Remove stale POIs
                            if (optional.isEmpty() && this.getPoiManager().exists(blockposition1, poiType -> true)) {
                                this.getPoiManager().remove(blockposition1);
                            }
                            // Paper end - Remove stale POIs
        """);
        source.replace("before ServerLevel/saveDebugReport(Path)/call gatherStats", "before ServerLevel/saveDebugReport(Path)/call size", """
                    bufferedwriter.write(String.format(Locale.ROOT, "entities: %s\\n", this.moonrise$getEntityLookup().getDebugInfo())); // Paper - rewrite chunk system
        """);
        source.replace("before ServerLevel/saveDebugReport(Path)/call dumpChunks", "before ServerLevel/saveDebugReport(Path)/throwable4", """
                    //playerchunkmap.dumpChunks(bufferedwriter2); // Paper - rewrite chunk system
        """);
        source.replace("before ServerLevel/saveDebugReport(Path)/call dumpSections", "before ServerLevel/saveDebugReport(Path)/throwable6", """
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
        source.replace("after ServerLevel/close()/use super", "tail ServerLevel/close()", """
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
        source.replace("ServerLevel/fillReportDetails(CrashReport)/call count", """
                    return String.valueOf(this.moonrise$getEntityLookup().getEntityCount()); // Paper - rewrite chunk system
        """);
        source.insert("after ServerLevel/fillReportDetails(CrashReport)", """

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
                    if (paperConfig().fixes.disableUnloadedChunkEnderpearlExploit && entity instanceof net.minecraft.world.entity.projectile.ThrownEnderpearl pearl) {
                        pearl.cachedOwner = null;
                        pearl.ownerUUID = null;
                    }
                    // Paper end - Reset pearls when they stop being ticked
        """);
        source.replace("after ServerLevel/EntityCallbacks/onTrackingStart(Entity)/call catchOp", "before ServerLevel/EntityCallbacks/onTrackingStart(Entity)/entityplayer", """
                    // ServerLevel.this.getChunkSource().addEntity(entity); // Paper - ignore and warn about illegal addEntity calls instead of crashing server; moved down below valid=true
        """);
        source.replace("after ServerLevel/EntityCallbacks/onTrackingStart(Entity)/entityinsentient", "before ServerLevel/EntityCallbacks/onTrackingStart(Entity)/s", """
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
        source.replace("after ServerLevel/EntityCallbacks/onTrackingEnd(Entity)/h", "after ServerLevel/EntityCallbacks/onTrackingEnd(Entity)/call closeInventory", """
                            h.closeInventory(org.bukkit.event.inventory.InventoryCloseEvent.Reason.UNLOADED); // Paper - Inventory close reason
        """);
        source.replace("after ServerLevel/EntityCallbacks/onTrackingEnd(Entity)/entityinsentient", "before ServerLevel/EntityCallbacks/onTrackingEnd(Entity)/s", """
                        if (false && ServerLevel.this.isUpdatingNavigations) { // Paper - Remove unnecessary onTrackingStart during navigation warning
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
