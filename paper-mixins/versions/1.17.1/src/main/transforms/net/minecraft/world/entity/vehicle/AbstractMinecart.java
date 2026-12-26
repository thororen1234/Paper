package io.papermc.paper.transforms.net.minecraft.world.entity.vehicle;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractMinecart implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access BlockTags", """
        import net.minecraft.server.level.ServerPlayer;
        """);
        source.replace("before AbstractMinecart/flyingX", "after AbstractMinecart/flyingZ", """
            private double flyingX = 0.949999988079071D; // Paper - restore vanilla precision
            private double flyingY = 0.949999988079071D; // Paper - restore vanilla precision
            private double flyingZ = 0.949999988079071D; // Paper - restore vanilla precision
        """);
        source.replace("head AbstractMinecart/isPushable()", "head AbstractMinecart/isPushable()/block", """
            public boolean isCollidable(boolean ignoreClimbing) { // Paper
        """);
        source.insert("before AbstractMinecart/push(Entity)/call hasPassenger", """
                        if (!this.level.paperConfig.allowVehicleCollisions && this.level.paperConfig.onlyPlayersCollide && !(entity instanceof ServerPlayer)) return; // Paper
        """);
    }
}
