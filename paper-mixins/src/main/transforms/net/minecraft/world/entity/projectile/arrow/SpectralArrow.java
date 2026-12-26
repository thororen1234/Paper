package io.papermc.paper.transforms.net.minecraft.world.entity.projectile.arrow;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SpectralArrow implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("SpectralArrow/doPostHurtEffects(LivingEntity)/call addEffect", """
                mob.addEffect(effect, this.getEffectSource(), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.ARROW); // CraftBukkit
        """);
    }
}
