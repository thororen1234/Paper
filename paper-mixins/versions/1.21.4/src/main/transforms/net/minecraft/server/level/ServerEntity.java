package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ServerEntity/call emptyList", """
            private List<Entity> lastPassengers = com.google.common.collect.ImmutableList.of(); // Paper - optimize passenger checks
        """);
        source.replace("before ServerEntity/<init>(ServerLevel, Entity, int, boolean, Consumer<Packet<?>>)", "after ServerEntity/<init>(ServerLevel, Entity, int, boolean, Consumer<Packet<?>>)/level", """
            // CraftBukkit start
            private final Set<net.minecraft.server.network.ServerPlayerConnection> trackedPlayers;
            public ServerEntity(ServerLevel level, Entity entity, int updateInterval, boolean trackDelta, Consumer<Packet<?>> broadcast, final Set<net.minecraft.server.network.ServerPlayerConnection> trackedPlayers) {
                this.trackedPlayers = trackedPlayers;
            // CraftBukkit end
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
        source.replace("ServerEntity/sendChanges()/new ClientboundSetPassengersPacket", """
                    this.broadcastAndSend(new ClientboundSetPassengersPacket(this.entity)); // CraftBukkit
        """);
        source.replace("ServerEntity/sendChanges()/itemFrame", """
                if (!this.trackedPlayers.isEmpty() && this.entity instanceof ItemFrame itemFrame /*&& this.tickCount % 10 == 0*/) { // CraftBukkit - moved tickCount below // Paper - Perf: Only tick item frames if players can see it
        """);
        source.replace("after ServerEntity/sendChanges()/item", "after ServerEntity/sendChanges()/mapId", """
                    if (this.level.paperConfig().maps.itemFrameCursorUpdateInterval > 0 && this.tickCount % this.level.paperConfig().maps.itemFrameCursorUpdateInterval == 0 && item.getItem() instanceof MapItem) { // CraftBukkit - Moved this.tickCounter % 10 logic here so item frames do not enter the other blocks // Paper - Make item frame map cursor update interval configurable
                        MapId mapId = itemFrame.cachedMapId; // Paper - Perf: Cache map ids on item frames
        """);
        source.replace("ServerEntity/sendChanges()/call isDirty", """
                if (this.forceStateResync || this.tickCount % this.updateInterval == 0 || this.entity.hasImpulse || this.entity.getEntityData().isDirty()) { // Paper - fix desync when a player is added to the tracker
        """);
        source.replace("ServerEntity/sendChanges()/flag1", """
                        // Paper start - reduce allocation of Vec3D here
                        Vec3 base = this.positionCodec.base;
                        double vec3_dx = vec3.x - base.x;
                        double vec3_dy = vec3.y - base.y;
                        double vec3_dz = vec3.z - base.z;
                        boolean flag1 = (vec3_dx * vec3_dx + vec3_dy * vec3_dy + vec3_dz * vec3_dz) >= 7.62939453125E-6D;
                        // Paper end - reduce allocation of Vec3D here
        """);
        source.replace("ServerEntity/sendChanges()/use flag5", """
                        if (this.forceStateResync || flag5 || this.teleportDelay > 400 || this.wasRiding || this.wasOnGround != this.entity.onGround()) { // Paper - fix desync when a player is added to the tracker
        """);
        source.insert("tail ServerEntity/sendChanges()/block [10/28]", """
                    this.forceStateResync = false; // Paper - fix desync when a player is added to the tracker
        """);
        source.insert("head ServerEntity/sendChanges()/block [28/28]", """
                    // CraftBukkit start - Create PlayerVelocity event
                    boolean cancelled = false;

                    if (this.entity instanceof ServerPlayer) {
                        org.bukkit.entity.Player player = (org.bukkit.entity.Player) this.entity.getBukkitEntity();
                        org.bukkit.util.Vector velocity = player.getVelocity();

                        org.bukkit.event.player.PlayerVelocityEvent event = new org.bukkit.event.player.PlayerVelocityEvent(player, velocity.clone());
                        if (!event.callEvent()) {
                            cancelled = true;
                        } else if (!velocity.equals(event.getVelocity())) {
                            player.setVelocity(event.getVelocity());
                        }
                    }

                    if (cancelled) {
                        return;
                    }
                    // CraftBukkit end
        """);
        source.replace("ServerEntity/sendPairingData(ServerPlayer, Consumer<Packet<ClientGamePacketListener>>)/call warn", """
                    // CraftBukkit start - Remove useless error spam, just return
                    // LOGGER.warn("Fetching packet for removed entity {}", this.entity);
                    return;
                    // CraftBukkit end
        """);
        source.insert("after ServerEntity/sendPairingData(ServerPlayer, Consumer<Packet<ClientGamePacketListener>>)/use Collection", """

                    // CraftBukkit start - If sending own attributes send scaled health instead of current maximum health
                    if (this.entity.getId() == player.getId()) {
                        ((ServerPlayer) this.entity).getBukkitEntity().injectScaledMaxHealth(syncableAttributes, false);
                    }
                    // CraftBukkit end
        """);
        source.replace("ServerEntity/sendPairingData(ServerPlayer, Consumer<Packet<ClientGamePacketListener>>)/new ClientboundSetEquipmentPacket", """
                        consumer.accept(new ClientboundSetEquipmentPacket(this.entity.getId(), list, true)); // Paper - data sanitization
        """);
        source.insert("tail ServerEntity/sendPairingData(ServerPlayer, Consumer<Packet<ClientGamePacketListener>>)/block [8/14]", """
                    ((LivingEntity) this.entity).detectEquipmentUpdatesPublic(); // CraftBukkit - SPIGOT-3789: sync again immediately after sending
        """);
        source.insert("before ServerEntity/sendDirtyEntityData()/new ClientboundUpdateAttributesPacket", """
                        // CraftBukkit start - Send scaled max health
                        if (this.entity instanceof ServerPlayer serverPlayer) {
                            serverPlayer.getBukkitEntity().injectScaledMaxHealth(attributesToSync, false);
                        }
                        // CraftBukkit end
        """);
    }
}
