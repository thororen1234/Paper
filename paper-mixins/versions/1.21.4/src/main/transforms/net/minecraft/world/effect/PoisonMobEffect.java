package io.papermc.paper.transforms.net.minecraft.world.effect;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PoisonMobEffect implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("PoisonMobEffect/applyEffectTick(ServerLevel, LivingEntity, int)/use level", """
                    entity.hurtServer(level, entity.damageSources().poison(), 1.0F); // CraftBukkit - DamageSource.MAGIC -> CraftEventFactory.POISON
        """);
    }
}
