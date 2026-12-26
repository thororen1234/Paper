package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SpectralArrow implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before SpectralArrow/doPostHurtEffects(LivingEntity)/call addEffect", "tail SpectralArrow/doPostHurtEffects(LivingEntity)", """
                living.addEffect(mobEffectInstance, this.getEffectSource(), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.ARROW); // CraftBukkit
        """);
    }
}
