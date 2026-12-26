package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityWitherSkull implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access MovingObjectPositionEntity", """

        import org.bukkit.event.entity.ExplosionPrimeEvent; // CraftBukkit
        """);
        source.replace("EntityWitherSkull/a(MovingObjectPositionEntity)/call heal", """
                                entityliving.heal(5.0F, org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason.WITHER); // CraftBukkit
        """);
        source.replace("EntityWitherSkull/a(MovingObjectPositionEntity)/multiply", """
                            ((EntityLiving) entity).addEffect(new MobEffect(MobEffects.WITHER, 20 * b0, 1), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.ATTACK); // CraftBukkit
        """);
        source.replace("EntityWitherSkull/a(MovingObjectPosition)/call locX", """
                    // CraftBukkit start
                    // this.world.createExplosion(this, this.locX(), this.locY(), this.locZ(), 1.0F, false, explosion_effect);
                    ExplosionPrimeEvent event = new ExplosionPrimeEvent(this.getBukkitEntity(), 1.0F, false);
                    this.world.getServer().getPluginManager().callEvent(event);

                    if (!event.isCancelled()) {
                        this.world.createExplosion(this, this.locX(), this.locY(), this.locZ(), event.getRadius(), event.getFire(), explosion_effect);
                    }
                    // CraftBukkit end
        """);
    }
}
