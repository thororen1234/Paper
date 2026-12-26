package io.papermc.paper.transforms.net.minecraft.world.level.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PersistentEntitySectionManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PersistentEntitySectionManager/removeSectionIfEmpty(long, EntitySection<T>)", """
            // CraftBukkit start - add method to get all entities in chunk
            public List<Entity> getEntities(ChunkPos chunkPos) {
                return this.sectionStorage.getExistingSectionsInChunk(chunkPos.pack()).flatMap(EntitySection::getEntities).map(entity -> (Entity) entity).collect(Collectors.toList());
            }

            public boolean isPending(long pair) {
                return this.chunkLoadStatuses.get(pair) == ChunkLoadStatus.PENDING;
            }
            // CraftBukkit end

        """);
        source.insert("before PersistentEntitySectionManager/addEntityUuid(T)/call add", "        org.spigotmc.AsyncCatcher.catchOp(\"Entity add by UUID\"); // Paper\n");
        source.insert("before PersistentEntitySectionManager/addEntity(T, boolean)/call addEntityUuid", """
                org.spigotmc.AsyncCatcher.catchOp("Entity add"); // Paper
                // Paper start - chunk system hooks
                // I don't want to know why this is a generic type.
                Entity entityCasted = (Entity)entity;
                boolean wasRemoved = entityCasted.isRemoved();
                boolean screened = ca.spottedleaf.moonrise.common.PlatformHooks.get().screenEntity((net.minecraft.server.level.ServerLevel)entityCasted.level(), entityCasted, loaded, true);
                if ((!wasRemoved && entityCasted.isRemoved()) || !screened) {
                    // removed by callback
                    return false;
                }
                // Paper end - chunk system hooks
        """);
        source.insert("before PersistentEntitySectionManager/startTicking(T)/call onTickingStart", """
                org.spigotmc.AsyncCatcher.catchOp("Entity start ticking"); // Paper
        """);
        source.insert("before PersistentEntitySectionManager/stopTicking(T)/call onTickingEnd", """
                org.spigotmc.AsyncCatcher.catchOp("Entity stop ticking"); // Paper
        """);
        source.insert("before PersistentEntitySectionManager/startTracking(T)/call add", """
                org.spigotmc.AsyncCatcher.catchOp("Entity start tracking"); // Paper
        """);
        source.insert("before PersistentEntitySectionManager/stopTracking(T)/call onTrackingEnd", """
                org.spigotmc.AsyncCatcher.catchOp("Entity stop tracking"); // Paper
        """);
        source.insert("before PersistentEntitySectionManager/updateChunkStatus(ChunkPos, Visibility)/call pack", """
                org.spigotmc.AsyncCatcher.catchOp("Update chunk status"); // Paper
        """);
        source.insert("before PersistentEntitySectionManager/ensureChunkQueuedForLoad(long)/call get", """
                org.spigotmc.AsyncCatcher.catchOp("Entity chunk save"); // Paper
        """);
        source.insert("before PersistentEntitySectionManager/storeChunkSections(long, Consumer<T>)/call get", """
                // CraftBukkit start
                return storeChunkSections(chunkPos, savedEntityVisitor, false);
            }
                private boolean storeChunkSections(final long chunkPos, final Consumer<T> savedEntityVisitor, final boolean callEvent) {
                // CraftBukkit end
        """);
        source.insert("before PersistentEntitySectionManager/storeChunkSections(long, Consumer<T>)/call of", """
                        if (callEvent) org.bukkit.craftbukkit.event.CraftEventFactory.callEntitiesUnloadEvent(((net.minecraft.world.level.chunk.storage.EntityStorage) this.permanentStorage).level, ChunkPos.unpack(chunkPos), ImmutableList.of()); // CraftBukkit
        """);
        source.insert("before PersistentEntitySectionManager/storeChunkSections(long, Consumer<T>)/call unpack [2/2]", """
                    if (callEvent) org.bukkit.craftbukkit.event.CraftEventFactory.callEntitiesUnloadEvent(((net.minecraft.world.level.chunk.storage.EntityStorage) this.permanentStorage).level, ChunkPos.unpack(chunkPos), rootEntitiesToSave.stream().map(entity -> (Entity) entity).collect(Collectors.toList())); // CraftBukkit
        """);
        source.insert("before PersistentEntitySectionManager/requestChunkLoad(long)/call put", """
                org.spigotmc.AsyncCatcher.catchOp("Entity chunk load request"); // Paper
        """);
        source.replace("PersistentEntitySectionManager/processChunkUnload(long)/call forEach", """
                org.spigotmc.AsyncCatcher.catchOp("Entity chunk unload process"); // Paper
                boolean storeSuccessful = this.storeChunkSections(chunkKey, entity -> entity.getPassengersAndSelf().forEach(this::unloadEntity), true); // CraftBukkit - add boolean for event call
        """);
        source.replace("PersistentEntitySectionManager/unloadEntity(EntityAccess)/call setRemoved", """
                e.setRemoved(Entity.RemovalReason.UNLOADED_TO_CHUNK, org.bukkit.event.entity.EntityRemoveEvent.Cause.UNLOAD); // CraftBukkit - add Bukkit remove cause
        """);
        source.insert("before PersistentEntitySectionManager/processPendingLoads()/loadedChunk", """
                org.spigotmc.AsyncCatcher.catchOp("Entity chunk process pending loads"); // Paper
        """);
        source.insert("after PersistentEntitySectionManager/processPendingLoads()/call put", """
                    // CraftBukkit start - call entity load event
                    List<Entity> entities = this.getEntities(loadedChunk.getPos());
                    org.bukkit.craftbukkit.event.CraftEventFactory.callEntitiesLoadEvent(((net.minecraft.world.level.chunk.storage.EntityStorage) this.permanentStorage).level, loadedChunk.getPos(), entities);
                    // CraftBukkit end
        """);
        source.insert("before PersistentEntitySectionManager/tick()/call processPendingLoads", """
                org.spigotmc.AsyncCatcher.catchOp("Entity manager tick"); // Paper
        """);
        source.insert("before PersistentEntitySectionManager/autoSave()/call forEach", """
                org.spigotmc.AsyncCatcher.catchOp("Entity manager autosave"); // Paper
        """);
        source.insert("before PersistentEntitySectionManager/saveAll()/call getAllChunksToSave", """
                org.spigotmc.AsyncCatcher.catchOp("Entity manager save"); // Paper
        """);
        source.replace("PersistentEntitySectionManager/close()/call saveAll", """
                // CraftBukkit start
                this.close(true);
            }

            public void close(boolean save) throws IOException {
                if (save) this.saveAll();
                // CraftBukkit end
        """);
        source.insert("before PersistentEntitySectionManager/Callback/onMove()/previousStatus", """
                        org.spigotmc.AsyncCatcher.catchOp("Entity move"); // Paper
        """);
        source.insert("before PersistentEntitySectionManager/Callback/onRemove(Entity.RemovalReason)/logical_complement", """
                    org.spigotmc.AsyncCatcher.catchOp("Entity remove"); // Paper
        """);
    }
}
