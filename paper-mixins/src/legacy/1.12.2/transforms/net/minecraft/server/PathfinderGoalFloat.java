package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderGoalFloat implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PathfinderGoalFloat/<init>(EntityInsentient)/call a",
        //? if >= 1.12.2 {
            """
                if (entityinsentient.getWorld().paperConfig.nerfedMobsShouldJump) entityinsentient.goalFloat = this; // Paper
        """);
        //?} else {
        /*    """
                if (entityinsentient.fromMobSpawner && entityinsentient.getWorld().paperConfig.nerfedMobsShouldJump) entityinsentient.goalFloat = this; // Paper
        """);
        *///?}
        source.insert("before PathfinderGoalFloat/a()", """
            public boolean validConditions() { return this.a(); } // Paper - OBFHELPER
        """);
        source.insert("before PathfinderGoalFloat/e()", """
            public void update() { this.e(); } // Paper - OBFHELPER
        """);
    }
}
