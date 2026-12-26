package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Vindicator implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head Vindicator/VindicatorBreakDoorGoal/<init>(Mob)", "after Vindicator/VindicatorBreakDoorGoal/<init>(Mob)/use mob", """
                    super(mob, 6, com.google.common.base.Predicates.in(mob.level().paperConfig().entities.behavior.doorBreakingDifficulty.getOrDefault(mob.getType(), mob.level().paperConfig().entities.behavior.doorBreakingDifficulty.get(EntityType.VINDICATOR)))); // Paper - Configurable door breaking difficulty
        """);
    }
}
