package io.papermc.paper.transforms.net.minecraft.world.entity.ai.goal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FloatGoal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before FloatGoal/<init>(Mob)/call of",
        //? if >= 1.20.4 {
            """
                if (mob.getCommandSenderWorld().paperConfig().entities.behavior.spawnerNerfedMobsShouldJump) mob.goalFloat = this; // Paper - Allow nerfed mobs to jump and float
        """);
        //?} else if >= 1.19.4 {
        /*    """
                if (mob.getCommandSenderWorld().paperConfig().entities.behavior.spawnerNerfedMobsShouldJump) mob.goalFloat = this; // Paper
        """);
        *///?} else {
        /*    """
                if (mob.getCommandSenderWorld().paperConfig.nerfedMobsShouldJump) mob.goalFloat = this; // Paper
        """);
        *///?}
    }
}
