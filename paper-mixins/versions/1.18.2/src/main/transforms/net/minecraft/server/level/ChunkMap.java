package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkMap implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before import com.google.common.collect.ImmutableList", """
        import co.aikar.timings.Timing; // Paper
        import com.destroystokyo.paper.PaperWorldConfig; // Paper
        """);
        source.insert("before access Lists", """
        import com.google.common.collect.ComparisonChain; // Paper
        """);
        source.insert("after access BitSet", """
        import java.util.HashMap; // Paper
        import java.util.Collection;
        """);
        source.insert("after access List", """
        import java.util.Map; // Paper
        """);
        source.insert("before access CompletableFuture", """
        import java.util.UUID; // Paper
        """);
        source.insert("before access progress", """
        import net.minecraft.server.MCUtil;
        import net.minecraft.server.MinecraftServer;
        """);
        source.insert("after access ChunkStorage", """
        import net.minecraft.world.level.chunk.storage.RegionFile;
        """);
        source.insert("after access Vec3", """
        import it.unimi.dsi.fastutil.objects.ObjectRBTreeSet; // Paper
        """);
        source.replace("after access Player", "before ChunkMap", """
        // CraftBukkit end
        import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet; // Paper

        """);
        source.insert("after ChunkMap/plus", """
            // Paper start - Don't copy
            public final com.destroystokyo.paper.util.map.QueuedChangesMapLong2Object<ChunkHolder> updatingChunks = new com.destroystokyo.paper.util.map.QueuedChangesMapLong2Object<>();
            // Paper end - Don't copy
        """);
        source.replace("before ChunkMap/updatingChunkMap", "after ChunkMap/visibleChunkMap", """
            // Paper - Don't copy
        """);
        source.replace("after ChunkMap/lightEngine", "before ChunkMap/generator", """
            public final BlockableEventLoop<Runnable> mainThreadExecutor; // Paper - public
            final java.util.concurrent.Executor mainInvokingExecutor; // Paper
        """);
        source.insert("after ChunkMap/mainThreadMailbox", """
            // Paper start
            final ProcessorHandle<ChunkTaskPriorityQueueSorter.Message<Runnable>> mailboxLight;
            public void addLightTask(ChunkHolder playerchunk, Runnable run) {
                this.mailboxLight.tell(ChunkTaskPriorityQueueSorter.message(playerchunk, run));
            }
            // Paper end
        """);
        source.insert("after ChunkMap/viewDistance", """
            public final com.destroystokyo.paper.util.misc.PlayerAreaMap playerMobDistanceMap; // Paper
            public final ReferenceOpenHashSet<ChunkHolder> needsChangeBroadcasting = new ReferenceOpenHashSet<>();

            // Paper start - optimise checkDespawn
            public static final int GENERAL_AREA_MAP_SQUARE_RADIUS = 40;
            public static final double GENERAL_AREA_MAP_ACCEPTABLE_SEARCH_RANGE = 16.0 * (GENERAL_AREA_MAP_SQUARE_RADIUS - 1);
            public static final double GENERAL_AREA_MAP_ACCEPTABLE_SEARCH_RANGE_SQUARED = GENERAL_AREA_MAP_ACCEPTABLE_SEARCH_RANGE * GENERAL_AREA_MAP_ACCEPTABLE_SEARCH_RANGE;
            public final com.destroystokyo.paper.util.misc.PlayerAreaMap playerGeneralAreaMap;
            // Paper end - optimise checkDespawn
        """);
        source.replace("ChunkMap/CallbackExecutor/queue", """
                private Runnable queued; // Paper - revert CB changes
        """);
        source.replace("head ChunkMap/CallbackExecutor/execute(Runnable)/block", "tail ChunkMap/CallbackExecutor/execute(Runnable)", """
                    // Paper start - revert CB changes
                    org.spigotmc.AsyncCatcher.catchOp("Callback Executor execute");
                    if (this.queued != null) {
                        LOGGER.error("Failed to schedule runnable", new IllegalStateException("Already queued"));
                        throw new IllegalStateException("Already queued");
                    }
                    this.queued = runnable;
                    // Paper end - revert CB changes
        """);
        source.replace("before ChunkMap/CallbackExecutor/run()/task", "after ChunkMap/CallbackExecutor/run()/call poll", """
                    // Paper start - revert CB changes
                    org.spigotmc.AsyncCatcher.catchOp("Callback Executor execute");
                    Runnable task = this.queued;
                    if (task != null) {
                        this.queued = null;
                        // Paper end - revert CB changes
        """);
        source.insert("before ChunkMap/<init>(ServerLevel, LevelStorageSource.LevelStorageAccess, DataFixer, StructureManager, Executor, BlockableEventLoop<Runnable>, LightChunkGetter, ChunkGenerator, ChunkProgressListener, ChunkStatusUpdateListener, Supplier<DimensionDataStorage>, int, boolean)", """
            final CallbackExecutor chunkLoadConversionCallbackExecutor = new CallbackExecutor(); // Paper
            // Paper start - distance maps
            private final com.destroystokyo.paper.util.misc.PooledLinkedHashSets<ServerPlayer> pooledLinkedPlayerHashSets = new com.destroystokyo.paper.util.misc.PooledLinkedHashSets<>();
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
            public final io.papermc.paper.chunk.PlayerChunkLoader playerChunkManager = new io.papermc.paper.chunk.PlayerChunkLoader(this, this.pooledLinkedPlayerHashSets); // Paper - replace chunk loader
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
                // Paper start - use distance map to optimise entity tracker
                for (int i = 0, len = TRACKING_RANGE_TYPES.length; i < len; ++i) {
                    com.destroystokyo.paper.util.misc.PlayerAreaMap trackMap = this.playerEntityTrackerTrackMaps[i];
                    int trackRange = this.entityTrackerTrackRanges[i];

                    trackMap.add(player, chunkX, chunkZ, Math.min(trackRange, io.papermc.paper.chunk.PlayerChunkLoader.getSendViewDistance(player))); // Paper - per player view distances
                }
                // Paper end - use distance map to optimise entity tracker
                // Note: players need to be explicitly added to distance maps before they can be updated
                this.playerChunkTickRangeMap.add(player, chunkX, chunkZ, DistanceManager.MOB_SPAWN_RANGE); // Paper - optimise ChunkMap#anyPlayerCloseEnoughForSpawning
                this.playerGeneralAreaMap.add(player, chunkX, chunkZ, GENERAL_AREA_MAP_SQUARE_RADIUS); // Paper - optimise checkDespawn
                // Paper start - per player mob spawning
                if (this.playerMobDistanceMap != null) {
                    this.playerMobDistanceMap.add(player, chunkX, chunkZ, this.distanceManager.getSimulationDistance());
                }
                // Paper end - per player mob spawning
            }

            void removePlayerFromDistanceMaps(ServerPlayer player) {

                // Paper start - use distance map to optimise tracker
                for (int i = 0, len = TRACKING_RANGE_TYPES.length; i < len; ++i) {
                    this.playerEntityTrackerTrackMaps[i].remove(player);
                }
                // Paper end - use distance map to optimise tracker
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
                this.playerChunkManager.removePlayer(player); // Paper - replace chunk loader
            }

            void updateMaps(ServerPlayer player) {
                int chunkX = MCUtil.getChunkCoordinate(player.getX());
                int chunkZ = MCUtil.getChunkCoordinate(player.getZ());
                // Note: players need to be explicitly added to distance maps before they can be updated
                // Paper start - use distance map to optimise entity tracker
                for (int i = 0, len = TRACKING_RANGE_TYPES.length; i < len; ++i) {
                    com.destroystokyo.paper.util.misc.PlayerAreaMap trackMap = this.playerEntityTrackerTrackMaps[i];
                    int trackRange = this.entityTrackerTrackRanges[i];

                    trackMap.update(player, chunkX, chunkZ, Math.min(trackRange, io.papermc.paper.chunk.PlayerChunkLoader.getSendViewDistance(player))); // Paper - per player view distances
                }
                // Paper end - use distance map to optimise entity tracker
                this.playerChunkTickRangeMap.update(player, chunkX, chunkZ, DistanceManager.MOB_SPAWN_RANGE); // Paper - optimise ChunkMap#anyPlayerCloseEnoughForSpawning
                this.playerGeneralAreaMap.update(player, chunkX, chunkZ, GENERAL_AREA_MAP_SQUARE_RADIUS); // Paper - optimise checkDespawn
                // Paper start - per player mob spawning
                if (this.playerMobDistanceMap != null) {
                    this.playerMobDistanceMap.update(player, chunkX, chunkZ, this.distanceManager.getSimulationDistance());
                }
                // Paper end - per player mob spawning
                this.playerChunkManager.updatePlayer(player); // Paper - replace chunk loader
            }
            // Paper end
            // Paper start
            public final List<io.papermc.paper.chunk.SingleThreadChunkRegionManager> regionManagers = new java.util.ArrayList<>();
            public final io.papermc.paper.chunk.SingleThreadChunkRegionManager dataRegionManager;

            public static final class DataRegionData implements io.papermc.paper.chunk.SingleThreadChunkRegionManager.RegionData {
                // Paper start - optimise notify()
                private io.papermc.paper.util.maplist.IteratorSafeOrderedReferenceSet<Mob> navigators;

                public io.papermc.paper.util.maplist.IteratorSafeOrderedReferenceSet<Mob> getNavigators() {
                    return this.navigators;
                }

                public boolean addToNavigators(final Mob navigator) {
                    if (this.navigators == null) {
                        this.navigators = new io.papermc.paper.util.maplist.IteratorSafeOrderedReferenceSet<>();
                    }
                    return this.navigators.add(navigator);
                }

                public boolean removeFromNavigators(final Mob navigator) {
                    if (this.navigators == null) {
                        return false;
                    }
                    return this.navigators.remove(navigator);
                }
                // Paper end - optimise notify()
            }

            public static final class DataRegionSectionData implements io.papermc.paper.chunk.SingleThreadChunkRegionManager.RegionSectionData {

                // Paper start - optimise notify()
                private io.papermc.paper.util.maplist.IteratorSafeOrderedReferenceSet<Mob> navigators;

                public io.papermc.paper.util.maplist.IteratorSafeOrderedReferenceSet<Mob> getNavigators() {
                    return this.navigators;
                }

                public boolean addToNavigators(final io.papermc.paper.chunk.SingleThreadChunkRegionManager.RegionSection section, final Mob navigator) {
                    if (this.navigators == null) {
                        this.navigators = new io.papermc.paper.util.maplist.IteratorSafeOrderedReferenceSet<>();
                    }
                    final boolean ret = this.navigators.add(navigator);
                    if (ret) {
                        final DataRegionData data = (DataRegionData)section.getRegion().regionData;
                        if (!data.addToNavigators(navigator)) {
                            throw new IllegalStateException();
                        }
                    }
                    return ret;
                }

                public boolean removeFromNavigators(final io.papermc.paper.chunk.SingleThreadChunkRegionManager.RegionSection section, final Mob navigator) {
                    if (this.navigators == null) {
                        return false;
                    }
                    final boolean ret = this.navigators.remove(navigator);
                    if (ret) {
                        final DataRegionData data = (DataRegionData)section.getRegion().regionData;
                        if (!data.removeFromNavigators(navigator)) {
                            throw new IllegalStateException();
                        }
                    }
                    return ret;
                }
                // Paper end - optimise notify()

                @Override
                public void removeFromRegion(final io.papermc.paper.chunk.SingleThreadChunkRegionManager.RegionSection section,
                                             final io.papermc.paper.chunk.SingleThreadChunkRegionManager.Region from) {
                    final DataRegionSectionData sectionData = (DataRegionSectionData)section.sectionData;
                    final DataRegionData fromData = (DataRegionData)from.regionData;
                    // Paper start - optimise notify()
                    if (sectionData.navigators != null) {
                        for (final Iterator<Mob> iterator = sectionData.navigators.unsafeIterator(io.papermc.paper.util.maplist.IteratorSafeOrderedReferenceSet.ITERATOR_FLAG_SEE_ADDITIONS); iterator.hasNext();) {
                            if (!fromData.removeFromNavigators(iterator.next())) {
                                throw new IllegalStateException();
                            }
                        }
                    }
                    // Paper end - optimise notify()
                }

                @Override
                public void addToRegion(final io.papermc.paper.chunk.SingleThreadChunkRegionManager.RegionSection section,
                                        final io.papermc.paper.chunk.SingleThreadChunkRegionManager.Region oldRegion,
                                        final io.papermc.paper.chunk.SingleThreadChunkRegionManager.Region newRegion) {
                    final DataRegionSectionData sectionData = (DataRegionSectionData)section.sectionData;
                    final DataRegionData oldRegionData = oldRegion == null ? null : (DataRegionData)oldRegion.regionData;
                    final DataRegionData newRegionData = (DataRegionData)newRegion.regionData;
                    // Paper start - optimise notify()
                    if (sectionData.navigators != null) {
                        for (final Iterator<Mob> iterator = sectionData.navigators.unsafeIterator(io.papermc.paper.util.maplist.IteratorSafeOrderedReferenceSet.ITERATOR_FLAG_SEE_ADDITIONS); iterator.hasNext();) {
                            if (!newRegionData.addToNavigators(iterator.next())) {
                                throw new IllegalStateException();
                            }
                        }
                    }
                    // Paper end - optimise notify()
                }
            }

            public final ChunkHolder getUnloadingChunkHolder(int chunkX, int chunkZ) {
                return this.pendingUnloads.get(io.papermc.paper.util.CoordinateUtils.getChunkKey(chunkX, chunkZ));
            }
            // Paper end

            boolean unloadingPlayerChunk = false; // Paper - do not allow ticket level changes while unloading chunks
        """);
        source.replace("after ChunkMap/<init>(ServerLevel, LevelStorageSource.LevelStorageAccess, DataFixer, StructureManager, Executor, BlockableEventLoop<Runnable>, LightChunkGetter, ChunkGenerator, ChunkProgressListener, ChunkStatusUpdateListener, Supplier<DimensionDataStorage>, int, boolean)/call super", "after ChunkMap/<init>(ServerLevel, LevelStorageSource.LevelStorageAccess, DataFixer, StructureManager, Executor, BlockableEventLoop<Runnable>, LightChunkGetter, ChunkGenerator, ChunkProgressListener, ChunkStatusUpdateListener, Supplier<DimensionDataStorage>, int, boolean)/call clone", """
                // Paper - don't copy
        """);
        source.replace("after ChunkMap/<init>(ServerLevel, LevelStorageSource.LevelStorageAccess, DataFixer, StructureManager, Executor, BlockableEventLoop<Runnable>, LightChunkGetter, ChunkGenerator, ChunkProgressListener, ChunkStatusUpdateListener, Supplier<DimensionDataStorage>, int, boolean)/new Long2LongOpenHashMap", "after ChunkMap/<init>(ServerLevel, LevelStorageSource.LevelStorageAccess, DataFixer, StructureManager, Executor, BlockableEventLoop<Runnable>, LightChunkGetter, ChunkGenerator, ChunkProgressListener, ChunkStatusUpdateListener, Supplier<DimensionDataStorage>, int, boolean)/call newConcurrentLinkedQueue", "");
        source.insert("before ChunkMap/<init>(ServerLevel, LevelStorageSource.LevelStorageAccess, DataFixer, StructureManager, Executor, BlockableEventLoop<Runnable>, LightChunkGetter, ChunkGenerator, ChunkProgressListener, ChunkStatusUpdateListener, Supplier<DimensionDataStorage>, int, boolean)/path", """
                this.unloadQueue = new com.destroystokyo.paper.utils.CachedSizeConcurrentLinkedQueue<>(); // Paper - need constant-time size()
        """);
        source.insert("before ChunkMap/<init>(ServerLevel, LevelStorageSource.LevelStorageAccess, DataFixer, StructureManager, Executor, BlockableEventLoop<Runnable>, LightChunkGetter, ChunkGenerator, ChunkProgressListener, ChunkStatusUpdateListener, Supplier<DimensionDataStorage>, int, boolean)/threadedmailbox", """
                // Paper start
                this.mainInvokingExecutor = (run) -> {
                    if (MCUtil.isMainThread()) {
                        run.run();
                    } else {
                        mainThreadExecutor.execute(run);
                    }
                };
                // Paper end
        """);
        source.replace("ChunkMap/<init>(ServerLevel, LevelStorageSource.LevelStorageAccess, DataFixer, StructureManager, Executor, BlockableEventLoop<Runnable>, LightChunkGetter, ChunkGenerator, ChunkProgressListener, ChunkStatusUpdateListener, Supplier<DimensionDataStorage>, int, boolean)/threadedmailbox1", """
                ProcessorMailbox<Runnable> lightthreaded; ProcessorMailbox<Runnable> threadedmailbox1 = lightthreaded = ProcessorMailbox.create(executor, "light"); // Paper
        """);
        source.insert("before ChunkMap/<init>(ServerLevel, LevelStorageSource.LevelStorageAccess, DataFixer, StructureManager, Executor, BlockableEventLoop<Runnable>, LightChunkGetter, ChunkGenerator, ChunkProgressListener, ChunkStatusUpdateListener, Supplier<DimensionDataStorage>, int, boolean)/call hasSkyLight", """
                this.mailboxLight = this.queueSorter.getProcessor(lightthreaded, false);// Paper
        """);
        source.insert("tail ChunkMap/<init>(ServerLevel, LevelStorageSource.LevelStorageAccess, DataFixer, StructureManager, Executor, BlockableEventLoop<Runnable>, LightChunkGetter, ChunkGenerator, ChunkProgressListener, ChunkStatusUpdateListener, Supplier<DimensionDataStorage>, int, boolean)", """
                // Paper start
                this.dataRegionManager = new io.papermc.paper.chunk.SingleThreadChunkRegionManager(this.level, 2, (1.0 / 3.0), 1, 6, "Data", DataRegionData::new, DataRegionSectionData::new);
                this.regionManagers.add(this.dataRegionManager);
                // Paper end
                this.playerMobDistanceMap = this.level.paperConfig.perPlayerMobSpawns ? new com.destroystokyo.paper.util.misc.PlayerAreaMap(this.pooledLinkedPlayerHashSets) : null; // Paper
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

            // Paper start - Chunk Prioritization
            public void queueHolderUpdate(ChunkHolder playerchunk) {
                Runnable runnable = () -> {
                    if (isUnloading(playerchunk)) {
                        return; // unloaded
                    }
                    distanceManager.pendingChunkUpdates.add(playerchunk);
                    if (!distanceManager.pollingPendingChunkUpdates) {
                        level.getChunkSource().runDistanceManagerUpdates();
                    }
                };
                if (MCUtil.isMainThread()) {
                    // We can't use executor here because it will not execute tasks if its currently in the middle of executing tasks...
                    runnable.run();
                } else {
                    mainThreadExecutor.execute(runnable);
                }
            }

            private boolean isUnloading(ChunkHolder playerchunk) {
                return playerchunk == null || toDrop.contains(playerchunk.pos.toLong());
            }

            private void updateChunkPriorityMap(it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap map, long chunk, int level) {
                int prev = map.getOrDefault(chunk, -1);
                if (level > prev) {
                    map.put(chunk, level);
                }
            }
            // Paper end

            // Paper start
            public void updatePlayerMobTypeMap(Entity entity) {
                if (!this.level.paperConfig.perPlayerMobSpawns) {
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
                return this.updatingChunks.getUpdating(pos); // Paper - Don't copy
        """);
        source.replace("after ChunkMap/getVisibleChunkIfPresent(long)/pos", "tail ChunkMap/getVisibleChunkIfPresent(long)", """
                // Paper start - Don't copy
                if (Thread.currentThread() == this.level.thread) {
                    return this.updatingChunks.getVisible(pos);
                }
                return this.updatingChunks.getVisibleAsync(pos);
                // Paper end - Don't copy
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
        source.insert("after ChunkMap/getChunkRangeFuture(ChunkPos, int, IntFunction<ChunkStatus>)/k", """
                ChunkHolder requestingNeighbor = getUpdatingChunkIfPresent(centerChunk.toLong()); // Paper
        """);
        source.insert("after ChunkMap/getChunkRangeFuture(ChunkPos, int, IntFunction<ChunkStatus>)/completablefuture", """
                        // Paper start
                        if (requestingNeighbor != null && requestingNeighbor != playerchunk && !completablefuture.isDone()) {
                            requestingNeighbor.onNeighborRequest(playerchunk, chunkstatus);
                            completablefuture.thenAccept(either -> {
                                requestingNeighbor.onNeighborDone(playerchunk, chunkstatus, either.left().orElse(null));
                            });
                        }
                        // Paper end
        """);
        source.replace("ChunkMap/debugFuturesAndCreateReportedException(IllegalStateException, String)/access updatingChunkMap", """
                this.updatingChunks.getUpdatingValuesCopy().forEach(consumer); // Paper
        """);
        source.replace("before ChunkMap/debugFuturesAndCreateReportedException(IllegalStateException, String)/access visibleChunkMap", "before ChunkMap/debugFuturesAndCreateReportedException(IllegalStateException, String)/crashreport", """
                this.updatingChunks.getVisibleValuesCopy().forEach(consumer); // Paper
        """);
        source.replace("after ChunkMap/prepareEntityTickingChunk(ChunkPos)/call mapLeft", "tail ChunkMap/prepareEntityTickingChunk(ChunkPos)", """
                }, this.mainInvokingExecutor); // Paper
        """);
        source.insert("after ChunkMap/updateChunkScheduling(long, int, ChunkHolder, int)/k", """
                if (this.unloadingPlayerChunk) { net.minecraft.server.MinecraftServer.LOGGER.error("Cannot tick distance manager while unloading playerchunks", new Throwable()); throw new IllegalStateException("Cannot tick distance manager while unloading playerchunks"); } // Paper
        """);
        source.insert("tail ChunkMap/updateChunkScheduling(long, int, ChunkHolder, int)/block [9/10]", """
                            holder.onChunkAdd(); // Paper - optimise anyPlayerCloseEnoughForSpawning - PUT HERE AFTER RE-ADDING ONLY
        """);
        source.insert("after ChunkMap/updateChunkScheduling(long, int, ChunkHolder, int)/new ChunkPos", """
                            // Paper start
                            for (int index = 0, len = this.regionManagers.size(); index < len; ++index) {
                                this.regionManagers.get(index).addChunk(holder.pos.x, holder.pos.z);
                            }
                            // Paper end
        """);
        source.insert("after ChunkMap/updateChunkScheduling(long, int, ChunkHolder, int)/if [6/6]", """
                        this.getPoiManager().dequeueUnload(holder.pos.longKey); // Paper - unload POI data
        """);
        source.replace("ChunkMap/updateChunkScheduling(long, int, ChunkHolder, int)/call put", """
                        this.updatingChunks.queueUpdate(pos, holder); // Paper - Don't copy
        """);
        source.insert("after ChunkMap/close()/access queueSorter", """
                    this.level.asyncChunkTaskManager.close(true); // Paper - Required since we're closing regionfiles in the next line
        """);
        source.insert("before ChunkMap/saveAllChunks(boolean)", """
            // Paper start - incremental autosave
            final ObjectRBTreeSet<ChunkHolder> autoSaveQueue = new ObjectRBTreeSet<>((playerchunk1, playerchunk2) -> {
                int timeCompare =  Long.compare(playerchunk1.lastAutoSaveTime, playerchunk2.lastAutoSaveTime);
                if (timeCompare != 0) {
                    return timeCompare;
                }

                return Long.compare(MCUtil.getCoordinateKey(playerchunk1.pos), MCUtil.getCoordinateKey(playerchunk2.pos));
            });

            protected void saveIncrementally() {
                int savedThisTick = 0;
                // optimized since we search far less chunks to hit ones that need to be saved
                List<ChunkHolder> reschedule = new java.util.ArrayList<>(this.level.paperConfig.maxAutoSaveChunksPerTick);
                long currentTick = this.level.getGameTime();
                long maxSaveTime = currentTick - this.level.paperConfig.autoSavePeriod;

                for (Iterator<ChunkHolder> iterator = this.autoSaveQueue.iterator(); iterator.hasNext();) {
                    ChunkHolder playerchunk = iterator.next();
                    if (playerchunk.lastAutoSaveTime > maxSaveTime) {
                        break;
                    }

                    iterator.remove();

                    ChunkAccess ichunkaccess = playerchunk.getChunkToSave().getNow(null);
                    if (ichunkaccess instanceof LevelChunk) {
                        boolean shouldSave = ((LevelChunk)ichunkaccess).lastSaveTime <= maxSaveTime;

                        if (shouldSave && this.save(ichunkaccess) && this.level.entityManager.storeChunkSections(playerchunk.pos.toLong(), entity -> {})) {
                            ++savedThisTick;

                            if (!playerchunk.setHasBeenLoaded()) {
                                // do not fall through to reschedule logic
                                playerchunk.inactiveTimeStart = currentTick;
                                if (savedThisTick >= this.level.paperConfig.maxAutoSaveChunksPerTick) {
                                    break;
                                }
                                continue;
                            }
                        }
                    }

                    reschedule.add(playerchunk);

                    if (savedThisTick >= this.level.paperConfig.maxAutoSaveChunksPerTick) {
                        break;
                    }
                }

                for (int i = 0, len = reschedule.size(); i < len; ++i) {
                    ChunkHolder playerchunk = reschedule.get(i);
                    playerchunk.lastAutoSaveTime = this.level.getGameTime();
                    this.autoSaveQueue.add(playerchunk);
                }
            }
            // Paper end

        """);
        source.insert("head ChunkMap/saveAllChunks(boolean)", """
                // Paper start - do not overload I/O threads with too much work when saving
                int[] saved = new int[1];
                int maxAsyncSaves = 50;
                Runnable onChunkSave = () -> {
                    if (++saved[0] >= maxAsyncSaves) {
                        saved[0] = 0;
                        com.destroystokyo.paper.io.PaperFileIOThread.Holder.INSTANCE.flush();
                    }
                };
                // Paper end - do not overload I/O threads with too much work when saving
        """);
        source.replace("ChunkMap/saveAllChunks(boolean)/list", """
                    List<ChunkHolder> list = (List) this.updatingChunks.getVisibleValuesCopy().stream().filter(ChunkHolder::wasAccessibleSinceLastSave).peek(ChunkHolder::refreshAccessibility).collect(Collectors.toList()); // Paper
        """);
        source.insert("before ChunkMap/saveAllChunks(boolean)/call setFalse", """
                        boolean isShuttingDown = level.getServer().hasStopped(); // Paper
        """);
        source.insert("before ChunkMap/saveAllChunks(boolean)/call setTrue", """
                            onChunkSave.run(); // Paper - do not overload I/O threads with too much work when saving
        """);
        source.replace("ChunkMap/saveAllChunks(boolean)/call flushWorker", """
                    //this.flushWorker(); // Paper - nuke IOWorker
                    this.level.asyncChunkTaskManager.flush(); // Paper - flush to preserve behavior compat with pre-async behaviour
        """);
        source.replace("head ChunkMap/saveAllChunks(boolean)/block [9/9]", "tail ChunkMap/saveAllChunks(boolean)/block [9/9]", """
                    this.updatingChunks.getVisibleValuesCopy().forEach(this::saveChunkIfNeeded); // Paper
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
                return this.lightEngine.hasLightWork() || !this.pendingUnloads.isEmpty() || !this.updatingChunks.getUpdatingValuesCopy().isEmpty() || this.poiManager.hasWork() || !this.toDrop.isEmpty() || !this.unloadQueue.isEmpty() || this.queueSorter.hasWork() || this.distanceManager.hasTickets(); // Paper
        """);
        source.replace("after ChunkMap/processUnloads(BooleanSupplier)/longiterator", "after ChunkMap/processUnloads(BooleanSupplier)/i", """
                for (int i = 0; longiterator.hasNext() && (shouldKeepTicking.getAsBoolean() || i < 200 || this.toDrop.size() > 2000); longiterator.remove()) { // Paper - diff on change
        """);
        source.replace("after ChunkMap/processUnloads(BooleanSupplier)/j", "after ChunkMap/processUnloads(BooleanSupplier)/playerchunk", """
                    ChunkHolder playerchunk = this.updatingChunks.queueRemove(j); // Paper - Don't copy
        """);
        source.insert("before ChunkMap/processUnloads(BooleanSupplier)/call put", """
                        playerchunk.onChunkRemove(); // Paper
        """);
        source.replace("ChunkMap/processUnloads(BooleanSupplier)/k", """
                int k = Math.max(100, this.unloadQueue.size() - 2000); // Paper - Unload more than just up to queue size 2000
        """);
        source.replace("after ChunkMap/processUnloads(BooleanSupplier)/l", "after ChunkMap/processUnloads(BooleanSupplier)/block [5/6]", """
                // Paper - incremental chunk and player saving
        """);
        source.replace("ChunkMap/scheduleUnload(long, ChunkHolder)/access pendingUnloads", """
                        // Paper start - do not allow ticket level changes while unloading chunks
                        org.spigotmc.AsyncCatcher.catchOp("playerchunk unload");
                        boolean unloadingBefore = this.unloadingPlayerChunk;
                        this.unloadingPlayerChunk = true;
                        try {
                            // Paper end - do not allow ticket level changes while unloading chunks
                        // Paper start
                        boolean removed;
                        if ((removed = this.pendingUnloads.remove(pos, holder)) && ichunkaccess != null) {
                            for (int index = 0, len = this.regionManagers.size(); index < len; ++index) {
                                this.regionManagers.get(index).removeChunk(holder.pos.x, holder.pos.z);
                            }
                            // Paper end
                            this.getPoiManager().queueUnload(holder.pos.longKey, MinecraftServer.currentTickLong + 1); // Paper - unload POI data
        """);
        source.replace("ChunkMap/scheduleUnload(long, ChunkHolder)/call save", """
                            // Paper start - async chunk saving
                            try {
                                this.asyncSave(ichunkaccess);
                            } catch (ThreadDeath ex) {
                                throw ex; // bye
                            } catch (Throwable ex) {
                                LOGGER.error("Failed to prepare async save, attempting synchronous save", ex);
                                this.save(ichunkaccess);
                            }
                            // Paper end - async chunk saving
        """);
        source.insert("after ChunkMap/scheduleUnload(long, ChunkHolder)/if [4/5]", """
                            this.autoSaveQueue.remove(holder); // Paper
        """);
        source.insert("after ChunkMap/scheduleUnload(long, ChunkHolder)/call toLong", """
                        } else if (removed) { // Paper start
                        for (int index = 0, len = this.regionManagers.size(); index < len; ++index) {
                            this.regionManagers.get(index).removeChunk(holder.pos.x, holder.pos.z);
        """);
        source.insert("after ChunkMap/scheduleUnload(long, ChunkHolder)/if [2/5]", """
                        this.getPoiManager().queueUnload(holder.pos.longKey, MinecraftServer.currentTickLong + 1); // Paper - unload POI data
                    } // Paper end
                        } finally { this.unloadingPlayerChunk = unloadingBefore; } // Paper - do not allow ticket level changes while unloading chunks
        """);
        source.replace("ChunkMap/promoteChunkMap()/call clone", """
                    // Paper start - Don't copy
                    synchronized (this.updatingChunks) {
                        this.updatingChunks.performUpdates();
                    }
                    // Paper end - Don't copy

        """);
        source.insert("before ChunkMap/schedule(ChunkHolder, ChunkStatus)/if [2/3]", """
                    // Paper start - revert 1.17 chunk system changes
                    CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>> future = holder.getOrScheduleFuture(requiredStatus.getParent(), this);
                return future.thenComposeAsync((either) -> {
                    Optional<ChunkAccess> optional = either.left();
                    if (!optional.isPresent()) {
                        return CompletableFuture.completedFuture(either);
                    }
                    // Paper end - revert 1.17 chunk system changes
        """);
        source.replace("ChunkMap/schedule(ChunkHolder, ChunkStatus)/optional", """
                    // Paper - revert 1.17 chunk system changes
        """);
        source.insert("after ChunkMap/schedule(ChunkHolder, ChunkStatus)/if [3/3]", """
                }, this.mainThreadExecutor).thenComposeAsync(CompletableFuture::completedFuture, this.mainThreadExecutor); // Paper - revert 1.17 chunk system changes
        """);
        source.replace("head ChunkMap/scheduleChunkLoad(ChunkPos)", "before ChunkMap/scheduleChunkLoad(ChunkPos)/call getProfiler", """
                // Paper start - Async chunk io
                final java.util.function.BiFunction<ChunkSerializer.InProgressChunkHolder, Throwable, Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>> syncLoadComplete = (chunkHolder, ioThrowable) -> {
                    try (Timing ignored = this.level.timings.chunkLoad.startTimingIfSync()) { // Paper
        """);
        source.replace("ChunkMap/scheduleChunkLoad(ChunkPos)/nbttagcompound", """
                        // Paper start
                        if (ioThrowable != null) {
                            com.destroystokyo.paper.util.SneakyThrow.sneaky(ioThrowable);
                        }
                        this.poiManager.loadInData(pos, chunkHolder.poiData);
                        chunkHolder.tasks.forEach(Runnable::run);
                        this.getPoiManager().dequeueUnload(pos.longKey); // Paper
                        // Paper end
        """);
        source.replace("before ChunkMap/scheduleChunkLoad(ChunkPos)/not_equal_to", "before ChunkMap/scheduleChunkLoad(ChunkPos)/call getStatus", """
                        if (chunkHolder.protoChunk != null) {try (Timing ignored2 = this.level.timings.chunkLoadLevelTimer.startTimingIfSync()) { // Paper start - timings // Paper - chunk is created async
                            if (true) {
                                ProtoChunk protochunk = chunkHolder.protoChunk;
        """);
        source.replace("tail ChunkMap/scheduleChunkLoad(ChunkPos)/block [4/8]", "before ChunkMap/scheduleChunkLoad(ChunkPos)/reportedexception", """
                        }} // Paper
        """);
        source.replace("after ChunkMap/scheduleChunkLoad(ChunkPos)/type_cast", "tail ChunkMap/scheduleChunkLoad(ChunkPos)", """
                    // Paper start - Async chunk io
                };
                CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>> ret = new CompletableFuture<>();

                Consumer<ChunkSerializer.InProgressChunkHolder> chunkHolderConsumer = (ChunkSerializer.InProgressChunkHolder holder) -> {
                    // Go into the chunk load queue and not server task queue so we can be popped out even faster.
                    com.destroystokyo.paper.io.chunk.ChunkTaskManager.queueChunkWaitTask(() -> {
                        try {
                            ret.complete(syncLoadComplete.apply(holder, null));
                        } catch (Exception e) {
                            ret.completeExceptionally(e);
                        }
                    });
                };

                CompletableFuture<CompoundTag> chunkSaveFuture = this.level.asyncChunkTaskManager.getChunkSaveFuture(pos.x, pos.z);
                // Paper start
                ChunkHolder playerChunk = getUpdatingChunkIfPresent(pos.toLong());
                int chunkPriority = playerChunk != null ? playerChunk.requestedPriority : 33;
                int priority = com.destroystokyo.paper.io.PrioritizedTaskQueue.NORMAL_PRIORITY;

                if (chunkPriority <= 10) {
                    priority = com.destroystokyo.paper.io.PrioritizedTaskQueue.HIGHEST_PRIORITY;
                } else if (chunkPriority <= 20) {
                    priority = com.destroystokyo.paper.io.PrioritizedTaskQueue.HIGH_PRIORITY;
                }
                boolean isHighestPriority = priority == com.destroystokyo.paper.io.PrioritizedTaskQueue.HIGHEST_PRIORITY;
                // Paper end
                if (chunkSaveFuture != null) {
                    this.level.asyncChunkTaskManager.scheduleChunkLoad(pos.x, pos.z, priority, chunkHolderConsumer, isHighestPriority, chunkSaveFuture); // Paper
                } else {
                    this.level.asyncChunkTaskManager.scheduleChunkLoad(pos.x, pos.z, priority, chunkHolderConsumer, isHighestPriority); // Paper
                }
                this.level.asyncChunkTaskManager.raisePriority(pos.x, pos.z, priority); // Paper
                return ret;
                // Paper end
        """);
        source.insert("after ChunkMap/scheduleChunkGeneration(ChunkHolder, ChunkStatus)/runnable", """
                    // Paper start - optimize chunk status progression without jumping through thread pool
                    if (holder.canAdvanceStatus()) {
                        this.mainInvokingExecutor.execute(runnable);
                        return;
                    }
                    // Paper end
        """);
        source.replace("after ChunkMap/scheduleChunkGeneration(ChunkHolder, ChunkStatus)/call map", "tail ChunkMap/scheduleChunkGeneration(ChunkHolder, ChunkStatus)", """
                }, executor).thenComposeAsync((either) -> { // Paper start - force competion on the main thread
                    return CompletableFuture.completedFuture(either);
                }, this.mainThreadExecutor); // use the main executor, we want to ensure only one chunk callback can be completed per runnable execute
                // Paper end - force competion on the main thread
        """);
        source.insert("before ChunkMap/postLoadProtoChunk(ServerLevel, List<CompoundTag>)/return", """
                        checkDupeUUID(world, entity); // Paper
        """);
        source.insert("after ChunkMap/protoChunkToFullChunk(ChunkHolder)/ichunkaccess", """
                        try (Timing ignored = level.timings.chunkPostLoad.startTimingIfSync()) { // Paper
        """);
        source.insert("tail ChunkMap/protoChunkToFullChunk(ChunkHolder)/block [3/9]", """
                        } // Paper
        """);
        source.replace("ChunkMap/protoChunkToFullChunk(ChunkHolder)/call tell", """
                    mailbox.tell(ChunkTaskPriorityQueueSorter.message(runnable, i, () -> 1)); // Paper - final loads are always urgent!
        """);
        source.insert("before ChunkMap/prepareTickingChunk(ChunkHolder)", """
            // Paper start
            private static void checkDupeUUID(ServerLevel level, Entity entity) {
                PaperWorldConfig.DuplicateUUIDMode mode = level.paperConfig.duplicateUUIDMode;
                if (mode != PaperWorldConfig.DuplicateUUIDMode.WARN
                    && mode != PaperWorldConfig.DuplicateUUIDMode.DELETE
                    && mode != PaperWorldConfig.DuplicateUUIDMode.SAFE_REGEN) {
                    return;
                }
                Entity other = level.getEntity(entity.getUUID());

                if (mode == PaperWorldConfig.DuplicateUUIDMode.SAFE_REGEN && other != null && !other.isRemoved()
                    && Objects.equals(other.getEncodeId(), entity.getEncodeId())
                    && entity.getBukkitEntity().getLocation().distance(other.getBukkitEntity().getLocation()) < level.paperConfig.duplicateUUIDDeleteRange
                ) {
                    if (ServerLevel.DEBUG_ENTITIES) LOGGER.warn("[DUPE-UUID] Duplicate UUID found used by " + other + ", deleted entity " + entity + " because it was near the duplicate and likely an actual duplicate. See https://github.com/PaperMC/Paper/issues/1223 for discussion on what this is about.");
                    entity.discard();
                    return;
                }
                if (other != null && !other.isRemoved()) {
                    switch (mode) {
                        case SAFE_REGEN: {
                            entity.setUUID(UUID.randomUUID());
                            if (ServerLevel.DEBUG_ENTITIES) LOGGER.warn("[DUPE-UUID] Duplicate UUID found used by " + other + ", regenerated UUID for " + entity + ". See https://github.com/PaperMC/Paper/issues/1223 for discussion on what this is about.");
                            break;
                        }
                        case DELETE: {
                            if (ServerLevel.DEBUG_ENTITIES) LOGGER.warn("[DUPE-UUID] Duplicate UUID found used by " + other + ", deleted entity " + entity + ". See https://github.com/PaperMC/Paper/issues/1223 for discussion on what this is about.");
                            entity.discard();
                            break;
                        }
                        default:
                            if (ServerLevel.DEBUG_ENTITIES) LOGGER.warn("[DUPE-UUID] Duplicate UUID found used by " + other + ", doing nothing to " + entity + ". See https://github.com/PaperMC/Paper/issues/1223 for discussion on what this is about.");
                            break;
                    }
                }
            }
            // Paper end
        """);
        source.replace("after ChunkMap/prepareTickingChunk(ChunkHolder)/list", "after ChunkMap/prepareTickingChunk(ChunkHolder)/divide", """
                        // Paper start - revert 1.18.2 diff
                        final LevelChunk chunk = (LevelChunk) list.get(list.size() / 2);
                        chunk.postProcessGeneration();
                        this.level.startTickingChunk(chunk);
                        return chunk;
        """);
        source.replace("head ChunkMap/prepareTickingChunk(ChunkHolder)/block [5/11]", "after ChunkMap/prepareTickingChunk(ChunkHolder)/completablefuture1", """
                    this.mainThreadMailbox.tell(ChunkTaskPriorityQueueSorter.message(holder, () -> ChunkMap.this.chunkLoadConversionCallbackExecutor.execute(runnable))); // Paper - delay running Chunk post processing until outside of the sorter to prevent a deadlock scenario when post processing causes another chunk request.
                }); // Paper end - revert 1.18.2 diff
        """);
        source.replace("before ChunkMap/prepareTickingChunk(ChunkHolder)/mutableobject", "after ChunkMap/prepareTickingChunk(ChunkHolder)/call forEach", """
                        // Paper - no-tick view distance - moved to Chunk neighbour update
        """);
        source.replace("before ChunkMap/prepareAccessibleChunk(ChunkHolder)/runnable", "tail ChunkMap/prepareAccessibleChunk(ChunkHolder)", """
                }, this.mainThreadExecutor); // Paper - queue to execute immediately so this doesn't delay chunk unloading
        """);
        source.insert("before ChunkMap/save(ChunkAccess)", """
            // Paper start - async chunk save for unload
            // Note: This is very unsafe to call if the chunk is still in use.
            // This is also modeled after PlayerChunkMap#save(IChunkAccess, boolean), with the intentional difference being
            // serializing the chunk is left to a worker thread.
            private void asyncSave(ChunkAccess chunk) {
                ChunkPos chunkPos = chunk.getPos();
                CompoundTag poiData;
                try (Timing ignored = this.level.timings.chunkUnloadPOISerialization.startTiming()) {
                    poiData = this.poiManager.getData(chunk.getPos());
                }

                com.destroystokyo.paper.io.PaperFileIOThread.Holder.INSTANCE.scheduleSave(this.level, chunkPos.x, chunkPos.z,
                    poiData, null, com.destroystokyo.paper.io.PrioritizedTaskQueue.NORMAL_PRIORITY);

                if (!chunk.isUnsaved()) {
                    return;
                }

                ChunkStatus chunkstatus = chunk.getStatus();

                // Copied from PlayerChunkMap#save(IChunkAccess, boolean)
                if (chunkstatus.getChunkType() != ChunkStatus.ChunkType.LEVELCHUNK) {
                    // Paper start - Optimize save by using status cache
                    if (chunkstatus == ChunkStatus.EMPTY && chunk.getAllStarts().values().stream().noneMatch(StructureStart::isValid)) {
                        return;
                    }
                }

                ChunkSerializer.AsyncSaveData asyncSaveData;
                try (Timing ignored = this.level.timings.chunkUnloadPrepareSave.startTiming()) {
                    asyncSaveData = ChunkSerializer.getAsyncSaveData(this.level, chunk);
                }

                this.level.asyncChunkTaskManager.scheduleChunkSave(chunkPos.x, chunkPos.z, com.destroystokyo.paper.io.PrioritizedTaskQueue.NORMAL_PRIORITY,
                    asyncSaveData, chunk);

                chunk.setUnsaved(false);
                chunk.setLastSaved(this.level.getGameTime()); // Paper - track last saved time
            }
            // Paper end

        """);
        source.insert("head ChunkMap/save(ChunkAccess)", """
                try (co.aikar.timings.Timing ignored = this.level.timings.chunkSave.startTiming()) { // Paper
        """);
        source.insert("before ChunkMap/save(ChunkAccess)/call setUnsaved", """
                    chunk.setLastSaved(this.level.getGameTime()); // Paper - track save time
        """);
        source.replace("after ChunkMap/save(ChunkAccess)/not_equal_to", "after ChunkMap/save(ChunkAccess)/call isExistingChunkFull", """
                            if (false && this.isExistingChunkFull(chunkcoordintpair)) { // Paper
        """);
        source.replace("ChunkMap/save(ChunkAccess)/nbttagcompound", """
                        CompoundTag nbttagcompound;
                        try (co.aikar.timings.Timing ignored1 = this.level.timings.chunkSaveDataSerialization.startTiming()) { // Paper
                            nbttagcompound = ChunkSerializer.write(this.level, chunk);
                        } // Paper
        """);
        source.replace("before ChunkMap/save(ChunkAccess)/use nbttagcompound", "before ChunkMap/save(ChunkAccess)/call markPosition", """
                        // Paper start - async chunk io
                        com.destroystokyo.paper.io.PaperFileIOThread.Holder.INSTANCE.scheduleSave(this.level, chunkcoordintpair.x, chunkcoordintpair.z,
                            null, nbttagcompound, com.destroystokyo.paper.io.PrioritizedTaskQueue.NORMAL_PRIORITY);
                        // Paper end - async chunk io
        """);
        source.insert("after ChunkMap/save(ChunkAccess)/new_array", """
                        com.destroystokyo.paper.exception.ServerInternalException.reportInternalException(exception); // Paper
        """);
        source.insert("tail ChunkMap/save(ChunkAccess)", """
                } // Paper
        """);
        source.replace("after ChunkMap/setViewDistance(int)/assignment", "after ChunkMap/setViewDistance(int)/while_loop", """
                    this.playerChunkManager.setLoadDistance(this.viewDistance); // Paper - replace player loader system
        """);
        source.replace("before ChunkMap/updateChunkTracking(ServerPlayer, ChunkPos, MutableObject<ClientboundLevelChunkWithLightPacket>, boolean, boolean)", "head ChunkMap/updateChunkTracking(ServerPlayer, ChunkPos, MutableObject<ClientboundLevelChunkWithLightPacket>, boolean, boolean)", """
            // Paper start - replace player loader system
            public void setTickViewDistance(int distance) {
                this.playerChunkManager.setTickDistance(distance);
            }
            // Paper end - replace player loader system

            public void updateChunkTracking(ServerPlayer player, ChunkPos pos, MutableObject<java.util.Map<Object, ClientboundLevelChunkWithLightPacket>> packet, boolean oldWithinViewDistance, boolean newWithinViewDistance) { // Paper - Anti-Xray - Bypass // Paper - public
        """);
        source.replace("ChunkMap/updateChunkTracking(ServerPlayer, ChunkPos, MutableObject<ClientboundLevelChunkWithLightPacket>, boolean, boolean)/chunk", """
                            LevelChunk chunk = playerchunk.getSendingChunk(); // Paper - replace chunk loader system
        """);
        source.replace("head ChunkMap/size()", "tail ChunkMap/size()", """
                return this.updatingChunks.getVisibleMap().size(); // Paper - Don't copy
        """);
        source.replace("head ChunkMap/getChunks()", "tail ChunkMap/getChunks()", """
                return Iterables.unmodifiableIterable(this.updatingChunks.getVisibleValuesCopy()); // Paper
        """);
        source.replace("after ChunkMap/dumpChunks(Writer)/csvwriter", "after ChunkMap/dumpChunks(Writer)/call iterator", """
                // Paper - replace loader system
                ObjectBidirectionalIterator objectbidirectionaliterator = this.updatingChunks.getVisibleMap().clone().long2ObjectEntrySet().fastIterator(); // Paper
        """);
        source.replace("after ChunkMap/dumpChunks(Writer)/call size", "after ChunkMap/dumpChunks(Writer)/call getLevel", """
                    }).orElse(0), "Use ticket level", -1000, optional1.map((chunk) -> { // Paper - replace loader system
        """);
        source.insert("before ChunkMap/readChunk(ChunkPos)", """
            // Paper start - Asynchronous chunk io
            @Nullable
            @Override
            public CompoundTag read(ChunkPos chunkcoordintpair) throws IOException {
                if (Thread.currentThread() != com.destroystokyo.paper.io.PaperFileIOThread.Holder.INSTANCE) {
                    CompoundTag ret = com.destroystokyo.paper.io.PaperFileIOThread.Holder.INSTANCE
                        .loadChunkDataAsyncFuture(this.level, chunkcoordintpair.x, chunkcoordintpair.z, com.destroystokyo.paper.io.IOUtil.getPriorityForCurrentThread(),
                            false, true, true).join().chunkData;

                    if (ret == com.destroystokyo.paper.io.PaperFileIOThread.FAILURE_VALUE) {
                        throw new IOException("See logs for further detail");
                    }
                    return ret;
                }
                return super.read(chunkcoordintpair);
            }

            @Override
            public void write(ChunkPos chunkcoordintpair, CompoundTag nbttagcompound) throws IOException {
                if (Thread.currentThread() != com.destroystokyo.paper.io.PaperFileIOThread.Holder.INSTANCE) {
                    com.destroystokyo.paper.io.PaperFileIOThread.Holder.INSTANCE.scheduleSave(
                        this.level, chunkcoordintpair.x, chunkcoordintpair.z, null, nbttagcompound,
                        com.destroystokyo.paper.io.IOUtil.getPriorityForCurrentThread());
                    return;
                }
                super.write(chunkcoordintpair, nbttagcompound);
            }
            // Paper end

        """);
        source.insert("after ChunkMap/readChunk(ChunkPos)/call read", """
                // Paper start - Cache chunk status on disk
                if (nbttagcompound == null) {
                    return null;
                }
        """);
        source.replace("before ChunkMap/readChunk(ChunkPos)/return", "tail ChunkMap/readChunk(ChunkPos)", """
                nbttagcompound = this.upgradeChunkTag(this.level.getTypeKey(), this.overworldDataStorage, nbttagcompound, this.generator.getTypeNameForDataFixer(), pos, level); // CraftBukkit
                if (nbttagcompound == null) {
                    return null;
                }

                this.updateChunkStatusOnDisk(pos, nbttagcompound);

                return nbttagcompound;
                // Paper end
        """);
        source.insert("after ChunkMap/readChunk(ChunkPos)", """

            // Paper start - chunk status cache "api"
            public ChunkStatus getChunkStatusOnDiskIfCached(ChunkPos chunkPos) {
                RegionFile regionFile = regionFileCache.getRegionFileIfLoaded(chunkPos);

                return regionFile == null ? null : regionFile.getStatusIfCached(chunkPos.x, chunkPos.z);
            }

            public ChunkStatus getChunkStatusOnDisk(ChunkPos chunkPos) throws IOException {
                RegionFile regionFile = regionFileCache.getRegionFile(chunkPos, true);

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
                RegionFile regionFile = regionFileCache.getRegionFile(chunkPos, false);

                regionFile.setStatus(chunkPos.x, chunkPos.z, ChunkSerializer.getStatus(compound));
            }

            public ChunkAccess getUnloadingChunk(int chunkX, int chunkZ) {
                ChunkHolder chunkHolder = this.pendingUnloads.get(ChunkPos.asLong(chunkX, chunkZ));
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
        source.replace("before ChunkMap/getPlayers(ChunkPos, boolean)/set", "after ChunkMap/getPlayers(ChunkPos, boolean)/iterator", """
                // Paper start - per player view distance
                // there can be potential desync with player's last mapped section and the view distance map, so use the
                // view distance map here.
                List<ServerPlayer> ret = new java.util.ArrayList<>(4);
        """);
        source.replace("before ChunkMap/getPlayers(ChunkPos, boolean)/while_loop", "after ChunkMap/getPlayers(ChunkPos, boolean)/if", """
                com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<ServerPlayer> players = this.playerChunkManager.broadcastMap.getObjectsInRange(chunkPos);
                if (players == null) {
                    return ret;
        """);
        source.replace("before ChunkMap/getPlayers(ChunkPos, boolean)/return", "tail ChunkMap/getPlayers(ChunkPos, boolean)", """
                Object[] backingSet = players.getBackingSet();
                for (int i = 0, len = backingSet.length; i < len; ++i) {
                    Object temp = backingSet[i];
                    if (!(temp instanceof ServerPlayer)) {
                        continue;
                    }
                    ServerPlayer player = (ServerPlayer)temp;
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
                    new Throwable("[ERROR] Illegal PlayerChunkMap::addEntity for world " + this.level.getWorld().getName()
                        + ": " + entity  + (this.entityMap.containsKey(entity.getId()) ? " ALREADY CONTAINED (This would have crashed your server)" : ""))
                        .printStackTrace();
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
            // Paper start - Anti-Xray - Bypass
            private void playerLoadedChunk(ServerPlayer player, MutableObject<java.util.Map<Object, ClientboundLevelChunkWithLightPacket>> cachedDataPackets, LevelChunk chunk) {
                if (cachedDataPackets.getValue() == null) {
                    cachedDataPackets.setValue(new java.util.HashMap<>());
        """);
        source.replace("ChunkMap/playerLoadedChunk(ServerPlayer, MutableObject<ClientboundLevelChunkWithLightPacket>, LevelChunk)/call trackChunk", """
                Boolean shouldModify = chunk.getLevel().chunkPacketBlockController.shouldModify(player, chunk);
                player.trackChunk(chunk.getPos(), cachedDataPackets.getValue().computeIfAbsent(shouldModify, (s) -> {
                    return new ClientboundLevelChunkWithLightPacket(chunk, this.lightEngine, (BitSet) null, (BitSet) null, true, (Boolean) s);
                }));
                // Paper end
        """);
        source.replace("after ChunkMap/playerLoadedChunk(ServerPlayer, MutableObject<ClientboundLevelChunkWithLightPacket>, LevelChunk)/list1", "after ChunkMap/playerLoadedChunk(ServerPlayer, MutableObject<ClientboundLevelChunkWithLightPacket>, LevelChunk)/call values", """
                // Paper start - optimise entity tracker
                // use the chunk entity list, not the whole trackedEntities map...
                Entity[] entities = chunk.entities.getRawData();
                for (int i = 0, size = chunk.entities.size(); i < size; ++i) {
                    Entity entity = entities[i];
                    if (entity == player) {
                        continue;
                    }
                    ChunkMap.TrackedEntity tracker = this.entityMap.get(entity.getId());
                    if (tracker != null) { // dumb plugins... move on...
                        tracker.updatePlayer(player);
                    }
        """);
        source.replace("before ChunkMap/playerLoadedChunk(ServerPlayer, MutableObject<ClientboundLevelChunkWithLightPacket>, LevelChunk)/block [3/10]", "after ChunkMap/playerLoadedChunk(ServerPlayer, MutableObject<ClientboundLevelChunkWithLightPacket>, LevelChunk)/entity", """
                    // keep the vanilla logic here - this is REQUIRED or else passengers and their vehicles disappear!
                    // (and god knows what the leash thing is)
        """);
        source.replace("before ChunkMap/playerLoadedChunk(ServerPlayer, MutableObject<ClientboundLevelChunkWithLightPacket>, LevelChunk)/call equals", "after ChunkMap/playerLoadedChunk(ServerPlayer, MutableObject<ClientboundLevelChunkWithLightPacket>, LevelChunk)/if [3/6]", """
                    if (entity instanceof Mob && ((Mob)entity).getLeashHolder() != null) {
                        list.add(entity);
                    }
        """);
        source.replace("before ChunkMap/playerLoadedChunk(ServerPlayer, MutableObject<ClientboundLevelChunkWithLightPacket>, LevelChunk)/call getPassengers", "after ChunkMap/playerLoadedChunk(ServerPlayer, MutableObject<ClientboundLevelChunkWithLightPacket>, LevelChunk)/if [4/6]", """
                    if (!entity.getPassengers().isEmpty()) {
                        list1.add(entity);
        """);
        source.insert("after ChunkMap/playerLoadedChunk(ServerPlayer, MutableObject<ClientboundLevelChunkWithLightPacket>, LevelChunk)/block [3/10]", """
                // Paper end - optimise entity tracker
        """);
        source.replace("head ChunkMap/ChunkDistanceManager/<init>(Executor, Executor)", "tail ChunkMap/ChunkDistanceManager/<init>(Executor, Executor)", """
                    super(workerExecutor, mainThreadExecutor, ChunkMap.this);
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
                        //Vec3 vec3d = player.position().subtract(this.entity.position()); // MC-155077, SPIGOT-5113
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
