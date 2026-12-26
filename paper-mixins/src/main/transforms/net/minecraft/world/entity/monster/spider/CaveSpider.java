package io.papermc.paper.transforms.net.minecraft.world.entity.monster.spider;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CaveSpider implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("CaveSpider/doHurtTarget(ServerLevel, Entity)/call addEffect", """
                            livingEntity.addEffect(new MobEffectInstance(MobEffects.POISON, poisonTime * 20, 0), this, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.ATTACK); // CraftBukkit
        """);
    }
}
