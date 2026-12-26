package io.papermc.paper.transforms.net.minecraft.world.level.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PersistentEntitySectionManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PersistentEntitySectionManager/removeSectionIfEmpty(long, EntitySection<T>)", """
            // CraftBukkit start - add method to get all entities in chunk
            public List<Entity> getEntities(ChunkPos chunkCoordIntPair) {
                return this.sectionStorage.getExistingSectionsInChunk(chunkCoordIntPair.toLong()).flatMap(EntitySection::getEntities).map(entity -> (Entity) entity).collect(Collectors.toList());
            }

            public boolean isPending(long pair) {
                return this.chunkLoadStatuses.get(pair) == ChunkLoadStatus.PENDING;
            }
            // CraftBukkit end

        """);
        source.insert("head PersistentEntitySectionManager/addEntityUuid(T)", """
                org.spigotmc.AsyncCatcher.catchOp("Entity add by UUID"); // Paper
        """);
        source.insert("head PersistentEntitySectionManager/addEntity(T, boolean)", """
                org.spigotmc.AsyncCatcher.catchOp("Entity add"); // Paper
                // Paper start - chunk system hooks
                // I don't want to know why this is a generic type.
                Entity entityCasted = (Entity)entity;
                boolean wasRemoved = entityCasted.isRemoved();
                boolean screened = ca.spottedleaf.moonrise.common.PlatformHooks.get().screenEntity((net.minecraft.server.level.ServerLevel)entityCasted.level(), entityCasted, worldGenSpawned, true);
                if ((!wasRemoved && entityCasted.isRemoved()) || !screened) {
                    // removed by callback
                    return false;
                }
                // Paper end - chunk system hooks
        """);
        source.insert("head PersistentEntitySectionManager/startTicking(T)", """
                org.spigotmc.AsyncCatcher.catchOp("Entity start ticking"); // Paper
        """);
        source.insert("head PersistentEntitySectionManager/stopTicking(T)", """
                org.spigotmc.AsyncCatcher.catchOp("Entity stop ticking"); // Paper
        """);
        source.insert("head PersistentEntitySectionManager/startTracking(T)", """
                org.spigotmc.AsyncCatcher.catchOp("Entity start tracking"); // Paper
        """);
        source.insert("head PersistentEntitySectionManager/stopTracking(T)", """
                org.spigotmc.AsyncCatcher.catchOp("Entity stop tracking"); // Paper
        """);
        source.insert("head PersistentEntitySectionManager/updateChunkStatus(ChunkPos, Visibility)", """
                org.spigotmc.AsyncCatcher.catchOp("Update chunk status"); // Paper
        """);
        source.insert("head PersistentEntitySectionManager/ensureChunkQueuedForLoad(long)", """
                org.spigotmc.AsyncCatcher.catchOp("Entity chunk save"); // Paper
        """);
        source.insert("head PersistentEntitySectionManager/storeChunkSections(long, Consumer<T>)", """
                // CraftBukkit start
                return storeChunkSections(chunkPosValue, entityAction, false);
            }
            private boolean storeChunkSections(long chunkPosValue, Consumer<T> entityAction, boolean callEvent) {
                // CraftBukkit end
        """);
        source.insert("before PersistentEntitySectionManager/storeChunkSections(long, Consumer<T>)/call of", """
                            if (callEvent) org.bukkit.craftbukkit.event.CraftEventFactory.callEntitiesUnloadEvent(((net.minecraft.world.level.chunk.storage.EntityStorage) this.permanentStorage).level, new ChunkPos(chunkPosValue), ImmutableList.of()); // CraftBukkit
        """);
        source.insert("head PersistentEntitySectionManager/storeChunkSections(long, Consumer<T>)/block [7/7]", """
                        if (callEvent) org.bukkit.craftbukkit.event.CraftEventFactory.callEntitiesUnloadEvent(((net.minecraft.world.level.chunk.storage.EntityStorage) this.permanentStorage).level, new ChunkPos(chunkPosValue), list.stream().map(entity -> (Entity) entity).collect(Collectors.toList())); // CraftBukkit
        """);
        source.insert("head PersistentEntitySectionManager/requestChunkLoad(long)", """
                org.spigotmc.AsyncCatcher.catchOp("Entity chunk load request"); // Paper
        """);
        source.replace("head PersistentEntitySectionManager/processChunkUnload(long)", "after PersistentEntitySectionManager/processChunkUnload(long)/flag", """
                org.spigotmc.AsyncCatcher.catchOp("Entity chunk unload process"); // Paper
                boolean flag = this.storeChunkSections(chunkPosValue, entity -> entity.getPassengersAndSelf().forEach(this::unloadEntity), true); // CraftBukkit - add boolean for event call
        """);
        source.replace("head PersistentEntitySectionManager/unloadEntity(EntityAccess)", "after PersistentEntitySectionManager/unloadEntity(EntityAccess)/use Entity", """
                entity.setRemoved(Entity.RemovalReason.UNLOADED_TO_CHUNK, org.bukkit.event.entity.EntityRemoveEvent.Cause.UNLOAD); // CraftBukkit - add Bukkit remove cause
        """);
        source.insert("head PersistentEntitySectionManager/processPendingLoads()", """
                org.spigotmc.AsyncCatcher.catchOp("Entity chunk process pending loads"); // Paper
        """);
        source.insert("after PersistentEntitySectionManager/processPendingLoads()/call put", """
                    // CraftBukkit start - call entity load event
                    List<Entity> entities = this.getEntities(chunkEntities.getPos());
                    org.bukkit.craftbukkit.event.CraftEventFactory.callEntitiesLoadEvent(((net.minecraft.world.level.chunk.storage.EntityStorage) this.permanentStorage).level, chunkEntities.getPos(), entities);
                    // CraftBukkit end
        """);
        source.insert("head PersistentEntitySectionManager/tick()", """
                org.spigotmc.AsyncCatcher.catchOp("Entity manager tick"); // Paper
        """);
        source.insert("head PersistentEntitySectionManager/autoSave()", """
                org.spigotmc.AsyncCatcher.catchOp("Entity manager autosave"); // Paper
        """);
        source.insert("head PersistentEntitySectionManager/saveAll()", """
                org.spigotmc.AsyncCatcher.catchOp("Entity manager save"); // Paper
        """);
        source.replace("head PersistentEntitySectionManager/close()/block", "after PersistentEntitySectionManager/close()/call saveAll", """
                // CraftBukkit start
                this.close(true);
            }

            public void close(boolean save) throws IOException {
                if (save) this.saveAll();
                // CraftBukkit end
        """);
        source.insert("before PersistentEntitySectionManager/Callback/onMove()/status", """
                        org.spigotmc.AsyncCatcher.catchOp("Entity move"); // Paper
        """);
        source.insert("before PersistentEntitySectionManager/Callback/onRemove(Entity.RemovalReason)/logical_complement", """
                    org.spigotmc.AsyncCatcher.catchOp("Entity remove"); // Paper
        """);
    }
}
