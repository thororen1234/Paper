package io.papermc.paper.transforms.net.minecraft.world.level.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PersistentEntitySectionManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after PersistentEntitySectionManager/loadingInbox", """
            public final io.papermc.paper.world.EntitySliceManager entitySliceManager; // Paper
        """);
        source.replace("before PersistentEntitySectionManager/<init>(Class<T>, LevelCallback<T>, EntityPersistentStorage<T>)", "head PersistentEntitySectionManager/<init>(Class<T>, LevelCallback<T>, EntityPersistentStorage<T>)", """
            public PersistentEntitySectionManager(Class<T> entityClass, LevelCallback<T> handler, EntityPersistentStorage<T> dataAccess, io.papermc.paper.world.EntitySliceManager entitySliceManager) { // Paper
                this.entitySliceManager = entitySliceManager; // Paper
        """);
        source.insert("before PersistentEntitySectionManager/removeSectionIfEmpty(long, EntitySection<T>)", """
            // Paper start - optimise notify()
            public final void removeNavigatorsFromData(Entity entity, final int chunkX, final int chunkZ) {
                if (!(entity instanceof net.minecraft.world.entity.Mob)) {
                    return;
                }
                io.papermc.paper.chunk.SingleThreadChunkRegionManager.RegionSection section =
                    this.entitySliceManager.world.getChunkSource().chunkMap.dataRegionManager.getRegionSection(chunkX, chunkZ);
                if (section != null) {
                    net.minecraft.server.level.ChunkMap.DataRegionSectionData sectionData = (net.minecraft.server.level.ChunkMap.DataRegionSectionData)section.sectionData;
                    sectionData.removeFromNavigators(section, ((net.minecraft.world.entity.Mob)entity));
                }
            }

            public final void removeNavigatorsFromData(Entity entity) {
                if (!(entity instanceof net.minecraft.world.entity.Mob)) {
                    return;
                }
                BlockPos entityPos = entity.blockPosition();
                io.papermc.paper.chunk.SingleThreadChunkRegionManager.RegionSection section =
                    this.entitySliceManager.world.getChunkSource().chunkMap.dataRegionManager.getRegionSection(entityPos.getX() >> 4, entityPos.getZ() >> 4);
                if (section != null) {
                    net.minecraft.server.level.ChunkMap.DataRegionSectionData sectionData = (net.minecraft.server.level.ChunkMap.DataRegionSectionData)section.sectionData;
                    sectionData.removeFromNavigators(section, ((net.minecraft.world.entity.Mob)entity));
                }
            }

            public final void addNavigatorsIfPathingToRegion(Entity entity) {
                if (!(entity instanceof net.minecraft.world.entity.Mob)) {
                    return;
                }
                BlockPos entityPos = entity.blockPosition();
                io.papermc.paper.chunk.SingleThreadChunkRegionManager.RegionSection section =
                    this.entitySliceManager.world.getChunkSource().chunkMap.dataRegionManager.getRegionSection(entityPos.getX() >> 4, entityPos.getZ() >> 4);
                if (section != null) {
                    net.minecraft.server.level.ChunkMap.DataRegionSectionData sectionData = (net.minecraft.server.level.ChunkMap.DataRegionSectionData)section.sectionData;
                    if (((net.minecraft.world.entity.Mob)entity).getNavigation().isViableForPathRecalculationChecking()) {
                        sectionData.addToNavigators(section, ((net.minecraft.world.entity.Mob)entity));
                    }
                }
            }

            public final void updateNavigatorsInRegion(Entity entity) {
                if (!(entity instanceof net.minecraft.world.entity.Mob)) {
                    return;
                }
                BlockPos entityPos = entity.blockPosition();
                io.papermc.paper.chunk.SingleThreadChunkRegionManager.RegionSection section =
                    this.entitySliceManager.world.getChunkSource().chunkMap.dataRegionManager.getRegionSection(entityPos.getX() >> 4, entityPos.getZ() >> 4);
                if (section != null) {
                    net.minecraft.server.level.ChunkMap.DataRegionSectionData sectionData = (net.minecraft.server.level.ChunkMap.DataRegionSectionData)section.sectionData;
                    if (((net.minecraft.world.entity.Mob)entity).getNavigation().isViableForPathRecalculationChecking()) {
                        sectionData.addToNavigators(section, ((net.minecraft.world.entity.Mob)entity));
                    } else {
                        sectionData.removeFromNavigators(section, ((net.minecraft.world.entity.Mob)entity));
                    }
                }
            }
            // Paper end - optimise notify()

        """);
        source.insert("head PersistentEntitySectionManager/addEntityUuid(T)", """
                org.spigotmc.AsyncCatcher.catchOp("Entity add by UUID"); // Paper
        """);
        source.insert("after PersistentEntitySectionManager/addEntityUuid(T)/call add", """
                    // Paper start
                    T conflict = this.visibleEntityStorage.getEntity(entity.getUUID());
                    if (conflict != null && ((Entity) conflict).isRemoved()) {
                        stopTracking(conflict); // remove the existing entity
                        return true;
                    }
                    // Paper end
        """);
        source.insert("after PersistentEntitySectionManager/addEntityUuid(T)/call warn", """
                    // Paper start
                    if (net.minecraft.world.level.Level.DEBUG_ENTITIES && ((Entity) entity).level.paperConfig.duplicateUUIDMode != com.destroystokyo.paper.PaperWorldConfig.DuplicateUUIDMode.NOTHING) {
                        if (((Entity) entity).addedToWorldStack != null) {
                            ((Entity) entity).addedToWorldStack.printStackTrace();
                        }
                        net.minecraft.server.level.ServerLevel.getAddToWorldStackTrace((net.minecraft.world.entity.Entity) entity).printStackTrace();
                    }
                    // Paper end
        """);
        source.insert("head PersistentEntitySectionManager/addEntity(T, boolean)", """
                org.spigotmc.AsyncCatcher.catchOp("Entity add"); // Paper
        """);
        source.insert("after PersistentEntitySectionManager/addEntity(T, boolean)/call add", """
                    this.entitySliceManager.addEntity((Entity)entity); // Paper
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
        source.insert("head PersistentEntitySectionManager/updateChunkStatus(ChunkPos, ChunkHolder.FullChunkStatus)", """
                io.papermc.paper.util.TickThread.ensureTickThread("Asynchronous chunk ticking status update"); // Paper
        """);
        source.insert("before PersistentEntitySectionManager/updateChunkStatus(ChunkPos, ChunkHolder.FullChunkStatus)/expression_statement", """
                this.entitySliceManager.chunkStatusChange(chunkPos.x, chunkPos.z, levelType); // Paper
        """);
        source.insert("head PersistentEntitySectionManager/updateChunkStatus(ChunkPos, Visibility)", """
                org.spigotmc.AsyncCatcher.catchOp("Update chunk status"); // Paper
        """);
        source.insert(
            //? if >= 1.18.2 {
            "head PersistentEntitySectionManager/ensureChunkQueuedForLoad(long)",
            //?} else {
            /*"before PersistentEntitySectionManager/storeChunkSections(long, Consumer<T>, boolean)/call get",
            *///?}
            """
                org.spigotmc.AsyncCatcher.catchOp("Entity chunk save"); // Paper
        """);
        source.insert("head PersistentEntitySectionManager/requestChunkLoad(long)", """
                org.spigotmc.AsyncCatcher.catchOp("Entity chunk load request"); // Paper
        """);
        source.insert("head PersistentEntitySectionManager/processChunkUnload(long)", """
                org.spigotmc.AsyncCatcher.catchOp("Entity chunk unload process"); // Paper
        """);
        source.insert("head PersistentEntitySectionManager/processPendingLoads()", """
                org.spigotmc.AsyncCatcher.catchOp("Entity chunk process pending loads"); // Paper
        """);
        //? if < 1.18.2 {
        /*source.insert("tail PersistentEntitySectionManager/processPendingLoads()/block [2/3]", """
                    // Paper start - rewrite ServerTickList
                    final net.minecraft.server.level.ServerLevel level = ((net.minecraft.world.level.chunk.storage.EntityStorage) this.permanentStorage).level;
                    if (level.chunkSource.isPositionTickingReady(chunkentities.getPos().longKey)) {
                        level.onChunkSetTicking(chunkentities.getPos().x, chunkentities.getPos().z);
                    }
                    // Paper end
        """);
        *///?}
        source.insert("head PersistentEntitySectionManager/tick()", """
                org.spigotmc.AsyncCatcher.catchOp("Entity manager tick"); // Paper
        """);
        source.insert("head PersistentEntitySectionManager/autoSave()", """
                org.spigotmc.AsyncCatcher.catchOp("Entity manager autosave"); // Paper
        """);
        source.insert("head PersistentEntitySectionManager/saveAll()", """
                org.spigotmc.AsyncCatcher.catchOp("Entity manager save"); // Paper
        """);
        source.insert("after PersistentEntitySectionManager/getEntityGetter()",
        //? if >= 1.18.2 {
            """
            // Paper start
            public final boolean canPositionTick(long position) {
                return this.chunkVisibility.get(position).isTicking();
            }
            // Paper end
        """);
        //?} else {
        /*    """
            // Paper start
            public final boolean isPositionTicking(long position) {
                return this.chunkVisibility.get(position).isTicking();
            }
            // Paper end
        """);
        *///?}
        source.replace("PersistentEntitySectionManager/Callback/onMove()/i", """
                    long i = SectionPos.asLong(blockposition); final long newSectionPos = i; // Paper - diff on change, new position section
        """);
        source.replace("PersistentEntitySectionManager/Callback/onMove()/visibility", """
                        org.spigotmc.AsyncCatcher.catchOp("Entity move"); // Paper
                        PersistentEntitySectionManager.this.entitySliceManager.moveEntity((Entity)this.entity); // Paper
                        Visibility visibility = this.currentSection.getStatus(); final Visibility oldVisibility = visibility; // Paper - diff on change - this should be OLD section visibility
                        // Paper start
                        int shift = PersistentEntitySectionManager.this.entitySliceManager.world.getChunkSource().chunkMap.dataRegionManager.regionChunkShift;
                        int oldChunkX = io.papermc.paper.util.CoordinateUtils.getChunkSectionX(this.currentSectionKey);
                        int oldChunkZ = io.papermc.paper.util.CoordinateUtils.getChunkSectionZ(this.currentSectionKey);
                        int oldRegionX = oldChunkX >> shift;
                        int oldRegionZ = oldChunkZ >> shift;

                        int newRegionX = io.papermc.paper.util.CoordinateUtils.getChunkSectionX(newSectionPos) >> shift;
                        int newRegionZ = io.papermc.paper.util.CoordinateUtils.getChunkSectionZ(newSectionPos) >> shift;

                        if (oldRegionX != newRegionX || oldRegionZ != newRegionZ) {
                            PersistentEntitySectionManager.this.removeNavigatorsFromData((Entity)this.entity, oldChunkX, oldChunkZ);
                        }
                        // Paper end
        """);
        source.insert("before PersistentEntitySectionManager/Callback/onMove()/call updateStatus", """
                        // Paper start
                        if ((oldRegionX != newRegionX || oldRegionZ != newRegionZ) && oldVisibility.isTicking() && entitysection.getStatus().isTicking()) {
                            PersistentEntitySectionManager.this.addNavigatorsIfPathingToRegion((Entity)this.entity);
                        }
                        // Paper end
        """);
        source.insert("after PersistentEntitySectionManager/Callback/onRemove(Entity.RemovalReason)/reason", """
                    org.spigotmc.AsyncCatcher.catchOp("Entity remove"); // Paper
        """);
        source.insert("after PersistentEntitySectionManager/Callback/onRemove(Entity.RemovalReason)/if [1/4]", """
                    PersistentEntitySectionManager.this.entitySliceManager.removeEntity((Entity)this.entity); // Paper
        """);
    }
}
