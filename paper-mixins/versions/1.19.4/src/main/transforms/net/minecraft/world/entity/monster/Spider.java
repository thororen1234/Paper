package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Spider implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after Spider/tick()/parenthesized", "after Spider/tick()/call setClimbing", """
                    this.setClimbing(this.horizontalCollision && (this.level.paperConfig().entities.behavior.allowSpiderWorldBorderClimbing || !collidingWithWorldBorder)); // Paper
        """);
        source.replace("head Spider/canBeAffected(MobEffectInstance)/block", "tail Spider/canBeAffected(MobEffectInstance)", """
                return effect.getEffect() == MobEffects.POISON && this.level.paperConfig().entities.mobEffects.spidersImmuneToPoisonEffect ? false : super.canBeAffected(effect); // Paper
        """);
    }
}
