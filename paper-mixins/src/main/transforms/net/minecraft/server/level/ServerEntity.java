package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ServerEntity/call emptyList", """
            private List<Entity> lastPassengers = com.google.common.collect.ImmutableList.of(); // Paper - optimize passenger checks
        """);
        source.insert("after ServerEntity/annotation", """
            private final Set<net.minecraft.server.network.ServerPlayerConnection> trackedPlayers; // Paper
            // Paper start - Rework map holder tracking
            private final Set<ServerPlayer> mapFrameViewers = new it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet<>();
            private @Nullable MapId viewedMapId;
            // Paper end - Rework map holder tracking
        """);
        source.insert("before ServerEntity/<init>(ServerLevel, Entity, UpdateInterval, boolean, ServerEntity.Synchronizer)/block", """
                , final Set<net.minecraft.server.network.ServerPlayerConnection> trackedPlayers // Paper
        """);
        source.insert("before ServerEntity/<init>(ServerLevel, Entity, UpdateInterval, boolean, ServerEntity.Synchronizer)/use level", """
                this.trackedPlayers = trackedPlayers; // Paper
        """);
        if (source.version().equals("26.3")) {
            source.insert("before ServerEntity/sendChanges()", """
                // Paper start - fix desync when a player is added to the tracker
                private boolean forceStateResync;
                public void onPlayerAdd() {
                    this.forceStateResync = true;
                }
                // Paper end - fix desync when a player is added to the tracker

            """);
        }
        source.insert("before ServerEntity/sendChanges()/call updateDataBeforeSync", """
                // Paper start - optimise collisions
                if (((ca.spottedleaf.moonrise.patches.chunk_system.entity.ChunkSystemEntity)this.entity).moonrise$isHardColliding()) {
                    this.teleportDelay = 9999;
                }
                // Paper end - optimise collisions
        """);
        source.insert("after ServerEntity/sendChanges()/new ClientboundSetPassengersPacket", """
                    // Paper start - Allow riding players
                    if (this.entity instanceof ServerPlayer player) {
                        player.connection.send(new ClientboundSetPassengersPacket(this.entity));
                    }
                    // Paper end - Allow riding players
        """);
        source.replace("ServerEntity/sendChanges()/frame", """
                if (!this.trackedPlayers.isEmpty() && this.entity instanceof ItemFrame frame /*&& this.tickCount % 10 == 0*/) { // CraftBukkit - moved tickCount below // Paper - Perf: Only tick item frames if players can see it
                    this.updateFrameMapViewers(); // Paper - Rework map holder tracking
        """);
        if (source.version().equals("26.3")) {
            source.replace("after ServerEntity/sendChanges()/itemStack", "after ServerEntity/sendChanges()/call get", """
                        if (this.level.paperConfig().maps.itemFrameCursorUpdateInterval > 0 && this.tickCount % this.level.paperConfig().maps.itemFrameCursorUpdateInterval == 0 && itemStack.getItem() instanceof MapItem) { // CraftBukkit - Moved this.tickCounter % 10 logic here so item frames do not enter the other blocks // Paper - Make item frame map cursor update interval configurable
                            MapId id = frame.cachedMapId; // Paper - Perf: Cache map ids on item frames
            """);
            source.replace("before ServerEntity/sendChanges()/call players", "after ServerEntity/sendChanges()/if [5/19]", """
                                // Paper start - Rework map holder tracking - tick the frame once, then update its viewers
                                data.tickFrame(frame, itemStack);
                                for (final ServerPlayer player : this.mapFrameViewers) {
                                    this.addFrameMapViewer(player, id, data);
            """);
        } else {
            source.replace("after ServerEntity/sendChanges()/itemStack", "after ServerEntity/sendChanges()/call get", """
                        final io.papermc.paper.configuration.type.number.IntOr.Disabled mapUpdateInterval = this.level.paperConfig().maps.itemFrameMapUpdateInterval; // Paper - Rework map holder tracking
                        if (mapUpdateInterval.enabled() && this.tickCount % mapUpdateInterval.intValue() == 0 && itemStack.getItem() instanceof MapItem) { // CraftBukkit - Moved this.tickCounter % 10 logic here so item frames do not enter the other blocks // Paper - Rework map holder tracking
                            MapId id = frame.cachedMapId; // Paper - Perf: Cache map ids on item frames
            """);
            source.replace("before ServerEntity/sendChanges()/call players", "after ServerEntity/sendChanges()/if [5/20]", """
                                // Paper start - Rework map holder tracking - tick the frame once, viewers are sent the map's updates from their own tick
                                data.tickFrame(frame, itemStack);
                                for (final ServerPlayer player : this.mapFrameViewers) {
                                    // re-adding existing viewers is a no-op, this subscribes viewers to map data that did not exist when they started tracking the frame
                                    data.addFrameViewer(player, this.entity.getId());
            """);
        }
        source.insert("after ServerEntity/sendChanges()/enhanced_for_loop", "                    // Paper end - Rework map holder tracking\n");
        if (source.version().equals("26.3")) {
            source.replace("ServerEntity/sendChanges()/call test", """
                    if (this.forceStateResync || this.entity.needsSync || this.updateInterval.test(this.tickCount) || this.entity.getEntityData().isDirty()) { // Paper - fix desync when a player is added to the tracker
            """);
        }
        source.replace("ServerEntity/sendChanges()/call delta", """
                            // Paper start - reduce allocation of Vec3 here
                            Vec3 base = this.positionCodec.base;
                            double dx = currentPosition.x - base.x;
                            double dy = currentPosition.y - base.y;
                            double dz = currentPosition.z - base.z;
                            boolean positionChanged = (dx * dx + dy * dy + dz * dz) >= 7.62939453125E-6D;
                            // Paper end - reduce allocation of Vec3 here
        """);
        if (source.version().equals("26.3")) {
            source.insert("after ServerEntity/sendChanges()/use this [56/60]", """
                        this.forceStateResync = false; // Paper - fix desync when a player is added to the tracker
            """);
            source.insert("before ServerEntity/sendChanges()/use this [59/60]", """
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
            source.replace("ServerEntity/createMovePacket(PositionPath, byte, byte, boolean, boolean)/call getRequiresPrecisePosition", """
                    if (this.forceStateResync || this.entity.getRequiresPrecisePosition() || this.teleportDelay > 400 || this.wasRiding || this.wasOnGround != this.entity.onGround()) { // Paper - fix desync when a player is added to the tracker
            """);
        } else {
            source.insert("before ServerEntity/sendChanges()/use this [60/61]", """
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
            source.insert("before ServerEntity/removePairing(ServerPlayer)", """
                // Paper start - Sync entity tracker on teleport
                public void onTeleport() {
                    final Vec3 position = this.entity.trackingPosition();
                    this.interpolationTracker.clear();
                    this.synchronizer.sendToTrackingPlayers(ClientboundEntityPositionSyncPacket.of(this.entity, PositionPath.of(position)));
                    this.positionCodec.setBase(position);
                    this.lastSentYRot = Mth.packDegrees(this.entity.getYRot());
                    this.lastSentXRot = Mth.packDegrees(this.entity.getXRot());
                    this.lastSentYHeadRot = Mth.packDegrees(this.entity.getYHeadRot());
                    this.wasOnGround = this.entity.onGround();
                    this.teleportDelay = 0;
                }
                // Paper end - Sync entity tracker on teleport

            """);
        }
        source.insert("before ServerEntity/removePairing(ServerPlayer)/call stopSeenByPlayer", """
                // Paper start - Rework map holder tracking
                if (this.mapFrameViewers.remove(player)) {
                    this.removeFrameMapViewer(player, this.viewedMapId);
                }
                // Paper end - Rework map holder tracking
        """);
        if (source.version().equals("26.3")) {
            source.insert("after ServerEntity/addPairing(ServerPlayer)/call startSeenByPlayer", """
                    // Paper start - Rework map holder tracking - send the framed map right away instead of at the next frame update
                    if (this.entity instanceof ItemFrame) {
                        this.updateFrameMapViewers();
                        this.mapFrameViewers.add(player);
                        this.addFrameMapViewer(player);
                    }
                    // Paper end - Rework map holder tracking
                }

                // Paper start - Rework map holder tracking
                // Players tracking a framed map are holders of that map until they stop tracking the frame or the frame's map changes
                private void updateFrameMapViewers() {
                    final ItemFrame frame = (ItemFrame) this.entity;
                    // only maps are ticked by the frame, so only subscribe viewers to those
                    final MapId mapId = frame.getItem().getItem() instanceof MapItem ? frame.cachedMapId : null;
                    if (java.util.Objects.equals(mapId, this.viewedMapId)) {
                        return;
                    }
                    final MapId oldMapId = this.viewedMapId;
                    this.viewedMapId = mapId;
                    for (final ServerPlayer player : this.mapFrameViewers) {
                        this.removeFrameMapViewer(player, oldMapId);
                        this.addFrameMapViewer(player);
                    }
            """);
            source.insert("before ServerEntity/sendPairingData(ServerPlayer, Consumer<Packet<ClientGamePacketListener>>)", """
                private void addFrameMapViewer(final ServerPlayer player) {
                    final MapId mapId = this.viewedMapId;
                    final MapItemSavedData data = mapId == null ? null : MapItem.getSavedData(mapId, this.level);
                    if (data != null) {
                        this.addFrameMapViewer(player, mapId, data);
                    }
                }

                // Also called at every frame update, which re-adds existing viewers (no-op) and picks up map data that did not exist at pairing
                private void addFrameMapViewer(final ServerPlayer player, final MapId mapId, final MapItemSavedData data) {
                    data.addFrameViewer(player, this.entity.getId());
                    final Packet<?> packet = data.getUpdatePacket(mapId, player);
                    if (packet != null) {
                        player.connection.send(packet);
                    }
                }

                private void removeFrameMapViewer(final ServerPlayer player, final @Nullable MapId mapId) {
                    final MapItemSavedData data = mapId == null ? null : MapItem.getSavedData(mapId, this.level);
                    if (data != null) {
                        data.removeFrameViewer(player, this.entity.getId());
                    }
                }
                // Paper end - Rework map holder tracking

            """);
        } else {
            source.insert("after ServerEntity/addPairing(ServerPlayer)/call startSeenByPlayer", """
                    // Paper start - Rework map holder tracking - send the framed map right away instead of at the viewer's next map update
                    if (this.entity instanceof ItemFrame) {
                        this.updateFrameMapViewers();
                        this.mapFrameViewers.add(player);
                        this.addFrameMapViewer(player);
                    }
                    // Paper end - Rework map holder tracking
                }

                // Paper start - Rework map holder tracking
                // Players tracking a framed map are holders of that map until they stop tracking the frame or the frame's map changes
                private void updateFrameMapViewers() {
                    final ItemFrame frame = (ItemFrame) this.entity;
                    // only maps are ticked by the frame, so only subscribe viewers to those
                    final MapId mapId = frame.getItem().getItem() instanceof MapItem ? frame.cachedMapId : null;
                    if (java.util.Objects.equals(mapId, this.viewedMapId)) {
                        return;
                    }
                    final MapId oldMapId = this.viewedMapId;
                    this.viewedMapId = mapId;
                    for (final ServerPlayer player : this.mapFrameViewers) {
                        this.removeFrameMapViewer(player, oldMapId);
                        this.addFrameMapViewer(player);
                    }
            """);
            source.insert("before ServerEntity/sendPairingData(ServerPlayer, Consumer<Packet<ClientGamePacketListener>>)", """
                private void addFrameMapViewer(final ServerPlayer player) {
                    final MapId mapId = this.viewedMapId;
                    final MapItemSavedData data = mapId == null ? null : MapItem.getSavedData(mapId, this.level);
                    if (data != null) {
                        data.addFrameViewer(player, this.entity.getId());
                        final Packet<?> packet = data.getUpdatePacket(mapId, player);
                        if (packet != null) {
                            player.connection.send(packet);
                        }
                    }
                }

                private void removeFrameMapViewer(final ServerPlayer player, final @Nullable MapId mapId) {
                    final MapItemSavedData data = mapId == null ? null : MapItem.getSavedData(mapId, this.level);
                    if (data != null) {
                        data.removeFrameViewer(player, this.entity.getId());
                    }
                }
                // Paper end - Rework map holder tracking

            """);
        }
        source.replace("ServerEntity/sendPairingData(ServerPlayer, Consumer<Packet<ClientGamePacketListener>>)/call warn", """
                    // CraftBukkit start - Remove useless error spam, just return
                    // LOGGER.warn("Fetching packet for removed entity {}", this.entity);
                    return;
                    // CraftBukkit end
        """);
        if (source.version().equals("26.4.1")) {
            source.insert("before ServerEntity/sendPairingData(ServerPlayer, Consumer<Packet<ClientGamePacketListener>>)/call getAddEntityPacket", """
                    // Paper start - Sync entity tracker on teleport - passengers are never sent a position, so spawn them where they are
                    if (this.entity.isPassenger()) {
                        this.positionCodec.setBase(this.entity.trackingPosition());
                        this.wasRiding = true;
                    } else if (this.entity instanceof ServerPlayer
                        && (net.minecraft.core.SectionPos.blockToSectionCoord(this.getPositionBase().x()) != this.entity.chunkPosition().x()
                            || net.minecraft.core.SectionPos.blockToSectionCoord(this.getPositionBase().z()) != this.entity.chunkPosition().z())) {
                        this.onTeleport(); // the client always ticks players, so one spawned in a chunk it has not loaded would drag its riders (real or plugin-sent) there
                    }
                    // Paper end - Sync entity tracker on teleport
            """);
        }
        source.insert("before ServerEntity/sendPairingData(ServerPlayer, Consumer<Packet<ClientGamePacketListener>>)/new ClientboundUpdateAttributesPacket", """
                        // CraftBukkit start - If sending own attributes send scaled health instead of current maximum health
                        if (this.entity.getId() == player.getId()) {
                            ((ServerPlayer) this.entity).getBukkitEntity().injectScaledMaxHealth(attributes, false);
                        }
                        // CraftBukkit end
        """);
        source.replace("ServerEntity/sendPairingData(ServerPlayer, Consumer<Packet<ClientGamePacketListener>>)/new ClientboundSetEquipmentPacket", """
                        broadcast.accept(new ClientboundSetEquipmentPacket(this.entity.getId(), slots, true)); // Paper - data sanitization
        """);
        source.insert("after ServerEntity/sendPairingData(ServerPlayer, Consumer<Packet<ClientGamePacketListener>>)/if [7/10]", """
                    ((LivingEntity) this.entity).detectEquipmentUpdates(); // CraftBukkit - SPIGOT-3789: sync again immediately after sending
        """);
        source.insert("before ServerEntity/sendDirtyEntityData()/new ClientboundUpdateAttributesPacket", """
                        // CraftBukkit start - Send scaled max health
                        if (this.entity instanceof ServerPlayer serverPlayer) {
                            serverPlayer.getBukkitEntity().injectScaledMaxHealth(attributes, false);
                        }
                        // CraftBukkit end
        """);
    }
}
