package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ThrowableProjectile implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access HitResult", """
        import net.minecraft.world.phys.EntityHitResult;
        """);
        source.insert("after ThrowableProjectile/tick()/not_equal_to", """
                    // Paper start - Call ProjectileCollideEvent
                    if (movingobjectposition instanceof EntityHitResult) {
                        com.destroystokyo.paper.event.entity.ProjectileCollideEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callProjectileCollideEvent(this, (EntityHitResult)movingobjectposition);
                        if (event.isCancelled()) {
                            movingobjectposition = null;
                        }
                    }
                    if (movingobjectposition != null) {
                    // Paper end
        """);
        source.insert("after ThrowableProjectile/tick()/call preOnHit", """
                    } // Paper
        """);
    }
}
