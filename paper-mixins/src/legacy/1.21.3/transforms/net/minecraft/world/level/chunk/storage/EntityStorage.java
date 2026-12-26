package io.papermc.paper.transforms.net.minecraft.world.level.chunk.storage;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityStorage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.21.4 {
        source.replace("before EntityStorage/readChunkPos(CompoundTag)", "after EntityStorage/readChunkPos(CompoundTag)/tag", """
            public static ChunkPos readChunkPos(CompoundTag tag) { // Paper - public
        """);
        //?} else {
        /*source.replace("before EntityStorage/readChunkPos(CompoundTag)", "after EntityStorage/readChunkPos(CompoundTag)/chunkNbt", """
            public static ChunkPos readChunkPos(CompoundTag chunkNbt) { // Paper - public
        """);
        *///?}
        source.replace("before EntityStorage/writeChunkPos(CompoundTag, ChunkPos)", "after EntityStorage/writeChunkPos(CompoundTag, ChunkPos)/pos",
        //? if >= 1.21.4 {
            """
            public static void writeChunkPos(CompoundTag tag, ChunkPos pos) { // Paper - public
        """);
        //?} else {
        /*    """
            public static void writeChunkPos(CompoundTag chunkNbt, ChunkPos pos) { // Paper - public
        """);
        *///?}
        source.insert("before EntityStorage/storeEntities(ChunkEntities<Entity>)/entity", """
                    final java.util.Map<net.minecraft.world.entity.EntityType<?>, Integer> savedEntityCounts = new java.util.HashMap<>(); // Paper - Entity load/save limit per chunk
        """);
        source.insert(
            //? if >= 1.21.4 {
            "before EntityStorage/storeEntities(ChunkEntities<Entity>)/compoundTag1",
            //?} else {
            /*"before EntityStorage/storeEntities(ChunkEntities<Entity>)/compoundTagx",
            *///?}
            """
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
