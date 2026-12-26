package io.papermc.paper.transforms.net.minecraft.world.effect;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class HealOrHarmMobEffect implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("HealOrHarmMobEffect/applyEffectTick(ServerLevel, LivingEntity, int)/call max", """
                    entity.heal(Math.max(4 << amplifier, 0), org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason.MAGIC); // CraftBukkit
        """);
        source.replace("HealOrHarmMobEffect/applyInstantenousEffect(ServerLevel, Entity, Entity, LivingEntity, int, double)/call heal", """
                    entity.heal(i, org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason.MAGIC); // CraftBukkit
        """);
    }
}
