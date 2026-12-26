package io.papermc.paper.transforms.net.minecraft.world.level.chunk.status;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkStatusTasks implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ChunkStatusTasks/generateStructureStarts(WorldGenContext, ChunkStep, StaticCache2D<GenerationChunkHolder>, ChunkAccess)/if", "after ChunkStatusTasks/generateStructureStarts(WorldGenContext, ChunkStep, StaticCache2D<GenerationChunkHolder>, ChunkAccess)/parenthesized", """
                if (serverLevel.serverLevelData.worldGenOptions().generateStructures()) { // CraftBukkit
        """);
        source.replace("ChunkStatusTasks/full(WorldGenContext, ChunkStep, StaticCache2D<GenerationChunkHolder>, ChunkAccess)/chunk1", """
                        wrapped = new LevelChunk(serverLevel, protoChunk, chunk1 -> postLoadProtoChunk(serverLevel, protoChunk.getEntities(), protoChunk.getPos())); // Paper - rewrite chunk system
        """);
        source.replace("before ChunkStatusTasks/postLoadProtoChunk(ServerLevel, List<CompoundTag>)", "after ChunkStatusTasks/postLoadProtoChunk(ServerLevel, List<CompoundTag>)/level", """
            public static void postLoadProtoChunk(ServerLevel level, List<CompoundTag> entityTags, ChunkPos pos) { // Paper - public // Paper - rewrite chunk system - add ChunkPos param
        """);
        source.replace("ChunkStatusTasks/postLoadProtoChunk(ServerLevel, List<CompoundTag>)/use level", """
                    // CraftBukkit start - these are spawned serialized (DefinedStructure) and we don't call an add event below at the moment due to ordering complexities
                    level.addWorldGenChunkEntities(EntityType.loadEntitiesRecursive(entityTags, level, EntitySpawnReason.LOAD).filter((entity) -> {
                        boolean needsRemoval = false;
                        net.minecraft.server.dedicated.DedicatedServer server = level.getCraftServer().getServer();
                        if (!level.getChunkSource().spawnFriendlies && (entity instanceof net.minecraft.world.entity.animal.Animal || entity instanceof net.minecraft.world.entity.animal.WaterAnimal)) {
                            entity.discard(null); // CraftBukkit - add Bukkit remove cause
                            needsRemoval = true;
                        }
                        checkDupeUUID(level, entity); // Paper - duplicate uuid resolving
                        return !needsRemoval;
                    }), pos); // Paper - rewrite chunk system
                    // CraftBukkit end
                }
            }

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
        """);
        source.insert("tail ChunkStatusTasks/postLoadProtoChunk(ServerLevel, List<CompoundTag>)", """
                return false;
        """);
        source.insert("tail ChunkStatusTasks", """
            // Paper end - duplicate uuid resolving
        """);
    }
}
