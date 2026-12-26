package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ShulkerBullet implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ShulkerBullet/<init>(Level, LivingEntity, Entity, Direction.Axis)/call selectNextMoveDirection", """
                this.projectileSource = owner.getBukkitEntity(); // CraftBukkit
        """);
        source.insert("before ShulkerBullet/getSoundSource()", """
            // CraftBukkit start
            @Nullable
            public Entity getTarget() {
                return EntityReference.get(this.finalTarget, this.level(), Entity.class);
            }

            public void setTarget(@Nullable Entity finalTarget) {
                this.finalTarget = finalTarget == null ? null : net.minecraft.world.entity.EntityReference.of(finalTarget);
                this.currentMoveDirection = Direction.UP;
                this.selectNextMoveDirection(Direction.Axis.X, finalTarget);
            }
            // CraftBukkit end

        """);
        source.replace("ShulkerBullet/checkDespawn()/call discard", """
                    this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("ShulkerBullet/tick()/call hitTargetOrDeflectSelf", """
                    this.preHitTargetOrDeflectSelf(hitResult); // CraftBukkit - projectile hit event
        """);
        source.replace("ShulkerBullet/onHitEntity(EntityHitResult)/call addEffect", """
                        livingTarget.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 200), MoreObjects.firstNonNull(owner, this), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.ATTACK); // CraftBukkit
        """);
        source.replace("ShulkerBullet/destroy()/call discard", """
                // CraftBukkit start - add Bukkit remove cause
                this.destroy(null);
            }

            private void destroy(org.bukkit.event.entity.EntityRemoveEvent.@Nullable Cause cause) {
                this.discard(cause);
                // CraftBukkit end
        """);
        source.replace("ShulkerBullet/onHit(HitResult)/call destroy", """
                this.destroy(org.bukkit.event.entity.EntityRemoveEvent.Cause.HIT); // CraftBukkit - add Bukkit remove cause
        """);
        source.insert("before ShulkerBullet/hurtServer(ServerLevel, DamageSource, float)/call playSound", """
                // CraftBukkit start
                if (org.bukkit.craftbukkit.event.CraftEventFactory.handleNonLivingEntityDamageEvent(this, source, damage, false)) {
                    return false;
                }
                // CraftBukkit end
        """);
        source.replace("ShulkerBullet/hurtServer(ServerLevel, DamageSource, float)/call destroy", """
                this.destroy(org.bukkit.event.entity.EntityRemoveEvent.Cause.DEATH); // CraftBukkit - add Bukkit remove cause
        """);
    }
}
