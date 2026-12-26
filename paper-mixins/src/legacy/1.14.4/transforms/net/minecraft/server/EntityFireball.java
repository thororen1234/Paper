package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityFireball implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        import org.bukkit.craftbukkit.event.CraftEventFactory; // CraftBukkit
        """);
        source.insert("after EntityFireball/dirZ", """
            public float bukkitYield = 1; // CraftBukkit
            public boolean isIncendiary = true; // CraftBukkit
        """);
        source.insert(
            //? if >= 1.15.2 {
            "before EntityFireball/<init>(EntityTypes<? extends EntityFireball>, EntityLiving, double, double, double, World)/call locX",
            //?} else {
            /*"before EntityFireball/<init>(EntityTypes<? extends EntityFireball>, EntityLiving, double, double, double, World)/call setPositionRotation",
            *///?}
            """
                this.projectileSource = (org.bukkit.entity.LivingEntity) entityliving.getBukkitEntity(); // CraftBukkit
        """);
        source.insert("after EntityFireball/<init>(EntityTypes<? extends EntityFireball>, EntityLiving, double, double, double, World)/call setMot", """
                // CraftBukkit start - Added setDirection method
                this.setDirection(d0, d1, d2);
            }

            public void setDirection(double d0, double d1, double d2) {
                // CraftBukkit end
        """);
        source.replace("EntityFireball/tick()/call getType", """
                    // Paper start - Call ProjectileCollideEvent
                    if (movingobjectposition instanceof MovingObjectPositionEntity) {
                        com.destroystokyo.paper.event.entity.ProjectileCollideEvent event = CraftEventFactory.callProjectileCollideEvent(this, (MovingObjectPositionEntity)movingobjectposition);
                        if (event.isCancelled()) {
                            movingobjectposition = null;
                        }
                    }
                    // Paper end

                    if (movingobjectposition != null && movingobjectposition.getType() != MovingObjectPosition.EnumMovingObjectType.MISS) { // Paper - add null check in case cancelled
        """);
        source.insert("tail EntityFireball/tick()/block [5/7]", """

                        // CraftBukkit start - Fire ProjectileHitEvent
                        if (this.dead) {
                            CraftEventFactory.callProjectileHitEvent(this, movingobjectposition);
                        }
                        // CraftBukkit end
        """);
        source.insert("before EntityFireball/damageEntity(DamageSource, float)/vec3d", """
                        // CraftBukkit start
                        if (CraftEventFactory.handleNonLivingEntityDamageEvent(this, damagesource, f)) {
                            return false;
                        }
                        // CraftBukkit end
        """);
        source.insert("after EntityFireball/damageEntity(DamageSource, float)/type_cast", """
                            this.projectileSource = (org.bukkit.projectiles.ProjectileSource) this.shooter.getBukkitEntity();
        """);
    }
}
