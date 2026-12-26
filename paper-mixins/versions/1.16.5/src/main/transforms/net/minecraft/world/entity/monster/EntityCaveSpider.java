package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityCaveSpider implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("EntityCaveSpider/attackEntity(Entity)/multiply", """
                            ((EntityLiving) entity).addEffect(new MobEffect(MobEffects.POISON, b0 * 20, 0), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.ATTACK); // CraftBukkit
        """);
    }
}
