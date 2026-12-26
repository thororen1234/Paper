package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WitherSkull implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("WitherSkull/onHitEntity(EntityHitResult)/call heal", """
                                livingEntity.heal(5.0F, org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason.WITHER); // CraftBukkit
        """);
        source.replace("WitherSkull/onHitEntity(EntityHitResult)/call magic", """
                        flag = var8.hurtServer(serverLevel, this.damageSources().magic().customEventDamager(this), 5.0F); // Paper - Fire EntityDamageByEntityEvent for unowned wither skulls // Paper - fix DamageSource API
        """);
        source.replace("WitherSkull/onHitEntity(EntityHitResult)/multiply", """
                            livingEntityx.addEffect(new MobEffectInstance(MobEffects.WITHER, 20 * i, 1), this.getEffectSource(), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.ATTACK); // CraftBukkit
        """);
        source.replace("before WitherSkull/onHit(HitResult)/call getX", "after WitherSkull/onHit(HitResult)/call discard", """
                    // CraftBukkit start
                    org.bukkit.event.entity.ExplosionPrimeEvent event = new org.bukkit.event.entity.ExplosionPrimeEvent(this.getBukkitEntity(), 1.0F, false);
                    this.level().getCraftServer().getPluginManager().callEvent(event);

                    if (!event.isCancelled()) {
                        this.level().explode(this, this.getX(), this.getY(), this.getZ(), event.getRadius(), event.getFire(), Level.ExplosionInteraction.MOB);
                    }
                    // CraftBukkit end
                    this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.HIT); // CraftBukkit - add Bukkit remove cause
        """);
    }
}
