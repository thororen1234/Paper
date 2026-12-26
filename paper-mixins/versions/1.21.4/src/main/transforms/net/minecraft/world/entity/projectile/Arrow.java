package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Arrow implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Arrow/tick()", """
            // Paper start - EAR 2
            @Override
            public void inactiveTick() {
                if (this.isInGround()) {
                    this.life++;
                }
                super.inactiveTick();
            }
            // Paper end

        """);
        source.insert("after Arrow/doPostHurtEffects(LivingEntity)/use effectSource [1/2]", """
                            , org.bukkit.event.entity.EntityPotionEffectEvent.Cause.ARROW // CraftBukkit
        """);
        source.replace("after Arrow/doPostHurtEffects(LivingEntity)/call customEffects", "tail Arrow/doPostHurtEffects(LivingEntity)/block [4/4]", """
                    living.addEffect(mobEffectInstance, effectSource, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.ARROW); // CraftBukkit
        """);
    }
}
