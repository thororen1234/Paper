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
        source.replace("after ChunkMap/call byStatus", "before ChunkMap/level", """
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
        source.replace("after ChunkMap/distanceManager", "before ChunkMap/storageName", """
            public final AtomicInteger tickingGenerated; // Paper - public
        """);
        source.replace("ChunkMap/worldGenContext", """
            private WorldGenContext worldGenContext; public final WorldGenContext getWorldGenContext() { return this.worldGenContext; } // Paper - rewrite chunk system
        """);
        source.replace("after ChunkMap/worldGenContext", "head ChunkMap/CallbackExecutor", """

            // Paper start - distance maps
            private final com.destroystokyo.paper.util.misc.PooledLinkedHashSets<ServerPlayer> pooledLinkedPlayerHashSets = new com.destroystokyo.paper.util.misc.PooledLinkedHashSets<>();
            // Paper start - use distance map to optimise tracker
            public static boolean isLegacyTrackingEntity(Entity entity) {
                return entity.isLegacyTrackingEntity;
            }
        """);
        source.replace("ChunkMap/CallbackExecutor/queue", """
            // inlined EnumMap, TrackingRange.TrackingRangeType
            static final org.spigotmc.TrackingRange.TrackingRangeType[] TRACKING_RANGE_TYPES = org.spigotmc.TrackingRange.TrackingRangeType.values();
            public final com.destroystokyo.paper.util.misc.PlayerAreaMap[] playerEntityTrackerTrackMaps;
            final int[] entityTrackerTrackRanges;
            public final int getEntityTrackerRange(final int ordinal) {
                return this.entityTrackerTrackRanges[ordinal];
            }

            private int convertSpigotRangeToVanilla(final int vanilla) {
                return net.minecraft.server.MinecraftServer.getServer().getScaledTrackingDistance(vanilla);
            }
            // Paper end - use distance map to optimise tracker

            void addPlayerToDistanceMaps(ServerPlayer player) {
                int chunkX = io.papermc.paper.util.MCUtil.getChunkCoordinate(player.getX());
                int chunkZ = io.papermc.paper.util.MCUtil.getChunkCoordinate(player.getZ());
                // Note: players need to be explicitly added to distance maps before they can be updated
                this.nearbyPlayers.addPlayer(player);
                this.level.playerChunkLoader.addPlayer(player); // Paper - replace chunk loader
                // Paper start - use distance map to optimise entity tracker
                for (int i = 0, len = TRACKING_RANGE_TYPES.length; i < len; ++i) {
                    com.destroystokyo.paper.util.misc.PlayerAreaMap trackMap = this.playerEntityTrackerTrackMaps[i];
                    int trackRange = this.entityTrackerTrackRanges[i];

                    trackMap.add(player, chunkX, chunkZ, Math.min(trackRange, io.papermc.paper.chunk.system.ChunkSystem.getSendViewDistance(player)));
                }
                // Paper end - use distance map to optimise entity tracker
            }

            void removePlayerFromDistanceMaps(ServerPlayer player) {
                int chunkX = io.papermc.paper.util.MCUtil.getChunkCoordinate(player.getX());
                int chunkZ = io.papermc.paper.util.MCUtil.getChunkCoordinate(player.getZ());
                // Note: players need to be explicitly added to distance maps before they can be updated
                this.nearbyPlayers.removePlayer(player);
                this.level.playerChunkLoader.removePlayer(player); // Paper - replace chunk loader
                // Paper start - use distance map to optimise tracker
                for (int i = 0, len = TRACKING_RANGE_TYPES.length; i < len; ++i) {
                    this.playerEntityTrackerTrackMaps[i].remove(player);
                }
                // Paper end - use distance map to optimise tracker
                this.playerMobSpawnMap.remove(player); // Paper - optimise chunk tick iteration
            }

            void updateMaps(ServerPlayer player) {
                int chunkX = io.papermc.paper.util.MCUtil.getChunkCoordinate(player.getX());
                int chunkZ = io.papermc.paper.util.MCUtil.getChunkCoordinate(player.getZ());
                // Note: players need to be explicitly added to distance maps before they can be updated
                this.nearbyPlayers.tickPlayer(player);
                this.level.playerChunkLoader.updatePlayer(player); // Paper - replace chunk loader
                // Paper start - use distance map to optimise entity tracker
                for (int i = 0, len = TRACKING_RANGE_TYPES.length; i < len; ++i) {
                    com.destroystokyo.paper.util.misc.PlayerAreaMap trackMap = this.playerEntityTrackerTrackMaps[i];
                    int trackRange = this.entityTrackerTrackRanges[i];

                    trackMap.update(player, chunkX, chunkZ, Math.min(trackRange, io.papermc.paper.chunk.system.ChunkSystem.getSendViewDistance(player)));
                }
                // Paper end - use distance map to optimise entity tracker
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
            public final io.papermc.paper.util.player.NearbyPlayers nearbyPlayers;
            // Paper end
            // Paper start - optimise chunk tick iteration
            public final it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet<ChunkHolder> needsChangeBroadcasting = new it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet<>();
            public final com.destroystokyo.paper.util.misc.PlayerAreaMap playerMobSpawnMap = new com.destroystokyo.paper.util.misc.PlayerAreaMap(this.pooledLinkedPlayerHashSets);
            // Paper end - optimise chunk tick iteration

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
                this.nearbyPlayers = new io.papermc.paper.util.player.NearbyPlayers(this.level);
                // Paper end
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
                        case DISPLAY:
                            configuredSpigotValue = spigotWorldConfig.displayTrackingRange;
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
        """);
        source.insert("after ChunkMap/<init>(ServerLevel, LevelStorageSource.LevelStorageAccess, DataFixer, StructureTemplateManager, Executor, BlockableEventLoop<Runnable>, LightChunkGetter, ChunkGenerator, ChunkProgressListener, ChunkStatusUpdateListener, Supplier<DimensionDataStorage>, int, boolean)", """

            // Paper start
            // always use accessor, so folia can override
            public final io.papermc.paper.util.player.NearbyPlayers getNearbyPlayers() {
                return this.nearbyPlayers;
            }
            // Paper end
        """);
        source.replace("before ChunkMap/euclideanDistanceSquared(ChunkPos, Entity)", "head ChunkMap/euclideanDistanceSquared(ChunkPos, Entity)", """
            // Paper start - Optional per player mob spawns
            public void updatePlayerMobTypeMap(final Entity entity) {
                if (!this.level.paperConfig().entities.spawning.perPlayerMobSpawns) {
                    return;
                }
                int index = entity.getType().getCategory().ordinal();

                final com.destroystokyo.paper.util.maplist.ReferenceList<ServerPlayer> inRange =
                    this.getNearbyPlayers().getPlayers(entity.chunkPosition(), io.papermc.paper.util.player.NearbyPlayers.NearbyMapType.TICK_VIEW_DISTANCE);
                if (inRange == null) {
                    return;
                }
                final Object[] backingSet = inRange.getRawData();
                for (int i = 0, len = inRange.size(); i < len; i++) {
                    ++((ServerPlayer)backingSet[i]).mobCounts[index];
                }
            }

            // Paper start - per player mob count backoff
            public void updateFailurePlayerMobTypeMap(int chunkX, int chunkZ, net.minecraft.world.entity.MobCategory mobCategory) {
                if (!this.level.paperConfig().entities.spawning.perPlayerMobSpawns) {
                    return;
                }
                int idx = mobCategory.ordinal();
                final com.destroystokyo.paper.util.maplist.ReferenceList<ServerPlayer> inRange =
                    this.getNearbyPlayers().getPlayersByChunk(chunkX, chunkZ, io.papermc.paper.util.player.NearbyPlayers.NearbyMapType.TICK_VIEW_DISTANCE);
                if (inRange == null) {
                    return;
                }
                final Object[] backingSet = inRange.getRawData();
                for (int i = 0, len = inRange.size(); i < len; i++) {
                    ++((ServerPlayer)backingSet[i]).mobBackoffCounts[idx];
                }
            }
            // Paper end - per player mob count backoff
            public int getMobCountNear(final ServerPlayer player, final net.minecraft.world.entity.MobCategory mobCategory) {
                return player.mobCounts[mobCategory.ordinal()] + player.mobBackoffCounts[mobCategory.ordinal()]; // Paper - per player mob count backoff
            }
            // Paper end - Optional per player mob spawns

            public static double euclideanDistanceSquared(ChunkPos pos, Entity entity) { // Paper - optimise chunk iteration; public
        """);
        source.replace("head ChunkMap/isChunkTracked(ServerPlayer, int, int)", "tail ChunkMap/isChunkTracked(ServerPlayer, int, int)", """
                // Paper start - rewrite player chunk loader
                return this.level.playerChunkLoader.isChunkSent(player, chunkX, chunkZ);
                // Paper end - rewrite player chunk loader
        """);
        source.replace("head ChunkMap/isChunkOnTrackedBorder(ServerPlayer, int, int)", "tail ChunkMap/isChunkOnTrackedBorder(ServerPlayer, int, int)", """
                // Paper start - rewrite player chunk loader
                return this.level.playerChunkLoader.isChunkSent(player, chunkX, chunkZ, true);
                // Paper end - rewrite player chunk loader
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
        source.replace("head ChunkMap/getChunkRangeFuture(ChunkHolder, int, IntFunction<ChunkStatus>)", "tail ChunkMap/getChunkRangeFuture(ChunkHolder, int, IntFunction<ChunkStatus>)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("ChunkMap/debugFuturesAndCreateReportedException(IllegalStateException, String)/access updatingChunkMap", """
                io.papermc.paper.chunk.system.ChunkSystem.getUpdatingChunkHolders(this.level).forEach(consumer); // Paper
        """);
        source.replace("before ChunkMap/debugFuturesAndCreateReportedException(IllegalStateException, String)/access visibleChunkMap", "before ChunkMap/debugFuturesAndCreateReportedException(IllegalStateException, String)/crashreport", """
                io.papermc.paper.chunk.system.ChunkSystem.getVisibleChunkHolders(this.level).forEach(consumer); // Paper
        """);
        source.replace("head ChunkMap/prepareEntityTickingChunk(ChunkHolder)", "tail ChunkMap/prepareEntityTickingChunk(ChunkHolder)", """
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
            public static void postLoadProtoChunk(ServerLevel world, List<CompoundTag> nbt, ChunkPos position) { // Paper - public and add chunk position parameter
        """);
        source.insert("before ChunkMap/postLoadProtoChunk(ServerLevel, List<CompoundTag>)/return", """
                        checkDupeUUID(world, entity); // Paper - duplicate uuid resolving
        """);
        source.replace("after ChunkMap/postLoadProtoChunk(ServerLevel, List<CompoundTag>)/return", "after ChunkMap/postLoadProtoChunk(ServerLevel, List<CompoundTag>)/call filter", """
                    }), position); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/protoChunkToFullChunk(ChunkHolder, ChunkAccess)", "tail ChunkMap/protoChunkToFullChunk(ChunkHolder, ChunkAccess)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.insert("before ChunkMap/prepareTickingChunk(ChunkHolder)", """
            // Paper start - duplicate uuid resolving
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
                    entity.discard(null);
                    return true;
                }
                if (!other.isRemoved()) {
                    switch (mode) {
                        case SAFE_REGEN: {
                            entity.setUUID(java.util.UUID.randomUUID());
                            break;
                        }
                        case DELETE: {
                            entity.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DISCARD);
                            return true;
                        }
                        default:
                            break;
                    }
                }
                return false;
            }
            // Paper end - duplicate uuid resolving

        """);
        source.replace("head ChunkMap/prepareTickingChunk(ChunkHolder)", "tail ChunkMap/prepareTickingChunk(ChunkHolder)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/onChunkReadyToSend(LevelChunk)", "after ChunkMap/onChunkReadyToSend(LevelChunk)/while_loop", """
                throw new UnsupportedOperationException(); // Paper - rewrite player chunk loader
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
        source.replace("before ChunkMap/setServerViewDistance(int)", "head ChunkMap/setServerViewDistance(int)", """
            public void setServerViewDistance(int watchDistance) { // Paper - public
        """);
        source.replace("after ChunkMap/setServerViewDistance(int)/assignment", "after ChunkMap/setServerViewDistance(int)/while_loop", """
                    this.level.playerChunkLoader.setLoadDistance(this.serverViewDistance + 1); // Paper - replace player loader system
        """);
        source.replace("before ChunkMap/getPlayerViewDistance(ServerPlayer)", "tail ChunkMap/getPlayerViewDistance(ServerPlayer)", """
            // Paper start - replace player loader system
            public void setTickViewDistance(int distance) {
                this.level.playerChunkLoader.setTickDistance(distance);
            }

            public void setSendViewDistance(int distance) {
                this.level.playerChunkLoader.setSendDistance(distance);
            }
            // Paper end - replace player loader system

            public int getPlayerViewDistance(ServerPlayer player) { // Paper - public
                return io.papermc.paper.chunk.system.ChunkSystem.getSendViewDistance(player); // Paper - per player view distance
        """);
        source.replace("head ChunkMap/markChunkPendingToSend(ServerPlayer, ChunkPos)", "after ChunkMap/markChunkPendingToSend(ServerPlayer, ChunkPos)/if", """
                throw new UnsupportedOperationException(); // Paper - per player view distance
        """);
        source.replace("head ChunkMap/markChunkPendingToSend(ServerPlayer, LevelChunk)", "tail ChunkMap/markChunkPendingToSend(ServerPlayer, LevelChunk)", """
                throw new UnsupportedOperationException(); // Paper - rewrite player chunk loader
        """);
        source.replace("head ChunkMap/dropChunk(ServerPlayer, ChunkPos)", "tail ChunkMap/dropChunk(ServerPlayer, ChunkPos)", """
                // Paper - rewrite player chunk loader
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
                if (!io.papermc.paper.chunk.system.io.RegionFileIOThread.isRegionFileThread()) {
                    return io.papermc.paper.chunk.system.io.RegionFileIOThread.loadData(
                        this.level, chunkcoordintpair.x, chunkcoordintpair.z, io.papermc.paper.chunk.system.io.RegionFileIOThread.RegionFileType.CHUNK_DATA,
                        io.papermc.paper.chunk.system.io.RegionFileIOThread.getIOBlockingPriorityForCurrentThread()
                    );
                }
                return super.readSync(chunkcoordintpair);
            }

            @Override
            public CompletableFuture<Void> write(ChunkPos chunkcoordintpair, CompoundTag nbttagcompound) throws IOException {
                if (!io.papermc.paper.chunk.system.io.RegionFileIOThread.isRegionFileThread()) {
                    io.papermc.paper.chunk.system.io.RegionFileIOThread.scheduleSave(
                        this.level, chunkcoordintpair.x, chunkcoordintpair.z, nbttagcompound,
                        io.papermc.paper.chunk.system.io.RegionFileIOThread.RegionFileType.CHUNK_DATA);
                    return null;
                }
                super.write(chunkcoordintpair, nbttagcompound);
                return null;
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
        source.replace("before ChunkMap/anyPlayerCloseEnoughForSpawning(ChunkPos)", "head ChunkMap/anyPlayerCloseEnoughForSpawning(ChunkPos)", """
            // Paper start - Cache chunk status on disk
            @Nullable
            public CompoundTag readConvertChunkSync(ChunkPos pos) throws IOException {
                CompoundTag nbttagcompound = this.readSync(pos);
                if (nbttagcompound == null) {
                    return null;
                }

                nbttagcompound = this.upgradeChunkTag(nbttagcompound, pos); // CraftBukkit
                if (nbttagcompound == null) {
                    return null;
                }

                this.updateChunkStatusOnDisk(pos, nbttagcompound);

                return nbttagcompound;
            }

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
            // Paper end - Cache chunk status on disk

            public boolean anyPlayerCloseEnoughForSpawning(ChunkPos pos) { // Paper - public
        """);
        source.replace("ChunkMap/anyPlayerCloseEnoughForSpawning(ChunkPos, boolean)/call pow", """
                final int finalChunkRange = chunkRange; // Paper for lambda below
                //double blockRange = (reducedRange) ? Math.pow(chunkRange << 4, 2) : 16384.0D; // Paper - use from event
                double blockRange = 16384.0D; // Paper
        """);
        source.insert("after ChunkMap/anyPlayerCloseEnoughForSpawning(ChunkPos, boolean)/call next", """
                        // Paper start - PlayerNaturallySpawnCreaturesEvent
                        com.destroystokyo.paper.event.entity.PlayerNaturallySpawnCreaturesEvent event;
                        blockRange = 16384.0D;
                        if (reducedRange) {
                            event = entityplayer.playerNaturallySpawnedEvent;
                            if (event == null || event.isCancelled()) return false;
                            blockRange = (double) ((event.getSpawnRadius() << 4) * (event.getSpawnRadius() << 4));
                        }
                        // Paper end - PlayerNaturallySpawnCreaturesEvent
        """);
        source.replace("before ChunkMap/updatePlayerStatus(ServerPlayer, boolean)/call setChunkTrackingView", "after ChunkMap/updatePlayerStatus(ServerPlayer, boolean)/call updateChunkTracking", """
                    // Paper - handled by player chunk loader
                    this.addPlayerToDistanceMaps(player); // Paper - distance maps
        """);
        source.replace("ChunkMap/updatePlayerStatus(ServerPlayer, boolean)/call applyChunkTrackingView", """
                    this.removePlayerFromDistanceMaps(player); // Paper - distance maps
                    // Paper - handled by player chunk loader
        """);
        source.replace("head ChunkMap/move(ServerPlayer)", "after ChunkMap/move(ServerPlayer)/while_loop", """
                // Paper - delay this logic for the entity tracker tick, no need to duplicate it
        """);
        source.replace("ChunkMap/move(ServerPlayer)/call updateChunkTracking", """
                    // Paper - replaced by PlayerChunkLoader
        """);
        source.insert("tail ChunkMap/move(ServerPlayer)", """
                this.updateMaps(player); // Paper - distance maps
        """);
        source.replace("head ChunkMap/updateChunkTracking(ServerPlayer)", "tail ChunkMap/updateChunkTracking(ServerPlayer)", """
                throw new UnsupportedOperationException(); // Paper - replaced by PlayerChunkLoader
        """);
        source.replace("head ChunkMap/applyChunkTrackingView(ServerPlayer, ChunkTrackingView)", "tail ChunkMap/applyChunkTrackingView(ServerPlayer, ChunkTrackingView)", """
                throw new UnsupportedOperationException(); // Paper - replaced by PlayerChunkLoader
        """);
        source.replace("before ChunkMap/getPlayers(ChunkPos, boolean)/set", "after ChunkMap/getPlayers(ChunkPos, boolean)/if", """
                // Paper start - per player view distance
                ChunkHolder holder = this.getVisibleChunkIfPresent(chunkPos.toLong());
                if (holder == null) {
                    return new java.util.ArrayList<>();
                } else {
                    return holder.getPlayers(onlyOnWatchDistanceEdge);
        """);
        source.replace("after ChunkMap/getPlayers(ChunkPos, boolean)/while_loop", "tail ChunkMap/getPlayers(ChunkPos, boolean)", """
                // Paper end - per player view distance
        """);
        source.insert("after ChunkMap/addEntity(Entity)/call catchOp", """
                // Paper start - ignore and warn about illegal addEntity calls instead of crashing server
                if (!entity.valid || entity.level() != this.level || this.entityMap.containsKey(entity.getId())) {
                    LOGGER.error("Illegal ChunkMap::addEntity for world " + this.level.getWorld().getName()
                        + ": " + entity  + (this.entityMap.containsKey(entity.getId()) ? " ALREADY CONTAINED (This would have crashed your server)" : ""), new Throwable());
                    return;
                }
                // Paper end - ignore and warn about illegal addEntity calls instead of crashing server
                if (entity instanceof ServerPlayer && ((ServerPlayer) entity).supressTrackerForLogin) return; // Paper - Fire PlayerJoinEvent when Player is actually ready; Delay adding to tracker until after list packets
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
        source.replace("before ChunkMap/tick()", "after ChunkMap/tick()/call updateChunkTracking", """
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
        """);
        source.insert("before ChunkMap/tick()/list", """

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

            protected void tick() {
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
        source.insert("after ChunkMap/tick()/block [3/8]", """
                level.timings.tracker1.stopTiming(); // Paper
        """);
        source.insert("before ChunkMap/tick()/block [8/8]", """
                    level.timings.tracker2.startTiming(); // Paper
        """);
        source.insert("tail ChunkMap/tick()/block [7/8]", """
                    level.timings.tracker2.stopTiming(); // Paper
        """);
        source.replace("head ChunkMap/waitForLightBeforeSending(ChunkPos, int)", "tail ChunkMap/waitForLightBeforeSending(ChunkPos, int)", """
                // Paper - rewrite player chunk loader
        """);
        source.replace("before ChunkMap/ChunkDistanceManager", "head ChunkMap/ChunkDistanceManager", """
            public class ChunkDistanceManager extends DistanceManager { // Paper - public
        """);
        source.replace("head ChunkMap/ChunkDistanceManager/<init>(Executor, Executor)", "tail ChunkMap/ChunkDistanceManager/<init>(Executor, Executor)", """
                    super(workerExecutor, mainThreadExecutor, ChunkMap.this); // Paper
        """);
        source.replace("after ChunkMap/ChunkDistanceManager/isChunkToRemove(long)/pos", "tail ChunkMap/ChunkDistanceManager/isChunkToRemove(long)", """
                    throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("ChunkMap/TrackedEntity/seenBy", """
                public final Set<ServerPlayerConnection> seenBy = new it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet<>(); // Paper - Perf: optimise map impl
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
        source.replace("before ChunkMap/TrackedEntity/updatePlayer(ServerPlayer)/vec3d", "before ChunkMap/TrackedEntity/updatePlayer(ServerPlayer)/i", """
                        // Paper start - remove allocation of Vec3D here
                        // Vec3 vec3d = player.position().subtract(this.entity.position());
                        double vec3d_dx = player.getX() - this.entity.getX();
                        double vec3d_dz = player.getZ() - this.entity.getZ();
                        // Paper end - remove allocation of Vec3D here
        """);
        source.replace("after ChunkMap/TrackedEntity/updatePlayer(ServerPlayer)/d0", "after ChunkMap/TrackedEntity/updatePlayer(ServerPlayer)/d1", """
                        double d1 = vec3d_dx * vec3d_dx + vec3d_dz * vec3d_dz; // Paper
        """);
        source.insert("after ChunkMap/TrackedEntity/updatePlayer(ServerPlayer)/flag", """
                        // Paper start - Configurable entity tracking range by Y
                        if (flag && level.paperConfig().entities.trackingRangeY.enabled) {
                            double rangeY = level.paperConfig().entities.trackingRangeY.get(this.entity, -1);
                            if (rangeY != -1) {
                                double vec3d_dy = player.getY() - this.entity.getY();
                                flag = vec3d_dy * vec3d_dy <= rangeY * rangeY;
                            }
                        }
                        // Paper end - Configurable entity tracking range by Y
        """);
        source.replace("ChunkMap/TrackedEntity/updatePlayer(ServerPlayer)/call canSee", """
                        if (flag && !player.getBukkitEntity().canSee(this.entity.getBukkitEntity())) { // Paper - only consider hits
        """);
        source.insert("after ChunkMap/TrackedEntity/updatePlayer(ServerPlayer)/call add", """
                                // Paper start - entity tracking events
                                if (io.papermc.paper.event.player.PlayerTrackEntityEvent.getHandlerList().getRegisteredListeners().length == 0 || new io.papermc.paper.event.player.PlayerTrackEntityEvent(player.getBukkitEntity(), this.entity.getBukkitEntity()).callEvent()) {
        """);
        source.insert("after ChunkMap/TrackedEntity/updatePlayer(ServerPlayer)/call addPairing", """
                                }
                                // Paper end - entity tracking events
                                this.serverEntity.onPlayerAdd(); // Paper - fix desync when a player is added to the tracker
        """);
        source.insert("after ChunkMap/TrackedEntity/getEffectiveRange()/j", """
                        j = org.spigotmc.TrackingRange.getEntityTrackingRange(entity, j); // Paper
        """);
    }
}
