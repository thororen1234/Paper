package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkMap implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("access Sets", "");
        source.replace("access Entry", "");
        source.replace("access Vec3", "");
        source.replace("before ChunkMap", "after ChunkMap/use ChunkStorage", """
        public class ChunkMap extends ChunkStorage implements ChunkHolder.PlayerProvider, GeneratingChunkMap, ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemChunkMap { // Paper - rewrite chunk system
        """);
        source.replace("before ChunkMap/updatingChunkMap", "after ChunkMap/use ArrayList", """
            // Paper - rewrite chunk system
        """);
        source.replace("before ChunkMap/worldgenTaskDispatcher", "after ChunkMap/lightTaskDispatcher", """
            // Paper - rewrite chunk system
        """);
        source.replace("ChunkMap/tickingGenerated", """
            public final AtomicInteger tickingGenerated = new AtomicInteger();  // Paper - public
        """);
        source.replace("before ChunkMap/use Long2LongMap", "after ChunkMap/activeChunkWrites", """
            // Paper - rewrite chunk system
        """);
        source.replace("ChunkMap/worldGenContext", """
            public final WorldGenContext worldGenContext; // Paper - public

            // CraftBukkit start - recursion-safe executor for Chunk loadCallback() and unloadCallback()
            public final CallbackExecutor callbackExecutor = new CallbackExecutor();
            public static final class CallbackExecutor implements java.util.concurrent.Executor, Runnable {

                private final java.util.Queue<Runnable> queue = new java.util.ArrayDeque<>();

                @Override
                public void execute(Runnable runnable) {
                    this.queue.add(runnable);
                }

                @Override
                public void run() {
                    Runnable task;
                    while ((task = this.queue.poll()) != null) {
                        task.run();
                    }
                }
            };
            // CraftBukkit end

            // Paper start
            public final ChunkHolder getUnloadingChunkHolder(int chunkX, int chunkZ) {
                return null; // Paper - rewrite chunk system
            }
            // Paper end
            // Paper start - rewrite chunk system
            @Override
            public final void moonrise$writeFinishCallback(final ChunkPos pos) throws IOException {
                // see ChunkStorage#write
                this.handleLegacyStructureIndex(pos);
            }
            // Paper end - rewrite chunk system
        """);
        source.replace("before ChunkMap/<init>(ServerLevel, LevelStorageSource.LevelStorageAccess, DataFixer, StructureTemplateManager, Executor, BlockableEventLoop<Runnable>, LightChunkGetter, ChunkGenerator, ChunkProgressListener, ChunkStatusUpdateListener, Supplier<DimensionDataStorage>, int, boolean)/if", "after ChunkMap/<init>(ServerLevel, LevelStorageSource.LevelStorageAccess, DataFixer, StructureTemplateManager, Executor, BlockableEventLoop<Runnable>, LightChunkGetter, ChunkGenerator, ChunkProgressListener, ChunkStatusUpdateListener, Supplier<DimensionDataStorage>, int, boolean)/instance_of", """
                // CraftBukkit start - SPIGOT-7051: It's a rigged game! Use delegate for random state creation, otherwise it is not so random.
                ChunkGenerator randomGenerator = generator;
                if (randomGenerator instanceof org.bukkit.craftbukkit.generator.CustomChunkGenerator customChunkGenerator) {
                    randomGenerator = customChunkGenerator.getDelegate();
                }
                if (randomGenerator instanceof NoiseBasedChunkGenerator noiseBasedChunkGenerator) {
                // CraftBukkit end
        """);
        source.replace("ChunkMap/<init>(ServerLevel, LevelStorageSource.LevelStorageAccess, DataFixer, StructureTemplateManager, Executor, BlockableEventLoop<Runnable>, LightChunkGetter, ChunkGenerator, ChunkProgressListener, ChunkStatusUpdateListener, Supplier<DimensionDataStorage>, int, boolean)/call createState", """
                this.chunkGeneratorState = generator.createState(registryAccess.lookupOrThrow(Registries.STRUCTURE_SET), this.randomState, seed, level.spigotConfig); // Spigot
        """);
        source.replace("before ChunkMap/<init>(ServerLevel, LevelStorageSource.LevelStorageAccess, DataFixer, StructureTemplateManager, Executor, BlockableEventLoop<Runnable>, LightChunkGetter, ChunkGenerator, ChunkProgressListener, ChunkStatusUpdateListener, Supplier<DimensionDataStorage>, int, boolean)/use consecutiveExecutor", "before ChunkMap/<init>(ServerLevel, LevelStorageSource.LevelStorageAccess, DataFixer, StructureTemplateManager, Executor, BlockableEventLoop<Runnable>, LightChunkGetter, ChunkGenerator, ChunkProgressListener, ChunkStatusUpdateListener, Supplier<DimensionDataStorage>, int, boolean)/new ThreadedLevelLightEngine", """
                // Paper - rewrite chunk system
        """);
        source.replace("ChunkMap/<init>(ServerLevel, LevelStorageSource.LevelStorageAccess, DataFixer, StructureTemplateManager, Executor, BlockableEventLoop<Runnable>, LightChunkGetter, ChunkGenerator, ChunkProgressListener, ChunkStatusUpdateListener, Supplier<DimensionDataStorage>, int, boolean)/use lightChunk", """
                    lightChunk, this, this.level.dimensionType().hasSkyLight(), consecutiveExecutor1, null // Paper - rewrite chunk system
        """);
        source.replace("before ChunkMap/<init>(ServerLevel, LevelStorageSource.LevelStorageAccess, DataFixer, StructureTemplateManager, Executor, BlockableEventLoop<Runnable>, LightChunkGetter, ChunkGenerator, ChunkProgressListener, ChunkStatusUpdateListener, Supplier<DimensionDataStorage>, int, boolean)/member_reference", "tail ChunkMap/<init>(ServerLevel, LevelStorageSource.LevelStorageAccess, DataFixer, StructureTemplateManager, Executor, BlockableEventLoop<Runnable>, LightChunkGetter, ChunkGenerator, ChunkProgressListener, ChunkStatusUpdateListener, Supplier<DimensionDataStorage>, int, boolean)", """
                this.worldGenContext = new WorldGenContext(level, generator, structureManager, this.lightEngine, null, this::setChunkUnsaved); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/setChunkUnsaved(ChunkPos)", "tail ChunkMap/setChunkUnsaved(ChunkPos)", """
                // Paper - rewrite chunk system
        """);
        source.insert("before ChunkMap/generator()", """
            // Paper start - Optional per player mob spawns
            public void updatePlayerMobTypeMap(final Entity entity) {
                if (!this.level.paperConfig().entities.spawning.perPlayerMobSpawns) {
                    return;
                }

                final int index = entity.getType().getCategory().ordinal();
                final ca.spottedleaf.moonrise.common.list.ReferenceList<ServerPlayer> inRange =
                    this.level.moonrise$getNearbyPlayers().getPlayers(entity.chunkPosition(), ca.spottedleaf.moonrise.common.misc.NearbyPlayers.NearbyMapType.TICK_VIEW_DISTANCE);
                if (inRange == null) {
                    return;
                }

                final ServerPlayer[] backingSet = inRange.getRawDataUnchecked();
                for (int i = 0, len = inRange.size(); i < len; i++) {
                    ++(backingSet[i].mobCounts[index]);
                }
            }

            // Paper start - per player mob count backoff
            public void updateFailurePlayerMobTypeMap(int chunkX, int chunkZ, net.minecraft.world.entity.MobCategory mobCategory) {
                if (!this.level.paperConfig().entities.spawning.perPlayerMobSpawns) {
                    return;
                }
                int idx = mobCategory.ordinal();
                final ca.spottedleaf.moonrise.common.list.ReferenceList<ServerPlayer> inRange =
                    this.level.moonrise$getNearbyPlayers().getPlayersByChunk(chunkX, chunkZ, ca.spottedleaf.moonrise.common.misc.NearbyPlayers.NearbyMapType.TICK_VIEW_DISTANCE);
                if (inRange == null) {
                    return;
                }
                final ServerPlayer[] backingSet = inRange.getRawDataUnchecked();
                for (int i = 0, len = inRange.size(); i < len; i++) {
                    ++(backingSet[i].mobBackoffCounts[idx]);
                }
            }
            // Paper end - per player mob count backoff
            public int getMobCountNear(final ServerPlayer player, final net.minecraft.world.entity.MobCategory mobCategory) {
                return player.mobCounts[mobCategory.ordinal()] + player.mobBackoffCounts[mobCategory.ordinal()]; // Paper - per player mob count backoff
             }
            // Paper end - Optional per player mob spawns

        """);
        source.replace("head ChunkMap/isChunkTracked(ServerPlayer, int, int)", "tail ChunkMap/isChunkTracked(ServerPlayer, int, int)", """
                return ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getPlayerChunkLoader().isChunkSent(player, x, z); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/isChunkOnTrackedBorder(ServerPlayer, int, int)", "tail ChunkMap/isChunkOnTrackedBorder(ServerPlayer, int, int)", """
                return ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getPlayerChunkLoader().isChunkSent(player, x, z, true); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/getUpdatingChunkIfPresent(long)/block", "tail ChunkMap/getUpdatingChunkIfPresent(long)", """
                // Paper start - rewrite chunk system
                final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder holder = ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(chunkPos);
                return holder == null ? null : holder.vanillaChunkHolder;
                // Paper end - rewrite chunk system
        """);
        source.replace("head ChunkMap/getVisibleChunkIfPresent(long)/block", "tail ChunkMap/getVisibleChunkIfPresent(long)", """
                // Paper start - rewrite chunk system
                final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder holder = ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(chunkPos);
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
                ca.spottedleaf.moonrise.common.PlatformHooks.get().getUpdatingChunkHolders(this.level).forEach(consumer); // Paper
        """);
        source.replace("ChunkMap/debugFuturesAndCreateReportedException(IllegalStateException, String)/access visibleChunkMap", """
                ca.spottedleaf.moonrise.common.PlatformHooks.get().getVisibleChunkHolders(this.level).forEach(consumer); // Paper
        """);
        source.replace("head ChunkMap/prepareEntityTickingChunk(ChunkHolder)", "tail ChunkMap/prepareEntityTickingChunk(ChunkHolder)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("before ChunkMap/updateChunkScheduling(long, int, ChunkHolder, int)/use oldLevel", "tail ChunkMap/updateChunkScheduling(long, int, ChunkHolder, int)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/onLevelChange(ChunkPos, IntSupplier, int, IntConsumer)", "tail ChunkMap/onLevelChange(ChunkPos, IntSupplier, int, IntConsumer)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("before ChunkMap/close()/try", "tail ChunkMap/close()", """
                throw new UnsupportedOperationException("Use ServerChunkCache#close"); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/saveAllChunks(boolean)", "tail ChunkMap/saveAllChunks(boolean)", """
                // Paper start - rewrite chunk system
                ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getChunkTaskScheduler().chunkHolderManager.saveAllChunks(
                    flush, false, false
                );
                // Paper end - rewrite chunk system
        """);
        source.replace("head ChunkMap/hasWork()", "tail ChunkMap/hasWork()", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/processUnloads(BooleanSupplier)", "tail ChunkMap/processUnloads(BooleanSupplier)", """
                ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getChunkTaskScheduler().chunkHolderManager.processUnloads(); // Paper - rewrite chunk system
                ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getChunkTaskScheduler().chunkHolderManager.autoSave(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/saveChunksEagerly(BooleanSupplier)", "tail ChunkMap/saveChunksEagerly(BooleanSupplier)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/scheduleUnload(long, ChunkHolder)", "tail ChunkMap/scheduleUnload(long, ChunkHolder)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/promoteChunkMap()", "tail ChunkMap/promoteChunkMap()", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/scheduleChunkLoad(ChunkPos)", "tail ChunkMap/scheduleChunkLoad(ChunkPos)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/acquireGeneration(long)/block", "tail ChunkMap/acquireGeneration(long)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/releaseGeneration(GenerationChunkHolder)/block", "tail ChunkMap/releaseGeneration(GenerationChunkHolder)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("before ChunkMap/applyStep(GenerationChunkHolder, ChunkStep, StaticCache2D<GenerationChunkHolder>)/pos", "tail ChunkMap/applyStep(GenerationChunkHolder, ChunkStep, StaticCache2D<GenerationChunkHolder>)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/scheduleGenerationTask(ChunkStatus, ChunkPos)/block", "tail ChunkMap/scheduleGenerationTask(ChunkStatus, ChunkPos)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/runGenerationTask(ChunkGenerationTask)", "tail ChunkMap/runGenerationTask(ChunkGenerationTask)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/runGenerationTasks()/block", "tail ChunkMap/runGenerationTasks()", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/prepareTickingChunk(ChunkHolder)", "tail ChunkMap/prepareTickingChunk(ChunkHolder)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/onChunkReadyToSend(ChunkHolder, LevelChunk)", "tail ChunkMap/onChunkReadyToSend(ChunkHolder, LevelChunk)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/prepareAccessibleChunk(ChunkHolder)", "tail ChunkMap/prepareAccessibleChunk(ChunkHolder)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/saveChunkIfNeeded(ChunkHolder, long)", "tail ChunkMap/saveChunkIfNeeded(ChunkHolder, long)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/save(ChunkAccess)", "tail ChunkMap/save(ChunkAccess)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/isExistingChunkFull(ChunkPos)", "tail ChunkMap/isExistingChunkFull(ChunkPos)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/setServerViewDistance(int)", "after ChunkMap/setServerViewDistance(int)/enhanced_for_loop", """
                // Paper start - rewrite chunk system
                final int clamped = Mth.clamp(viewDistance, 2, ca.spottedleaf.moonrise.common.util.MoonriseConstants.MAX_VIEW_DISTANCE);
                if (clamped == this.serverViewDistance) {
                    return;
        """);
        source.insert("tail ChunkMap/setServerViewDistance(int)", """

                this.serverViewDistance = clamped;
                ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getPlayerChunkLoader().setLoadDistance(this.serverViewDistance + 1);
                // Paper end - rewrite chunk system
        """);
        source.replace("head ChunkMap/getPlayerViewDistance(ServerPlayer)", "tail ChunkMap/getPlayerViewDistance(ServerPlayer)", """
                return ca.spottedleaf.moonrise.common.PlatformHooks.get().getSendViewDistance(player); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/markChunkPendingToSend(ServerPlayer, ChunkPos)", "tail ChunkMap/markChunkPendingToSend(ServerPlayer, ChunkPos)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/markChunkPendingToSend(ServerPlayer, LevelChunk)", "tail ChunkMap/markChunkPendingToSend(ServerPlayer, LevelChunk)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/dropChunk(ServerPlayer, ChunkPos)", "tail ChunkMap/dropChunk(ServerPlayer, ChunkPos)", """
                // Paper - rewrite chunk system
            }

            // Paper start - rewrite chunk system
            @Override
            public CompletableFuture<Optional<CompoundTag>> read(final ChunkPos pos) {
                final CompletableFuture<Optional<CompoundTag>> ret = new CompletableFuture<>();

                ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO.loadDataAsync(
                    this.level, pos.x, pos.z, ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO.RegionFileType.CHUNK_DATA,
                    (final CompoundTag data, final Throwable thr) -> {
                        if (thr != null) {
                            ret.completeExceptionally(thr);
                        } else {
                            ret.complete(Optional.ofNullable(data));
                        }
                    }, false
                );

                return ret;
            }

            @Override
            public CompletableFuture<Void> write(final ChunkPos pos, final Supplier<CompoundTag> tag) {
                ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO.scheduleSave(
                    this.level, pos.x, pos.z, tag.get(),
                    ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO.RegionFileType.CHUNK_DATA
                );
                return null;
            }

            @Override
            public void flushWorker() {
                ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO.flush(this.level);
        """);
        source.insert("after ChunkMap/dropChunk(ServerPlayer, ChunkPos)", """
            // Paper end - rewrite chunk system
        """);
        source.replace("head ChunkMap/size()", "tail ChunkMap/size()", """
                return ca.spottedleaf.moonrise.common.PlatformHooks.get().getVisibleChunkHolderCount(this.level); // Paper
        """);
        source.replace("head ChunkMap/getChunks()", "tail ChunkMap/getChunks()", """
                return Iterables.unmodifiableIterable(ca.spottedleaf.moonrise.common.PlatformHooks.get().getVisibleChunkHolders(this.level)); // Paper
        """);
        source.replace("before ChunkMap/dumpChunks(Writer)/entry", "after ChunkMap/dumpChunks(Writer)/longKey", """
                for (ChunkHolder entry : ca.spottedleaf.moonrise.common.PlatformHooks.get().getVisibleChunkHolders(this.level)) { // Paper - Moonrise
                    long longKey = entry.pos.toLong(); // Paper - Moonrise
        """);
        source.replace("ChunkMap/dumpChunks(Writer)/chunkHolder", """
                    ChunkHolder chunkHolder = entry; // Paper - Moonrise
        """);
        source.replace("head ChunkMap/readChunk(ChunkPos)", "tail ChunkMap/readChunk(ChunkPos)", """
                return this.read(pos).thenApplyAsync(optional -> optional.map(tag -> upgradeChunkTag(tag, pos)), Util.backgroundExecutor().forName("upgradeChunk")); // CraftBukkit
        """);
        source.replace("before ChunkMap/upgradeChunkTag(CompoundTag)", "tail ChunkMap/upgradeChunkTag(CompoundTag)", """
            // CraftBukkit start
            public CompoundTag upgradeChunkTag(CompoundTag tag, ChunkPos pos) { // Paper - public
                return this.upgradeChunkTag(this.level.getTypeKey(), this.overworldDataStorage, tag, this.generator().getTypeNameForDataFixer(), pos, this.level);
            // CraftBukkit end
        """);
        source.replace("ChunkMap/forEachSpawnCandidateChunk(Consumer<ChunkHolder>)/use l", """
                    ChunkHolder chunkHolder = this.getVisibleChunkIfPresent(l); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/anyPlayerCloseEnoughForSpawning(ChunkPos)", "tail ChunkMap/anyPlayerCloseEnoughForSpawning(ChunkPos)", """
                // Spigot start
                return this.anyPlayerCloseEnoughForSpawning(chunkPos, false);
            }

            boolean anyPlayerCloseEnoughForSpawning(ChunkPos chunkPos, boolean reducedRange) {
                return this.anyPlayerCloseEnoughForSpawningInternal(chunkPos, reducedRange); // Paper - chunk tick iteration optimisation
                // Spigot end
        """);
        source.replace("head ChunkMap/anyPlayerCloseEnoughForSpawningInternal(ChunkPos)", "after ChunkMap/anyPlayerCloseEnoughForSpawningInternal(ChunkPos)/use chunkPos", """
                // Spigot start
                return this.anyPlayerCloseEnoughForSpawningInternal(chunkPos, false);
            }

            private boolean anyPlayerCloseEnoughForSpawningInternal(ChunkPos chunkPos, boolean reducedRange) {
                double blockRange; // Paper - use from event
                // Spigot end
                // Paper start - chunk tick iteration optimisation
                final ca.spottedleaf.moonrise.common.list.ReferenceList<ServerPlayer> players = ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getNearbyPlayers().getPlayers(
                    chunkPos, ca.spottedleaf.moonrise.common.misc.NearbyPlayers.NearbyMapType.SPAWN_RANGE
                );
                if (players == null) {
                    return false;
                }

                final ServerPlayer[] raw = players.getRawDataUnchecked();
                final int len = players.size();

                Objects.checkFromIndexSize(0, len, raw.length);
                for (int i = 0; i < len; ++i) {
                    final ServerPlayer serverPlayer = raw[i];
                    // Paper start - PlayerNaturallySpawnCreaturesEvent
                    com.destroystokyo.paper.event.entity.PlayerNaturallySpawnCreaturesEvent event;
                    blockRange = 16384.0D;
                    if (reducedRange) {
                        event = serverPlayer.playerNaturallySpawnedEvent;
                        if (event == null || event.isCancelled()) continue;
                        blockRange = (double) ((event.getSpawnRadius() << 4) * (event.getSpawnRadius() << 4));
                    }
                    // Paper end - PlayerNaturallySpawnCreaturesEvent
                    if (this.playerIsCloseEnoughForSpawning(serverPlayer, chunkPos, blockRange)) {
        """);
        source.insert("tail ChunkMap/anyPlayerCloseEnoughForSpawningInternal(ChunkPos)", """
                // Paper end - chunk tick iteration optimisation
        """);
        source.replace("head ChunkMap/getPlayersCloseForSpawning(ChunkPos)", "after ChunkMap/getPlayersCloseForSpawning(ChunkPos)/builder", """
                // Paper start - chunk tick iteration optimisation
                final ca.spottedleaf.moonrise.common.list.ReferenceList<ServerPlayer> players = ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getNearbyPlayers().getPlayers(
                    chunkPos, ca.spottedleaf.moonrise.common.misc.NearbyPlayers.NearbyMapType.SPAWN_RANGE
                );
                if (players == null) {
                    return new ArrayList<>();
                }

                List<ServerPlayer> ret = null;
        """);
        source.replace("before ChunkMap/getPlayersCloseForSpawning(ChunkPos)/serverPlayer", "after ChunkMap/getPlayersCloseForSpawning(ChunkPos)/call add", """
                final ServerPlayer[] raw = players.getRawDataUnchecked();
                final int len = players.size();

                Objects.checkFromIndexSize(0, len, raw.length);
                for (int i = 0; i < len; ++i) {
                    final ServerPlayer player = raw[i];
                    if (this.playerIsCloseEnoughForSpawning(player, chunkPos, 16384.0D)) { // Spigot
                        if (ret == null) {
                            ret = new ArrayList<>(len - i);
                            ret.add(player);
                        } else {
                            ret.add(player);
        """);
        source.replace("after ChunkMap/getPlayersCloseForSpawning(ChunkPos)/enhanced_for_loop", "after ChunkMap/getPlayersCloseForSpawning(ChunkPos)/call build", "");
        source.insert("tail ChunkMap/getPlayersCloseForSpawning(ChunkPos)", """

                return ret == null ? new ArrayList<>() : ret;
                // Paper end - chunk tick iteration optimisation
        """);
        source.replace("before ChunkMap/playerIsCloseEnoughForSpawning(ServerPlayer, ChunkPos)", "after ChunkMap/playerIsCloseEnoughForSpawning(ServerPlayer, ChunkPos)/player", """
            public boolean playerIsCloseEnoughForSpawning(ServerPlayer player, ChunkPos chunkPos, double range) { // Spigot // Paper - chunk tick iteration optimisation - public
        """);
        source.replace("ChunkMap/playerIsCloseEnoughForSpawning(ServerPlayer, ChunkPos)/use d", """
                    return d < range; // Spigot
        """);
        source.insert("after ChunkMap/updatePlayerStatus(ServerPlayer, boolean)/call of", """
                        ((ca.spottedleaf.moonrise.patches.chunk_tick_iteration.ChunkTickDistanceManager)this.distanceManager).moonrise$addPlayer(player, SectionPos.of(player)); // Paper - chunk tick iteration optimisation
        """);
        source.replace("ChunkMap/updatePlayerStatus(ServerPlayer, boolean)/call updateChunkTracking", """
                    ca.spottedleaf.moonrise.common.PlatformHooks.get().addPlayerToDistanceMaps(this.level, player); // Paper - rewrite chunk system
        """);
        source.insert("after ChunkMap/updatePlayerStatus(ServerPlayer, boolean)/use lastSectionPos", """
                        ((ca.spottedleaf.moonrise.patches.chunk_tick_iteration.ChunkTickDistanceManager)this.distanceManager).moonrise$removePlayer(player, SectionPos.of(player)); // Paper - chunk tick iteration optimisation
        """);
        source.replace("ChunkMap/updatePlayerStatus(ServerPlayer, boolean)/call applyChunkTrackingView", """
                    ca.spottedleaf.moonrise.common.PlatformHooks.get().removePlayerFromDistanceMaps(this.level, player); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/move(ServerPlayer)", "after ChunkMap/move(ServerPlayer)/enhanced_for_loop", """
                // Paper - optimise entity tracker
        """);
        source.insert("after ChunkMap/move(ServerPlayer)/call updatePlayerPos", """
                    ((ca.spottedleaf.moonrise.patches.chunk_tick_iteration.ChunkTickDistanceManager)this.distanceManager).moonrise$updatePlayer(player, lastSectionPos, sectionPos, flag, flag1); // Paper - chunk tick iteration optimisation
        """);
        source.replace("ChunkMap/move(ServerPlayer)/call updateChunkTracking", """
                    // Paper - rewrite chunk system
        """);
        source.insert("tail ChunkMap/move(ServerPlayer)", """
                ca.spottedleaf.moonrise.common.PlatformHooks.get().updateMaps(this.level, player); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/updateChunkTracking(ServerPlayer)", "tail ChunkMap/updateChunkTracking(ServerPlayer)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/applyChunkTrackingView(ServerPlayer, ChunkTrackingView)", "tail ChunkMap/applyChunkTrackingView(ServerPlayer, ChunkTrackingView)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("before ChunkMap/getPlayers(ChunkPos, boolean)/use Set", "after ChunkMap/getPlayers(ChunkPos, boolean)/if", """
                // Paper start - rewrite chunk system
                final ChunkHolder holder = this.getVisibleChunkIfPresent(pos.toLong());
                if (holder == null) {
                    return new ArrayList<>();
                } else {
                    return ((ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkSystemChunkHolder)holder).moonrise$getPlayers(boundaryOnly);
        """);
        source.replace("after ChunkMap/getPlayers(ChunkPos, boolean)/enhanced_for_loop", "tail ChunkMap/getPlayers(ChunkPos, boolean)", """
                // Paper end - rewrite chunk system
        """);
        source.insert("head ChunkMap/addEntity(Entity)", """
                org.spigotmc.AsyncCatcher.catchOp("entity track"); // Spigot
                // Paper start - ignore and warn about illegal addEntity calls instead of crashing server
                if (!entity.valid || entity.level() != this.level || this.entityMap.containsKey(entity.getId())) {
                    LOGGER.error("Illegal ChunkMap::addEntity for world " + this.level.getWorld().getName()
                        + ": " + entity  + (this.entityMap.containsKey(entity.getId()) ? " ALREADY CONTAINED (This would have crashed your server)" : ""), new Throwable());
                    return;
                }
                // Paper end - ignore and warn about illegal addEntity calls instead of crashing server
                if (entity instanceof ServerPlayer && ((ServerPlayer) entity).supressTrackerForLogin) return; // Paper - Fire PlayerJoinEvent when Player is actually ready; Delay adding to tracker until after list packets
        """);
        source.insert("after ChunkMap/addEntity(Entity)/i", """
                    i = org.spigotmc.TrackingRange.getEntityTrackingRange(entity, i); // Spigot
        """);
        source.insert("before ChunkMap/addEntity(Entity)/access level", """
                            // Paper start - optimise entity tracker
                            if (((ca.spottedleaf.moonrise.patches.entity_tracker.EntityTrackerEntity)entity).moonrise$getTrackedEntity() != null) {
                                throw new IllegalStateException("Entity is already tracked");
                            }
                            ((ca.spottedleaf.moonrise.patches.entity_tracker.EntityTrackerEntity)entity).moonrise$setTrackedEntity(trackedEntity);
                            // Paper end - optimise entity tracker
        """);
        source.insert("head ChunkMap/removeEntity(Entity)", """
                org.spigotmc.AsyncCatcher.catchOp("entity untrack"); // Spigot
        """);
        source.insert("tail ChunkMap/removeEntity(Entity)", """
                ((ca.spottedleaf.moonrise.patches.entity_tracker.EntityTrackerEntity)entity).moonrise$setTrackedEntity(null); // Paper - optimise entity tracker
        """);
        source.insert("before ChunkMap/tick()", """
            // Paper start - optimise entity tracker
            private void newTrackerTick() {
                final ca.spottedleaf.moonrise.patches.chunk_system.level.entity.server.ServerEntityLookup entityLookup = (ca.spottedleaf.moonrise.patches.chunk_system.level.entity.server.ServerEntityLookup)((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getEntityLookup();;

                final ca.spottedleaf.moonrise.common.list.ReferenceList<net.minecraft.world.entity.Entity> trackerEntities = entityLookup.trackerEntities;
                final Entity[] trackerEntitiesRaw = trackerEntities.getRawDataUnchecked();
                for (int i = 0, len = trackerEntities.size(); i < len; ++i) {
                    final Entity entity = trackerEntitiesRaw[i];
                    final ChunkMap.TrackedEntity tracker = ((ca.spottedleaf.moonrise.patches.entity_tracker.EntityTrackerEntity)entity).moonrise$getTrackedEntity();
                    if (tracker == null) {
                        continue;
                    }
                    ((ca.spottedleaf.moonrise.patches.entity_tracker.EntityTrackerTrackedEntity)tracker).moonrise$tick(((ca.spottedleaf.moonrise.patches.chunk_system.entity.ChunkSystemEntity)entity).moonrise$getChunkData().nearbyPlayers);
                    if (((ca.spottedleaf.moonrise.patches.entity_tracker.EntityTrackerTrackedEntity)tracker).moonrise$hasPlayers()
                        || ((ca.spottedleaf.moonrise.patches.chunk_system.entity.ChunkSystemEntity)entity).moonrise$getChunkStatus().isOrAfter(FullChunkStatus.ENTITY_TICKING)) {
                        tracker.serverEntity.sendChanges();
                    }
                }
            }
            // Paper end - optimise entity tracker

        """);
        source.replace("head ChunkMap/tick()", "after ChunkMap/tick()/use serverPlayer", """
                // Paper start - optimise entity tracker
                if (true) {
                    this.newTrackerTick();
                    return;
        """);
        source.insert("after ChunkMap/tick()/block [2/8]", """
                // Paper end - optimise entity tracker
                // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/waitForLightBeforeSending(ChunkPos, int)", "tail ChunkMap/waitForLightBeforeSending(ChunkPos, int)", """
                // Paper - rewrite chunk system
        """);
        source.replace("before ChunkMap/DistanceManager", "after ChunkMap/DistanceManager/use net", """
            public class DistanceManager extends net.minecraft.server.level.DistanceManager implements ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkSystemDistanceManager { // Paper - public // Paper - rewrite chunk system
        """);
        source.insert("before ChunkMap/DistanceManager/isChunkToRemove(long)", """
                // Paper start - rewrite chunk system
                @Override
                public final ChunkMap moonrise$getChunkMap() {
                    return ChunkMap.this;
                }
                // Paper end - rewrite chunk system

        """);
        source.replace("head ChunkMap/DistanceManager/isChunkToRemove(long)/block", "tail ChunkMap/DistanceManager/isChunkToRemove(long)", """
                    throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("before ChunkMap/TrackedEntity", "head ChunkMap/TrackedEntity", """
            public class TrackedEntity implements ca.spottedleaf.moonrise.patches.entity_tracker.EntityTrackerTrackedEntity { // Paper - optimise entity tracker
        """);
        source.replace("ChunkMap/TrackedEntity/seenBy", """
                public final Set<ServerPlayerConnection> seenBy = new it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet<>(); // Paper - Perf: optimise map impl

                // Paper start - optimise entity tracker
                private long lastChunkUpdate = -1L;
                private ca.spottedleaf.moonrise.common.misc.NearbyPlayers.TrackedChunk lastTrackedChunk;

                @Override
                public final void moonrise$tick(final ca.spottedleaf.moonrise.common.misc.NearbyPlayers.TrackedChunk chunk) {
                    if (chunk == null) {
                        this.moonrise$clearPlayers();
                        return;
                    }

                    final ca.spottedleaf.moonrise.common.list.ReferenceList<ServerPlayer> players = chunk.getPlayers(ca.spottedleaf.moonrise.common.misc.NearbyPlayers.NearbyMapType.VIEW_DISTANCE);

                    if (players == null) {
                        this.moonrise$clearPlayers();
                        return;
                    }

                    final long lastChunkUpdate = this.lastChunkUpdate;
                    final long currChunkUpdate = chunk.getUpdateCount();
                    final ca.spottedleaf.moonrise.common.misc.NearbyPlayers.TrackedChunk lastTrackedChunk = this.lastTrackedChunk;
                    this.lastChunkUpdate = currChunkUpdate;
                    this.lastTrackedChunk = chunk;

                    final ServerPlayer[] playersRaw = players.getRawDataUnchecked();

                    for (int i = 0, len = players.size(); i < len; ++i) {
                        final ServerPlayer player = playersRaw[i];
                        this.updatePlayer(player);
                    }

                    if (lastChunkUpdate != currChunkUpdate || lastTrackedChunk != chunk) {
                        // need to purge any players possible not in the chunk list
                        for (final ServerPlayerConnection conn : new java.util.ArrayList<>(this.seenBy)) {
                            final ServerPlayer player = conn.getPlayer();
                            if (!players.contains(player)) {
                                this.removePlayer(player);
                            }
                        }
                    }
                }

                @Override
                public final void moonrise$removeNonTickThreadPlayers() {
                    boolean foundToRemove = false;
                    for (final ServerPlayerConnection conn : this.seenBy) {
                        if (!ca.spottedleaf.moonrise.common.util.TickThread.isTickThreadFor(conn.getPlayer())) {
                            foundToRemove = true;
                            break;
                        }
                    }

                    if (!foundToRemove) {
                        return;
                    }

                    for (final ServerPlayerConnection conn : new java.util.ArrayList<>(this.seenBy)) {
                        ServerPlayer player = conn.getPlayer();
                        if (!ca.spottedleaf.moonrise.common.util.TickThread.isTickThreadFor(player)) {
                            this.removePlayer(player);
                        }
                    }
                }

                @Override
                public final void moonrise$clearPlayers() {
                    this.lastChunkUpdate = -1;
                    this.lastTrackedChunk = null;
                    if (this.seenBy.isEmpty()) {
                        return;
                    }
                    for (final ServerPlayerConnection conn : new java.util.ArrayList<>(this.seenBy)) {
                        ServerPlayer player = conn.getPlayer();
                        this.removePlayer(player);
                    }
                }

                @Override
                public final boolean moonrise$hasPlayers() {
                    return !this.seenBy.isEmpty();
                }
                // Paper end - optimise entity tracker
        """);
        source.replace("head ChunkMap/TrackedEntity/<init>(Entity, int, int, boolean)", "after ChunkMap/TrackedEntity/<init>(Entity, int, int, boolean)/access this", """
                    this.serverEntity = new ServerEntity(ChunkMap.this.level, entity, updateInterval, trackDelta, this::broadcast, this.seenBy); // CraftBukkit
        """);
        source.insert("head ChunkMap/TrackedEntity/removePlayer(ServerPlayer)", """
                    org.spigotmc.AsyncCatcher.catchOp("player tracker clear"); // Spigot
        """);
        source.insert("head ChunkMap/TrackedEntity/updatePlayer(ServerPlayer)", """
                    org.spigotmc.AsyncCatcher.catchOp("player tracker update"); // Spigot
        """);
        source.replace("ChunkMap/TrackedEntity/updatePlayer(ServerPlayer)/vec3", """
                        // Paper start - remove allocation of Vec3D here
                        // Vec3 vec3 = player.position().subtract(this.entity.position());
                        double vec3_dx = player.getX() - this.entity.getX();
                        double vec3_dz = player.getZ() - this.entity.getZ();
                        // Paper end - remove allocation of Vec3D here
        """);
        source.replace("ChunkMap/TrackedEntity/updatePlayer(ServerPlayer)/d1", """
                        double d1 = vec3_dx * vec3_dx + vec3_dz * vec3_dz; // Paper
        """);
        source.replace("ChunkMap/TrackedEntity/updatePlayer(ServerPlayer)/flag", """
                        // Paper start - Configurable entity tracking range by Y
                        boolean flag = d1 <= d2;
                        if (flag && level.paperConfig().entities.trackingRangeY.enabled) {
                            double rangeY = level.paperConfig().entities.trackingRangeY.get(this.entity, -1);
                            if (rangeY != -1) {
                                double vec3_dy = player.getY() - this.entity.getY();
                                flag = vec3_dy * vec3_dy <= rangeY * rangeY;
                            }
                        }
                        flag = flag && this.entity.broadcastToPlayer(player) && ChunkMap.this.isChunkTracked(player, this.entity.chunkPosition().x, this.entity.chunkPosition().z);
                        // Paper end - Configurable entity tracking range by Y
                        // CraftBukkit start - respect vanish API
                        if (flag && !player.getBukkitEntity().canSee(this.entity.getBukkitEntity())) { // Paper - only consider hits
                            flag = false;
                        }
                        // CraftBukkit end
        """);
        source.insert("before ChunkMap/TrackedEntity/updatePlayer(ServerPlayer)/call addPairing", """
                                // Paper start - entity tracking events
                                if (io.papermc.paper.event.player.PlayerTrackEntityEvent.getHandlerList().getRegisteredListeners().length == 0 || new io.papermc.paper.event.player.PlayerTrackEntityEvent(player.getBukkitEntity(), this.entity.getBukkitEntity()).callEvent()) {
        """);
        source.insert("after ChunkMap/TrackedEntity/updatePlayer(ServerPlayer)/call addPairing", """
                                }
                                // Paper end - entity tracking events
                                this.serverEntity.onPlayerAdd(); // Paper - fix desync when a player is added to the tracker
        """);
        source.replace("head ChunkMap/TrackedEntity/getEffectiveRange()", "after ChunkMap/TrackedEntity/getEffectiveRange()/i", """
                    // Paper start - optimise entity tracker
                    final Entity entity = this.entity;
                    int range = this.range;
        """);
        source.replace("before ChunkMap/TrackedEntity/getEffectiveRange()/entity", "after ChunkMap/TrackedEntity/getEffectiveRange()/if", """
                    if (entity.getPassengers() == ImmutableList.<Entity>of()) {
                        return this.scaledRange(range);
                    }

                    // note: we change to List
                    final List<Entity> passengers = (List<Entity>)entity.getIndirectPassengers();
                    for (int i = 0, len = passengers.size(); i < len; ++i) {
                        final Entity passenger = passengers.get(i);
                        // note: max should be branchless
                        range = Math.max(range, ca.spottedleaf.moonrise.common.PlatformHooks.get().modifyEntityTrackingRange(passenger, passenger.getType().clientTrackingRange() << 4));
        """);
        source.replace("before ChunkMap/TrackedEntity/getEffectiveRange()/return", "tail ChunkMap/TrackedEntity/getEffectiveRange()", """
                    return this.scaledRange(range);
                    // Paper end - optimise entity tracker
        """);
    }
}
