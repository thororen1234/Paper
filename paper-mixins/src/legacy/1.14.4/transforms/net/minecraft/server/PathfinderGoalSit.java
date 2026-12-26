package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderGoalSit implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.15.2 {
            "after PathfinderGoalSit/a()/call isTamed", "before PathfinderGoalSit/a()/call az",
            //?} else {
            /*"after PathfinderGoalSit/a()/call isTamed", "before PathfinderGoalSit/a()/call av",
            *///?}
            """
                    return this.willSit && this.entity.getGoalTarget() == null; // CraftBukkit - Allow sitting for wild animals
        """);
    }
}
