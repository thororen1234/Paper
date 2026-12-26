package io.papermc.paper.transforms.net.minecraft.world.entity.projectile.windcharge;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractWindCharge implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head AbstractWindCharge/push(double, double, double)", "after AbstractWindCharge/push(double, double, double)", """
            public void push(double deltaX, double deltaY, double deltaZ, @org.jetbrains.annotations.Nullable Entity pushingEntity) {} // Paper - Add EntityKnockbackByEntityEvent and EntityPushedByEntityAttackEvent
        """);
    }
}
