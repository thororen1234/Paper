package io.papermc.paper.transforms.net.minecraft.world.level.chunk.storage;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityStorage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before EntityStorage/readChunkPos(CompoundTag)", "head EntityStorage/readChunkPos(CompoundTag)", """
            public static ChunkPos readChunkPos(CompoundTag chunkNbt) { // Paper - public
        """);
        source.replace("before EntityStorage/writeChunkPos(CompoundTag, ChunkPos)", "head EntityStorage/writeChunkPos(CompoundTag, ChunkPos)", """
            public static void writeChunkPos(CompoundTag chunkNbt, ChunkPos pos) { // Paper - public
        """);
        source.insert("after EntityStorage/storeEntities(ChunkEntities<Entity>)/listTag", """
                    final java.util.Map<net.minecraft.world.entity.EntityType<?>, Integer> savedEntityCounts = new java.util.HashMap<>(); // Paper - Entity load/save limit per chunk
        """);
        source.insert("after EntityStorage/storeEntities(ChunkEntities<Entity>)/entity", """
                        // Paper start - Entity load/save limit per chunk
                        final EntityType<?> entityType = entity.getType();
                        final int saveLimit = this.level.paperConfig().chunks.entityPerChunkSaveLimit.getOrDefault(entityType, -1);
                        if (saveLimit > -1) {
                            if (savedEntityCounts.getOrDefault(entityType, 0) >= saveLimit) {
                                return;
                            }
                            savedEntityCounts.merge(entityType, 1, Integer::sum);
                        }
                        // Paper end - Entity load/save limit per chunk
        """);
    }
}
