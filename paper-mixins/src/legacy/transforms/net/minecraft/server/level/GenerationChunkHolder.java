package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GenerationChunkHolder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.21.3 {
            "before GenerationChunkHolder/annotation", "after GenerationChunkHolder/use Void",
            //?} else {
            /*"after GenerationChunkHolder/pos", "after GenerationChunkHolder/new AtomicInteger",
            *///?}
            """
            // Paper - rewrite chunk system
        """);
        source.replace("head GenerationChunkHolder/scheduleChunkGenerationTask(ChunkStatus, ChunkMap)", "tail GenerationChunkHolder/scheduleChunkGenerationTask(ChunkStatus, ChunkMap)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head GenerationChunkHolder/applyStep(ChunkStep, GeneratingChunkMap, StaticCache2D<GenerationChunkHolder>)", "tail GenerationChunkHolder/applyStep(ChunkStep, GeneratingChunkMap, StaticCache2D<GenerationChunkHolder>)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head GenerationChunkHolder/updateHighestAllowedStatus(ChunkMap)", "tail GenerationChunkHolder/updateHighestAllowedStatus(ChunkMap)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head GenerationChunkHolder/replaceProtoChunk(ImposterProtoChunk)", "tail GenerationChunkHolder/replaceProtoChunk(ImposterProtoChunk)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head GenerationChunkHolder/removeTask(ChunkGenerationTask)", "tail GenerationChunkHolder/removeTask(ChunkGenerationTask)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head GenerationChunkHolder/rescheduleChunkTask(ChunkMap, ChunkStatus)", "tail GenerationChunkHolder/rescheduleChunkTask(ChunkMap, ChunkStatus)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head GenerationChunkHolder/getOrCreateFuture(ChunkStatus)", "tail GenerationChunkHolder/getOrCreateFuture(ChunkStatus)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head GenerationChunkHolder/failAndClearPendingFuturesBetween(ChunkStatus, ChunkStatus)", "tail GenerationChunkHolder/failAndClearPendingFuturesBetween(ChunkStatus, ChunkStatus)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head GenerationChunkHolder/failAndClearPendingFuture(int, CompletableFuture<ChunkResult<ChunkAccess>>)", "tail GenerationChunkHolder/failAndClearPendingFuture(int, CompletableFuture<ChunkResult<ChunkAccess>>)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head GenerationChunkHolder/completeFuture(ChunkStatus, ChunkAccess)", "tail GenerationChunkHolder/completeFuture(ChunkStatus, ChunkAccess)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("after GenerationChunkHolder/findHighestStatusWithPendingFuture(ChunkStatus)/modifiers", "tail GenerationChunkHolder/findHighestStatusWithPendingFuture(ChunkStatus)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head GenerationChunkHolder/acquireStatusBump(ChunkStatus)", "tail GenerationChunkHolder/acquireStatusBump(ChunkStatus)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head GenerationChunkHolder/isStatusDisallowed(ChunkStatus)", "tail GenerationChunkHolder/isStatusDisallowed(ChunkStatus)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head GenerationChunkHolder/increaseGenerationRefCount()", "tail GenerationChunkHolder/increaseGenerationRefCount()", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head GenerationChunkHolder/decreaseGenerationRefCount()", "tail GenerationChunkHolder/decreaseGenerationRefCount()", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        //? if < 1.21.3 {
        /*source.replace("head GenerationChunkHolder/getGenerationRefCount()", "tail GenerationChunkHolder/getGenerationRefCount()", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        *///?}
        source.replace("head GenerationChunkHolder/getChunkIfPresentUnchecked(ChunkStatus)/block", "tail GenerationChunkHolder/getChunkIfPresentUnchecked(ChunkStatus)",
        //? if >= 1.21.4 {
            """
                // Paper start - rewrite chunk system
                return ((ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkSystemChunkHolder)(Object)this).moonrise$getRealChunkHolder().getChunkIfPresentUnchecked(status);
                // Paper end - rewrite chunk system
        """);
        //?} else {
        /*    """
                // Paper start - rewrite chunk system
                return ((ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkSystemChunkHolder)(Object)this).moonrise$getRealChunkHolder().getChunkIfPresentUnchecked(requestedStatus);
                // Paper end - rewrite chunk system
        """);
        *///?}
        source.replace("head GenerationChunkHolder/getChunkIfPresent(ChunkStatus)/block", "tail GenerationChunkHolder/getChunkIfPresent(ChunkStatus)",
        //? if >= 1.21.4 {
            """
                // Paper start - rewrite chunk system
                return ((ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkSystemChunkHolder)(Object)this).moonrise$getRealChunkHolder().getChunkIfPresent(status);
                // Paper end - rewrite chunk system
        """);
        source.replace("before GenerationChunkHolder/getLatestChunk()/call get", "tail GenerationChunkHolder/getLatestChunk()",
        //?} else if >= 1.21.3 {
        /*    """
                // Paper start - rewrite chunk system
                return ((ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkSystemChunkHolder)(Object)this).moonrise$getRealChunkHolder().getChunkIfPresent(requestedStatus);
                // Paper end - rewrite chunk system
        """);
        source.replace("before GenerationChunkHolder/getLatestChunk()/call get", "tail GenerationChunkHolder/getLatestChunk()",
        *///?} else {
        /*    """
                // Paper start - rewrite chunk system
                return ((ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkSystemChunkHolder)(Object)this).moonrise$getRealChunkHolder().getChunkIfPresent(requestedStatus);
                // Paper end - rewrite chunk system
        """);
        source.replace("after GenerationChunkHolder/getLatestChunk()/modifiers", "tail GenerationChunkHolder/getLatestChunk()",
        *///?}
            """
                // Paper start - rewrite chunk system
                final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder.ChunkCompletion lastCompletion = ((ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkSystemChunkHolder)(Object)this).moonrise$getRealChunkHolder().getLastChunkCompletion();
                return lastCompletion == null ? null : lastCompletion.chunk();
                // Paper end - rewrite chunk system
        """);
        source.replace("head GenerationChunkHolder/getPersistedStatus()/block", "tail GenerationChunkHolder/getPersistedStatus()", """
                // Paper start - rewrite chunk system
                final ChunkAccess chunk = this.getLatestChunk();
                return chunk == null ? null : chunk.getPersistedStatus();
                // Paper end - rewrite chunk system
        """);
        source.replace("head GenerationChunkHolder/getFullStatus()", "tail GenerationChunkHolder/getFullStatus()", """
                return ((ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkSystemChunkHolder)(Object)this).moonrise$getRealChunkHolder().getChunkStatus(); // Paper - rewrite chunk system
        """);
        source.replace("before GenerationChunkHolder/getAllFutures()/list", "tail GenerationChunkHolder/getAllFutures()", """
                throw new UnsupportedOperationException();  // Paper - rewrite chunk system
        """);
        source.replace("before GenerationChunkHolder/getLatestStatus()/i", "tail GenerationChunkHolder/getLatestStatus()", """
                // Paper start - rewrite chunk system
                final ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder.ChunkCompletion lastCompletion = ((ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkSystemChunkHolder)(Object)this).moonrise$getRealChunkHolder().getLastChunkCompletion();
                return lastCompletion == null ? null : lastCompletion.genStatus();
                // Paper end - rewrite chunk system
        """);
    }
}
