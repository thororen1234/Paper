package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractHurtingProjectile implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("AbstractHurtingProjectile/tick()/call callProjectileHitEvent", """
                            // CraftEventFactory.callProjectileHitEvent(this, movingobjectposition); // Paper - this is an undesired duplicate event
        """);
    }
}
