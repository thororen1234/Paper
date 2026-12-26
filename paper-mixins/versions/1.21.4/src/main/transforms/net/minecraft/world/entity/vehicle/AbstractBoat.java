package io.papermc.paper.transforms.net.minecraft.world.entity.vehicle;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractBoat implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before AbstractBoat/<init>(EntityType<? extends AbstractBoat>, Level, Supplier<Item>)", """
            // CraftBukkit start
            // PAIL: Some of these haven't worked since a few updates, and since 1.9 they are less and less applicable.
            public double maxSpeed = 0.4D;
            public double occupiedDeceleration = 0.2D;
            public double unoccupiedDeceleration = -1;
            public boolean landBoats = false;
            private org.bukkit.Location lastLocation;
            // CraftBukkit end

        """);
        source.replace("head AbstractBoat/isPushable()", "after AbstractBoat/isPushable()/modifiers", """
            public boolean isCollidable(boolean ignoreClimbing) { // Paper - Climbing should not bypass cramming gamerule
        """);
        source.insert("before AbstractBoat/push(Entity)/instance_of", """
                if (!this.level().paperConfig().collisions.allowVehicleCollisions && this.level().paperConfig().collisions.onlyPlayersCollide && !(entity instanceof Player)) return; // Paper - Collision option for requiring a player participant
        """);
        source.insert("after AbstractBoat/push(Entity)/less_than", """
                        // CraftBukkit start
                        if (!this.isPassengerOfSameVehicle(entity)) {
                            org.bukkit.event.vehicle.VehicleEntityCollisionEvent event = new org.bukkit.event.vehicle.VehicleEntityCollisionEvent(
                                (org.bukkit.entity.Vehicle) this.getBukkitEntity(),
                                entity.getBukkitEntity()
                            );
                            if (!event.callEvent()) return;
                        }
                        // CraftBukkit end
        """);
        source.insert("after AbstractBoat/push(Entity)/less_than_equal", """
                    // CraftBukkit start
                    if (!this.isPassengerOfSameVehicle(entity)) {
                        org.bukkit.event.vehicle.VehicleEntityCollisionEvent event = new org.bukkit.event.vehicle.VehicleEntityCollisionEvent(
                            (org.bukkit.entity.Vehicle) this.getBukkitEntity(),
                            entity.getBukkitEntity()
                        );
                        if (!event.callEvent()) return;
                    }
                    // CraftBukkit end
        """);
        source.insert("before AbstractBoat/tick()/use this [22/45]", """
                // CraftBukkit start
                org.bukkit.Location to = org.bukkit.craftbukkit.util.CraftLocation.toBukkit(this.position(), this.level().getWorld(), this.getYRot(), this.getXRot());
                org.bukkit.entity.Vehicle vehicle = (org.bukkit.entity.Vehicle) this.getBukkitEntity();

                new org.bukkit.event.vehicle.VehicleUpdateEvent(vehicle).callEvent();

                if (this.lastLocation != null && !this.lastLocation.equals(to)) {
                    org.bukkit.event.vehicle.VehicleMoveEvent event = new org.bukkit.event.vehicle.VehicleMoveEvent(vehicle, this.lastLocation, to);
                    event.callEvent();
                }
                this.lastLocation = vehicle.getLocation();
                // CraftBukkit end
        """);
        source.replace("AbstractBoat/floatBoat()/call getX", """
                        this.move(MoverType.SELF, new Vec3(0.0D, d2 - this.getY(), 0.0D)); // Paper - Fix some exploit with boats // TODO Still needed?
        """);
        source.insert("before AbstractBoat/remove(Entity.RemovalReason)/if", """
                // CraftBukkit start - add Bukkit remove cause
                this.remove(reason, null);
            }

            @Override
            public void remove(Entity.RemovalReason reason, org.bukkit.event.entity.EntityRemoveEvent.Cause eventCause) {
                // CraftBukkit end
        """);
        source.replace("before AbstractBoat/remove(Entity.RemovalReason)/use super", "tail AbstractBoat/remove(Entity.RemovalReason)", """
                super.remove(reason, eventCause); // CraftBukkit - add Bukkit remove cause
        """);
    }
}
