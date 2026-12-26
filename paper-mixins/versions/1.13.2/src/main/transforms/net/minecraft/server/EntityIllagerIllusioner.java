package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityIllagerIllusioner implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after EntityIllagerIllusioner/a(EntityLiving, float)/call shoot", """
                // Paper start
                org.bukkit.event.entity.EntityShootBowEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityShootBowEvent(this, this.getItemInMainHand(), this.getItemInOffHand(), entityarrow,0.8F);
                if (event.isCancelled()) {
                    event.getProjectile().remove();
                    return;
                }

                if (event.getProjectile() == entityarrow.getBukkitEntity()) {
                    this.world.addEntity(entityarrow);
                }
        """);
        source.replace("after EntityIllagerIllusioner/a(EntityLiving, float)/call nextFloat", "tail EntityIllagerIllusioner/a(EntityLiving, float)", """
                // Paper end
        """);
        source.replace("head EntityIllagerIllusioner/a/j()", "tail EntityIllagerIllusioner/a/j()", """
                    EntityIllagerIllusioner.this.getGoalTarget().addEffect(new MobEffect(MobEffects.BLINDNESS, 400), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.ATTACK); // CraftBukkit
        """);
        source.replace("head EntityIllagerIllusioner/b/j()", "tail EntityIllagerIllusioner/b/j()", """
                    EntityIllagerIllusioner.this.addEffect(new MobEffect(MobEffects.INVISIBILITY, 1200), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.ILLUSION); // CraftBukkit
        """);
    }
}
