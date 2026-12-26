package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;
import io.papermc.paper.structural.shared.ChunkHolderEdits;

public final class ChunkHolder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ChunkHolder", "after ChunkHolder/use GenerationChunkHolder", """
        public class ChunkHolder extends GenerationChunkHolder implements ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkSystemChunkHolder { // Paper - rewrite chunk system
        """);
        source.replace("before ChunkHolder/fullChunkFuture", "after ChunkHolder/queueLevel", """
            // Paper - rewrite chunk system
        """);
        source.replace("ChunkHolder/onLevelChange", """
            // Paper - rewrite chunk system
        """);
        ChunkHolderEdits.addChunkSystemState(source, "before ChunkHolder/wasAccessibleSinceLastSave", "after ChunkHolder/saveSync");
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
        source.replace("head ChunkHolder/addSendDependency(CompletableFuture<?>)", "tail ChunkHolder/addSendDependency(CompletableFuture<?>)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkHolder/getSaveSyncFuture()", "tail ChunkHolder/getSaveSyncFuture()", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkHolder/isReadyForSaving()", "tail ChunkHolder/isReadyForSaving()", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("before ChunkHolder/addSaveDependency(CompletableFuture<?>)/if", "tail ChunkHolder/addSaveDependency(CompletableFuture<?>)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkHolder/blockChanged(BlockPos)", "after ChunkHolder/blockChanged(BlockPos)/tickingChunk", """
                LevelChunk tickingChunk = this.playersSentChunkTo.size() == 0 ? null : this.getChunkToSend(); // Paper - rewrite chunk system
        """);
        source.insert("after ChunkHolder/blockChanged(BlockPos)/call getY", """
                    if (sectionIndex < 0 || sectionIndex >= this.changedBlocksPerSection.length) return false; // CraftBukkit - SPIGOT-6086, SPIGOT-6296
        """);
        source.replace("ChunkHolder/sectionLightChanged(LightLayer, int)/tickingChunk", """
                    LevelChunk tickingChunk = this.playersSentChunkTo.size() == 0 ? null : this.getChunkToSend(); // Paper - rewrite chunk system
        """);
        source.replace("after ChunkHolder/broadcastChanges(LevelChunk)/conditional_or", "after ChunkHolder/broadcastChanges(LevelChunk)/players [1/2]", """
                        List<ServerPlayer> players = this.moonrise$getPlayers(true); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkHolder/broadcastChanges(LevelChunk)/block [5/10]", "after ChunkHolder/broadcastChanges(LevelChunk)/players [2/2]", """
                        List<ServerPlayer> players = this.moonrise$getPlayers(false); // Paper - rewrite chunk system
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
        source.replace("head ChunkHolder/scheduleFullChunkPromotion(ChunkMap, CompletableFuture<ChunkResult<LevelChunk>>, Executor, FullChunkStatus)/block", "tail ChunkHolder/scheduleFullChunkPromotion(ChunkMap, CompletableFuture<ChunkResult<LevelChunk>>, Executor, FullChunkStatus)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head ChunkHolder/demoteFullChunk(ChunkMap, FullChunkStatus)", "tail ChunkHolder/demoteFullChunk(ChunkMap, FullChunkStatus)", """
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
        source.replace("before ChunkHolder/updateFutures(ChunkMap, Executor)/access pos", "tail ChunkHolder/updateFutures(ChunkMap, Executor)", """
            protected void updateFutures(ChunkMap chunkMap, Executor executor) {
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
