package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityIllagerIllusioner implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.15.2 {
        source.replace("EntityIllagerIllusioner/initPathfinder()/new_array", """
                this.targetSelector.a(1, (new PathfinderGoalHurtByTarget(this, new Class[]{EntityRaider.class})).a(new Class[0])); // CraftBukkit - decompile error
        """);
        source.insert("before EntityIllagerIllusioner/a(EntityLiving, float)/divide",
        //?} else if >= 1.14.4 {
        /*source.replace("EntityIllagerIllusioner/initPathfinder()/new_array", """
                this.targetSelector.a(1, (new PathfinderGoalHurtByTarget(this, new Class[]{EntityRaider.class})).a(new Class[0])); // CraftBukkit - decompile error
        """);
        source.insert("after EntityIllagerIllusioner/a(EntityLiving, float)/call shoot",
        *///?} else {
        /*source.insert("after EntityIllagerIllusioner/a(EntityLiving, float)/call shoot",
        *///?}
            """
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
        source.replace(
            //? if >= 1.15.2 {
            "after EntityIllagerIllusioner/a(EntityLiving, float)/divide", "tail EntityIllagerIllusioner/a(EntityLiving, float)",
            //?} else {
            /*"after EntityIllagerIllusioner/a(EntityLiving, float)/call nextFloat", "tail EntityIllagerIllusioner/a(EntityLiving, float)",
            *///?}
            """
                // Paper end
        """);
        source.replace(
            //? if >= 1.14.4 {
            "head EntityIllagerIllusioner/a/j()/block", "tail EntityIllagerIllusioner/a/j()",
            //?} else {
            /*"head EntityIllagerIllusioner/a/j()", "tail EntityIllagerIllusioner/a/j()",
            *///?}
            """
                    EntityIllagerIllusioner.this.getGoalTarget().addEffect(new MobEffect(MobEffects.BLINDNESS, 400), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.ATTACK); // CraftBukkit
        """);
        source.replace(
            //? if >= 1.14.4 {
            "head EntityIllagerIllusioner/b/j()/block", "tail EntityIllagerIllusioner/b/j()",
            //?} else {
            /*"head EntityIllagerIllusioner/b/j()", "tail EntityIllagerIllusioner/b/j()",
            *///?}
            """
                    EntityIllagerIllusioner.this.addEffect(new MobEffect(MobEffects.INVISIBILITY, 1200), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.ILLUSION); // CraftBukkit
        """);
    }
}
