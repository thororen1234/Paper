package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Vindicator implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head Vindicator/VindicatorBreakDoorGoal/<init>(Mob)", "before Vindicator/VindicatorBreakDoorGoal/<init>(Mob)/call of",
        //? if >= 1.19.4 {
            """
                    super(mob, 6, com.google.common.base.Predicates.in(mob.level.paperConfig().entities.behavior.doorBreakingDifficulty.getOrDefault(mob.getType(), mob.level.paperConfig().entities.behavior.doorBreakingDifficulty.get(EntityType.VINDICATOR)))); // Paper
        """);
        //?} else if >= 1.18.2 {
        /*    """
                    super(mob, 6, com.google.common.base.Predicates.in(mob.level.paperConfig.entitiesDifficultyBreakDoors.getOrDefault(mob.getType(), mob.level.paperConfig.entitiesDifficultyBreakDoors.get(EntityType.VINDICATOR)))); // Paper
        """);
        *///?} else {
        /*    """
                    super(mob, 6, com.google.common.base.Predicates.in(mob.level.paperConfig.vindicatorBreakDoors)); // Paper
        """);
        *///?}
    }
}
