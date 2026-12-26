package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ShulkerBullet implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail ShulkerBullet/<init>(Level, LivingEntity, Entity, Direction.Axis)", """
                this.projectileSource = shooter.getBukkitLivingEntity(); // CraftBukkit
        """);
        source.insert("before ShulkerBullet/getSoundSource()", """
            // CraftBukkit start
            @Nullable
            public Entity getTarget() {
                return this.finalTarget;
            }

            public void setTarget(Entity finalTarget) {
                this.finalTarget = finalTarget;
                this.currentMoveDirection = Direction.UP;
                this.selectNextMoveDirection(Direction.Axis.X);
            }
            // CraftBukkit end

        """);
        source.replace("ShulkerBullet/checkDespawn()/call discard", """
                    this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("ShulkerBullet/tick()/call hitTargetOrDeflectSelf", """
                    this.preHitTargetOrDeflectSelf(hitResult); // CraftBukkit - projectile hit event
        """);
        source.replace("ShulkerBullet/onHitEntity(EntityHitResult)/int_literal", """
                        livingEntity1.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 200), MoreObjects.firstNonNull(owner, this), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.ATTACK); // CraftBukkit
        """);
        source.replace("head ShulkerBullet/destroy()", "after ShulkerBullet/destroy()/call discard", """
                // CraftBukkit start - add Bukkit remove cause
                this.destroy(null);
            }

            private void destroy(org.bukkit.event.entity.EntityRemoveEvent.Cause cause) {
                this.discard(cause);
                // CraftBukkit end
        """);
        source.replace("before ShulkerBullet/onHit(HitResult)/use this", "tail ShulkerBullet/onHit(HitResult)", """
                this.destroy(org.bukkit.event.entity.EntityRemoveEvent.Cause.HIT); // CraftBukkit - add Bukkit remove cause
        """);
        source.insert("head ShulkerBullet/hurtServer(ServerLevel, DamageSource, float)/block", """
                // CraftBukkit start
                if (org.bukkit.craftbukkit.event.CraftEventFactory.handleNonLivingEntityDamageEvent(this, damageSource, amount, false)) {
                    return false;
                }
                // CraftBukkit end
        """);
        source.replace("ShulkerBullet/hurtServer(ServerLevel, DamageSource, float)/call destroy", """
                this.destroy(org.bukkit.event.entity.EntityRemoveEvent.Cause.DEATH); // CraftBukkit - add Bukkit remove cause
        """);
    }
}
