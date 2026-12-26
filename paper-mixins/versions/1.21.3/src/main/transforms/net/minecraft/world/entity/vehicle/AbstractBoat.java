package io.papermc.paper.transforms.net.minecraft.world.entity.vehicle;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractBoat implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head AbstractBoat/isPushable()", "after AbstractBoat/isPushable()/modifiers", """
            public boolean isCollidable(boolean ignoreClimbing) { // Paper - Climbing should not bypass cramming gamerule
        """);
        source.insert("before AbstractBoat/push(Entity)/instance_of", """
                if (!this.level().paperConfig().collisions.allowVehicleCollisions && this.level().paperConfig().collisions.onlyPlayersCollide && !(entity instanceof Player)) return; // Paper - Collision option for requiring a player participant
        """);
        source.replace("AbstractBoat/floatBoat()/call getX", """
                        this.move(MoverType.SELF, new Vec3(0.0D, d2 - this.getY(), 0.0D)); // Paper - Check distance in entity interactions // TODO Still needed??
        """);
    }
}
