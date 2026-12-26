package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityDolphin implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before EntityDolphin/initPathfinder()/new_array", "tail EntityDolphin/initPathfinder()", """
                this.targetSelector.a(1, (new PathfinderGoalHurtByTarget(this, new Class[]{EntityGuardian.class})).a(new Class[0])); // CraftBukkit - decompile error
        """);
        source.insert("after EntityDolphin/a(EntityItem)/call g", """
                        // CraftBukkit start - call EntityPickupItemEvent
                        if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityPickupItemEvent(this, entityitem, 0, false).isCancelled()) {
                            return;
                        }
                        // CraftBukkit end
        """);
        //? if >= 1.15.2 {
        source.replace("head EntityDolphin/b/a()/block", "tail EntityDolphin/b/a()", """
                    return this.a.eq() && this.a.getAirTicks() >= 100 && this.a.world.getWorld().canGenerateStructures(); // MC-151364, SPIGOT-5494: hangs if generate-structures=false
        """);
        //?}
        source.replace("head EntityDolphin/c/c()/block", "tail EntityDolphin/c/c()", """
                    this.c.addEffect(new MobEffect(MobEffects.DOLPHINS_GRACE, 100), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.DOLPHIN); // CraftBukkit
        """);
        source.replace("after EntityDolphin/c/e()/equal_to", "after EntityDolphin/c/e()/new MobEffect", """
                        this.c.addEffect(new MobEffect(MobEffects.DOLPHINS_GRACE, 100), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.DOLPHIN); // CraftBukkit
        """);
    }
}
