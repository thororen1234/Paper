package io.papermc.paper.transforms.net.minecraft.world.entity.monster.illager;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Vindicator implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Vindicator/VindicatorBreakDoorGoal/<init>(Mob)/call super", """
                    super(mob, 6, com.google.common.base.Predicates.in(mob.level().paperConfig().entities.behavior.doorBreakingDifficulty.getOrDefault(mob.getType(), mob.level().paperConfig().entities.behavior.doorBreakingDifficulty.get(net.minecraft.world.entity.EntityTypes.VINDICATOR)))); // Paper - Configurable door breaking difficulty
        """);
    }
}
