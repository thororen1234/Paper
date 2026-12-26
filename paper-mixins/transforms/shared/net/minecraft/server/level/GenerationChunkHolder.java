package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GenerationChunkHolder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before GenerationChunkHolder/annotation", "after GenerationChunkHolder/generationSaveSyncFuture", "    // Paper - rewrite chunk system\n");
        source.replace("before GenerationChunkHolder/scheduleChunkGenerationTask(ChunkStatus, ChunkMap)/call isStatusDisallowed", "tail GenerationChunkHolder/scheduleChunkGenerationTask(ChunkStatus, ChunkMap)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        if (source.version().equals("26.3")) {
            source.replace("GenerationChunkHolder/applyStep(ChunkStep, GeneratingChunkMap, StaticCache2D<GenerationChunkHolder>)/if [1/2]", """
                    throw new UnsupportedOperationException(); // Paper - rewrite chunk system
            """);
        } else {
            source.replace("GenerationChunkHolder/applyStep(ChunkStep, GeneratingChunkMap, StaticCache2D<GenerationChunkHolder>)/if [1/3]", """
                    throw new UnsupportedOperationException(); // Paper - rewrite chunk system
            """);
        }
        source.replace("before GenerationChunkHolder/updateHighestAllowedStatus(ChunkMap)/oldStatus", "tail GenerationChunkHolder/updateHighestAllowedStatus(ChunkMap)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("before GenerationChunkHolder/replaceProtoChunk(ImposterProtoChunk)/call of", "after GenerationChunkHolder/replaceProtoChunk(ImposterProtoChunk)/for_loop", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("GenerationChunkHolder/removeTask(ChunkGenerationTask)/call compareAndSet", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("before GenerationChunkHolder/rescheduleChunkTask(ChunkMap, ChunkStatus)/newTask", "tail GenerationChunkHolder/rescheduleChunkTask(ChunkMap, ChunkStatus)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("after GenerationChunkHolder/getOrCreateFuture(ChunkStatus)/status", "tail GenerationChunkHolder/getOrCreateFuture(ChunkStatus)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("before GenerationChunkHolder/failAndClearPendingFuturesBetween(ChunkStatus, ChunkStatus)/plus", "after GenerationChunkHolder/failAndClearPendingFuturesBetween(ChunkStatus, ChunkStatus)/for_loop", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("GenerationChunkHolder/failAndClearPendingFuture(int, CompletableFuture<ChunkResult<ChunkAccess>>)/if", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("before GenerationChunkHolder/completeFuture(ChunkStatus, ChunkAccess)/call of", "after GenerationChunkHolder/completeFuture(ChunkStatus, ChunkAccess)/while_loop", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("after GenerationChunkHolder/findHighestStatusWithPendingFuture(ChunkStatus)/newStatus", "tail GenerationChunkHolder/findHighestStatusWithPendingFuture(ChunkStatus)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("before GenerationChunkHolder/acquireStatusBump(ChunkStatus)/call getParent", "after GenerationChunkHolder/acquireStatusBump(ChunkStatus)/if", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("before GenerationChunkHolder/isStatusDisallowed(ChunkStatus)/highestAllowedStatus", "after GenerationChunkHolder/isStatusDisallowed(ChunkStatus)/call isAfter", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("GenerationChunkHolder/increaseGenerationRefCount()/if", "        throw new UnsupportedOperationException(); // Paper - rewrite chunk system\n");
        source.replace("before GenerationChunkHolder/decreaseGenerationRefCount()/future", "tail GenerationChunkHolder/decreaseGenerationRefCount()", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("before GenerationChunkHolder/getChunkIfPresentUnchecked(ChunkStatus)/call get", "after GenerationChunkHolder/getChunkIfPresentUnchecked(ChunkStatus)/call orElse", """
                // Paper start - rewrite chunk system
                return ((ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkSystemChunkHolder)(Object)this).moonrise$getRealChunkHolder().getChunkIfPresentUnchecked(status);
                // Paper end - rewrite chunk system
        """);
        source.replace("GenerationChunkHolder/getChunkIfPresent(ChunkStatus)/call isStatusDisallowed", """
                // Paper start - rewrite chunk system
                return ((ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkSystemChunkHolder)(Object)this).moonrise$getRealChunkHolder().getChunkIfPresent(status);
                // Paper end - rewrite chunk system
        """);
        source.replace("before GenerationChunkHolder/getLatestChunk()/call get", "after GenerationChunkHolder/getLatestChunk()/call getParent", """
                // Paper start - rewrite chunk system
                final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder.ChunkCompletion lastCompletion = ((ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkSystemChunkHolder)(Object)this).moonrise$getRealChunkHolder().getLastChunkCompletion();
                return lastCompletion == null ? null : lastCompletion.chunk();
                // Paper end - rewrite chunk system
        """);
        source.replace("before GenerationChunkHolder/getPersistedStatus()/call get", "after GenerationChunkHolder/getPersistedStatus()/call getPersistedStatus", """
                // Paper start - rewrite chunk system
                final ChunkAccess chunk = this.getLatestChunk();
                return chunk == null ? null : chunk.getPersistedStatus();
                // Paper end - rewrite chunk system
        """);
        source.replace("GenerationChunkHolder/getFullStatus()/call fullStatus", """
                return ((ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkSystemChunkHolder)(Object)this).moonrise$getRealChunkHolder().getChunkStatus(); // Paper - rewrite chunk system
        """);
        source.replace("before GenerationChunkHolder/getAllFutures()/result", "after GenerationChunkHolder/getAllFutures()/return", """
                throw new UnsupportedOperationException();  // Paper - rewrite chunk system
        """);
        source.replace("before GenerationChunkHolder/getLatestStatus()/call get", "after GenerationChunkHolder/getLatestStatus()/call getParent", """
                // Paper start - rewrite chunk system
                final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder.ChunkCompletion lastCompletion = ((ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkSystemChunkHolder)(Object)this).moonrise$getRealChunkHolder().getLastChunkCompletion();
                return lastCompletion == null ? null : lastCompletion.genStatus();
                // Paper end - rewrite chunk system
        """);
    }
}
