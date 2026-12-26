package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WitherSkeleton implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("WitherSkeleton/doHurtTarget(ServerLevel, Entity)/use this", """
                        ((LivingEntity)source).addEffect(new MobEffectInstance(MobEffects.WITHER, 200), this, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.ATTACK); // CraftBukkit
        """);
        source.replace("head WitherSkeleton/canBeAffected(MobEffectInstance)/block", "tail WitherSkeleton/canBeAffected(MobEffectInstance)", """
                return potioneffect.is(MobEffects.WITHER) && this.level().paperConfig().entities.mobEffects.immuneToWitherEffect.witherSkeleton ? false : super.canBeAffected(potioneffect); // Paper - Add config for mobs immune to default effects
        """);
    }
}
