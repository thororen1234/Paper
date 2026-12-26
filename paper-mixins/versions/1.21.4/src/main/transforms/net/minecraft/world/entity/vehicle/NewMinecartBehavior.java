package io.papermc.paper.transforms.net.minecraft.world.entity.vehicle;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NewMinecartBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head NewMinecartBehavior/getMaxSpeed(ServerLevel)/block", """
                // CraftBukkit start
                Double maxSpeed = this.minecart.maxSpeed;
                if (maxSpeed != null) {
                    return (this.minecart.isInWater() ? maxSpeed / 2.0D : maxSpeed);
                }
                // CraftBukkit end
        """);
        source.replace("head NewMinecartBehavior/getSlowdownFactor()/block", "tail NewMinecartBehavior/getSlowdownFactor()", """
                if (this.minecart.frictionState == net.kyori.adventure.util.TriState.FALSE) return 1; // Paper
                return this.minecart.isVehicle() || !this.minecart.slowWhenEmpty ? 0.997 : 0.975; // CraftBukkit - add !this.slowWhenEmpty
        """);
        source.insert("before NewMinecartBehavior/pickupEntities(AABB)/flag", """
                                // CraftBukkit start
                                org.bukkit.event.vehicle.VehicleEntityCollisionEvent collisionEvent = new org.bukkit.event.vehicle.VehicleEntityCollisionEvent(
                                    (org.bukkit.entity.Vehicle) this.minecart.getBukkitEntity(),
                                    entity.getBukkitEntity()
                                );
                                if (!collisionEvent.callEvent()) continue;
                                // CraftBukkit end
        """);
        source.insert("after NewMinecartBehavior/pushEntities(AABB)/call isPassenger", """
                                // CraftBukkit start
                                if (!this.minecart.isPassengerOfSameVehicle(entity)) {
                                    org.bukkit.event.vehicle.VehicleEntityCollisionEvent collisionEvent = new org.bukkit.event.vehicle.VehicleEntityCollisionEvent(
                                        (org.bukkit.entity.Vehicle) this.minecart.getBukkitEntity(),
                                        entity.getBukkitEntity()
                                    );
                                    if (!collisionEvent.callEvent()) {
                                        continue;
                                    }
                                }
                                // CraftBukkit end
        """);
        source.insert("after NewMinecartBehavior/pushEntities(AABB)/call isPushable", """
                            // CraftBukkit start
                            org.bukkit.event.vehicle.VehicleEntityCollisionEvent collisionEvent = new org.bukkit.event.vehicle.VehicleEntityCollisionEvent(
                                (org.bukkit.entity.Vehicle) this.minecart.getBukkitEntity(),
                                entity1.getBukkitEntity()
                            );
                            if (!collisionEvent.callEvent()) {
                                continue;
                            }
                            // CraftBukkit end
        """);
    }
}
