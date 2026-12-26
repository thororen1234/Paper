package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkMap implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ChunkMap", "after ChunkMap/use ChunkStorage", """
        public class ChunkMap extends ChunkStorage implements ChunkHolder.PlayerProvider, GeneratingChunkMap, ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemChunkMap { // Paper - rewrite chunk system
        """);
        source.replace("before ChunkMap/updatingChunkMap", "after ChunkMap/pendingGenerationTasks", """
            // Paper - rewrite chunk system
        """);
        source.replace("before ChunkMap/worldgenTaskDispatcher", "after ChunkMap/lightTaskDispatcher", """
            // Paper - rewrite chunk system
        """);
        source.replace("ChunkMap/tickingGenerated", """
            public final AtomicInteger tickingGenerated; // Paper - public
        """);
        source.replace("before ChunkMap/use Long2LongMap", "after ChunkMap/activeChunkWrites", """
            // Paper - rewrite chunk system
        """);
        source.replace("ChunkMap/worldGenContext", """
            public final WorldGenContext worldGenContext; // Paper - public
        """);
        source.insert("before ChunkMap/<init>(ServerLevel, LevelStorageSource.LevelStorageAccess, DataFixer, StructureTemplateManager, Executor, BlockableEventLoop<Runnable>, LightChunkGetter, ChunkGenerator, ChunkProgressListener, ChunkStatusUpdateListener, Supplier<DimensionDataStorage>, int, boolean)", """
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
        source.replace("before ChunkMap/<init>(ServerLevel, LevelStorageSource.LevelStorageAccess, DataFixer, StructureTemplateManager, Executor, BlockableEventLoop<Runnable>, LightChunkGetter, ChunkGenerator, ChunkProgressListener, ChunkStatusUpdateListener, Supplier<DimensionDataStorage>, int, boolean)/call clone", "after ChunkMap/<init>(ServerLevel, LevelStorageSource.LevelStorageAccess, DataFixer, StructureTemplateManager, Executor, BlockableEventLoop<Runnable>, LightChunkGetter, ChunkGenerator, ChunkProgressListener, ChunkStatusUpdateListener, Supplier<DimensionDataStorage>, int, boolean)/new ArrayList", """
                // Paper - rewrite chunk system
        """);
        source.replace("before ChunkMap/<init>(ServerLevel, LevelStorageSource.LevelStorageAccess, DataFixer, StructureTemplateManager, Executor, BlockableEventLoop<Runnable>, LightChunkGetter, ChunkGenerator, ChunkProgressListener, ChunkStatusUpdateListener, Supplier<DimensionDataStorage>, int, boolean)/access nextChunkSaveTime", "after ChunkMap/<init>(ServerLevel, LevelStorageSource.LevelStorageAccess, DataFixer, StructureTemplateManager, Executor, BlockableEventLoop<Runnable>, LightChunkGetter, ChunkGenerator, ChunkProgressListener, ChunkStatusUpdateListener, Supplier<DimensionDataStorage>, int, boolean)/access activeChunkWrites", """
                // Paper - rewrite chunk system
        """);
        source.replace("before ChunkMap/<init>(ServerLevel, LevelStorageSource.LevelStorageAccess, DataFixer, StructureTemplateManager, Executor, BlockableEventLoop<Runnable>, LightChunkGetter, ChunkGenerator, ChunkProgressListener, ChunkStatusUpdateListener, Supplier<DimensionDataStorage>, int, boolean)/use consecutiveexecutor", "after ChunkMap/<init>(ServerLevel, LevelStorageSource.LevelStorageAccess, DataFixer, StructureTemplateManager, Executor, BlockableEventLoop<Runnable>, LightChunkGetter, ChunkGenerator, ChunkProgressListener, ChunkStatusUpdateListener, Supplier<DimensionDataStorage>, int, boolean)/call hasSkyLight", """
                this.lightEngine = new ThreadedLevelLightEngine(chunkProvider, this, this.level.dimensionType().hasSkyLight(), consecutiveexecutor1, null); // Paper - rewrite chunk system
        """);
        source.replace("before ChunkMap/<init>(ServerLevel, LevelStorageSource.LevelStorageAccess, DataFixer, StructureTemplateManager, Executor, BlockableEventLoop<Runnable>, LightChunkGetter, ChunkGenerator, ChunkProgressListener, ChunkStatusUpdateListener, Supplier<DimensionDataStorage>, int, boolean)/member_reference", "tail ChunkMap/<init>(ServerLevel, LevelStorageSource.LevelStorageAccess, DataFixer, StructureTemplateManager, Executor, BlockableEventLoop<Runnable>, LightChunkGetter, ChunkGenerator, ChunkProgressListener, ChunkStatusUpdateListener, Supplier<DimensionDataStorage>, int, boolean)", """
                this.worldGenContext = new WorldGenContext(world, chunkGenerator, structureTemplateManager, this.lightEngine, null, this::setChunkUnsaved); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/setChunkUnsaved(ChunkPos)", "tail ChunkMap/setChunkUnsaved(ChunkPos)", """
                // Paper - rewrite chunk system
        """);
        source.insert("before ChunkMap/generator()", """
            // Paper start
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
                // Paper end - Optional per player mob spawns
            }
            // Paper end

        """);
        source.replace("head ChunkMap/isChunkTracked(ServerPlayer, int, int)", "tail ChunkMap/isChunkTracked(ServerPlayer, int, int)", """
                return ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getPlayerChunkLoader().isChunkSent(player, chunkX, chunkZ); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/isChunkOnTrackedBorder(ServerPlayer, int, int)", "tail ChunkMap/isChunkOnTrackedBorder(ServerPlayer, int, int)", """
                return ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getPlayerChunkLoader().isChunkSent(player, chunkX, chunkZ, true); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/getUpdatingChunkIfPresent(long)/block", "tail ChunkMap/getUpdatingChunkIfPresent(long)", """
                // Paper start - rewrite chunk system
                final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder holder = ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(pos);
                return holder == null ? null : holder.vanillaChunkHolder;
                // Paper end - rewrite chunk system
        """);
        source.replace("head ChunkMap/getVisibleChunkIfPresent(long)/block", "tail ChunkMap/getVisibleChunkIfPresent(long)", """
                // Paper start - rewrite chunk system
                final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder holder = ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(pos);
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
                ca.spottedleaf.moonrise.common.util.ChunkSystem.getUpdatingChunkHolders(this.level).forEach(consumer); // Paper
        """);
        source.replace("ChunkMap/debugFuturesAndCreateReportedException(IllegalStateException, String)/access visibleChunkMap", """
                ca.spottedleaf.moonrise.common.util.ChunkSystem.getVisibleChunkHolders(this.level).forEach(consumer); // Paper
        """);
        source.replace("head ChunkMap/prepareEntityTickingChunk(ChunkHolder)", "tail ChunkMap/prepareEntityTickingChunk(ChunkHolder)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("before ChunkMap/updateChunkScheduling(long, int, ChunkHolder, int)/use k", "tail ChunkMap/updateChunkScheduling(long, int, ChunkHolder, int)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/onLevelChange(ChunkPos, IntSupplier, int, IntConsumer)", "tail ChunkMap/onLevelChange(ChunkPos, IntSupplier, int, IntConsumer)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("ChunkMap/close()/try", """
                throw new UnsupportedOperationException("Use ServerChunkCache#close"); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/saveAllChunks(boolean)", "after ChunkMap/saveAllChunks(boolean)/if", """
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
        source.replace("head ChunkMap/saveChunksEagerly(BooleanSupplier)", "after ChunkMap/saveChunksEagerly(BooleanSupplier)/while_loop", """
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
        source.replace("before ChunkMap/applyStep(GenerationChunkHolder, ChunkStep, StaticCache2D<GenerationChunkHolder>)/call getPos", "tail ChunkMap/applyStep(GenerationChunkHolder, ChunkStep, StaticCache2D<GenerationChunkHolder>)", """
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
        source.replace("before ChunkMap/setServerViewDistance(int)", "after ChunkMap/setServerViewDistance(int)/while_loop", """
            public void setServerViewDistance(int watchDistance) { // Paper - public
                // Paper start - rewrite chunk system
                final int clamped = Mth.clamp(watchDistance, 2, ca.spottedleaf.moonrise.common.util.MoonriseConstants.MAX_VIEW_DISTANCE);
                if (clamped == this.serverViewDistance) {
                    return;
        """);
        source.insert("tail ChunkMap/setServerViewDistance(int)", """
                this.serverViewDistance = clamped;
                ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getPlayerChunkLoader().setLoadDistance(this.serverViewDistance + 1);
                // Paper end - rewrite chunk system
        """);
        source.replace("before ChunkMap/getPlayerViewDistance(ServerPlayer)", "tail ChunkMap/getPlayerViewDistance(ServerPlayer)", """
            public int getPlayerViewDistance(ServerPlayer player) { // Paper - public
                return ca.spottedleaf.moonrise.common.util.ChunkSystem.getSendViewDistance(player); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/markChunkPendingToSend(ServerPlayer, ChunkPos)", "after ChunkMap/markChunkPendingToSend(ServerPlayer, ChunkPos)/if", """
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
        """);
        source.insert("before ChunkMap/getChunkToSend(long)", """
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
            }
            // Paper end - rewrite chunk system

        """);
        source.replace("head ChunkMap/size()", "tail ChunkMap/size()", """
                return ca.spottedleaf.moonrise.common.util.ChunkSystem.getVisibleChunkHolderCount(this.level); // Paper
        """);
        source.replace("head ChunkMap/getChunks()", "tail ChunkMap/getChunks()", """
                return Iterables.unmodifiableIterable(ca.spottedleaf.moonrise.common.util.ChunkSystem.getVisibleChunkHolders(this.level)); // Paper
        """);
        source.replace("ChunkMap/dumpChunks(Writer)/call iterator", """
                Iterator<ChunkHolder> objectbidirectionaliterator = ca.spottedleaf.moonrise.common.util.ChunkSystem.getVisibleChunkHolders(this.level).iterator(); // Paper
        """);
        source.replace("before ChunkMap/dumpChunks(Writer)/entry", "after ChunkMap/dumpChunks(Writer)/i", """
                    ChunkHolder playerchunk = objectbidirectionaliterator.next(); // Paper
                    long i = playerchunk.pos.toLong(); // Paper
        """);
        source.replace("ChunkMap/dumpChunks(Writer)/playerchunk", """
                    // Paper - move up
        """);
        source.replace("before ChunkMap/upgradeChunkTag(CompoundTag, ChunkPos)", "after ChunkMap/upgradeChunkTag(CompoundTag, ChunkPos)/modifiers", """
            public CompoundTag upgradeChunkTag(CompoundTag nbttagcompound, ChunkPos chunkcoordintpair) { // Paper - public
        """);
        source.replace("ChunkMap/forEachSpawnCandidateChunk(Consumer<ChunkHolder>)/use i", """
                    ChunkHolder playerchunk = (ChunkHolder) this.getVisibleChunkIfPresent(i); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/anyPlayerCloseEnoughForSpawning(ChunkPos, boolean)", "after ChunkMap/anyPlayerCloseEnoughForSpawning(ChunkPos, boolean)/return", """
                return this.anyPlayerCloseEnoughForSpawningInternal(chunkcoordintpair, reducedRange); // Paper - chunk tick iteration optimisation
        """);
        source.replace("head ChunkMap/anyPlayerCloseEnoughForSpawningInternal(ChunkPos, boolean)", "after ChunkMap/anyPlayerCloseEnoughForSpawningInternal(ChunkPos, boolean)/call pow", """
                double blockRange; // Paper - use from event
        """);
        source.replace("before ChunkMap/anyPlayerCloseEnoughForSpawningInternal(ChunkPos, boolean)/iterator", "after ChunkMap/anyPlayerCloseEnoughForSpawningInternal(ChunkPos, boolean)/entityplayer", """
                // Paper start - chunk tick iteration optimisation
                final ca.spottedleaf.moonrise.common.list.ReferenceList<ServerPlayer> players = ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getNearbyPlayers().getPlayers(
                    chunkcoordintpair, ca.spottedleaf.moonrise.common.misc.NearbyPlayers.NearbyMapType.SPAWN_RANGE
                );
                if (players == null) {
                    return false;
                }
        """);
        source.replace("before ChunkMap/anyPlayerCloseEnoughForSpawningInternal(ChunkPos, boolean)/do_while_loop", "tail ChunkMap/anyPlayerCloseEnoughForSpawningInternal(ChunkPos, boolean)/block [3/3]", """
                final ServerPlayer[] raw = players.getRawDataUnchecked();
                final int len = players.size();

                Objects.checkFromIndexSize(0, len, raw.length);
                for (int i = 0; i < len; ++i) {
                    final ServerPlayer entityplayer = raw[i];
                    // Paper start - PlayerNaturallySpawnCreaturesEvent
                    com.destroystokyo.paper.event.entity.PlayerNaturallySpawnCreaturesEvent event;
                    blockRange = 16384.0D;
                    if (reducedRange) {
                        event = entityplayer.playerNaturallySpawnedEvent;
                        if (event == null || event.isCancelled()) continue;
                        blockRange = (double) ((event.getSpawnRadius() << 4) * (event.getSpawnRadius() << 4));
        """);
        source.insert("after ChunkMap/anyPlayerCloseEnoughForSpawningInternal(ChunkPos, boolean)/if", """
                    // Paper end - PlayerNaturallySpawnCreaturesEvent
                    if (this.playerIsCloseEnoughForSpawning(entityplayer, chunkcoordintpair, blockRange)) {
                        return true;
                    }
                }
        """);
        source.replace("before ChunkMap/anyPlayerCloseEnoughForSpawningInternal(ChunkPos, boolean)/call next", "tail ChunkMap/anyPlayerCloseEnoughForSpawningInternal(ChunkPos, boolean)", """
                return false;
                // Paper end - chunk tick iteration optimisation
        """);
        source.replace("head ChunkMap/getPlayersCloseForSpawning(ChunkPos)", "after ChunkMap/getPlayersCloseForSpawning(ChunkPos)/i", """
                // Paper start - chunk tick iteration optimisation
                final ca.spottedleaf.moonrise.common.list.ReferenceList<ServerPlayer> players = ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getNearbyPlayers().getPlayers(
                    pos, ca.spottedleaf.moonrise.common.misc.NearbyPlayers.NearbyMapType.SPAWN_RANGE
                );
                if (players == null) {
                    return new ArrayList<>();
                }
        """);
        source.replace("before ChunkMap/getPlayersCloseForSpawning(ChunkPos)/use i", "after ChunkMap/getPlayersCloseForSpawning(ChunkPos)/iterator", """
                List<ServerPlayer> ret = null;
        """);
        source.replace("before ChunkMap/getPlayersCloseForSpawning(ChunkPos)/while_loop", "after ChunkMap/getPlayersCloseForSpawning(ChunkPos)/call next", """
                final ServerPlayer[] raw = players.getRawDataUnchecked();
                final int len = players.size();
        """);
        source.replace("before ChunkMap/getPlayersCloseForSpawning(ChunkPos)/double_literal", "after ChunkMap/getPlayersCloseForSpawning(ChunkPos)/call add", """
                Objects.checkFromIndexSize(0, len, raw.length);
                for (int i = 0; i < len; ++i) {
                    final ServerPlayer player = raw[i];
                    if (this.playerIsCloseEnoughForSpawning(player, pos, 16384.0D)) { // Spigot
                        if (ret == null) {
                            ret = new ArrayList<>(len - i);
                            ret.add(player);
                        } else {
                            ret.add(player);
        """);
        source.replace("after ChunkMap/getPlayersCloseForSpawning(ChunkPos)/while_loop", "after ChunkMap/getPlayersCloseForSpawning(ChunkPos)/call build", "");
        source.insert("tail ChunkMap/getPlayersCloseForSpawning(ChunkPos)", """

                return ret == null ? new ArrayList<>() : ret;
                // Paper end - chunk tick iteration optimisation
        """);
        source.replace("before ChunkMap/playerIsCloseEnoughForSpawning(ServerPlayer, ChunkPos, double)", "after ChunkMap/playerIsCloseEnoughForSpawning(ServerPlayer, ChunkPos, double)/range", """
            public boolean playerIsCloseEnoughForSpawning(ServerPlayer entityplayer, ChunkPos chunkcoordintpair, double range) { // Spigot // Paper - chunk tick iteration optimisation - public
        """);
        source.insert("after ChunkMap/updatePlayerStatus(ServerPlayer, boolean)/call of", """
                        ((ca.spottedleaf.moonrise.patches.chunk_tick_iteration.ChunkTickDistanceManager)this.distanceManager).moonrise$addPlayer(player, SectionPos.of(player)); // Paper - chunk tick iteration optimisation
        """);
        source.replace("ChunkMap/updatePlayerStatus(ServerPlayer, boolean)/call updateChunkTracking", """
                    ca.spottedleaf.moonrise.common.util.ChunkSystem.addPlayerToDistanceMaps(this.level, player); // Paper - rewrite chunk system
        """);
        source.insert("after ChunkMap/updatePlayerStatus(ServerPlayer, boolean)/use sectionposition", """
                        ((ca.spottedleaf.moonrise.patches.chunk_tick_iteration.ChunkTickDistanceManager)this.distanceManager).moonrise$removePlayer(player, SectionPos.of(player)); // Paper - chunk tick iteration optimisation
        """);
        source.replace("ChunkMap/updatePlayerStatus(ServerPlayer, boolean)/call applyChunkTrackingView", """
                    ca.spottedleaf.moonrise.common.util.ChunkSystem.removePlayerFromDistanceMaps(this.level, player); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/move(ServerPlayer)", "after ChunkMap/move(ServerPlayer)/while_loop", """
                // Paper - optimise entity tracker
        """);
        source.insert("after ChunkMap/move(ServerPlayer)/call updatePlayerPos", """
                    ((ca.spottedleaf.moonrise.patches.chunk_tick_iteration.ChunkTickDistanceManager)this.distanceManager).moonrise$updatePlayer(player, sectionposition, sectionposition1, flag, flag1); // Paper - chunk tick iteration optimisation
        """);
        source.replace("ChunkMap/move(ServerPlayer)/call updateChunkTracking", """
                    // Paper - rewrite chunk system
        """);
        source.insert("tail ChunkMap/move(ServerPlayer)", """
                ca.spottedleaf.moonrise.common.util.ChunkSystem.updateMaps(this.level, player); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/updateChunkTracking(ServerPlayer)", "tail ChunkMap/updateChunkTracking(ServerPlayer)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkMap/applyChunkTrackingView(ServerPlayer, ChunkTrackingView)", "tail ChunkMap/applyChunkTrackingView(ServerPlayer, ChunkTrackingView)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("before ChunkMap/getPlayers(ChunkPos, boolean)/set", "after ChunkMap/getPlayers(ChunkPos, boolean)/if", """
                // Paper start - rewrite chunk system
                final ChunkHolder holder = this.getVisibleChunkIfPresent(chunkPos.toLong());
                if (holder == null) {
                    return new ArrayList<>();
                } else {
                    return ((ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkSystemChunkHolder)holder).moonrise$getPlayers(onlyOnWatchDistanceEdge);
        """);
        source.replace("after ChunkMap/getPlayers(ChunkPos, boolean)/while_loop", "tail ChunkMap/getPlayers(ChunkPos, boolean)", """
                // Paper end - rewrite chunk system
        """);
        source.insert("before ChunkMap/addEntity(Entity)/logical_complement", """
                // Paper start - ignore and warn about illegal addEntity calls instead of crashing server
                if (!entity.valid || entity.level() != this.level || this.entityMap.containsKey(entity.getId())) {
                    LOGGER.error("Illegal ChunkMap::addEntity for world " + this.level.getWorld().getName()
                        + ": " + entity  + (this.entityMap.containsKey(entity.getId()) ? " ALREADY CONTAINED (This would have crashed your server)" : ""), new Throwable());
                    return;
                }
                // Paper end - ignore and warn about illegal addEntity calls instead of crashing server
                if (entity instanceof ServerPlayer && ((ServerPlayer) entity).supressTrackerForLogin) return; // Paper - Fire PlayerJoinEvent when Player is actually ready; Delay adding to tracker until after list packets
        """);
        source.insert("before ChunkMap/addEntity(Entity)/access level", """
                            // Paper start - optimise entity tracker
                            if (((ca.spottedleaf.moonrise.patches.entity_tracker.EntityTrackerEntity)entity).moonrise$getTrackedEntity() != null) {
                                throw new IllegalStateException("Entity is already tracked");
                            }
                            ((ca.spottedleaf.moonrise.patches.entity_tracker.EntityTrackerEntity)entity).moonrise$setTrackedEntity(playerchunkmap_entitytracker);
                            // Paper end - optimise entity tracker
        """);
        source.insert("tail ChunkMap/removeEntity(Entity)", """
                ((ca.spottedleaf.moonrise.patches.entity_tracker.EntityTrackerEntity)entity).moonrise$setTrackedEntity(null); // Paper - optimise entity tracker
        """);
        source.replace("before ChunkMap/tick()", "after ChunkMap/tick()/iterator", """
            // Paper start - optimise entity tracker
            private void newTrackerTick() {
                final ca.spottedleaf.moonrise.patches.chunk_system.level.entity.server.ServerEntityLookup entityLookup = (ca.spottedleaf.moonrise.patches.chunk_system.level.entity.server.ServerEntityLookup)((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.level).moonrise$getEntityLookup();;
        """);
        source.replace("before ChunkMap/tick()/block [2/8]", "after ChunkMap/tick()/entityplayer", """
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
        source.replace("ChunkMap/tick()/use entityplayer", """
            protected void tick() {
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
        source.replace("before ChunkMap/ChunkDistanceManager", "after ChunkMap/ChunkDistanceManager/modifiers", """
            public class ChunkDistanceManager extends DistanceManager implements ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkSystemDistanceManager { // Paper - public // Paper - rewrite chunk system
        """);
        source.insert("before ChunkMap/ChunkDistanceManager/isChunkToRemove(long)", """
                // Paper start - rewrite chunk system
                @Override
                public final ChunkMap moonrise$getChunkMap() {
                    return ChunkMap.this;
                }
                // Paper end - rewrite chunk system

        """);
        source.replace("head ChunkMap/ChunkDistanceManager/isChunkToRemove(long)/block", "tail ChunkMap/ChunkDistanceManager/isChunkToRemove(long)", """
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
        source.replace("ChunkMap/TrackedEntity/updatePlayer(ServerPlayer)/vec3d", """
                        // Paper start - remove allocation of Vec3D here
                        // Vec3 vec3d = player.position().subtract(this.entity.position());
                        double vec3d_dx = player.getX() - this.entity.getX();
                        double vec3d_dz = player.getZ() - this.entity.getZ();
                        // Paper end - remove allocation of Vec3D here
        """);
        source.replace("ChunkMap/TrackedEntity/updatePlayer(ServerPlayer)/d1", """
                        double d1 = vec3d_dx * vec3d_dx + vec3d_dz * vec3d_dz; // Paper
        """);
        source.replace("ChunkMap/TrackedEntity/updatePlayer(ServerPlayer)/flag", """
                        // Paper start - Configurable entity tracking range by Y
                        boolean flag = d1 <= d2;
                        if (flag && level.paperConfig().entities.trackingRangeY.enabled) {
                            double rangeY = level.paperConfig().entities.trackingRangeY.get(this.entity, -1);
                            if (rangeY != -1) {
                                double vec3d_dy = player.getY() - this.entity.getY();
                                flag = vec3d_dy * vec3d_dy <= rangeY * rangeY;
                            }
                        }
                        flag = flag && this.entity.broadcastToPlayer(player) && ChunkMap.this.isChunkTracked(player, this.entity.chunkPosition().x, this.entity.chunkPosition().z);
                        // Paper end - Configurable entity tracking range by Y
        """);
        source.replace("ChunkMap/TrackedEntity/updatePlayer(ServerPlayer)/call canSee", """
                        if (flag && !player.getBukkitEntity().canSee(this.entity.getBukkitEntity())) { // Paper - only consider hits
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
        source.replace("head ChunkMap/TrackedEntity/getEffectiveRange()", "after ChunkMap/TrackedEntity/getEffectiveRange()/iterator", """
                    // Paper start - optimise entity tracker
                    final Entity entity = this.entity;
                    int range = this.range;
        """);
        source.replace("before ChunkMap/TrackedEntity/getEffectiveRange()/while_loop", "after ChunkMap/TrackedEntity/getEffectiveRange()/j", """
                    if (entity.getPassengers() == ImmutableList.<Entity>of()) {
                        return this.scaledRange(range);
                    }
        """);
        source.replace("ChunkMap/TrackedEntity/getEffectiveRange()/if", """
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
