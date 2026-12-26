package io.papermc.paper.transforms.net.minecraft.world.entity.vehicle;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractMinecart implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head AbstractMinecart/canCollideWith(Entity)/block", "tail AbstractMinecart/canCollideWith(Entity)", """
                // Paper start - fix VehicleEntityCollisionEvent not called when colliding with player
                boolean collides = Boat.canVehicleCollide(this, other);
                if (!collides) {
                    return false;
                }
                org.bukkit.event.vehicle.VehicleEntityCollisionEvent collisionEvent = new org.bukkit.event.vehicle.VehicleEntityCollisionEvent((org.bukkit.entity.Vehicle) getBukkitEntity(), other.getBukkitEntity());

                return collisionEvent.callEvent();
                // Paper end - fix VehicleEntityCollisionEvent not called when colliding with player
        """);
        source.replace("head AbstractMinecart/isPushable()", "head AbstractMinecart/isPushable()/block", """
            public boolean isCollidable(boolean ignoreClimbing) { // Paper - Climbing should not bypass cramming gamerule
        """);
        source.insert("before AbstractMinecart/push(Entity)/call hasPassenger", """
                        if (!this.level().paperConfig().collisions.allowVehicleCollisions && this.level().paperConfig().collisions.onlyPlayersCollide && !(entity instanceof Player)) return; // Paper - Collision option for requiring a player participant
        """);
    }
}
