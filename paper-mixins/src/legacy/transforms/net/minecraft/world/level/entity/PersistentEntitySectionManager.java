package io.papermc.paper.transforms.net.minecraft.world.level.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PersistentEntitySectionManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head PersistentEntitySectionManager/addEntityUuid(T)", """
                org.spigotmc.AsyncCatcher.catchOp("Entity add by UUID"); // Paper
        """);
        source.insert("head PersistentEntitySectionManager/addEntity(T, boolean)",
        //? if >= 1.21.1 {
            """
                org.spigotmc.AsyncCatcher.catchOp("Entity add"); // Paper
                // Paper start - chunk system hooks
                if (existing) {
                    // I don't want to know why this is a generic type.
                    Entity entityCasted = (Entity)entity;
                    boolean wasRemoved = entityCasted.isRemoved();
                    boolean screened = ca.spottedleaf.moonrise.common.util.ChunkSystem.screenEntity((net.minecraft.server.level.ServerLevel)entityCasted.level(), entityCasted);
                    if ((!wasRemoved && entityCasted.isRemoved()) || !screened) {
                        // removed by callback
                        return false;
                    }
                }
                // Paper end - chunk system hooks
        """);
        //?} else if >= 1.20.4 {
        /*    """
                org.spigotmc.AsyncCatcher.catchOp("Entity add"); // Paper
                // Paper start - chunk system hooks
                if (existing) {
                    // I don't want to know why this is a generic type.
                    Entity entityCasted = (Entity)entity;
                    boolean wasRemoved = entityCasted.isRemoved();
                    io.papermc.paper.chunk.system.ChunkSystem.onEntityPreAdd((net.minecraft.server.level.ServerLevel) entityCasted.level(), entityCasted);
                    if (!wasRemoved && entityCasted.isRemoved()) {
                        // removed by callback
                        return false;
                    }
                }
                // Paper end - chunk system hooks
        """);
        *///?} else {
        /*    """
                org.spigotmc.AsyncCatcher.catchOp("Entity add"); // Paper
                // Paper start - chunk system hooks
                if (existing) {
                    // I don't want to know why this is a generic type.
                    Entity entityCasted = (Entity)entity;
                    boolean wasRemoved = entityCasted.isRemoved();
                    io.papermc.paper.chunk.system.ChunkSystem.onEntityPreAdd((net.minecraft.server.level.ServerLevel)entityCasted.level, entityCasted);
                    if (!wasRemoved && entityCasted.isRemoved()) {
                        // removed by callback
                        return false;
                    }
                }
                // Paper end - chunk system hooks
        """);
        *///?}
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
        source.insert("head PersistentEntitySectionManager/requestChunkLoad(long)", """
                org.spigotmc.AsyncCatcher.catchOp("Entity chunk load request"); // Paper
        """);
        source.insert("head PersistentEntitySectionManager/processChunkUnload(long)", """
                org.spigotmc.AsyncCatcher.catchOp("Entity chunk unload process"); // Paper
        """);
        source.insert("head PersistentEntitySectionManager/processPendingLoads()", """
                org.spigotmc.AsyncCatcher.catchOp("Entity chunk process pending loads"); // Paper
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
        source.insert("before PersistentEntitySectionManager/Callback/onMove()/visibility", """
                        org.spigotmc.AsyncCatcher.catchOp("Entity move"); // Paper
        """);
        source.insert("after PersistentEntitySectionManager/Callback/onRemove(Entity.RemovalReason)/reason", """
                    org.spigotmc.AsyncCatcher.catchOp("Entity remove"); // Paper
        """);
    }
}
