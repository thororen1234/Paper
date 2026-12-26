package io.papermc.paper.transforms.net.minecraft.server;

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
            public EntityLiving getShooter() {
                return this.shooter;
            }

            public void setShooter(EntityLiving e) {
                this.shooter = e;
            }

            public Entity getTarget() {
                return this.target;
            }

            public void setTarget(Entity e) {
                this.target = e;
                this.c = EnumDirection.UP;
                this.a(EnumDirection.EnumAxis.X);
            }
            // CraftBukkit end
        """);
        source.insert("head EntityShulkerBullet/a(MovingObjectPosition)", """
                org.bukkit.craftbukkit.event.CraftEventFactory.callProjectileHitEvent(this, movingobjectposition); // Craftbukkit - Call event
        """);
        source.replace("after EntityShulkerBullet/a(MovingObjectPosition)/instance_of", "after EntityShulkerBullet/a(MovingObjectPosition)/new MobEffect", """
                            ((EntityLiving) movingobjectposition.entity).addEffect(new MobEffect(MobEffects.LEVITATION, 200), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.ATTACK); // CraftBukkit
        """);
    }
}
