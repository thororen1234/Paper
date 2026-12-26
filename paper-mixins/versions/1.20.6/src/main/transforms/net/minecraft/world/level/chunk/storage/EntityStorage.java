package io.papermc.paper.transforms.net.minecraft.world.level.chunk.storage;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityStorage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after EntityStorage/level", "before EntityStorage/emptyChunks", """
            // Paper - rewrite chunk system
        """);
        source.replace("after EntityStorage/emptyChunks", "after EntityStorage/entityDeserializerQueue", """
            // Paper - rewrite chunk system
        """);
        source.replace("head EntityStorage/<init>(SimpleRegionStorage, ServerLevel, Executor)", "before EntityStorage/<init>(SimpleRegionStorage, ServerLevel, Executor)/use world", """
                // Paper - rewrite chunk system
        """);
        source.replace("before EntityStorage/<init>(SimpleRegionStorage, ServerLevel, Executor)/call create", "tail EntityStorage/<init>(SimpleRegionStorage, ServerLevel, Executor)", """
                // Paper - rewrite chunk system
        """);
        source.replace("after EntityStorage/loadEntities(ChunkPos)/pos", "tail EntityStorage/loadEntities(ChunkPos)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system - copy out read logic into readEntities
        """);
        source.replace("before EntityStorage/readChunkPos(CompoundTag)", "head EntityStorage/readChunkPos(CompoundTag)", """
            // Paper start - rewrite chunk system
            public static List<Entity> readEntities(ServerLevel level, CompoundTag compoundTag) {
                ListTag listTag = compoundTag.getList("Entities", 10);
                List<Entity> list = EntityType.loadEntitiesRecursive(listTag, level).collect(ImmutableList.toImmutableList());
                return list;
            }
            // Paper end - rewrite chunk system

            public static ChunkPos readChunkPos(CompoundTag chunkNbt) { // Paper - public
        """);
        source.insert("after EntityStorage/storeEntities(ChunkEntities<Entity>)/dataList", """
                // Paper start - rewrite chunk system
                if (true) {
                    throw new UnsupportedOperationException();
                }
                // Paper end - rewrite chunk system
        """);
        source.replace("head EntityStorage/storeEntities(ChunkEntities<Entity>)/block [3/7]", "tail EntityStorage/storeEntities(ChunkEntities<Entity>)/block [3/7]", """
                        // Paper - rewrite chunk system - fix compile for unused field in dead code
        """);
        source.replace("before EntityStorage/storeEntities(ChunkEntities<Entity>)/listTag", "before EntityStorage/storeEntities(ChunkEntities<Entity>)/call remove", """
                    // Paper - move into saveEntityChunk0
        """);
        source.insert("before EntityStorage/flush(boolean)", """
            // Paper start - rewrite chunk system
            public static void copyEntities(final CompoundTag from, final CompoundTag into) {
                if (from == null) {
                    return;
                }
                final ListTag entitiesFrom = from.getList("Entities", net.minecraft.nbt.Tag.TAG_COMPOUND);
                if (entitiesFrom == null || entitiesFrom.isEmpty()) {
                    return;
                }

                final ListTag entitiesInto = into.getList("Entities", net.minecraft.nbt.Tag.TAG_COMPOUND);
                into.put("Entities", entitiesInto); // this is in case into doesn't have any entities
                entitiesInto.addAll(0, entitiesFrom.copy()); // need to copy, this is coming from the save thread
            }

            public static CompoundTag saveEntityChunk(List<Entity> entities, ChunkPos chunkPos, ServerLevel level) {
                return saveEntityChunk0(entities, chunkPos, level, false);
            }
            private static CompoundTag saveEntityChunk0(List<Entity> entities, ChunkPos chunkPos, ServerLevel level, boolean force) {
                if (!force && entities.isEmpty()) {
                    return null;
                }

                ListTag listTag = new ListTag();
                final java.util.Map<net.minecraft.world.entity.EntityType<?>, Integer> savedEntityCounts = new java.util.HashMap<>(); // Paper - Entity load/save limit per chunk
                entities.forEach((entity) -> { // diff here: use entities parameter
                    // Paper start - Entity load/save limit per chunk
                    final EntityType<?> entityType = entity.getType();
                    final int saveLimit = level.paperConfig().chunks.entityPerChunkSaveLimit.getOrDefault(entityType, -1);
                    if (saveLimit > -1) {
                        if (savedEntityCounts.getOrDefault(entityType, 0) >= saveLimit) {
                            return;
                        }
                        savedEntityCounts.merge(entityType, 1, Integer::sum);
                    }
                    // Paper end - Entity load/save limit per chunk
                    CompoundTag compoundTag = new CompoundTag();
                    if (entity.save(compoundTag)) {
                        listTag.add(compoundTag);
                    }

                });
                CompoundTag compoundTag = NbtUtils.addCurrentDataVersion(new CompoundTag());
                compoundTag.put("Entities", listTag);
                writeChunkPos(compoundTag, chunkPos);
                // Paper - remove worker usage

                return !force && listTag.isEmpty() ? null : compoundTag;
            }

            public static CompoundTag upgradeChunkTag(CompoundTag chunkNbt) {
                int i = NbtUtils.getDataVersion(chunkNbt, -1);
                return ca.spottedleaf.dataconverter.minecraft.MCDataConverter.convertTag(ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry.ENTITY_CHUNK, chunkNbt, i, net.minecraft.SharedConstants.getCurrentVersion().getDataVersion().getVersion());
            }
            // Paper end - rewrite chunk system

        """);
        source.replace("after EntityStorage/flush(boolean)/sync", "tail EntityStorage/flush(boolean)", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
        source.replace("head EntityStorage/close()/block", "tail EntityStorage/close()", """
                throw new UnsupportedOperationException(); // Paper - rewrite chunk system
        """);
    }
}
