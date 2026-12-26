package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntitySpectralArrow implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before EntitySpectralArrow/a(EntityLiving)/call addEffect", "tail EntitySpectralArrow/a(EntityLiving)", """
                entityliving.addEffect(mobeffect, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.ARROW); // CraftBukkit
        """);
    }
}
