package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityShulkerBullet implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail EntityShulkerBullet/<init>(World, EntityLiving, Entity, EnumDirection.EnumAxis)", """
                projectileSource = (org.bukkit.entity.LivingEntity) entityliving.getBukkitEntity(); // CraftBukkit
        """);
        source.insert("after EntityShulkerBullet/<init>(World, EntityLiving, Entity, EnumDirection.EnumAxis)", """

            // CraftBukkit start
            public Entity getTarget() {
                return this.target;
            }

            public void setTarget(Entity e) {
                this.target = e;
                this.dir = EnumDirection.UP;
                this.a(EnumDirection.EnumAxis.X);
            }
            // CraftBukkit end
        """);
        source.replace("after EntityShulkerBullet/tick()/call getType", "tail EntityShulkerBullet/tick()/block [7/15]", """
                        this.preOnHit(movingobjectposition); // CraftBukkit - projectile hit event
        """);
        source.replace("EntityShulkerBullet/a(MovingObjectPositionEntity)/int_literal", """
                        ((EntityLiving) entity).addEffect(new MobEffect(MobEffects.LEVITATION, 200), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.ATTACK); // CraftBukkit
        """);
        source.insert("after EntityShulkerBullet/damageEntity(DamageSource, float)/f", """
                // CraftBukkit start
                if (org.bukkit.craftbukkit.event.CraftEventFactory.handleNonLivingEntityDamageEvent(this, damagesource, f, false)) {
                    return false;
                }
                // CraftBukkit end
        """);
    }
}
