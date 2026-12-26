package io.papermc.paper.transforms.net.minecraft.world.entity.monster.zombie;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Frostbite implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Frostbite/doHurtTarget(ServerLevel, Entity)/call addEffect", """
                    livingEntity.addEffect(new MobEffectInstance(MobEffects.FREEZING, 60), this, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.ATTACK); // Paper - Add EntityPotionEffectEvent.Cause
        """);
    }
}
