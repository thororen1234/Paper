package io.papermc.paper.transforms.net.minecraft.world.level.chunk.status;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkStatusTasks implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ChunkStatusTasks/full(WorldGenContext, ChunkStep, StaticCache2D<GenerationChunkHolder>, ChunkAccess)/new LevelChunk", "after ChunkStatusTasks/full(WorldGenContext, ChunkStep, StaticCache2D<GenerationChunkHolder>, ChunkAccess)/call getEntities", """
                        chunk1 = new LevelChunk(worldserver, protochunk, ($) -> { // Paper - decompile fix
                            ChunkStatusTasks.postLoadProtoChunk(worldserver, protochunk.getEntities(), protochunk.getPos()); // Paper - rewrite chunk system
        """);
        //? if >= 1.21.3 {
        source.replace("before ChunkStatusTasks/postLoadProtoChunk(ServerLevel, List<CompoundTag>)", "after ChunkStatusTasks/postLoadProtoChunk(ServerLevel, List<CompoundTag>)/world", """
            public static void postLoadProtoChunk(ServerLevel world, List<CompoundTag> entities, ChunkPos pos) { // Paper - public // Paper - rewrite chunk system - add ChunkPos param
        """);
        //?} else {
        /*source.replace("before ChunkStatusTasks/postLoadProtoChunk(ServerLevel, List<CompoundTag>)", "head ChunkStatusTasks/postLoadProtoChunk(ServerLevel, List<CompoundTag>)", """
            public static void postLoadProtoChunk(ServerLevel world, List<CompoundTag> entities, ChunkPos pos) { // Paper - public, add ChunkPos param
        """);
        *///?}
        source.insert("before ChunkStatusTasks/postLoadProtoChunk(ServerLevel, List<CompoundTag>)/return", """
                        checkDupeUUID(world, entity); // Paper - duplicate uuid resolving
        """);
        source.replace("after ChunkStatusTasks/postLoadProtoChunk(ServerLevel, List<CompoundTag>)/return", "after ChunkStatusTasks/postLoadProtoChunk(ServerLevel, List<CompoundTag>)/call filter", """
                    }), pos); // Paper - rewrite chunk system
        """);
        source.insert("tail ChunkStatusTasks", """

            // Paper start - duplicate uuid resolving
            // rets true if to prevent the entity from being added
            public static boolean checkDupeUUID(ServerLevel level, net.minecraft.world.entity.Entity entity) {
                io.papermc.paper.configuration.WorldConfiguration.Entities.Spawning.DuplicateUUID.DuplicateUUIDMode mode = level.paperConfig().entities.spawning.duplicateUuid.mode;
                if (mode != io.papermc.paper.configuration.WorldConfiguration.Entities.Spawning.DuplicateUUID.DuplicateUUIDMode.WARN
                    && mode != io.papermc.paper.configuration.WorldConfiguration.Entities.Spawning.DuplicateUUID.DuplicateUUIDMode.DELETE
                    && mode != io.papermc.paper.configuration.WorldConfiguration.Entities.Spawning.DuplicateUUID.DuplicateUUIDMode.SAFE_REGEN) {
                    return false;
                }
                net.minecraft.world.entity.Entity other = level.getEntity(entity.getUUID());

                if (other == null || other == entity) {
                    return false;
                }

                if (mode == io.papermc.paper.configuration.WorldConfiguration.Entities.Spawning.DuplicateUUID.DuplicateUUIDMode.SAFE_REGEN && other != null && !other.isRemoved()
                    && Objects.equals(other.getEncodeId(), entity.getEncodeId())
                    && entity.getBukkitEntity().getLocation().distance(other.getBukkitEntity().getLocation()) < level.paperConfig().entities.spawning.duplicateUuid.safeRegenDeleteRange
                ) {
                    entity.discard(null);
                    return true;
                }
                if (!other.isRemoved()) {
                    switch (mode) {
                        case SAFE_REGEN: {
                            entity.setUUID(java.util.UUID.randomUUID());
                            break;
                        }
                        case DELETE: {
                            entity.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DISCARD);
                            return true;
                        }
                        default:
                            break;
                    }
                }
                return false;
            }
            // Paper end - duplicate uuid resolving
        """);
    }
}
