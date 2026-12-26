package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityProjectile implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access Vec3D", """
        import net.minecraft.world.phys.MovingObjectPositionEntity;
        """);
        source.replace("after EntityProjectile/tick()/not_equal_to", "tail EntityProjectile/tick()/block [6/10]", """
                    // Paper start - Call ProjectileCollideEvent
                    if (movingobjectposition instanceof MovingObjectPositionEntity) {
                        com.destroystokyo.paper.event.entity.ProjectileCollideEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callProjectileCollideEvent(this, (MovingObjectPositionEntity)movingobjectposition);
                        if (event.isCancelled()) {
                            movingobjectposition = null;
                        }
                    }
                    if (movingobjectposition != null) {
                    // Paper end
                    this.preOnHit(movingobjectposition); // CraftBukkit - projectile hit event
                    } // Paper
        """);
    }
}
