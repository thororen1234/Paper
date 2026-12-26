package io.papermc.paper.transforms.net.minecraft.world.level.chunk.storage;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityStorage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EntityStorage/storeEntities(ChunkEntities<Entity>)/call forEach", """
                        final java.util.Map<net.minecraft.world.entity.EntityType<?>, Integer> savedEntityCounts = new java.util.HashMap<>(); // Paper - Entity load/save limit per chunk
        """);
        source.insert("before EntityStorage/storeEntities(ChunkEntities<Entity>)/call forChild", """
                            // Paper start - Entity load/save limit per chunk
                            final EntityType<?> entityType = e.getType();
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
