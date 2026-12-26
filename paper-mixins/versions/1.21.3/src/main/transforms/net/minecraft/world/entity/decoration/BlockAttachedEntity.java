package io.papermc.paper.transforms.net.minecraft.world.entity.decoration;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockAttachedEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("BlockAttachedEntity/checkInterval", """
            private int checkInterval; { this.checkInterval = this.getId() % this.level().spigotConfig.hangingTickFrequency; } // Paper - Perf: offset item frame ticking
        """);
        source.replace("BlockAttachedEntity/hurtServer(ServerLevel, DamageSource, float)/damager", """
                        Entity damager = (!source.isDirect() && source.getEntity() != null) ? source.getEntity() : source.getDirectEntity(); // Paper - fix DamageSource API
        """);
        source.replace("head BlockAttachedEntity/push(double, double, double)", "after BlockAttachedEntity/push(double, double, double)/deltaX", """
            public void push(double deltaX, double deltaY, double deltaZ, @Nullable Entity pushingEntity) { // Paper - override correct overload
        """);
    }
}
