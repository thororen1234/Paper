package io.papermc.paper.transforms.net.minecraft.world.entity.monster.skeleton;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WitherSkeleton implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("WitherSkeleton/doHurtTarget(ServerLevel, Entity)/call addEffect", """
                    livingEntity.addEffect(new MobEffectInstance(MobEffects.WITHER, 200), this, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.ATTACK); // CraftBukkit
        """);
        if (source.version().equals("26.3")) {
            source.replace("WitherSkeleton/canBeAffected(MobEffectInstance)/call is", """
                    return (!newEffect.is(MobEffects.WITHER) || !this.level().paperConfig().entities.mobEffects.immuneToWitherEffect.witherSkeleton) && super.canBeAffected(newEffect); // Paper - Add config for mobs immune to default effects
            """);
        }
    }
}
