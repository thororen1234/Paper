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
        source.insert("before EntityFireball/<init>(World, EntityLiving, double, double, double)/call setSize", """
                this.projectileSource = (org.bukkit.entity.LivingEntity) entityliving.getBukkitEntity(); // CraftBukkit
        """);
        source.insert(
            //? if >= 1.10.2 {
            "after EntityFireball/<init>(World, EntityLiving, double, double, double)/access motZ",
            //?} else {
            /*"after EntityFireball/<init>(World, EntityLiving, double, double, double)/access motX",
            *///?}
            """
                // CraftBukkit start - Added setDirection method
                this.setDirection(d0, d1, d2);
            }

            public void setDirection(double d0, double d1, double d2) {
                // CraftBukkit end
        """);
        source.insert("tail EntityFireball/m()/block [9/11]",
        //? if >= 1.10.2 {
            """

                        // CraftBukkit start - Fire ProjectileHitEvent
                        if (this.dead) {
                            CraftEventFactory.callProjectileHitEvent(this, movingobjectposition.entity); // Paper - include entity in movingobjectposition
                        }
                        // CraftBukkit end
        """);
        //?} else {
        /*    """

                        // CraftBukkit start - Fire ProjectileHitEvent
                        if (this.dead) {
                            CraftEventFactory.callProjectileHitEvent(this);
                        }
                        // CraftBukkit end
        """);
        *///?}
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
