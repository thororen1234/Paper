package io.papermc.paper.transforms.net.minecraft.world.level.chunk.status;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkStatusTasks implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ChunkStatusTasks/loadPassThrough(WorldGenContext, ChunkStatus, ToFullChunk, ChunkAccess)", "tail ChunkStatusTasks/loadPassThrough(WorldGenContext, ChunkStatus, ToFullChunk, ChunkAccess)", """
            @io.papermc.paper.annotation.DoNotUse @Deprecated(forRemoval = true) // Paper - rewrite chunk system - use ChunkStatus.PASSTHROUGH_LOAD_TASK instead
            static CompletableFuture<ChunkAccess> loadPassThrough(WorldGenContext context, ChunkStatus status, ToFullChunk fullChunkConverter, ChunkAccess chunk) { // Paper - rewrite chunk system - diff on change
                return CompletableFuture.completedFuture(chunk); // Paper - rewrite chunk system - diff on change
        """);
        source.replace("before ChunkStatusTasks/initializeLight(ThreadedLevelLightEngine, ChunkAccess)/return", "tail ChunkStatusTasks/initializeLight(ThreadedLevelLightEngine, ChunkAccess)", """
                return CompletableFuture.completedFuture(chunk); // Paper - rewrite chunk system
        """);
        source.replace("before ChunkStatusTasks/lightChunk(ThreadedLevelLightEngine, ChunkAccess)/return", "tail ChunkStatusTasks/lightChunk(ThreadedLevelLightEngine, ChunkAccess)", """
                return CompletableFuture.completedFuture(chunk); // Paper - rewrite chunk system
        """);
    }
}
