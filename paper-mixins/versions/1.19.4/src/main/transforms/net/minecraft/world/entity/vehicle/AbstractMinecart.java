package io.papermc.paper.transforms.net.minecraft.world.entity.vehicle;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractMinecart implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before AbstractMinecart/flyingX", "after AbstractMinecart/flyingZ", """
            private double flyingX = 0.949999988079071D; // Paper - restore vanilla precision
            private double flyingY = 0.949999988079071D; // Paper - restore vanilla precision
            private double flyingZ = 0.949999988079071D; // Paper - restore vanilla precision
        """);
        source.replace("head AbstractMinecart/canCollideWith(Entity)/block", "tail AbstractMinecart/canCollideWith(Entity)", """
                // Paper start - fixed VehicleEntityCollisionEvent not called when colliding with player
                boolean collides = Boat.canVehicleCollide(this, other);
                if (!collides) {
                    return false;
                }
                org.bukkit.event.vehicle.VehicleEntityCollisionEvent collisionEvent = new org.bukkit.event.vehicle.VehicleEntityCollisionEvent((org.bukkit.entity.Vehicle) getBukkitEntity(), other.getBukkitEntity());

                return collisionEvent.callEvent();
                // Paper end
        """);
        source.replace("head AbstractMinecart/isPushable()", "head AbstractMinecart/isPushable()/block", """
            public boolean isCollidable(boolean ignoreClimbing) { // Paper
        """);
        source.insert("before AbstractMinecart/push(Entity)/call hasPassenger", """
                        if (!this.level.paperConfig().collisions.allowVehicleCollisions && this.level.paperConfig().collisions.onlyPlayersCollide && !(entity instanceof Player)) return; // Paper
        """);
    }
}
