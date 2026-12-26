package io.papermc.paper.transforms.net.minecraft.world.level.chunk.status;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkStatusTasks implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.replace("ChunkStatusTasks/generateStructureStarts(WorldGenContext, ChunkStep, StaticCache2D<GenerationChunkHolder>, ChunkAccess)/call options", """
                    if (level.worldGenSettings.options().generateStructures()) { // CraftBukkit
            """);
        } else {
            source.replace("ChunkStatusTasks/generateStructureStarts(WorldGenContext, ChunkStep, StaticCache2D<GenerationChunkHolder>, ChunkAccess)/call options", """
                    if (!SharedConstants.DEBUG_DISABLE_STRUCTURES && level.worldGenSettings.options().generateStructures()) { // CraftBukkit
            """);
        }
        source.replace("ChunkStatusTasks/full(WorldGenContext, ChunkStep, StaticCache2D<GenerationChunkHolder>, ChunkAccess)/call create", """
                                postLoadProtoChunk(level, TagValueInput.create(reporter, level.registryAccess(), protoChunk.getEntities()), protoChunk.getPos()); // Paper - rewrite chunk system
        """);
        source.replace("ChunkStatusTasks/postLoadProtoChunk(ServerLevel, ValueInput.ValueInputList)/level", """
            public static void postLoadProtoChunk(final ServerLevel level, final ValueInput.ValueInputList entities, final ChunkPos pos) { // Paper - rewrite chunk system - add ChunkPos param
        """);
        source.replace("ChunkStatusTasks/postLoadProtoChunk(ServerLevel, ValueInput.ValueInputList)/call loadEntitiesRecursive", """
                    // Paper start - duplicate uuid resolving
                    level.addWorldGenChunkEntities(EntityType.loadEntitiesRecursive(entities, level, EntitySpawnReason.LOAD).filter((entity) -> {
                        return !checkDupeUUID(level, entity);
                    }), pos); // Paper - rewrite chunk system
                    // Paper end - duplicate uuid resolving
        """);
        source.insert("after ChunkStatusTasks/postLoadProtoChunk(ServerLevel, ValueInput.ValueInputList)", """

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
                    && java.util.Objects.equals(other.getEncodeId(), entity.getEncodeId())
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
