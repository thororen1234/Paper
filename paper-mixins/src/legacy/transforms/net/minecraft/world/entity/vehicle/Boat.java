package io.papermc.paper.transforms.net.minecraft.world.entity.vehicle;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Boat implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head Boat/isPushable()", "head Boat/isPushable()/block", """
            public boolean isCollidable(boolean ignoreClimbing) { // Paper - Climbing should not bypass cramming gamerule
        """);
        source.insert("after Boat/push(Entity)/entity", """
                if (!this.level().paperConfig().collisions.allowVehicleCollisions && this.level().paperConfig().collisions.onlyPlayersCollide && !(entity instanceof Player)) return; // Paper - Collision option for requiring a player participant
        """);
        //? if >= 1.21.1 {
        source.replace("after Boat/floatBoat()/call move", "after Boat/floatBoat()/call getX", """
                        this.move(MoverType.SELF, new Vec3(0.0D, d2 - this.getY(), 0.0D)); // Paper - Check distance in entity interactions // TODO Still needed?
        """);
        //?} else {
        /*source.replace("Boat/floatBoat()/call getX", """
                    this.move(MoverType.SELF, new Vec3(0.0, ((double) (this.getWaterLevelAbove() - this.getBbHeight()) + 0.101D) - this.getY(), 0.0)); // Paper - Improve boat collision performance
        """);
        *///?}
    }
}
