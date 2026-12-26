package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ServerEntity/trackedPlayers", """
            final Set<ServerPlayerConnection> trackedPlayers; // Paper - private -> package
        """);
        source.replace("ServerEntity/<init>(ServerLevel, Entity, int, boolean, Consumer<Packet<?>>, Set<ServerPlayerConnection>)/call emptyList", """
                this.lastPassengers = com.google.common.collect.ImmutableList.of(); // Paper - optimize passenger checks
        """);
        source.replace("before ServerEntity/sendChanges()/if [3/24]", "before ServerEntity/sendChanges()/integer", """
                    if (this.level.paperConfig.mapItemFrameCursorUpdateInterval > 0 && this.tickCount % this.level.paperConfig.mapItemFrameCursorUpdateInterval == 0 && itemstack.getItem() instanceof MapItem) { // CraftBukkit - Moved this.tickCounter % 10 logic here so item frames do not enter the other blocks // Paper - Make item frame map cursor update interval configurable
        """);
        source.replace("before ServerEntity/sendChanges()/vec3d", "after ServerEntity/sendChanges()/flag1", """
                        // Paper start - reduce allocation of Vec3D here
                        double vec3d_dx = this.entity.getX() - 2.44140625E-4D*(this.xp);
                        double vec3d_dy = this.entity.getY() - 2.44140625E-4D*(this.yp);
                        double vec3d_dz = this.entity.getZ() - 2.44140625E-4D*(this.zp);
                        boolean flag1 = (vec3d_dx * vec3d_dx + vec3d_dy * vec3d_dy + vec3d_dz * vec3d_dz) >= 7.62939453125E-6D;
                        // Paper end - reduce allocation of Vec3D here
        """);
        source.replace("before ServerEntity/sendChanges()/k", "after ServerEntity/sendChanges()/i1", """
                            // Paper start - remove allocation of Vec3D here
                            long k = ClientboundMoveEntityPacket.entityToPacket(vec3d_dx);
                            long l = ClientboundMoveEntityPacket.entityToPacket(vec3d_dy);
                            long i1 = ClientboundMoveEntityPacket.entityToPacket(vec3d_dz);
                            // Paper end - remove allocation of Vec3D here
        """);
        source.replace("ServerEntity/sendChanges()/less_than_equal", """
                            if (!flag4 && this.teleportDelay <= 400 && !this.wasRiding && this.wasOnGround == this.entity.isOnGround() && !(com.destroystokyo.paper.PaperConfig.sendFullPosForHardCollidingEntities && this.entity.hardCollides())) { // Paper - send full pos for hard colliding entities to prevent collision problems due to desync
        """);
        source.insert("before ServerEntity/broadcastAndSend(Packet<?>)", """
            // Paper start - Add broadcast method
            void broadcast(Packet<?> packet) {
                this.broadcast.accept(packet);
            }
            // Paper end

        """);
    }
}
