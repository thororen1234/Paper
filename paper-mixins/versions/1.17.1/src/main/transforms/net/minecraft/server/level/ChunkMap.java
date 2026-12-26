package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkMap implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access ImmutableList", """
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
        source.insert("after access Player", """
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
            public final com.destroystokyo.paper.util.PlayerMobDistanceMap playerMobDistanceMap; // Paper
        """);
        source.replace("ChunkMap/CallbackExecutor/queue", """
                private Runnable queued; // Paper - revert CB changes
        """);
        source.replace("head ChunkMap/CallbackExecutor/execute(Runnable)/block", "tail ChunkMap/CallbackExecutor/execute(Runnable)", """
                    // Paper start - revert CB changes
                    org.spigotmc.AsyncCatcher.catchOp("Callback Executor execute");
                    if (this.queued != null) {
                        MinecraftServer.LOGGER.fatal("Failed to schedule runnable", new IllegalStateException("Already queued"));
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
            // Paper start - optimise PlayerChunkMap#isOutsideRange
            // A note about the naming used here:
            // Previously, mojang used a "spawn range" of 8 for controlling both ticking and
            // mob spawn range. However, spigot makes the spawn range configurable by
            // checking if the chunk is in the tick range (8) and the spawn range
            // obviously this means a spawn range > 8 cannot be implemented

            // these maps are named after spigot's uses
            public final com.destroystokyo.paper.util.misc.PlayerAreaMap playerMobSpawnMap; // this map is absent from updateMaps since it's controlled at the start of the chunkproviderserver tick
            public final com.destroystokyo.paper.util.misc.PlayerAreaMap playerChunkTickRangeMap;
            // Paper end - optimise PlayerChunkMap#isOutsideRange
            // Paper start - optimise checkDespawn
            public static final int GENERAL_AREA_MAP_SQUARE_RADIUS = 40;
            public static final double GENERAL_AREA_MAP_ACCEPTABLE_SEARCH_RANGE = 16.0 * (GENERAL_AREA_MAP_SQUARE_RADIUS - 1);
            public static final double GENERAL_AREA_MAP_ACCEPTABLE_SEARCH_RANGE_SQUARED = GENERAL_AREA_MAP_ACCEPTABLE_SEARCH_RANGE * GENERAL_AREA_MAP_ACCEPTABLE_SEARCH_RANGE;
            public final com.destroystokyo.paper.util.misc.PlayerAreaMap playerGeneralAreaMap;
            // Paper end - optimise checkDespawn

            void addPlayerToDistanceMaps(ServerPlayer player) {
                int chunkX = MCUtil.getChunkCoordinate(player.getX());
                int chunkZ = MCUtil.getChunkCoordinate(player.getZ());
                // Note: players need to be explicitly added to distance maps before they can be updated
                // Paper start - use distance map to optimise entity tracker
                for (int i = 0, len = TRACKING_RANGE_TYPES.length; i < len; ++i) {
                    com.destroystokyo.paper.util.misc.PlayerAreaMap trackMap = this.playerEntityTrackerTrackMaps[i];
                    int trackRange = this.entityTrackerTrackRanges[i];

                    trackMap.add(player, chunkX, chunkZ, Math.min(trackRange, player.getBukkitEntity().getViewDistance())); // Paper - per player view distances
                }
                // Paper end - use distance map to optimise entity tracker
                // Paper start - optimise PlayerChunkMap#isOutsideRange
                this.playerChunkTickRangeMap.update(player, chunkX, chunkZ, DistanceManager.MOB_SPAWN_RANGE);
                // Paper end - optimise PlayerChunkMap#isOutsideRange
                // Paper start - optimise PlayerChunkMap#isOutsideRange
                this.playerChunkTickRangeMap.add(player, chunkX, chunkZ, DistanceManager.MOB_SPAWN_RANGE);
                // Paper end - optimise PlayerChunkMap#isOutsideRange
                this.playerChunkManager.addPlayer(player); // Paper - replace chunk loader
                // Paper start - optimise checkDespawn
                this.playerGeneralAreaMap.add(player, chunkX, chunkZ, GENERAL_AREA_MAP_SQUARE_RADIUS);
                // Paper end - optimise checkDespawn
            }

            void removePlayerFromDistanceMaps(ServerPlayer player) {
                // Paper start - use distance map to optimise tracker
                for (int i = 0, len = TRACKING_RANGE_TYPES.length; i < len; ++i) {
                    this.playerEntityTrackerTrackMaps[i].remove(player);
                }
                // Paper end - use distance map to optimise tracker
                // Paper start - optimise PlayerChunkMap#isOutsideRange
                this.playerMobSpawnMap.remove(player);
                this.playerChunkTickRangeMap.remove(player);
                // Paper end - optimise PlayerChunkMap#isOutsideRange
                this.playerChunkManager.removePlayer(player); // Paper - replace chunk loader
                // Paper start - optimise checkDespawn
                this.playerGeneralAreaMap.remove(player);
                // Paper end - optimise checkDespawn
            }

            void updateMaps(ServerPlayer player) {
                int chunkX = MCUtil.getChunkCoordinate(player.getX());
                int chunkZ = MCUtil.getChunkCoordinate(player.getZ());
                // Note: players need to be explicitly added to distance maps before they can be updated
                // Paper start - use distance map to optimise entity tracker
                for (int i = 0, len = TRACKING_RANGE_TYPES.length; i < len; ++i) {
                    com.destroystokyo.paper.util.misc.PlayerAreaMap trackMap = this.playerEntityTrackerTrackMaps[i];
                    int trackRange = this.entityTrackerTrackRanges[i];

                    trackMap.update(player, chunkX, chunkZ, Math.min(trackRange, player.getBukkitEntity().getViewDistance())); // Paper - per player view distances
                }
                // Paper end - use distance map to optimise entity tracker
                // Paper start - optimise PlayerChunkMap#isOutsideRange
                this.playerChunkTickRangeMap.update(player, chunkX, chunkZ, DistanceManager.MOB_SPAWN_RANGE);
                // Paper end - optimise PlayerChunkMap#isOutsideRange
                this.playerChunkManager.updatePlayer(player); // Paper - replace chunk loader
                // Paper start - optimise checkDespawn
                this.playerGeneralAreaMap.update(player, chunkX, chunkZ, GENERAL_AREA_MAP_SQUARE_RADIUS);
                // Paper end - optimise checkDespawn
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
        source.replace("after ChunkMap/<init>(ServerLevel, LevelStorageSource.LevelStorageAccess, DataFixer, StructureManager, Executor, BlockableEventLoop<Runnable>, LightChunkGetter, ChunkGenerator, ChunkProgressListener, ChunkStatusUpdateListener, Supplier<DimensionDataStorage>, int, boolean)/new Long2ByteOpenHashMap", "after ChunkMap/<init>(ServerLevel, LevelStorageSource.LevelStorageAccess, DataFixer, StructureManager, Executor, BlockableEventLoop<Runnable>, LightChunkGetter, ChunkGenerator, ChunkProgressListener, ChunkStatusUpdateListener, Supplier<DimensionDataStorage>, int, boolean)/call newConcurrentLinkedQueue", """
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
        source.replace("after ChunkMap/<init>(ServerLevel, LevelStorageSource.LevelStorageAccess, DataFixer, StructureManager, Executor, BlockableEventLoop<Runnable>, LightChunkGetter, ChunkGenerator, ChunkProgressListener, ChunkStatusUpdateListener, Supplier<DimensionDataStorage>, int, boolean)/call hasSkyLight", "after ChunkMap/<init>(ServerLevel, LevelStorageSource.LevelStorageAccess, DataFixer, StructureManager, Executor, BlockableEventLoop<Runnable>, LightChunkGetter, ChunkGenerator, ChunkProgressListener, ChunkStatusUpdateListener, Supplier<DimensionDataStorage>, int, boolean)/new ChunkMap.ChunkDistanceManager", """
                this.distanceManager = new ChunkMap.ChunkDistanceManager(executor, mainThreadExecutor); this.distanceManager.chunkMap = this; // Paper
        """);
        source.insert("tail ChunkMap/<init>(ServerLevel, LevelStorageSource.LevelStorageAccess, DataFixer, StructureManager, Executor, BlockableEventLoop<Runnable>, LightChunkGetter, ChunkGenerator, ChunkProgressListener, ChunkStatusUpdateListener, Supplier<DimensionDataStorage>, int, boolean)", """
                // Paper start
                this.dataRegionManager = new io.papermc.paper.chunk.SingleThreadChunkRegionManager(this.level, 2, (1.0 / 3.0), 1, 6, "Data", DataRegionData::new, DataRegionSectionData::new);
                this.regionManagers.add(this.dataRegionManager);
                // Paper end
                // Paper start - no-tick view distance
                this.setNoTickViewDistance(this.level.paperConfig.noTickViewDistance); // Paper - replace chunk loading system
                // Paper end - no-tick view distance
                this.playerMobDistanceMap = this.level.paperConfig.perPlayerMobSpawns ? new com.destroystokyo.paper.util.PlayerMobDistanceMap() : null; // Paper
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
                // Paper start - optimise PlayerChunkMap#isOutsideRange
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
                // Paper end - optimise PlayerChunkMap#isOutsideRange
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
        source.insert("after ChunkMap/<init>(ServerLevel, LevelStorageSource.LevelStorageAccess, DataFixer, StructureManager, Executor, BlockableEventLoop<Runnable>, LightChunkGetter, ChunkGenerator, ChunkProgressListener, ChunkStatusUpdateListener, Supplier<DimensionDataStorage>, int, boolean)", """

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

            public void checkHighPriorityChunks(ServerPlayer player) {
                if (true) return; // Paper - replace player chunk loader
                int currentTick = MinecraftServer.currentTick;
                if (currentTick - player.lastHighPriorityChecked < 20 || !player.isRealPlayer) { // weed out fake players
                    return;
                }
                player.lastHighPriorityChecked = currentTick;
                it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap priorities = new it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap();

                int viewDistance = 10;//int viewDistance = getEffectiveNoTickViewDistance(); // Paper - replace player chunk loader
                net.minecraft.core.BlockPos.MutableBlockPos pos = new net.minecraft.core.BlockPos.MutableBlockPos();

                // Prioritize circular near
                double playerChunkX = Mth.floor(player.getX()) >> 4;
                double playerChunkZ = Mth.floor(player.getZ()) >> 4;
                pos.set(player.getX(), 0, player.getZ());
                double twoThirdModifier = 2D / 3D;
                MCUtil.getSpiralOutChunks(pos, Math.min(6, viewDistance)).forEach(coord -> {
                    if (shouldSkipPrioritization(coord)) return;

                    double dist = MCUtil.distance(playerChunkX, 0, playerChunkZ, coord.x, 0, coord.z);
                    // Prioritize immediate
                    if (dist <= 4) {
                        updateChunkPriorityMap(priorities, coord.toLong(), (int) (27 - dist));
                        return;
                    }

                    // Prioritize nearby chunks
                    updateChunkPriorityMap(priorities, coord.toLong(), (int) (20 - dist * twoThirdModifier));
                });

                // Prioritize Frustum near 3
                ChunkPos front3 = player.getChunkInFront(3);
                pos.set(front3.x << 4, 0, front3.z << 4);
                MCUtil.getSpiralOutChunks(pos, Math.min(5, viewDistance)).forEach(coord -> {
                    if (shouldSkipPrioritization(coord)) return;

                    double dist = MCUtil.distance(playerChunkX, 0, playerChunkZ, coord.x, 0, coord.z);
                    updateChunkPriorityMap(priorities, coord.toLong(), (int) (25 - dist * twoThirdModifier));
                });

                // Prioritize Frustum near 5
                if (viewDistance > 4) {
                    ChunkPos front5 = player.getChunkInFront(5);
                    pos.set(front5.x << 4, 0, front5.z << 4);
                    MCUtil.getSpiralOutChunks(pos, 4).forEach(coord -> {
                        if (shouldSkipPrioritization(coord)) return;

                        double dist = MCUtil.distance(playerChunkX, 0, playerChunkZ, coord.x, 0, coord.z);
                        updateChunkPriorityMap(priorities, coord.toLong(), (int) (25 - dist * twoThirdModifier));
                    });
                }

                // Prioritize Frustum far 7
                if (viewDistance > 6) {
                    ChunkPos front7 = player.getChunkInFront(7);
                    pos.set(front7.x << 4, 0, front7.z << 4);
                    MCUtil.getSpiralOutChunks(pos, 3).forEach(coord -> {
                        if (shouldSkipPrioritization(coord)) {
                            return;
                        }
                        double dist = MCUtil.distance(playerChunkX, 0, playerChunkZ, coord.x, 0, coord.z);
                        updateChunkPriorityMap(priorities, coord.toLong(), (int) (25 - dist * twoThirdModifier));
                    });
                }

                if (priorities.isEmpty()) return;
                distanceManager.delayDistanceManagerTick = true;
                priorities.long2IntEntrySet().fastForEach(entry -> distanceManager.markHighPriority(new ChunkPos(entry.getLongKey()), entry.getIntValue()));
                distanceManager.delayDistanceManagerTick = false;
                level.getChunkSource().runDistanceManagerUpdates();

            }

            private boolean shouldSkipPrioritization(ChunkPos coord) {
                if (true) return true; // Paper - replace player chunk loader - unused outside paper player loader logic
                ChunkHolder chunk = getUpdatingChunkIfPresent(coord.toLong());
                return chunk != null && (chunk.isFullChunkReady());
            }
            // Paper end

            // Paper start
            public void updatePlayerMobTypeMap(Entity entity) {
                if (!this.level.paperConfig.perPlayerMobSpawns) {
                    return;
                }
                int chunkX = (int)Math.floor(entity.getX()) >> 4;
                int chunkZ = (int)Math.floor(entity.getZ()) >> 4;
                int index = entity.getType().getCategory().ordinal();

                for (ServerPlayer player : this.playerMobDistanceMap.getPlayersInRange(chunkX, chunkZ)) {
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
        source.replace("after ChunkMap/prepareEntityTickingChunk(ChunkPos)/call mapLeft", "tail ChunkMap/prepareEntityTickingChunk(ChunkPos)", """
                }, this.mainInvokingExecutor); // Paper
        """);
        source.insert("after ChunkMap/updateChunkScheduling(long, int, ChunkHolder, int)/k", """
                if (this.unloadingPlayerChunk) { net.minecraft.server.MinecraftServer.LOGGER.fatal("Cannot tick distance manager while unloading playerchunks", new Throwable()); throw new IllegalStateException("Cannot tick distance manager while unloading playerchunks"); } // Paper
        """);
        source.insert("tail ChunkMap/updateChunkScheduling(long, int, ChunkHolder, int)/block [4/10]", """
                        // Paper - move to correct place
        """);
        source.insert("tail ChunkMap/updateChunkScheduling(long, int, ChunkHolder, int)/block [9/10]", """
                            holder.updateRanges(); // Paper - optimise isOutsideOfRange // Paper - move to correct place
        """);
        source.insert("after ChunkMap/updateChunkScheduling(long, int, ChunkHolder, int)/new ChunkPos", """
                            // Paper start
                            for (int index = 0, len = this.regionManagers.size(); index < len; ++index) {
                                this.regionManagers.get(index).addChunk(holder.pos.x, holder.pos.z);
                            }
                            // Paper end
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
                    this.level.asyncChunkTaskManager.flush(); // Paper - flush to preserve behavior compat with pre-async behaviour
        //            this.i(); // Paper - nuke IOWorker
        """);
        source.replace("head ChunkMap/saveAllChunks(boolean)/block [9/11]", "before ChunkMap/saveAllChunks(boolean)/call getNow", """
                    this.updatingChunks.getVisibleValuesCopy().stream().filter(ChunkHolder::wasAccessibleSinceLastSave).forEach((playerchunk) -> { // Paper
        """);
        source.replace("ChunkMap/double_literal", """
            private static final double UNLOAD_QUEUE_RESIZE_FACTOR = 0.90; // Spigot // Paper - unload more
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
                    }// Paper
        """);
        source.replace("ChunkMap/processUnloads(BooleanSupplier)/multiply", """
                int targetSize = Math.min(this.toDrop.size() - 100,  (int) (this.toDrop.size() * ChunkMap.UNLOAD_QUEUE_RESIZE_FACTOR)); // Paper - Make more aggressive
        """);
        source.replace("ChunkMap/processUnloads(BooleanSupplier)/playerchunk", """
                    ChunkHolder playerchunk = this.updatingChunks.queueRemove(j); // Paper - Don't copy
        """);
        source.insert("after ChunkMap/processUnloads(BooleanSupplier)/boolean_literal", """
                        this.scheduleUnload(j, playerchunk); // Paper - Move up - don't leak chunks
        """);
        source.replace("ChunkMap/processUnloads(BooleanSupplier)/call scheduleUnload", """
                        //this.a(j, playerchunk); // Paper - move up because spigot did a dumb
        """);
        source.replace("ChunkMap/processUnloads(BooleanSupplier)/call poll", """
                int queueTarget = Math.min(this.unloadQueue.size() - 100, (int) (this.unloadQueue.size() * UNLOAD_QUEUE_RESIZE_FACTOR)); // Paper - Target this queue as well
                while ((shouldKeepTicking.getAsBoolean() || this.unloadQueue.size() > queueTarget) && (runnable = (Runnable)this.unloadQueue.poll()) != null) { // Paper - Target this queue as well
        """);
        source.insert("after ChunkMap/processUnloads(BooleanSupplier)", """

            // Paper start - async chunk save for unload
            // Note: This is very unsafe to call if the chunk is still in use.
            // This is also modeled after PlayerChunkMap#save(IChunkAccess, boolean), with the intentional difference being
            // serializing the chunk is left to a worker thread.
            private void asyncSave(ChunkAccess chunk) {
                ChunkPos chunkPos = chunk.getPos();
                CompoundTag poiData;
                try (Timing ignored = this.level.timings.chunkUnloadPOISerialization.startTiming()) {
                    poiData = this.getVillagePlace().getData(chunk.getPos());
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
        """);
        source.replace("ChunkMap/scheduleUnload(long, ChunkHolder)/call save", """
                            // Paper start - async chunk saving
                            try {
                                this.asyncSave(ichunkaccess);
                            } catch (ThreadDeath ex) {
                                throw ex; // bye
                            } catch (Throwable ex) {
                                LOGGER.fatal("Failed to prepare async save, attempting synchronous save", ex);
                                this.save(ichunkaccess);
                            }
                            // Paper end - async chunk saving
        """);
        source.insert("after ChunkMap/scheduleUnload(long, ChunkHolder)/if [4/5]", """
                            this.autoSaveQueue.remove(holder); // Paper
        """);
        source.replace("after ChunkMap/scheduleUnload(long, ChunkHolder)/call onStatusChange", "after ChunkMap/scheduleUnload(long, ChunkHolder)/if [2/5]", """
                        } else if (removed) { // Paper start
                            for (int index = 0, len = this.regionManagers.size(); index < len; ++index) {
                                this.regionManagers.get(index).removeChunk(holder.pos.x, holder.pos.z);
                            }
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
        """);
        source.replace("before ChunkMap/scheduleChunkLoad(ChunkPos)/not_equal_to", "after ChunkMap/scheduleChunkLoad(ChunkPos)/flag", """
                        this.getVillagePlace().loadInData(pos, chunkHolder.poiData);
                        chunkHolder.tasks.forEach(Runnable::run);
                        // Paper end
        """);
        source.replace("before ChunkMap/scheduleChunkLoad(ChunkPos)/use flag", "after ChunkMap/scheduleChunkLoad(ChunkPos)/call read", """
                        if (chunkHolder.protoChunk != null) {try (Timing ignored2 = this.level.timings.chunkLoadLevelTimer.startTimingIfSync()) { // Paper start - timings // Paper - chunk is created async

                            if (true) {
                                ProtoChunk protochunk = chunkHolder.protoChunk;
        """);
        source.replace("tail ChunkMap/scheduleChunkLoad(ChunkPos)/block [4/8]", "before ChunkMap/scheduleChunkLoad(ChunkPos)/reportedexception", """
                        }} // Paper
        """);
        source.replace("before ChunkMap/scheduleChunkLoad(ChunkPos)/new ProtoChunk", "tail ChunkMap/scheduleChunkLoad(ChunkPos)", """
                    return Either.left(new ProtoChunk(pos, UpgradeData.EMPTY, this.level, this.level)); // Paper - add level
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
                        checkDupeUUID(worldserver, entity); // Paper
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
                    if (Level.DEBUG_ENTITIES) LOGGER.warn("[DUPE-UUID] Duplicate UUID found used by " + other + ", deleted entity " + entity + " because it was near the duplicate and likely an actual duplicate. See https://github.com/PaperMC/Paper/issues/1223 for discussion on what this is about.");
                    entity.discard();
                    return;
                }
                if (other != null && !other.isRemoved()) {
                    switch (mode) {
                        case SAFE_REGEN: {
                            entity.setUUID(UUID.randomUUID());
                            if (Level.DEBUG_ENTITIES) LOGGER.warn("[DUPE-UUID] Duplicate UUID found used by " + other + ", regenerated UUID for " + entity + ". See https://github.com/PaperMC/Paper/issues/1223 for discussion on what this is about.");
                            break;
                        }
                        case DELETE: {
                            if (Level.DEBUG_ENTITIES) LOGGER.warn("[DUPE-UUID] Duplicate UUID found used by " + other + ", deleted entity " + entity + ". See https://github.com/PaperMC/Paper/issues/1223 for discussion on what this is about.");
                            entity.discard();
                            break;
                        }
                        default:
                            if (Level.DEBUG_ENTITIES) LOGGER.warn("[DUPE-UUID] Duplicate UUID found used by " + other + ", doing nothing to " + entity + ". See https://github.com/PaperMC/Paper/issues/1223 for discussion on what this is about.");
                            break;
                    }
                }
            }
            // Paper end
        """);
        source.replace("head ChunkMap/prepareTickingChunk(ChunkHolder)/block [5/9]", "tail ChunkMap/prepareTickingChunk(ChunkHolder)/block [5/9]", """
                    this.mainThreadMailbox.tell(ChunkTaskPriorityQueueSorter.message(holder, () -> ChunkMap.this.chunkLoadConversionCallbackExecutor.execute(runnable))); // Paper - delay running Chunk post processing until outside of the sorter to prevent a deadlock scenario when post processing causes another chunk request.
        """);
        source.replace("before ChunkMap/prepareTickingChunk(ChunkHolder)/apacket", "after ChunkMap/prepareTickingChunk(ChunkHolder)/call forEach", """
                        // Paper - no-tick view distance - moved to Chunk neighbour update
        """);
        source.replace("head ChunkMap/prepareTickingChunk(ChunkHolder)/block [9/9]", "tail ChunkMap/prepareTickingChunk(ChunkHolder)/block [9/9]", """
                    this.mainThreadMailbox.tell(ChunkTaskPriorityQueueSorter.message(holder, runnable)); // Paper - diff on change, this is the scheduling method copied in Chunk used to schedule chunk broadcasts (on change it needs to be copied again)
        """);
        source.replace("before ChunkMap/prepareAccessibleChunk(ChunkHolder)/runnable", "tail ChunkMap/prepareAccessibleChunk(ChunkHolder)", """
                }, this.mainThreadExecutor); // Paper - queue to execute immediately so this doesn't delay chunk unloading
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
        source.insert("after ChunkMap/save(ChunkAccess)/call error", """
                        com.destroystokyo.paper.exception.ServerInternalException.reportInternalException(exception); // Paper
        """);
        source.insert("tail ChunkMap/save(ChunkAccess)", """
                } // Paper
        """);
        source.replace("head ChunkMap/setViewDistance(int)", "after ChunkMap/setViewDistance(int)/j", """
                int j = Mth.clamp(watchDistance + 1, 3, 33); // Paper - diff on change, these make the lower view distance limit 2 and the upper 32
        """);
        source.replace("after ChunkMap/setViewDistance(int)/assignment", "after ChunkMap/setViewDistance(int)/while_loop", """
                    this.playerChunkManager.setTickDistance(Mth.clamp(watchDistance, 2, 32)); // Paper - replace player loader system
        """);
        source.replace("before ChunkMap/updateChunkTracking(ServerPlayer, ChunkPos, Packet<?>[], boolean, boolean)", "head ChunkMap/updateChunkTracking(ServerPlayer, ChunkPos, Packet<?>[], boolean, boolean)", """
            // Paper start - no-tick view distance
            public final void setNoTickViewDistance(int viewDistance) {
                viewDistance = viewDistance == -1 ? -1 : Mth.clamp(viewDistance, 2, 32);
                this.playerChunkManager.setLoadDistance(viewDistance == -1 ? -1 : viewDistance + 1); // Paper - replace player loader system - add 1 here, we need an extra one to send to clients for chunks in this viewDistance to render

            }

            public void updateChunkTracking(ServerPlayer player, ChunkPos pos, Packet<?>[] packets, boolean withinMaxWatchDistance, boolean withinViewDistance) { // Paper - public
        """);
        source.replace("ChunkMap/updateChunkTracking(ServerPlayer, ChunkPos, Packet<?>[], boolean, boolean)/chunk", """
                            LevelChunk chunk = playerchunk.getSendingChunk(); // Paper - no-tick view distance
        """);
        source.replace("head ChunkMap/size()", "tail ChunkMap/size()", """
                return this.updatingChunks.getVisibleMap().size(); // Paper - Don't copy
        """);
        source.replace("head ChunkMap/getChunks()", "tail ChunkMap/getChunks()", """
                return Iterables.unmodifiableIterable(this.updatingChunks.getVisibleValuesCopy()); // Paper
        """);
        source.replace("after ChunkMap/dumpChunks(Writer)/csvwriter", "after ChunkMap/dumpChunks(Writer)/call iterator", """
                ObjectBidirectionalIterator objectbidirectionaliterator = this.updatingChunks.getVisibleMap().clone().long2ObjectEntrySet().fastIterator(); // Paper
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
                nbttagcompound = this.getChunkData(this.level.getTypeKey(), this.overworldDataStorage, nbttagcompound, pos, level); // CraftBukkit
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
                RegionFile regionFile = regionFileCache.getFile(chunkPos, true);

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
                RegionFile regionFile = regionFileCache.getFile(chunkPos, false);

                regionFile.setStatus(chunkPos.x, chunkPos.z, ChunkSerializer.getStatus(compound));
            }

            public ChunkAccess getUnloadingChunk(int chunkX, int chunkZ) {
                ChunkHolder chunkHolder = this.pendingUnloads.get(ChunkPos.asLong(chunkX, chunkZ));
                return chunkHolder == null ? null : chunkHolder.getAvailableChunkNow();
            }
            // Paper end
        """);
        source.replace("before ChunkMap/isOutsideOfRange(ChunkPos, boolean)", "after ChunkMap/isOutsideOfRange(ChunkPos, boolean)/assignment [2/2]", """
            // Paper start - optimise isOutsideOfRange
            final boolean isOutsideOfRange(ChunkPos chunkcoordintpair, boolean reducedRange) {
                return this.isOutsideOfRange(this.getUpdatingChunkIfPresent(chunkcoordintpair.toLong()), chunkcoordintpair, reducedRange);
            }
            final boolean isOutsideOfRange(ChunkHolder playerchunk, ChunkPos chunkcoordintpair, boolean reducedRange) {
                // this function is so hot that removing the map lookup call can have an order of magnitude impact on its performance
                // tested and confirmed via System.nanoTime()
                com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<ServerPlayer> playersInRange = reducedRange ? playerchunk.playersInMobSpawnRange : playerchunk.playersInChunkTickRange;
                if (playersInRange == null) {
                    return true;
                }
                Object[] backingSet = playersInRange.getBackingSet();
        """);
        source.replace("before ChunkMap/isOutsideOfRange(ChunkPos, boolean)/call pow", "tail ChunkMap/isOutsideOfRange(ChunkPos, boolean)", """
                if (reducedRange) {
                    for (int i = 0, len = backingSet.length; i < len; ++i) {
                        Object raw = backingSet[i];
                        if (!(raw instanceof ServerPlayer)) {
                            continue;
                        }
                        ServerPlayer player = (ServerPlayer) raw;
                        // don't check spectator and whatnot, already handled by mob spawn map update
                        if (player.lastEntitySpawnRadiusSquared > euclideanDistanceSquared(chunkcoordintpair, player)) {
                            return false; // in range
                        }
                    }
                } else {
                    final double range = (DistanceManager.MOB_SPAWN_RANGE * 16) * (DistanceManager.MOB_SPAWN_RANGE * 16);
                    // before spigot, mob spawn range was actually mob spawn range + tick range, but it was split
                    for (int i = 0, len = backingSet.length; i < len; ++i) {
                        Object raw = backingSet[i];
                        if (!(raw instanceof ServerPlayer)) {
                            continue;
                        }
                        ServerPlayer player = (ServerPlayer) raw;
                        // don't check spectator and whatnot, already handled by mob spawn map update
                        if (range > euclideanDistanceSquared(chunkcoordintpair, player)) {
                            return false; // in range
                        }
                    }
                }
                // no players in range
                return true;
        """);
        source.insert("after ChunkMap/isOutsideOfRange(ChunkPos, boolean)", """
            // Paper end - optimise isOutsideOfRange
        """);
        source.insert("after ChunkMap/updatePlayerStatus(ServerPlayer, boolean)/if [2/3]", """
                    this.addPlayerToDistanceMaps(player); // Paper - distance maps
        """);
        source.insert("after ChunkMap/updatePlayerStatus(ServerPlayer, boolean)/if [3/3]", """
                    this.removePlayerFromDistanceMaps(player); // Paper - distance maps
        """);
        source.replace("before ChunkMap/updatePlayerStatus(ServerPlayer, boolean)/k", "after ChunkMap/updatePlayerStatus(ServerPlayer, boolean)/block [6/7]", """
                // Paper - broadcast view distance map handles this (see remove/add calls above)
        """);
        source.replace("ChunkMap/updatePlayerPos(ServerPlayer)/call x", """
                // player.connection.send(new ClientboundSetChunkCacheCenterPacket(sectionposition.x(), sectionposition.z())); // Paper - distance map handles this now
        """);
        source.replace("head ChunkMap/move(ServerPlayer)", "after ChunkMap/move(ServerPlayer)/while_loop", """
                // Paper - delay this logic for the entity tracker tick, no need to duplicate it
        """);
        source.insert("before ChunkMap/move(ServerPlayer)/call abs", """
                /* // Paper start - replaced by distance map
        """);
        source.insert("after ChunkMap/move(ServerPlayer)/if [8/8]", """
                */ // Paper end - replaced by distance map

                this.updateMaps(player); // Paper - distance maps
                this.playerChunkManager.updatePlayer(player); // Paper - respond to movement immediately
        """);
        source.replace("after ChunkMap/getPlayers(ChunkPos, boolean)/chunkPos", "after ChunkMap/getPlayers(ChunkPos, boolean)/i", """
                // Paper start - per player view distance
                // there can be potential desync with player's last mapped section and the view distance map, so use the
                // view distance map here.
                com.destroystokyo.paper.util.misc.PooledLinkedHashSets.PooledObjectLinkedOpenHashSet<ServerPlayer> inRange = this.playerChunkManager.broadcastMap.getObjectsInRange(chunkPos); // Paper - replace player chunk loader system
        """);
        source.replace("before ChunkMap/getPlayers(ChunkPos, boolean)/equal_to", "tail ChunkMap/getPlayers(ChunkPos, boolean)", """
                if (inRange == null) {
                    return Stream.empty();
                }
                // all current cases are inlined so we wont hit this code, it's just in case plugins or future updates use it
                List<ServerPlayer> players = new java.util.ArrayList<>();
                Object[] backingSet = inRange.getBackingSet();

                if (onlyOnWatchDistanceEdge) { // flag -> border only
                    for (int i = 0, len = backingSet.length; i < len; ++i) {
                        Object temp = backingSet[i];
                        if (!(temp instanceof ServerPlayer)) {
                            continue;
                        }
                        ServerPlayer player = (ServerPlayer)temp;
                        if (!this.playerChunkManager.isChunkSent(player, chunkPos.x, chunkPos.z)) continue; // Paper - replace player chunk management
                        int viewDistance = this.playerChunkManager.broadcastMap.getLastViewDistance(player); // Paper - replace player chunk loader system
                        long lastPosition = this.playerChunkManager.broadcastMap.getLastCoordinate(player); // Paper - replace player chunk loader system

                        int distX = Math.abs(MCUtil.getCoordinateX(lastPosition) - chunkPos.x);
                        int distZ = Math.abs(MCUtil.getCoordinateZ(lastPosition) - chunkPos.z);
                        if (Math.max(distX, distZ) == viewDistance) {
                            players.add(player);
                        }
                    }
                } else {
                    for (int i = 0, len = backingSet.length; i < len; ++i) {
                        Object temp = backingSet[i];
                        if (!(temp instanceof ServerPlayer)) {
                            continue;
                        }
                        ServerPlayer player = (ServerPlayer)temp;
                        if (!this.playerChunkManager.isChunkSent(player, chunkPos.x, chunkPos.z)) continue; // Paper - replace player chunk management
                        players.add(player);
                    }
                }
                return players.stream();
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
        source.insert("after ChunkMap/tick()/for_loop", """
                level.timings.tracker1.stopTiming(); // Paper
        """);
        source.insert("before ChunkMap/tick()/while_loop", """
                    level.timings.tracker2.startTiming(); // Paper
        """);
        source.insert("after ChunkMap/tick()/while_loop", """
                    level.timings.tracker2.stopTiming(); // Paper
        """);
        source.insert("before ChunkMap/playerLoadedChunk(ServerPlayer, Packet<?>[], LevelChunk)", """
            // Paper start
            private static int getLightMask(final LevelChunk chunk) {
                final net.minecraft.world.level.chunk.LevelChunkSection[] chunkSections = chunk.getSections();
                int mask = 0;

                for (int i = 0; i < chunkSections.length; ++i) {
                    /*


        Lightmasks have 18 bits, from the -1 (void) section until the 17th (air) section.
        Sections go from 0..16. Now whenever a section is not empty, it can potentially change lighting for the section itself, the section below and the section above, hence the bitmask 111b, which is 7d.

                     */
                    mask |= (net.minecraft.world.level.chunk.LevelChunkSection.isEmpty(chunkSections[i]) ? 0 : 7) << i;
                }

                return mask;
            }

            private static int getCeilingLightMask(final LevelChunk chunk) {
                int mask = getLightMask(chunk);

                /*
                 It is similar to get highest bit, it would turn an 001010 into an 001111 so basically the highest bit and all below.
                 We then invert this, so we'd have 110000 and compare that to the "main" chunk.
                 This is because the bug only appears when the current chunks lightmaps are higher than those of the neighbors, thus we can omit sending neighbors which are lower than the current chunks lights.

                 so TLDR is that getCeilingLightMask returns a light mask with all bits set below the highest affected section. We could also count the number of leading zeros and invert them, somehow.
                 @TODO: Implement Leafs suggestion
                 either use Integer#numberOfLeadingZeros or document what this bithack is supposed to be doing then
                 */
                mask |= mask >> 1;
                mask |= mask >> 2;
                mask |= mask >> 4;
                mask |= mask >> 8;
                mask |= mask >> 16;

                return mask;
            }
            // Paper end

        """);
        source.replace("after ChunkMap/playerLoadedChunk(ServerPlayer, Packet<?>[], LevelChunk)/equal_to", "before ChunkMap/playerLoadedChunk(ServerPlayer, Packet<?>[], LevelChunk)/boolean_literal", """
                    packets[0] = new ClientboundLevelChunkPacket(chunk, chunk.level.chunkPacketBlockController.shouldModify(player, chunk)); // Paper - Ani-Xray - Bypass
        """);
        source.replace("after ChunkMap/playerLoadedChunk(ServerPlayer, Packet<?>[], LevelChunk)/list1", "after ChunkMap/playerLoadedChunk(ServerPlayer, Packet<?>[], LevelChunk)/call values", """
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
        source.replace("before ChunkMap/playerLoadedChunk(ServerPlayer, Packet<?>[], LevelChunk)/block [3/10]", "after ChunkMap/playerLoadedChunk(ServerPlayer, Packet<?>[], LevelChunk)/entity", """
                    // keep the vanilla logic here - this is REQUIRED or else passengers and their vehicles disappear!
                    // (and god knows what the leash thing is)
        """);
        source.replace("before ChunkMap/playerLoadedChunk(ServerPlayer, Packet<?>[], LevelChunk)/call equals", "after ChunkMap/playerLoadedChunk(ServerPlayer, Packet<?>[], LevelChunk)/if [3/6]", """
                    if (entity instanceof Mob && ((Mob)entity).getLeashHolder() != null) {
                        list.add(entity);
                    }
        """);
        source.replace("before ChunkMap/playerLoadedChunk(ServerPlayer, Packet<?>[], LevelChunk)/call getPassengers", "after ChunkMap/playerLoadedChunk(ServerPlayer, Packet<?>[], LevelChunk)/if [4/6]", """
                    if (!entity.getPassengers().isEmpty()) {
                        list1.add(entity);
        """);
        source.insert("after ChunkMap/playerLoadedChunk(ServerPlayer, Packet<?>[], LevelChunk)/block [3/10]", """
                // Paper end - optimise entity tracker
        """);
        source.insert("before ChunkMap/getPoiManager()", """
            @Deprecated public PoiManager getVillagePlace() { return this.getPoiManager(); } // Paper - OBFHELPER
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
        source.replace("before ChunkMap/TrackedEntity/updatePlayer(ServerPlayer)/vec3d", "after ChunkMap/TrackedEntity/updatePlayer(ServerPlayer)/flag", """
                        // Paper start - remove allocation of Vec3D here
                        //Vec3D vec3d = entityplayer.getPositionVector().d(this.tracker.getPositionVector()); // MC-155077, SPIGOT-5113
                        double vec3d_dx = player.getX() - this.entity.getX();
                        double vec3d_dy = player.getY() - this.entity.getY();
                        double vec3d_dz = player.getZ() - this.entity.getZ();
                        // Paper end - remove allocation of Vec3D here
                        int i = Math.min(this.getEffectiveRange(), player.getBukkitEntity().getViewDistance() * 16); // Paper - per player view distance
                        boolean flag = vec3d_dx >= (double) (-i) && vec3d_dx <= (double) i && vec3d_dz >= (double) (-i) && vec3d_dz <= (double) i && this.entity.broadcastToPlayer(player); // Paper - remove allocation of Vec3D here
        """);
        source.insert("after ChunkMap/TrackedEntity/getEffectiveRange()/j", """
                        j = org.spigotmc.TrackingRange.getEntityTrackingRange(entity, j); // Paper
        """);
    }
}
