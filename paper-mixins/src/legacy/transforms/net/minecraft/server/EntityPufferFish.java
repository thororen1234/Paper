package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityPufferFish implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after EntityPufferFish/a(EntityInsentient)/plus", "before EntityPufferFish/a(EntityInsentient)/call a", """
                    entityinsentient.addEffect(new MobEffect(MobEffects.POISON, 60 * i, 0), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.ATTACK); // CraftBukkit
        """);
        source.replace(
            //? if >= 1.14.4 {
            "EntityPufferFish/pickup(EntityHuman)/multiply",
            //?} else {
            /*"EntityPufferFish/d(EntityHuman)/multiply",
            *///?}
            """
                    entityhuman.addEffect(new MobEffect(MobEffects.POISON, 60 * i, 0), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.ATTACK); // CraftBukkit
        """);
    }
}
