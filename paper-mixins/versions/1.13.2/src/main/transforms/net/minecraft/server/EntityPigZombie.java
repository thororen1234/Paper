package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityPigZombie implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("EntityPigZombie/damageEntity(DamageSource, float)/call u", """
                    // CraftBukkit start
                    boolean result = super.damageEntity(damagesource, f);

                    if (result && entity instanceof EntityHuman && !((EntityHuman) entity).u()) {
        """);
        source.replace("EntityPigZombie/damageEntity(DamageSource, float)/call damageEntity", """
                    return result;
                    // CraftBukkit end
        """);
        source.replace("head EntityPigZombie/a(Entity)", "after EntityPigZombie/a(Entity)/plus", """
                // CraftBukkit start
                org.bukkit.event.entity.PigZombieAngerEvent event = new org.bukkit.event.entity.PigZombieAngerEvent((org.bukkit.entity.PigZombie) this.getBukkitEntity(), (entity == null) ? null : entity.getBukkitEntity(), 400 + this.random.nextInt(400));
                this.world.getServer().getPluginManager().callEvent(event);
                if (event.isCancelled()) {
                    return;
                }
                this.angerLevel = event.getNewAnger();
                // CraftBukkit end
        """);
    }
}
