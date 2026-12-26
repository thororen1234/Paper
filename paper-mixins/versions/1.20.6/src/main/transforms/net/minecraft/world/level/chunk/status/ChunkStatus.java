package io.papermc.paper.transforms.net.minecraft.world.level.chunk.status;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkStatus implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head ChunkStatus", """
            static final ChunkStatus.LoadingTask PASSTHROUGH_LOAD_TASK = (WorldGenContext context, ChunkStatus status, ToFullChunk fullChunkConverter, ChunkAccess chunk) -> CompletableFuture.completedFuture(chunk); // Paper - rewrite chunk system
            protected static final java.util.List<ChunkStatus> statuses = new java.util.ArrayList<>(); // Paper - rewrite chunk system
        """);
        source.replace("ChunkStatus/null_literal", """
                "empty", null, -1, false, PRE_FEATURES, ChunkType.PROTOCHUNK, ChunkStatusTasks::generateEmpty, PASSTHROUGH_LOAD_TASK // Paper - rewrite chunk system
        """);
        source.replace("after ChunkStatus/member_reference [4/15]", "after ChunkStatus/member_reference [5/15]", """
                PASSTHROUGH_LOAD_TASK // Paper - rewrite chunk system
        """);
        source.replace("ChunkStatus/use STRUCTURE_REFERENCES", """
                "biomes", STRUCTURE_REFERENCES, 8, false, PRE_FEATURES, ChunkType.PROTOCHUNK, ChunkStatusTasks::generateBiomes, PASSTHROUGH_LOAD_TASK // Paper - rewrite chunk system
        """);
        source.replace("after ChunkStatus/modifiers [9/26]", "after ChunkStatus/int_literal [6/17]", """
                "noise", BIOMES, 8, false, PRE_FEATURES, ChunkType.PROTOCHUNK, ChunkStatusTasks::generateNoise, PASSTHROUGH_LOAD_TASK // Paper - rewrite chunk system
        """);
        source.replace("ChunkStatus/use NOISE", """
                "surface", NOISE, 8, false, PRE_FEATURES, ChunkType.PROTOCHUNK, ChunkStatusTasks::generateSurface, PASSTHROUGH_LOAD_TASK // Paper - rewrite chunk system
        """);
        source.replace("ChunkStatus/use SURFACE", """
                "carvers", SURFACE, 8, false, POST_FEATURES, ChunkType.PROTOCHUNK, ChunkStatusTasks::generateCarvers, PASSTHROUGH_LOAD_TASK // Paper - rewrite chunk system
        """);
        source.replace("after ChunkStatus/modifiers [12/26]", "after ChunkStatus/int_literal [9/17]", """
                "features", CARVERS, 8, false, POST_FEATURES, ChunkType.PROTOCHUNK, ChunkStatusTasks::generateFeatures, PASSTHROUGH_LOAD_TASK // Paper - rewrite chunk system
        """);
        source.replace("ChunkStatus/use LIGHT", """
                "spawn", LIGHT, 1, false, POST_FEATURES, ChunkType.PROTOCHUNK, ChunkStatusTasks::generateSpawn, PASSTHROUGH_LOAD_TASK // Paper - rewrite chunk system
        """);
        source.insert("after ChunkStatus/heightmapsAfter", """

            // Paper start - starlight
            public static ChunkStatus getStatus(String name) {
                try {
                    // We need this otherwise we return EMPTY for invalid names
                    ResourceLocation key = new ResourceLocation(name);
                    return BuiltInRegistries.CHUNK_STATUS.getOptional(key).orElse(null);
                } catch (Exception ex) {
                    return null; // invalid name
                }
            }
            // Paper end - starlight
            // Paper start - rewrite chunk system
            public boolean isParallelCapable; // Paper
            public int writeRadius = -1;
            public int loadRange = 0;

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
        source.insert("tail ChunkStatus/<init>(ChunkStatus, int, boolean, EnumSet<Heightmap.Types>, ChunkType, ChunkStatus.GenerationTask, ChunkStatus.LoadingTask)", """
                // Paper start
                this.nextStatus = this;
                if (statuses.size() > 0) {
                    statuses.get(statuses.size() - 1).nextStatus = this;
                }
                statuses.add(this);
                // Paper end
        """);
    }
}
