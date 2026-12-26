package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkStatus implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head ChunkStatus", """

            // Paper start - rewrite chunk system
            public boolean isParallelCapable; // Paper
            public int writeRadius = -1;
            public int loadRange = 0;

            protected static final java.util.List<ChunkStatus> statuses = new java.util.ArrayList<>();

            private ChunkStatus nextStatus;

            public final ChunkStatus getNextStatus() {
                return this.nextStatus;
            }

            public final boolean isEmptyLoadStatus() {
                return this.loadingTask == PASSTHROUGH_LOAD_TASK;
            }

            public final boolean isEmptyGenStatus() {
                return this == ChunkStatus.EMPTY;
            }

            public final java.util.concurrent.atomic.AtomicBoolean warnedAboutNoImmediateComplete = new java.util.concurrent.atomic.AtomicBoolean();
            // Paper end - rewrite chunk system
        """);
        source.replace("before ChunkStatus/initializeLight(ThreadedLevelLightEngine, ChunkAccess)/return", "tail ChunkStatus/initializeLight(ThreadedLevelLightEngine, ChunkAccess)", """
                return CompletableFuture.completedFuture(Either.left(chunk)); // Paper - rewrite chunk system
        """);
        source.replace("before ChunkStatus/lightChunk(ThreadedLevelLightEngine, ChunkAccess)/return", "tail ChunkStatus/lightChunk(ThreadedLevelLightEngine, ChunkAccess)", """
                return CompletableFuture.completedFuture(Either.left(chunk)); // Paper - rewrite chunk system
        """);
        source.insert("tail ChunkStatus/<init>(ChunkStatus, int, boolean, EnumSet<Heightmap.Types>, ChunkStatus.ChunkType, ChunkStatus.GenerationTask, ChunkStatus.LoadingTask)", """
                // Paper start
                this.nextStatus = this;
                if (statuses.size() > 0) {
                    statuses.get(statuses.size() - 1).nextStatus = this;
                }
                statuses.add(this);
                // Paper end
        """);
        source.insert("before ChunkStatus/byName(String)", """
            // Paper start
            public static ChunkStatus getStatus(String name) {
                try {
                    // We need this otherwise we return EMPTY for invalid names
                    ResourceLocation key = new ResourceLocation(name);
                    return BuiltInRegistries.CHUNK_STATUS.getOptional(key).orElse(null);
                } catch (Exception ex) {
                    return null; // invalid name
                }
            }
            // Paper end
        """);
    }
}
