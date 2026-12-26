package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractHurtingProjectile implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Level", """
        import net.minecraft.world.phys.EntityHitResult;
        """);
        source.replace("AbstractHurtingProjectile/tick()/call getType", """
                    // Paper start - Call ProjectileCollideEvent
                    if (movingobjectposition instanceof EntityHitResult) {
                        com.destroystokyo.paper.event.entity.ProjectileCollideEvent event = CraftEventFactory.callProjectileCollideEvent(this, (EntityHitResult)movingobjectposition);
                        if (event.isCancelled()) {
                            movingobjectposition = null;
                        }
                    }
                    // Paper end

                    if (movingobjectposition != null && movingobjectposition.getType() != HitResult.Type.MISS) { // Paper - add null check in case cancelled
        """);
        source.replace("AbstractHurtingProjectile/tick()/call callProjectileHitEvent", """
                            // CraftEventFactory.callProjectileHitEvent(this, movingobjectposition); // Paper - this is an undesired duplicate event
        """);
    }
}
