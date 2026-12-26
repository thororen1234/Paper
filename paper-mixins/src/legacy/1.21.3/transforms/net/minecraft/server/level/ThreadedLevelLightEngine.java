package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ThreadedLevelLightEngine implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ThreadedLevelLightEngine", "after ThreadedLevelLightEngine/use AutoCloseable", """
        public class ThreadedLevelLightEngine extends LevelLightEngine implements AutoCloseable, ca.spottedleaf.moonrise.patches.starlight.light.StarLightLightingProvider { // Paper - rewrite chunk system
        """);
        source.replace("before ThreadedLevelLightEngine/consecutiveExecutor", "after ThreadedLevelLightEngine/use Pair", """
            // Paper - rewrite chunk sytem
        """);
        source.replace("ThreadedLevelLightEngine/taskDispatcher", """
            // Paper - rewrite chunk sytem
        """);
        source.replace("ThreadedLevelLightEngine/scheduled", """
            // Paper - rewrite chunk sytem

            // Paper start - rewrite chunk system
            private final java.util.concurrent.atomic.AtomicLong chunkWorkCounter = new java.util.concurrent.atomic.AtomicLong();
            private void queueTaskForSection(final int chunkX, final int chunkY, final int chunkZ,
                                             final java.util.function.Supplier<ca.spottedleaf.moonrise.patches.starlight.light.StarLightInterface.LightQueue.ChunkTasks> supplier) {
                final ServerLevel world = (ServerLevel)this.starlight$getLightEngine().getWorld();

                final ChunkAccess center = this.starlight$getLightEngine().getAnyChunkNow(chunkX, chunkZ);
                if (center == null || !center.getPersistedStatus().isOrAfter(net.minecraft.world.level.chunk.status.ChunkStatus.LIGHT)) {
                    // do not accept updates in unlit chunks, unless we might be generating a chunk
                    return;
                }

                final ca.spottedleaf.moonrise.patches.starlight.light.StarLightInterface.ServerLightQueue.ServerChunkTasks scheduledTask = (ca.spottedleaf.moonrise.patches.starlight.light.StarLightInterface.ServerLightQueue.ServerChunkTasks)supplier.get();

                if (scheduledTask == null) {
                    // not scheduled
                    return;
                }

                if (!scheduledTask.markTicketAdded()) {
                    // ticket already added
                    return;
                }

                final Long ticketId = Long.valueOf(this.chunkWorkCounter.getAndIncrement());
                final ChunkPos pos = new ChunkPos(chunkX, chunkZ);
                world.getChunkSource().addRegionTicket(ca.spottedleaf.moonrise.patches.starlight.light.StarLightInterface.CHUNK_WORK_TICKET, pos, ca.spottedleaf.moonrise.patches.starlight.light.StarLightInterface.REGION_LIGHT_TICKET_LEVEL, ticketId);

                scheduledTask.queueOrRunTask(() -> {
                    world.getChunkSource().removeRegionTicket(ca.spottedleaf.moonrise.patches.starlight.light.StarLightInterface.CHUNK_WORK_TICKET, pos, ca.spottedleaf.moonrise.patches.starlight.light.StarLightInterface.REGION_LIGHT_TICKET_LEVEL, ticketId);
                });
            }

            @Override
            public final int starlight$serverRelightChunks(final java.util.Collection<net.minecraft.world.level.ChunkPos> chunks0,
                                                           final java.util.function.Consumer<net.minecraft.world.level.ChunkPos> chunkLightCallback,
                                                           final java.util.function.IntConsumer onComplete) {
                final java.util.Set<net.minecraft.world.level.ChunkPos> chunks = new java.util.LinkedHashSet<>(chunks0);
                final java.util.Map<net.minecraft.world.level.ChunkPos, Long> ticketIds = new java.util.HashMap<>();
                final ServerLevel world = (ServerLevel)this.starlight$getLightEngine().getWorld();

                for (final java.util.Iterator<net.minecraft.world.level.ChunkPos> iterator = chunks.iterator(); iterator.hasNext();) {
                    final ChunkPos pos = iterator.next();

                    final Long id = ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkTaskScheduler.getNextChunkRelightId();
                    world.getChunkSource().addRegionTicket(ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkTaskScheduler.CHUNK_RELIGHT, pos, ca.spottedleaf.moonrise.patches.starlight.light.StarLightInterface.REGION_LIGHT_TICKET_LEVEL, id);
                    ticketIds.put(pos, id);

                    final ChunkAccess chunk = (ChunkAccess)world.getChunkSource().getChunkForLighting(pos.x, pos.z);
                    if (chunk == null || !chunk.isLightCorrect() || !chunk.getPersistedStatus().isOrAfter(net.minecraft.world.level.chunk.status.ChunkStatus.LIGHT)) {
                        // cannot relight this chunk
                        iterator.remove();
                        ticketIds.remove(pos);
                        world.getChunkSource().removeRegionTicket(ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkTaskScheduler.CHUNK_RELIGHT, pos, ca.spottedleaf.moonrise.patches.starlight.light.StarLightInterface.REGION_LIGHT_TICKET_LEVEL, id);
                        continue;
                    }
                }

                ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)world).moonrise$getChunkTaskScheduler().radiusAwareScheduler.queueInfiniteRadiusTask(() -> {
                    ThreadedLevelLightEngine.this.starlight$getLightEngine().relightChunks(
                        chunks,
                        (final ChunkPos pos) -> {
                            if (chunkLightCallback != null) {
                                chunkLightCallback.accept(pos);
                            }

                            ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)world).moonrise$getChunkTaskScheduler().scheduleChunkTask(pos.x, pos.z, () -> {
                                final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder chunkHolder = ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)world).moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(
                                    pos.x, pos.z
                                );

                                if (chunkHolder == null) {
                                    return;
                                }

                                final java.util.List<ServerPlayer> players = ((ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkSystemChunkHolder)chunkHolder.vanillaChunkHolder).moonrise$getPlayers(false);

                                if (players.isEmpty()) {
                                    return;
                                }

                                final net.minecraft.network.protocol.Packet<?> relightPacket = new net.minecraft.network.protocol.game.ClientboundLightUpdatePacket(
                                    pos, (ThreadedLevelLightEngine)(Object)ThreadedLevelLightEngine.this,
                                    null, null
                                );

                                for (final ServerPlayer player : players) {
                                    final net.minecraft.server.network.ServerGamePacketListenerImpl conn = player.connection;
                                    if (conn != null) {
                                        conn.send(relightPacket);
                                    }
                                }
                            });
                        },
                        (final int relight) -> {
                            if (onComplete != null) {
                                onComplete.accept(relight);
                            }

                            for (final java.util.Map.Entry<ChunkPos, Long> entry : ticketIds.entrySet()) {
                                world.getChunkSource().removeRegionTicket(
                                    ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkTaskScheduler.CHUNK_RELIGHT, entry.getKey(),
                                    ca.spottedleaf.moonrise.patches.starlight.light.StarLightInterface.REGION_LIGHT_TICKET_LEVEL, entry.getValue()
                                );
                            }
                        }
                    );
                });

                return chunks.size();
            }
            // Paper end - rewrite chunk system
        """);
        //? if >= 1.21.4 {
        source.replace("before ThreadedLevelLightEngine/<init>(LightChunkGetter, ChunkMap, boolean, ConsecutiveExecutor, ChunkTaskDispatcher)/use taskDispatcher", "tail ThreadedLevelLightEngine/<init>(LightChunkGetter, ChunkMap, boolean, ConsecutiveExecutor, ChunkTaskDispatcher)", """
                // Paper - rewrite chunk system
        """);
        //?} else {
        /*source.replace("before ThreadedLevelLightEngine/<init>(LightChunkGetter, ChunkMap, boolean, ConsecutiveExecutor, ChunkTaskDispatcher)/use executor", "tail ThreadedLevelLightEngine/<init>(LightChunkGetter, ChunkMap, boolean, ConsecutiveExecutor, ChunkTaskDispatcher)", """
                // Paper - rewrite chunk sytem
        """);
        *///?}
        source.replace("head ThreadedLevelLightEngine/checkBlock(BlockPos)/block", "tail ThreadedLevelLightEngine/checkBlock(BlockPos)", """
                // Paper start - rewrite chunk system
                final BlockPos posCopy = pos.immutable();
                this.queueTaskForSection(posCopy.getX() >> 4, posCopy.getY() >> 4, posCopy.getZ() >> 4, () -> {
                    return ThreadedLevelLightEngine.this.starlight$getLightEngine().blockChange(posCopy);
                });
                // Paper end - rewrite chunk system
        """);
        source.replace("head ThreadedLevelLightEngine/updateChunkStatus(ChunkPos)", "tail ThreadedLevelLightEngine/updateChunkStatus(ChunkPos)", """
                // Paper - rewrite chunk system
        """);
        source.replace("head ThreadedLevelLightEngine/updateSectionStatus(SectionPos, boolean)/block", "tail ThreadedLevelLightEngine/updateSectionStatus(SectionPos, boolean)",
        //? if >= 1.21.4 {
            """
                // Paper start - rewrite chunk system
                this.queueTaskForSection(pos.getX(), pos.getY(), pos.getZ(), () -> {
                    return ThreadedLevelLightEngine.this.starlight$getLightEngine().sectionChange(pos, isEmpty);
                });
                // Paper end - rewrite chunk system
        """);
        //?} else {
        /*    """
                // Paper start - rewrite chunk system
                this.queueTaskForSection(pos.getX(), pos.getY(), pos.getZ(), () -> {
                    return ThreadedLevelLightEngine.this.starlight$getLightEngine().sectionChange(pos, notReady);
                });
                // Paper end - rewrite chunk system
        """);
        *///?}
        source.replace("head ThreadedLevelLightEngine/propagateLightSources(ChunkPos)/block", "tail ThreadedLevelLightEngine/propagateLightSources(ChunkPos)", """
                // Paper - rewrite chunk system
        """);
        source.replace("head ThreadedLevelLightEngine/setLightEnabled(ChunkPos, boolean)/block", "tail ThreadedLevelLightEngine/setLightEnabled(ChunkPos, boolean)", """
                // Paper start - rewrite chunk system
        """);
        source.replace("head ThreadedLevelLightEngine/queueSectionData(LightLayer, SectionPos, DataLayer)/block", "tail ThreadedLevelLightEngine/queueSectionData(LightLayer, SectionPos, DataLayer)", """
                // Paper start - rewrite chunk system
        """);
        source.replace("head ThreadedLevelLightEngine/addTask(int, int, ThreadedLevelLightEngine.TaskType, Runnable)", "tail ThreadedLevelLightEngine/addTask(int, int, ThreadedLevelLightEngine.TaskType, Runnable)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ThreadedLevelLightEngine/addTask(int, int, IntSupplier, ThreadedLevelLightEngine.TaskType, Runnable)", "tail ThreadedLevelLightEngine/addTask(int, int, IntSupplier, ThreadedLevelLightEngine.TaskType, Runnable)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ThreadedLevelLightEngine/retainData(ChunkPos, boolean)/block", "tail ThreadedLevelLightEngine/retainData(ChunkPos, boolean)", """
                // Paper start - rewrite chunk system
        """);
        source.replace("head ThreadedLevelLightEngine/initializeLight(ChunkAccess, boolean)", "tail ThreadedLevelLightEngine/initializeLight(ChunkAccess, boolean)", """
                return CompletableFuture.completedFuture(chunk); // Paper start - rewrite chunk system
        """);
        source.replace("head ThreadedLevelLightEngine/lightChunk(ChunkAccess, boolean)", "tail ThreadedLevelLightEngine/lightChunk(ChunkAccess, boolean)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ThreadedLevelLightEngine/tryScheduleUpdate()", "tail ThreadedLevelLightEngine/tryScheduleUpdate()", """
                // Paper - rewrite chunk system
        """);
        source.replace("head ThreadedLevelLightEngine/runUpdate()", "tail ThreadedLevelLightEngine/runUpdate()", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ThreadedLevelLightEngine/waitForPendingTasks(int, int)", "tail ThreadedLevelLightEngine/waitForPendingTasks(int, int)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
    }
}
