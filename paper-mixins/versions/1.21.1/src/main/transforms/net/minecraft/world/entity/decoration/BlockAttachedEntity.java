package io.papermc.paper.transforms.net.minecraft.world.entity.decoration;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockAttachedEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after BlockAttachedEntity/LOGGER", "before BlockAttachedEntity/pos", """
            private int checkInterval; { this.checkInterval = this.getId() % this.level().spigotConfig.hangingTickFrequency; } // Paper - Perf: offset item frame ticking
        """);
        source.replace("before BlockAttachedEntity/hurt(DamageSource, float)/damager", "before BlockAttachedEntity/hurt(DamageSource, float)/event", """
                        Entity damager = (!source.isDirect() && source.getEntity() != null) ? source.getEntity() : source.getDirectEntity(); // Paper - fix DamageSource API
        """);
        source.replace("head BlockAttachedEntity/push(double, double, double)", "before BlockAttachedEntity/push(double, double, double)/if", """
            public void push(double deltaX, double deltaY, double deltaZ, @Nullable Entity pushingEntity) { // Paper - override correct overload
        """);
    }
}
