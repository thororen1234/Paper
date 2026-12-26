package io.papermc.paper.transforms.net.minecraft.world.entity.ai.goal.target;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NearestAttackableTargetGoal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail NearestAttackableTargetGoal/<init>(Mob, Class<T>, int, boolean, boolean, Predicate<LivingEntity>)", """
                if (mob.level().paperConfig().entities.entitiesTargetWithFollowRange) this.targetConditions.useFollowRange(); // Paper - Fix MC-145656
        """);
    }
}
