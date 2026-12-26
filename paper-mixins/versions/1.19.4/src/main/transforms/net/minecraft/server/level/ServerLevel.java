package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerLevel implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access Lists", """
        import co.aikar.timings.TimingHistory; // Paper
        """);
        source.insert("after access resources", """
        import io.papermc.paper.util.MCUtil;
        """);
        source.replace("after access WeatherType", "after access SpigotTimings", "");
        source.replace("after access TimeSkipEvent", "before ServerLevel", """
        // CraftBukkit end
        import it.unimi.dsi.fastutil.ints.IntArrayList; // Paper

        """);
        source.replace("after ServerLevel/entityTickList", "after ServerLevel/entityManager", """
            //public final PersistentEntitySectionManager<Entity> entityManager; // Paper - rewrite chunk system
        """);
        source.insert("after ServerLevel/tickTime", """
            public long lastMidTickExecuteFailure; // Paper - execute chunk tasks mid tick
        """);
        source.insert("after ServerLevel/uuid", """
            public boolean hasPhysicsEvent = true; // Paper
            public boolean hasEntityMoveEvent = false; // Paper
            private final alternate.current.wire.WireHandler wireHandler = new alternate.current.wire.WireHandler(this); // Paper - optimize redstone (Alternate Current)
            public static Throwable getAddToWorldStackTrace(Entity entity) {
                final Throwable thr = new Throwable(entity + " Added to world at " + new java.util.Date());
                io.papermc.paper.util.StacktraceDeobfuscator.INSTANCE.deobfuscateThrowable(thr);
                return thr;
            }
        """);
        source.replace("before ServerLevel/getChunkIfLoaded(int, int)", "tail ServerLevel/getChunkIfLoaded(int, int)", """
            @Override public LevelChunk getChunkIfLoaded(int x, int z) { // Paper - this was added in world too but keeping here for NMS ABI
                return this.chunkSource.getChunkAtIfLoadedImmediately(x, z); // Paper
        """);
        source.replace("after ServerLevel/getTypeKey()", "before ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, PrimaryLevelData, ResourceKey<Level>, LevelStem, ChunkProgressListener, boolean, long, List<CustomSpawner>, boolean, org.bukkit.World.Environment, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider)", """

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
                if (Thread.currentThread() != this.thread) {
                    this.getChunkSource().mainThreadProcessor.execute(() -> {
                        this.loadChunksForMoveAsync(axisalignedbb, priority, onLoad);
                    });
                    return;
                }
                List<net.minecraft.world.level.chunk.ChunkAccess> ret = new java.util.ArrayList<>();
                IntArrayList ticketLevels = new IntArrayList();

                int minBlockX = Mth.floor(axisalignedbb.minX - 1.0E-7D) - 3;
                int maxBlockX = Mth.floor(axisalignedbb.maxX + 1.0E-7D) + 3;

                int minBlockZ = Mth.floor(axisalignedbb.minZ - 1.0E-7D) - 3;
                int maxBlockZ = Mth.floor(axisalignedbb.maxZ + 1.0E-7D) + 3;

                int minChunkX = minBlockX >> 4;
                int maxChunkX = maxBlockX >> 4;

                int minChunkZ = minBlockZ >> 4;
                int maxChunkZ = maxBlockZ >> 4;

                ServerChunkCache chunkProvider = this.getChunkSource();

                int requiredChunks = (maxChunkX - minChunkX + 1) * (maxChunkZ - minChunkZ + 1);
                int[] loadedChunks = new int[1];

                Long holderIdentifier = Long.valueOf(chunkProvider.chunkFutureAwaitCounter++);

                java.util.function.Consumer<net.minecraft.world.level.chunk.ChunkAccess> consumer = (net.minecraft.world.level.chunk.ChunkAccess chunk) -> {
                    if (chunk != null) {
                        int ticketLevel = Math.max(33, chunkProvider.chunkMap.getUpdatingChunkIfPresent(chunk.getPos().toLong()).getTicketLevel());
                        ret.add(chunk);
                        ticketLevels.add(ticketLevel);
                        chunkProvider.addTicketAtLevel(TicketType.FUTURE_AWAIT, chunk.getPos(), ticketLevel, holderIdentifier);
                    }
                    if (++loadedChunks[0] == requiredChunks) {
                        try {
                            onLoad.accept(java.util.Collections.unmodifiableList(ret));
                        } finally {
                            for (int i = 0, len = ret.size(); i < len; ++i) {
                                ChunkPos chunkPos = ret.get(i).getPos();
                                int ticketLevel = ticketLevels.getInt(i);

                                chunkProvider.addTicketAtLevel(TicketType.UNKNOWN, chunkPos, ticketLevel, chunkPos);
                                chunkProvider.removeTicketAtLevel(TicketType.FUTURE_AWAIT, chunkPos, ticketLevel, holderIdentifier);
                            }
                        }
                    }
                };

                for (int cx = minChunkX; cx <= maxChunkX; ++cx) {
                    for (int cz = minChunkZ; cz <= maxChunkZ; ++cz) {
                        io.papermc.paper.chunk.system.ChunkSystem.scheduleChunkLoad(
                            this, cx, cz, net.minecraft.world.level.chunk.ChunkStatus.FULL, true, priority, consumer
                        );
                    }
                }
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
            // Paper end - rewrite chunk system
            // Paper start
            @Override
            public boolean hasChunk(int chunkX, int chunkZ) {
                return this.getChunkSource().getChunkAtIfLoadedImmediately(chunkX, chunkZ) != null;
            }
            // Paper end

            // Paper start - optimise getPlayerByUUID
            @Nullable
            @Override
            public Player getPlayerByUUID(UUID uuid) {
                final Player player = this.getServer().getPlayerList().getPlayer(uuid);
                return player != null && player.level == this ? player : null;
            }
            // Paper end

            // Paper start - optimise checkDespawn
            public final List<ServerPlayer> playersAffectingSpawning = new java.util.ArrayList<>();
            // Paper end - optimise checkDespawn
            // Paper start - optimise get nearest players for entity AI
            @Override
            public final ServerPlayer getNearestPlayer(net.minecraft.world.entity.ai.targeting.TargetingConditions condition, @Nullable LivingEntity source,
                                                       double centerX, double centerY, double centerZ) {
                com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<ServerPlayer> nearby;
                nearby = this.getChunkSource().chunkMap.playerGeneralAreaMap.getObjectsInRange(Mth.floor(centerX) >> 4, Mth.floor(centerZ) >> 4);

                if (nearby == null) {
                    return null;
                }

                Object[] backingSet = nearby.getBackingSet();

                double closestDistanceSquared = Double.MAX_VALUE;
                ServerPlayer closest = null;

                for (int i = 0, len = backingSet.length; i < len; ++i) {
                    Object _player = backingSet[i];
                    if (!(_player instanceof ServerPlayer)) {
                        continue;
                    }
                    ServerPlayer player = (ServerPlayer)_player;

                    double distanceSquared = player.distanceToSqr(centerX, centerY, centerZ);
                    if (distanceSquared < closestDistanceSquared && condition.test(source, player)) {
                        closest = player;
                        closestDistanceSquared = distanceSquared;
                    }
                }

                return closest;
            }

            @Override
            public Player getNearestPlayer(net.minecraft.world.entity.ai.targeting.TargetingConditions pathfindertargetcondition, LivingEntity entityliving) {
                return this.getNearestPlayer(pathfindertargetcondition, entityliving, entityliving.getX(), entityliving.getY(), entityliving.getZ());
            }

            @Override
            public Player getNearestPlayer(net.minecraft.world.entity.ai.targeting.TargetingConditions pathfindertargetcondition,
                                           double d0, double d1, double d2) {
                return this.getNearestPlayer(pathfindertargetcondition, null, d0, d1, d2);
            }

            @Override
            public List<Player> getNearbyPlayers(net.minecraft.world.entity.ai.targeting.TargetingConditions condition, LivingEntity source, AABB axisalignedbb) {
                com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<ServerPlayer> nearby;
                double centerX = (axisalignedbb.maxX + axisalignedbb.minX) * 0.5;
                double centerZ = (axisalignedbb.maxZ + axisalignedbb.minZ) * 0.5;
                nearby = this.getChunkSource().chunkMap.playerGeneralAreaMap.getObjectsInRange(Mth.floor(centerX) >> 4, Mth.floor(centerZ) >> 4);

                List<Player> ret = new java.util.ArrayList<>();

                if (nearby == null) {
                    return ret;
                }

                Object[] backingSet = nearby.getBackingSet();

                for (int i = 0, len = backingSet.length; i < len; ++i) {
                    Object _player = backingSet[i];
                    if (!(_player instanceof ServerPlayer)) {
                        continue;
                    }
                    ServerPlayer player = (ServerPlayer)_player;

                    if (axisalignedbb.contains(player.getX(), player.getY(), player.getZ()) && condition.test(source, player)) {
                        ret.add(player);
                    }
                }

                return ret;
            }
            // Paper end - optimise get nearest players for entity AI

            // Add env and gen to constructor, IWorldDataServer -> WorldDataServer
        """);
        source.replace("ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, PrimaryLevelData, ResourceKey<Level>, LevelStem, ChunkProgressListener, boolean, long, List<CustomSpawner>, boolean, org.bukkit.World.Environment, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider)/call type", """
                super(iworlddataserver, resourcekey, minecraftserver.registryAccess(), worlddimension.type(), minecraftserver::getProfiler, false, flag, i, minecraftserver.getMaxChainedNeighborUpdates(), gen, biomeProvider, env, spigotConfig -> minecraftserver.paperConfigurations.createWorldConfig(io.papermc.paper.configuration.PaperConfigurations.createWorldContextMap(convertable_conversionsession.levelDirectory.path(), iworlddataserver.getLevelName(), resourcekey.location(), spigotConfig)), executor); // Paper - Async-Anti-Xray - Pass executor
        """);
        source.replace("after ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, PrimaryLevelData, ResourceKey<Level>, LevelStem, ChunkProgressListener, boolean, long, List<CustomSpawner>, boolean, org.bukkit.World.Environment, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider)/datafixer", "after ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, PrimaryLevelData, ResourceKey<Level>, LevelStem, ChunkProgressListener, boolean, long, List<CustomSpawner>, boolean, org.bukkit.World.Environment, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider)/call resolve", """
                this.entityStorage = new EntityRegionFileStorage(convertable_conversionsession.getDimensionPath(resourcekey).resolve("entities"), flag2); // Paper - rewrite chunk system  //EntityPersistentStorage<Entity> entitypersistentstorage = new EntityStorage(this, convertable_conversionsession.getDimensionPath(resourcekey).resolve("entities"), datafixer, flag2, minecraftserver);
        """);
        source.replace("before ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, PrimaryLevelData, ResourceKey<Level>, LevelStem, ChunkProgressListener, boolean, long, List<CustomSpawner>, boolean, org.bukkit.World.Environment, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider)/new ServerLevel.EntityCallbacks", "before ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, PrimaryLevelData, ResourceKey<Level>, LevelStem, ChunkProgressListener, boolean, long, List<CustomSpawner>, boolean, org.bukkit.World.Environment, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider)/structuretemplatemanager", """
                // this.entityManager = new PersistentEntitySectionManager<>(Entity.class, new ServerLevel.EntityCallbacks(), entitypersistentstorage, this.entitySliceManager); // Paper // Paper - rewrite chunk system
        """);
        source.replace("after ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, PrimaryLevelData, ResourceKey<Level>, LevelStem, ChunkProgressListener, boolean, long, List<CustomSpawner>, boolean, org.bukkit.World.Environment, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider)/k", "after ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, PrimaryLevelData, ResourceKey<Level>, LevelStem, ChunkProgressListener, boolean, long, List<CustomSpawner>, boolean, org.bukkit.World.Environment, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider)/persistententitysectionmanager", """
                //PersistentEntitySectionManager persistententitysectionmanager = this.entityManager; // Paper - rewrite chunk system
        """);
        source.replace("before ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, PrimaryLevelData, ResourceKey<Level>, LevelStem, ChunkProgressListener, boolean, long, List<CustomSpawner>, boolean, org.bukkit.World.Environment, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider)/call requireNonNull", "before ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, PrimaryLevelData, ResourceKey<Level>, LevelStem, ChunkProgressListener, boolean, long, List<CustomSpawner>, boolean, org.bukkit.World.Environment, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider)/call overworld", """
                //Objects.requireNonNull(this.entityManager); // Paper - rewrite chunk system
                this.chunkSource = new ServerChunkCache(this, convertable_conversionsession, datafixer, structuretemplatemanager, executor, chunkgenerator, j, k, flag2, worldloadlistener, null, () -> { // Paper - rewrite chunk system
        """);
        source.replace("ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, PrimaryLevelData, ResourceKey<Level>, LevelStem, ChunkProgressListener, boolean, long, List<CustomSpawner>, boolean, org.bukkit.World.Environment, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider)/call randomState", """
                this.structureCheck = new StructureCheck(this.chunkSource.chunkScanner(), this.registryAccess(), minecraftserver.getStructureManager(), this.getTypeKey(), chunkgenerator, this.chunkSource.randomState(), this, chunkgenerator.getBiomeSource(), l, datafixer); // Paper - Fix missing CB diff
        """);
        source.insert("tail ServerLevel/<init>(MinecraftServer, Executor, LevelStorageSource.LevelStorageAccess, PrimaryLevelData, ResourceKey<Level>, LevelStem, ChunkProgressListener, boolean, long, List<CustomSpawner>, boolean, org.bukkit.World.Environment, org.bukkit.generator.ChunkGenerator, org.bukkit.generator.BiomeProvider)", """

                this.chunkTaskScheduler = new io.papermc.paper.chunk.system.scheduling.ChunkTaskScheduler(this, io.papermc.paper.chunk.system.scheduling.ChunkTaskScheduler.workerThreads); // Paper - rewrite chunk system
                this.entityLookup = new io.papermc.paper.chunk.system.entity.EntityLookup(this, new EntityCallbacks()); // Paper - rewrite chunk system
        """);
        source.replace("before ServerLevel/setWeatherParameters(int, int, boolean, boolean)/call setRaining", "tail ServerLevel/setWeatherParameters(int, int, boolean, boolean)", """
                this.serverLevelData.setRaining(raining, org.bukkit.event.weather.WeatherChangeEvent.Cause.COMMAND); // Paper
                this.serverLevelData.setThundering(thundering, org.bukkit.event.weather.ThunderChangeEvent.Cause.COMMAND); // Paper
        """);
        source.insert("head ServerLevel/tick(BooleanSupplier)", """
                // Paper start - optimise checkDespawn
                this.playersAffectingSpawning.clear();
                for (ServerPlayer player : this.players) {
                    if (net.minecraft.world.entity.EntitySelector.PLAYER_AFFECTS_SPAWNING.test(player)) {
                        this.playersAffectingSpawning.add(player);
                    }
                }
                // Paper end - optimise checkDespawn
        """);
        source.replace("after ServerLevel/tick(BooleanSupplier)/call popPush [2/6]", "before ServerLevel/tick(BooleanSupplier)/call isDebug", """
                timings.scheduledBlocks.startTiming(); // Paper
        """);
        source.replace("after ServerLevel/tick(BooleanSupplier)/if [6/14]", "after ServerLevel/tick(BooleanSupplier)/call stopTiming [1/4]", """
                timings.scheduledBlocks.stopTiming(); // Paper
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
        source.replace("ServerLevel/tickChunk(LevelChunk, int)/blockposition", """
                final BlockPos.MutableBlockPos blockposition = this.chunkTickMutablePosition; // Paper - use mutable to reduce allocation rate, final to force compile fail on change
        """);
        source.replace("before ServerLevel/tickChunk(LevelChunk, int)/call isThundering", "before ServerLevel/tickChunk(LevelChunk, int)/call isRainingAt", """
                if (!this.paperConfig().environment.disableThunder && flag && this.isThundering() && this.spigotConfig.thunderChance > 0 && this.random.nextInt(this.spigotConfig.thunderChance) == 0) { // Spigot // Paper - disable thunder
                    blockposition.set(this.findLightningTargetAround(this.getBlockRandomPos(j, 0, k, 15))); // Paper
        """);
        source.replace("ServerLevel/tickChunk(LevelChunk, int)/flag1", """
                        boolean flag1 = this.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING) && this.random.nextDouble() < (double) difficultydamagescaler.getEffectiveDifficulty() * this.paperConfig().entities.spawning.skeletonHorseThunderSpawnChance.or(0.01D) && !this.getBlockState(blockposition.below()).is(Blocks.LIGHTNING_ROD); // Paper
        """);
        source.replace("before ServerLevel/tickChunk(LevelChunk, int)/if [6/16]", "before ServerLevel/tickChunk(LevelChunk, int)/biomebase", """
                if (!this.paperConfig().environment.disableIceAndSnow && this.random.nextInt(16) == 0) { // Paper - Disable ice and snow
                    // Paper start - optimise chunk ticking
                    this.getRandomBlockPosition(j, 0, k, 15, blockposition);
                    int normalY = chunk.getHeight(Heightmap.Types.MOTION_BLOCKING, blockposition.getX() & 15, blockposition.getZ() & 15) + 1;
                    int downY = normalY - 1;
                    blockposition.setY(normalY);
                    // Paper end
        """);
        source.replace("before ServerLevel/tickChunk(LevelChunk, int)/call shouldFreeze", "after ServerLevel/tickChunk(LevelChunk, int)/access ICE", """
                    // Paper start - optimise chunk ticking
                    blockposition.setY(downY);
                    if (biomebase.shouldFreeze(this, blockposition)) {
                        org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockFormEvent(this, blockposition, Blocks.ICE.defaultBlockState(), null); // CraftBukkit
                        // Paper end
        """);
        source.insert("before ServerLevel/tickChunk(LevelChunk, int)/call shouldSnow", """
                        blockposition.setY(normalY); // Paper
        """);
        source.insert("after ServerLevel/tickChunk(LevelChunk, int)/if [9/16]", """
                        blockposition.setY(downY); // Paper
        """);
        source.replace("ServerLevel/tickChunk(LevelChunk, int)/biomebase_precipitation", """
                        Biome.Precipitation biomebase_precipitation = biomebase.getPrecipitationAt(blockposition); // Paper
        """);
        source.replace("ServerLevel/tickChunk(LevelChunk, int)/iblockdata2", """
                            BlockState iblockdata2 = this.getBlockState(blockposition); // Paper
        """);
        source.replace("ServerLevel/tickChunk(LevelChunk, int)/call getBlock", """
                            iblockdata2.getBlock().handlePrecipitation(iblockdata2, this, blockposition, biomebase_precipitation); // Paper
        """);
        source.replace("before ServerLevel/tickChunk(LevelChunk, int)/call popPush [2/2]", "before ServerLevel/tickChunk(LevelChunk, int)/if [13/16]", """
                // Paper start - optimise random block ticking
                gameprofilerfiller.popPush("randomTick");
                timings.chunkTicksBlocks.startTiming(); // Paper
        """);
        source.replace("before ServerLevel/tickChunk(LevelChunk, int)/array_type", "after ServerLevel/tickChunk(LevelChunk, int)/j1", """
                    LevelChunkSection[] sections = chunk.getSections();
                    int minSection = io.papermc.paper.util.WorldUtil.getMinSection(this);
                    for (int sectionIndex = 0; sectionIndex < sections.length; ++sectionIndex) {
                        LevelChunkSection section = sections[sectionIndex];
                        if (section == null || section.tickingList.size() == 0) {
                            continue;
                        }
        """);
        source.replace("before ServerLevel/tickChunk(LevelChunk, int)/k1", "after ServerLevel/tickChunk(LevelChunk, int)/chunksection", """
                        int yPos = (sectionIndex + minSection) << 4;
                        for (int a = 0; a < randomTickSpeed; ++a) {
                            int tickingBlocks = section.tickingList.size();
                            int index = this.randomTickRandom.nextInt(16 * 16 * 16);
                            if (index >= tickingBlocks) {
                                continue;
                            }
        """);
        source.replace("before ServerLevel/tickChunk(LevelChunk, int)/if [14/16]", "after ServerLevel/tickChunk(LevelChunk, int)/l1", """
                            long raw = section.tickingList.getRaw(index);
                            int location = com.destroystokyo.paper.util.maplist.IBlockDataList.getLocationFromRaw(raw);
                            int randomX = location & 15;
                            int randomY = ((location >>> (4 + 4)) & 255) | yPos;
                            int randomZ = (location >>> 4) & 15;
        """);
        source.replace("before ServerLevel/tickChunk(LevelChunk, int)/block [18/20]", "after ServerLevel/tickChunk(LevelChunk, int)/blockposition2", """
                            BlockPos blockposition2 = blockposition.set(j + randomX, randomY, k + randomZ);
                            BlockState iblockdata = com.destroystokyo.paper.util.maplist.IBlockDataList.getBlockDataFromRaw(raw);
        """);
        source.replace("before ServerLevel/tickChunk(LevelChunk, int)/call push [2/2]", "tail ServerLevel/tickChunk(LevelChunk, int)/block [17/20]", """
                            iblockdata.randomTick(this, blockposition2, this.randomTickRandom);
                            // We drop the fluid tick since LAVA is ALREADY TICKED by the above method (See LiquidBlock).
                            // TODO CHECK ON UPDATE (ping the Canadian)
        """);
        source.replace("after ServerLevel/tickChunk(LevelChunk, int)/if [13/16]", "before ServerLevel/tickChunk(LevelChunk, int)/call pop [2/2]", """
                // Paper end - optimise random block ticking
                timings.chunkTicksBlocks.stopTiming(); // Paper
        """);
        source.insert("head ServerLevel/findLightningTargetAround(BlockPos)", """
                // Paper start
                return this.findLightningTargetAround(pos, false);
            }
            public BlockPos findLightningTargetAround(BlockPos pos, boolean returnNullWhenNoTarget) {
                // Paper end
        """);
        source.replace("after ServerLevel/findLightningTargetAround(BlockPos)/entityliving", "after ServerLevel/findLightningTargetAround(BlockPos)/not_equal_to", """
                        return entityliving != null && entityliving.isAlive() && this.canSeeSky(entityliving.blockPosition()) && !entityliving.isSpectator(); // Paper - Fix lightning being able to hit spectators (MC-262422)
        """);
        source.insert("before ServerLevel/findLightningTargetAround(BlockPos)/minus", """
                        if (returnNullWhenNoTarget) return null; // Paper
        """);
        source.replace("before ServerLevel/advanceWeatherCycle()/call setThundering", "after ServerLevel/advanceWeatherCycle()/call setRaining", """
                        this.serverLevelData.setThundering(flag1, org.bukkit.event.weather.ThunderChangeEvent.Cause.NATURAL); // Paper
                        this.serverLevelData.setRaining(flag2, org.bukkit.event.weather.WeatherChangeEvent.Cause.NATURAL); // Paper
        """);
        source.replace("ServerLevel/resetWeatherCycle()/call setRaining", """
                this.serverLevelData.setRaining(false, org.bukkit.event.weather.WeatherChangeEvent.Cause.SLEEP); // Paper - when passing the night
        """);
        source.replace("ServerLevel/resetWeatherCycle()/call setThundering", """
                this.serverLevelData.setThundering(false, org.bukkit.event.weather.ThunderChangeEvent.Cause.SLEEP); // Paper - when passing the night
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
            // Paper start - derived from below
            public void saveIncrementally(boolean doFull) {
                ServerChunkCache chunkproviderserver = this.getChunkSource();

                if (doFull) {
                    org.bukkit.Bukkit.getPluginManager().callEvent(new org.bukkit.event.world.WorldSaveEvent(getWorld()));
                }

                try (co.aikar.timings.Timing ignored = this.timings.worldSave.startTiming()) {
                    if (doFull) {
                        this.saveLevelData();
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
            // Paper end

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
        source.replace("before ServerLevel/addPlayer(ServerPlayer)/call addNewEntity", "tail ServerLevel/addPlayer(ServerPlayer)", """
                this.entityLookup.addNewEntity(player); // Paper - rewite chunk system
        """);
        source.insert("after ServerLevel/addEntity(Entity, CreatureSpawnEvent.SpawnReason)/call catchOp", """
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
                if (entity.spawnReason == null) entity.spawnReason = spawnReason; // Paper
        """);
        source.insert("after ServerLevel/addEntity(Entity, CreatureSpawnEvent.SpawnReason)/call isRemoved", """
                    // Paper start
                    if (DEBUG_ENTITIES) {
                        io.papermc.paper.util.TraceUtil.dumpTraceForThread("Tried to add entity " + entity + " but it was marked as removed already"); // CraftBukkit
                        getAddToWorldStackTrace(entity).printStackTrace();
                    }
                    // Paper end
        """);
        source.insert("head ServerLevel/addEntity(Entity, CreatureSpawnEvent.SpawnReason)/block [3/4]", """
                    if (entity instanceof net.minecraft.world.entity.item.ItemEntity itemEntity && itemEntity.getItem().isEmpty()) return false; // Paper - Prevent empty items from being added
                    // Paper start - capture all item additions to the world
                    if (captureDrops != null && entity instanceof net.minecraft.world.entity.item.ItemEntity) {
                        captureDrops.add((net.minecraft.world.entity.item.ItemEntity) entity);
                        return true;
                    }
                    // Paper end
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
                            ((org.bukkit.craftbukkit.entity.CraftHumanEntity)h).getHandle().closeUnloadedInventory(org.bukkit.event.inventory.InventoryCloseEvent.Reason.UNLOADED); // Paper
        """);
        source.insert("tail ServerLevel/unload(LevelChunk)/block [3/4]", """
                        // Paper end
        """);
        source.insert("head ServerLevel/gameEvent(GameEvent, Vec3, GameEvent.Context)/block", """
                // Paper start
                if (this.getChunkIfLoadedImmediately((Mth.floor(emitterPos.x) >> 4), (Mth.floor(emitterPos.z) >> 4)) == null) {
                    return;
                }
                // Paper end
        """);
        source.insert("before ServerLevel/sendBlockUpdated(BlockPos, BlockState, BlockState, int)/voxelshape", """
                if(this.paperConfig().misc.updatePathfindingOnBlockUpdate) { // Paper - option to disable pathfinding updates
        """);
        source.insert("tail ServerLevel/sendBlockUpdated(BlockPos, BlockState, BlockState, int)", """
                } // Paper
        """);
        source.insert("after ServerLevel/updateNeighborsAt(BlockPos, Block)/pos", """
                if (captureBlockStates) { return; } // Paper - Cancel all physics during placement
        """);
        source.insert("head ServerLevel/sendParticles(ServerPlayer, T, double, double, double, int, double, double, double, double, boolean)", """
                // Paper start - Particle API Expansion
                return sendParticles(players, sender, t0, d0, d1, d2, i, d3, d4, d5, d6, force);
            }
            public <T extends ParticleOptions> int sendParticles(List<ServerPlayer> receivers, ServerPlayer sender, T t0, double d0, double d1, double d2, int i, double d3, double d4, double d5, double d6, boolean force) {
                // Paper end
        """);
        source.replace("before ServerLevel/sendParticles(ServerPlayer, T, double, double, double, int, double, double, double, double, boolean)/k", "after ServerLevel/sendParticles(ServerPlayer, T, double, double, double, int, double, double, double, double, boolean)/call get", """
                for (Player entityhuman : receivers) { // Paper - Particle API Expansion
                    ServerPlayer entityplayer = (ServerPlayer) entityhuman; // Paper - Particle API Expansion
        """);
        source.insert("before ServerLevel/setDefaultSpawnPos(BlockPos, float)", """
            // Paper start - helper function for configurable spawn radius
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
            // Paper end

        """);
        source.replace("head ServerLevel/setDefaultSpawnPos(BlockPos, float)", "after ServerLevel/setDefaultSpawnPos(BlockPos, float)/new BlockPos", """
                // Paper - configurable spawn radius
                BlockPos prevSpawn = this.getSharedSpawnPos();
                Location prevSpawnLoc = this.getWorld().getSpawnLocation(); // Paper
                //ChunkCoordIntPair chunkcoordintpair = new ChunkCoordIntPair(new BlockPosition(this.worldData.a(), 0, this.worldData.c()));
        """);
        source.replace("after ServerLevel/setDefaultSpawnPos(BlockPos, float)/call setSpawn", "before ServerLevel/setDefaultSpawnPos(BlockPos, float)/call getServer", """
                new org.bukkit.event.world.SpawnChangeEvent(this.getWorld(), prevSpawnLoc).callEvent(); // Paper
                if (this.keepSpawnInMemory) {
                    // if this keepSpawnInMemory is false a plugin has already removed our tickets, do not re-add
                    this.removeTicketsForSpawn(this.paperConfig().spawn.keepSpawnLoadedRange * 16, prevSpawn);
                    this.addTicketsForSpawn(this.paperConfig().spawn.keepSpawnLoadedRange * 16, pos);
                }
        """);
        source.insert("before ServerLevel/onBlockStateChange(BlockPos, BlockState, BlockState)/call add", """
                            // Paper start
                            if (optional.isEmpty() && this.getPoiManager().exists(blockposition1, poiType -> true)) {
                                this.getPoiManager().remove(blockposition1);
                            }
                            // Paper end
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
        source.replace("head ServerLevel/addLegacyChunkEntities(Stream<Entity>)", "tail ServerLevel/addLegacyChunkEntities(Stream<Entity>)", """
                this.entityLookup.addLegacyChunkEntities(entities.toList()); // Paper - rewrite chunk system
        """);
        source.replace("head ServerLevel/addWorldGenChunkEntities(Stream<Entity>)", "tail ServerLevel/addWorldGenChunkEntities(Stream<Entity>)", """
                this.entityLookup.addWorldGenChunkEntities(entities.toList()); // Paper - rewrite chunk system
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
        source.insert("after ServerLevel/enabledFeatures()", """

            // Paper start - optimize redstone (Alternate Current)
            @Override
            public alternate.current.wire.WireHandler getWireHandler() {
                return wireHandler;
            }
            // Paper end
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
                    // Paper end
        """);
        source.replace("after ServerLevel/EntityCallbacks/onTrackingStart(Entity)/call catchOp", "after ServerLevel/EntityCallbacks/onTrackingStart(Entity)/call addEntity", """
                    // ServerLevel.this.getChunkSource().addEntity(entity); // Paper - moved down below valid=true
        """);
        source.replace("before ServerLevel/EntityCallbacks/onTrackingStart(Entity)/access isUpdatingNavigations", "before ServerLevel/EntityCallbacks/onTrackingStart(Entity)/s", """
                        if (false && ServerLevel.this.isUpdatingNavigations) { // Paper
        """);
        source.insert("tail ServerLevel/EntityCallbacks/onTrackingStart(Entity)", """
                    ServerLevel.this.getChunkSource().addEntity(entity);
                    // Paper start - Set origin location when the entity is being added to the world
                    if (entity.getOriginVector() == null) {
                        entity.setOrigin(entity.getBukkitEntity().getLocation());
                    }
                    // Default to current world if unknown, gross assumption but entities rarely change world
                    if (entity.getOriginWorld() == null) {
                        entity.setOrigin(entity.getOriginVector().toLocation(getWorld()));
                    }
                    // Paper end
                    new com.destroystokyo.paper.event.entity.EntityAddToWorldEvent(entity.getBukkitEntity()).callEvent(); // Paper - fire while valid
        """);
        source.insert("head ServerLevel/EntityCallbacks/onTrackingEnd(Entity)/block [7/16]", """
                                            map.decorations.remove(entity.getName().getString()); // Paper
        """);
        source.insert("before ServerLevel/EntityCallbacks/onTrackingEnd(Entity)/h", """
                        // Paper start
                        if (entity.getBukkitEntity() instanceof org.bukkit.inventory.Merchant merchant && merchant.getTrader() != null) {
                            merchant.getTrader().closeInventory(org.bukkit.event.inventory.InventoryCloseEvent.Reason.UNLOADED);
                        }
                        // Paper end
        """);
        source.replace("after ServerLevel/EntityCallbacks/onTrackingEnd(Entity)/h", "after ServerLevel/EntityCallbacks/onTrackingEnd(Entity)/call closeInventory", """
                            h.closeInventory(org.bukkit.event.inventory.InventoryCloseEvent.Reason.UNLOADED); // Paper
        """);
        source.replace("before ServerLevel/EntityCallbacks/onTrackingEnd(Entity)/access isUpdatingNavigations", "before ServerLevel/EntityCallbacks/onTrackingEnd(Entity)/s", """
                        if (false && ServerLevel.this.isUpdatingNavigations) { // Paper
        """);
        source.insert("tail ServerLevel/EntityCallbacks/onTrackingEnd(Entity)", """
                    new com.destroystokyo.paper.event.entity.EntityRemoveFromWorldEvent(entity.getBukkitEntity()).callEvent(); // Paper - fire while valid
        """);
        source.insert("tail ServerLevel", """

            // Paper start
            @Override
            @Nullable
            public Player getGlobalPlayerByUUID(UUID uuid) {
                return this.server.getPlayerList().getPlayer(uuid);
            }
            // Paper end
        """);
    }
}
