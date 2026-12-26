package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ThreadedLevelLightEngine implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ThreadedLevelLightEngine", """
        // Paper start
        import ca.spottedleaf.starlight.common.light.StarLightEngine;
        import io.papermc.paper.util.CoordinateUtils;
        import java.util.function.Supplier;
        import net.minecraft.world.level.lighting.LayerLightEventListener;
        import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
        import it.unimi.dsi.fastutil.longs.LongArrayList;
        import it.unimi.dsi.fastutil.longs.LongIterator;
        import net.minecraft.world.level.chunk.ChunkStatus;
        // Paper end

        """);
        source.replace("after ThreadedLevelLightEngine/LOGGER", "before ThreadedLevelLightEngine/chunkMap", """
            // Paper - rewrite chunk system
        """);
        source.replace("after ThreadedLevelLightEngine/chunkMap", "before ThreadedLevelLightEngine/int_literal", """
            // Paper - rewrite chunk system
        """);
        source.replace("ThreadedLevelLightEngine/scheduled", """
            // Paper - rewrite chunk system

            // Paper start - replace light engine impl
            public final ca.spottedleaf.starlight.common.light.StarLightInterface theLightEngine;
            public final boolean hasBlockLight;
            public final boolean hasSkyLight;
            // Paper end - replace light engine impl
        """);
        source.replace("head ThreadedLevelLightEngine/<init>(LightChunkGetter, ChunkMap, boolean, ProcessorMailbox<Runnable>, ProcessorHandle<ChunkTaskPriorityQueueSorter.Message<Runnable>>)", "after ThreadedLevelLightEngine/<init>(LightChunkGetter, ChunkMap, boolean, ProcessorMailbox<Runnable>, ProcessorHandle<ChunkTaskPriorityQueueSorter.Message<Runnable>>)/call super", """
                super(chunkProvider, false, false); // Paper - destroy vanilla light engine state
        """);
        source.replace("before ThreadedLevelLightEngine/<init>(LightChunkGetter, ChunkMap, boolean, ProcessorMailbox<Runnable>, ProcessorHandle<ChunkTaskPriorityQueueSorter.Message<Runnable>>)/use executor", "tail ThreadedLevelLightEngine/<init>(LightChunkGetter, ChunkMap, boolean, ProcessorMailbox<Runnable>, ProcessorHandle<ChunkTaskPriorityQueueSorter.Message<Runnable>>)", """
                // Paper - rewrite chunk system
                // Paper start - replace light engine impl
                this.hasBlockLight = true;
                this.hasSkyLight = hasBlockLight; // Nice variable name.
                this.theLightEngine = new ca.spottedleaf.starlight.common.light.StarLightInterface(chunkProvider, this.hasSkyLight, this.hasBlockLight, this);
                // Paper end - replace light engine impl
        """);
        source.insert("after ThreadedLevelLightEngine/<init>(LightChunkGetter, ChunkMap, boolean, ProcessorMailbox<Runnable>, ProcessorHandle<ChunkTaskPriorityQueueSorter.Message<Runnable>>)", """

            // Paper start - replace light engine impl
            protected final ChunkAccess getChunk(final int chunkX, final int chunkZ) {
                return ((ServerLevel)this.theLightEngine.getWorld()).getChunkSource().getChunkAtImmediately(chunkX, chunkZ);
            }

            protected long relightCounter;

            public int relight(java.util.Set<ChunkPos> chunks_param,
                                java.util.function.Consumer<ChunkPos> chunkLightCallback,
                                java.util.function.IntConsumer onComplete) {
                if (!org.bukkit.Bukkit.isPrimaryThread()) {
                    throw new IllegalStateException("Must only be called on the main thread");
                }

                java.util.Set<ChunkPos> chunks = new java.util.LinkedHashSet<>(chunks_param);
                // add tickets
                java.util.Map<ChunkPos, Long> ticketIds = new java.util.HashMap<>();
                int totalChunks = 0;
                for (java.util.Iterator<ChunkPos> iterator = chunks.iterator(); iterator.hasNext();) {
                    final ChunkPos chunkPos = iterator.next();

                    final ChunkAccess chunk = (ChunkAccess)((ServerLevel)this.theLightEngine.getWorld()).getChunkSource().getChunkForLighting(chunkPos.x, chunkPos.z);
                    if (chunk == null || !chunk.isLightCorrect() || !chunk.getStatus().isOrAfter(ChunkStatus.LIGHT)) {
                        // cannot relight this chunk
                        iterator.remove();
                        continue;
                    }

                    final Long id = Long.valueOf(this.relightCounter++);

                    ((ServerLevel)this.theLightEngine.getWorld()).getChunkSource().addTicketAtLevel(TicketType.CHUNK_RELIGHT, chunkPos, io.papermc.paper.util.MCUtil.getTicketLevelFor(ChunkStatus.LIGHT), id);
                    ticketIds.put(chunkPos, id);

                    ++totalChunks;
                }

                this.chunkMap.level.chunkTaskScheduler.lightExecutor.queueRunnable(() -> { // Paper - rewrite chunk system
                    this.theLightEngine.relightChunks(chunks, (ChunkPos chunkPos) -> {
                        chunkLightCallback.accept(chunkPos);
                        ((java.util.concurrent.Executor)((ServerLevel)this.theLightEngine.getWorld()).getChunkSource().mainThreadProcessor).execute(() -> {
                            ((ServerLevel)this.theLightEngine.getWorld()).getChunkSource().chunkMap.getUpdatingChunkIfPresent(chunkPos.toLong()).broadcast(new net.minecraft.network.protocol.game.ClientboundLightUpdatePacket(chunkPos, ThreadedLevelLightEngine.this, null, null, true), false);
                            ((ServerLevel)this.theLightEngine.getWorld()).getChunkSource().removeTicketAtLevel(TicketType.CHUNK_RELIGHT, chunkPos, io.papermc.paper.util.MCUtil.getTicketLevelFor(ChunkStatus.LIGHT), ticketIds.get(chunkPos));
                        });
                    }, onComplete);
                });
                this.tryScheduleUpdate();

                return totalChunks;
            }

            private final Long2IntOpenHashMap chunksBeingWorkedOn = new Long2IntOpenHashMap();

            private void queueTaskForSection(final int chunkX, final int chunkY, final int chunkZ, final Supplier<CompletableFuture<Void>> runnable) {
                final ServerLevel world = (ServerLevel)this.theLightEngine.getWorld();

                final ChunkAccess center = this.theLightEngine.getAnyChunkNow(chunkX, chunkZ);
                if (center == null || !center.getStatus().isOrAfter(ChunkStatus.LIGHT)) {
                    // do not accept updates in unlit chunks, unless we might be generating a chunk. thanks to the amazing
                    // chunk scheduling, we could be lighting and generating a chunk at the same time
                    return;
                }

                if (center.getStatus() != ChunkStatus.FULL) {
                    // do not keep chunk loaded, we are probably in a gen thread
                    // if we proceed to add a ticket the chunk will be loaded, which is not what we want (avoid cascading gen)
                    runnable.get();
                    return;
                }

                if (!world.getChunkSource().chunkMap.mainThreadExecutor.isSameThread()) {
                    // ticket logic is not safe to run off-main, re-schedule
                    world.getChunkSource().chunkMap.mainThreadExecutor.execute(() -> {
                        this.queueTaskForSection(chunkX, chunkY, chunkZ, runnable);
                    });
                    return;
                }

                final long key = CoordinateUtils.getChunkKey(chunkX, chunkZ);

                final CompletableFuture<Void> updateFuture = runnable.get();

                if (updateFuture == null) {
                    // not scheduled
                    return;
                }

                final int references = this.chunksBeingWorkedOn.addTo(key, 1);
                if (references == 0) {
                    final ChunkPos pos = new ChunkPos(chunkX, chunkZ);
                    world.getChunkSource().addRegionTicket(ca.spottedleaf.starlight.common.light.StarLightInterface.CHUNK_WORK_TICKET, pos, 0, pos);
                }

                updateFuture.thenAcceptAsync((final Void ignore) -> {
                    final int newReferences = this.chunksBeingWorkedOn.get(key);
                    if (newReferences == 1) {
                        this.chunksBeingWorkedOn.remove(key);
                        final ChunkPos pos = new ChunkPos(chunkX, chunkZ);
                        world.getChunkSource().removeRegionTicket(ca.spottedleaf.starlight.common.light.StarLightInterface.CHUNK_WORK_TICKET, pos, 0, pos);
                    } else {
                        this.chunksBeingWorkedOn.put(key, newReferences - 1);
                    }
                }, world.getChunkSource().chunkMap.mainThreadExecutor).whenComplete((final Void ignore, final Throwable thr) -> {
                    if (thr != null) {
                        LOGGER.error("Failed to remove ticket level for post chunk task " + new ChunkPos(chunkX, chunkZ), thr);
                    }
                });
            }

            @Override
            public boolean hasLightWork() {
                // route to new light engine
                return this.theLightEngine.hasUpdates();
            }

            @Override
            public LayerLightEventListener getLayerListener(final LightLayer lightType) {
                return lightType == LightLayer.BLOCK ? this.theLightEngine.getBlockReader() : this.theLightEngine.getSkyReader();
            }

            @Override
            public int getRawBrightness(final BlockPos pos, final int ambientDarkness) {
                // need to use new light hooks for this
                final int sky = this.theLightEngine.getSkyReader().getLightValue(pos) - ambientDarkness;
                // Don't fetch the block light level if the skylight level is 15, since the value will never be higher.
                if (sky == 15) return 15;
                final int block = this.theLightEngine.getBlockReader().getLightValue(pos);
                return Math.max(sky, block);
            }
            // Paper end - replace light engine imp
        """);
        source.replace("after ThreadedLevelLightEngine/checkBlock(BlockPos)/pos", "tail ThreadedLevelLightEngine/checkBlock(BlockPos)", """
                // Paper start - replace light engine impl
                final BlockPos posCopy = pos.immutable();
                this.queueTaskForSection(posCopy.getX() >> 4, posCopy.getY() >> 4, posCopy.getZ() >> 4, () -> {
                    return this.theLightEngine.blockChange(posCopy);
                });
                // Paper end - replace light engine impl
        """);
        source.insert("head ThreadedLevelLightEngine/updateChunkStatus(ChunkPos)", """
                if (true) return; // Paper - replace light engine impl
        """);
        source.replace("after ThreadedLevelLightEngine/updateSectionStatus(SectionPos, boolean)/pos", "tail ThreadedLevelLightEngine/updateSectionStatus(SectionPos, boolean)", """
                // Paper start - replace light engine impl
                this.queueTaskForSection(pos.getX(), pos.getY(), pos.getZ(), () -> {
                    return this.theLightEngine.sectionChange(pos, notReady);
                });
                // Paper end - replace light engine impl
        """);
        source.insert("after ThreadedLevelLightEngine/enableLightSources(ChunkPos, boolean)/pos", """
                if (true) return; // Paper - replace light engine impl
        """);
        source.insert("after ThreadedLevelLightEngine/queueSectionData(LightLayer, SectionPos, DataLayer, boolean)/pos", """
                if (true) return; // Paper - replace light engine impl
        """);
        source.replace("head ThreadedLevelLightEngine/addTask(int, int, ThreadedLevelLightEngine.TaskType, Runnable)", "tail ThreadedLevelLightEngine/addTask(int, int, ThreadedLevelLightEngine.TaskType, Runnable)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ThreadedLevelLightEngine/addTask(int, int, IntSupplier, ThreadedLevelLightEngine.TaskType, Runnable)", "tail ThreadedLevelLightEngine/addTask(int, int, IntSupplier, ThreadedLevelLightEngine.TaskType, Runnable)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.insert("after ThreadedLevelLightEngine/retainData(ChunkPos, boolean)/pos", """
                if (true) return; // Paper - replace light engine impl
        """);
        source.replace("head ThreadedLevelLightEngine/lightChunk(ChunkAccess, boolean)", "after ThreadedLevelLightEngine/lightChunk(ChunkAccess, boolean)/array_type", """
                // Paper start - replace light engine impl
                if (true) {
                    boolean lit = excludeBlocks;
                    final ChunkPos chunkPos = chunk.getPos();
        """);
        source.replace("before ThreadedLevelLightEngine/lightChunk(ChunkAccess, boolean)/i", "after ThreadedLevelLightEngine/lightChunk(ChunkAccess, boolean)/call of", """
                    return CompletableFuture.supplyAsync(() -> {
                        final Boolean[] emptySections = StarLightEngine.getEmptySectionsForChunk(chunk);
                        if (!lit) {
                            chunk.setLightCorrect(false);
                            this.theLightEngine.lightChunk(chunk, emptySections);
                            chunk.setLightCorrect(true);
                        } else {
                            this.theLightEngine.forceLoadInChunk(chunk, emptySections);
                            // can't really force the chunk to be edged checked, as we need neighbouring chunks - but we don't have
                            // them, so if it's not loaded then i guess we can't do edge checks. later loads of the chunk should
                            // catch what we miss here.
                            this.theLightEngine.checkChunkEdges(chunkPos.x, chunkPos.z);
        """);
        source.replace("after ThreadedLevelLightEngine/lightChunk(ChunkAccess, boolean)/if [1/2]", "after ThreadedLevelLightEngine/lightChunk(ChunkAccess, boolean)/for_loop", "");
        source.replace("before ThreadedLevelLightEngine/lightChunk(ChunkAccess, boolean)/call enableLightSources", "tail ThreadedLevelLightEngine/lightChunk(ChunkAccess, boolean)", """
                        this.chunkMap.releaseLightTicket(chunkPos);
                        return chunk;
                    }, (runnable) -> {
                        this.theLightEngine.scheduleChunkLight(chunkPos, runnable);
                        this.tryScheduleUpdate();
                    }).whenComplete((final ChunkAccess c, final Throwable throwable) -> {
                        if (throwable != null) {
                            LOGGER.error("Failed to light chunk " + chunkPos, throwable);
                        }
                    });
                }
                throw new InternalError(); // Paper - rewrite chunk system
        """);
        source.replace("head ThreadedLevelLightEngine/tryScheduleUpdate()", "tail ThreadedLevelLightEngine/tryScheduleUpdate()", """
                // Paper - rewrite chunk system
        """);
        source.replace("head ThreadedLevelLightEngine/runUpdate()", "tail ThreadedLevelLightEngine/runUpdate()", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
    }
}
