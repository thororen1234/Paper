package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ThreadedLevelLightEngine implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ThreadedLevelLightEngine/use AutoCloseable", """
        public class ThreadedLevelLightEngine extends LevelLightEngine implements AutoCloseable, ca.spottedleaf.moonrise.patches.starlight.light.StarLightLightingProvider { // Paper - rewrite chunk system
        """);
        source.replace("before ThreadedLevelLightEngine/consecutiveExecutor", "after ThreadedLevelLightEngine/lightTasks", "    // Paper - rewrite chunk sytem\n");
        source.replace("ThreadedLevelLightEngine/taskDispatcher", "    // Paper - rewrite chunk sytem\n");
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
                ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)world).moonrise$getChunkTaskScheduler().chunkHolderManager.addTicketAtLevel(ca.spottedleaf.moonrise.patches.starlight.light.StarLightInterface.CHUNK_WORK_TICKET, pos, ca.spottedleaf.moonrise.patches.starlight.light.StarLightInterface.LIGHT_TICKET_LEVEL, ticketId);

                scheduledTask.queueOrRunTask(() -> {
                    ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)world).moonrise$getChunkTaskScheduler().chunkHolderManager.removeTicketAtLevel(ca.spottedleaf.moonrise.patches.starlight.light.StarLightInterface.CHUNK_WORK_TICKET, pos, ca.spottedleaf.moonrise.patches.starlight.light.StarLightInterface.LIGHT_TICKET_LEVEL, ticketId);
                });
            }

            @Override
            public final int starlight$serverRelightChunks(final java.util.Collection<net.minecraft.world.level.ChunkPos> chunks0,
                                                           final java.util.function.Consumer<net.minecraft.world.level.ChunkPos> chunkLightCallback,
                                                           final java.util.function.IntConsumer onComplete) {
                final java.util.Set<net.minecraft.world.level.ChunkPos> chunks = new java.util.LinkedHashSet<>(chunks0);
                final java.util.Map<net.minecraft.world.level.ChunkPos, Long> ticketIds = new java.util.HashMap<>();
                final ServerLevel world = (ServerLevel)this.starlight$getLightEngine().getWorld();

                if (chunks.isEmpty()) {
                    if (onComplete != null) {
                        onComplete.accept(0);
                    }
                    return 0;
                }

                int minX = Integer.MAX_VALUE;
                int minZ = Integer.MAX_VALUE;
                int maxZ = Integer.MIN_VALUE;
                int maxX = Integer.MIN_VALUE;

                for (final java.util.Iterator<net.minecraft.world.level.ChunkPos> iterator = chunks.iterator(); iterator.hasNext();) {
                    final ChunkPos pos = iterator.next();

                    minX = Math.min(pos.x(), minX);
                    minZ = Math.min(pos.z(), minZ);
                    maxX = Math.max(pos.x(), maxX);
                    maxZ = Math.max(pos.z(), maxZ);

                    final Long id = ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkTaskScheduler.getNextChunkRelightId();
                    ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)world).moonrise$getChunkTaskScheduler().chunkHolderManager.addTicketAtLevel(ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkTaskScheduler.CHUNK_RELIGHT, pos, ca.spottedleaf.moonrise.patches.starlight.light.StarLightInterface.LIGHT_TICKET_LEVEL, id);
                    ticketIds.put(pos, id);

                    final ChunkAccess chunk = (ChunkAccess)world.getChunkSource().getChunkForLighting(pos.x(), pos.z());
                    if (chunk == null || !chunk.isLightCorrect() || !chunk.getPersistedStatus().isOrAfter(net.minecraft.world.level.chunk.status.ChunkStatus.LIGHT)) {
                        // cannot relight this chunk
                        iterator.remove();
                        ticketIds.remove(pos);
                        ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)world).moonrise$getChunkTaskScheduler().chunkHolderManager.removeTicketAtLevel(ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkTaskScheduler.CHUNK_RELIGHT, pos, ca.spottedleaf.moonrise.patches.starlight.light.StarLightInterface.LIGHT_TICKET_LEVEL, id);
                        continue;
                    }
                }

                ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)world).moonrise$getChunkTaskScheduler().radiusAwareScheduler.queueTask(minX, minZ, maxX, maxZ, () -> {
                    ThreadedLevelLightEngine.this.starlight$getLightEngine().relightChunks(
                        chunks,
                        (final ChunkPos pos) -> {
                            if (chunkLightCallback != null) {
                                chunkLightCallback.accept(pos);
                            }

                            ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)world).moonrise$getChunkTaskScheduler().scheduleChunkTask(pos.x(), pos.z(), () -> {
                                final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder chunkHolder = ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)world).moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(
                                    pos.x(), pos.z()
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
                                ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)world).moonrise$getChunkTaskScheduler().chunkHolderManager.removeTicketAtLevel(
                                    ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkTaskScheduler.CHUNK_RELIGHT, entry.getKey(),
                                    ca.spottedleaf.moonrise.patches.starlight.light.StarLightInterface.LIGHT_TICKET_LEVEL, entry.getValue()
                                );
                            }
                        }
                    );
                });

                return chunks.size();
            }
            // Paper end - rewrite chunk system
        """);
        source.replace("before ThreadedLevelLightEngine/<init>(LightChunkGetter, ChunkMap, boolean, ConsecutiveExecutor, ChunkTaskDispatcher)/use taskDispatcher", "after ThreadedLevelLightEngine/<init>(LightChunkGetter, ChunkMap, boolean, ConsecutiveExecutor, ChunkTaskDispatcher)/use consecutiveExecutor", """
                // Paper - rewrite chunk system
        """);
        source.replace("before ThreadedLevelLightEngine/checkBlock(BlockPos)/call immutable", "after ThreadedLevelLightEngine/checkBlock(BlockPos)/call addTask", """
                // Paper start - rewrite chunk system
                final BlockPos posCopy = pos.immutable();
                this.queueTaskForSection(posCopy.getX() >> 4, posCopy.getY() >> 4, posCopy.getZ() >> 4, () -> {
                    return ThreadedLevelLightEngine.this.starlight$getLightEngine().blockChange(posCopy);
                });
                // Paper end - rewrite chunk system
        """);
        source.replace("ThreadedLevelLightEngine/updateChunkStatus(ChunkPos)/call name", "        // Paper - rewrite chunk system\n");
        source.replace("ThreadedLevelLightEngine/updateSectionStatus(SectionPos, boolean)/call addTask", """
                // Paper start - rewrite chunk system
                this.queueTaskForSection(pos.getX(), pos.getY(), pos.getZ(), () -> {
                    return ThreadedLevelLightEngine.this.starlight$getLightEngine().sectionChange(pos, sectionEmpty);
                });
                // Paper end - rewrite chunk system
        """);
        source.replace("ThreadedLevelLightEngine/propagateLightSources(ChunkPos)/call addTask", "        // Paper - rewrite chunk system\n");
        source.replace("ThreadedLevelLightEngine/setLightEnabled(ChunkPos, boolean)/call addTask", "        // Paper - rewrite chunk system\n");
        source.replace("ThreadedLevelLightEngine/queueSectionData(LightLayer, SectionPos, DataLayer)/call addTask", "        // Paper - rewrite chunk system\n");
        source.replace("ThreadedLevelLightEngine/addTask(int, int, ThreadedLevelLightEngine.TaskType, Runnable)/call pack", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("ThreadedLevelLightEngine/addTask(int, int, IntSupplier, ThreadedLevelLightEngine.TaskType, Runnable)/call submit", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("ThreadedLevelLightEngine/retainData(ChunkPos, boolean)/call addTask", "        // Paper start - rewrite chunk system\n");
        source.replace("before ThreadedLevelLightEngine/initializeLight(ChunkAccess, boolean)/call getPos", "after ThreadedLevelLightEngine/initializeLight(ChunkAccess, boolean)/call supplyAsync", """
                return CompletableFuture.completedFuture(chunk); // Paper start - rewrite chunk system
        """);
        source.replace("before ThreadedLevelLightEngine/lightChunk(ChunkAccess, boolean)/call getPos", "after ThreadedLevelLightEngine/lightChunk(ChunkAccess, boolean)/call supplyAsync", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("ThreadedLevelLightEngine/tryScheduleUpdate()/if", "        // Paper - rewrite chunk system\n");
        source.replace("before ThreadedLevelLightEngine/runUpdate()/call min", "tail ThreadedLevelLightEngine/runUpdate()", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("ThreadedLevelLightEngine/waitForPendingTasks(int, int)/call addTask", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
    }
}
