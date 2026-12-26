package io.papermc.paper.transforms.net.minecraft.world.entity.vehicle;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Boat implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access SoundEvent", """
        import net.minecraft.server.level.ServerPlayer;
        """);
        source.replace("head Boat/isPushable()", "head Boat/isPushable()/block", """
            public boolean isCollidable(boolean ignoreClimbing) { // Paper
        """);
        source.insert("after Boat/push(Entity)/entity", """
                if (!this.level.paperConfig.allowVehicleCollisions && this.level.paperConfig.onlyPlayersCollide && !(entity instanceof ServerPlayer)) return; // Paper
        """);
        source.replace("before Boat/floatBoat()/call getX", "after Boat/floatBoat()/call multiply", """
                    this.move(MoverType.SELF, new Vec3(0.0, ((double) (this.getWaterLevelAbove() - this.getBbHeight()) + 0.101D) - this.getY(), 0.0)); // Paper
                    this.setDeltaMovement(this.getDeltaMovement().multiply(1.0D, 0.0D, 1.0D)); // Paper
        """);
    }
}
