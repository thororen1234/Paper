package io.papermc.paper.transforms.net.minecraft.world.entity.projectile.hurtingprojectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WitherSkull implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("WitherSkull/onHitEntity(EntityHitResult)/call heal", """
                                livingOwner.heal(5.0F, org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason.WITHER); // CraftBukkit
        """);
        source.replace("WitherSkull/onHitEntity(EntityHitResult)/call magic", """
                        wasHurt = var8.hurtServer(serverLevel, this.damageSources().magic().eventEntityDamager(this), 5.0F); // Paper - Fire EntityDamageByEntityEvent for unowned wither skulls // Paper - fix DamageSource API
        """);
        source.replace("WitherSkull/onHitEntity(EntityHitResult)/call addEffect", """
                            livingEntity.addEffect(new MobEffectInstance(MobEffects.WITHER, 20 * witherSeconds, 1), this.getEffectSource(), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.ATTACK); // CraftBukkit
        """);
        if (source.version().equals("26.3")) {
            source.replace("before WitherSkull/onHit(HitResult)/call getX", "after WitherSkull/onHit(HitResult)/call discard", """
                        // CraftBukkit start
                        org.bukkit.event.entity.ExplosionPrimeEvent event = new org.bukkit.event.entity.ExplosionPrimeEvent(this.getBukkitEntity(), 1.0F, false);
                        if (event.callEvent()) {
                            this.level().explode(this, this.getX(), this.getY(), this.getZ(), event.getRadius(), event.getFire(), Level.ExplosionInteraction.MOB);
                        }
                        // CraftBukkit end
                        this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.HIT); // CraftBukkit - add Bukkit remove cause
            """);
        } else {
            source.replace("WitherSkull/onHit(HitResult)/call explode", """
                        this.explode(org.bukkit.event.entity.EntityRemoveEvent.Cause.HIT); // CraftBukkit - add Bukkit remove cause
            """);
            source.replace("before WitherSkull/explode()", "after WitherSkull/explode()/call discard", """
                private void explode(final org.bukkit.event.entity.EntityRemoveEvent.Cause cause) { // CraftBukkit - add Bukkit remove cause
                    // CraftBukkit start
                    org.bukkit.event.entity.ExplosionPrimeEvent event = new org.bukkit.event.entity.ExplosionPrimeEvent(this.getBukkitEntity(), 1.0F, false);
                    if (event.callEvent()) {
                        this.level().explode(this, this.getX(), this.getY(), this.getZ(), event.getRadius(), event.getFire(), Level.ExplosionInteraction.MOB);
                    }
                    // CraftBukkit end
                    this.discard(cause); // CraftBukkit - add Bukkit remove cause
            """);
            source.replace("WitherSkull/killFromHeight()/call explode", """
                    this.explode(org.bukkit.event.entity.EntityRemoveEvent.Cause.OUT_OF_WORLD); // CraftBukkit - add Bukkit remove cause
            """);
        }
    }
}
