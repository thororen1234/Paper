package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ThrowableProjectile implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ThrowableProjectile/tick()/call hitTargetOrDeflectSelf", """
                    this.preHitTargetOrDeflectSelf(hitResultOnMoveVector); // CraftBukkit - projectile hit event
        """);
    }
}
