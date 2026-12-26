package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityFireball implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access Vec3D", """
        import net.minecraft.world.phys.MovingObjectPositionEntity;
        """);
        source.insert("after access Vec3D", """

        import org.bukkit.craftbukkit.event.CraftEventFactory; // CraftBukkit
        """);
        source.insert("after EntityFireball/dirZ", """
            public float bukkitYield = 1; // CraftBukkit
            public boolean isIncendiary = true; // CraftBukkit
        """);
        source.insert("before EntityFireball/<init>(EntityTypes<? extends EntityFireball>, double, double, double, double, double, double, World)/d6", """
                // CraftBukkit start - Added setDirection method
                this.setDirection(d3, d4, d5);
            }

            public void setDirection(double d3, double d4, double d5) {
                // CraftBukkit end
        """);
        source.replace("before EntityFireball/tick()/call getType", "tail EntityFireball/tick()/block [5/7]", """
                    // Paper start - Call ProjectileCollideEvent
                    if (movingobjectposition instanceof MovingObjectPositionEntity) {
                        com.destroystokyo.paper.event.entity.ProjectileCollideEvent event = CraftEventFactory.callProjectileCollideEvent(this, (MovingObjectPositionEntity)movingobjectposition);
                        if (event.isCancelled()) {
                            movingobjectposition = null;
                        }
                    }
                    // Paper end

                    if (movingobjectposition != null && movingobjectposition.getType() != MovingObjectPosition.EnumMovingObjectType.MISS) { // Paper - add null check in case cancelled
                        this.preOnHit(movingobjectposition); // CraftBukkit - projectile hit event

                        // CraftBukkit start - Fire ProjectileHitEvent
                        if (this.dead) {
                            // CraftEventFactory.callProjectileHitEvent(this, movingobjectposition); // Paper - this is an undesired duplicate event
                        }
                        // CraftBukkit end
        """);
        source.insert("before EntityFireball/damageEntity(DamageSource, float)/vec3d", """
                        // CraftBukkit start
                        if (CraftEventFactory.handleNonLivingEntityDamageEvent(this, damagesource, f, false)) {
                            return false;
                        }
                        // CraftBukkit end
        """);
    }
}
