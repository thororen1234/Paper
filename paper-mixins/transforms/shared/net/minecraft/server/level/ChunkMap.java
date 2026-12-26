package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkMap implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ChunkMap/updatingChunkMap", "after ChunkMap/new ArrayList<>", "    // Paper - rewrite chunk system\n");
        source.replace("before ChunkMap/worldgenTaskDispatcher", "after ChunkMap/lightTaskDispatcher", "    // Paper - rewrite chunk system\n");
        source.replace("before ChunkMap/nextChunkSaveTime", "after ChunkMap/activeChunkWrites", "    // Paper - rewrite chunk system\n");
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
        """);
        if (source.version().equals("26.3")) {
            source.replace("ChunkMap/<init>(ServerLevel, LevelStorageSource.LevelStorageAccess, DataFixer, StructureTemplateManager, Executor, BlockableEventLoop<Runnable>, LightChunkGetter, ChunkGenerator, ChunkStatusUpdateListener, TicketStorage, int, boolean)/instance_of", """
                    // CraftBukkit start - SPIGOT-7051: It's a rigged game! Use delegate for random state creation, otherwise it is not so random.
                    ChunkGenerator randomGenerator = generator;
                    if (randomGenerator instanceof org.bukkit.craftbukkit.generator.CustomChunkGenerator customChunkGenerator) {
                        randomGenerator = customChunkGenerator.getDelegate();
                    }
                    if (randomGenerator instanceof NoiseBasedChunkGenerator noiseGenerator) {
                        // CraftBukkit end
            """);
            source.replace("ChunkMap/<init>(ServerLevel, LevelStorageSource.LevelStorageAccess, DataFixer, StructureTemplateManager, Executor, BlockableEventLoop<Runnable>, LightChunkGetter, ChunkGenerator, ChunkStatusUpdateListener, TicketStorage, int, boolean)/call createState", """
                    this.chunkGeneratorState = generator.createState(registryAccess.lookupOrThrow(Registries.STRUCTURE_SET), this.randomState, levelSeed, level.spigotConfig); // Spigot
            """);
        } else {
            source.replace("before ChunkMap/<init>(ServerLevel, LevelStorageSource.LevelStorageAccess, DataFixer, StructureTemplateManager, Executor, BlockableEventLoop<Runnable>, LightChunkGetter, ChunkGenerator, ChunkStatusUpdateListener, TicketStorage, int, boolean)/call createForGenerator", "after ChunkMap/<init>(ServerLevel, LevelStorageSource.LevelStorageAccess, DataFixer, StructureTemplateManager, Executor, BlockableEventLoop<Runnable>, LightChunkGetter, ChunkGenerator, ChunkStatusUpdateListener, TicketStorage, int, boolean)/call createState", """
                    // CraftBukkit start - SPIGOT-7051: It's a rigged game! Use delegate for random state creation, otherwise it is not so random.
                    ChunkGenerator randomGenerator = generator;
                    if (randomGenerator instanceof org.bukkit.craftbukkit.generator.CustomChunkGenerator customChunkGenerator) {
                        randomGenerator = customChunkGenerator.getDelegate();
                    }
                    // CraftBukkit end
                    this.randomState = RandomState.createForGenerator(registryAccess.lookupOrThrow(Registries.NOISE), levelSeed, randomGenerator, level); // Paper - TODO - snapshot
                    this.chunkGeneratorState = generator.createState(registryAccess.lookupOrThrow(Registries.STRUCTURE_SET), this.randomState, levelSeed, level.paperConfig()); // Spigot
            """);
        }
        source.replace("before ChunkMap/<init>(ServerLevel, LevelStorageSource.LevelStorageAccess, DataFixer, StructureTemplateManager, Executor, BlockableEventLoop<Runnable>, LightChunkGetter, ChunkGenerator, ChunkStatusUpdateListener, TicketStorage, int, boolean)/use worldgen", "after ChunkMap/<init>(ServerLevel, LevelStorageSource.LevelStorageAccess, DataFixer, StructureTemplateManager, Executor, BlockableEventLoop<Runnable>, LightChunkGetter, ChunkGenerator, ChunkStatusUpdateListener, TicketStorage, int, boolean)/call hasSkyLight", """
                //this.worldgenTaskDispatcher = new ChunkTaskDispatcher(worldgen, executor); // Paper - rewrite chunk system
                //this.lightTaskDispatcher = new ChunkTaskDispatcher(light, executor); // Paper - rewrite chunk system
                this.lightEngine = new ThreadedLevelLightEngine(chunkGetter, this, this.level.dimensionType().hasSkyLight(), light, null); // Paper - rewrite chunk system
        """);
        source.replace("ChunkMap/<init>(ServerLevel, LevelStorageSource.LevelStorageAccess, DataFixer, StructureTemplateManager, Executor, BlockableEventLoop<Runnable>, LightChunkGetter, ChunkGenerator, ChunkStatusUpdateListener, TicketStorage, int, boolean)/member_reference", """
                this.worldGenContext = new WorldGenContext(level, generator, structureManager, this.lightEngine, null, this::setChunkUnsaved); // Paper - rewrite chunk system
        """);
        if (source.version().equals("26.3")) {
            source.replace("ChunkMap/setChunkUnsaved(ChunkPos)/call add", """
                    // Paper - rewrite chunk system
                }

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
            """);
            source.insert("before ChunkMap/generator()", """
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
        } else {
            source.replace("ChunkMap/setChunkUnsaved(ChunkPos)/call add", "        // Paper - rewrite chunk system\n");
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
        }
        source.replace("ChunkMap/isChunkTracked(ServerPlayer, int, int)/call pack", """
                return ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getPlayerChunkLoader().isChunkSent(player, chunkX, chunkZ); // Paper - rewrite chunk system
        """);
        source.replace("after ChunkMap/isChunkOnTrackedBorder(ServerPlayer, int, int)/player", "tail ChunkMap/isChunkOnTrackedBorder(ServerPlayer, int, int)", """
                return ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getPlayerChunkLoader().isChunkSent(player, chunkX, chunkZ, true); // Paper - rewrite chunk system
        """);
        source.replace("ChunkMap/getUpdatingChunkIfPresent(long)/call get", """
                // Paper start - rewrite chunk system
                final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder holder = ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(key);
                return holder == null ? null : holder.vanillaChunkHolder;
                // Paper end - rewrite chunk system
        """);
        source.replace("ChunkMap/getVisibleChunkIfPresent(long)/call get", """
                // Paper start - rewrite chunk system
                final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder holder = ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(key);
                return holder == null ? null : holder.vanillaChunkHolder;
                // Paper end - rewrite chunk system
        """);
        source.replace("ChunkMap/getChunkQueueLevel(long)/lambda_expression", "        throw new UnsupportedOperationException(); // Paper - rewrite chunk system\n");
        source.replace("before ChunkMap/getChunkRangeFuture(ChunkHolder, int, IntFunction<ChunkStatus>)/equal_to [1/4]", "tail ChunkMap/getChunkRangeFuture(ChunkHolder, int, IntFunction<ChunkStatus>)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("ChunkMap/debugFuturesAndCreateReportedException(IllegalStateException, String)/access updatingChunkMap", """
                ca.spottedleaf.moonrise.common.PlatformHooks.get().getUpdatingChunkHolders(this.level).forEach(addToDebug); // Paper
        """);
        source.replace("ChunkMap/debugFuturesAndCreateReportedException(IllegalStateException, String)/access visibleChunkMap", """
                ca.spottedleaf.moonrise.common.PlatformHooks.get().getVisibleChunkHolders(this.level).forEach(addToDebug); // Paper
        """);
        source.replace("ChunkMap/prepareEntityTickingChunk(ChunkHolder)/call thenApply", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("before ChunkMap/updateChunkScheduling(long, int, ChunkHolder, int)/use oldLevel", "tail ChunkMap/updateChunkScheduling(long, int, ChunkHolder, int)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("before ChunkMap/onLevelChange(ChunkPos, IntSupplier, int, IntConsumer)/access worldgenTaskDispatcher", "after ChunkMap/onLevelChange(ChunkPos, IntSupplier, int, IntConsumer)/access lightTaskDispatcher", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("ChunkMap/close()/try", "        throw new UnsupportedOperationException(\"Use ServerChunkCache#close\"); // Paper - rewrite chunk system\n");
        source.replace("ChunkMap/saveAllChunks(boolean)/if", """
                // Paper start - rewrite chunk system
                ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getChunkTaskScheduler().chunkHolderManager.saveAllChunks(
                    flushStorage, false, false, false
                );
                // Paper end - rewrite chunk system
        """);
        source.replace("ChunkMap/hasWork()/return", "        throw new UnsupportedOperationException(); // Paper - rewrite chunk system\n");
        source.replace("before ChunkMap/processUnloads(BooleanSupplier)/call hasNext", "after ChunkMap/processUnloads(BooleanSupplier)/call saveChunksEagerly", """
                ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getChunkTaskScheduler().chunkHolderManager.processUnloads(); // Paper - rewrite chunk system
                ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getChunkTaskScheduler().chunkHolderManager.autoSave(); // Paper - rewrite chunk system
        """);
        source.replace("before ChunkMap/saveChunksEagerly(BooleanSupplier)/call getMillis", "after ChunkMap/saveChunksEagerly(BooleanSupplier)/while_loop", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("before ChunkMap/scheduleUnload(long, ChunkHolder)/saveSyncFuture", "after ChunkMap/scheduleUnload(long, ChunkHolder)/call whenComplete", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("before ChunkMap/promoteChunkMap()/logical_complement", "tail ChunkMap/promoteChunkMap()", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("before ChunkMap/scheduleChunkLoad(ChunkPos)/call map", "after ChunkMap/scheduleChunkLoad(ChunkPos)/call exceptionallyAsync", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("before ChunkMap/acquireGeneration(long)/call get", "after ChunkMap/acquireGeneration(long)/return", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("ChunkMap/releaseGeneration(GenerationChunkHolder)/call decreaseGenerationRefCount", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("before ChunkMap/applyStep(GenerationChunkHolder, ChunkStep, StaticCache2D<GenerationChunkHolder>)/call getPos", "after ChunkMap/applyStep(GenerationChunkHolder, ChunkStep, StaticCache2D<GenerationChunkHolder>)/try", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("before ChunkMap/scheduleGenerationTask(ChunkStatus, ChunkPos)/call create", "after ChunkMap/scheduleGenerationTask(ChunkStatus, ChunkPos)/return", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("before ChunkMap/runGenerationTask(ChunkGenerationTask)/call getCenter", "after ChunkMap/runGenerationTask(ChunkGenerationTask)/call pack", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("before ChunkMap/runGenerationTasks()/call forEach", "after ChunkMap/runGenerationTasks()/call clear", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("before ChunkMap/prepareTickingChunk(ChunkHolder)/call getChunkRangeFuture", "after ChunkMap/prepareTickingChunk(ChunkHolder)/call map", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("before ChunkMap/onChunkReadyToSend(ChunkHolder, LevelChunk)/call getPos", "after ChunkMap/onChunkReadyToSend(ChunkHolder, LevelChunk)/call registerChunk", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("ChunkMap/prepareAccessibleChunk(ChunkHolder)/call thenApply", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("before ChunkMap/allChunksWithAtLeastStatus(ChunkStatus)/call byStatus", "after ChunkMap/allChunksWithAtLeastStatus(ChunkStatus)/call filter", """
                // Paper start - rewrite chunk system
                final int i = ChunkLevel.byStatus(status);
                return ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getChunkTaskScheduler().chunkHolderManager
                    .getOldChunkHolders()
                    .stream()
                    .filter(holder -> holder.getTicketLevel() <= i);
                // Paper end - rewrite chunk system
        """);
        source.replace("ChunkMap/saveChunkIfNeeded(ChunkHolder, long)/if [1/5]", "        throw new UnsupportedOperationException(); // Paper - rewrite chunk system\n");
        source.replace("before ChunkMap/save(ChunkAccess)/call flush", "after ChunkMap/save(ChunkAccess)/try", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        if (source.version().equals("26.3")) {
            source.replace("before ChunkMap/isExistingChunkFull(ChunkPos)/call get", "after ChunkMap/isExistingChunkFull(ChunkPos)/call markPosition", """
                    throw new UnsupportedOperationException(); // Paper - rewrite chunk system
            """);
            source.replace("before ChunkMap/setServerViewDistance(int)/call clamp", "after ChunkMap/setServerViewDistance(int)/enhanced_for_loop", """
                    // Paper start - rewrite chunk system
                    final int clamped = Mth.clamp(newViewDistance, 2, ca.spottedleaf.moonrise.common.util.MoonriseConstants.MAX_VIEW_DISTANCE);
                    if (clamped == this.serverViewDistance) {
                        return;
            """);
        } else {
            source.replace("before ChunkMap/isExistingChunkFull(ChunkPos)/call get", "after ChunkMap/isExistingChunkFull(ChunkPos)/access LEVELCHUNK", """
                    throw new UnsupportedOperationException(); // Paper - rewrite chunk system
            """);
            source.replace("before ChunkMap/setServerViewDistance(int)/call clamp", "after ChunkMap/setServerViewDistance(int)/enhanced_for_loop", """
                    // Paper start - rewrite chunk system
                    final int clamped = Math.clamp(newViewDistance, 2, ca.spottedleaf.moonrise.common.util.MoonriseConstants.MAX_VIEW_DISTANCE);
                    if (clamped == this.serverViewDistance) {
                        return;
            """);
        }
        source.insert("after ChunkMap/setServerViewDistance(int)/if", """

                this.serverViewDistance = clamped;
                ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getPlayerChunkLoader().setLoadDistance(this.serverViewDistance + 1);
                // Paper end - rewrite chunk system
        """);
        source.replace("ChunkMap/getPlayerViewDistance(ServerPlayer)/call clamp", """
                return ca.spottedleaf.moonrise.common.PlatformHooks.get().getSendViewDistance(player); // Paper - rewrite chunk system
        """);
        source.replace("before ChunkMap/markChunkPendingToSend(ServerPlayer, ChunkPos)/call pack", "after ChunkMap/markChunkPendingToSend(ServerPlayer, ChunkPos)/if", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("ChunkMap/markChunkPendingToSend(ServerPlayer, LevelChunk)/call markChunkPendingToSend", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        if (source.version().equals("26.3")) {
            source.replace("ChunkMap/dropChunk(ServerPlayer, ChunkPos)/call dropChunk", """
                    // Paper - rewrite chunk system
                }

                // Paper start - rewrite chunk system
                @Override
                public CompletableFuture<Optional<CompoundTag>> read(final ChunkPos pos) {
                    final CompletableFuture<Optional<CompoundTag>> ret = new CompletableFuture<>();

                    ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO.loadDataAsync(
                        this.level, pos.x(), pos.z(), ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO.RegionFileType.CHUNK_DATA,
                        (final CompoundTag data, final Throwable thr) -> {
                            if (thr != null) {
                                ret.completeExceptionally(thr);
                            } else {
                                ret.complete(Optional.ofNullable(data));
                            }
                        }, false
                    );

                    return ret;
            """);
            source.insert("before ChunkMap/getChunkToSend(long)", """
                @Override
                public CompletableFuture<Void> write(final ChunkPos pos, final java.util.function.Supplier<CompoundTag> tag) {
                    ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO.scheduleSave(
                        this.level, pos.x(), pos.z(), tag.get(),
                        ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO.RegionFileType.CHUNK_DATA
                    );
                    return null;
                }

                @Override
                public CompletableFuture<Void> synchronize(final boolean flush) {
                    try {
                        ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO.flush(this.level);
                        if (flush) {
                            ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO.flushRegionStorages(this.level);
                        }
                        return CompletableFuture.completedFuture(null);
                    } catch (final Exception ex) {
                        return CompletableFuture.failedFuture(ex);
                    }
                }
                // Paper end - rewrite chunk system

            """);
        } else {
            source.replace("ChunkMap/dropChunk(ServerPlayer, ChunkPos)/call dropChunk", """
                    // Paper - rewrite chunk system
                }

                // Paper start - rewrite chunk system
                @Override
                public CompletableFuture<Optional<CompoundTag>> read(final ChunkPos pos) {
                    final CompletableFuture<Optional<CompoundTag>> ret = new CompletableFuture<>();

                    ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO.loadDataAsync(
                        this.level, pos.x(), pos.z(), ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO.RegionFileType.CHUNK_DATA,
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
                public CompletableFuture<Void> write(final ChunkPos pos, final java.util.function.Supplier<CompoundTag> tag) {
                    ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO.scheduleSave(
                        this.level, pos.x(), pos.z(), tag.get(),
                        ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO.RegionFileType.CHUNK_DATA
                    );
                    return null;
                }

                @Override
                public CompletableFuture<Void> synchronize(final boolean flush) {
                    try {
                        ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO.flush(this.level);
                        if (flush) {
                            ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO.flushRegionStorages(this.level);
                        }
                        return CompletableFuture.completedFuture(null);
                    } catch (final Exception ex) {
                        return CompletableFuture.failedFuture(ex);
                    }
            """);
            source.insert("after ChunkMap/dropChunk(ServerPlayer, ChunkPos)", "    // Paper end - rewrite chunk system\n");
        }
        source.replace("ChunkMap/size()/call size", """
                return ca.spottedleaf.moonrise.common.PlatformHooks.get().getVisibleChunkHolderCount(this.level); // Paper
        """);
        source.replace("before ChunkMap/dumpChunks(Writer)/call long2ObjectEntrySet", "after ChunkMap/dumpChunks(Writer)/call getValue", """
                for (ChunkHolder entry : ca.spottedleaf.moonrise.common.PlatformHooks.get().getVisibleChunkHolders(this.level)) { // Paper - Moonrise
                    long posKey = entry.pos.pack(); // Paper - Moonrise
                    ChunkPos pos = entry.pos; // Paper - Moonrise
                    ChunkHolder holder = entry; // Paper - Moonrise
        """);
        source.replace("ChunkMap/upgradeChunkTag(CompoundTag)/tag", """
            public CompoundTag upgradeChunkTag(final CompoundTag tag) { // Paper - rewrite chunk system - public
        """);
        source.replace("ChunkMap/upgradeChunkTag(CompoundTag)/call dimension", """
                    getChunkDataFixContextTag(this.level.dimension(), this.generator().getTypeNameForDataFixer(), this.level.getTypeKey()), // Paper - pass level stem
        """);
        source.replace("ChunkMap/getChunkDataFixContextTag(ResourceKey<Level>, Optional<Identifier>)/dimension", """
            public static CompoundTag getChunkDataFixContextTag(final ResourceKey<Level> dimension, final Optional<Identifier> generatorIdentifier, final ResourceKey<net.minecraft.world.level.dimension.LevelStem> stemKey) { // Paper - pass level stem
        """);
        source.replace("ChunkMap/getChunkDataFixContextTag(ResourceKey<Level>, Optional<Identifier>)/call identifier", """
                contextTag.putString("dimension", stemKey.identifier().toString()); // Paper - pass level stem as dimension instead of passed dimension to run datafixers for non minecraft worlds.
                contextTag.putString("level_identifier", dimension.identifier().toString()); // Paper - store dimension key for later lookup if needed.
        """);
        source.insert("before ChunkMap/collectSpawningChunks(List<LevelChunk>)", """
            // Paper start - optimise chunk tick iteration
            private boolean isChunkNearPlayer(final ChunkMap chunkMap, final ChunkPos chunkPos, final LevelChunk levelChunk) {
                final ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkData chunkData = ((ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkSystemLevelChunk)levelChunk).moonrise$getChunkHolder().holderData;
                final ca.spottedleaf.moonrise.common.misc.NearbyPlayers.TrackedChunk nearbyPlayers = chunkData.nearbyPlayers;
                if (nearbyPlayers == null) {
                    return false;
                }

                // Note: cannot use narrow on Paper due to custom spawn range

                final ca.spottedleaf.moonrise.common.list.ReferenceList<ServerPlayer> players = nearbyPlayers.getPlayers(ca.spottedleaf.moonrise.common.misc.NearbyPlayers.NearbyMapType.SPAWN_RANGE);

                if (players == null) {
                    return false;
                }

                final ServerPlayer[] raw = players.getRawDataUnchecked();
                final int len = players.size();

                Objects.checkFromIndexSize(0, len, raw.length);
                for (int i = 0; i < len; ++i) {
                    // Paper start - PlayerNaturallySpawnCreaturesEvent
                    com.destroystokyo.paper.event.entity.PlayerNaturallySpawnCreaturesEvent event = raw[i].playerNaturallySpawnedEvent;
                    if (event == null || event.isCancelled()) {
                        continue;
                    }
                    double blockRange = (double) ((event.getSpawnRadius() << 4) * (event.getSpawnRadius() << 4));
                    if (chunkMap.playerIsCloseEnoughForSpawning(raw[i], chunkPos, blockRange)) {
                        // Paper end - PlayerNaturallySpawnCreaturesEvent
                        return true;
                    }
                }

                return false;
            }
            // Paper end - optimise chunk tick iteration

        """);
        source.replace("ChunkMap/collectSpawningChunks(List<LevelChunk>)/call getSpawnCandidateChunks", """
                // Paper start - optimise chunk tick iteration
                final ca.spottedleaf.moonrise.common.list.ReferenceList<net.minecraft.world.level.chunk.LevelChunk> tickingChunks = ((ca.spottedleaf.moonrise.patches.chunk_tick_iteration.ChunkTickServerLevel)this.level).moonrise$getPlayerTickingChunks();
        """);
        source.replace("before ChunkMap/collectSpawningChunks(List<LevelChunk>)/call hasNext", "after ChunkMap/collectSpawningChunks(List<LevelChunk>)/if [2/2]", """
                final LevelChunk[] raw = tickingChunks.getRawDataUnchecked();
                final int size = tickingChunks.size();

                Objects.checkFromToIndex(0, size, raw.length);
                for (int i = 0; i < size; ++i) {
                    final LevelChunk levelChunk = raw[i];

                    if (!this.isChunkNearPlayer((ChunkMap)(Object)this, levelChunk.getPos(), levelChunk)) {
                        continue;
        """);
        source.insert("after ChunkMap/collectSpawningChunks(List<LevelChunk>)/if [1/2]", """

                    output.add(levelChunk);
        """);
        source.insert("after ChunkMap/collectSpawningChunks(List<LevelChunk>)/while_loop", "        // Paper end - optimise chunk tick iteration\n");
        source.replace("ChunkMap/forEachBlockTickingChunk(Consumer<LevelChunk>)/call get", """
                    ChunkHolder holder = this.getVisibleChunkIfPresent(chunkPos); // Paper - rewrite chunk system
        """);
        source.replace("before ChunkMap/anyPlayerCloseEnoughForSpawning(ChunkPos)/call pack", "after ChunkMap/anyPlayerCloseEnoughForSpawning(ChunkPos)/call toBoolean", """
                // Spigot start
                return this.anyPlayerCloseEnoughForSpawning(pos, false);
            }

            boolean anyPlayerCloseEnoughForSpawning(final ChunkPos pos, boolean reducedRange) {
                // Paper - chunk tick iteration optimisation - cannot use narrow check due to custom range
                return this.anyPlayerCloseEnoughForSpawningInternal(pos, reducedRange); // Paper - chunk tick iteration optimisation
                // Spigot end
        """);
        source.replace("before ChunkMap/anyPlayerCloseEnoughForSpawningInternal(ChunkPos)/call getAllPlayers", "after ChunkMap/anyPlayerCloseEnoughForSpawningInternal(ChunkPos)/call playerIsCloseEnoughForSpawning", """
                // Spigot start
                return this.anyPlayerCloseEnoughForSpawningInternal(pos, false);
            }

            private boolean anyPlayerCloseEnoughForSpawningInternal(final ChunkPos pos, final boolean reducedRange) {
                double blockRange; // Paper - use from event
                // Spigot end
                // Paper start - chunk tick iteration optimisation
                final ca.spottedleaf.moonrise.common.list.ReferenceList<ServerPlayer> players = ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getNearbyPlayers().getPlayers(
                    pos, ca.spottedleaf.moonrise.common.misc.NearbyPlayers.NearbyMapType.SPAWN_RANGE
                );
                if (players == null) {
                    return false;
                }

                final ServerPlayer[] raw = players.getRawDataUnchecked();
                final int len = players.size();

                Objects.checkFromIndexSize(0, len, raw.length);
                for (int i = 0; i < len; ++i) {
                    final ServerPlayer player = raw[i];
                    // Paper start - PlayerNaturallySpawnCreaturesEvent
                    com.destroystokyo.paper.event.entity.PlayerNaturallySpawnCreaturesEvent event;
                    blockRange = 16384.0;
                    if (reducedRange) {
                        event = player.playerNaturallySpawnedEvent;
                        if (event == null || event.isCancelled()) continue;
                        blockRange = (double) ((event.getSpawnRadius() << 4) * (event.getSpawnRadius() << 4));
                    }
                    if (this.playerIsCloseEnoughForSpawning(player, pos, blockRange)) {
                        // Paper end - PlayerNaturallySpawnCreaturesEvent
        """);
        source.insert("tail ChunkMap/anyPlayerCloseEnoughForSpawningInternal(ChunkPos)", "        // Paper end - chunk tick iteration optimisation\n");
        source.replace("before ChunkMap/getPlayersCloseForSpawning(ChunkPos)/call pack", "after ChunkMap/getPlayersCloseForSpawning(ChunkPos)/call of", """
                // Paper start - chunk tick iteration optimisation
                final ca.spottedleaf.moonrise.common.list.ReferenceList<ServerPlayer> players = ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getNearbyPlayers().getPlayers(
                    pos, ca.spottedleaf.moonrise.common.misc.NearbyPlayers.NearbyMapType.SPAWN_RANGE
                );
                if (players == null) {
                    return new ArrayList<>();
        """);
        source.replace("ChunkMap/getPlayersCloseForSpawning(ChunkPos)/call builder", "        List<ServerPlayer> ret = null;\n");
        source.replace("before ChunkMap/getPlayersCloseForSpawning(ChunkPos)/call getAllPlayers", "after ChunkMap/getPlayersCloseForSpawning(ChunkPos)/call add", """
                final ServerPlayer[] raw = players.getRawDataUnchecked();
                final int len = players.size();

                Objects.checkFromIndexSize(0, len, raw.length);
                for (int i = 0; i < len; ++i) {
                    final ServerPlayer player = raw[i];
                    if (this.playerIsCloseEnoughForSpawning(player, pos, 16384.0D)) { // Spigot
                        if (ret == null) {
                            ret = new ArrayList<>(len - i);
                            ret.add(player);
                        } else {
                            ret.add(player);
                        }
        """);
        source.replace("ChunkMap/getPlayersCloseForSpawning(ChunkPos)/call build", """
                return ret == null ? new ArrayList<>() : ret;
                // Paper end - chunk tick iteration optimisation
        """);
        source.replace("ChunkMap/playerIsCloseEnoughForSpawning(ServerPlayer, ChunkPos)/pos", """
            public boolean playerIsCloseEnoughForSpawning(final ServerPlayer player, final ChunkPos pos, final double range) { // Spigot // Paper - chunk tick iteration optimisation - public
        """);
        source.replace("ChunkMap/playerIsCloseEnoughForSpawning(ServerPlayer, ChunkPos)/less_than", "        return distanceToChunk < range; // Spigot\n");
        source.insert("after ChunkMap/updatePlayerStatus(ServerPlayer, boolean)/call of", """
                        ((ca.spottedleaf.moonrise.patches.chunk_tick_iteration.ChunkTickDistanceManager)this.distanceManager).moonrise$addPlayer(player, SectionPos.of(player)); // Paper - chunk tick iteration optimisation
        """);
        source.replace("ChunkMap/updatePlayerStatus(ServerPlayer, boolean)/call updateChunkTracking", """
                    ca.spottedleaf.moonrise.common.PlatformHooks.get().addPlayerToDistanceMaps(this.level, player); // Paper - rewrite chunk system
        """);
        source.insert("after ChunkMap/updatePlayerStatus(ServerPlayer, boolean)/use lastPos", """
                        ((ca.spottedleaf.moonrise.patches.chunk_tick_iteration.ChunkTickDistanceManager)this.distanceManager).moonrise$removePlayer(player, SectionPos.of(player)); // Paper - chunk tick iteration optimisation
        """);
        source.replace("ChunkMap/updatePlayerStatus(ServerPlayer, boolean)/call applyChunkTrackingView", """
                    ca.spottedleaf.moonrise.common.PlatformHooks.get().removePlayerFromDistanceMaps(this.level, player); // Paper - rewrite chunk system
        """);
        source.replace("ChunkMap/move(ServerPlayer)/enhanced_for_loop", "        // Paper - optimise entity tracker\n");
        source.insert("after ChunkMap/move(ServerPlayer)/call updatePlayerPos", """
                    ((ca.spottedleaf.moonrise.patches.chunk_tick_iteration.ChunkTickDistanceManager)this.distanceManager).moonrise$updatePlayer(player, oldSection, newSection, wasIgnored, ignored); // Paper - chunk tick iteration optimisation
        """);
        source.replace("ChunkMap/move(ServerPlayer)/call updateChunkTracking", "            // Paper - rewrite chunk system\n");
        source.insert("tail ChunkMap/move(ServerPlayer)", """
                ca.spottedleaf.moonrise.common.PlatformHooks.get().updateMaps(this.level, player); // Paper - rewrite chunk system
        """);
        source.replace("before ChunkMap/updateChunkTracking(ServerPlayer)/call chunkPosition", "after ChunkMap/updateChunkTracking(ServerPlayer)/if", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("ChunkMap/applyChunkTrackingView(ServerPlayer, ChunkTrackingView)/if [1/2]", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("before ChunkMap/getPlayers(ChunkPos, boolean)/call getAllPlayers", "after ChunkMap/getPlayers(ChunkPos, boolean)/if", """
                // Paper start - rewrite chunk system
                final ChunkHolder holder = this.getVisibleChunkIfPresent(pos.pack());
                if (holder == null) {
                    return new ArrayList<>();
                } else {
                    return ((ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkSystemChunkHolder)holder).moonrise$getPlayers(borderOnly);
        """);
        source.replace("after ChunkMap/getPlayers(ChunkPos, boolean)/enhanced_for_loop", "after ChunkMap/getPlayers(ChunkPos, boolean)/call build", """
                // Paper end - rewrite chunk system
        """);
        source.insert("before ChunkMap/addEntity(Entity)/logical_complement", """
                org.spigotmc.AsyncCatcher.catchOp("entity track"); // Spigot
                // Paper start - ignore and warn about illegal addEntity calls instead of crashing server
                if (!entity.valid || entity.level() != this.level || this.entityMap.containsKey(entity.getId())) {
                    LOGGER.error("Illegal ChunkMap::addEntity for world " + io.papermc.paper.util.MCUtil.getLevelName(this.level)
                        + ": " + entity  + (this.entityMap.containsKey(entity.getId()) ? " ALREADY CONTAINED (This would have crashed your server)" : ""), new Throwable());
                    return;
                }
                // Paper end - ignore and warn about illegal addEntity calls instead of crashing server
                if (entity instanceof ServerPlayer && ((ServerPlayer) entity).suppressTrackerForLogin) return; // Paper - Fire PlayerJoinEvent when Player is actually ready; Delay adding to tracker until after list packets
        """);
        source.insert("after ChunkMap/addEntity(Entity)/call clientTrackingRange", """
                    range = org.spigotmc.TrackingRange.getEntityTrackingRange(entity, range); // Spigot
        """);
        source.insert("before ChunkMap/addEntity(Entity)/call players", """
                        // Paper start - optimise entity tracker
                        if (((ca.spottedleaf.moonrise.patches.entity_tracker.EntityTrackerEntity)entity).moonrise$getTrackedEntity() != null) {
                            throw new IllegalStateException("Entity is already tracked");
                        }
                        ((ca.spottedleaf.moonrise.patches.entity_tracker.EntityTrackerEntity)entity).moonrise$setTrackedEntity(trackedEntity);
                        // note: the tick loop is OK when adding entities
                        this.trackerEntities.add(entity);
                        // Paper end - optimise entity tracker
        """);
        source.insert("before ChunkMap/removeEntity(Entity)/player", "        org.spigotmc.AsyncCatcher.catchOp(\"entity untrack\"); // Spigot\n");
        source.insert("tail ChunkMap/removeEntity(Entity)", """
                // Paper start - optimise entity tracker
                ((ca.spottedleaf.moonrise.patches.entity_tracker.EntityTrackerEntity)entity).moonrise$setTrackedEntity(null);
                this.checkIteratingTrackerEntities();
                this.trackerEntities.remove(entity);
                // Paper end - optimise entity tracker
        """);
        if (source.version().equals("26.3")) {
            source.insert("before ChunkMap/tick()", """
                // Paper start - rewrite chunk system
                @Override
                public net.minecraft.world.level.chunk.storage.ChunkScanAccess chunkScanner() {
                    return (chunkPos, streamTagVisitor) -> {
                        final CompletableFuture<Void> ret = new CompletableFuture<>();

                        ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO.loadDataAsync(
                            ChunkMap.this.level, chunkPos.x(), chunkPos.z(), ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO.RegionFileType.CHUNK_DATA,
                            (java.util.function.BiConsumer<net.minecraft.nbt.CompoundTag, Throwable> & ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO.NoCopyNBTData) (final CompoundTag data, final Throwable thr) -> {
                                if (thr != null) {
                                    ret.completeExceptionally(thr);
                                    return;
                                }

                                if (data == null) {
                                    ret.complete(null);
                                    return;
                                }

                                try {
                                    data.acceptAsRoot(streamTagVisitor);

                                    ret.complete(null);
                                } catch (final Throwable thr2) {
                                    ret.completeExceptionally(thr2);
                                    LOGGER.error("Error while scanning chunk " + chunkPos + " in world '" + ca.spottedleaf.moonrise.common.util.WorldUtil.getWorldName(ChunkMap.this.level) + "':", thr2);
                                }
                            }, false
                        );

                        return ret;
                    };
                }
                // Paper end - rewrite chunk system
                // Paper start - optimise entity tracker
                private static final Entity[] EMPTY_ENTITY_ARRAY = new Entity[0];
                private ca.spottedleaf.moonrise.common.list.ReferenceList<net.minecraft.world.entity.Entity> trackerEntities = new ca.spottedleaf.moonrise.common.list.ReferenceList<>(EMPTY_ENTITY_ARRAY);
                private boolean iteratingTrackerEntities = false;

                private void checkIteratingTrackerEntities() {
                    if (!this.iteratingTrackerEntities) {
                        return;
                    }

                    this.trackerEntities = this.trackerEntities.copy();
                    this.iteratingTrackerEntities = false;
                }

                private void newTrackerTick() {
                    this.iteratingTrackerEntities = true;
                    try {
                        final ca.spottedleaf.moonrise.common.list.ReferenceList<net.minecraft.world.entity.Entity> trackerEntities = this.trackerEntities;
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
                    } finally {
                        this.iteratingTrackerEntities = false;
                    }
                }
                // Paper end - optimise entity tracker

            """);
        } else {
            source.insert("before ChunkMap/tick()", """
                // Paper start - rewrite chunk system
                @Override
                public net.minecraft.world.level.chunk.storage.ChunkScanAccess chunkScanner() {
                    return new ca.spottedleaf.moonrise.patches.chunk_system.storage.ChunkMapChunkScanAccess(this.level, ca.spottedleaf.concurrentutil.util.Priority.NORMAL);
                }
                // Paper end - rewrite chunk system
                // Paper start - optimise entity tracker
                private static final Entity[] EMPTY_ENTITY_ARRAY = new Entity[0];
                private ca.spottedleaf.moonrise.common.list.ReferenceList<net.minecraft.world.entity.Entity> trackerEntities = new ca.spottedleaf.moonrise.common.list.ReferenceList<>(EMPTY_ENTITY_ARRAY);
                private boolean iteratingTrackerEntities = false;

                private void checkIteratingTrackerEntities() {
                    if (!this.iteratingTrackerEntities) {
                        return;
                    }

                    this.trackerEntities = this.trackerEntities.copy();
                    this.iteratingTrackerEntities = false;
                }

                private void newTrackerTick() {
                    this.iteratingTrackerEntities = true;
                    try {
                        final ca.spottedleaf.moonrise.common.list.ReferenceList<net.minecraft.world.entity.Entity> trackerEntities = this.trackerEntities;
                        final Entity[] trackerEntitiesRaw = trackerEntities.getRawDataUnchecked();
                        for (int i = 0, len = trackerEntities.size(); i < len; ++i) {
                            final Entity entity = trackerEntitiesRaw[i];
                            final ChunkMap.TrackedEntity tracker = ((ca.spottedleaf.moonrise.patches.entity_tracker.EntityTrackerEntity)entity).moonrise$getTrackedEntity();
                            if (tracker == null) {
                                continue;
                            }
                            ((ca.spottedleaf.moonrise.patches.entity_tracker.EntityTrackerTrackedEntity)tracker).moonrise$tick(((ca.spottedleaf.moonrise.patches.chunk_system.entity.ChunkSystemEntity)entity).moonrise$getChunkData().nearbyPlayers);
                        }
                    } finally {
                        this.iteratingTrackerEntities = false;
                    }
                }

                private void newSendEntityChanges() {
                    this.iteratingTrackerEntities = true;
                    try {
                        final ca.spottedleaf.moonrise.common.list.ReferenceList<net.minecraft.world.entity.Entity> trackerEntities = this.trackerEntities;
                        final Entity[] trackerEntitiesRaw = trackerEntities.getRawDataUnchecked();
                        for (int i = 0, len = trackerEntities.size(); i < len; ++i) {
                            final Entity entity = trackerEntitiesRaw[i];
                            final ChunkMap.TrackedEntity tracker = ((ca.spottedleaf.moonrise.patches.entity_tracker.EntityTrackerEntity)entity).moonrise$getTrackedEntity();
                            if (tracker == null) {
                                continue;
                            }
                            if (((ca.spottedleaf.moonrise.patches.entity_tracker.EntityTrackerTrackedEntity)tracker).moonrise$hasPlayers()
                                || ((ca.spottedleaf.moonrise.patches.chunk_system.entity.ChunkSystemEntity)entity).moonrise$getChunkStatus().isOrAfter(FullChunkStatus.ENTITY_TICKING)) {
                                tracker.serverEntity.sendChanges();
                            }
                        }
                    } finally {
                        this.iteratingTrackerEntities = false;
                    }
                }
                // Paper end - optimise entity tracker

            """);
        }
        source.replace("before ChunkMap/tick()/call getAllPlayers", "after ChunkMap/tick()/call updateChunkTracking", """
                // Paper start - optimise entity tracker
                if (true) {
                    this.newTrackerTick();
                    return;
        """);
        source.insert("after ChunkMap/tick()/enhanced_for_loop [1/3]", """
                // Paper end - optimise entity tracker
                // Paper - rewrite chunk system
        """);
        if (source.version().equals("26.4.1")) {
            source.insert("before ChunkMap/sendEntityChanges()/call values", """
                    // Paper start - optimise entity tracker
                    if (true) {
                        this.newSendEntityChanges();
                        return;
                    }
                    // Paper end - optimise entity tracker
            """);
        }
        source.replace("before ChunkMap/waitForLightBeforeSending(ChunkPos, int)/plus", "after ChunkMap/waitForLightBeforeSending(ChunkPos, int)/call forEach", """
                // Paper - rewrite chunk system
        """);
        source.replace("ChunkMap/forEachReadyToSendChunk(Consumer<LevelChunk>)/call values", """
                for (ChunkHolder chunkHolder : ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getChunkTaskScheduler().chunkHolderManager.getOldChunkHolders()) { // Paper - rewrite chunk system
        """);
        source.replace("ChunkMap/DistanceManager/use net", """
            public class DistanceManager extends net.minecraft.server.level.DistanceManager implements ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkSystemDistanceManager { // Paper - rewrite chunk system
        """);
        source.insert("before ChunkMap/DistanceManager/isChunkToRemove(long)", """
                // Paper start - rewrite chunk system
                @Override
                public final ChunkMap moonrise$getChunkMap() {
                    return ChunkMap.this;
                }
                // Paper end - rewrite chunk system

        """);
        source.replace("ChunkMap/DistanceManager/isChunkToRemove(long)/call contains", """
                    throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("ChunkMap/TrackedEntity/access Synchronizer", """
            public class TrackedEntity implements ServerEntity.Synchronizer, ca.spottedleaf.moonrise.patches.entity_tracker.EntityTrackerTrackedEntity { // Paper - optimise entity tracker
        """);
        source.replace("ChunkMap/TrackedEntity/call newIdentityHashSet", """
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
        source.replace("ChunkMap/TrackedEntity/<init>(Entity, int, UpdateInterval, boolean)/new ServerEntity", """
                    this.serverEntity = new ServerEntity(ChunkMap.this.level, entity, updateInterval, trackDelta, this, this.seenBy); // Paper
        """);
        source.insert("before ChunkMap/TrackedEntity/removePlayer(ServerPlayer)/call remove", """
                    org.spigotmc.AsyncCatcher.catchOp("player tracker clear"); // Spigot
        """);
        source.insert("before ChunkMap/TrackedEntity/updatePlayer(ServerPlayer)/not_equal_to", """
                    org.spigotmc.AsyncCatcher.catchOp("player tracker update"); // Spigot
        """);
        source.replace("ChunkMap/TrackedEntity/updatePlayer(ServerPlayer)/call subtract", """
                        // Paper start - remove allocation of Vec3 here
                        // Vec3 deltaToPlayer = player.position().subtract(this.entity.position());
                        double deltaToPlayerX = player.getX() - this.entity.getX();
                        double deltaToPlayerZ = player.getZ() - this.entity.getZ();
                        // Paper end - remove allocation of Vec3 here
        """);
        source.replace("ChunkMap/TrackedEntity/updatePlayer(ServerPlayer)/plus", """
                        double distanceSquared = deltaToPlayerX * deltaToPlayerX + deltaToPlayerZ * deltaToPlayerZ; // Paper
        """);
        source.replace("ChunkMap/TrackedEntity/updatePlayer(ServerPlayer)/less_than_equal", """
                        // Paper start - Configurable entity tracking range by Y
                        boolean visibleToPlayer = distanceSquared <= rangeSquared;
                        if (visibleToPlayer && level.paperConfig().entities.trackingRangeY.enabled) {
                            double rangeY = level.paperConfig().entities.trackingRangeY.get(this.entity, -1);
                            if (rangeY != -1) {
                                double deltaToPlayerY = player.getY() - this.entity.getY();
                                visibleToPlayer = deltaToPlayerY * deltaToPlayerY <= rangeY * rangeY;
                            }
                        }
                        visibleToPlayer = visibleToPlayer
        """);
        source.insert("before ChunkMap/TrackedEntity/updatePlayer(ServerPlayer)/use visibleToPlayer", """
                        // Paper end - Configurable entity tracking range by Y
                        // CraftBukkit start - respect vanish API
                        if (visibleToPlayer && !player.getBukkitEntity().canSee(this.entity.getBukkitEntity())) { // Paper - only consider hits
                            visibleToPlayer = false;
                        }
                        // CraftBukkit end
        """);
        source.insert("before ChunkMap/TrackedEntity/updatePlayer(ServerPlayer)/call addPairing", """
                                // Paper start - entity tracking events
                                if (io.papermc.paper.event.player.PlayerTrackEntityEvent.getHandlerList().getRegisteredListeners().length == 0 || new io.papermc.paper.event.player.PlayerTrackEntityEvent(player.getBukkitEntity(), this.entity.getBukkitEntity()).callEvent()) {
        """);
        if (source.version().equals("26.3")) {
            source.insert("after ChunkMap/TrackedEntity/updatePlayer(ServerPlayer)/call startTrackingEntity", """
                                    }
                                    // Paper end - entity tracking events
                                    this.serverEntity.onPlayerAdd(); // Paper - fix desync when a player is added to the tracker
            """);
        } else {
            source.insert("after ChunkMap/TrackedEntity/updatePlayer(ServerPlayer)/call startTrackingEntity", """
                                    }
                                    // Paper end - entity tracking events
            """);
        }
        source.replace("ChunkMap/TrackedEntity/getEffectiveRange()/effectiveRange", """
                    // Paper start - optimise entity tracker
                    final Entity entity = this.entity;
                    int range = this.range;
        """);
        source.replace("before ChunkMap/TrackedEntity/getEffectiveRange()/call getIndirectPassengers", "after ChunkMap/TrackedEntity/getEffectiveRange()/if", """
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
        source.replace("ChunkMap/TrackedEntity/getEffectiveRange()/call scaledRange", """
                    return this.scaledRange(range);
                    // Paper end - optimise entity tracker
        """);
    }
}
