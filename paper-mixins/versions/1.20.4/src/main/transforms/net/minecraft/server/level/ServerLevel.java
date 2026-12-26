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
        source.replace("after ServerLevel/entityTickList", "after ServerLevel/entityManager", """
            //public final PersistentEntitySectionManager<Entity> entityManager; // Paper - rewrite chunk system
        """);
        source.insert("after ServerLevel/randomSequences", """
            public long lastMidTickExecuteFailure; // Paper - execute chunk tasks mid tick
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

            public final void loadChunksAsync(BlockPos pos, int radiusBlocks,
                                              ca.spottedleaf.concurrentutil.executor.standard.PrioritisedExecutor.Priority priority,
                                              java.util.function.Consumer<List<net.minecraft.world.level.chunk.ChunkAccess>> onLoad) {
                loadChunksAsync(
                    (pos.getX() - radiusBlocks) >> 4,
                    (pos.getX() + radiusBlocks) >> 4,
                    (pos.getZ() - radiusBlocks) >> 4,
                    (pos.getZ() + radiusBlocks) >> 4,
                    priority, onLoad
                );
            }

            public final void loadChunksAsync(BlockPos pos, int radiusBlocks,
                                              net.minecraft.world.level.chunk.ChunkStatus chunkStatus,
                                              ca.spottedleaf.concurrentutil.executor.standard.PrioritisedExecutor.Priority priority,
                                              java.util.function.Consumer<List<net.minecraft.world.level.chunk.ChunkAccess>> onLoad) {
                loadChunksAsync(
                    (pos.getX() - radiusBlocks) >> 4,
                    (pos.getX() + radiusBlocks) >> 4,
                    (pos.getZ() - radiusBlocks) >> 4,
                    (pos.getZ() + radiusBlocks) >> 4,
                    chunkStatus, priority, onLoad
                );
            }

            public final void loadChunksAsync(int minChunkX, int maxChunkX, int minChunkZ, int maxChunkZ,
                                              ca.spottedleaf.concurrentutil.executor.standard.PrioritisedExecutor.Priority priority,
                                              java.util.function.Consumer<List<net.minecraft.world.level.chunk.ChunkAccess>> onLoad) {
                this.loadChunksAsync(minChunkX, maxChunkX, minChunkZ, maxChunkZ, net.minecraft.world.level.chunk.ChunkStatus.FULL, priority, onLoad);
            }

            public final void loadChunksAsync(int minChunkX, int maxChunkX, int minChunkZ, int maxChunkZ,
                                              net.minecraft.world.level.chunk.ChunkStatus chunkStatus,
                                              ca.spottedleaf.concurrentutil.executor.standard.PrioritisedExecutor.Priority priority,
                                              java.util.function.Consumer<List<net.minecraft.world.level.chunk.ChunkAccess>> onLoad) {
                List<net.minecraft.world.level.chunk.ChunkAccess> ret = new java.util.ArrayList<>();

                ServerChunkCache chunkProvider = this.getChunkSource();

                int requiredChunks = (maxChunkX - minChunkX + 1) * (maxChunkZ - minChunkZ + 1);
                java.util.concurrent.atomic.AtomicInteger loadedChunks = new java.util.concurrent.atomic.AtomicInteger();

                Long holderIdentifier = Long.valueOf(chunkProvider.chunkFutureAwaitCounter.getAndIncrement());

                int ticketLevel = 33 + net.minecraft.world.level.chunk.ChunkStatus.getDistance(chunkStatus);

                java.util.function.Consumer<net.minecraft.world.level.chunk.ChunkAccess> consumer = (net.minecraft.world.level.chunk.ChunkAccess chunk) -> {
                    if (chunk != null) {
                        synchronized (ret) { // Folia - region threading - make callback thread-safe TODO rebase
                        ret.add(chunk);
                        } // Folia - region threading - make callback thread-safe TODO rebase
                        chunkProvider.addTicketAtLevel(TicketType.FUTURE_AWAIT, chunk.getPos(), ticketLevel, holderIdentifier);
                    }
                    if (loadedChunks.incrementAndGet() == requiredChunks) {
                        try {
                            onLoad.accept(java.util.Collections.unmodifiableList(ret));
                        } finally {
                            for (int i = 0, len = ret.size(); i < len; ++i) {
                                ChunkPos chunkPos = ret.get(i).getPos();

                                chunkProvider.addTicketAtLevel(TicketType.UNKNOWN, chunkPos, ticketLevel, chunkPos);
                                chunkProvider.removeTicketAtLevel(TicketType.FUTURE_AWAIT, chunkPos, ticketLevel, holderIdentifier);
                            }
                        }
                    }
                };

                for (int cx = minChunkX; cx <= maxChunkX; ++cx) {
                    for (int cz = minChunkZ; cz <= maxChunkZ; ++cz) {
                        io.papermc.paper.chunk.system.ChunkSystem.scheduleChunkLoad(
                            this, cx, cz, chunkStatus, true, priority, consumer
                        );
                    }
                }
            }

            public final void loadChunksForMoveAsync(AABB axisalignedbb, ca.spottedleaf.concurrentutil.executor.standard.PrioritisedExecutor.Priority priority,
                                                     java.util.function.Consumer<List<net.minecraft.world.level.chunk.ChunkAccess>> onLoad) {

                int minBlockX = Mth.floor(axisalignedbb.minX - 1.0E-7D) - 3;
                int maxBlockX = Mth.floor(axisalignedbb.maxX + 1.0E-7D) + 3;

                int minBlockZ = Mth.floor(axisalignedbb.minZ - 1.0E-7D) - 3;
                int maxBlockZ = Mth.floor(axisalignedbb.maxZ + 1.0E-7D) + 3;

                int minChunkX = minBlockX >> 4;
                int maxChunkX = maxBlockX >> 4;

                int minChunkZ = minBlockZ >> 4;
                int maxChunkZ = maxBlockZ >> 4;

                this.loadChunksAsync(minChunkX, maxChunkX, minChunkZ, maxChunkZ, priority, onLoad);
            }

            // Paper start - rewrite chunk system
            public final io.papermc.paper.chunk.system.scheduling.ChunkTaskScheduler chunkTaskScheduler;
            public final io.papermc.paper.chunk.system.io.RegionFileIOThread.ChunkDataController chunkDataControllerNew
                = new io.papermc.paper.chunk.system.io.RegionFileIOThread.ChunkDataController(io.papermc.paper.chunk.system.io.RegionFileIOThread.RegionFileType.CHUNK_DATA) {

                @Override
                public net.minecraft.world.level.chunk.storage.RegionFileStorage getCache() {
                    return ServerLevel.this.getChunkSource().chunkMap.regionFileCache;
                }

                @Override
                public void writeData(int chunkX, int chunkZ, net.minecraft.nbt.CompoundTag compound) throws IOException {
                    ServerLevel.this.getChunkSource().chunkMap.write(new ChunkPos(chunkX, chunkZ), compound);
                }

                @Override
                public net.minecraft.nbt.CompoundTag readData(int chunkX, int chunkZ) throws IOException {
                    return ServerLevel.this.getChunkSource().chunkMap.readSync(new ChunkPos(chunkX, chunkZ));
                }
            };
            public final io.papermc.paper.chunk.system.io.RegionFileIOThread.ChunkDataController poiDataControllerNew
                = new io.papermc.paper.chunk.system.io.RegionFileIOThread.ChunkDataController(io.papermc.paper.chunk.system.io.RegionFileIOThread.RegionFileType.POI_DATA) {

                @Override
                public net.minecraft.world.level.chunk.storage.RegionFileStorage getCache() {
                    return ServerLevel.this.getChunkSource().chunkMap.getPoiManager();
                }

                @Override
                public void writeData(int chunkX, int chunkZ, net.minecraft.nbt.CompoundTag compound) throws IOException {
                    ServerLevel.this.getChunkSource().chunkMap.getPoiManager().write(new ChunkPos(chunkX, chunkZ), compound);
                }

                @Override
                public net.minecraft.nbt.CompoundTag readData(int chunkX, int chunkZ) throws IOException {
                    return ServerLevel.this.getChunkSource().chunkMap.getPoiManager().read(new ChunkPos(chunkX, chunkZ));
                }
            };
            public final io.papermc.paper.chunk.system.io.RegionFileIOThread.ChunkDataController entityDataControllerNew
                = new io.papermc.paper.chunk.system.io.RegionFileIOThread.ChunkDataController(io.papermc.paper.chunk.system.io.RegionFileIOThread.RegionFileType.ENTITY_DATA) {

                @Override
                public net.minecraft.world.level.chunk.storage.RegionFileStorage getCache() {
                    return ServerLevel.this.entityStorage;
                }

                @Override
                public void writeData(int chunkX, int chunkZ, net.minecraft.nbt.CompoundTag compound) throws IOException {
                    ServerLevel.this.writeEntityChunk(chunkX, chunkZ, compound);
                }

                @Override
                public net.minecraft.nbt.CompoundTag readData(int chunkX, int chunkZ) throws IOException {
                    return ServerLevel.this.readEntityChunk(chunkX, chunkZ);
                }
            };
            private final EntityRegionFileStorage entityStorage;

            private static final class EntityRegionFileStorage extends net.minecraft.world.level.chunk.storage.RegionFileStorage {

                public EntityRegionFileStorage(Path directory, boolean dsync) {
                    super(directory, dsync);
                }

                protected void write(ChunkPos pos, net.minecraft.nbt.CompoundTag nbt) throws IOException {
                    ChunkPos nbtPos = nbt == null ? null : EntityStorage.readChunkPos(nbt);
                    if (nbtPos != null && !pos.equals(nbtPos)) {
                        throw new IllegalArgumentException(
                            "Entity chunk coordinate and serialized data do not have matching coordinates, trying to serialize coordinate " + pos.toString()
                                + " but compound says coordinate is " + nbtPos + " for world: " + this
                        );
                    }
                    super.write(pos, nbt);
                }
            }

            private void writeEntityChunk(int chunkX, int chunkZ, net.minecraft.nbt.CompoundTag compound) throws IOException {
                if (!io.papermc.paper.chunk.system.io.RegionFileIOThread.isRegionFileThread()) {
                    io.papermc.paper.chunk.system.io.RegionFileIOThread.scheduleSave(
                        this, chunkX, chunkZ, compound,
                        io.papermc.paper.chunk.system.io.RegionFileIOThread.RegionFileType.ENTITY_DATA);
                    return;
                }
                this.entityStorage.write(new ChunkPos(chunkX, chunkZ), compound);
            }

            private net.minecraft.nbt.CompoundTag readEntityChunk(int chunkX, int chunkZ) throws IOException {
                if (!io.papermc.paper.chunk.system.io.RegionFileIOThread.isRegionFileThread()) {
                    return io.papermc.paper.chunk.system.io.RegionFileIOThread.loadData(
                        this, chunkX, chunkZ, io.papermc.paper.chunk.system.io.RegionFileIOThread.RegionFileType.ENTITY_DATA,
                        io.papermc.paper.chunk.system.io.RegionFileIOThread.getIOBlockingPriorityForCurrentThread()
                    );
                }
                return this.entityStorage.read(new ChunkPos(chunkX, chunkZ));
            }

            private final io.papermc.paper.chunk.system.entity.EntityLookup entityLookup;
            public final io.papermc.paper.chunk.system.entity.EntityLookup getEntityLookup() {
                return this.entityLookup;
            }

            private final java.util.concurrent.atomic.AtomicLong nonFullSyncLoadIdGenerator = new java.util.concurrent.atomic.AtomicLong();

            private ChunkAccess getIfAboveStatus(int chunkX, int chunkZ, net.minecraft.world.level.chunk.ChunkStatus status) {
                io.papermc.paper.chunk.system.scheduling.NewChunkHolder loaded =
                    this.chunkTaskScheduler.chunkHolderManager.getChunkHolder(chunkX, chunkZ);
                io.papermc.paper.chunk.system.scheduling.NewChunkHolder.ChunkCompletion loadedCompletion;
                if (loaded != null && (loadedCompletion = loaded.getLastChunkCompletion()) != null && loadedCompletion.genStatus().isOrAfter(status)) {
                    return loadedCompletion.chunk();
                }

                return null;
            }

            @Override
            public ChunkAccess syncLoadNonFull(int chunkX, int chunkZ, net.minecraft.world.level.chunk.ChunkStatus status) {
                if (status == null || status.isOrAfter(net.minecraft.world.level.chunk.ChunkStatus.FULL)) {
                    throw new IllegalArgumentException("Status: " + status);
                }
                ChunkAccess loaded = this.getIfAboveStatus(chunkX, chunkZ, status);
                if (loaded != null) {
                    return loaded;
                }

                Long ticketId = Long.valueOf(this.nonFullSyncLoadIdGenerator.getAndIncrement());
                int ticketLevel = 33 + net.minecraft.world.level.chunk.ChunkStatus.getDistance(status);
                this.chunkTaskScheduler.chunkHolderManager.addTicketAtLevel(
                    TicketType.NON_FULL_SYNC_LOAD, chunkX, chunkZ, ticketLevel, ticketId
                );
                this.chunkTaskScheduler.chunkHolderManager.processTicketUpdates();

                this.chunkTaskScheduler.beginChunkLoadForNonFullSync(chunkX, chunkZ, status, ca.spottedleaf.concurrentutil.executor.standard.PrioritisedExecutor.Priority.BLOCKING);

                // we could do a simple spinwait here, since we do not need to process tasks while performing this load
                // but we process tasks only because it's a better use of the time spent
                this.chunkSource.mainThreadProcessor.managedBlock(() -> {
                    return ServerLevel.this.getIfAboveStatus(chunkX, chunkZ, status) != null;
                });

                loaded = ServerLevel.this.getIfAboveStatus(chunkX, chunkZ, status);
                if (loaded == null) {
                    throw new IllegalStateException("Expected chunk to be loaded for status " + status);
                }

                this.chunkTaskScheduler.chunkHolderManager.removeTicketAtLevel(
                    TicketType.NON_FULL_SYNC_LOAD, chunkX, chunkZ, ticketLevel, ticketId
                );

                return loaded;
            }

            public final int getRegionChunkShift() {
                // placeholder for folia
                return io.papermc.paper.threadedregions.TickRegions.getRegionChunkShift();
            }
            // Paper end - rewrite chunk system

            public final io.papermc.paper.chunk.system.RegionizedPlayerChunkLoader playerChunkLoader = new io.papermc.paper.chunk.system.RegionizedPlayerChunkLoader(this);
            private final java.util.concurrent.atomic.AtomicReference<io.papermc.paper.chunk.system.RegionizedPlayerChunkLoader.ViewDistances> viewDistances = new java.util.concurrent.atomic.AtomicReference<>(new io.papermc.paper.chunk.system.RegionizedPlayerChunkLoader.ViewDistances(-1, -1, -1));

            public io.papermc.paper.chunk.system.RegionizedPlayerChunkLoader.ViewDistances getViewDistances() {
                return this.viewDistances.get();
            }

            private void updateViewDistance(final java.util.function.Function<io.papermc.paper.chunk.system.RegionizedPlayerChunkLoader.ViewDistances, io.papermc.paper.chunk.system.RegionizedPlayerChunkLoader.ViewDistances> update) {
                for (io.papermc.paper.chunk.system.RegionizedPlayerChunkLoader.ViewDistances curr = this.viewDistances.get();;) {
                    if (this.viewDistances.compareAndSet(curr, update.apply(curr))) {
                        return;
                    }
                }
            }

            public void setTickViewDistance(final int distance) {
                if ((distance < io.papermc.paper.chunk.system.RegionizedPlayerChunkLoader.MIN_VIEW_DISTANCE || distance > io.papermc.paper.chunk.system.RegionizedPlayerChunkLoader.MAX_VIEW_DISTANCE)) {
                    throw new IllegalArgumentException("Tick view distance must be a number between " + io.papermc.paper.chunk.system.RegionizedPlayerChunkLoader.MIN_VIEW_DISTANCE + " and " + (io.papermc.paper.chunk.system.RegionizedPlayerChunkLoader.MAX_VIEW_DISTANCE) + ", got: " + distance);
                }
                this.updateViewDistance((input) -> {
                    return input.setTickViewDistance(distance);
                });
            }

            public void setLoadViewDistance(final int distance) {
                if (distance != -1 && (distance < io.papermc.paper.chunk.system.RegionizedPlayerChunkLoader.MIN_VIEW_DISTANCE || distance > io.papermc.paper.chunk.system.RegionizedPlayerChunkLoader.MAX_VIEW_DISTANCE + 1)) {
                    throw new IllegalArgumentException("Load view distance must be a number between " + io.papermc.paper.chunk.system.RegionizedPlayerChunkLoader.MIN_VIEW_DISTANCE + " and " + (io.papermc.paper.chunk.system.RegionizedPlayerChunkLoader.MAX_VIEW_DISTANCE + 1) + " or -1, got: " + distance);
                }
                this.updateViewDistance((input) -> {
                    return input.setLoadViewDistance(distance);
                });
            }

            public void setSendViewDistance(final int distance) {
                if (distance != -1 && (distance < io.papermc.paper.chunk.system.RegionizedPlayerChunkLoader.MIN_VIEW_DISTANCE || distance > io.papermc.paper.chunk.system.RegionizedPlayerChunkLoader.MAX_VIEW_DISTANCE + 1)) {
                    throw new IllegalArgumentException("Send view distance must be a number between " + io.papermc.paper.chunk.system.RegionizedPlayerChunkLoader.MIN_VIEW_DISTANCE + " and " + (io.papermc.paper.chunk.system.RegionizedPlayerChunkLoader.MAX_VIEW_DISTANCE + 1) + " or -1, got: " + distance);
                }
                this.updateViewDistance((input) -> {
                    return input.setSendViewDistance(distance);
                });
            }

            // Paper start - optimise getPlayerByUUID
            @Nullable
            @Override
            public Player getPlayerByUUID(UUID uuid) {
                final Player player = this.getServer().getPlayerList().getPlayer(uuid);
                return player != null && player.level() == this ? player : null;
            }
            // Paper end - optimise getPlayerByUUID
            // Paper start - lag compensation
            private long lagCompensationTick = net.minecraft.server.MinecraftServer.SERVER_INIT;

            public long getLagCompensationTick() {
                return this.lagCompensationTick;
            }

            public void updateLagCompensationTick() {
                this.lagCompensationTick = (System.nanoTime() - net.minecraft.server.MinecraftServer.SERVER_INIT) / (java.util.concurrent.TimeUnit.MILLISECONDS.toNanos(50L));
            }
            // Paper end - lag compensation
            // Paper start - optimise nearby player retrieval
            @Override
            public java.util.List<net.minecraft.world.entity.player.Player> getNearbyPlayers(net.minecraft.world.entity.ai.targeting.TargetingConditions targetPredicate,
                                                                                             net.minecraft.world.entity.LivingEntity entity,
                                                                                             net.minecraft.world.phys.AABB box) {
                return this.getNearbyEntities(Player.class, targetPredicate, entity, box);
            }

            @Override
            public Player getNearestPlayer(double x, double y, double z, double maxDistance, @Nullable Predicate<Entity> targetPredicate) {
                if (maxDistance > 0.0D) {
                    io.papermc.paper.util.player.NearbyPlayers players = this.chunkSource.chunkMap.getNearbyPlayers();

                    com.destroystokyo.paper.util.maplist.ReferenceList<ServerPlayer> nearby = players.getPlayersByBlock(
                        io.papermc.paper.util.CoordinateUtils.getBlockCoordinate(x),
                        io.papermc.paper.util.CoordinateUtils.getBlockCoordinate(z),
                        io.papermc.paper.util.player.NearbyPlayers.NearbyMapType.GENERAL
                    );

                    if (nearby == null) {
                        return null;
                    }

                    ServerPlayer nearest = null;
                    double nearestDist = maxDistance * maxDistance;
                    Object[] rawData = nearby.getRawData();
                    for (int i = 0, len = nearby.size(); i < len; ++i) {
                        ServerPlayer player = (ServerPlayer)rawData[i];
                        double dist = player.distanceToSqr(x, y, z);
                        if (dist >= nearestDist) {
                            continue;
                        }

                        if (targetPredicate == null || targetPredicate.test(player)) {
                            nearest = player;
                            nearestDist = dist;
                        }
                    }

                    return nearest;
                } else {
                    ServerPlayer nearest = null;
                    double nearestDist = Double.MAX_VALUE;

                    for (ServerPlayer player : this.players()) {
                        double dist = player.distanceToSqr(x, y, z);
                        if (dist >= nearestDist) {
                            continue;
                        }

                        if (targetPredicate == null || targetPredicate.test(player)) {
                            nearest = player;
                            nearestDist = dist;
                        }
                    }

                    return nearest;
                }
            }

            @Override
            public Player getNearestPlayer(net.minecraft.world.entity.ai.targeting.TargetingConditions targetPredicate, LivingEntity entity) {
                return this.getNearestPlayer(targetPredicate, entity, entity.getX(), entity.getY(), entity.getZ());
            }

            @Override
            public Player getNearestPlayer(net.minecraft.world.entity.ai.targeting.TargetingConditions targetPredicate, LivingEntity entity,
                                           double x, double y, double z) {
                double range = targetPredicate.range;
                if (range > 0.0D) {
                    io.papermc.paper.util.player.NearbyPlayers players = this.chunkSource.chunkMap.getNearbyPlayers();

                    com.destroystokyo.paper.util.maplist.ReferenceList<ServerPlayer> nearby = players.getPlayersByBlock(
                        io.papermc.paper.util.CoordinateUtils.getBlockCoordinate(x),
                        io.papermc.paper.util.CoordinateUtils.getBlockCoordinate(z),
                        io.papermc.paper.util.player.NearbyPlayers.NearbyMapType.GENERAL
                    );

                    if (nearby == null) {
                        return null;
                    }

                    ServerPlayer nearest = null;
                    double nearestDist = Double.MAX_VALUE;
                    Object[] rawData = nearby.getRawData();
                    for (int i = 0, len = nearby.size(); i < len; ++i) {
                        ServerPlayer player = (ServerPlayer)rawData[i];
                        double dist = player.distanceToSqr(x, y, z);
                        if (dist >= nearestDist) {
                            continue;
                        }

                        if (targetPredicate.test(entity, player)) {
                            nearest = player;
                            nearestDist = dist;
                        }
                    }

                    return nearest;
                } else {
                    return this.getNearestEntity(this.players(), targetPredicate, entity, x, y, z);
                }
            }

            @Nullable
            public Player getNearestPlayer(net.minecraft.world.entity.ai.targeting.TargetingConditions targetPredicate, double x, double y, double z) {
                return this.getNearestPlayer(targetPredicate, null, x, y, z);
            }
            // Paper end - optimise nearby player retrieval

            // Add env and gen to constructor, IWorldDataServer -> WorldDataServer
        """);
        source.replace("ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, PrimaryLevelData, ResourceKey<Level>, LevelStem, ChunkProgressListener, boolean, long, List<CustomSpawner>, boolean, RandomSequences, org.bukkit.World.Environment, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider)/call type", """
                super(iworlddataserver, resourcekey, minecraftserver.registryAccess(), worlddimension.type(), minecraftserver::getProfiler, false, flag, i, minecraftserver.getMaxChainedNeighborUpdates(), gen, biomeProvider, env, spigotConfig -> minecraftserver.paperConfigurations.createWorldConfig(io.papermc.paper.configuration.PaperConfigurations.createWorldContextMap(convertable_conversionsession.levelDirectory.path(), iworlddataserver.getLevelName(), resourcekey.location(), spigotConfig, minecraftserver.registryAccess())), executor); // Paper - create paper world configs; Async-Anti-Xray: Pass executor
        """);
        source.replace("after ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, PrimaryLevelData, ResourceKey<Level>, LevelStem, ChunkProgressListener, boolean, long, List<CustomSpawner>, boolean, RandomSequences, org.bukkit.World.Environment, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider)/datafixer", "after ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, PrimaryLevelData, ResourceKey<Level>, LevelStem, ChunkProgressListener, boolean, long, List<CustomSpawner>, boolean, RandomSequences, org.bukkit.World.Environment, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider)/call resolve", """
                this.entityStorage = new EntityRegionFileStorage(convertable_conversionsession.getDimensionPath(resourcekey).resolve("entities"), flag2); // Paper - rewrite chunk system  //EntityPersistentStorage<Entity> entitypersistentstorage = new EntityStorage(this, convertable_conversionsession.getDimensionPath(resourcekey).resolve("entities"), datafixer, flag2, minecraftserver);
        """);
        source.replace("before ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, PrimaryLevelData, ResourceKey<Level>, LevelStem, ChunkProgressListener, boolean, long, List<CustomSpawner>, boolean, RandomSequences, org.bukkit.World.Environment, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider)/new ServerLevel.EntityCallbacks", "before ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, PrimaryLevelData, ResourceKey<Level>, LevelStem, ChunkProgressListener, boolean, long, List<CustomSpawner>, boolean, RandomSequences, org.bukkit.World.Environment, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider)/structuretemplatemanager", """
                // this.entityManager = new PersistentEntitySectionManager<>(Entity.class, new ServerLevel.EntityCallbacks(), entitypersistentstorage, this.entitySliceManager); // Paper // Paper - rewrite chunk system
        """);
        source.replace("after ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, PrimaryLevelData, ResourceKey<Level>, LevelStem, ChunkProgressListener, boolean, long, List<CustomSpawner>, boolean, RandomSequences, org.bukkit.World.Environment, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider)/k", "after ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, PrimaryLevelData, ResourceKey<Level>, LevelStem, ChunkProgressListener, boolean, long, List<CustomSpawner>, boolean, RandomSequences, org.bukkit.World.Environment, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider)/persistententitysectionmanager", """
                //PersistentEntitySectionManager persistententitysectionmanager = this.entityManager; // Paper - rewrite chunk system
        """);
        source.replace("before ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, PrimaryLevelData, ResourceKey<Level>, LevelStem, ChunkProgressListener, boolean, long, List<CustomSpawner>, boolean, RandomSequences, org.bukkit.World.Environment, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider)/call requireNonNull", "before ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, PrimaryLevelData, ResourceKey<Level>, LevelStem, ChunkProgressListener, boolean, long, List<CustomSpawner>, boolean, RandomSequences, org.bukkit.World.Environment, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider)/call overworld", """
                //Objects.requireNonNull(this.entityManager); // Paper - rewrite chunk system
                this.chunkSource = new ServerChunkCache(this, convertable_conversionsession, datafixer, structuretemplatemanager, executor, chunkgenerator, j, k, flag2, worldloadlistener, null, () -> { // Paper - rewrite chunk system
        """);
        source.replace("ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, PrimaryLevelData, ResourceKey<Level>, LevelStem, ChunkProgressListener, boolean, long, List<CustomSpawner>, boolean, RandomSequences, org.bukkit.World.Environment, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider)/call randomState", """
                this.structureCheck = new StructureCheck(this.chunkSource.chunkScanner(), this.registryAccess(), minecraftserver.getStructureManager(), this.getTypeKey(), chunkgenerator, this.chunkSource.randomState(), this, chunkgenerator.getBiomeSource(), l, datafixer); // Paper - Fix missing CB diff
        """);
        source.insert("tail ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, PrimaryLevelData, ResourceKey<Level>, LevelStem, ChunkProgressListener, boolean, long, List<CustomSpawner>, boolean, RandomSequences, org.bukkit.World.Environment, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider)", """

                this.chunkTaskScheduler = new io.papermc.paper.chunk.system.scheduling.ChunkTaskScheduler(this, io.papermc.paper.chunk.system.scheduling.ChunkTaskScheduler.workerThreads); // Paper - rewrite chunk system
                this.entityLookup = new io.papermc.paper.chunk.system.entity.EntityLookup(this, new EntityCallbacks()); // Paper - rewrite chunk system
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
                                if (true || this.chunkSource.chunkMap.getDistanceManager().inEntityTickingRange(entity.chunkPosition().toLong())) { // Paper - now always true if in the ticking list
        """);
        source.replace("ServerLevel/tick(BooleanSupplier)/access entityManager", """
                //this.entityManager.tick(); // Paper - rewrite chunk system
        """);
        source.replace("head ServerLevel/shouldTickBlocksAt(long)/block", "tail ServerLevel/shouldTickBlocksAt(long)", """
                // Paper start - replace player chunk loader system
                ChunkHolder holder = this.chunkSource.chunkMap.getVisibleChunkIfPresent(chunkPos);
                return holder != null && holder.isTickingReady();
                // Paper end - replace player chunk loader system
        """);
        source.insert("after ServerLevel/wakeUpAllPlayers()", """
            // Paper start - optimise random block ticking
            private final BlockPos.MutableBlockPos chunkTickMutablePosition = new BlockPos.MutableBlockPos();
            private final io.papermc.paper.util.math.ThreadUnsafeRandom randomTickRandom = new io.papermc.paper.util.math.ThreadUnsafeRandom(this.random.nextLong());
            // Paper end
        """);
        source.replace("before ServerLevel/tickChunk(LevelChunk, int)/call isThundering", "after ServerLevel/tickChunk(LevelChunk, int)/blockposition", """
                final BlockPos.MutableBlockPos blockposition = this.chunkTickMutablePosition; // Paper - use mutable to reduce allocation rate, final to force compile fail on change

                if (!this.paperConfig().environment.disableThunder && flag && this.isThundering() && this.spigotConfig.thunderChance > 0 && this.random.nextInt(this.spigotConfig.thunderChance) == 0) { // Spigot // Paper - Option to disable thunder
                    blockposition.set(this.findLightningTargetAround(this.getBlockRandomPos(j, 0, k, 15))); // Paper
        """);
        source.replace("ServerLevel/tickChunk(LevelChunk, int)/flag1", """
                        boolean flag1 = this.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING) && this.random.nextDouble() < (double) difficultydamagescaler.getEffectiveDifficulty() * this.paperConfig().entities.spawning.skeletonHorseThunderSpawnChance.or(0.01D) && !this.getBlockState(blockposition.below()).is(Blocks.LIGHTNING_ROD); // Paper - Configurable spawn chances for skeleton horses
        """);
        source.insert("before ServerLevel/tickChunk(LevelChunk, int)/l", """
                if (!this.paperConfig().environment.disableIceAndSnow) { // Paper - Option to disable ice and snow
        """);
        source.replace("ServerLevel/tickChunk(LevelChunk, int)/call tickPrecipitation", """
                        // Paper start
                        this.getRandomBlockPosition(j, 0, k, 15, blockposition);
                        this.tickPrecipitation(blockposition, chunk);
                        // Paper end
        """);
        source.insert("after ServerLevel/tickChunk(LevelChunk, int)/block [7/14]", """
                } // Paper - Option to disable ice and snow
        """);
        source.insert("before ServerLevel/tickChunk(LevelChunk, int)/if [7/10]", """
                timings.chunkTicksBlocks.startTiming(); // Paper
        """);
        source.replace("ServerLevel/tickChunk(LevelChunk, int)/array_type", """
                    // Paper start - optimize random block ticking
                    LevelChunkSection[] sections = chunk.getSections();
                    final int minSection = io.papermc.paper.util.WorldUtil.getMinSection(this);
                    for (int sectionIndex = 0; sectionIndex < sections.length; sectionIndex++) {
                        LevelChunkSection section = sections[sectionIndex];
                        if (section == null || section.tickingList.size() == 0) continue;
        """);
        source.replace("before ServerLevel/tickChunk(LevelChunk, int)/i1", "after ServerLevel/tickChunk(LevelChunk, int)/chunksection", """
                        int yPos = (sectionIndex + minSection) << 4;
                        for (int a = 0; a < randomTickSpeed; ++a) {
                            int tickingBlocks = section.tickingList.size();
                            int index = this.randomTickRandom.nextInt(16 * 16 * 16);
                            if (index >= tickingBlocks) {
                                continue;
                            }
        """);
        source.replace("before ServerLevel/tickChunk(LevelChunk, int)/if [8/10]", "after ServerLevel/tickChunk(LevelChunk, int)/k1", """
                            long raw = section.tickingList.getRaw(index);
                            int location = com.destroystokyo.paper.util.maplist.IBlockDataList.getLocationFromRaw(raw);
                            int randomX = location & 15;
                            int randomY = ((location >>> (4 + 4)) & 255) | yPos;
                            int randomZ = (location >>> 4) & 15;
        """);
        source.replace("before ServerLevel/tickChunk(LevelChunk, int)/l1", "after ServerLevel/tickChunk(LevelChunk, int)/blockposition1", """
                            BlockPos blockposition2 = blockposition.set(j + randomX, randomY, k + randomZ);
                            BlockState iblockdata = com.destroystokyo.paper.util.maplist.IBlockDataList.getBlockDataFromRaw(raw);
        """);
        source.replace("before ServerLevel/tickChunk(LevelChunk, int)/call push [2/2]", "tail ServerLevel/tickChunk(LevelChunk, int)/block [11/14]", """
                            iblockdata.randomTick(this, blockposition2, this.randomTickRandom);
        """);
        source.insert("after ServerLevel/tickChunk(LevelChunk, int)/if [8/10]", """
                        // We drop the fluid tick since LAVA is ALREADY TICKED by the above method (See LiquidBlock).
                        // TODO CHECK ON UPDATE (ping the Canadian)
        """);
        source.insert("after ServerLevel/tickChunk(LevelChunk, int)/if [7/10]", """
                // Paper end - optimise random block ticking
        """);
        source.insert("before ServerLevel/tickChunk(LevelChunk, int)/call pop [2/2]", """
                timings.chunkTicksBlocks.stopTiming(); // Paper
        """);
        source.replace("after ServerLevel/tickPrecipitation(BlockPos)/pos", "after ServerLevel/tickPrecipitation(BlockPos)/call below", """
            // Paper start - optimise chunk ticking
                tickPrecipitation(pos.mutable(), this.getChunkAt(pos));
            }
            public void tickPrecipitation(BlockPos.MutableBlockPos blockposition1, final LevelChunk chunk) {
                int normalY = chunk.getHeight(Heightmap.Types.MOTION_BLOCKING, blockposition1.getX() & 15, blockposition1.getZ() & 15) + 1;
                int downY = normalY - 1;
                blockposition1.setY(normalY);
                // Paper end - optimise chunk ticking
        """);
        source.replace("before ServerLevel/tickPrecipitation(BlockPos)/call shouldFreeze", "after ServerLevel/tickPrecipitation(BlockPos)/access ICE", """
                blockposition1.setY(downY);
                if (biomebase.shouldFreeze(this, blockposition1)) {
                    org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockFormEvent(this, blockposition1, Blocks.ICE.defaultBlockState(), null); // CraftBukkit
        """);
        source.insert("before ServerLevel/tickPrecipitation(BlockPos)/greater_than", """
                    blockposition1.setY(normalY); // Paper - optimise chunk ticking
        """);
        source.replace("ServerLevel/tickPrecipitation(BlockPos)/biomebase_precipitation", """
                    blockposition1.setY(downY); // Paper - optimise chunk ticking
                    Biome.Precipitation biomebase_precipitation = biomebase.getPrecipitationAt(blockposition1); // Paper - optimise chunk ticking
        """);
        source.replace("after ServerLevel/tickPrecipitation(BlockPos)/not_equal_to", "after ServerLevel/tickPrecipitation(BlockPos)/iblockdata2", """
                        BlockState iblockdata2 = this.getBlockState(blockposition1); // Paper - optimise chunk ticking
        """);
        source.replace("ServerLevel/tickPrecipitation(BlockPos)/call getBlock", """
                        iblockdata2.getBlock().handlePrecipitation(iblockdata2, this, blockposition1, biomebase_precipitation); // Paper - optimise chunk ticking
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
                MinecraftServer.getServer().executeMidTickTasks(); // Paper - exec chunk tasks during world tick
        """);
        source.insert("after ServerLevel/tickBlock(BlockPos, Block)/if", """
                MinecraftServer.getServer().executeMidTickTasks(); // Paper - exec chunk tasks during world tick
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
                io.papermc.paper.util.TickThread.ensureTickThread("Cannot tick an entity off-main");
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
                        this.saveLevelData(true); // Paper - Write SavedData IO async
                    }

                    this.timings.worldSaveChunks.startTiming(); // Paper
                    if (!this.noSave()) chunkproviderserver.saveIncrementally();
                    this.timings.worldSaveChunks.stopTiming(); // Paper

                    // Copied from save()
                    // CraftBukkit start - moved from MinecraftServer.saveChunks
                    if (doFull) { // Paper
                        ServerLevel worldserver1 = this;

                        this.serverLevelData.setWorldBorder(worldserver1.getWorldBorder().createSettings());
                        this.serverLevelData.setCustomBossEvents(this.server.getCustomBossEvents().save());
                        this.convertable.saveDataTag(this.server.registryAccess(), this.serverLevelData, this.server.getPlayerList().getSingleplayerData());
                    }
                    // CraftBukkit end
                }
            }
            // Paper end - Incremental chunk and player saving

        """);
        source.insert("head ServerLevel/save(ProgressListener, boolean, boolean)", """
                // Paper start - rewrite chunk system - add close param
                this.save(progressListener, flush, savingDisabled, false);
            }
            public void save(@Nullable ProgressListener progressListener, boolean flush, boolean savingDisabled, boolean close) {
                // Paper end - rewrite chunk system - add close param
        """);
        source.insert("after ServerLevel/save(ProgressListener, boolean, boolean)/call getWorld", """
                    try (co.aikar.timings.Timing ignored = timings.worldSave.startTiming()) { // Paper
        """);
        source.replace("ServerLevel/save(ProgressListener, boolean, boolean)/call saveLevelData", """
                    this.saveLevelData(!close); // Paper - Write SavedData IO async
        """);
        source.replace("before ServerLevel/save(ProgressListener, boolean, boolean)/use chunkproviderserver", "after ServerLevel/save(ProgressListener, boolean, boolean)/if [4/4]", """
                        timings.worldSaveChunks.startTiming(); // Paper
                    if (!close) chunkproviderserver.save(flush); // Paper - rewrite chunk system
                    if (close) chunkproviderserver.close(true); // Paper - rewrite chunk system
                        timings.worldSaveChunks.stopTiming(); // Paper
                    }// Paper
                    // Paper - rewrite chunk system - entity saving moved into ChunkHolder
        """);
        source.replace("tail ServerLevel/save(ProgressListener, boolean, boolean)/block [2/6]", "after ServerLevel/save(ProgressListener, boolean, boolean)/if [1/4]", """
                } else if (close) { chunkproviderserver.close(false); } // Paper - rewrite chunk system
        """);
        source.replace("before ServerLevel/saveLevelData()", "head ServerLevel/saveLevelData()", """
            private void saveLevelData(boolean async) { // Paper - Write SavedData IO async
        """);
        source.replace("before ServerLevel/saveLevelData()/call save", "tail ServerLevel/saveLevelData()", """
                this.getChunkSource().getDataStorage().save(async); // Paper - Write SavedData IO async
        """);
        source.replace("before ServerLevel/addPlayer(ServerPlayer)/call addNewEntity", "tail ServerLevel/addPlayer(ServerPlayer)", """
                this.entityLookup.addNewEntity(player); // Paper - rewite chunk system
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
                    return this.entityLookup.addNewEntity(entity); // Paper - rewrite chunk system
        """);
        source.replace("after ServerLevel/tryAddFreshEntityWithPassengers(Entity, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason)/stream", "after ServerLevel/tryAddFreshEntityWithPassengers(Entity, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason)/persistententitysectionmanager", """
                //PersistentEntitySectionManager persistententitysectionmanager = this.entityManager; // Paper - rewrite chunk system
        """);
        source.replace("before ServerLevel/tryAddFreshEntityWithPassengers(Entity, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason)/call requireNonNull", "after ServerLevel/tryAddFreshEntityWithPassengers(Entity, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason)/parenthesized", """
                //Objects.requireNonNull(this.entityManager); // Paper - rewrite chunk system
                if (stream.anyMatch(this.entityLookup::hasEntity)) { // Paper - rewrite chunk system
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
        source.insert("head ServerLevel/gameEvent(GameEvent, Vec3, GameEvent.Context)/block", """
                // Paper start - Prevent GameEvents being fired from unloaded chunks
                if (this.getChunkIfLoadedImmediately((Mth.floor(emitterPos.x) >> 4), (Mth.floor(emitterPos.z) >> 4)) == null) {
                    return;
                }
                // Paper end - Prevent GameEvents being fired from unloaded chunks
        """);
        source.insert("before ServerLevel/sendBlockUpdated(BlockPos, BlockState, BlockState, int)/voxelshape", """
                if(this.paperConfig().misc.updatePathfindingOnBlockUpdate) { // Paper - option to disable pathfinding updates
        """);
        source.insert("tail ServerLevel/sendBlockUpdated(BlockPos, BlockState, BlockState, int)", """
                } // Paper - option to disable pathfinding updates
        """);
        source.insert("after ServerLevel/updateNeighborsAt(BlockPos, Block)/pos", """
                if (captureBlockStates) { return; } // Paper - Cancel all physics during placement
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
        source.replace("after ServerLevel/getMapData(String)/id", "after ServerLevel/getMapData(String)/assignment", """
                // Paper start - Call missing map initialize event and set id
                final DimensionDataStorage storage = this.getServer().overworld().getDataStorage();

                final net.minecraft.world.level.saveddata.SavedData existing = storage.cache.get(id);
                if (existing == null && !storage.cache.containsKey(id)) {
                    final net.minecraft.world.level.saveddata.SavedData.Factory<MapItemSavedData> factory = MapItemSavedData.factory();
                    final MapItemSavedData map = storage.readSavedData(factory.deserializer(), factory.type(), id);
                    storage.cache.put(id, map);
                    if (map != null) {
                        map.id = id;
                        new MapInitializeEvent(map.mapView).callEvent();
                        return map;
                    }
                } else if (existing instanceof MapItemSavedData mapItemSavedData) {
                    mapItemSavedData.id = id;
        """);
        source.replace("after ServerLevel/getMapData(String)/if", "tail ServerLevel/getMapData(String)", """

                return existing instanceof MapItemSavedData data ? data : null;
                // Paper end - Call missing map initialize event and set id
        """);
        source.insert("before ServerLevel/setDefaultSpawnPos(BlockPos, float)", """
            // Paper start - Configurable Keep Spawn Loaded range per world
            public void addTicketsForSpawn(int radiusInBlocks, BlockPos spawn) {
                // In order to respect vanilla behavior, which is ensuring everything but the spawn border can tick, we add tickets
                // with level 31 for the non-border spawn chunks
                ServerChunkCache chunkproviderserver = this.getChunkSource();
                int tickRadius = radiusInBlocks - 16;

                // add ticking chunks
                for (int x = -tickRadius; x <= tickRadius; x += 16) {
                    for (int z = -tickRadius; z <= tickRadius; z += 16) {
                        // radius of 2 will have the current chunk be level 31
                        chunkproviderserver.addRegionTicket(TicketType.START, new ChunkPos(spawn.offset(x, 0, z)), 2, Unit.INSTANCE);
                    }
                }

                // add border chunks

                // add border along x axis (including corner chunks)
                for (int x = -radiusInBlocks; x <= radiusInBlocks; x += 16) {
                    // top
                    chunkproviderserver.addRegionTicket(TicketType.START, new ChunkPos(spawn.offset(x, 0, radiusInBlocks)), 1, Unit.INSTANCE); // level 32
                    // bottom
                    chunkproviderserver.addRegionTicket(TicketType.START, new ChunkPos(spawn.offset(x, 0, -radiusInBlocks)), 1, Unit.INSTANCE); // level 32
                }

                // add border along z axis (excluding corner chunks)
                for (int z = -radiusInBlocks + 16; z < radiusInBlocks; z += 16) {
                    // right
                    chunkproviderserver.addRegionTicket(TicketType.START, new ChunkPos(spawn.offset(radiusInBlocks, 0, z)), 1, Unit.INSTANCE); // level 32
                    // left
                    chunkproviderserver.addRegionTicket(TicketType.START, new ChunkPos(spawn.offset(-radiusInBlocks, 0, z)), 1, Unit.INSTANCE); // level 32
                }
            }
            public void removeTicketsForSpawn(int radiusInBlocks, BlockPos spawn) {
                // In order to respect vanilla behavior, which is ensuring everything but the spawn border can tick, we added tickets
                // with level 31 for the non-border spawn chunks
                ServerChunkCache chunkproviderserver = this.getChunkSource();
                int tickRadius = radiusInBlocks - 16;

                // remove ticking chunks
                for (int x = -tickRadius; x <= tickRadius; x += 16) {
                    for (int z = -tickRadius; z <= tickRadius; z += 16) {
                        // radius of 2 will have the current chunk be level 31
                        chunkproviderserver.removeRegionTicket(TicketType.START, new ChunkPos(spawn.offset(x, 0, z)), 2, Unit.INSTANCE);
                    }
                }

                // remove border chunks

                // remove border along x axis (including corner chunks)
                for (int x = -radiusInBlocks; x <= radiusInBlocks; x += 16) {
                    // top
                    chunkproviderserver.removeRegionTicket(TicketType.START, new ChunkPos(spawn.offset(x, 0, radiusInBlocks)), 1, Unit.INSTANCE); // level 32
                    // bottom
                    chunkproviderserver.removeRegionTicket(TicketType.START, new ChunkPos(spawn.offset(x, 0, -radiusInBlocks)), 1, Unit.INSTANCE); // level 32
                }

                // remove border along z axis (excluding corner chunks)
                for (int z = -radiusInBlocks + 16; z < radiusInBlocks; z += 16) {
                    // right
                    chunkproviderserver.removeRegionTicket(TicketType.START, new ChunkPos(spawn.offset(radiusInBlocks, 0, z)), 1, Unit.INSTANCE); // level 32
                    // left
                    chunkproviderserver.removeRegionTicket(TicketType.START, new ChunkPos(spawn.offset(-radiusInBlocks, 0, z)), 1, Unit.INSTANCE); // level 32
                }
            }
            // Paper end - Configurable Keep Spawn Loaded range per world

        """);
        source.replace("head ServerLevel/setDefaultSpawnPos(BlockPos, float)", "after ServerLevel/setDefaultSpawnPos(BlockPos, float)/new BlockPos", """
                // Paper start - Configurable Keep Spawn Loaded range per world
                BlockPos prevSpawn = this.getSharedSpawnPos();
                Location prevSpawnLoc = this.getWorld().getSpawnLocation(); // Paper - Call SpawnChangeEvent
                //ChunkCoordIntPair chunkcoordintpair = new ChunkCoordIntPair(new BlockPosition(this.worldData.a(), 0, this.worldData.c()));
        """);
        source.replace("after ServerLevel/setDefaultSpawnPos(BlockPos, float)/call setSpawn", "before ServerLevel/setDefaultSpawnPos(BlockPos, float)/call getServer", """
                new org.bukkit.event.world.SpawnChangeEvent(this.getWorld(), prevSpawnLoc).callEvent(); // Paper - Call SpawnChangeEvent
                if (this.keepSpawnInMemory) {
                    // if this keepSpawnInMemory is false a plugin has already removed our tickets, do not re-add
                    this.removeTicketsForSpawn(this.paperConfig().spawn.keepSpawnLoadedRange * 16, prevSpawn);
                    this.addTicketsForSpawn(this.paperConfig().spawn.keepSpawnLoadedRange * 16, pos);
                }
        """);
        source.insert("before ServerLevel/onBlockStateChange(BlockPos, BlockState, BlockState)/call add", """
                            // Paper start - Remove stale POIs
                            if (optional.isEmpty() && this.getPoiManager().exists(blockposition1, poiType -> true)) {
                                this.getPoiManager().remove(blockposition1);
                            }
                            // Paper end - Remove stale POIs
        """);
        source.replace("before ServerLevel/saveDebugReport(Path)/call gatherStats", "before ServerLevel/saveDebugReport(Path)/call size", """
                    bufferedwriter.write(String.format(Locale.ROOT, "entities: %s\\n", this.entityLookup.getDebugInfo())); // Paper - rewrite chunk system
        """);
        source.replace("before ServerLevel/saveDebugReport(Path)/call dumpChunks", "before ServerLevel/saveDebugReport(Path)/throwable4", """
                    //playerchunkmap.dumpChunks(bufferedwriter2); // Paper - rewrite chunk system
        """);
        source.replace("before ServerLevel/saveDebugReport(Path)/call dumpSections", "before ServerLevel/saveDebugReport(Path)/throwable6", """
                    //this.entityManager.dumpSections(bufferedwriter3); // Paper - rewrite chunk system
        """);
        source.replace("ServerLevel/getWatchdogStats()/entity", """
                return String.format(Locale.ROOT, "players: %s, entities: %s [%s], block_entities: %d [%s], block_ticks: %d, fluid_ticks: %d, chunk_source: %s", this.players.size(), this.entityLookup.getDebugInfo(), ServerLevel.getTypeCount(this.entityLookup.getAll(), (entity) -> { // Paper - rewrite chunk system
        """);
        source.replace("before ServerLevel/getEntities()/return", "tail ServerLevel/getEntities()", """
                return this.entityLookup; // Paper - rewrite chunk system
        """);
        source.replace("before ServerLevel/addLegacyChunkEntities(Stream<Entity>)", "tail ServerLevel/addLegacyChunkEntities(Stream<Entity>)", """
            public void addLegacyChunkEntities(Stream<Entity> entities, ChunkPos forChunk) { // Paper - rewrite chunk system
                this.entityLookup.addLegacyChunkEntities(entities.toList(), forChunk); // Paper - rewrite chunk system
        """);
        source.replace("before ServerLevel/addWorldGenChunkEntities(Stream<Entity>)", "tail ServerLevel/addWorldGenChunkEntities(Stream<Entity>)", """
            public void addWorldGenChunkEntities(Stream<Entity> entities, ChunkPos forChunk) { // Paper - rewrite chunk system
                this.entityLookup.addWorldGenChunkEntities(entities.toList(), forChunk); // Paper - rewrite chunk system
        """);
        source.replace("after ServerLevel/close()/use super", "tail ServerLevel/close()", """
                //this.entityManager.close(); // Paper - rewrite chunk system
        """);
        source.replace("before ServerLevel/gatherChunkSourceStats()/plus", "tail ServerLevel/gatherChunkSourceStats()", """
                return "Chunks[S] W: " + s + " E: " + this.entityLookup.getDebugInfo(); // Paper - rewrite chunk system
        """);
        source.replace("head ServerLevel/areEntitiesLoaded(long)", "tail ServerLevel/areEntitiesLoaded(long)", """
                // Paper start - rewrite chunk system
                return this.getChunkIfLoadedImmediately(ChunkPos.getX(chunkPos), ChunkPos.getZ(chunkPos)) != null;
                // Paper end - rewrite chunk system
        """);
        source.replace("head ServerLevel/isPositionTickingWithEntitiesLoaded(long)", "tail ServerLevel/isPositionTickingWithEntitiesLoaded(long)", """
                // Paper start - optimize is ticking ready type functions
                io.papermc.paper.chunk.system.scheduling.NewChunkHolder chunkHolder = this.chunkTaskScheduler.chunkHolderManager.getChunkHolder(chunkPos);
                // isTicking implies the chunk is loaded, and the chunk is loaded now implies the entities are loaded
                return chunkHolder != null && chunkHolder.isTickingReady();
                // Paper end
        """);
        source.replace("head ServerLevel/isPositionEntityTicking(BlockPos)", "tail ServerLevel/isPositionEntityTicking(BlockPos)", """
                // Paper start - rewrite chunk system
                io.papermc.paper.chunk.system.scheduling.NewChunkHolder chunkHolder = this.chunkTaskScheduler.chunkHolderManager.getChunkHolder(io.papermc.paper.util.CoordinateUtils.getChunkKey(pos));
                return chunkHolder != null && chunkHolder.isEntityTickingReady();
                // Paper end - rewrite chunk system
        """);
        source.replace("head ServerLevel/isNaturalSpawningAllowed(BlockPos)", "tail ServerLevel/isNaturalSpawningAllowed(BlockPos)", """
                // Paper start - rewrite chunk system
                io.papermc.paper.chunk.system.scheduling.NewChunkHolder chunkHolder = this.chunkTaskScheduler.chunkHolderManager.getChunkHolder(io.papermc.paper.util.CoordinateUtils.getChunkKey(pos));
                return chunkHolder != null && chunkHolder.isEntityTickingReady();
                // Paper end - rewrite chunk system
        """);
        source.replace("head ServerLevel/isNaturalSpawningAllowed(ChunkPos)", "tail ServerLevel/isNaturalSpawningAllowed(ChunkPos)", """
                // Paper start - rewrite chunk system
                io.papermc.paper.chunk.system.scheduling.NewChunkHolder chunkHolder = this.chunkTaskScheduler.chunkHolderManager.getChunkHolder(io.papermc.paper.util.CoordinateUtils.getChunkKey(pos));
                return chunkHolder != null && chunkHolder.isEntityTickingReady();
                // Paper end - rewrite chunk system
        """);
        source.replace("ServerLevel/fillReportDetails(CrashReport)/call count", """
                    return String.valueOf(this.entityLookup.getAllCopy().length); // Paper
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
        source.replace("after ServerLevel/EntityCallbacks/onTrackingStart(Entity)/call catchOp", "after ServerLevel/EntityCallbacks/onTrackingStart(Entity)/call addEntity", """
                    // ServerLevel.this.getChunkSource().addEntity(entity); // Paper - ignore and warn about illegal addEntity calls instead of crashing server; moved down below valid=true
        """);
        source.replace("before ServerLevel/EntityCallbacks/onTrackingStart(Entity)/access isUpdatingNavigations", "before ServerLevel/EntityCallbacks/onTrackingStart(Entity)/s", """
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
        source.replace("before ServerLevel/EntityCallbacks/onTrackingEnd(Entity)/access isUpdatingNavigations", "before ServerLevel/EntityCallbacks/onTrackingEnd(Entity)/s", """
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
