package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WitherSkeleton implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head WitherSkeleton/canBeAffected(MobEffectInstance)/block", "tail WitherSkeleton/canBeAffected(MobEffectInstance)", """
                return effect.getEffect() == MobEffects.WITHER && this.level().paperConfig().entities.mobEffects.immuneToWitherEffect.witherSkeleton ? false : super.canBeAffected(effect); // Paper - Add config for mobs immune to default effects
        """);
    }
}
