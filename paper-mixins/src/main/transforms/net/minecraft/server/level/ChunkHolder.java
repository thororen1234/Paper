package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkHolder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ChunkHolder/use GenerationChunkHolder", """
        public class ChunkHolder extends GenerationChunkHolder implements ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkSystemChunkHolder { // Paper - rewrite chunk system
        """);
        source.replace("before ChunkHolder/fullChunkFuture", "after ChunkHolder/queueLevel", "    // Paper - rewrite chunk system\n");
        source.replace("ChunkHolder/onLevelChange", "    // Paper - rewrite chunk system\n");
        source.replace("before ChunkHolder/wasAccessibleSinceLastSave", "after ChunkHolder/saveSync", """
            // Paper - rewrite chunk system

            // Paper start - rewrite chunk system
            private ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder newChunkHolder;

            private static final ServerPlayer[] EMPTY_PLAYER_ARRAY = new ServerPlayer[0];
            private final ca.spottedleaf.moonrise.common.list.ReferenceList<ServerPlayer> playersSentChunkTo = new ca.spottedleaf.moonrise.common.list.ReferenceList<>(EMPTY_PLAYER_ARRAY);

            private ChunkMap getChunkMap() {
                return (ChunkMap)this.playerProvider;
            }

            @Override
            public final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder moonrise$getRealChunkHolder() {
                return this.newChunkHolder;
            }

            @Override
            public final void moonrise$setRealChunkHolder(final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder newChunkHolder) {
                this.newChunkHolder = newChunkHolder;
            }

            @Override
            public final void moonrise$addReceivedChunk(final ServerPlayer player) {
                if (!this.playersSentChunkTo.add(player)) {
                    throw new IllegalStateException("Already sent chunk " + this.pos + " in world '" + ca.spottedleaf.moonrise.common.util.WorldUtil.getWorldName(this.getChunkMap().level) + "' to player " + player);
                }
            }

            @Override
            public final void moonrise$removeReceivedChunk(final ServerPlayer player) {
                if (!this.playersSentChunkTo.remove(player)) {
                    throw new IllegalStateException("Already sent chunk " + this.pos + " in world '" + ca.spottedleaf.moonrise.common.util.WorldUtil.getWorldName(this.getChunkMap().level) + "' to player " + player);
                }
            }

            @Override
            public final boolean moonrise$hasChunkBeenSent() {
                return this.playersSentChunkTo.size() != 0;
            }

            @Override
            public final boolean moonrise$hasChunkBeenSent(final ServerPlayer to) {
                return this.playersSentChunkTo.contains(to);
            }

            @Override
            public final List<ServerPlayer> moonrise$getPlayers(final boolean onlyOnWatchDistanceEdge) {
                final List<ServerPlayer> ret = new java.util.ArrayList<>();
                final ServerPlayer[] raw = this.playersSentChunkTo.getRawDataUnchecked();
                for (int i = 0, len = this.playersSentChunkTo.size(); i < len; ++i) {
                    final ServerPlayer player = raw[i];
                    if (onlyOnWatchDistanceEdge && !((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.getChunkMap().level).moonrise$getPlayerChunkLoader().isChunkSent(player, this.pos.x(), this.pos.z(), onlyOnWatchDistanceEdge)) {
                        continue;
                    }
                    ret.add(player);
                }

                return ret;
            }

            @Override
            public final LevelChunk moonrise$getFullChunk() {
                if (this.newChunkHolder.isFullChunkReady()) {
                    if (this.newChunkHolder.getCurrentChunk() instanceof LevelChunk levelChunk) {
                        return levelChunk;
                    } // else: race condition: chunk unload
                }
                return null;
            }

            private boolean isRadiusLoaded(final int radius) {
                final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkHolderManager manager = ((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.getChunkMap().level).moonrise$getChunkTaskScheduler()
                    .chunkHolderManager;
                final ChunkPos pos = this.pos;
                final int chunkX = pos.x();
                final int chunkZ = pos.z();
                for (int dz = -radius; dz <= radius; ++dz) {
                    for (int dx = -radius; dx <= radius; ++dx) {
                        if ((dx | dz) == 0) {
                            continue;
                        }

                        final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder holder = manager.getChunkHolder(dx + chunkX, dz + chunkZ);

                        if (holder == null || !holder.isFullChunkReady()) {
                            return false;
                        }
                    }
                }

                return true;
            }
            // Paper end - rewrite chunk system
        """);
        source.replace("ChunkHolder/<init>(ChunkPos, int, LevelHeightAccessor, LevelLightEngine, ChunkHolder.LevelChangeListener, ChunkHolder.PlayerProvider)/use onLevelChange", """
                // Paper - rewrite chunk system
        """);
        source.replace("before ChunkHolder/<init>(ChunkPos, int, LevelHeightAccessor, LevelLightEngine, ChunkHolder.LevelChangeListener, ChunkHolder.PlayerProvider)/plus", "after ChunkHolder/<init>(ChunkPos, int, LevelHeightAccessor, LevelLightEngine, ChunkHolder.LevelChangeListener, ChunkHolder.PlayerProvider)/access queueLevel", """
                // Paper - rewrite chunk system
        """);
        source.insert("before ChunkHolder/getTickingChunkFuture()", """
            // CraftBukkit start
            public LevelChunk getFullChunkNow() {
                // Note: We use the oldTicketLevel for isLoaded checks.
                if (!this.newChunkHolder.isFullChunkReady()) return null; // Paper - rewrite chunk system
                return this.getFullChunkNowUnchecked();
            }

            public LevelChunk getFullChunkNowUnchecked() {
                return (LevelChunk) this.getChunkIfPresentUnchecked(ChunkStatus.FULL);
            }
            // CraftBukkit end

        """);
        source.replace("ChunkHolder/getTickingChunkFuture()/use this", "        throw new UnsupportedOperationException(); // Paper - rewrite chunk system\n");
        source.replace("ChunkHolder/getEntityTickingChunkFuture()/use this", "        throw new UnsupportedOperationException(); // Paper - rewrite chunk system\n");
        source.replace("ChunkHolder/getFullChunkFuture()/use this", "        throw new UnsupportedOperationException(); // Paper - rewrite chunk system\n");
        source.replace("before ChunkHolder/getTickingChunk()", "after ChunkHolder/getTickingChunk()/call orElse", """
            public final @Nullable LevelChunk getTickingChunk() { // Paper - final for inline
                // Paper start - rewrite chunk system
                if (this.newChunkHolder.isTickingReady()) {
                    if (this.newChunkHolder.getCurrentChunk() instanceof LevelChunk levelChunk) {
                        return levelChunk;
                    } // else: race condition: chunk unload
                }
                return null;
                // Paper end - rewrite chunk system
        """);
        source.replace("ChunkHolder/getChunkToSend()/call isDone", """
                // Paper start - rewrite chunk system
                final LevelChunk ret = this.moonrise$getFullChunk();
                if (ret != null && this.isRadiusLoaded(1)) {
                    return ret;
                }
                return null;
                // Paper end - rewrite chunk system
        """);
        source.replace("ChunkHolder/getSendSyncFuture()/use this", "        throw new UnsupportedOperationException(); // Paper - rewrite chunk system\n");
        source.replace("ChunkHolder/addSendDependency(CompletableFuture<?>)/if", "        throw new UnsupportedOperationException(); // Paper - rewrite chunk system\n");
        source.replace("ChunkHolder/getSaveSyncFuture()/use this", "        throw new UnsupportedOperationException(); // Paper - rewrite chunk system\n");
        source.replace("ChunkHolder/isReadyForSaving()/call isDone", "        throw new UnsupportedOperationException(); // Paper - rewrite chunk system\n");
        source.replace("ChunkHolder/addSaveDependency(CompletableFuture<?>)/if", "        throw new UnsupportedOperationException(); // Paper - rewrite chunk system\n");
        source.replace("ChunkHolder/blockChanged(BlockPos)/call getTickingChunk", """
                LevelChunk chunk = this.playersSentChunkTo.size() == 0 ? null : this.getChunkToSend(); // Paper - rewrite chunk system
        """);
        source.insert("before ChunkHolder/blockChanged(BlockPos)/changedBlocksInSection", """
                if (sectionIndex < 0 || sectionIndex >= this.changedBlocksPerSection.length) return false; // CraftBukkit - SPIGOT-6086, SPIGOT-6296
        """);
        source.replace("ChunkHolder/sectionLightChanged(LightLayer, int)/call getTickingChunk", """
                LevelChunk tickingChunk = this.playersSentChunkTo.size() == 0 ? null : this.getChunkToSend(); // Paper - rewrite chunk system
        """);
        source.replace("ChunkHolder/broadcastChanges(LevelChunk)/borderPlayers", """
                        List<ServerPlayer> borderPlayers = this.moonrise$getPlayers(true); // Paper - rewrite chunk system
        """);
        source.replace("ChunkHolder/broadcastChanges(LevelChunk)/players", """
                        List<ServerPlayer> players = this.moonrise$getPlayers(false); // Paper - rewrite chunk system
        """);
        source.replace("ChunkHolder/getTicketLevel()/use this", "        return this.newChunkHolder.getTicketLevel(); // Paper - rewrite chunk system\n");
        source.replace("ChunkHolder/getQueueLevel()/use this", "        throw new UnsupportedOperationException(); // Paper - rewrite chunk system\n");
        source.replace("ChunkHolder/setQueueLevel(int)/use this", "        throw new UnsupportedOperationException(); // Paper - rewrite chunk system\n");
        source.replace("ChunkHolder/setTicketLevel(int)/use this", "        // Paper - rewrite chunk system\n");
        source.replace("before ChunkHolder/scheduleFullChunkPromotion(ChunkMap, CompletableFuture<ChunkResult<LevelChunk>>, Executor, FullChunkStatus)/call cancel", "after ChunkHolder/scheduleFullChunkPromotion(ChunkMap, CompletableFuture<ChunkResult<LevelChunk>>, Executor, FullChunkStatus)/call complete", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("before ChunkHolder/demoteFullChunk(ChunkMap, FullChunkStatus)/call cancel", "after ChunkHolder/demoteFullChunk(ChunkMap, FullChunkStatus)/call onFullChunkStatusChange", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("before ChunkHolder/updateFutures(ChunkMap, Executor)", "after ChunkHolder/updateFutures(ChunkMap, Executor)/if [8/8]", """
            // CraftBukkit start
            // ChunkUnloadEvent: Called before the chunk is unloaded: isChunkLoaded is still true and chunk can still be modified by plugins.
            // SPIGOT-7780: Moved out of updateFutures to call all chunk unload events before calling updateHighestAllowedStatus for all chunks
            protected void callEventIfUnloading(ChunkMap chunkMap) {
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
            }
            // CraftBukkit end
        """);
        source.replace("before ChunkHolder/updateFutures(ChunkMap, Executor)/call onLevelChange", "tail ChunkHolder/updateFutures(ChunkMap, Executor)", """
            protected void updateFutures(final ChunkMap scheduler, final Executor mainThreadExecutor) {
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("ChunkHolder/wasAccessibleSinceLastSave()/use this", "        throw new UnsupportedOperationException(); // Paper - rewrite chunk system\n");
        source.replace("ChunkHolder/refreshAccessibility()/call isOrAfter", "        throw new UnsupportedOperationException(); // Paper - rewrite chunk system\n");
    }
}
