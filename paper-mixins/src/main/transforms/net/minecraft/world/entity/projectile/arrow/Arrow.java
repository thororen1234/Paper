package io.papermc.paper.transforms.net.minecraft.world.entity.projectile.arrow;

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
        source.replace("Arrow/doPostHurtEffects(LivingEntity)/call addEffect", """
                potionContents.forEachEffect(effect -> mob.addEffect(effect, effectSource, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.ARROW), durationScale); // CraftBukkit
        """);
    }
}
