package io.papermc.paper.transforms.net.minecraft.world.entity.vehicle.minecart;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class OldMinecartBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before OldMinecartBehavior/pushAndPickupEntities()/call startRiding", """
                                // CraftBukkit start
                                org.bukkit.event.vehicle.VehicleEntityCollisionEvent collisionEvent = new org.bukkit.event.vehicle.VehicleEntityCollisionEvent(
                                    (org.bukkit.entity.Vehicle) this.minecart.getBukkitEntity(), entity.getBukkitEntity()
                                );
                                if (!collisionEvent.callEvent()) continue;
                                // CraftBukkit end
        """);
        source.insert("before OldMinecartBehavior/pushAndPickupEntities()/call push [1/2]", """
                                // CraftBukkit start
                                if (!this.minecart.isPassengerOfSameVehicle(entity)) {
                                    org.bukkit.event.vehicle.VehicleEntityCollisionEvent collisionEvent = new org.bukkit.event.vehicle.VehicleEntityCollisionEvent(
                                        (org.bukkit.entity.Vehicle) this.minecart.getBukkitEntity(), entity.getBukkitEntity()
                                    );
                                    if (!collisionEvent.callEvent()) continue;
                                }
                                // CraftBukkit end
        """);
        source.insert("after OldMinecartBehavior/pushAndPickupEntities()/call isPushable", """
                            // CraftBukkit start
                            org.bukkit.event.vehicle.VehicleEntityCollisionEvent collisionEvent = new org.bukkit.event.vehicle.VehicleEntityCollisionEvent(
                                (org.bukkit.entity.Vehicle) this.minecart.getBukkitEntity(), entity.getBukkitEntity()
                            );
                            if (!collisionEvent.callEvent()) continue;
                            // CraftBukkit end
        """);
        source.insert("before OldMinecartBehavior/getMaxSpeed(ServerLevel)/call isInWater", """
                // CraftBukkit start
                Double maxSpeed = this.minecart.maxSpeed;
                if (maxSpeed != null) {
                    return this.minecart.isInWater() ? maxSpeed / 2.0 : maxSpeed;
                }
                // CraftBukkit end
        """);
        source.replace("OldMinecartBehavior/getSlowdownFactor()/call isVehicle", """
                if (this.minecart.frictionState == net.kyori.adventure.util.TriState.FALSE) return 1; // Paper
                return this.minecart.isVehicle() || !this.minecart.slowWhenEmpty ? 0.997 : 0.96; // CraftBukkit - add !this.slowWhenEmpty
        """);
    }
}
