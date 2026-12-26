package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderGoalFloat implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PathfinderGoalFloat/<init>(EntityInsentient)/call a",
        //? if >= 1.9.4 {
            """
                if (entityinsentient.getWorld().paperConfig.nerfedMobsShouldJump) entityinsentient.goalFloat = this; // Paper
        """);
        //?} else {
        /*    """
                entityinsentient.goalFloat = this; // PaperSpigot
        """);
        *///?}
    }
}
