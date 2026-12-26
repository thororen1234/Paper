package io.papermc.paper.transforms.net.minecraft.world.entity.ai.goal.target;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NearestAttackableTargetGoal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail NearestAttackableTargetGoal/<init>(Mob, Class<T>, int, boolean, boolean, Predicate<LivingEntity>)",
        //? if >= 1.20.4 {
            """
                if (mob.level().paperConfig().entities.entitiesTargetWithFollowRange) this.targetConditions.useFollowRange(); // Paper - Fix MC-145656
        """);
        //?} else if >= 1.19.4 {
        /*    """
                if (mob.level.paperConfig().entities.entitiesTargetWithFollowRange) this.targetConditions.useFollowRange(); // Paper
        """);
        *///?} else {
        /*    """
                if (mob.level.paperConfig.entitiesTargetWithFollowRange) this.targetConditions.useFollowRange(); // Paper
        """);
        *///?}
    }
}
