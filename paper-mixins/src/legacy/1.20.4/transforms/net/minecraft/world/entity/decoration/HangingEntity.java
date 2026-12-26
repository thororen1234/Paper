package io.papermc.paper.transforms.net.minecraft.world.entity.decoration;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class HangingEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after HangingEntity/block", "before HangingEntity/pos", """
            private int checkInterval; { this.checkInterval = this.getId() % this.level().spigotConfig.hangingTickFrequency; } // Paper - Perf: offset item frame ticking
        """);
        source.replace("before HangingEntity/hurt(DamageSource, float)/damager", "before HangingEntity/hurt(DamageSource, float)/event", """
                        Entity damager = (source.isIndirect() && source.getEntity() != null) ? source.getEntity() : source.getDirectEntity(); // Paper - fix DamageSource API
        """);
        source.replace("head HangingEntity/push(double, double, double)", "before HangingEntity/push(double, double, double)/if", """
            public void push(double deltaX, double deltaY, double deltaZ, @org.jetbrains.annotations.Nullable Entity pushingEntity) { // Paper - add push source entity param
        """);
    }
}
