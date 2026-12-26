package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityPigZombie implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before EntityPigZombie/damageEntity(DamageSource, float)/instance_of", "before EntityPigZombie/damageEntity(DamageSource, float)/call i", """
                    // CraftBukkit start
                    boolean result = super.damageEntity(damagesource, f);

                    if (result && entity instanceof EntityHuman && !((EntityHuman) entity).isCreative() && this.hasLineOfSight(entity)) {
        """);
        source.replace("EntityPigZombie/damageEntity(DamageSource, float)/call damageEntity", """
                    return result;
                    // CraftBukkit end
        """);
        source.replace("head EntityPigZombie/i(EntityLiving)", "after EntityPigZombie/i(EntityLiving)/call ez", """
                // CraftBukkit start
                org.bukkit.event.entity.PigZombieAngerEvent event = new org.bukkit.event.entity.PigZombieAngerEvent((org.bukkit.entity.PigZombie) this.getBukkitEntity(), (entityliving == null) ? null : entityliving.getBukkitEntity(), this.ez());
                this.world.getServer().getPluginManager().callEvent(event);
                if (event.isCancelled()) {
                    return false;
                }
                this.angerLevel = event.getNewAnger();
                // CraftBukkit end
        """);
        source.replace("after EntityPigZombie/PathfinderGoalAngerOther/a(EntityInsentient, EntityLiving)/call i", "after EntityPigZombie/PathfinderGoalAngerOther/a(EntityInsentient, EntityLiving)/call setGoalTarget", """
                        entityinsentient.setGoalTarget(entityliving, org.bukkit.event.entity.EntityTargetEvent.TargetReason.TARGET_ATTACKED_NEARBY_ENTITY, true); // CraftBukkit
        """);
    }
}
