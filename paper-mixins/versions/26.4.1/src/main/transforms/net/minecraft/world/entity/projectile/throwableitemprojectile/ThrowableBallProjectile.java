package io.papermc.paper.transforms.net.minecraft.world.entity.projectile.throwableitemprojectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ThrowableBallProjectile implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ThrowableBallProjectile/onHit(HitResult)/call discard", """
                    this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.HIT); // Paper - add Bukkit remove cause
        """);
    }
}
