package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityIllagerIllusioner implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("EntityIllagerIllusioner/initPathfinder()/new_array", """
                this.targetSelector.a(1, (new PathfinderGoalHurtByTarget(this, new Class[]{EntityRaider.class})).a(new Class[0])); // CraftBukkit - decompile error
        """);
        source.insert("before EntityIllagerIllusioner/a(EntityLiving, float)/divide", """
                // Paper start
                org.bukkit.event.entity.EntityShootBowEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityShootBowEvent(this, this.getItemInMainHand(), entityarrow.getOriginalItemStack(), entityarrow, entityliving.getRaisedHand(), 0.8F, true);
                if (event.isCancelled()) {
                    event.getProjectile().remove();
                    return;
                }

                if (event.getProjectile() == entityarrow.getBukkitEntity()) {
                    this.world.addEntity(entityarrow);
                }
        """);
        source.replace("after EntityIllagerIllusioner/a(EntityLiving, float)/divide", "tail EntityIllagerIllusioner/a(EntityLiving, float)", """
                // Paper end
        """);
        source.replace("head EntityIllagerIllusioner/a/j()/block", "tail EntityIllagerIllusioner/a/j()", """
                    EntityIllagerIllusioner.this.getGoalTarget().addEffect(new MobEffect(MobEffects.BLINDNESS, 400), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.ATTACK); // CraftBukkit
        """);
        source.replace("head EntityIllagerIllusioner/b/j()/block", "tail EntityIllagerIllusioner/b/j()", """
                    EntityIllagerIllusioner.this.addEffect(new MobEffect(MobEffects.INVISIBILITY, 1200), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.ILLUSION); // CraftBukkit
        """);
    }
}
