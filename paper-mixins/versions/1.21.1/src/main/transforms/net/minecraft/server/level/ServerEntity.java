package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after ServerEntity/teleportDelay", "before ServerEntity/wasRiding", """
            private List<Entity> lastPassengers = com.google.common.collect.ImmutableList.of(); // Paper - optimize passenger checks
        """);
        source.insert("before ServerEntity/sendChanges()", """
            // Paper start - fix desync when a player is added to the tracker
            private boolean forceStateResync;
            public void onPlayerAdd() {
                this.forceStateResync = true;
            }
            // Paper end - fix desync when a player is added to the tracker

        """);
        source.insert("head ServerEntity/sendChanges()", """
                // Paper start - optimise collisions
                if (((ca.spottedleaf.moonrise.patches.chunk_system.entity.ChunkSystemEntity)this.entity).moonrise$isHardColliding()) {
                    this.teleportDelay = 9999;
                }
                // Paper end - optimise collisions
        """);
        source.replace("ServerEntity/sendChanges()/entityitemframe", """
                if (!this.trackedPlayers.isEmpty() && entity instanceof ItemFrame entityitemframe) { // Paper - Perf: Only tick item frames if players can see it
        """);
        source.replace("before ServerEntity/sendChanges()/if [5/26]", "after ServerEntity/sendChanges()/mapid", """
                        if (this.level.paperConfig().maps.itemFrameCursorUpdateInterval > 0 && this.tickCount % this.level.paperConfig().maps.itemFrameCursorUpdateInterval == 0 && itemstack.getItem() instanceof MapItem) { // CraftBukkit - Moved this.tickCounter % 10 logic here so item frames do not enter the other blocks // Paper - Make item frame map cursor update interval configurable
                            MapId mapid = entityitemframe.cachedMapId; // Paper - Perf: Cache map ids on item frames
        """);
        source.replace("before ServerEntity/sendChanges()/call isDirty", "before ServerEntity/sendChanges()/i", """
                if (this.forceStateResync || this.tickCount % this.updateInterval == 0 || this.entity.hasImpulse || this.entity.getEntityData().isDirty()) { // Paper - fix desync when a player is added to the tracker
        """);
        source.replace("after ServerEntity/sendChanges()/vec3d", "after ServerEntity/sendChanges()/flag1", """
                        // Paper start - reduce allocation of Vec3D here
                        Vec3 base = this.positionCodec.base;
                        double vec3d_dx = vec3d.x - base.x;
                        double vec3d_dy = vec3d.y - base.y;
                        double vec3d_dz = vec3d.z - base.z;
                        boolean flag1 = (vec3d_dx * vec3d_dx + vec3d_dy * vec3d_dy + vec3d_dz * vec3d_dz) >= 7.62939453125E-6D;
                        // Paper end - reduce allocation of Vec3D here
        """);
        source.replace("ServerEntity/sendChanges()/less_than_equal", """
                        if (!this.forceStateResync && !flag6 && this.teleportDelay <= 400 && !this.wasRiding && this.wasOnGround == this.entity.onGround()) { // Paper - fix desync when a player is added to the tracker
        """);
        source.insert("tail ServerEntity/sendChanges()/block [11/33]", """
                    this.forceStateResync = false; // Paper - fix desync when a player is added to the tracker
        """);
        source.replace("ServerEntity/sendPairingData(ServerPlayer, Consumer<Packet<ClientGamePacketListener>>)/new ClientboundSetEquipmentPacket", """
                        sender.accept(new ClientboundSetEquipmentPacket(this.entity.getId(), list, true)); // Paper - data sanitization
        """);
    }
}
