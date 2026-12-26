package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkMap implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before import com.google.common.collect.ImmutableList", """
        import co.aikar.timings.Timing; // Paper
        """);
        source.insert("before access Lists", """
        import com.google.common.collect.ComparisonChain; // Paper
        """);
        source.insert("before access progress", """
        import io.papermc.paper.util.MCUtil;
        import net.minecraft.server.MinecraftServer;
        """);
        source.insert("before ChunkMap", """
        import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet; // Paper

        """);
        source.replace("before ChunkMap/updatingChunkMap", "before ChunkMap/level", """
            // Paper - rewrite chunk system
        """);
        source.replace("after ChunkMap/lightEngine", "before ChunkMap/generator", """
            public final BlockableEventLoop<Runnable> mainThreadExecutor; // Paper - public
        """);
        source.replace("ChunkMap/toDrop", """
            // Paper - rewrite chunk system
        """);
        source.replace("after ChunkMap/modified", "after ChunkMap/mainThreadMailbox", """
            // Paper - rewrite chunk system
        """);
        source.replace("after ChunkMap/tickingGenerated", "before ChunkMap/storageName", """
            public final StructureTemplateManager structureTemplateManager; // Paper - rewrite chunk system
        """);
        source.insert("after ChunkMap/viewDistance", """
            public final com.destroystokyo.paper.util.misc.PlayerAreaMap playerMobDistanceMap; // Paper
            public final ReferenceOpenHashSet<ChunkHolder> needsChangeBroadcasting = new ReferenceOpenHashSet<>();
        """);
        source.replace("after ChunkMap/viewDistance", "head ChunkMap/CallbackExecutor", """

            // Paper - rewrite chunk system
            // Paper start - optimise checkDespawn
            public static final int GENERAL_AREA_MAP_SQUARE_RADIUS = 40;
            public static final double GENERAL_AREA_MAP_ACCEPTABLE_SEARCH_RANGE = 16.0 * (GENERAL_AREA_MAP_SQUARE_RADIUS - 1);
            public static final double GENERAL_AREA_MAP_ACCEPTABLE_SEARCH_RANGE_SQUARED = GENERAL_AREA_MAP_ACCEPTABLE_SEARCH_RANGE * GENERAL_AREA_MAP_ACCEPTABLE_SEARCH_RANGE;
            public final com.destroystokyo.paper.util.misc.PlayerAreaMap playerGeneralAreaMap;
            // Paper end - optimise checkDespawn
        """);
        source.replace("ChunkMap/CallbackExecutor/queue", """
            // Paper start - distance maps
            private final com.destroystokyo.paper.util.misc.PooledLinkedHashSets<ServerPlayer> pooledLinkedPlayerHashSets = new com.destroystokyo.paper.util.misc.PooledLinkedHashSets<>();
            public final io.papermc.paper.chunk.PlayerChunkLoader playerChunkManager = new io.papermc.paper.chunk.PlayerChunkLoader(this, this.pooledLinkedPlayerHashSets); // Paper - replace chunk loader
            // Paper start - optimise ChunkMap#anyPlayerCloseEnoughForSpawning
            // A note about the naming used here:
            // Previously, mojang used a "spawn range" of 8 for controlling both ticking and
            // mob spawn range. However, spigot makes the spawn range configurable by
            // checking if the chunk is in the tick range (8) and the spawn range
            // obviously this means a spawn range > 8 cannot be implemented

            // these maps are named after spigot's uses
            public final com.destroystokyo.paper.util.misc.PlayerAreaMap playerMobSpawnMap; // this map is absent from updateMaps since it's controlled at the start of the chunkproviderserver tick
            public final com.destroystokyo.paper.util.misc.PlayerAreaMap playerChunkTickRangeMap;
            // Paper end - optimise ChunkMap#anyPlayerCloseEnoughForSpawning
            // Paper start - use distance map to optimise tracker
            public static boolean isLegacyTrackingEntity(Entity entity) {
                return entity.isLegacyTrackingEntity;
            }

            // inlined EnumMap, TrackingRange.TrackingRangeType
            static final org.spigotmc.TrackingRange.TrackingRangeType[] TRACKING_RANGE_TYPES = org.spigotmc.TrackingRange.TrackingRangeType.values();
            public final com.destroystokyo.paper.util.misc.PlayerAreaMap[] playerEntityTrackerTrackMaps;
            final int[] entityTrackerTrackRanges;
            public final int getEntityTrackerRange(final int ordinal) {
                return this.entityTrackerTrackRanges[ordinal];
            }

            private int convertSpigotRangeToVanilla(final int vanilla) {
                return MinecraftServer.getServer().getScaledTrackingDistance(vanilla);
            }
            // Paper end - use distance map to optimise tracker

            void addPlayerToDistanceMaps(ServerPlayer player) {
                this.playerChunkManager.addPlayer(player); // Paper - replace chunk loader
                int chunkX = MCUtil.getChunkCoordinate(player.getX());
                int chunkZ = MCUtil.getChunkCoordinate(player.getZ());
                // Note: players need to be explicitly added to distance maps before they can be updated
                this.playerChunkTickRangeMap.add(player, chunkX, chunkZ, DistanceManager.MOB_SPAWN_RANGE); // Paper - optimise ChunkMap#anyPlayerCloseEnoughForSpawning
                // Paper start - per player mob spawning
                if (this.playerMobDistanceMap != null) {
                    this.playerMobDistanceMap.add(player, chunkX, chunkZ, io.papermc.paper.chunk.system.ChunkSystem.getTickViewDistance(player));
                }
                // Paper end - per player mob spawning
                // Paper start - use distance map to optimise entity tracker
                for (int i = 0, len = TRACKING_RANGE_TYPES.length; i < len; ++i) {
                    com.destroystokyo.paper.util.misc.PlayerAreaMap trackMap = this.playerEntityTrackerTrackMaps[i];
                    int trackRange = this.entityTrackerTrackRanges[i];

                    trackMap.add(player, chunkX, chunkZ, Math.min(trackRange, io.papermc.paper.chunk.system.ChunkSystem.getSendViewDistance(player)));
                }
                // Paper end - use distance map to optimise entity tracker
                this.playerGeneralAreaMap.add(player, chunkX, chunkZ, GENERAL_AREA_MAP_SQUARE_RADIUS); // Paper - optimise checkDespawn
            }

            void removePlayerFromDistanceMaps(ServerPlayer player) {
                this.playerChunkManager.removePlayer(player); // Paper - replace chunk loader

                // Paper start - optimise ChunkMap#anyPlayerCloseEnoughForSpawning
                this.playerMobSpawnMap.remove(player);
                this.playerChunkTickRangeMap.remove(player);
                // Paper end - optimise ChunkMap#anyPlayerCloseEnoughForSpawning
                this.playerGeneralAreaMap.remove(player); // Paper - optimise checkDespawns
                // Paper start - per player mob spawning
                if (this.playerMobDistanceMap != null) {
                    this.playerMobDistanceMap.remove(player);
                }
                // Paper end - per player mob spawning
                // Paper start - use distance map to optimise tracker
                for (int i = 0, len = TRACKING_RANGE_TYPES.length; i < len; ++i) {
                    this.playerEntityTrackerTrackMaps[i].remove(player);
                }
                // Paper end - use distance map to optimise tracker
            }

            void updateMaps(ServerPlayer player) {
                int chunkX = MCUtil.getChunkCoordinate(player.getX());
                int chunkZ = MCUtil.getChunkCoordinate(player.getZ());
                // Note: players need to be explicitly added to distance maps before they can be updated
                this.playerChunkManager.updatePlayer(player); // Paper - replace chunk loader
                this.playerChunkTickRangeMap.update(player, chunkX, chunkZ, DistanceManager.MOB_SPAWN_RANGE); // Paper - optimise ChunkMap#anyPlayerCloseEnoughForSpawning
                // Paper start - per player mob spawning
                if (this.playerMobDistanceMap != null) {
                    this.playerMobDistanceMap.update(player, chunkX, chunkZ, io.papermc.paper.chunk.system.ChunkSystem.getTickViewDistance(player));
                }
                // Paper end - per player mob spawning
                // Paper start - use distance map to optimise entity tracker
                for (int i = 0, len = TRACKING_RANGE_TYPES.length; i < len; ++i) {
                    com.destroystokyo.paper.util.misc.PlayerAreaMap trackMap = this.playerEntityTrackerTrackMaps[i];
                    int trackRange = this.entityTrackerTrackRanges[i];

                    trackMap.update(player, chunkX, chunkZ, Math.min(trackRange, io.papermc.paper.chunk.system.ChunkSystem.getSendViewDistance(player)));
                }
                // Paper end - use distance map to optimise entity tracker
                this.playerGeneralAreaMap.update(player, chunkX, chunkZ, GENERAL_AREA_MAP_SQUARE_RADIUS); // Paper - optimise checkDespawn
            }
            // Paper end
            // Paper start
            public final List<io.papermc.paper.chunk.SingleThreadChunkRegionManager> regionManagers = new java.util.ArrayList<>();
            public final io.papermc.paper.chunk.SingleThreadChunkRegionManager dataRegionManager;

            public static final class DataRegionData implements io.papermc.paper.chunk.SingleThreadChunkRegionManager.RegionData {
            }

            public static final class DataRegionSectionData implements io.papermc.paper.chunk.SingleThreadChunkRegionManager.RegionSectionData {
        """);
        source.replace("head ChunkMap/CallbackExecutor/execute(Runnable)", "tail ChunkMap/CallbackExecutor/execute(Runnable)", """
                public void removeFromRegion(final io.papermc.paper.chunk.SingleThreadChunkRegionManager.RegionSection section,
                                             final io.papermc.paper.chunk.SingleThreadChunkRegionManager.Region from) {
                    final DataRegionSectionData sectionData = (DataRegionSectionData)section.sectionData;
                    final DataRegionData fromData = (DataRegionData)from.regionData;
        """);
        source.replace("head ChunkMap/CallbackExecutor/run()", "tail ChunkMap/CallbackExecutor/run()", """
                public void addToRegion(final io.papermc.paper.chunk.SingleThreadChunkRegionManager.RegionSection section,
                                        final io.papermc.paper.chunk.SingleThreadChunkRegionManager.Region oldRegion,
                                        final io.papermc.paper.chunk.SingleThreadChunkRegionManager.Region newRegion) {
                    final DataRegionSectionData sectionData = (DataRegionSectionData)section.sectionData;
                    final DataRegionData oldRegionData = oldRegion == null ? null : (DataRegionData)oldRegion.regionData;
                    final DataRegionData newRegionData = (DataRegionData)newRegion.regionData;
        """);
        source.replace("tail ChunkMap/CallbackExecutor", "before ChunkMap/<init>(ServerLevel, LevelStorageSource.LevelStorageAccess, DataFixer, StructureTemplateManager, Executor, BlockableEventLoop<Runnable>, LightChunkGetter, ChunkGenerator, ChunkProgressListener, ChunkStatusUpdateListener, Supplier<DimensionDataStorage>, int, boolean)", """
            }

            public final ChunkHolder getUnloadingChunkHolder(int chunkX, int chunkZ) {
                return null; // Paper - rewrite chunk system
            }
            // Paper end

        """);
        source.replace("after ChunkMap/<init>(ServerLevel, LevelStorageSource.LevelStorageAccess, DataFixer, StructureTemplateManager, Executor, BlockableEventLoop<Runnable>, LightChunkGetter, ChunkGenerator, ChunkProgressListener, ChunkStatusUpdateListener, Supplier<DimensionDataStorage>, int, boolean)/call super", "before ChunkMap/<init>(ServerLevel, LevelStorageSource.LevelStorageAccess, DataFixer, StructureTemplateManager, Executor, BlockableEventLoop<Runnable>, LightChunkGetter, ChunkGenerator, ChunkProgressListener, ChunkStatusUpdateListener, Supplier<DimensionDataStorage>, int, boolean)/new AtomicInteger", """
                // Paper - rewrite chunk system
        """);
        source.replace("ChunkMap/<init>(ServerLevel, LevelStorageSource.LevelStorageAccess, DataFixer, StructureTemplateManager, Executor, BlockableEventLoop<Runnable>, LightChunkGetter, ChunkGenerator, ChunkProgressListener, ChunkStatusUpdateListener, Supplier<DimensionDataStorage>, int, boolean)/threadedmailbox", """
                // Paper - rewrite chunk system
        """);
        source.replace("ChunkMap/<init>(ServerLevel, LevelStorageSource.LevelStorageAccess, DataFixer, StructureTemplateManager, Executor, BlockableEventLoop<Runnable>, LightChunkGetter, ChunkGenerator, ChunkProgressListener, ChunkStatusUpdateListener, Supplier<DimensionDataStorage>, int, boolean)/mailbox", """
                // Paper - rewrite chunk system
        """);
        source.replace("ChunkMap/<init>(ServerLevel, LevelStorageSource.LevelStorageAccess, DataFixer, StructureTemplateManager, Executor, BlockableEventLoop<Runnable>, LightChunkGetter, ChunkGenerator, ChunkProgressListener, ChunkStatusUpdateListener, Supplier<DimensionDataStorage>, int, boolean)/threadedmailbox1", """
                // Paper - rewrite chunk system
        """);
        source.replace("before ChunkMap/<init>(ServerLevel, LevelStorageSource.LevelStorageAccess, DataFixer, StructureTemplateManager, Executor, BlockableEventLoop<Runnable>, LightChunkGetter, ChunkGenerator, ChunkProgressListener, ChunkStatusUpdateListener, Supplier<DimensionDataStorage>, int, boolean)/new ChunkTaskPriorityQueueSorter", "after ChunkMap/<init>(ServerLevel, LevelStorageSource.LevelStorageAccess, DataFixer, StructureTemplateManager, Executor, BlockableEventLoop<Runnable>, LightChunkGetter, ChunkGenerator, ChunkProgressListener, ChunkStatusUpdateListener, Supplier<DimensionDataStorage>, int, boolean)/call hasSkyLight", """
                // Paper - rewrite chunk system
                this.lightEngine = new ThreadedLevelLightEngine(chunkProvider, this, this.level.dimensionType().hasSkyLight(), null, null); // Paper - rewrite chunk system
        """);
        source.insert("tail ChunkMap/<init>(ServerLevel, LevelStorageSource.LevelStorageAccess, DataFixer, StructureTemplateManager, Executor, BlockableEventLoop<Runnable>, LightChunkGetter, ChunkGenerator, ChunkProgressListener, ChunkStatusUpdateListener, Supplier<DimensionDataStorage>, int, boolean)", """
                // Paper start
                this.dataRegionManager = new io.papermc.paper.chunk.SingleThreadChunkRegionManager(this.level, 2, (1.0 / 3.0), 1, 6, "Data", DataRegionData::new, DataRegionSectionData::new);
                this.regionManagers.add(this.dataRegionManager);
                // Paper end
                this.playerMobDistanceMap = this.level.paperConfig().entities.spawning.perPlayerMobSpawns ? new com.destroystokyo.paper.util.misc.PlayerAreaMap(this.pooledLinkedPlayerHashSets) : null; // Paper
                // Paper start - use distance map to optimise entity tracker
                this.playerEntityTrackerTrackMaps = new com.destroystokyo.paper.util.misc.PlayerAreaMap[TRACKING_RANGE_TYPES.length];
                this.entityTrackerTrackRanges = new int[TRACKING_RANGE_TYPES.length];

                org.spigotmc.SpigotWorldConfig spigotWorldConfig = this.level.spigotConfig;

                for (int ordinal = 0, len = TRACKING_RANGE_TYPES.length; ordinal < len; ++ordinal) {
                    org.spigotmc.TrackingRange.TrackingRangeType trackingRangeType = TRACKING_RANGE_TYPES[ordinal];
                    int configuredSpigotValue;
                    switch (trackingRangeType) {
                        case PLAYER:
                            configuredSpigotValue = spigotWorldConfig.playerTrackingRange;
                            break;
                        case ANIMAL:
                            configuredSpigotValue = spigotWorldConfig.animalTrackingRange;
                            break;
                        case MONSTER:
                            configuredSpigotValue = spigotWorldConfig.monsterTrackingRange;
                            break;
                        case MISC:
                            configuredSpigotValue = spigotWorldConfig.miscTrackingRange;
                            break;
                        case OTHER:
                            configuredSpigotValue = spigotWorldConfig.otherTrackingRange;
                            break;
                        case ENDERDRAGON:
                            configuredSpigotValue = EntityType.ENDER_DRAGON.clientTrackingRange() * 16;
                            break;
                        default:
                            throw new IllegalStateException("Missing case for enum " + trackingRangeType);
                    }
                    configuredSpigotValue = convertSpigotRangeToVanilla(configuredSpigotValue);

                    int trackRange = (configuredSpigotValue >>> 4) + ((configuredSpigotValue & 15) != 0 ? 1 : 0);
                    this.entityTrackerTrackRanges[ordinal] = trackRange;

                    this.playerEntityTrackerTrackMaps[ordinal] = new com.destroystokyo.paper.util.misc.PlayerAreaMap(this.pooledLinkedPlayerHashSets);
                }
                // Paper end - use distance map to optimise entity tracker
                // Paper start - optimise ChunkMap#anyPlayerCloseEnoughForSpawning
                this.playerChunkTickRangeMap = new com.destroystokyo.paper.util.misc.PlayerAreaMap(this.pooledLinkedPlayerHashSets,
                    (ServerPlayer player, int rangeX, int rangeZ, int currPosX, int currPosZ, int prevPosX, int prevPosZ,
                     com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<ServerPlayer> newState) -> {
                        ChunkHolder playerChunk = ChunkMap.this.getUpdatingChunkIfPresent(MCUtil.getCoordinateKey(rangeX, rangeZ));
                        if (playerChunk != null) {
                            playerChunk.playersInChunkTickRange = newState;
                        }
                    },
                    (ServerPlayer player, int rangeX, int rangeZ, int currPosX, int currPosZ, int prevPosX, int prevPosZ,
                     com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<ServerPlayer> newState) -> {
                        ChunkHolder playerChunk = ChunkMap.this.getUpdatingChunkIfPresent(MCUtil.getCoordinateKey(rangeX, rangeZ));
                        if (playerChunk != null) {
                            playerChunk.playersInChunkTickRange = newState;
                        }
                    });
                this.playerMobSpawnMap = new com.destroystokyo.paper.util.misc.PlayerAreaMap(this.pooledLinkedPlayerHashSets,
                    (ServerPlayer player, int rangeX, int rangeZ, int currPosX, int currPosZ, int prevPosX, int prevPosZ,
                     com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<ServerPlayer> newState) -> {
                        ChunkHolder playerChunk = ChunkMap.this.getUpdatingChunkIfPresent(MCUtil.getCoordinateKey(rangeX, rangeZ));
                        if (playerChunk != null) {
                            playerChunk.playersInMobSpawnRange = newState;
                        }
                    },
                    (ServerPlayer player, int rangeX, int rangeZ, int currPosX, int currPosZ, int prevPosX, int prevPosZ,
                     com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<ServerPlayer> newState) -> {
                        ChunkHolder playerChunk = ChunkMap.this.getUpdatingChunkIfPresent(MCUtil.getCoordinateKey(rangeX, rangeZ));
                        if (playerChunk != null) {
                            playerChunk.playersInMobSpawnRange = newState;
                        }
                    });
                // Paper end - optimise ChunkMap#anyPlayerCloseEnoughForSpawning
                // Paper start - optimise checkDespawn
                this.playerGeneralAreaMap = new com.destroystokyo.paper.util.misc.PlayerAreaMap(this.pooledLinkedPlayerHashSets,
                    (ServerPlayer player, int rangeX, int rangeZ, int currPosX, int currPosZ, int prevPosX, int prevPosZ,
                     com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<ServerPlayer> newState) -> {
                        LevelChunk chunk = ChunkMap.this.level.getChunkSource().getChunkAtIfCachedImmediately(rangeX, rangeZ);
                        if (chunk != null) {
                            chunk.updateGeneralAreaCache(newState);
                        }
                    },
                    (ServerPlayer player, int rangeX, int rangeZ, int currPosX, int currPosZ, int prevPosX, int prevPosZ,
                     com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<ServerPlayer> newState) -> {
                        LevelChunk chunk = ChunkMap.this.level.getChunkSource().getChunkAtIfCachedImmediately(rangeX, rangeZ);
                        if (chunk != null) {
                            chunk.updateGeneralAreaCache(newState);
                        }
                    });
                // Paper end - optimise checkDespawn
        """);
        source.insert("after ChunkMap/debugReloadGenerator()", """

            // Paper start
            public void updatePlayerMobTypeMap(Entity entity) {
                if (!this.level.paperConfig().entities.spawning.perPlayerMobSpawns) {
                    return;
                }
                int index = entity.getType().getCategory().ordinal();

                final com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<ServerPlayer> inRange = this.playerMobDistanceMap.getObjectsInRange(entity.chunkPosition());
                if (inRange == null) {
                    return;
                }
                final Object[] backingSet = inRange.getBackingSet();
                for (int i = 0; i < backingSet.length; i++) {
                    if (!(backingSet[i] instanceof final ServerPlayer player)) {
                        continue;
                    }
                    ++player.mobCounts[index];
                }
            }

            public int getMobCountNear(ServerPlayer entityPlayer, net.minecraft.world.entity.MobCategory mobCategory) {
                return entityPlayer.mobCounts[mobCategory.ordinal()];
            }
            // Paper end
        """);
        source.replace("after ChunkMap/getUpdatingChunkIfPresent(long)/pos", "tail ChunkMap/getUpdatingChunkIfPresent(long)", """
                // Paper start - rewrite chunk system
                io.papermc.paper.chunk.system.scheduling.NewChunkHolder holder = this.level.chunkTaskScheduler.chunkHolderManager.getChunkHolder(pos);
                return holder == null ? null : holder.vanillaChunkHolder;
                // Paper end - rewrite chunk system
        """);
        source.replace("after ChunkMap/getVisibleChunkIfPresent(long)/pos", "tail ChunkMap/getVisibleChunkIfPresent(long)", """
                // Paper start - rewrite chunk system
                io.papermc.paper.chunk.system.scheduling.NewChunkHolder holder = this.level.chunkTaskScheduler.chunkHolderManager.getChunkHolder(pos);
                return holder == null ? null : holder.vanillaChunkHolder;
                // Paper end - rewrite chunk system
        """);
        source.replace("head ChunkMap/getChunkQueueLevel(long)", "tail ChunkMap/getChunkQueueLevel(long)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.insert("before ChunkMap/getChunkRangeFuture(ChunkPos, int, IntFunction<ChunkStatus>)", """
            // Paper start
            public final int getEffectiveViewDistance() {
                // TODO this needs to be checked on update
                // Mojang currently sets it to +1 of the configured view distance. So subtract one to get the one we really want.
                return this.viewDistance - 1;
            }
            // Paper end

        """);
        source.replace("head ChunkMap/getChunkRangeFuture(ChunkPos, int, IntFunction<ChunkStatus>)", "tail ChunkMap/getChunkRangeFuture(ChunkPos, int, IntFunction<ChunkStatus>)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("ChunkMap/debugFuturesAndCreateReportedException(IllegalStateException, String)/access updatingChunkMap", """
                io.papermc.paper.chunk.system.ChunkSystem.getUpdatingChunkHolders(this.level).forEach(consumer); // Paper
        """);
        source.replace("before ChunkMap/debugFuturesAndCreateReportedException(IllegalStateException, String)/access visibleChunkMap", "before ChunkMap/debugFuturesAndCreateReportedException(IllegalStateException, String)/crashreport", """
                io.papermc.paper.chunk.system.ChunkSystem.getVisibleChunkHolders(this.level).forEach(consumer); // Paper
        """);
        source.replace("head ChunkMap/prepareEntityTickingChunk(ChunkPos)", "tail ChunkMap/prepareEntityTickingChunk(ChunkPos)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("after ChunkMap/updateChunkScheduling(long, int, ChunkHolder, int)/k", "tail ChunkMap/updateChunkScheduling(long, int, ChunkHolder, int)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("before ChunkMap/close()/try", "tail ChunkMap/close()", """
                throw new UnsupportedOperationException("Use ServerChunkCache#close"); // Paper - rewrite chunk system
        """);
        source.insert("before ChunkMap/saveAllChunks(boolean)", """
            // Paper start - rewrite chunk system
            protected void saveIncrementally() {
                this.level.chunkTaskScheduler.chunkHolderManager.autoSave(); // Paper - rewrite chunk system
            }
            // Paper end - - rewrite chunk system

        """);
        source.replace("head ChunkMap/saveAllChunks(boolean)", "tail ChunkMap/saveAllChunks(boolean)", """
                this.level.chunkTaskScheduler.chunkHolderManager.saveAllChunks(flush, false, false); // Paper - rewrite chunk system
        """);
        source.insert("before ChunkMap/tick(BooleanSupplier)/call push", """
                try (Timing ignored = this.level.timings.poiUnload.startTiming()) { // Paper
        """);
        source.insert("after ChunkMap/tick(BooleanSupplier)/call tick", """
                } // Paper
        """);
        source.insert("after ChunkMap/tick(BooleanSupplier)/call noSave", """
                    try (Timing ignored = this.level.timings.chunkUnload.startTiming()) { // Paper
        """);
        source.insert("after ChunkMap/tick(BooleanSupplier)/call processUnloads", """
                    } // Paper
        """);
        source.replace("head ChunkMap/hasWork()", "tail ChunkMap/hasWork()", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/processUnloads(BooleanSupplier)", "after ChunkMap/processUnloads(BooleanSupplier)/block [5/6]", """
                this.level.chunkTaskScheduler.chunkHolderManager.processUnloads(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/scheduleUnload(long, ChunkHolder)", "tail ChunkMap/scheduleUnload(long, ChunkHolder)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/promoteChunkMap()", "tail ChunkMap/promoteChunkMap()", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/schedule(ChunkHolder, ChunkStatus)", "tail ChunkMap/schedule(ChunkHolder, ChunkStatus)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/scheduleChunkLoad(ChunkPos)", "tail ChunkMap/scheduleChunkLoad(ChunkPos)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("before ChunkMap/isChunkDataValid(CompoundTag)", "head ChunkMap/isChunkDataValid(CompoundTag)", """
            public static boolean isChunkDataValid(CompoundTag nbt) { // Paper - async chunk loading
        """);
        source.replace("head ChunkMap/scheduleChunkGeneration(ChunkHolder, ChunkStatus)", "tail ChunkMap/scheduleChunkGeneration(ChunkHolder, ChunkStatus)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("before ChunkMap/getDependencyStatus(ChunkStatus, int)", "head ChunkMap/getDependencyStatus(ChunkStatus, int)", """
            public static ChunkStatus getDependencyStatus(ChunkStatus centerChunkTargetStatus, int distance) { // Paper -> public, static
        """);
        source.replace("before ChunkMap/postLoadProtoChunk(ServerLevel, List<CompoundTag>)", "head ChunkMap/postLoadProtoChunk(ServerLevel, List<CompoundTag>)", """
            public static void postLoadProtoChunk(ServerLevel world, List<CompoundTag> nbt) { // Paper - public
        """);
        source.insert("before ChunkMap/postLoadProtoChunk(ServerLevel, List<CompoundTag>)/return", """
                        checkDupeUUID(world, entity); // Paper
        """);
        source.replace("head ChunkMap/protoChunkToFullChunk(ChunkHolder)", "tail ChunkMap/protoChunkToFullChunk(ChunkHolder)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.insert("before ChunkMap/prepareTickingChunk(ChunkHolder)", """
            // Paper start
            // rets true if to prevent the entity from being added
            public static boolean checkDupeUUID(ServerLevel level, Entity entity) {
                io.papermc.paper.configuration.WorldConfiguration.Entities.Spawning.DuplicateUUID.DuplicateUUIDMode mode = level.paperConfig().entities.spawning.duplicateUuid.mode;
                if (mode != io.papermc.paper.configuration.WorldConfiguration.Entities.Spawning.DuplicateUUID.DuplicateUUIDMode.WARN
                    && mode != io.papermc.paper.configuration.WorldConfiguration.Entities.Spawning.DuplicateUUID.DuplicateUUIDMode.DELETE
                    && mode != io.papermc.paper.configuration.WorldConfiguration.Entities.Spawning.DuplicateUUID.DuplicateUUIDMode.SAFE_REGEN) {
                    return false;
                }
                Entity other = level.getEntity(entity.getUUID());

                if (other == null || other == entity) {
                    return false;
                }

                if (mode == io.papermc.paper.configuration.WorldConfiguration.Entities.Spawning.DuplicateUUID.DuplicateUUIDMode.SAFE_REGEN && other != null && !other.isRemoved()
                    && Objects.equals(other.getEncodeId(), entity.getEncodeId())
                    && entity.getBukkitEntity().getLocation().distance(other.getBukkitEntity().getLocation()) < level.paperConfig().entities.spawning.duplicateUuid.safeRegenDeleteRange
                ) {
                    if (ServerLevel.DEBUG_ENTITIES) LOGGER.warn("[DUPE-UUID] Duplicate UUID found used by " + other + ", deleted entity " + entity + " because it was near the duplicate and likely an actual duplicate. See https://github.com/PaperMC/Paper/issues/1223 for discussion on what this is about.");
                    entity.discard();
                    return true;
                }
                if (other != null && !other.isRemoved()) {
                    switch (mode) {
                        case SAFE_REGEN: {
                            entity.setUUID(java.util.UUID.randomUUID());
                            if (ServerLevel.DEBUG_ENTITIES) LOGGER.warn("[DUPE-UUID] Duplicate UUID found used by " + other + ", regenerated UUID for " + entity + ". See https://github.com/PaperMC/Paper/issues/1223 for discussion on what this is about.");
                            break;
                        }
                        case DELETE: {
                            if (ServerLevel.DEBUG_ENTITIES) LOGGER.warn("[DUPE-UUID] Duplicate UUID found used by " + other + ", deleted entity " + entity + ". See https://github.com/PaperMC/Paper/issues/1223 for discussion on what this is about.");
                            entity.discard();
                            return true;
                        }
                        default:
                            if (ServerLevel.DEBUG_ENTITIES) LOGGER.warn("[DUPE-UUID] Duplicate UUID found used by " + other + ", doing nothing to " + entity + ". See https://github.com/PaperMC/Paper/issues/1223 for discussion on what this is about.");
                            break;
                    }
                }
                return false;
            }
            // Paper end
        """);
        source.replace("head ChunkMap/prepareTickingChunk(ChunkHolder)", "tail ChunkMap/prepareTickingChunk(ChunkHolder)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/prepareAccessibleChunk(ChunkHolder)", "tail ChunkMap/prepareAccessibleChunk(ChunkHolder)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/saveChunkIfNeeded(ChunkHolder)", "tail ChunkMap/saveChunkIfNeeded(ChunkHolder)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/save(ChunkAccess)", "tail ChunkMap/save(ChunkAccess)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/isExistingChunkFull(ChunkPos)", "tail ChunkMap/isExistingChunkFull(ChunkPos)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.insert("before ChunkMap/setViewDistance(int)", """
            // Paper start - replace player loader system
            public void setTickViewDistance(int distance) {
                this.playerChunkManager.setTickDistance(distance);
            }
            // Paper end - replace player loader system
        """);
        source.replace("after ChunkMap/setViewDistance(int)/assignment", "after ChunkMap/setViewDistance(int)/while_loop", """
                    this.playerChunkManager.setLoadDistance(this.viewDistance); // Paper - replace player loader system
        """);
        source.replace("before ChunkMap/updateChunkTracking(ServerPlayer, ChunkPos, MutableObject<ClientboundLevelChunkWithLightPacket>, boolean, boolean)", "head ChunkMap/updateChunkTracking(ServerPlayer, ChunkPos, MutableObject<ClientboundLevelChunkWithLightPacket>, boolean, boolean)", """
            public void updateChunkTracking(ServerPlayer player, ChunkPos pos, MutableObject<java.util.Map<Object, ClientboundLevelChunkWithLightPacket>> packet, boolean oldWithinViewDistance, boolean newWithinViewDistance) { // Paper - public // Paper - Anti-Xray - Bypass
        """);
        source.replace("ChunkMap/updateChunkTracking(ServerPlayer, ChunkPos, MutableObject<ClientboundLevelChunkWithLightPacket>, boolean, boolean)/chunk", """
                            LevelChunk chunk = playerchunk.getSendingChunk(); // Paper - replace chunk loader system
        """);
        source.replace("head ChunkMap/size()", "tail ChunkMap/size()", """
                return io.papermc.paper.chunk.system.ChunkSystem.getVisibleChunkHolderCount(this.level); // Paper
        """);
        source.replace("head ChunkMap/getChunks()", "tail ChunkMap/getChunks()", """
                return Iterables.unmodifiableIterable(io.papermc.paper.chunk.system.ChunkSystem.getVisibleChunkHolders(this.level)); // Paper
        """);
        source.replace("head ChunkMap/dumpChunks(Writer)", "tail ChunkMap/dumpChunks(Writer)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.insert("before ChunkMap/readChunk(ChunkPos)", """
            // Paper start - Asynchronous chunk io
            @Nullable
            @Override
            public CompoundTag readSync(ChunkPos chunkcoordintpair) throws IOException {
                // Paper start - rewrite chunk system
                if (!io.papermc.paper.chunk.system.io.RegionFileIOThread.isRegionFileThread()) {
                    return io.papermc.paper.chunk.system.io.RegionFileIOThread.loadData(
                        this.level, chunkcoordintpair.x, chunkcoordintpair.z, io.papermc.paper.chunk.system.io.RegionFileIOThread.RegionFileType.CHUNK_DATA,
                        io.papermc.paper.chunk.system.io.RegionFileIOThread.getIOBlockingPriorityForCurrentThread()
                    );
                }
                // Paper end - rewrite chunk system
                return super.readSync(chunkcoordintpair);
            }

            @Override
            public void write(ChunkPos chunkcoordintpair, CompoundTag nbttagcompound) throws IOException {
                // Paper start - rewrite chunk system
                if (!io.papermc.paper.chunk.system.io.RegionFileIOThread.isRegionFileThread()) {
                    io.papermc.paper.chunk.system.io.RegionFileIOThread.scheduleSave(
                        this.level, chunkcoordintpair.x, chunkcoordintpair.z, nbttagcompound,
                        io.papermc.paper.chunk.system.io.RegionFileIOThread.RegionFileType.CHUNK_DATA);
                    return;
                }
                // Paper end - rewrite chunk system
                super.write(chunkcoordintpair, nbttagcompound);
            }
            // Paper end

        """);
        source.replace("head ChunkMap/readChunk(ChunkPos)", "tail ChunkMap/readChunk(ChunkPos)", """
                // Paper start - Cache chunk status on disk
                try {
                    return CompletableFuture.completedFuture(Optional.ofNullable(this.readConvertChunkSync(chunkPos)));
                } catch (Throwable thr) {
                    return CompletableFuture.failedFuture(thr);
                }
                // Paper end - Cache chunk status on disk
        """);
        source.insert("before ChunkMap/anyPlayerCloseEnoughForSpawning(ChunkPos)", """
            // Paper start - Cache chunk status on disk
            @Nullable
            public CompoundTag readConvertChunkSync(ChunkPos pos) throws IOException {
                CompoundTag nbttagcompound = this.readSync(pos);
                // Paper start - Cache chunk status on disk
                if (nbttagcompound == null) {
                    return null;
                }

                nbttagcompound = this.upgradeChunkTag(nbttagcompound, pos); // CraftBukkit
                if (nbttagcompound == null) {
                    return null;
                }

                this.updateChunkStatusOnDisk(pos, nbttagcompound);

                return nbttagcompound;
                // Paper end
            }

            // Paper start - chunk status cache "api"
            public ChunkStatus getChunkStatusOnDiskIfCached(ChunkPos chunkPos) {
                net.minecraft.world.level.chunk.storage.RegionFile regionFile = regionFileCache.getRegionFileIfLoaded(chunkPos);

                return regionFile == null ? null : regionFile.getStatusIfCached(chunkPos.x, chunkPos.z);
            }

            public ChunkStatus getChunkStatusOnDisk(ChunkPos chunkPos) throws IOException {
                net.minecraft.world.level.chunk.storage.RegionFile regionFile = regionFileCache.getRegionFile(chunkPos, true);

                if (regionFile == null || !regionFileCache.chunkExists(chunkPos)) {
                    return null;
                }

                ChunkStatus status = regionFile.getStatusIfCached(chunkPos.x, chunkPos.z);

                if (status != null) {
                    return status;
                }

                this.readChunk(chunkPos);

                return regionFile.getStatusIfCached(chunkPos.x, chunkPos.z);
            }

            public void updateChunkStatusOnDisk(ChunkPos chunkPos, @Nullable CompoundTag compound) throws IOException {
                net.minecraft.world.level.chunk.storage.RegionFile regionFile = regionFileCache.getRegionFile(chunkPos, false);

                regionFile.setStatus(chunkPos.x, chunkPos.z, ChunkSerializer.getStatus(compound));
            }

            public ChunkAccess getUnloadingChunk(int chunkX, int chunkZ) {
                ChunkHolder chunkHolder = io.papermc.paper.chunk.system.ChunkSystem.getUnloadingChunkHolder(this.level, chunkX, chunkZ);
                return chunkHolder == null ? null : chunkHolder.getAvailableChunkNow();
            }
            // Paper end

        """);
        source.replace("before ChunkMap/anyPlayerCloseEnoughForSpawning(ChunkPos, boolean)", "after ChunkMap/anyPlayerCloseEnoughForSpawning(ChunkPos, boolean)/assignment [2/3]", """
            // Paper start - optimise anyPlayerCloseEnoughForSpawning
            final boolean anyPlayerCloseEnoughForSpawning(ChunkPos chunkcoordintpair, boolean reducedRange) {
                return this.anyPlayerCloseEnoughForSpawning(this.getUpdatingChunkIfPresent(chunkcoordintpair.toLong()), chunkcoordintpair, reducedRange);
            }
        """);
        source.replace("before ChunkMap/anyPlayerCloseEnoughForSpawning(ChunkPos, boolean)/call pow", "after ChunkMap/anyPlayerCloseEnoughForSpawning(ChunkPos, boolean)/i", """
            final boolean anyPlayerCloseEnoughForSpawning(ChunkHolder playerchunk, ChunkPos chunkcoordintpair, boolean reducedRange) {
                // this function is so hot that removing the map lookup call can have an order of magnitude impact on its performance
                // tested and confirmed via System.nanoTime()
                com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<ServerPlayer> playersInRange = reducedRange ? playerchunk.playersInMobSpawnRange : playerchunk.playersInChunkTickRange;
                if (playersInRange == null) {
                    return false;
                }
                Object[] backingSet = playersInRange.getBackingSet();
        """);
        source.replace("before ChunkMap/anyPlayerCloseEnoughForSpawning(ChunkPos, boolean)/call hasPlayersNearby", "tail ChunkMap/anyPlayerCloseEnoughForSpawning(ChunkPos, boolean)/block [2/5]", """
                if (reducedRange) {
                    for (int i = 0, len = backingSet.length; i < len; ++i) {
                        Object raw = backingSet[i];
                        if (!(raw instanceof ServerPlayer player)) {
                            continue;
                        }
                        // don't check spectator and whatnot, already handled by mob spawn map update
                        if (euclideanDistanceSquared(chunkcoordintpair, player) < player.lastEntitySpawnRadiusSquared) {
                            return true; // in range
                        }
                    }
        """);
        source.replace("before ChunkMap/anyPlayerCloseEnoughForSpawning(ChunkPos, boolean)/iterator", "tail ChunkMap/anyPlayerCloseEnoughForSpawning(ChunkPos, boolean)/block [5/5]", """
                    final double range = (DistanceManager.MOB_SPAWN_RANGE * 16) * (DistanceManager.MOB_SPAWN_RANGE * 16);
                    // before spigot, mob spawn range was actually mob spawn range + tick range, but it was split
                    for (int i = 0, len = backingSet.length; i < len; ++i) {
                        Object raw = backingSet[i];
                        if (!(raw instanceof ServerPlayer player)) {
                            continue;
        """);
        source.replace("after ChunkMap/anyPlayerCloseEnoughForSpawning(ChunkPos, boolean)/if [2/2]", "tail ChunkMap/anyPlayerCloseEnoughForSpawning(ChunkPos, boolean)/block [3/5]", """
                        // don't check spectator and whatnot, already handled by mob spawn map update
                        if (euclideanDistanceSquared(chunkcoordintpair, player) < range) {
                            return true; // in range
                        }
                    }
        """);
        source.insert("tail ChunkMap/anyPlayerCloseEnoughForSpawning(ChunkPos, boolean)", """
                // no players in range
                return false;
                // Paper end - optimise anyPlayerCloseEnoughForSpawning
        """);
        source.insert("after ChunkMap/updatePlayerStatus(ServerPlayer, boolean)/if [2/4]", """
                    this.addPlayerToDistanceMaps(player); // Paper - distance maps
        """);
        source.insert("after ChunkMap/updatePlayerStatus(ServerPlayer, boolean)/if [3/4]", """
                    this.removePlayerFromDistanceMaps(player); // Paper - distance maps
        """);
        source.replace("before ChunkMap/updatePlayerStatus(ServerPlayer, boolean)/k", "after ChunkMap/updatePlayerStatus(ServerPlayer, boolean)/block [6/8]", """
                // Paper - handled by player chunk loader
        """);
        source.replace("ChunkMap/updatePlayerPos(ServerPlayer)/call x", """
                //player.connection.send(new ClientboundSetChunkCacheCenterPacket(sectionposition.x(), sectionposition.z())); // Paper - handled by player chunk loader
        """);
        source.replace("head ChunkMap/move(ServerPlayer)", "after ChunkMap/move(ServerPlayer)/while_loop", """
                // Paper - delay this logic for the entity tracker tick, no need to duplicate it
        """);
        source.replace("before ChunkMap/move(ServerPlayer)/call abs", "after ChunkMap/move(ServerPlayer)/j2", """
                // Paper - replaced by PlayerChunkLoader
        """);
        source.replace("before ChunkMap/move(ServerPlayer)/k2", "after ChunkMap/move(ServerPlayer)/if [8/10]", """
                this.updateMaps(player); // Paper - distance maps
                this.playerChunkManager.updatePlayer(player); // Paper - respond to movement immediately
        """);
        source.replace("before ChunkMap/getPlayers(ChunkPos, boolean)/set", "after ChunkMap/getPlayers(ChunkPos, boolean)/if", """
                // Paper start - per player view distance
                // there can be potential desync with player's last mapped section and the view distance map, so use the
                // view distance map here.
                com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<ServerPlayer> players = this.playerChunkManager.broadcastMap.getObjectsInRange(chunkPos);
                if (players == null) {
                    return java.util.Collections.emptyList();
        """);
        source.replace("before ChunkMap/getPlayers(ChunkPos, boolean)/return", "tail ChunkMap/getPlayers(ChunkPos, boolean)", """
                List<ServerPlayer> ret = new java.util.ArrayList<>(players.size());

                Object[] backingSet = players.getBackingSet();
                for (int i = 0, len = backingSet.length; i < len; ++i) {
                    if (!(backingSet[i] instanceof ServerPlayer player)) {
                        continue;
                    }
                    if (!this.playerChunkManager.isChunkSent(player, chunkPos.x, chunkPos.z, onlyOnWatchDistanceEdge)) {
                        continue;
                    }
                    ret.add(player);
                }

                return ret;
                // Paper end - per player view distance
        """);
        source.insert("after ChunkMap/addEntity(Entity)/call catchOp", """
                // Paper start - ignore and warn about illegal addEntity calls instead of crashing server
                if (!entity.valid || entity.level != this.level || this.entityMap.containsKey(entity.getId())) {
                    LOGGER.error("Illegal ChunkMap::addEntity for world " + this.level.getWorld().getName()
                        + ": " + entity  + (this.entityMap.containsKey(entity.getId()) ? " ALREADY CONTAINED (This would have crashed your server)" : ""), new Throwable());
                    return;
                }
                if (entity instanceof ServerPlayer && ((ServerPlayer) entity).supressTrackerForLogin) return; // Delay adding to tracker until after list packets
                // Paper end
        """);
        source.insert("before ChunkMap/addEntity(Entity)/call put", """
                            entity.tracker = playerchunkmap_entitytracker; // Paper - Fast access to tracker
        """);
        source.replace("after ChunkMap/addEntity(Entity)/call put", "after ChunkMap/addEntity(Entity)/call players", """
                            playerchunkmap_entitytracker.updatePlayers(entity.getPlayersInTrackRange()); // Paper - don't search all players
        """);
        source.replace("after ChunkMap/removeEntity(Entity)/if [2/2]", "tail ChunkMap/removeEntity(Entity)", """
                entity.tracker = null; // Paper - We're no longer tracked
        """);
        source.insert("before ChunkMap/tick()", """
            // Paper start - optimised tracker
            private final void processTrackQueue() {
                this.level.timings.tracker1.startTiming();
                try {
                    for (TrackedEntity tracker : this.entityMap.values()) {
                        // update tracker entry
                        tracker.updatePlayers(tracker.entity.getPlayersInTrackRange());
                    }
                } finally {
                    this.level.timings.tracker1.stopTiming();
                }


                this.level.timings.tracker2.startTiming();
                try {
                    for (TrackedEntity tracker : this.entityMap.values()) {
                        tracker.serverEntity.sendChanges();
                    }
                } finally {
                    this.level.timings.tracker2.stopTiming();
                }
            }
            // Paper end - optimised tracker

        """);
        source.insert("head ChunkMap/tick()", """
                // Paper start - optimized tracker
                if (true) {
                    this.processTrackQueue();
                    return;
                }
                // Paper end - optimized tracker
        """);
        source.insert("after ChunkMap/tick()/objectiterator", """
                level.timings.tracker1.startTiming(); // Paper
        """);
        source.insert("after ChunkMap/tick()/block [2/7]", """
                level.timings.tracker1.stopTiming(); // Paper
        """);
        source.insert("before ChunkMap/tick()/block [7/7]", """
                    level.timings.tracker2.startTiming(); // Paper
        """);
        source.insert("tail ChunkMap/tick()/block [6/7]", """
                    level.timings.tracker2.stopTiming(); // Paper
        """);
        source.replace("before ChunkMap/playerLoadedChunk(ServerPlayer, MutableObject<ClientboundLevelChunkWithLightPacket>, LevelChunk)", "after ChunkMap/playerLoadedChunk(ServerPlayer, MutableObject<ClientboundLevelChunkWithLightPacket>, LevelChunk)/call setValue", """
            // Paper start - Fix MC-162253
            /**
             * Returns the light mask for the given chunk consisting of all non-empty sections that may need sending.
             */
            private BitSet lightMask(final LevelChunk chunk) {
                final net.minecraft.world.level.chunk.LevelChunkSection[] sections = chunk.getSections();
                final BitSet mask = new BitSet(this.lightEngine.getLightSectionCount());

                // There are 2 more light sections than chunk sections so when iterating over
                // sections we have to increment the index by 1
                for (int i = 0; i < sections.length; i++) {
                    if (!sections[i].hasOnlyAir()) {
                        // Whenever a section is not empty, it can change lighting for the section itself (i + 1), the section below, and the section above
                        mask.set(i);
                        mask.set(i + 1);
                        mask.set(i + 2);
                        i++; // We can skip the already set upper section
                    }
                }
                return mask;
            }

            /**
             * Returns the ceiling light mask of all sections that are equal or lower to the highest non-empty section.
             */
            private BitSet ceilingLightMask(final LevelChunk chunk) {
                final net.minecraft.world.level.chunk.LevelChunkSection[] sections = chunk.getSections();
                for (int i = sections.length - 1; i >= 0; i--) {
                    if (!sections[i].hasOnlyAir()) {
                        // Add one to get the light section, one because blocks in the section above may change, and another because BitSet's toIndex is exclusive
                        final int highest = i + 3;
                        final BitSet mask = new BitSet(highest);
                        mask.set(0, highest);
                        return mask;
                    }
                }
                return new BitSet();
            }
            // Paper end - Fix MC-162253

            // Paper start - Anti-Xray - Bypass
            private void playerLoadedChunk(ServerPlayer player, MutableObject<java.util.Map<Object, ClientboundLevelChunkWithLightPacket>> cachedDataPackets, LevelChunk chunk) {
                if (cachedDataPackets.getValue() == null) {
                    cachedDataPackets.setValue(new java.util.HashMap<>());
        """);
        source.replace("before ChunkMap/playerLoadedChunk(ServerPlayer, MutableObject<ClientboundLevelChunkWithLightPacket>, LevelChunk)/call trackChunk", "after ChunkMap/playerLoadedChunk(ServerPlayer, MutableObject<ClientboundLevelChunkWithLightPacket>, LevelChunk)/call values", """
                Boolean shouldModify = chunk.getLevel().chunkPacketBlockController.shouldModify(player, chunk);
                player.trackChunk(chunk.getPos(), (Packet) cachedDataPackets.getValue().computeIfAbsent(shouldModify, (s) -> {
                    // Paper start - Fix MC-162253
                    final int viewDistance = getEffectiveViewDistance();
                    final int playerChunkX = player.getBlockX() >> 4;
                    final int playerChunkZ = player.getBlockZ() >> 4;
        """);
        source.replace("before ChunkMap/playerLoadedChunk(ServerPlayer, MutableObject<ClientboundLevelChunkWithLightPacket>, LevelChunk)/block [3/10]", "after ChunkMap/playerLoadedChunk(ServerPlayer, MutableObject<ClientboundLevelChunkWithLightPacket>, LevelChunk)/entity", """
                    // For all loaded neighbours, send sky light for empty sections above highest non-empty section (+1) of the center chunk
                    // otherwise the client will try to calculate lighting there on its own
                    final BitSet lightMask = lightMask(chunk);
                    if (!lightMask.isEmpty()) {
                        for (int x = -1; x <= 1; x++) {
                            for (int z = -1; z <= 1; z++) {
                                if (x == 0 && z == 0) {
                                    continue;
                                }
        """);
        source.replace("before ChunkMap/playerLoadedChunk(ServerPlayer, MutableObject<ClientboundLevelChunkWithLightPacket>, LevelChunk)/call equals", "after ChunkMap/playerLoadedChunk(ServerPlayer, MutableObject<ClientboundLevelChunkWithLightPacket>, LevelChunk)/if [3/6]", """
                                if (!chunk.isNeighbourLoaded(x, z)) {
                                    continue;
                                }
        """);
        source.replace("before ChunkMap/playerLoadedChunk(ServerPlayer, MutableObject<ClientboundLevelChunkWithLightPacket>, LevelChunk)/call getPassengers", "tail ChunkMap/playerLoadedChunk(ServerPlayer, MutableObject<ClientboundLevelChunkWithLightPacket>, LevelChunk)/block [6/10]", """
                                final int neighborChunkX = chunk.getPos().x + x;
                                final int neighborChunkZ = chunk.getPos().z + z;
                                final int distX = Math.abs(playerChunkX - neighborChunkX);
                                final int distZ = Math.abs(playerChunkZ - neighborChunkZ);
                                if (Math.max(distX, distZ) > viewDistance) {
                                    continue;
                                }

                                final LevelChunk neighbor = chunk.getRelativeNeighbourIfLoaded(x, z);
                                final BitSet updateLightMask = (BitSet) lightMask.clone();
                                updateLightMask.andNot(ceilingLightMask(neighbor));
                                if (updateLightMask.isEmpty()) {
                                    continue;
                                }

                                player.connection.send(new net.minecraft.network.protocol.game.ClientboundLightUpdatePacket(new ChunkPos(neighborChunkX, neighborChunkZ), this.lightEngine, updateLightMask, null, true));
                            }
        """);
        source.replace("after ChunkMap/playerLoadedChunk(ServerPlayer, MutableObject<ClientboundLevelChunkWithLightPacket>, LevelChunk)/if [2/6]", "after ChunkMap/playerLoadedChunk(ServerPlayer, MutableObject<ClientboundLevelChunkWithLightPacket>, LevelChunk)/if [6/6]", """
                    // Paper end - Fix MC-162253
                    return new ClientboundLevelChunkWithLightPacket(chunk, this.lightEngine, (BitSet) null, (BitSet) null, true, (Boolean) s);
                }));
                // Paper end
                DebugPackets.sendPoiPacketsForChunk(this.level, chunk.getPos());
                // Paper - no longer needed - this was used to account for clients bugging out since they needed a chunk to store entities, but they no longer need a chunk
        """);
        source.replace("head ChunkMap/ChunkDistanceManager/<init>(Executor, Executor)", "tail ChunkMap/ChunkDistanceManager/<init>(Executor, Executor)", """
                    super(workerExecutor, mainThreadExecutor, ChunkMap.this);
        """);
        source.replace("after ChunkMap/ChunkDistanceManager/isChunkToRemove(long)/pos", "tail ChunkMap/ChunkDistanceManager/isChunkToRemove(long)", """
                    throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("ChunkMap/TrackedEntity/seenBy", """
                public final Set<ServerPlayerConnection> seenBy = new ReferenceOpenHashSet<>(); // Paper - optimise map impl
        """);
        source.insert("after ChunkMap/TrackedEntity/<init>(Entity, int, int, boolean)", """

                // Paper start - use distance map to optimise tracker
                com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<ServerPlayer> lastTrackerCandidates;

                final void updatePlayers(com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<ServerPlayer> newTrackerCandidates) {
                    com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<ServerPlayer> oldTrackerCandidates = this.lastTrackerCandidates;
                    this.lastTrackerCandidates = newTrackerCandidates;

                    if (newTrackerCandidates != null) {
                        Object[] rawData = newTrackerCandidates.getBackingSet();
                        for (int i = 0, len = rawData.length; i < len; ++i) {
                            Object raw = rawData[i];
                            if (!(raw instanceof ServerPlayer)) {
                                continue;
                            }
                            ServerPlayer player = (ServerPlayer)raw;
                            this.updatePlayer(player);
                        }
                    }

                    if (oldTrackerCandidates == newTrackerCandidates) {
                        // this is likely the case.
                        // means there has been no range changes, so we can just use the above for tracking.
                        return;
                    }

                    // stuff could have been removed, so we need to check the trackedPlayers set
                    // for players that were removed

                    for (ServerPlayerConnection conn : this.seenBy.toArray(new ServerPlayerConnection[0])) { // avoid CME
                        if (newTrackerCandidates == null || !newTrackerCandidates.contains(conn.getPlayer())) {
                            this.updatePlayer(conn.getPlayer());
                        }
                    }
                }
                // Paper end - use distance map to optimise tracker
        """);
        source.replace("before ChunkMap/TrackedEntity/updatePlayer(ServerPlayer)/vec3d", "after ChunkMap/TrackedEntity/updatePlayer(ServerPlayer)/d1", """
                        // Paper start - remove allocation of Vec3D here
                        // Vec3 vec3d = player.position().subtract(this.entity.position());
                        double vec3d_dx = player.getX() - this.entity.getX();
                        double vec3d_dz = player.getZ() - this.entity.getZ();
                        // Paper end - remove allocation of Vec3D here
                        double d0 = (double) Math.min(this.getEffectiveRange(), io.papermc.paper.chunk.PlayerChunkLoader.getSendViewDistance(player) * 16); // Paper - per player view distance
                        double d1 = vec3d_dx * vec3d_dx + vec3d_dz * vec3d_dz; // Paper
        """);
        source.insert("after ChunkMap/TrackedEntity/getEffectiveRange()/j", """
                        j = org.spigotmc.TrackingRange.getEntityTrackingRange(entity, j); // Paper
        """);
    }
}
