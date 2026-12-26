package io.papermc.paper.transforms.net.minecraft.world.entity.ai.goal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FloatGoal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 26.4.1 {
        source.insert("before FloatGoal/<init>(Mob, TagKey<Fluid>)/call of", """
                if (mob.level().paperConfig().entities.spawning.spawnerMobs.nerfedShouldJump) mob.goalFloat = this; // Paper - Allow nerfed mobs to jump and float
        """);
        //?} else {
        /*source.insert("before FloatGoal/<init>(Mob, TagKey<Fluid>)/call of", """
                if (mob.level().paperConfig().entities.behavior.spawnerNerfedMobsShouldJump) mob.goalFloat = this; // Paper - Allow nerfed mobs to jump and float
        """);
        *///?}
    }
}
