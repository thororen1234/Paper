package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityGuardianElder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after EntityGuardianElder/mobTick()/float_literal", "after EntityGuardianElder/mobTick()/new MobEffect", """
                            entityplayer.addEffect(new MobEffect(mobeffectlist, 6000, 2), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.ATTACK); // CraftBukkit
        """);
    }
}
