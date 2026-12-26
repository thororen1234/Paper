package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkHolder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ChunkHolder", "head ChunkHolder", """
        public class ChunkHolder extends GenerationChunkHolder implements ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkSystemChunkHolder { // Paper - rewrite chunk system
        """);
        source.replace("before ChunkHolder/fullChunkFuture", "after ChunkHolder/queueLevel", """
            // Paper - rewrite chunk system
        """);
        source.replace("after ChunkHolder/lightEngine", "after ChunkHolder/onLevelChange", """
            // Paper - rewrite chunk system
        """);
        source.replace("after ChunkHolder/playerProvider", "after ChunkHolder/saveSync", """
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
                    if (onlyOnWatchDistanceEdge && !((ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemServerLevel)this.getChunkMap().level).moonrise$getPlayerChunkLoader().isChunkSent(player, this.pos.x, this.pos.z, onlyOnWatchDistanceEdge)) {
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
                final int chunkX = pos.x;
                final int chunkZ = pos.z;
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
        source.replace("after ChunkHolder/<init>(ChunkPos, int, LevelHeightAccessor, LevelLightEngine, ChunkHolder.LevelChangeListener, ChunkHolder.PlayerProvider)/call super", "after ChunkHolder/<init>(ChunkPos, int, LevelHeightAccessor, LevelLightEngine, ChunkHolder.LevelChangeListener, ChunkHolder.PlayerProvider)/access entityTickingChunkFuture", """
                // Paper - rewrite chunk system
        """);
        source.replace("after ChunkHolder/<init>(ChunkPos, int, LevelHeightAccessor, LevelLightEngine, ChunkHolder.LevelChangeListener, ChunkHolder.PlayerProvider)/access skyChangedLightSectionFilter", "after ChunkHolder/<init>(ChunkPos, int, LevelHeightAccessor, LevelLightEngine, ChunkHolder.LevelChangeListener, ChunkHolder.PlayerProvider)/access saveSync", """
                // Paper - rewrite chunk system
        """);
        source.replace("after ChunkHolder/<init>(ChunkPos, int, LevelHeightAccessor, LevelLightEngine, ChunkHolder.LevelChangeListener, ChunkHolder.PlayerProvider)/access lightEngine", "after ChunkHolder/<init>(ChunkPos, int, LevelHeightAccessor, LevelLightEngine, ChunkHolder.LevelChangeListener, ChunkHolder.PlayerProvider)/access onLevelChange", """
                // Paper - rewrite chunk system
        """);
        source.replace("before ChunkHolder/<init>(ChunkPos, int, LevelHeightAccessor, LevelLightEngine, ChunkHolder.LevelChangeListener, ChunkHolder.PlayerProvider)/plus", "before ChunkHolder/<init>(ChunkPos, int, LevelHeightAccessor, LevelLightEngine, ChunkHolder.LevelChangeListener, ChunkHolder.PlayerProvider)/call setTicketLevel", """
                // Paper - rewrite chunk system
        """);
        source.replace("ChunkHolder/getFullChunkNow()/if", """
                if (!this.newChunkHolder.isFullChunkReady()) return null; // Paper - rewrite chunk system
        """);
        source.replace("head ChunkHolder/getTickingChunkFuture()", "tail ChunkHolder/getTickingChunkFuture()", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkHolder/getEntityTickingChunkFuture()", "tail ChunkHolder/getEntityTickingChunkFuture()", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkHolder/getFullChunkFuture()", "tail ChunkHolder/getFullChunkFuture()", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkHolder/getTickingChunk()", "tail ChunkHolder/getTickingChunk()", """
            public final LevelChunk getTickingChunk() { // Paper - final for inline
                // Paper start - rewrite chunk system
                if (this.newChunkHolder.isTickingReady()) {
                    if (this.newChunkHolder.getCurrentChunk() instanceof LevelChunk levelChunk) {
                        return levelChunk;
                    } // else: race condition: chunk unload
                }
                return null;
                // Paper end - rewrite chunk system
        """);
        source.replace("head ChunkHolder/getChunkToSend()/block", "tail ChunkHolder/getChunkToSend()", """
                // Paper start - rewrite chunk system
                final LevelChunk ret = this.moonrise$getFullChunk();
                if (ret != null && this.isRadiusLoaded(1)) {
                    return ret;
                }
                return null;
                // Paper end - rewrite chunk system
        """);
        source.replace("head ChunkHolder/getSendSyncFuture()", "tail ChunkHolder/getSendSyncFuture()", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkHolder/addSendDependency(CompletableFuture<?>)", "after ChunkHolder/addSendDependency(CompletableFuture<?>)/if", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkHolder/getSaveSyncFuture()", "tail ChunkHolder/getSaveSyncFuture()", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkHolder/isReadyForSaving()", "tail ChunkHolder/isReadyForSaving()", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkHolder/addSaveDependency(CompletableFuture<?>)", "after ChunkHolder/addSaveDependency(CompletableFuture<?>)/if", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkHolder/blockChanged(BlockPos)", "after ChunkHolder/blockChanged(BlockPos)/chunk", """
                LevelChunk chunk = this.playersSentChunkTo.size() == 0 ? null : this.getChunkToSend(); // Paper - rewrite chunk system
        """);
        source.replace("ChunkHolder/sectionLightChanged(LightLayer, int)/chunk", """
                    LevelChunk chunk = this.getChunkToSend(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkHolder/broadcastChanges(LevelChunk)/block [3/11]", "before ChunkHolder/broadcastChanges(LevelChunk)/if [3/7]", """
                        list = this.moonrise$getPlayers(true); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkHolder/broadcastChanges(LevelChunk)/block [5/11]", "after ChunkHolder/broadcastChanges(LevelChunk)/assignment [2/4]", """
                        list = this.moonrise$getPlayers(false); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkHolder/getTicketLevel()/block", "tail ChunkHolder/getTicketLevel()", """
                return this.newChunkHolder.getTicketLevel(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkHolder/getQueueLevel()/block", "tail ChunkHolder/getQueueLevel()", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkHolder/setQueueLevel(int)", "tail ChunkHolder/setQueueLevel(int)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkHolder/setTicketLevel(int)", "tail ChunkHolder/setTicketLevel(int)", """
                // Paper - rewrite chunk system
        """);
        source.replace("head ChunkHolder/scheduleFullChunkPromotion(ChunkMap, CompletableFuture<ChunkResult<LevelChunk>>, Executor, FullChunkStatus)", "tail ChunkHolder/scheduleFullChunkPromotion(ChunkMap, CompletableFuture<ChunkResult<LevelChunk>>, Executor, FullChunkStatus)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkHolder/demoteFullChunk(ChunkMap, FullChunkStatus)", "tail ChunkHolder/demoteFullChunk(ChunkMap, FullChunkStatus)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("after ChunkHolder/demoteFullChunk(ChunkMap, FullChunkStatus)", "before ChunkHolder/updateFutures(ChunkMap, Executor)", """

        """);
        source.replace("head ChunkHolder/updateFutures(ChunkMap, Executor)", "tail ChunkHolder/updateFutures(ChunkMap, Executor)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkHolder/wasAccessibleSinceLastSave()", "tail ChunkHolder/wasAccessibleSinceLastSave()", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkHolder/refreshAccessibility()", "tail ChunkHolder/refreshAccessibility()", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
    }
}
